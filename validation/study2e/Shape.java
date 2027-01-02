import com.sun.source.tree.*;
import com.sun.source.util.JavacTask;
import javax.tools.*;
import java.util.*;

/** Shape FILE...: for each file, the declarations in it, sorted: what a restyling has to leave exactly as it is.
 *  Types with their kind, modifiers, type parameters and supertypes; fields with modifiers and type; methods and
 *  constructors with modifiers, type parameters, return type, parameter types and throws; initializer blocks.
 *  Only parses: half a commit does not compile. Annotations, parameter names, bodies and comments are left out. */
public final class Shape {
    public static void main(String[] a) throws Exception {
        JavaCompiler c = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fm = c.getStandardFileManager(null, null, null);
        boolean[] broken = {false};
        JavacTask t = (JavacTask) c.getTask(null, fm, d -> { if (d.getKind() == Diagnostic.Kind.ERROR) broken[0] = true; }, List.of("-proc:none"), null, fm.getJavaFileObjects(a));
        Iterable<? extends CompilationUnitTree> units = t.parse();
        if (broken[0]) System.exit(1);                 // a file that does not parse has no shape
        for (CompilationUnitTree u : units) {
            List<String> out = new ArrayList<>();
            out.add("package " + u.getPackageName());
            for (Tree d : u.getTypeDecls()) type(d, "", out);
            System.out.println("FILE " + u.getSourceFile().toUri().getPath());
            for (String s : out) System.out.println(s.replaceAll("\\s+", " "));
        }
    }

    static String mods(ModifiersTree m) { return new TreeSet<>(m.getFlags().stream().map(Object::toString).toList()).toString(); }

    static void type(Tree d, String in, List<String> out) {
        if (!(d instanceof ClassTree k)) return;
        String name = in + k.getSimpleName();
        List<String> members = new ArrayList<>(), nested = new ArrayList<>();
        for (Tree m : k.getMembers()) {
            if (m instanceof MethodTree x) {
                List<String> ps = new ArrayList<>();
                for (VariableTree p : x.getParameters()) ps.add(String.valueOf(p.getType()));
                members.add(" method " + mods(x.getModifiers()) + " " + x.getTypeParameters() + " " + x.getReturnType() + " " + x.getName() + ps + " throws " + x.getThrows());
            } else if (m instanceof VariableTree v) members.add(" field " + mods(v.getModifiers()) + " " + v.getType() + " " + v.getName());
            else if (m instanceof ClassTree) type(m, name + ".", nested);
            else if (m instanceof BlockTree b) members.add(" initializer " + (b.isStatic() ? "static" : ""));
        }
        Collections.sort(members);
        out.add(k.getKind() + " " + mods(k.getModifiers()) + " " + name + k.getTypeParameters() + " extends " + k.getExtendsClause() + " implements " + k.getImplementsClause());
        out.addAll(members);
        out.addAll(nested);
    }
}
