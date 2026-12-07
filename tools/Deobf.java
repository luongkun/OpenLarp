import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Pass 1 of the LarpClient reconstruction:
 *  - folds RecoveredRuntimeOperations.m2 (GUARDS table) / m3 / m0 / m1
 *  - inlines RecoveredRuntimeOperations.m4 keyed operators back to JVM opcodes
 *  - folds constant conditional jumps (opaque predicates) and strips dead code
 *  - remaps intermediary -> yarn names (classes, fields, methods, mixin target strings)
 *
 * usage: Deobf <in.jar> <out.jar> <yarn mappings.tiny>
 */
public class Deobf {
    static final String RRO = "com/larp/obf/RecoveredRuntimeOperations";
    static int[] GUARDS;
    static final Map<Integer, Integer> OPS = new HashMap<>(); // key -> op id
    // op ids
    static final int ADD = 0, SUB = 1, NEG = 2, EQZ = 3, NEZ = 4, LTZ = 5, GEZ = 6, LEZ = 7, GTZ = 8,
            EQ = 9, NE = 10, LT = 11, GE = 12, GT = 13;
    static final Map<String, Integer> stats = new TreeMap<>();

    static void stat(String k) { stats.merge(k, 1, Integer::sum); }

    public static void main(String[] a) throws Exception {
        Map<String, byte[]> classes = new LinkedHashMap<>();
        Map<String, byte[]> resources = new LinkedHashMap<>();
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(a[0]))) {
            ZipEntry e;
            while ((e = zin.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                byte[] b = zin.readAllBytes();
                if (e.getName().endsWith(".class")) classes.put(e.getName(), b);
                else resources.put(e.getName(), b);
            }
        }
        loadRro(classes.get(RRO + ".class"));
        Map<String, String> map = loadTiny(Paths.get(a[2]));
        Remapper remapper = new Remapper() {
            @Override public String map(String n) { return map.getOrDefault(n, n); }
            @Override public String mapFieldName(String o, String n, String d) { return map.getOrDefault(n, n); }
            @Override public String mapMethodName(String o, String n, String d) { return map.getOrDefault(n, n); }
            @Override public String mapRecordComponentName(String o, String n, String d) { return map.getOrDefault(n, n); }
            @Override public String mapInvokeDynamicMethodName(String n, String d) { return map.getOrDefault(n, n); }
            @Override public Object mapValue(Object v) {
                if (v instanceof String s && !(v instanceof Type)) return remapString(s, map);
                return super.mapValue(v);
            }
        };

        try (ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (var en : classes.entrySet()) {
                ClassNode cn = new ClassNode();
                new ClassReader(en.getValue()).accept(cn, 0);
                if (!cn.name.equals(RRO)) {
                    for (MethodNode mn : cn.methods) {
                        try { clean(mn); } catch (Throwable t) {
                            System.err.println("clean failed " + cn.name + "." + mn.name + mn.desc + ": " + t);
                        }
                    }
                }
                ClassNode out = new ClassNode();
                cn.accept(new ClassRemapper(out, remapper) {
                    @Override public AnnotationVisitor visitAnnotation(String d, boolean v) {
                        return super.visitAnnotation(d, v);
                    }
                });
                ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                out.accept(cw);
                zout.putNextEntry(new ZipEntry(out.name + ".class"));
                zout.write(cw.toByteArray());
            }
            for (var en : resources.entrySet()) {
                zout.putNextEntry(new ZipEntry(en.getKey()));
                byte[] b = en.getValue();
                if (en.getKey().endsWith(".json") || en.getKey().endsWith(".accesswidener"))
                    b = remapString(new String(b, "UTF-8"), map).getBytes("UTF-8");
                zout.write(b);
            }
        }
        stats.forEach((k, v) -> System.out.println(k + " = " + v));
    }

    // ---------- intermediary string remapping (mixin targets, json) ----------
    static final java.util.regex.Pattern INTER = java.util.regex.Pattern.compile(
            "net/minecraft/class_\\d+(\\$class_\\d+)*|net\\.minecraft\\.class_\\d+(\\$class_\\d+)*|(?<![A-Za-z0-9_])(method|field|comp|class)_\\d+");

    static String remapString(String s, Map<String, String> map) {
        if (!s.contains("_")) return s;
        var m = INTER.matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String tok = m.group();
            String r;
            if (tok.startsWith("net.minecraft.")) {
                String k = tok.replace('.', '/');
                r = map.getOrDefault(k, k).replace('/', '.');
            } else if (tok.startsWith("class_")) {
                r = tok; // bare inner class tokens handled via full names
            } else r = map.getOrDefault(tok, tok);
            if (tok.startsWith("net/minecraft/")) r = mapNested(tok, map);
            if (tok.startsWith("net.minecraft.")) r = mapNested(tok.replace('.', '/'), map).replace('/', '.');
            m.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(r));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String mapNested(String n, Map<String, String> map) {
        String r = map.get(n);
        return r != null ? r : n;
    }

    static Map<String, String> loadTiny(Path p) throws IOException {
        Map<String, String> m = new HashMap<>();
        List<String> lines = Files.readAllLines(p);
        String[] hdr = lines.get(0).split("\t");
        int iI = -1, iN = -1;
        for (int i = 3; i < hdr.length; i++) {
            if (hdr[i].equals("intermediary")) iI = i - 3;
            if (hdr[i].equals("named")) iN = i - 3;
        }
        for (String l : lines.subList(1, lines.size())) {
            String t = l.stripLeading();
            int depth = l.length() - t.length();
            String[] f = t.split("\t", -1);
            if (depth == 0 && f[0].equals("c")) m.put(f[1 + iI], f[1 + iN]);
            else if (depth == 1 && (f[0].equals("f") || f[0].equals("m")) && f[2 + iI].matches("(field|method|comp)_\\d+"))
                m.put(f[2 + iI], f[2 + iN]);
        }
        return m;
    }

    // ---------- RRO table ----------
    static void loadRro(byte[] b) {
        ClassNode cn = new ClassNode();
        new ClassReader(b).accept(cn, 0);
        for (MethodNode mn : cn.methods) {
            if (mn.name.equals("<clinit>")) {
                List<Integer> vals = new ArrayList<>();
                int size = -1;
                for (AbstractInsnNode in : mn.instructions) {
                    if (size < 0 && intConst(in) != null) size = intConst(in);
                    else if (in.getOpcode() == Opcodes.IASTORE) {
                        vals.add(intConst(in.getPrevious()));
                    }
                }
                GUARDS = new int[vals.size()];
                for (int i = 0; i < GUARDS.length; i++) GUARDS[i] = vals.get(i);
            }
            if (mn.name.equals("m4") && mn.desc.equals("(III)I")) {
                LookupSwitchInsnNode sw = null;
                for (AbstractInsnNode in : mn.instructions) if (in instanceof LookupSwitchInsnNode s) sw = s;
                for (int i = 0; i < sw.keys.size(); i++) OPS.put(sw.keys.get(i), classify(sw.labels.get(i)));
            }
        }
        System.out.println("GUARDS=" + GUARDS.length + " OPS=" + OPS.size());
    }

    static AbstractInsnNode real(AbstractInsnNode n) {
        while (n != null && n.getOpcode() < 0) n = n.getNext();
        return n;
    }

    static int classify(LabelNode l) {
        AbstractInsnNode a = real(l), b = real(a.getNext()), c = real(b.getNext());
        if (b.getOpcode() == Opcodes.INEG) return NEG;
        if (b.getOpcode() == Opcodes.ILOAD) {
            return switch (c.getOpcode()) {
                case Opcodes.IADD -> ADD; case Opcodes.ISUB -> SUB;
                case Opcodes.IF_ICMPNE -> EQ; case Opcodes.IF_ICMPEQ -> NE;
                case Opcodes.IF_ICMPGE -> LT; case Opcodes.IF_ICMPLT -> GE;
                case Opcodes.IF_ICMPGT -> LE_BIN; case Opcodes.IF_ICMPLE -> GT;
                default -> throw new IllegalStateException("op " + c.getOpcode());
            };
        }
        return switch (b.getOpcode()) {
            case Opcodes.IFNE -> EQZ; case Opcodes.IFEQ -> NEZ; case Opcodes.IFGE -> LTZ; case Opcodes.IFLT -> GEZ;
            case Opcodes.IFLE -> GTZ_INV; case Opcodes.IFGT -> LEZ;
            default -> throw new IllegalStateException("uop " + b.getOpcode());
        };
    }
    // IFLE skip -> true when a>0 ; IF_ICMPGT skip -> true when a<=b
    static final int GTZ_INV = GTZ, LE_BIN = 14;

    static boolean unary(int op) { return op >= NEG && op <= GTZ; }

    /** jump opcode that jumps when op is TRUE */
    static int jumpTrue(int op) {
        return switch (op) {
            case EQZ -> Opcodes.IFEQ; case NEZ -> Opcodes.IFNE; case LTZ -> Opcodes.IFLT; case GEZ -> Opcodes.IFGE;
            case LEZ -> Opcodes.IFLE; case GTZ -> Opcodes.IFGT;
            case EQ -> Opcodes.IF_ICMPEQ; case NE -> Opcodes.IF_ICMPNE; case LT -> Opcodes.IF_ICMPLT;
            case GE -> Opcodes.IF_ICMPGE; case GT -> Opcodes.IF_ICMPGT; case LE_BIN -> Opcodes.IF_ICMPLE;
            default -> -1;
        };
    }

    static int invert(int j) {
        return switch (j) {
            case Opcodes.IFEQ -> Opcodes.IFNE; case Opcodes.IFNE -> Opcodes.IFEQ;
            case Opcodes.IFLT -> Opcodes.IFGE; case Opcodes.IFGE -> Opcodes.IFLT;
            case Opcodes.IFGT -> Opcodes.IFLE; case Opcodes.IFLE -> Opcodes.IFGT;
            case Opcodes.IF_ICMPEQ -> Opcodes.IF_ICMPNE; case Opcodes.IF_ICMPNE -> Opcodes.IF_ICMPEQ;
            case Opcodes.IF_ICMPLT -> Opcodes.IF_ICMPGE; case Opcodes.IF_ICMPGE -> Opcodes.IF_ICMPLT;
            case Opcodes.IF_ICMPGT -> Opcodes.IF_ICMPLE; case Opcodes.IF_ICMPLE -> Opcodes.IF_ICMPGT;
            default -> throw new IllegalArgumentException();
        };
    }

    static Integer intConst(AbstractInsnNode in) {
        if (in == null) return null;
        int op = in.getOpcode();
        if (op >= Opcodes.ICONST_M1 && op <= Opcodes.ICONST_5) return op - Opcodes.ICONST_0;
        if (op == Opcodes.BIPUSH || op == Opcodes.SIPUSH) return ((IntInsnNode) in).operand;
        if (op == Opcodes.LDC && ((LdcInsnNode) in).cst instanceof Integer i) return i;
        return null;
    }

    static Set<LabelNode> targets = new HashSet<>();

    static void collectTargets(MethodNode mn) {
        targets = new HashSet<>();
        for (AbstractInsnNode in : mn.instructions) {
            if (in instanceof JumpInsnNode j) targets.add(j.label);
            else if (in instanceof TableSwitchInsnNode t) { targets.add(t.dflt); targets.addAll(t.labels); }
            else if (in instanceof LookupSwitchInsnNode t) { targets.add(t.dflt); targets.addAll(t.labels); }
        }
        for (TryCatchBlockNode tc : mn.tryCatchBlocks) { targets.add(tc.start); targets.add(tc.handler); }
    }

    /** previous real instruction, stepping over line numbers, frames and labels that nothing jumps to */
    static AbstractInsnNode prevReal(AbstractInsnNode n) {
        n = n.getPrevious();
        while (n != null && n.getOpcode() < 0 && !(n instanceof LabelNode l && targets.contains(l))) n = n.getPrevious();
        return n;
    }

    static AbstractInsnNode nextReal(AbstractInsnNode n) {
        n = n.getNext();
        while (n != null && (n instanceof LineNumberNode || n instanceof FrameNode)) n = n.getNext();
        return n;
    }

    static AbstractInsnNode push(int v) {
        if (v >= -1 && v <= 5) return new InsnNode(Opcodes.ICONST_0 + v);
        if (v >= Byte.MIN_VALUE && v <= Byte.MAX_VALUE) return new IntInsnNode(Opcodes.BIPUSH, v);
        if (v >= Short.MIN_VALUE && v <= Short.MAX_VALUE) return new IntInsnNode(Opcodes.SIPUSH, v);
        return new LdcInsnNode(v);
    }

    // ---------- method cleaning ----------
    static void clean(MethodNode mn) {
        InsnList il = mn.instructions;
        boolean changed = true;
        int guard = 0;
        while (changed && guard++ < 50) {
            changed = false;
            collectTargets(mn);
            for (AbstractInsnNode in = il.getFirst(); in != null; ) {
                AbstractInsnNode next = in.getNext();
                if (in instanceof MethodInsnNode mi && mi.owner.equals(RRO)) {
                    AbstractInsnNode p = prevReal(mi);
                    Integer k = intConst(p);
                    switch (mi.name) {
                        case "m2" -> {
                            if (k != null) { il.set(p, push(GUARDS[k])); il.remove(mi); stat("m2 folded"); changed = true; }
                        }
                        case "m3" -> {
                            if (k != null) { il.set(p, push(k == 31 ? 1 : 0)); il.remove(mi); stat("m3 folded"); changed = true; }
                        }
                        case "m1" -> { il.remove(mi); stat("m1 removed"); changed = true; }
                        case "m0" -> {
                            InsnList r = new InsnList();
                            for (int i = 0; i < 7; i++) r.add(new InsnNode(Opcodes.POP));
                            r.add(new InsnNode(Opcodes.ICONST_1));
                            il.insert(mi, r); il.remove(mi); stat("m0 folded"); changed = true;
                        }
                        case "m4" -> {
                            if (k != null && OPS.containsKey(k)) {
                                int op = OPS.get(k);
                                il.remove(p);
                                inlineOp(il, mi, op);
                                stat("m4 inlined"); changed = true;
                            }
                        }
                    }
                }
                in = next;
            }
            changed |= foldConstants(mn);
            changed |= removeDead(mn);
        }
    }

    static void inlineOp(InsnList il, MethodInsnNode mi, int op) {
        InsnList r = new InsnList();
        AbstractInsnNode nx = nextReal(mi);
        switch (op) {
            case ADD -> r.add(new InsnNode(Opcodes.IADD));
            case SUB -> r.add(new InsnNode(Opcodes.ISUB));
            case NEG -> { r.add(new InsnNode(Opcodes.POP)); r.add(new InsnNode(Opcodes.INEG)); }
            default -> {
                int jt = jumpTrue(op);
                if (unary(op)) r.add(new InsnNode(Opcodes.POP));
                if (nx != null && (nx.getOpcode() == Opcodes.IFNE || nx.getOpcode() == Opcodes.IFEQ)) {
                    JumpInsnNode j = (JumpInsnNode) nx;
                    int jop = nx.getOpcode() == Opcodes.IFNE ? jt : invert(jt);
                    r.add(new JumpInsnNode(jop, j.label));
                    il.remove(nx);
                } else {
                    LabelNode t = new LabelNode(), end = new LabelNode();
                    r.add(new JumpInsnNode(jt, t));
                    r.add(new InsnNode(Opcodes.ICONST_0));
                    r.add(new JumpInsnNode(Opcodes.GOTO, end));
                    r.add(t);
                    r.add(new InsnNode(Opcodes.ICONST_1));
                    r.add(end);
                }
            }
        }
        il.insert(mi, r);
        il.remove(mi);
    }

    /** Fold `const; const; if_icmpXX`, `const; ifXX`, `const; pop`. */
    static boolean foldConstants(MethodNode mn) {
        InsnList il = mn.instructions;
        boolean ch = false;
        for (AbstractInsnNode pop : il.toArray()) {
            if (pop.getOpcode() != Opcodes.POP) continue;
            AbstractInsnNode p = prevReal(pop);
            if (p != null && (intConst(p) != null || p.getOpcode() == Opcodes.ACONST_NULL
                    || (p.getOpcode() == Opcodes.LDC && !(((LdcInsnNode) p).cst instanceof Long || ((LdcInsnNode) p).cst instanceof Double)))) {
                il.remove(p); il.remove(pop); stat("const pop removed"); ch = true;
            }
        }
        for (AbstractInsnNode in = il.getFirst(); in != null; in = in.getNext()) {
            int op = in.getOpcode();
            if (in instanceof JumpInsnNode j && op >= Opcodes.IFEQ && op <= Opcodes.IF_ICMPLE) {
                AbstractInsnNode p1 = prevReal(in);
                Integer b = intConst(p1);
                if (b == null) continue;
                boolean take;
                AbstractInsnNode p2 = null;
                if (op <= Opcodes.IFLE) {
                    take = cmp(op - Opcodes.IFEQ, b, 0);
                } else {
                    p2 = prevReal(p1);
                    Integer a = intConst(p2);
                    if (a == null) continue;
                    take = cmp(op - Opcodes.IF_ICMPEQ, a, b);
                }
                il.remove(p1);
                if (p2 != null) il.remove(p2);
                if (take) il.set(j, new JumpInsnNode(Opcodes.GOTO, j.label));
                else { AbstractInsnNode prev = j.getPrevious(); il.remove(j); in = prev == null ? il.getFirst() : prev; }
                stat("opaque predicate folded"); ch = true;
            }
        }
        return ch;
    }

    static boolean cmp(int kind, int a, int b) {
        return switch (kind) { case 0 -> a == b; case 1 -> a != b; case 2 -> a < b; case 3 -> a >= b; case 4 -> a > b; default -> a <= b; };
    }

    /** remove instructions unreachable from entry */
    static boolean removeDead(MethodNode mn) {
        InsnList il = mn.instructions;
        if (il.size() == 0) return false;
        Set<AbstractInsnNode> seen = new HashSet<>();
        Deque<AbstractInsnNode> work = new ArrayDeque<>();
        work.add(il.getFirst());
        while (true) {
            while (!work.isEmpty()) {
                AbstractInsnNode n = work.pop();
                while (n != null && seen.add(n)) {
                    int op = n.getOpcode();
                    if (n instanceof JumpInsnNode j) {
                        work.add(j.label);
                        if (op == Opcodes.GOTO) break;
                    } else if (n instanceof TableSwitchInsnNode t) {
                        work.add(t.dflt); work.addAll(t.labels); break;
                    } else if (n instanceof LookupSwitchInsnNode t) {
                        work.add(t.dflt); work.addAll(t.labels); break;
                    } else if (op == Opcodes.ATHROW || (op >= Opcodes.IRETURN && op <= Opcodes.RETURN) || op == Opcodes.RET) break;
                    n = n.getNext();
                }
            }
            boolean added = false;
            for (TryCatchBlockNode tc : mn.tryCatchBlocks) {
                if (seen.contains(tc.handler)) continue;
                for (AbstractInsnNode n = tc.start; n != tc.end && n != null; n = n.getNext())
                    if (n.getOpcode() >= 0 && seen.contains(n)) { work.add(tc.handler); added = true; break; }
            }
            if (!added) break;
        }
        boolean ch = false;
        for (AbstractInsnNode n = il.getFirst(); n != null; ) {
            AbstractInsnNode nx = n.getNext();
            if (!seen.contains(n) && !(n instanceof LabelNode) && !(n instanceof LineNumberNode)) {
                il.remove(n); ch = true; stat("dead insn removed");
            }
            n = nx;
        }
        // drop try blocks with no real instructions / unreachable handlers
        mn.tryCatchBlocks.removeIf(tc -> {
            if (!seen.contains(tc.handler)) return true;
            for (AbstractInsnNode n = tc.start; n != tc.end && n != null; n = n.getNext())
                if (n.getOpcode() >= 0) return false;
            return true;
        });
        // goto next -> remove
        for (AbstractInsnNode n = il.getFirst(); n != null; ) {
            AbstractInsnNode nx = n.getNext();
            if (n.getOpcode() == Opcodes.GOTO) {
                AbstractInsnNode t = ((JumpInsnNode) n).label;
                AbstractInsnNode k = nx;
                while (k != null && k.getOpcode() < 0 && k != t) k = k.getNext();
                if (k == t) { il.remove(n); ch = true; }
            }
            n = nx;
        }
        if (mn.localVariables != null)
            mn.localVariables.removeIf(lv -> il.indexOf(lv.start) > il.indexOf(lv.end));
        return ch;
    }
}
