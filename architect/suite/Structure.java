import com.sun.source.tree.*;
import com.sun.source.util.*;

import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;
import javax.tools.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Source measures of every method, constructor and initializer in a set of Java files
 * (architect's structure.py, DESIGN.md §17.14). Uses only the JDK's own compiler API
 * (com.sun.source), so architect gains no dependency.
 *
 * Reads file paths on stdin, one per line; args: the classpath to attribute against.
 * Prints one line per member: binaryClass TAB name(descriptor) TAB npath TAB cognitive TAB statements.
 *
 * npath: Nejmeh's NPath, counted as PMD's NPathComplexity rule counts it (saturates at 10^9).
 * cognitive: SonarSource's Cognitive Complexity (white paper, version 1.7).
 * statements: executable statements (no blocks, no declarations of classes), as Checkstyle's
 * ExecutableStatementCount counts them.
 * Lambdas, anonymous and local classes are measured as part of the member that contains them.
 */
public final class Structure {
    static final long CAP = 1_000_000_000L;

    public static void main(String[] args) throws Exception {
        List<File> files = new ArrayList<>();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        for (String l; (l = in.readLine()) != null; ) {
            if (!l.trim().isEmpty()) files.add(new File(l.trim()));
        }
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager fm = jc.getStandardFileManager(null, null, StandardCharsets.UTF_8);
        List<String> opts = new ArrayList<>(Arrays.asList("-proc:none", "-encoding", "UTF-8", "-Xlint:none", "-nowarn"));
        if (args.length > 0 && !args[0].isEmpty()) { opts.add("-cp"); opts.add(args[0]); }
        DiagnosticListener<JavaFileObject> quiet = d -> { };
        JavacTask task = (JavacTask) jc.getTask(null, fm, quiet, opts, null, fm.getJavaFileObjectsFromFiles(files));
        Iterable<? extends CompilationUnitTree> units = task.parse();
        task.analyze();
        Trees trees = Trees.instance(task);
        Elements elements = task.getElements();
        Types types = task.getTypes();
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8");
        List<String> lines = new ArrayList<>();
        for (CompilationUnitTree unit : units) {
            new TreePathScanner<Void, Void>() {
                @Override
                public Void visitClass(ClassTree ct, Void v) {
                    TreePath here = getCurrentPath();
                    Element ce = trees.getElement(here);
                    if (!(ce instanceof TypeElement) || ((TypeElement) ce).getNestingKind() == NestingKind.ANONYMOUS
                            || ((TypeElement) ce).getNestingKind() == NestingKind.LOCAL) {
                        return null;                 // measured with the member that contains it
                    }
                    String bin = elements.getBinaryName((TypeElement) ce).toString();
                    int init = 0, clinit = 0;
                    long ipath = 1, spath = 1;
                    int icog = 0, scog = 0, ist = 0, sst = 0;
                    for (Tree m : ct.getMembers()) {
                        TreePath mp = new TreePath(here, m);
                        if (m instanceof MethodTree) {
                            MethodTree mt = (MethodTree) m;
                            Element me = trees.getElement(mp);
                            if (!(me instanceof ExecutableElement) || mt.getBody() == null) continue;
                            String sig = sig((ExecutableElement) me, elements, types);
                            Measure ms = new Measure(me, trees, mp);
                            long np = ms.npath(mt.getBody());
                            int cog = ms.cognitive(mt.getBody(), 0);
                            int st = ms.statements(mt.getBody());
                            lines.add(bin + "\t" + sig + "\t" + np + "\t" + cog + "\t" + st);
                        } else if (m instanceof BlockTree) {
                            BlockTree b = (BlockTree) m;
                            Measure ms = new Measure(null, trees, mp);
                            if (b.isStatic()) { clinit++; spath = mul(spath, ms.npath(b)); scog += ms.cognitive(b, 0); sst += ms.statements(b); }
                            else { init++; ipath = mul(ipath, ms.npath(b)); icog += ms.cognitive(b, 0); ist += ms.statements(b); }
                        } else if (m instanceof ClassTree) {
                            scan(mp, null);
                        }
                    }
                    if (clinit > 0) lines.add(bin + "\t<clinit>()V\t" + spath + "\t" + scog + "\t" + sst);
                    return null;
                }
            }.scan(new TreePath(unit), null);
        }
        Collections.sort(lines);
        for (String l : lines) out.println(l);
    }

    static long mul(long a, long b) { return (a > 0 && b > CAP / a) ? CAP : Math.min(CAP, a * b); }
    static long add(long a, long b) { return Math.min(CAP, a + b); }

    static String sig(ExecutableElement e, Elements el, Types ty) {
        StringBuilder sb = new StringBuilder();
        String name = e.getKind() == ElementKind.CONSTRUCTOR ? "<init>" : e.getSimpleName().toString();
        sb.append(name).append('(');
        for (VariableElement p : e.getParameters()) sb.append(desc(ty.erasure(p.asType()), el, ty));
        sb.append(')').append(e.getKind() == ElementKind.CONSTRUCTOR ? "V" : desc(ty.erasure(e.getReturnType()), el, ty));
        return sb.toString();
    }

    static String desc(TypeMirror t, Elements el, Types ty) {
        switch (t.getKind()) {
            case BOOLEAN: return "Z";
            case BYTE: return "B";
            case CHAR: return "C";
            case SHORT: return "S";
            case INT: return "I";
            case LONG: return "J";
            case FLOAT: return "F";
            case DOUBLE: return "D";
            case VOID: return "V";
            case ARRAY: return "[" + desc(ty.erasure(((ArrayType) t).getComponentType()), el, ty);
            case DECLARED:
                return "L" + el.getBinaryName((TypeElement) ((DeclaredType) t).asElement()).toString().replace('.', '/') + ";";
            case TYPEVAR: return desc(ty.erasure(t), el, ty);
            default: return "Ljava/lang/Object;";      // an unresolved type: attribution failed
        }
    }

    /** The three measures of one member's body. */
    static final class Measure {
        final Element self;
        final Trees trees;
        final TreePath root;

        Measure(Element self, Trees trees, TreePath root) { this.self = self; this.trees = trees; this.root = root; }

        // ------------------------------------------------ NPath (PMD's NPathComplexity rule)

        long npath(Tree t) {
            if (t == null) return 1;
            switch (t.getKind()) {
                case BLOCK: {
                    long r = 1;
                    for (StatementTree s : ((BlockTree) t).getStatements()) r = mul(r, npath(s));
                    return r;
                }
                case IF: {
                    IfTree it = (IfTree) t;
                    return add(add(bool(it.getCondition()), npath(it.getThenStatement())),
                               it.getElseStatement() == null ? 1 : npath(it.getElseStatement()));
                }
                case WHILE_LOOP: {
                    WhileLoopTree w = (WhileLoopTree) t;
                    return add(add(bool(w.getCondition()), npath(w.getStatement())), 1);
                }
                case DO_WHILE_LOOP: {
                    DoWhileLoopTree w = (DoWhileLoopTree) t;
                    return add(add(bool(w.getCondition()), npath(w.getStatement())), 1);
                }
                case FOR_LOOP: {
                    ForLoopTree f = (ForLoopTree) t;
                    return add(add(bool(f.getCondition()), npath(f.getStatement())), 1);
                }
                case ENHANCED_FOR_LOOP:
                    return add(npath(((EnhancedForLoopTree) t).getStatement()), 1);
                case SWITCH: {
                    SwitchTree s = (SwitchTree) t;
                    long r = bool(s.getExpression());
                    for (CaseTree c : s.getCases()) {
                        long cp = 1;
                        if (c.getStatements() != null) for (StatementTree st : c.getStatements()) cp = mul(cp, npath(st));
                        r = add(r, cp);
                    }
                    return r;
                }
                case TRY: {
                    TryTree tt = (TryTree) t;
                    long r = npath(tt.getBlock());
                    for (CatchTree c : tt.getCatches()) r = add(r, npath(c.getBlock()));
                    return tt.getFinallyBlock() == null ? r : mul(r, npath(tt.getFinallyBlock()));
                }
                case SYNCHRONIZED: return npath(((SynchronizedTree) t).getBlock());
                case LABELED_STATEMENT: return npath(((LabeledStatementTree) t).getStatement());
                case RETURN: return ternaries(((ReturnTree) t).getExpression());
                case EXPRESSION_STATEMENT: return ternaries(((ExpressionStatementTree) t).getExpression());
                case VARIABLE: return ternaries(((VariableTree) t).getInitializer());
                default: return 1;
            }
        }

        /** PMD: a statement whose expression holds ?: has the paths of its conditionals. */
        long ternaries(ExpressionTree e) {
            if (e == null) return 1;
            long[] r = {0};
            new TreeScanner<Void, Void>() {
                @Override public Void visitConditionalExpression(ConditionalExpressionTree c, Void v) {
                    r[0] = add(r[0], add(add(bool(c.getCondition()), 2), 0));
                    return super.visitConditionalExpression(c, v);
                }
                @Override public Void visitLambdaExpression(LambdaExpressionTree l, Void v) { return null; }
                @Override public Void visitClass(ClassTree c, Void v) { return null; }
            }.scan(e, null);
            return Math.max(1, r[0]);
        }

        /** The number of && and || in a condition. */
        long bool(ExpressionTree e) {
            if (e == null) return 0;
            long[] r = {0};
            new TreeScanner<Void, Void>() {
                @Override public Void visitBinary(BinaryTree b, Void v) {
                    if (b.getKind() == Tree.Kind.CONDITIONAL_AND || b.getKind() == Tree.Kind.CONDITIONAL_OR) r[0]++;
                    return super.visitBinary(b, v);
                }
                @Override public Void visitLambdaExpression(LambdaExpressionTree l, Void v) { return null; }
                @Override public Void visitClass(ClassTree c, Void v) { return null; }
            }.scan(e, null);
            return r[0];
        }

        // ------------------------------------------------ Cognitive Complexity (SonarSource)

        int cognitive(Tree body, int nesting0) {
            int[] total = {0};
            new TreeScanner<Void, Integer>() {
                @Override public Void scan(Tree t, Integer n) { return t == null ? null : super.scan(t, n); }

                @Override public Void visitIf(IfTree t, Integer n) {
                    return ifChain(t, n, true);
                }

                Void ifChain(IfTree t, int n, boolean first) {
                    total[0] += first ? 1 + n : 1;          // an else-if adds 1, no nesting increment
                    logical(t.getCondition(), n);
                    scan(t.getThenStatement(), n + 1);
                    StatementTree e = t.getElseStatement();
                    if (e instanceof IfTree) return ifChain((IfTree) e, n, false);
                    if (e != null) { total[0] += 1; scan(e, n + 1); }
                    return null;
                }

                @Override public Void visitConditionalExpression(ConditionalExpressionTree t, Integer n) {
                    total[0] += 1 + n;
                    logical(t.getCondition(), n);
                    scan(t.getTrueExpression(), n + 1);
                    scan(t.getFalseExpression(), n + 1);
                    return null;
                }

                @Override public Void visitSwitch(SwitchTree t, Integer n) {
                    total[0] += 1 + n;
                    scan(t.getExpression(), n);
                    for (CaseTree c : t.getCases()) scan(c, n + 1);
                    return null;
                }

                Void loop(Tree cond, Tree body, int n, Tree... rest) {
                    total[0] += 1 + n;
                    if (cond instanceof ExpressionTree) logical((ExpressionTree) cond, n);
                    for (Tree r : rest) scan(r, n);
                    scan(body, n + 1);
                    return null;
                }

                @Override public Void visitForLoop(ForLoopTree t, Integer n) {
                    List<Tree> rest = new ArrayList<>(t.getInitializer());
                    rest.addAll(t.getUpdate());
                    return loop(t.getCondition(), t.getStatement(), n, rest.toArray(new Tree[0]));
                }
                @Override public Void visitEnhancedForLoop(EnhancedForLoopTree t, Integer n) {
                    return loop(null, t.getStatement(), n, t.getExpression());
                }
                @Override public Void visitWhileLoop(WhileLoopTree t, Integer n) { return loop(t.getCondition(), t.getStatement(), n); }
                @Override public Void visitDoWhileLoop(DoWhileLoopTree t, Integer n) { return loop(t.getCondition(), t.getStatement(), n); }

                @Override public Void visitCatch(CatchTree t, Integer n) {
                    total[0] += 1 + n;
                    scan(t.getBlock(), n + 1);
                    return null;
                }
                @Override public Void visitBreak(BreakTree t, Integer n) {
                    if (t.getLabel() != null) total[0] += 1;
                    return null;
                }
                @Override public Void visitContinue(ContinueTree t, Integer n) {
                    if (t.getLabel() != null) total[0] += 1;
                    return null;
                }
                @Override public Void visitLambdaExpression(LambdaExpressionTree t, Integer n) {
                    scan(t.getBody(), n + 1);               // nesting, no increment of its own
                    return null;
                }
                @Override public Void visitClass(ClassTree t, Integer n) {
                    for (Tree m : t.getMembers()) scan(m, n + 1);
                    return null;
                }
                @Override public Void visitBinary(BinaryTree t, Integer n) {
                    if (t.getKind() == Tree.Kind.CONDITIONAL_AND || t.getKind() == Tree.Kind.CONDITIONAL_OR) {
                        logical(t, n);
                        return null;
                    }
                    return super.visitBinary(t, n);
                }
                @Override public Void visitMethodInvocation(MethodInvocationTree t, Integer n) {
                    if (self != null) {
                        TreePath p = TreePath.getPath(root.getCompilationUnit(), t);
                        Element called = p == null ? null : trees.getElement(p);
                        if (self.equals(called)) total[0] += 1;   // recursion
                    }
                    return super.visitMethodInvocation(t, n);
                }

                /** +1 for each sequence of like binary logical operators. */
                void logical(ExpressionTree e, int n) {
                    List<Tree.Kind> ops = new ArrayList<>();
                    flatten(e, ops, n);
                    Tree.Kind prev = null;
                    for (Tree.Kind k : ops) {
                        if (k != prev) total[0] += 1;
                        prev = k;
                    }
                }

                void flatten(ExpressionTree e, List<Tree.Kind> ops, int n) {
                    while (e instanceof ParenthesizedTree) e = ((ParenthesizedTree) e).getExpression();
                    if (e instanceof BinaryTree && (e.getKind() == Tree.Kind.CONDITIONAL_AND || e.getKind() == Tree.Kind.CONDITIONAL_OR)) {
                        BinaryTree b = (BinaryTree) e;
                        flatten(b.getLeftOperand(), ops, n);
                        ops.add(b.getKind());
                        flatten(b.getRightOperand(), ops, n);
                    } else {
                        scan(e, n);
                    }
                }
            }.scan(body, nesting0);
            return total[0];
        }

        // ------------------------------------------------ statements

        int statements(Tree body) {
            int[] r = {0};
            new TreeScanner<Void, Void>() {
                @Override public Void scan(Tree t, Void v) {
                    if (t instanceof StatementTree && !(t instanceof BlockTree) && !(t instanceof ClassTree)
                            && !(t instanceof EmptyStatementTree) && !(t instanceof LabeledStatementTree)) r[0]++;
                    return super.scan(t, v);
                }
            }.scan(body, null);
            return r[0];
        }
    }
}
