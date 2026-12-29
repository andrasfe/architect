import com.sun.source.tree.*;
import com.sun.source.util.*;

import javax.lang.model.element.*;
import javax.lang.model.util.*;
import javax.tools.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Facts of a set of Java files that a design pointer is computed from (architect's pointers.py,
 * DESIGN.md §18.10). Uses only the JDK's own compiler API, as Structure.java does.
 *
 * Reads file paths on stdin, one per line; args: the classpath to attribute against, and optionally
 * "partial" to go on when some code does not resolve. Prints
 * tab-separated lines, with \, tab and line ends escaped:
 *   M owner member kind access exported static final overrides line deprecated   a field, method or nested class
 *   R fromMember toMember                                             a use of a member of these files
 *   T owner text line                                                 a string literal
 *   E file                                                            partial only: a file with an error
 * Classes are named as in bytecode; a member is owner#name or owner#name(parameter types).
 */
public final class Facts {
    static Elements elements;
    static Types types;
    static Trees trees;
    static final Set<Element> ours = new HashSet<>();
    static final Set<String> lines = new LinkedHashSet<>();

    public static void main(String[] args) throws Exception {
        List<File> files = new ArrayList<>();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        for (String l; (l = in.readLine()) != null; ) if (!l.trim().isEmpty()) files.add(new File(l.trim()));
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fm = jc.getStandardFileManager(null, null, StandardCharsets.UTF_8);
        List<String> opts = new ArrayList<>(Arrays.asList("-proc:none", "-encoding", "UTF-8", "-Xlint:none", "-nowarn"));
        if (args.length > 0 && !args[0].isEmpty()) { opts.add("-cp"); opts.add(args[0]); }
        boolean partial = args.length > 1 && args[1].equals("partial");
        List<String> errors = new ArrayList<>();
        JavacTask task = (JavacTask) jc.getTask(null, fm, d -> {
            if (d.getKind() != Diagnostic.Kind.ERROR) return;
            if (partial && d.getSource() != null) print("E", new File(d.getSource().toUri()).getPath());
            else errors.add(String.valueOf(d));
        }, opts, null, fm.getJavaFileObjectsFromFiles(files));
        List<CompilationUnitTree> units = new ArrayList<>();
        for (CompilationUnitTree u : task.parse()) units.add(u);
        task.analyze();
        if (!errors.isEmpty()) {            // a use that does not resolve would make its target look unused
            for (String e : errors.subList(0, Math.min(20, errors.size()))) System.err.println(e);
            System.exit(3);
        }
        trees = Trees.instance(task);
        elements = task.getElements();
        types = task.getTypes();
        for (CompilationUnitTree u : units)
            for (Tree t : u.getTypeDecls()) {
                Element e = trees.getElement(new TreePath(new TreePath(u), t));
                if (e instanceof TypeElement) ours.add(e);
            }
        for (CompilationUnitTree u : units) new Scan(u).scan(u, null);
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8");
        for (String l : lines) out.println(l);
    }

    static void print(Object... fields) {
        StringBuilder b = new StringBuilder();
        for (Object f : fields)
            b.append(b.length() > 0 ? "\t" : "").append(String.valueOf(f).replace("\\", "\\\\").replace("\t", "\\t")
                                                        .replace("\n", "\\n").replace("\r", "\\r"));
        lines.add(b.toString());
    }

    static boolean isOurs(Element e) {
        Element top = null;
        for (; e != null && e.getKind() != ElementKind.PACKAGE; e = e.getEnclosingElement()) top = e;
        return ours.contains(top);
    }

    static String owner(Element e) { return elements.getBinaryName((TypeElement) e).toString(); }

    static String name(Element e) {
        if (e instanceof TypeElement) return owner(e);
        StringBuilder b = new StringBuilder(owner(e.getEnclosingElement())).append('#').append(e.getSimpleName());
        if (e instanceof ExecutableElement) {
            StringJoiner p = new StringJoiner(",", "(", ")");
            for (VariableElement v : ((ExecutableElement) e).getParameters()) p.add(types.erasure(v.asType()).toString());
            b.append(p);
        }
        return b.toString();
    }

    static boolean exported(Element e) {
        for (; e != null && e.getKind() != ElementKind.PACKAGE; e = e.getEnclosingElement())
            if (!e.getModifiers().contains(Modifier.PUBLIC) && !e.getModifiers().contains(Modifier.PROTECTED)) return false;
        return true;
    }

    static String access(Element e) {
        for (Modifier m : new Modifier[] {Modifier.PUBLIC, Modifier.PROTECTED, Modifier.PRIVATE})
            if (e.getModifiers().contains(m)) return m.toString();
        return "package";
    }

