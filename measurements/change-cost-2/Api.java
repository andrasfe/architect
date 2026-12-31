import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import javax.lang.model.element.Modifier;
import javax.tools.*;

/** Prints what a user of a library sees: its public and protected members with their Javadoc, no bodies and no private parts. {@code java Api.java SRC} */
public class Api {
    public static void main(String[] a) throws IOException {
        List<File> files;
        try (Stream<Path> s = Files.walk(Paths.get(a[0]))) {
            files = s.filter(p -> p.toString().endsWith(".java") && !p.endsWith("package-info.java")).sorted().map(Path::toFile).collect(Collectors.toList());
        }
        JavaCompiler c = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fm = c.getStandardFileManager(null, null, null);
        JavacTask t = (JavacTask) c.getTask(null, fm, d -> { }, List.of("-proc:none"), null, fm.getJavaFileObjectsFromFiles(files));
        DocTrees docs = DocTrees.instance(t);
        for (CompilationUnitTree u : t.parse()) {
            for (Tree d : u.getTypeDecls()) {
                if (d instanceof ClassTree) {
                    type(docs, u, (ClassTree) d, "", false);
                }
            }
        }
    }

    static boolean seen(ModifiersTree m) {
        return m.getFlags().contains(Modifier.PUBLIC) || m.getFlags().contains(Modifier.PROTECTED);
    }

    static void type(DocTrees docs, CompilationUnitTree u, ClassTree c, String in, boolean member) {
        if (!seen(c.getModifiers()) && !member) {
            return;
        }
        doc(docs, u, c, in);
        String kind = c.getKind() == Tree.Kind.INTERFACE ? "interface " : "class ";
        System.out.println(in + flags(c.getModifiers()) + kind + c.getSimpleName() + (c.getExtendsClause() == null ? "" : " extends " + c.getExtendsClause())
            + (c.getImplementsClause().isEmpty() ? "" : " implements " + c.getImplementsClause()) + " {");
        for (Tree m : c.getMembers()) {
            boolean all = c.getKind() == Tree.Kind.INTERFACE;
            if (m instanceof MethodTree && (all || seen(((MethodTree) m).getModifiers()))) {
                MethodTree x = (MethodTree) m;
                doc(docs, u, m, in + "    ");
                System.out.println(in + "    " + flags(x.getModifiers()) + (x.getReturnType() == null ? c.getSimpleName() : x.getReturnType() + " " + x.getName())
                    + "(" + x.getParameters().stream().map(p -> p.getType() + " " + p.getName()).collect(Collectors.joining(", ")) + ")"
                    + (x.getThrows().isEmpty() ? "" : " throws " + x.getThrows()) + ";\n");
            } else if (m instanceof VariableTree && (all || seen(((VariableTree) m).getModifiers()))) {
                VariableTree x = (VariableTree) m;
                doc(docs, u, m, in + "    ");
                System.out.println(in + "    " + flags(x.getModifiers()) + x.getType() + " " + x.getName()
                    + (x.getInitializer() instanceof LiteralTree ? " = " + x.getInitializer() : "") + ";\n");
            } else if (m instanceof ClassTree && seen(((ClassTree) m).getModifiers())) {
                type(docs, u, (ClassTree) m, in + "    ", true);
            }
        }
        System.out.println(in + "}\n");
    }

    static String flags(ModifiersTree m) {
        return m.getFlags().stream().map(f -> f + " ").collect(Collectors.joining()) + (m.getAnnotations().toString().contains("Deprecated") ? "@Deprecated " : "");
    }

    static void doc(DocTrees docs, CompilationUnitTree u, Tree t, String in) {
        String d = docs.getDocComment(docs.getPath(u, t));
        if (d != null) {
            System.out.println(in + "/**" + d.stripTrailing().replace("\n", "\n" + in + " *") + "\n" + in + " */");
        }
    }
}
