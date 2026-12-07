import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Dumps a one-line-per-class inventory: name | super | ifaces | flags | #f/#m | strings */
public class Inventory {
    public static void main(String[] a) throws Exception {
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(a[0]));
             PrintWriter out = new PrintWriter(new FileWriter(a[1]))) {
            ZipEntry e;
            while ((e = zin.getNextEntry()) != null) {
                if (!e.getName().endsWith(".class")) continue;
                ClassNode cn = new ClassNode();
                new ClassReader(zin.readAllBytes()).accept(cn, ClassReader.SKIP_FRAMES);
                List<String> strs = new ArrayList<>();
                for (MethodNode mn : cn.methods)
                    for (AbstractInsnNode in : mn.instructions)
                        if (in instanceof LdcInsnNode l && l.cst instanceof String s && strs.size() < 6) strs.add(s.length() > 60 ? s.substring(0, 60) : s);
                String kind = (cn.access & Opcodes.ACC_INTERFACE) != 0 ? "I" : (cn.access & Opcodes.ACC_ENUM) != 0 ? "E" : (cn.access & Opcodes.ACC_RECORD) != 0 ? "R" : (cn.access & Opcodes.ACC_ABSTRACT) != 0 ? "A" : "C";
                StringBuilder ann = new StringBuilder();
                if (cn.invisibleAnnotations != null) cn.invisibleAnnotations.forEach(x -> ann.append(x.desc).append(x.values));
                out.println(cn.name + " | " + kind + " | " + cn.superName + " | " + cn.interfaces + " | f" + cn.fields.size() + " m" + cn.methods.size() + " | " + ann + " | " + strs);
            }
        }
    }
}
