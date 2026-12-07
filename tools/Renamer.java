import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;

/**
 * Pass 2: identifier recovery.
 * usage: Renamer <stage1.jar> <out.jar> <manual.map> <mc-named.jar> <report.txt>
 *
 * manual.map lines:
 *   p <old/pkg> <new/pkg>
 *   c <old/Name> <NewSimpleOrFull>
 *   f <owner> <name> <new>
 *   m <owner> <name> <desc|*> <new>
 */
public class Renamer {
    static final Map<String, ClassNode> jar = new LinkedHashMap<>();
    static final Map<String, ClassNode> ext = new HashMap<>();
    static ZipFile mcZip;
    static final Map<String, String> classMap = new HashMap<>();
    static final Map<String, String> fieldMap = new HashMap<>();   // owner.name -> new
    static final Map<String, String> methodMap = new HashMap<>();  // owner.name desc -> new
    static final List<String[]> pkgMap = new ArrayList<>();
    static final Map<String, String> manualFields = new HashMap<>(), manualMethods = new HashMap<>(), manualMethodsAny = new HashMap<>();
    static PrintWriter report, families;

    static String mapDesc(String d) {
        Matcher m = Pattern.compile("L([^;]+);").matcher(d);
        StringBuilder sb = new StringBuilder();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement("L" + classMap.getOrDefault(m.group(1), m.group(1)) + ";"));
        m.appendTail(sb);
        return sb.toString();
    }

    public static void main(String[] a) throws Exception {
        Map<String, byte[]> res = new LinkedHashMap<>();
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(a[0]))) {
            ZipEntry e;
            while ((e = zin.getNextEntry()) != null) {
                byte[] b = zin.readAllBytes();
                if (e.getName().endsWith(".class")) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(b).accept(cn, 0);
                    jar.put(cn.name, cn);
                } else res.put(e.getName(), b);
            }
        }
        mcZip = new ZipFile(a[3]);
        report = new PrintWriter(new FileWriter(a[4]));
        families = new PrintWriter(new FileWriter(a[4] + ".families.tsv"));
        for (String mp : a[2].split(",")) loadManual(Paths.get(mp));
        for (ClassNode cn : jar.values()) for (MethodNode mn : cn.methods) foldAdmission(mn);
        nameInnerTypes();

        // classes
        for (String n : jar.keySet()) {
            String nn = classMap.get(n);
            if (nn == null) nn = n;
            for (String[] p : pkgMap) if (nn.startsWith(p[0] + "/")) { nn = p[1] + nn.substring(p[0].length()); break; }
            // inner classes follow renamed outer
            classMap.put(n, nn);
        }
        fixInnerNames();

        nameFields();
        nameMethods();

        Remapper rm = new Remapper(Opcodes.ASM9) {
            @Override public String map(String n) { return classMap.getOrDefault(n, n); }
            @Override public String mapFieldName(String o, String n, String d) {
                String r = lookupField(o, n);
                return r != null ? r : n;
            }
            @Override public String mapMethodName(String o, String n, String d) {
                if (n.startsWith("<")) return n;
                String r = lookupMethod(o, n, d);
                return r != null ? r : n;
            }
            @Override public Object mapValue(Object v) {
                if (v instanceof String s && s.indexOf('/') < 0 && s.startsWith("com.larp")) {
                    String in = s.replace('.', '/');
                    if (classMap.containsKey(in)) return classMap.get(in).replace('/', '.');
                }
                return super.mapValue(v);
            }
            @Override public String mapInvokeDynamicMethodName(String n, String d, Handle bsm, Object... args) {
                String iface = Type.getReturnType(d).getInternalName();
                if (args.length > 0 && args[0] instanceof Type t) {
                    String r = lookupMethod(iface, n, t.getDescriptor());
                    if (r != null) return r;
                }
                return n;
            }
        };
        Set<String> written = new HashSet<>();
        try (ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (ClassNode cn : jar.values()) {
                ClassWriter cw = new ClassWriter(0);
                cn.accept(new ClassRemapper(cw, rm));
                String nn = classMap.get(cn.name);
                zout.putNextEntry(new ZipEntry(nn + ".class"));
                zout.write(cw.toByteArray());
            }
            for (var en : res.entrySet()) {
                if (!written.add(en.getKey())) continue;
                zout.putNextEntry(new ZipEntry(en.getKey()));
                byte[] b = en.getValue();
                if (en.getKey().endsWith(".json")) b = remapJson(new String(b, "UTF-8")).getBytes("UTF-8");
                zout.write(b);
            }
        }
        report.close();
        families.close();
    }

    // ------------------------------------------------------------------ manual map
    static void loadManual(Path p) throws IOException {
        if (!Files.exists(p)) return;
        for (String l : Files.readAllLines(p)) {
            l = l.strip();
            if (l.isEmpty() || l.startsWith("#")) continue;
            String[] f = l.split("\\s+");
            switch (f[0]) {
                case "p" -> pkgMap.add(new String[]{f[1], f[2]});
                case "c" -> {
                    String nn;
                    if (f[2].contains("/")) nn = f[2];
                    else if (f[1].contains("$")) nn = f[1].substring(0, f[1].lastIndexOf('$') + 1) + f[2];
                    else nn = pkgOf(f[1]) + f[2];
                    classMap.put(f[1], nn);
                }
                case "f" -> manualFields.put(f[1] + "." + f[2], f[3]);
                case "m" -> { if (f[3].equals("*")) manualMethodsAny.put(f[1] + "." + f[2], f[4]); else manualMethods.put(f[1] + "." + f[2] + f[3], f[4]); }
            }
        }
        pkgMap.sort((x, y) -> y[0].length() - x[0].length());
    }

    /** Heuristic names for inner `Type_x` classes that were not mapped manually. */
    static void nameInnerTypes() {
        Map<String, String> getterNames = new HashMap<>();
        for (ClassNode cn : jar.values())
            for (MethodNode mn : cn.methods) {
                if (isObfMethod(mn.name) || mn.name.startsWith("<") || mn.name.startsWith("lambda$")) continue;
                Type rt = Type.getReturnType(mn.desc);
                if (rt.getSort() != Type.OBJECT) continue;
                String n = mn.name.startsWith("get") && mn.name.length() > 3 ? mn.name.substring(3) : mn.name;
                if (Set.of("values", "valueOf", "get", "of", "copy", "build", "create", "next", "sample", "from", "calculate").contains(n)) continue;
                getterNames.putIfAbsent(rt.getInternalName(), cap(n));
            }
        Map<String, Set<String>> siblings = new HashMap<>();
        for (String n : classMap.keySet()) {
            String v = classMap.get(n);
            if (n.contains("$")) siblings.computeIfAbsent(n.substring(0, n.lastIndexOf('$')), k -> new HashSet<>()).add(v.substring(v.lastIndexOf('$') + 1));
        }
        List<String> names = new ArrayList<>(jar.keySet());
        Collections.sort(names);
        for (String n : names) {
            if (classMap.containsKey(n)) continue;
            int i = n.lastIndexOf('$');
            if (i < 0 || !n.substring(i + 1).matches("Type_[A-Za-z]+")) continue;
            ClassNode cn = jar.get(n);
            String outer = n.substring(0, i);
            String base = getterNames.get(n);
            if (base == null) base = roleName(cn);
            if (base.equals(simple(outer))) base = base + "Data";
            Set<String> sib = siblings.computeIfAbsent(outer, k -> new HashSet<>());
            String nn = base; int k = 2;
            while (sib.contains(nn)) nn = base + k++;
            sib.add(nn);
            classMap.put(n, outer + "$" + nn);
            report.println("inner " + n + " -> " + nn);
        }
    }

    static String roleName(ClassNode cn) {
        if ((cn.access & Opcodes.ACC_ENUM) != 0) {
            List<String> consts = new ArrayList<>();
            for (FieldNode f : cn.fields) if ((f.access & Opcodes.ACC_ENUM) != 0) consts.add(f.name);
            if (consts.stream().anyMatch(c -> c.equals("IDLE") || c.startsWith("WAIT"))) return "State";
            return "Mode";
        }
        if ((cn.access & Opcodes.ACC_INTERFACE) != 0) return "Callback";
        if ("java/lang/Record".equals(cn.superName)) {
            List<String> comps = new ArrayList<>();
            if (cn.recordComponents != null) cn.recordComponents.forEach(rc -> comps.add(rc.name));
            if (!comps.isEmpty() && comps.size() <= 2 && comps.stream().allMatch(c -> c.length() > 1))
                return comps.stream().map(Renamer::cap).reduce("", String::concat);
            return "Snapshot";
        }
        if (cn.interfaces.contains("java/lang/AutoCloseable")) return "Resource";
        if (cn.superName != null && !cn.superName.equals("java/lang/Object")) return simple(cn.superName).replaceAll("^Abstract", "") + "Impl";
        return "State";
    }

    static String pkgOf(String n) { int i = n.lastIndexOf('/'); return i < 0 ? "" : n.substring(0, i + 1); }
    static String simple(String n) { int i = Math.max(n.lastIndexOf('/'), n.lastIndexOf('$')); return n.substring(i + 1); }

    static void fixInnerNames() {
        // ensure X$Y keeps following renamed X (unless explicitly mapped to a full path)
        List<String> names = new ArrayList<>(jar.keySet());
        names.sort(Comparator.comparingInt(String::length));
        for (String n : names) {
            int i = n.lastIndexOf('$');
            if (i < 0) continue;
            String outer = n.substring(0, i);
            if (!classMap.containsKey(outer)) continue;
            String cur = classMap.get(n);
            String inner = cur.substring(cur.lastIndexOf('$') + 1);
            if (cur.contains("$")) classMap.put(n, classMap.get(outer) + "$" + inner);
        }
        // InnerClasses attribute simple names follow
        for (ClassNode cn : jar.values()) {
            for (InnerClassNode ic : cn.innerClasses) {
                String nn = classMap.getOrDefault(ic.name, ic.name);
                if (ic.innerName != null && nn.contains("$")) {
                    String s = nn.substring(nn.lastIndexOf('$') + 1);
                    if (!s.matches("\\d+.*")) ic.innerName = s;
                }
            }
        }
    }

    // ------------------------------------------------------------------ hierarchy
    static ClassNode node(String n) {
        if (n == null) return null;
        ClassNode c = jar.get(n);
        if (c != null) return c;
        if (ext.containsKey(n)) return ext.get(n);
        ClassNode cn = null;
        try {
            InputStream in = null;
            ZipEntry ze = mcZip.getEntry(n + ".class");
            if (ze != null) in = mcZip.getInputStream(ze);
            else in = ClassLoader.getSystemResourceAsStream(n + ".class");
            if (in != null) {
                cn = new ClassNode();
                new ClassReader(in.readAllBytes()).accept(cn, ClassReader.SKIP_CODE);
                in.close();
            }
        } catch (IOException ignored) {}
        ext.put(n, cn);
        return cn;
    }

    static List<String> supers(String n) {
        ClassNode c = node(n);
        List<String> r = new ArrayList<>();
        if (c == null) return r;
        if (c.superName != null) r.add(c.superName);
        r.addAll(c.interfaces);
        return r;
    }

    static final Map<String, Set<String>> ancCache = new HashMap<>();
    static Set<String> ancestors(String n) {
        Set<String> s = ancCache.get(n);
        if (s != null) return s;
        s = new LinkedHashSet<>();
        for (String p : supers(n)) { s.add(p); s.addAll(ancestors(p)); }
        ancCache.put(n, s);
        return s;
    }

    static Map<String, Set<String>> descCache;
    static Set<String> descendants(String n) {
        if (descCache == null) {
            descCache = new HashMap<>();
            for (String c : jar.keySet())
                for (String an : ancestors(c)) descCache.computeIfAbsent(an, k -> new HashSet<>()).add(c);
        }
        return descCache.getOrDefault(n, Set.of());
    }

    static boolean isObfClass(String n) {
        String s = simple(n);
        return s.matches("[a-z][a-z0-9_]?|Type_[a-zA-Z]+|\\d+[a-z]+");
    }

    static boolean isObfField(String n) { return n.length() <= 2 && !n.equals("mc") && !n.equals("id") && !n.equals("x") && !n.equals("y") && !n.equals("z"); }
    static boolean isObfMethod(String n) { return n.matches("[a-zA-Z]As[A-Z_][\\w$]*") || (n.length() <= 2 && !n.startsWith("<")); }

    static boolean isObfMethod(ClassNode cn, MethodNode mn) {
        if (!isObfMethod(mn.name)) return false;
        if (mn.name.length() <= 2 && cn.recordComponents != null)
            for (RecordComponentNode rc : cn.recordComponents) if (rc.name.equals(mn.name)) return false;
        return true;
    }

    static final Map<String, String> MIXIN_PREFIX = Map.ofEntries(
            Map.entry("Lorg/spongepowered/asm/mixin/injection/Inject;", "on"),
            Map.entry("Lorg/spongepowered/asm/mixin/injection/Redirect;", "redirect"),
            Map.entry("Lorg/spongepowered/asm/mixin/injection/ModifyArg;", "modifyArg"),
            Map.entry("Lorg/spongepowered/asm/mixin/injection/ModifyArgs;", "modifyArgs"),
            Map.entry("Lorg/spongepowered/asm/mixin/injection/ModifyVariable;", "modifyVar"),
            Map.entry("Lorg/spongepowered/asm/mixin/injection/ModifyConstant;", "modifyConstant"),
            Map.entry("Lcom/llamalad7/mixinextras/injector/ModifyReturnValue;", "modifyReturn"),
            Map.entry("Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;", "modifyValue"),
            Map.entry("Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;", "wrap"),
            Map.entry("Lcom/llamalad7/mixinextras/injector/v2/WrapWithCondition;", "wrapCondition"),
            Map.entry("Lcom/llamalad7/mixinextras/injector/WrapWithCondition;", "wrapCondition"),
            Map.entry("Lcom/llamalad7/mixinextras/injector/wrapmethod/WrapMethod;", "wrapMethod"));

    static String mixinName(MethodNode mn) {
        List<AnnotationNode> anns = new ArrayList<>();
        if (mn.visibleAnnotations != null) anns.addAll(mn.visibleAnnotations);
        if (mn.invisibleAnnotations != null) anns.addAll(mn.invisibleAnnotations);
        for (AnnotationNode an : anns) {
            String prefix = MIXIN_PREFIX.get(an.desc);
            if (prefix == null || an.values == null) continue;
            for (int i = 0; i < an.values.size(); i += 2) {
                if (!"method".equals(an.values.get(i))) continue;
                Object v = an.values.get(i + 1);
                String target = v instanceof List<?> l && !l.isEmpty() ? String.valueOf(l.get(0)) : String.valueOf(v);
                int p = target.indexOf('(');
                if (p >= 0) target = target.substring(0, p);
                int sc = target.lastIndexOf(';');
                if (sc >= 0) target = target.substring(sc + 1);
                target = target.replace("<init>", "Init").replace("<clinit>", "StaticInit").replaceAll("[^A-Za-z0-9_]", "");
                if (target.isEmpty()) continue;
                return prefix + cap(target);
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ fold admission stubs
    static void foldAdmission(MethodNode mn) {
        for (AbstractInsnNode in : mn.instructions.toArray()) {
            if (!(in instanceof MethodInsnNode mi) || !mi.owner.equals("com/larp/obf/RuntimeAdmission")) continue;
            InsnList r = new InsnList();
            switch (mi.name) {
                case "m0" -> { for (int i = 0; i < 7; i++) r.add(new InsnNode(Opcodes.POP)); r.add(new InsnNode(Opcodes.ICONST_1)); }
                case "m1" -> r.add(new InsnNode(Opcodes.ICONST_1));
                case "m3" -> {}
                case "m2" -> r.add(new LdcInsnNode("0e8633f26d06a469a14f459ebd12f370"));
                case "m4" -> {
                    LabelNode t = new LabelNode(), e = new LabelNode();
                    r.add(new IntInsnNode(Opcodes.BIPUSH, 31));
                    r.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, t));
                    r.add(new InsnNode(Opcodes.ICONST_0));
                    r.add(new JumpInsnNode(Opcodes.GOTO, e));
                    r.add(t); r.add(new InsnNode(Opcodes.ICONST_1)); r.add(e);
                }
                default -> { continue; }
            }
            mn.instructions.insert(mi, r);
            mn.instructions.remove(mi);
        }
    }

    // ------------------------------------------------------------------ fields
    static String lookupField(String owner, String name) {
        for (String o = owner; o != null; ) {
            String r = fieldMap.get(o + "." + name);
            if (r != null) return r;
            ClassNode c = jar.get(o);
            if (c == null) return null;
            if (c.fields.stream().anyMatch(f -> f.name.equals(name))) return null;
            // interfaces constants
            for (String i : c.interfaces) { String x = lookupField(i, name); if (x != null) return x; }
            o = c.superName;
        }
        return null;
    }

    static boolean isSettingType(String desc) {
        if (!desc.startsWith("L")) return false;
        String t = desc.substring(1, desc.length() - 1);
        return t.equals("com/larpclient/module/Setting") || ancestors(t).contains("com/larpclient/module/Setting");
    }

    static void nameFields() {
        // superclasses first, so subclasses see the recovered names of inherited fields and never shadow them
        List<ClassNode> ordered = new ArrayList<>(jar.values());
        ordered.sort(Comparator.comparingInt(c -> ancestors(c.name).size()));
        for (ClassNode cn : ordered) {
            Map<String, String> proposals = new LinkedHashMap<>();
            // 1) manual
            for (FieldNode f : cn.fields) { String m = manualFields.get(cn.name + "." + f.name); if (m != null) proposals.put(f.name, m); }
            // 1b) record backing fields must carry their component names
            if (cn.recordComponents != null) {
                List<FieldNode> inst = new ArrayList<>();
                for (FieldNode f : cn.fields) if ((f.access & Opcodes.ACC_STATIC) == 0) inst.add(f);
                for (int i = 0; i < Math.min(inst.size(), cn.recordComponents.size()); i++) {
                    RecordComponentNode rc = cn.recordComponents.get(i);
                    if (inst.get(i).desc.equals(rc.descriptor)) proposals.put(inst.get(i).name, rc.name);
                }
            }
            // 2) settings from labels
            for (MethodNode mn : cn.methods) {
                if (!mn.name.equals("<init>") && !mn.name.equals("<clinit>")) continue;
                String firstStr = null;
                for (AbstractInsnNode in : mn.instructions) {
                    if (in instanceof MethodInsnNode mi && mi.name.equals("<init>") && (mi.owner.equals(cn.superName) || mi.owner.equals(cn.name))) firstStr = null;
                    else if (in instanceof LdcInsnNode l && l.cst instanceof String s && firstStr == null && !s.isBlank()) firstStr = s;
                    if (in instanceof FieldInsnNode fi && (fi.getOpcode() == Opcodes.PUTFIELD || fi.getOpcode() == Opcodes.PUTSTATIC) && fi.owner.equals(cn.name)) {
                        if (isObfField(fi.name) && !proposals.containsKey(fi.name) && firstStr != null && isSettingType(fi.desc)) {
                            String c = camel(firstStr);
                            if (c != null) proposals.put(fi.name, c);
                        }
                        firstStr = null;
                    }
                }
            }
            // 3) type-based
            for (FieldNode f : cn.fields) {
                if (proposals.containsKey(f.name) || !isObfField(f.name)) continue;
                boolean isStaticFinal = (f.access & Opcodes.ACC_STATIC) != 0 && (f.access & Opcodes.ACC_FINAL) != 0;
                String base;
                if (isStaticFinal && f.desc.equals("L" + cn.name + ";")) base = "INSTANCE";
                else base = nameForType(f.desc, f.signature);
                if (isStaticFinal && !base.equals("INSTANCE")) base = upperSnake(base);
                proposals.put(f.name, base);
            }
            // dedupe against class + hierarchy
            Set<String> taken = new HashSet<>();
            for (FieldNode f : cn.fields) if (!isObfField(f.name) && !proposals.containsKey(f.name)) taken.add(f.name);
            for (String an : ancestors(cn.name)) { ClassNode c = node(an); if (c != null) for (FieldNode f : c.fields) taken.add(fieldMap.getOrDefault(an + "." + f.name, f.name)); }
            for (FieldNode f : cn.fields) {
                String p = proposals.get(f.name);
                if (p == null) continue;
                p = javaSafe(p);
                String n = p; int i = 2;
                while (taken.contains(n)) n = p + i++;
                taken.add(n);
                if (!n.equals(f.name)) fieldMap.put(cn.name + "." + f.name, n);
            }
        }
    }

    static final Set<String> KEYWORDS = Set.of("abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const", "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false", "null", "var", "record", "yield", "mc");
    static String javaSafe(String s) {
        if (s.isEmpty()) s = "value";
        if (Character.isDigit(s.charAt(0))) s = "v" + s;
        if (KEYWORDS.contains(s)) s = s + "Value";
        return s;
    }

    static String camel(String label) {
        String[] w = label.replaceAll("[^A-Za-z0-9 ]", " ").trim().split("\\s+");
        if (w.length == 0 || w[0].isEmpty() || w.length > 6) return null;
        StringBuilder sb = new StringBuilder();
        for (String x : w) {
            if (sb.length() == 0) sb.append(x.equals(x.toUpperCase()) && x.length() > 1 ? x.toLowerCase() : Character.toLowerCase(x.charAt(0)) + x.substring(1));
            else sb.append(Character.toUpperCase(x.charAt(0))).append(x.substring(1).equals(x.substring(1).toUpperCase()) && x.length() > 2 ? x.substring(1).toLowerCase() : x.substring(1));
        }
        return sb.toString();
    }

    static String upperSnake(String c) { return c.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(); }

    static String typeWord(String internal) {
        String s = simple(classMap.getOrDefault(internal, internal));
        if (isObfClass(internal) && classMap.getOrDefault(internal, internal).equals(internal)) s = "obj";
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    static String nameForType(String desc, String sig) {
        Type t = Type.getType(desc);
        switch (t.getSort()) {
            case Type.BOOLEAN: return "flag";
            case Type.INT: return "intValue";
            case Type.LONG: return "longValue";
            case Type.FLOAT: return "floatValue";
            case Type.DOUBLE: return "doubleValue";
            case Type.BYTE: return "byteValue";
            case Type.CHAR: return "charValue";
            case Type.SHORT: return "shortValue";
            case Type.ARRAY: {
                Type e = t.getElementType();
                String b = e.getSort() == Type.OBJECT ? typeWord(e.getInternalName()) : e.getClassName();
                return b + "s";
            }
        }
        String in = t.getInternalName();
        List<String> args = sigArgs(sig);
        String sn = simple(in);
        if ((sn.endsWith("List") || sn.endsWith("Set") || sn.endsWith("Queue") || sn.endsWith("Deque") || sn.equals("Collection")) && args.size() == 1)
            return typeWord(args.get(0)) + (sn.endsWith("Set") ? "Set" : "s");
        if (sn.endsWith("Map") && args.size() == 2)
            return typeWord(args.get(1)) + "By" + cap(typeWord(args.get(0)));
        if ((sn.equals("AtomicReference") || sn.equals("Supplier") || sn.equals("Optional")) && args.size() == 1)
            return typeWord(args.get(0)) + sn.replace("Atomic", "");
        if (in.equals("java/lang/String")) return "text";
        if (in.equals("java/lang/Object")) return "lock";
        return typeWord(in);
    }

    static List<String> sigArgs(String sig) {
        List<String> r = new ArrayList<>();
        if (sig == null) return r;
        int lt = sig.indexOf('<');
        if (lt < 0) return r;
        int depth = 0;
        Matcher m = Pattern.compile("[<>;]|L[\\w/$]+|\\*|T\\w+;").matcher(sig.substring(lt));
        while (m.find()) {
            String g = m.group();
            if (g.equals("<")) depth++;
            else if (g.equals(">")) depth--;
            else if (depth == 1 && g.startsWith("L")) r.add(g.substring(1));
            else if (depth == 1 && (g.equals("*") || g.startsWith("T"))) r.add("java/lang/Object");
        }
        return r;
    }

    static String cap(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    // ------------------------------------------------------------------ methods
    static String lookupMethod(String owner, String name, String desc) {
        String r = methodMap.get(owner + "." + name + desc);
        if (r != null) return r;
        ClassNode c = jar.get(owner);
        if (c == null) return null;
        for (MethodNode m : c.methods) if (m.name.equals(name) && m.desc.equals(desc)) return null; // declared, unmapped
        for (String s : supers(owner)) { String x = lookupMethod(s, name, desc); if (x != null) return x; }
        return null;
    }

    static final Map<String, String> uf = new HashMap<>();
    static String find(String k) { String p = uf.getOrDefault(k, k); if (p.equals(k)) return k; String r = find(p); uf.put(k, r); return r; }
    static void union(String a, String b) { a = find(a); b = find(b); if (!a.equals(b)) uf.put(a, b); }

    static void nameMethods() {
        // families of overriding methods across jar classes
        Map<String, List<String[]>> members = new HashMap<>();
        Set<String> pinned = new HashSet<>(); // families touching external declarations
        for (ClassNode cn : jar.values()) {
            for (MethodNode mn : cn.methods) {
                if (!isObfMethod(cn, mn)) continue;
                String key = cn.name + "." + mn.name + mn.desc;
                uf.putIfAbsent(key, key);
                if ((mn.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0) continue;
                for (String an : ancestors(cn.name)) {
                    ClassNode ac = node(an);
                    if (ac == null) continue;
                    for (MethodNode am : ac.methods) {
                        if (am.name.equals(mn.name) && am.desc.equals(mn.desc) && (am.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) == 0) {
                            if (jar.containsKey(an)) union(key, an + "." + am.name + am.desc);
                            else pinned.add(key);
                        }
                    }
                }
            }
        }
        // bridge: class implementing interface method via inherited superclass method
        for (ClassNode cn : jar.values()) {
            for (String an : ancestors(cn.name)) {
                ClassNode ic = jar.get(an);
                if (ic == null || (ic.access & Opcodes.ACC_INTERFACE) == 0) continue;
                for (MethodNode im : ic.methods) {
                    if (!isObfMethod(im.name)) continue;
                    for (String sup : ancestors(cn.name)) {
                        ClassNode sc = jar.get(sup);
                        if (sc == null || (sc.access & Opcodes.ACC_INTERFACE) != 0) continue;
                        for (MethodNode sm : sc.methods)
                            if (sm.name.equals(im.name) && sm.desc.equals(im.desc)) union(sup + "." + sm.name + sm.desc, an + "." + im.name + im.desc);
                    }
                }
            }
        }
        for (ClassNode cn : jar.values())
            for (MethodNode mn : cn.methods)
                if (isObfMethod(cn, mn)) {
                    String key = cn.name + "." + mn.name + mn.desc;
                    uf.putIfAbsent(key, key);
                    members.computeIfAbsent(find(key), k -> new ArrayList<>()).add(new String[]{cn.name, mn.name, mn.desc});
                }
        Set<String> pinnedRoots = new HashSet<>();
        for (String p : pinned) pinnedRoots.add(find(p));

        // used names per class (name+paramdesc), including external ancestors
        Map<String, Set<String>> used = new HashMap<>();
        for (ClassNode cn : jar.values()) {
            Set<String> u = new HashSet<>();
            for (MethodNode mn : cn.methods) if (!isObfMethod(cn, mn)) u.add(mn.name + params(mn.desc));
            used.put(cn.name, u);
        }

        List<String> roots = new ArrayList<>(members.keySet());
        Collections.sort(roots);
        for (String root : roots) {
            if (pinnedRoots.contains(root)) continue;
            List<String[]> ms = members.get(root);
            String proposal = null; boolean manual = false;
            for (String[] m : ms) {
                String x = manualMethods.get(m[0] + "." + m[1] + m[2]);
                if (x == null) x = manualMethodsAny.get(m[0] + "." + m[1]);
                if (x != null) { proposal = x; manual = true; break; }
            }
            if (proposal == null) {
                // propose from the declaration with a body (prefer root)
                String[] decl = ms.get(0);
                for (String[] m : ms) if (m[0].equals(root.substring(0, root.indexOf('.')))) decl = m;
                proposal = heuristicName(decl);
            }
            proposal = javaSafe(proposal);
            // collision scope: all classes related to any member
            Set<String> scope = new HashSet<>();
            for (String[] m : ms) { scope.add(m[0]); scope.addAll(ancestors(m[0])); scope.addAll(descendants(m[0])); }
            String pd = params(ms.get(0)[2]);
            String n = proposal; int i = 2;
            while (manual ? collidesExact(n + pd, scope, used) : collides(n + pd, scope, used)) n = proposal + i++;
            for (String[] m : ms) {
                methodMap.put(m[0] + "." + m[1] + m[2], n);
                used.computeIfAbsent(m[0], k -> new HashSet<>()).add(n + pd);
            }
            report.println(root + " -> " + n);
            String[] d0 = ms.get(0);
            for (String[] m : ms) if (m[0].equals(root.substring(0, root.indexOf('.')))) d0 = m;
            ClassNode dc = jar.get(d0[0]); int acc = 0;
            for (MethodNode x : dc.methods) if (x.name.equals(d0[1]) && x.desc.equals(d0[2])) acc = x.access;
            families.println(d0[0] + "\t" + d0[1] + "\t" + d0[2] + "\t" + classMap.getOrDefault(d0[0], d0[0]) + "\t" + n + "\t" + mapDesc(d0[2]) + "\t" + (manual ? "M" : "H") + "\t" + acc + "\t" + ms.size());
        }
    }

    /** a recovered name must not collide with any same-named method (any parameters) in the related hierarchy,
     *  so no accidental overloads (and no ambiguous call sites) are introduced */
    static boolean collidesExact(String sig, Set<String> scope, Map<String, Set<String>> used) {
        for (String c : scope) {
            Set<String> u = used.get(c);
            if (u != null && u.contains(sig)) return true;
            if (!jar.containsKey(c)) {
                ClassNode e = node(c);
                if (e != null) for (MethodNode m : e.methods) if ((m.name + params(m.desc)).equals(sig)) return true;
            }
        }
        return false;
    }

    static boolean collides(String sig, Set<String> scope, Map<String, Set<String>> used) {
        String name = sig.substring(0, sig.indexOf('(') + 1);
        for (String c : scope) {
            Set<String> u = used.get(c);
            if (u != null) for (String x : u) if (x.startsWith(name)) return true;
            if (!jar.containsKey(c)) {
                ClassNode e = node(c);
                if (e != null) for (MethodNode m : e.methods) if ((m.name + "(").equals(name)) return true;
            }
        }
        return false;
    }

    static String params(String desc) { return desc.substring(0, desc.indexOf(')') + 1); }

    static String heuristicName(String[] m) {
        ClassNode cn = jar.get(m[0]);
        MethodNode mn = null;
        for (MethodNode x : cn.methods) if (x.name.equals(m[1]) && x.desc.equals(m[2])) mn = x;
        if (mn != null) { String mx = mixinName(mn); if (mx != null) return mx; }
        List<AbstractInsnNode> ins = new ArrayList<>();
        if (mn != null) for (AbstractInsnNode in : mn.instructions) if (in.getOpcode() >= 0) ins.add(in);
        Type rt = Type.getReturnType(m[2]);
        Type[] at = Type.getArgumentTypes(m[2]);
        boolean isStatic = mn != null && (mn.access & Opcodes.ACC_STATIC) != 0;
        // getter
        if (at.length == 0 && ins.size() == (isStatic ? 2 : 3) && ins.get(ins.size() - 2) instanceof FieldInsnNode fi
                && (fi.getOpcode() == Opcodes.GETFIELD || fi.getOpcode() == Opcodes.GETSTATIC) && fi.owner.equals(cn.name)) {
            String f = fieldMap.getOrDefault(fi.owner + "." + fi.name, fi.name);
            if (f.equals(f.toUpperCase())) f = camel(f.replace('_', ' ').toLowerCase());
            return (rt.getSort() == Type.BOOLEAN ? (f.startsWith("is") ? "" : "is") : "get") + cap(f);
        }
        // setter
        if (at.length == 1 && rt.getSort() == Type.VOID && ins.size() == (isStatic ? 3 : 4) && ins.get(ins.size() - 2) instanceof FieldInsnNode fi
                && (fi.getOpcode() == Opcodes.PUTFIELD || fi.getOpcode() == Opcodes.PUTSTATIC) && fi.owner.equals(cn.name)) {
            return "set" + cap(fieldMap.getOrDefault(fi.owner + "." + fi.name, fi.name));
        }
        // delegate: single call to non-obf method with same arity
        MethodInsnNode only = null; int calls = 0;
        for (AbstractInsnNode in : ins) if (in instanceof MethodInsnNode mi) { calls++; only = mi; }
        if (calls == 1 && !isObfMethod(only.name) && !only.name.startsWith("<") && ins.size() <= at.length + 4
                && !only.name.equals("getValue") && !only.name.equals("get"))
            return only.name;
        // setting value accessors: return this.settingField.getValue()
        if (at.length == 0 && ins.size() <= 6 && ins.size() >= 3 && ins.get(1) instanceof FieldInsnNode fi && isSettingType(fi.desc)) {
            String f = fieldMap.getOrDefault(fi.owner + "." + fi.name, fi.name);
            return (rt.getSort() == Type.BOOLEAN ? "is" : "get") + cap(f);
        }
        String suffix = m[1].substring(m[1].indexOf("As") + 2);
        String rtw;
        switch (rt.getSort()) {
            case Type.VOID: {
                if (at.length > 0 && at[0].getSort() == Type.OBJECT) return "handle" + cap(typeWord(at[0].getInternalName()));
                return "update";
            }
            case Type.BOOLEAN: {
                if (at.length > 0 && at[0].getSort() == Type.OBJECT) return "test" + cap(typeWord(at[0].getInternalName()));
                return "check";
            }
            case Type.OBJECT: rtw = cap(typeWord(rt.getInternalName())); break;
            case Type.ARRAY: rtw = cap(nameForType(rt.getDescriptor(), null)); break;
            default: rtw = cap(rt.getClassName());
        }
        if (rtw.equals("Obj")) rtw = suffix.replace("_", "");
        if (at.length > 0 && at[0].getSort() == Type.OBJECT) return "get" + rtw + "For" + cap(typeWord(at[0].getInternalName()));
        return (at.length == 0 ? "get" : "compute") + rtw;
    }

    // ------------------------------------------------------------------ json
    /** Mixin configs: entries are relative to "package"; map each one through the class map. */
    static String remapJson(String s) {
        Matcher pm = Pattern.compile("\"package\"\\s*:\\s*\"([\\w.]+)\"").matcher(s);
        if (!pm.find()) return s;
        String oldPkg = pm.group(1).replace('.', '/');
        String newPkg = classPkg(oldPkg);
        Matcher m = Pattern.compile("\"([\\w.$]+)\"").matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String v = m.group(1), r = v;
            String abs = v.replace('.', '/');
            String rel = oldPkg + "/" + abs;
            if (v.equals(pm.group(1))) r = newPkg.replace('/', '.');
            else if (classMap.containsKey(rel)) {
                String nn = classMap.get(rel);
                r = (nn.startsWith(newPkg + "/") ? nn.substring(newPkg.length() + 1) : nn).replace('/', '.');
            } else if (classMap.containsKey(abs)) r = classMap.get(abs).replace('/', '.');
            m.appendReplacement(sb, Matcher.quoteReplacement("\"" + r + "\""));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String classPkg(String oldPkg) {
        for (String[] p : pkgMap) if (oldPkg.equals(p[0]) || oldPkg.startsWith(p[0] + "/")) return p[1] + oldPkg.substring(p[0].length());
        return oldPkg;
    }
}