    static boolean overrides(Element e) {
        if (e.getKind() != ElementKind.METHOD) return false;
        TypeElement in = (TypeElement) e.getEnclosingElement();
        Deque<javax.lang.model.type.TypeMirror> todo = new ArrayDeque<>(types.directSupertypes(in.asType()));
        while (!todo.isEmpty()) {
            Element s = types.asElement(todo.pop());
            if (s == null) continue;                        // partial: a supertype that does not resolve
            for (Element x : s.getEnclosedElements())
                if (x.getKind() == ElementKind.METHOD && elements.overrides((ExecutableElement) e, (ExecutableElement) x, in)) return true;
            todo.addAll(types.directSupertypes(s.asType()));
        }
        return false;
    }

    static final class Scan extends TreePathScanner<Void, Void> {
        final CompilationUnitTree unit;
        final Deque<Element> in = new ArrayDeque<>();   // named classes and their members, innermost first

        Scan(CompilationUnitTree unit) { this.unit = unit; }

        long line(Tree t) { return unit.getLineMap().getLineNumber(trees.getSourcePositions().getStartPosition(unit, t)); }

        boolean written(Tree t) { return trees.getSourcePositions().getStartPosition(unit, t) >= 0
                                         && trees.getSourcePositions().getEndPosition(unit, t) >= 0; }

        /** A declaration directly in a named class: neither local nor in an anonymous class. */
        boolean member(Element e) { return e != null && !in.isEmpty() && in.peek() == e.getEnclosingElement(); }

        void declare(Element e, Tree t) {
            Element o = e.getEnclosingElement();
            print("M", o instanceof TypeElement ? owner(o) : owner(e), name(e), e.getKind(), access(e), exported(e),
                  e.getModifiers().contains(Modifier.STATIC), e.getModifiers().contains(Modifier.FINAL), overrides(e), line(t),
                  elements.isDeprecated(e));
        }

        void use(Element e) {
            if (e == null || in.isEmpty() || !isOurs(e)) return;
            if (e instanceof TypeElement ? ((TypeElement) e).getNestingKind().isNested() && elements.getBinaryName((TypeElement) e).length() == 0
                                         : !(e.getEnclosingElement() instanceof TypeElement)) return;
            print("R", name(in.peek()), name(e));
        }

        @Override public Void visitClass(ClassTree t, Void v) {
            Element e = trees.getElement(getCurrentPath());
            NestingKind n = e instanceof TypeElement ? ((TypeElement) e).getNestingKind() : NestingKind.LOCAL;
            if (n == NestingKind.ANONYMOUS || n == NestingKind.LOCAL) return super.visitClass(t, v);
            declare(e, t);
            in.push(e);
            super.visitClass(t, v);
            in.pop();
            return null;
        }

        @Override public Void visitMethod(MethodTree t, Void v) {
            Element e = trees.getElement(getCurrentPath());
            if (e == null || !written(t)) return null;          // a default constructor
            if (!member(e)) return super.visitMethod(t, v);
            declare(e, t);
            in.push(e);
            super.visitMethod(t, v);
            in.pop();
            return null;
        }

        @Override public Void visitVariable(VariableTree t, Void v) {
            Element e = trees.getElement(getCurrentPath());
            boolean field = e != null && (e.getKind() == ElementKind.FIELD || e.getKind() == ElementKind.ENUM_CONSTANT);
            if (!field || !member(e)) return super.visitVariable(t, v);
            declare(e, t);
            in.push(e);
            super.visitVariable(t, v);
            in.pop();
            return null;
        }

        @Override public Void visitAnnotation(AnnotationTree t, Void v) { return null; }

        @Override public Void visitIdentifier(IdentifierTree t, Void v) { use(trees.getElement(getCurrentPath())); return null; }

        @Override public Void visitMemberSelect(MemberSelectTree t, Void v) {
            use(trees.getElement(getCurrentPath()));
            return super.visitMemberSelect(t, v);
        }

        @Override public Void visitMemberReference(MemberReferenceTree t, Void v) {
            use(trees.getElement(getCurrentPath()));
            return super.visitMemberReference(t, v);
        }

        @Override public Void visitLiteral(LiteralTree t, Void v) {
            if (t.getKind() == Tree.Kind.STRING_LITERAL && !in.isEmpty()) {
                Element e = in.peek();
                print("T", owner(e instanceof TypeElement ? e : e.getEnclosingElement()), t.getValue(), line(t));
            }
            return null;
        }
    }
}
