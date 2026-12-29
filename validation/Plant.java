import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.tools.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/** Enumerates edits of a source tree that keep its behaviour (DESIGN.md §18.11): D_* make the design worse
 *  in a known way, N_* leave it as good as it was. args: the source root. stdout: one JSON object per candidate:
 *  {"op":..,"site":..,"edits":[[file,start,end,text]..],"new":{file:text},"del":[file],"ren":[[old,new]]} */
public final class Plant {
    static Trees trees; static SourcePositions sp; static Map<CompilationUnitTree,String> txt = new HashMap<>();
    static List<CompilationUnitTree> units = new ArrayList<>();
    record Ed(CompilationUnitTree u, long s, long e, String t) {}
    record Ref(CompilationUnitTree u, TreePath p, Element e, long nameStart, long nameEnd, boolean qualified) {}
    static List<Ref> refs = new ArrayList<>();
    static List<TreePath> methods = new ArrayList<>(), classes = new ArrayList<>(), vars = new ArrayList<>();
    static int n = 0;

    static long st(CompilationUnitTree u, Tree t) { return sp.getStartPosition(u, t); }
    static long en(CompilationUnitTree u, Tree t) { return sp.getEndPosition(u, t); }
    static String src(CompilationUnitTree u, Tree t) { return txt.get(u).substring((int) st(u, t), (int) en(u, t)); }
    static String q(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) switch (c) { case '"': b.append("\\\""); break; case '\\': b.append("\\\\"); break; case '\n': b.append("\\n"); break;
            case '\t': b.append("\\t"); break; case '\r': b.append("\\r"); break; default: if (c < 32) b.append(String.format("\\u%04x", (int) c)); else b.append(c); }
        return b.append('"').toString();
    }
    static String f(CompilationUnitTree u) { return u.getSourceFile().toUri().getPath(); }
    static void emit(String op, String site, List<Ed> eds, Map<String,String> nw, List<String> del) {
        System.out.println("{\"op\":" + q(op) + ",\"site\":" + q(site) + ",\"edits\":[" + eds.stream().map(x -> "[" + q(f(x.u)) + "," + x.s + "," + x.e + "," + q(x.t) + "]").collect(Collectors.joining(","))
            + "],\"new\":{" + nw.entrySet().stream().map(x -> q(x.getKey()) + ":" + q(x.getValue())).collect(Collectors.joining(",")) + "},\"del\":[" + del.stream().map(Plant::q).collect(Collectors.joining(",")) + "]}");
    }
    static TypeElement top(Element e) { while (e != null && !(e.getEnclosingElement() instanceof PackageElement)) e = e.getEnclosingElement(); return (TypeElement) e; }
    static boolean priv(Element e) { return e.getModifiers().contains(Modifier.PRIVATE); }
    static boolean stat(Element e) { return e.getModifiers().contains(Modifier.STATIC); }
    static boolean hidden(Element m) { // not published: private/package-private member, or member of a non-public class
        if (priv(m)) return true;
        for (Element e = m; e != null && !(e instanceof PackageElement); e = e.getEnclosingElement())
            if (!e.getModifiers().contains(Modifier.PUBLIC) && !e.getModifiers().contains(Modifier.PROTECTED)) return true;
        return false;
    }
    static int stmts(Tree t) { int[] c = {0}; new TreeScanner<Void,Void>() { public Void scan(Tree x, Void v) { if (x instanceof StatementTree && !(x instanceof BlockTree)) c[0]++; return super.scan(x, v); } }.scan(t, null); return c[0]; }
    static CompilationUnitTree unitOf(TypeElement t) { TreePath p = trees.getPath(t); return p == null ? null : p.getCompilationUnit(); }
    static boolean inside(Tree outer, TreePath p) { for (; p != null; p = p.getParentPath()) if (p.getLeaf() == outer) return true; return false; }
    static boolean overrides(ExecutableElement m) { return m.getAnnotation(Override.class) != null; }
    static Map<TypeElement,Set<TypeElement>> deps = new HashMap<>();
    static boolean reach(TypeElement a, TypeElement b) { Set<TypeElement> seen = new HashSet<>(); Deque<TypeElement> d = new ArrayDeque<>(List.of(a));
        while (!d.isEmpty()) { TypeElement x = d.pop(); if (x == b) return true; if (seen.add(x)) d.addAll(deps.getOrDefault(x, Set.of())); } return false; }

    public static void main(String[] a) throws Exception {
        List<File> fs; try (Stream<Path> w = Files.walk(Path.of(a[0]))) { fs = w.filter(p -> p.toString().endsWith(".java") && !p.endsWith("package-info.java")).sorted().map(Path::toFile).toList(); }
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler(); StandardJavaFileManager fm = jc.getStandardFileManager(null, null, null);
        JavacTask task = (JavacTask) jc.getTask(null, fm, d -> {}, List.of("-proc:none", "-nowarn"), null, fm.getJavaFileObjectsFromFiles(fs));
        for (CompilationUnitTree u : task.parse()) { units.add(u); txt.put(u, u.getSourceFile().getCharContent(true).toString()); }
        task.analyze(); trees = Trees.instance(task); sp = trees.getSourcePositions();
        for (CompilationUnitTree u : units) new TreePathScanner<Void,Void>() {
            void ref(TreePath p, long s, long e, boolean ql) { Element el = trees.getElement(p); if (el != null && s >= 0 && !(p.getLeaf() instanceof MethodTree)) refs.add(new Ref(u, p, el, s, e, ql)); }
            public Void visitIdentifier(IdentifierTree t, Void v) { long s = st(u, t); if (s >= 0 && txt.get(u).startsWith(t.getName().toString(), (int) s) && inSrc(getCurrentPath())) ref(getCurrentPath(), s, s + t.getName().length(), false); return super.visitIdentifier(t, v); }
            boolean inSrc(TreePath p) { return st(u, p.getLeaf()) >= 0; }
            public Void visitMemberSelect(MemberSelectTree t, Void v) { long e = en(u, t); if (e > 0) ref(getCurrentPath(), e - t.getIdentifier().length(), e, true); return super.visitMemberSelect(t, v); }
            public Void visitMemberReference(MemberReferenceTree t, Void v) { long e = en(u, t); ref(getCurrentPath(), e - t.getName().length(), e, true); return super.visitMemberReference(t, v); }
            public Void visitMethod(MethodTree t, Void v) { if (en(u, t) > 0 && trees.getElement(getCurrentPath()) != null) methods.add(getCurrentPath()); return super.visitMethod(t, v); }
            public Void visitClass(ClassTree t, Void v) { classes.add(getCurrentPath()); return super.visitClass(t, v); }
            public Void visitVariable(VariableTree t, Void v) { vars.add(getCurrentPath()); return super.visitVariable(t, v); }
        }.scan(u, null);
        for (Ref r : refs) { TreePath cp = r.p; Element host = null; for (TreePath p = r.p; p != null; p = p.getParentPath()) if (p.getLeaf() instanceof ClassTree) host = trees.getElement(p);
            if (host == null) continue; TypeElement h = top(host); Element e = r.e; if (e instanceof PackageElement) continue; TypeElement t; try { t = top(e); } catch (Exception x) { continue; } if (t != null && unitOf(t) != null && t != h) deps.computeIfAbsent(h, k -> new HashSet<>()).add(t); }
        dup(); forward(); misplace(); inline(); expose(); magic(); nest(); gateway();
        loosen(); leftover(); retype();
        renameLocals(); renamePrivate(); renameTypes(); reorder();
    }
    static List<Ref> refsTo(Element e) { return refs.stream().filter(r -> r.e.equals(e)).toList(); }
    static long docStart(CompilationUnitTree u, Tree t) { // start including the javadoc
        String s = txt.get(u); int p = (int) st(u, t), k = p; while (k > 0 && Character.isWhitespace(s.charAt(k - 1))) k--;
        if (k > 1 && s.startsWith("*/", k - 2)) { int d = s.lastIndexOf("/*", k); if (d >= 0) p = d; } return p; }

    static String doc(CompilationUnitTree u, Tree m) { String d = txt.get(u).substring((int) docStart(u, m), (int) st(u, m)).strip(); return d.isEmpty() ? "" : d + "\n    "; }
    // --- defects
    static void dup() { for (TreePath p : methods) { MethodTree m = (MethodTree) p.getLeaf(); ExecutableElement e = (ExecutableElement) trees.getElement(p); CompilationUnitTree u = p.getCompilationUnit();
            if (e.getKind() != ElementKind.METHOD || !hidden(e) || m.getBody() == null || overrides(e) || stmts(m.getBody()) < 4 || (!priv(e) && !stat(e))) continue;
            List<Ref> rs = refsTo(e).stream().filter(r -> !inside(m, r.p)).toList(); if (rs.size() < 2) continue;
            List<Ed> ed = new ArrayList<>(); String nm = m.getName() + "Again"; String t = src(u, m); int i = t.indexOf(m.getName() + "(");
            if (i < 0) continue; ed.add(new Ed(u, en(u, m), en(u, m), "\n\n    " + doc(u, m) + t.substring(0, i) + nm + t.substring(i + m.getName().length()) + "\n"));
            for (int k = 1; k < rs.size(); k += 2) ed.add(new Ed(rs.get(k).u, rs.get(k).nameStart, rs.get(k).nameEnd, nm)); emit("D_duplicate", top(e) + "." + e, ed, Map.of(), List.of()); } }
    static void forward() { for (TreePath p : methods) { MethodTree m = (MethodTree) p.getLeaf(); ExecutableElement e = (ExecutableElement) trees.getElement(p); CompilationUnitTree u = p.getCompilationUnit();
            if (e.getKind() != ElementKind.METHOD || !hidden(e) || m.getBody() == null || overrides(e) || stmts(m.getBody()) < 2 || (!priv(e) && !stat(e))) continue;
            List<Ref> rs = refsTo(e).stream().filter(r -> !inside(m, r.p)).toList(); if (rs.isEmpty()) continue;
            String nm = m.getName() + "Step", t = src(u, m); int i = t.indexOf(m.getName() + "("), b = (int) (st(u, m.getBody()) - st(u, m)); if (i < 0) continue;
            String call = m.getName() + "(" + m.getParameters().stream().map(x -> x.getName().toString()).collect(Collectors.joining(", ")) + ");";
            List<Ed> ed = new ArrayList<>(); ed.add(new Ed(u, en(u, m), en(u, m), "\n\n    " + doc(u, m) + t.substring(0, i) + nm + t.substring(i + m.getName().length(), b) + "{\n        " + (e.getReturnType().getKind() == TypeKind.VOID ? "" : "return ") + call + "\n    }\n"));
            for (Ref r : rs) ed.add(new Ed(r.u, r.nameStart, r.nameEnd, nm)); emit("D_forwarder", top(e) + "." + e, ed, Map.of(), List.of()); } }
    static void misplace() { for (TreePath p : methods) { MethodTree m = (MethodTree) p.getLeaf(); ExecutableElement e = (ExecutableElement) trees.getElement(p); CompilationUnitTree u = p.getCompilationUnit(); TypeElement L = top(e);
            if (e.getKind() != ElementKind.METHOD || !hidden(e) || !stat(e) || m.getBody() == null || e.getEnclosingElement() != L || stmts(m.getBody()) < 2) continue;
            List<Ref> rs = refsTo(e).stream().filter(r -> !inside(m, r.p)).toList(); if (rs.isEmpty() || rs.stream().noneMatch(r -> r.u == u)) continue;
            for (TypeElement H : deps.keySet().stream().sorted(Comparator.comparing(Object::toString)).toList()) { if (H == L || !deps.get(H).contains(L) || H.getKind() != ElementKind.CLASS || deps.getOrDefault(L, Set.of()).contains(H)) continue;
                CompilationUnitTree hu = unitOf(H); ClassTree ht = trees.getTree(H); long s = docStart(u, m), end = en(u, m); String base = txt.get(u); List<Ed> in = new ArrayList<>(), ed = new ArrayList<>(); Set<Element> widen = new HashSet<>(); Set<String> names = new HashSet<>();
                for (Ref r : refs) if (r.u == u && inside(m, r.p)) { if (!r.qualified) names.add(r.e.getSimpleName().toString()); if (r.e.getEnclosingElement() == L && !r.e.equals(e) && !r.qualified && !(r.e instanceof TypeParameterElement)) in.add(new Ed(u, r.nameStart, r.nameEnd, L.getSimpleName() + "." + r.e.getSimpleName())); if (r.e.getEnclosingElement() == L && priv(r.e)) widen.add(r.e); }
                StringBuilder b = new StringBuilder(base.substring((int) s, (int) end)); in.sort((x, y) -> Long.compare(y.s, x.s)); for (Ed x : in) b.replace((int) (x.s - s), (int) (x.e - s), x.t);
                String mt = b.toString(); int sig = (int) (st(u, m) - s); mt = mt.substring(0, sig) + mt.substring(sig).replaceFirst("^private ", "");
                ed.add(new Ed(u, s, end, "")); ed.add(new Ed(hu, en(hu, ht) - 1, en(hu, ht) - 1, "\n    " + mt + "\n"));
                boolean ok = true; for (Element w : widen) { Tree wt = trees.getTree(w); String x = src(u, wt); int k = x.indexOf("private "); if (k < 0 || k > 60) { ok = false; break; } ed.add(new Ed(u, st(u, wt) + k, st(u, wt) + k + 8, "")); }
                for (Ref r : rs) { if (r.u == hu) { if (r.qualified && r.p.getLeaf() instanceof MemberSelectTree ms) ed.add(new Ed(r.u, st(r.u, ms), en(r.u, ms), "" + m.getName())); else ok = false; } else if (r.p.getLeaf() instanceof MemberSelectTree ms) ed.add(new Ed(r.u, st(r.u, ms), en(r.u, ms), H.getSimpleName() + "." + m.getName())); else if (!r.qualified) ed.add(new Ed(r.u, r.nameStart, r.nameEnd, H.getSimpleName() + "." + m.getName())); else ok = false; }
                if (!ok) continue; Set<String> have = new HashSet<>(); for (ImportTree it : hu.getImports()) have.add(it.getQualifiedIdentifier().toString()); StringBuilder im = new StringBuilder();
                for (ImportTree it : u.getImports()) { String qn = it.getQualifiedIdentifier().toString(); if (names.contains(qn.substring(qn.lastIndexOf('.') + 1)) && !have.contains(qn)) im.append("import ").append(it.isStatic() ? "static " : "").append(qn).append(";\n"); }
                if (im.length() > 0) { long at = hu.getImports().isEmpty() ? en(hu, hu.getPackage()) : st(hu, hu.getImports().get(0)); ed.add(new Ed(hu, at, at, hu.getImports().isEmpty() ? "\n\n" + im : im.toString())); }
                emit("D_misplaced", L.getSimpleName() + "." + e + "->" + H.getSimpleName(), ed, Map.of(), List.of()); } } }
    static void inline() { for (TreePath p : methods) { MethodTree m = (MethodTree) p.getLeaf(); ExecutableElement e = (ExecutableElement) trees.getElement(p); CompilationUnitTree u = p.getCompilationUnit();
            if (e.getKind() != ElementKind.METHOD || !(priv(e) || (stat(e) && hidden(e))) || m.getBody() == null || overrides(e) || stmts(m.getBody()) < 3 || !m.getTypeParameters().isEmpty() || e.isVarArgs()) continue;
            List<Ref> rs = refsTo(e); if (rs.size() != 1) continue; Ref r = rs.get(0); if (r.u != u || r.qualified) continue; TreePath ip = r.p.getParentPath(); if (!(ip.getLeaf() instanceof MethodInvocationTree inv) || inside(m, r.p)) continue;
            Tree sttm = ip.getParentPath().getLeaf(); boolean ret = sttm instanceof ReturnTree, ex = sttm instanceof ExpressionStatementTree && ip.getParentPath().getParentPath().getLeaf() instanceof BlockTree; if (!ret && !ex) continue;
            int[] rets = {0}; new TreeScanner<Void,Void>() { public Void visitReturn(ReturnTree t, Void v) { rets[0]++; return null; } public Void visitLambdaExpression(LambdaExpressionTree t, Void v) { return null; } public Void visitClass(ClassTree t, Void v) { return null; } }.scan(m.getBody(), null); if (ex && rets[0] > 0) continue;
            TreePath cm = ip; while (cm != null && !(cm.getLeaf() instanceof MethodTree) && !(cm.getLeaf() instanceof LambdaExpressionTree) && !(cm.getLeaf() instanceof ClassTree)) cm = cm.getParentPath(); if (cm == null || !(cm.getLeaf() instanceof MethodTree)) continue; MethodTree caller = (MethodTree) cm.getLeaf();
            if (((MethodTree) caller).getModifiers().getFlags().contains(Modifier.STATIC) != stat(e) && !stat(e)) continue; if (trees.getElement(cm).getEnclosingElement() != e.getEnclosingElement()) continue;
            Set<String> loc = new HashSet<>(); for (TreePath v : vars) if (inside(caller, v)) loc.add(((VariableTree) v.getLeaf()).getName().toString()); boolean cap = false; for (Ref x : refs) if (x.u == u && !x.qualified && inside(m.getBody(), x.p) && x.e.getKind().isField() && loc.contains(x.e.getSimpleName().toString())) cap = true; if (cap) continue;
            StringBuilder b = new StringBuilder("{\n"); for (int i = 0; i < inv.getArguments().size(); i++) { String at = src(u, inv.getArguments().get(i)); VariableTree v = m.getParameters().get(i); if (!at.equals(v.getName().toString())) b.append("            final ".replace("final ", src(u, v).contains("final ") ? "final " : "")).append(src(u, v.getType())).append(' ').append(v.getName()).append(" = ").append(at).append(";\n"); }
            String body = src(u, m.getBody()); b.append(body.substring(1)); List<Ed> ed = new ArrayList<>(); String bt = b.toString(); if (ip.getParentPath().getParentPath().getLeaf() instanceof BlockTree) { bt = bt.substring(1, bt.lastIndexOf('}')).strip(); } ed.add(new Ed(u, st(u, sttm), en(u, sttm), bt)); ed.add(new Ed(u, docStart(u, m), en(u, m), "")); emit("D_inlined", top(e) + "." + e, ed, Map.of(), List.of()); } }
    static void expose() { for (TreePath c : classes) { Element e = trees.getElement(c); if (!(e instanceof TypeElement) || e.getSimpleName().length() == 0) continue; CompilationUnitTree u = c.getCompilationUnit(); List<Ed> ed = new ArrayList<>();
            for (Tree t : ((ClassTree) c.getLeaf()).getMembers()) if (t instanceof VariableTree v) { Element fe = trees.getElement(new TreePath(c, t)); if (fe == null || !priv(fe) || stat(fe)) continue; String x = src(u, t); int k = x.indexOf("private "); if (k < 0) continue; int z = x.startsWith("private final ", k) ? 14 : 8; ed.add(new Ed(u, st(u, t) + k, st(u, t) + k + z, "")); }
            if (ed.size() >= 1) emit("D_exposed", e.toString(), ed, Map.of(), List.of()); } }
    static void magic() { for (TreePath p : vars) { VariableTree v = (VariableTree) p.getLeaf(); Element e = trees.getElement(p); if (e == null || e.getKind() != ElementKind.FIELD || !hidden(e) || !stat(e) || !e.getModifiers().contains(Modifier.FINAL) || !(v.getInitializer() instanceof LiteralTree lt) || lt.getKind() == Tree.Kind.NULL_LITERAL || lt.getKind() == Tree.Kind.BOOLEAN_LITERAL) continue; CompilationUnitTree u = p.getCompilationUnit();
            if (e.getSimpleName().contentEquals("serialVersionUID")) continue; List<Ref> rs = refsTo(e); if (rs.size() < 2) continue; List<Ed> ed = new ArrayList<>(); ed.add(new Ed(u, docStart(u, v), en(u, v), "")); for (Ref r : rs) { Tree t = r.p.getLeaf(); ed.add(new Ed(r.u, st(r.u, t), en(r.u, t), src(u, lt))); } emit("D_magic", top(e) + "." + e, ed, Map.of(), List.of()); } }
    static void nest() { for (TreePath c : classes) { Element e = trees.getElement(c); if (!(e instanceof TypeElement X) || !(e.getEnclosingElement() instanceof PackageElement) || X.getModifiers().contains(Modifier.PUBLIC) || X.getKind() != ElementKind.CLASS) continue; CompilationUnitTree u = c.getCompilationUnit(); if (u.getTypeDecls().size() != 1) continue;
            for (TypeElement H : deps.keySet().stream().sorted(Comparator.comparing(Object::toString)).toList()) { if (H == X || !deps.get(H).contains(X) || H.getKind() != ElementKind.CLASS) continue; CompilationUnitTree hu = unitOf(H); ClassTree ht = trees.getTree(H); String t = txt.get(u).substring((int) docStart(u, c.getLeaf()), (int) en(u, c.getLeaf())); int k = t.indexOf("class " + X.getSimpleName()); int m0 = (int) (st(u, c.getLeaf()) - docStart(u, c.getLeaf()));
                t = t.substring(0, m0) + "static " + t.substring(m0); List<Ed> ed = new ArrayList<>(); ed.add(new Ed(hu, en(hu, ht) - 1, en(hu, ht) - 1, "\n    " + t.replace("\n", "\n    ") + "\n")); Set<String> have = new HashSet<>(); for (ImportTree it : hu.getImports()) have.add(it.getQualifiedIdentifier().toString()); StringBuilder im = new StringBuilder(); for (ImportTree it : u.getImports()) if (!have.contains(it.getQualifiedIdentifier().toString())) im.append(src(u, it)).append("\n");
                if (im.length() > 0) { long at = hu.getImports().isEmpty() ? en(hu, hu.getPackage()) : st(hu, hu.getImports().get(0)); ed.add(new Ed(hu, at, at, hu.getImports().isEmpty() ? "\n\n" + im : im.toString())); }
                Set<CompilationUnitTree> users = new LinkedHashSet<>(); for (Ref r : refsTo(X)) if (r.u != u && r.u != hu) users.add(r.u); for (CompilationUnitTree w : users) { long at = w.getImports().isEmpty() ? en(w, w.getPackage()) : st(w, w.getImports().get(0)); String l = "import " + H.getQualifiedName() + "." + X.getSimpleName() + ";\n"; ed.add(new Ed(w, at, at, w.getImports().isEmpty() ? "\n\n" + l : l)); }
                emit("D_nested", X.getSimpleName() + " into " + H.getSimpleName(), ed, Map.of(), List.of(f(u))); } } }
    static void gateway() { for (TreePath c : classes) { Element e = trees.getElement(c); if (!(e instanceof TypeElement S) || !(e.getEnclosingElement() instanceof PackageElement) || S.getKind() != ElementKind.CLASS) continue; CompilationUnitTree u = c.getCompilationUnit(); List<Ed> ed = new ArrayList<>(); StringBuilder b = new StringBuilder(); String g = S.getSimpleName() + "Gateway"; int k = 0; Set<String> names = new HashSet<>();
            for (Tree t : ((ClassTree) c.getLeaf()).getMembers()) if (t instanceof MethodTree m) { ExecutableElement me = (ExecutableElement) trees.getElement(new TreePath(c, t)); if (me == null || !stat(me) || priv(me) || me.getKind() != ElementKind.METHOD || me.isVarArgs()) continue; List<Ref> rs = refsTo(me).stream().filter(r -> r.u != u && r.p.getLeaf() instanceof MemberSelectTree).toList(); if (rs.isEmpty()) continue; k++;
                String ms = src(u, m); int z = ms.indexOf(m.getName() + "("); int bs = (int) (st(u, m.getBody()) - st(u, m)); String types = m.getTypeParameters().isEmpty() ? "" : "<" + m.getTypeParameters().stream().map(x -> src(u, x)).collect(Collectors.joining(", ")) + "> "; b.append("\n    " + doc(u, m) + "static ").append(types).append(src(u, m.getReturnType())).append(' ').append(ms, z, bs).append("{\n        ").append(me.getReturnType().getKind() == TypeKind.VOID ? "" : "return ").append(S.getSimpleName()).append('.').append(m.getName()).append("(").append(m.getParameters().stream().map(x -> x.getName().toString()).collect(Collectors.joining(", "))).append(");\n    }\n");
                for (String w : ms.substring(0, bs).split("\\W+")) names.add(w); for (Ref r : rs) ed.add(new Ed(r.u, st(r.u, r.p.getLeaf()), r.nameEnd, g + "." + m.getName())); }
            if (k == 0) continue; StringBuilder im = new StringBuilder(); for (ImportTree it : u.getImports()) { String qn = it.getQualifiedIdentifier().toString(); if (names.contains(qn.substring(qn.lastIndexOf('.') + 1))) im.append(src(u, it)).append("\n"); }
            String file = Path.of(f(u)).getParent().resolve(g + ".java").toString(); emit("D_middleman", S.getSimpleName().toString(), ed, Map.of(file, "package " + u.getPackageName() + ";\n\n" + im + "\n/** Gives access to " + S.getSimpleName() + ". */\nfinal class " + g + " {\n    private " + g + "() {\n        // not to be made\n    }\n" + b + "}\n"), List.of()); } }

    // --- defects for the design pointers: an immutable class made mutable, a constant left behind, a text written again
    static void loosen() { for (TreePath c : classes) { Element e = trees.getElement(c); if (!(e instanceof TypeElement) || e.getSimpleName().length() == 0 || e.getKind() != ElementKind.CLASS) continue; CompilationUnitTree u = c.getCompilationUnit(); List<Ed> ed = new ArrayList<>(); boolean all = true;
            for (Tree t : ((ClassTree) c.getLeaf()).getMembers()) if (t instanceof VariableTree) { Element fe = trees.getElement(new TreePath(c, t)); if (fe == null || stat(fe)) continue; int k = src(u, t).indexOf("final "); if (!fe.getModifiers().contains(Modifier.FINAL) || k < 0) { all = false; break; } ed.add(new Ed(u, st(u, t) + k, st(u, t) + k + 6, "")); }
            if (all && !ed.isEmpty()) emit("D_loosened", e.toString(), ed, Map.of(), List.of()); } }
    static List<TreePath> tops() { return classes.stream().filter(c -> trees.getElement(c) instanceof TypeElement t && t.getEnclosingElement() instanceof PackageElement && t.getKind() == ElementKind.CLASS).toList(); }
    static Ed append(TreePath c, String member) { CompilationUnitTree u = c.getCompilationUnit(); long at = en(u, c.getLeaf()) - 1; return new Ed(u, at, at, "\n    " + member + "\n"); }
    static void leftover() { for (TreePath c : tops()) emit("D_leftover", trees.getElement(c).toString(), List.of(append(c, "/** A limit. */\n    static final int LEFT_BEHIND = 4711;")), Map.of(), List.of()); }
    static void retype() { List<TreePath> ts = tops(); for (int i = 0; i < ts.size(); i++) { TreePath c = ts.get(i), d = ts.get((i + 1) % ts.size()); CompilationUnitTree u = c.getCompilationUnit(); String[] text = {null};
            new TreeScanner<Void,Void>() { public Void visitAnnotation(AnnotationTree t, Void v) { return null; } public Void visitLiteral(LiteralTree t, Void v) { if (text[0] == null && t.getValue() instanceof String x && x.chars().anyMatch(Character::isLetter) && !txt.get(d.getCompilationUnit()).contains(src(u, t))) text[0] = src(u, t); return null; } }.scan(c.getLeaf(), null);
            if (text[0] != null && c != d) emit("D_retyped", trees.getElement(c) + " in " + trees.getElement(d), List.of(append(d, "/** A text. */\n    private static final String WRITTEN_AGAIN = " + text[0] + ";")), Map.of(), List.of()); } }

    // --- neutral
    static void ren(String op, String site, Collection<Element> es, String suffix, boolean files) { List<Ed> ed = new ArrayList<>(); Map<String,String> nw = new HashMap<>(); Set<Element> set = new HashSet<>(es); if (es.isEmpty()) return;
        for (Ref r : refs) if (set.contains(r.e)) ed.add(new Ed(r.u, r.nameStart, r.nameEnd, r.e.getSimpleName() + suffix));
        for (Element e : es) { TreePath p = trees.getPath(e); if (p == null) return; CompilationUnitTree u = p.getCompilationUnit(); String nm = e.getSimpleName().toString(); String s = txt.get(u); int from = (int) st(u, p.getLeaf()), at = -1; if (e.getKind() == ElementKind.METHOD) at = s.indexOf(nm + "(", from); else if (p.getLeaf() instanceof VariableTree v) { int o = v.getType() == null || st(u, v.getType()) < 0 || en(u, v.getType()) < 0 ? from : (int) en(u, v.getType()); java.util.regex.Matcher mm = java.util.regex.Pattern.compile("\\b" + nm + "\\b").matcher(s); at = mm.find(o) ? mm.start() : -1; } else { java.util.regex.Matcher mm = java.util.regex.Pattern.compile("\\bclass\\s+(" + nm + ")\\b").matcher(s); at = mm.find(from) ? mm.start(1) : -1; } if (at < 0) return; ed.add(new Ed(u, at, at + nm.length(), nm + suffix));
            if (files) { for (ExecutableElement k : javax.lang.model.util.ElementFilter.constructorsIn(e.getEnclosedElements())) { TreePath kp = trees.getPath(k); if (kp == null || en(u, kp.getLeaf()) < 0) continue; int ks = s.indexOf(nm + "(", (int) st(u, kp.getLeaf())); if (ks < 0 || ks > st(u, kp.getLeaf()) + 60) continue; ed.add(new Ed(u, ks, ks + nm.length(), nm + suffix)); } nw.put(f(u), "RENAME:" + f(u).replace("/" + nm + ".java", "/" + nm + suffix + ".java")); } }
        emit(op, site, new ArrayList<>(new LinkedHashSet<>(ed)), nw, List.of()); }
    static void renameLocals() { List<Element> es = new ArrayList<>(); for (TreePath p : vars) { Element e = trees.getElement(p); if (e != null && (e.getKind() == ElementKind.PARAMETER || e.getKind() == ElementKind.LOCAL_VARIABLE) && st(p.getCompilationUnit(), p.getLeaf()) >= 0 && en(p.getCompilationUnit(), p.getLeaf()) > 0) es.add(e); } ren2("N_rename_locals", es, "Value"); }
    static void ren2(String op, List<Element> es, String suffix) { List<Ed> ed = new ArrayList<>(); Set<Element> set = new HashSet<>(es); for (Ref r : refs) if (set.contains(r.e)) ed.add(new Ed(r.u, r.nameStart, r.nameEnd, r.e.getSimpleName() + suffix)); for (TreePath p : vars) { Element e = trees.getElement(p); if (e == null || !set.contains(e)) continue; CompilationUnitTree u = p.getCompilationUnit(); VariableTree v = (VariableTree) p.getLeaf(); int o = v.getType() == null || st(u, v.getType()) < 0 || en(u, v.getType()) < 0 ? (int) st(u, v) : (int) en(u, v.getType()); java.util.regex.Matcher mm = java.util.regex.Pattern.compile("\\b" + v.getName() + "\\b").matcher(txt.get(u)); if (mm.find(o)) ed.add(new Ed(u, mm.start(), mm.end(), v.getName() + suffix));
            }
        // keep @param tags in step
        for (TreePath p : methods) { MethodTree m = (MethodTree) p.getLeaf(); CompilationUnitTree u = p.getCompilationUnit(); int a = (int) docStart(u, m), b = (int) st(u, m); String s = txt.get(u); for (VariableTree v : m.getParameters()) { java.util.regex.Matcher mm = java.util.regex.Pattern.compile("@param\\s+(" + v.getName() + ")\\b").matcher(s); mm.region(a, Math.max(a, b)); while (mm.find()) ed.add(new Ed(u, mm.start(1), mm.end(1), v.getName() + suffix)); } }
        emit(op, "all", new ArrayList<>(new LinkedHashSet<>(ed)), Map.of(), List.of()); }
    static void renamePrivate() { List<Element> es = new ArrayList<>(); for (TreePath p : methods) { Element e = trees.getElement(p); if (e.getKind() == ElementKind.METHOD && priv(e) && !Set.of("readObject", "writeObject", "readResolve", "writeReplace").contains(e.getSimpleName().toString())) es.add(e); } ren("N_rename_private", "all", es, "Now", false); }
    static void renameTypes() { for (TreePath c : classes) { Element e = trees.getElement(c); if (e instanceof TypeElement && e.getEnclosingElement() instanceof PackageElement && !e.getModifiers().contains(Modifier.PUBLIC) && e.getKind() == ElementKind.CLASS) ren("N_rename_class", e.toString(), List.of(e), "Part", true); } }
    static void reorder() { List<Ed> ed = new ArrayList<>(); for (TreePath c : classes) { CompilationUnitTree u = c.getCompilationUnit(); if (!(trees.getElement(c) instanceof TypeElement te) || !(te.getEnclosingElement() instanceof PackageElement)) continue; List<Tree> ms = new ArrayList<>(); for (Tree t : ((ClassTree) c.getLeaf()).getMembers()) if (t instanceof MethodTree m && m.getReturnType() != null && en(u, t) > 0) ms.add(t);
            for (int i = 0; i < ms.size() / 2; i++) { Tree a = ms.get(i), b = ms.get(ms.size() - 1 - i); long as = docStart(u, a), bs = docStart(u, b); String s = txt.get(u); ed.add(new Ed(u, as, en(u, a), s.substring((int) bs, (int) en(u, b)))); ed.add(new Ed(u, bs, en(u, b), s.substring((int) as, (int) en(u, a)))); } } emit("N_reorder", "all", ed, Map.of(), List.of()); }
}
