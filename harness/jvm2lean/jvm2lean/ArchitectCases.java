package jvm2lean;

import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * architect's cases, run on HotSpot and written for jvm2lean's model (architect owns this
 * file; it is compiled against the pinned jvm2lean checkout and changes nothing in it).
 *
 * <pre>
 *   java [jvm2lean's harness flags] -cp &lt;checkout&gt;/out/tools:&lt;this, compiled&gt; jvm2lean.ArchitectCases \
 *        &lt;program classes dir&gt; &lt;out dir&gt; &lt;cases.tsv&gt;
 * </pre>
 *
 * The program is one directory of class files (the hybrid as a whole: the original's classes
 * with the hybrid's new and rewritten ones over them, the oracles, and the object maker), so the
 * model and HotSpot load the same classes. A case line is id TAB maker TAB entry TAB arg...: the
 * rest is architect's (architect/harness/Main.java documents the encoding), except that an
 * object an oracle provides is written {@code X<maker class>#<name>}. The maker (or "-") holds
 * the contract's oracle, one instance per class loader. Each case is turned into jvm2lean's own
 * description of an argument (a {@code Harness.Recipe}): values, objects made by constructors
 * or static factories, static fields, arrays. An object an oracle provides is what the maker's
 * static {@code object(String)} returns (it asks the oracle), in both machines, so the model
 * runs the oracle's code that makes it too.
 *
 * Out: program.ir and program.env (what jvm2lean's harness writes as subject.ir and
 * subject.env), cases.txt (jvm2lean's cases), expected.txt (HotSpot's outcomes, rendered by
 * jvm2lean's harness, the same way as for its own cases), skipped.tsv (cases that cannot be
 * compared, with the reason: such a case is not covered, and the sample is then not fully
 * covered either), loaded.tsv (per case, the program's classes HotSpot loaded for it: what its
 * outcome can depend on, so architect can reuse the model's verdict on the same case in a
 * later hybrid that changed none of them), contract.tsv (cases the contract does not admit,
 * "pre", or whose outcome breaks it, "fail:reason": those are not run further).
 *
 * The contract judges a case first, as architect's harness does (make the arguments, admits,
 * the call, check), in a fresh class loader of its own on this same JVM and program, so "the
 * contract holds" is checked on the class files and JVM the model is compared with. A case
 * that does not end in time leaves its thread behind: the cases after it are not run (skipped).
 *
 * The run of a case is the harness's: a fresh class loader per run, first with budget ticks
 * (the harness's bound on a run), then plain; the two must agree.
 *
 * A case that names recorded calls (Y&lt;sid&gt;.&lt;j&gt;, architect's Scripts, from
 * -Darchitect.scripts) becomes one of jvm2lean's sequences (Harness.runCalls, Run/Text.lean
 * caseScript): each instance call, and each static call whose result nothing uses, of the
 * script is a call; constructor steps, "=" steps and static calls whose result is used are
 * arguments (built by their recipe where first used, the same object again where used later);
 * the case's own call is the last call. Only where this runs exactly what architect's harness
 * runs, in its order, is the case run; otherwise it is skipped with the reason: a step whose
 * result nothing uses but an instance call's, the result of an instance call used later, an
 * element of a step's array, an object first built inside another argument and used again, a
 * build order that differs from the script's, more than one script, or a step that throws on
 * HotSpot (the harness goes on after it; a sequence stops). (DESIGN.md §17.17)
 */
public final class ArchitectCases {
    private ArchitectCases() { }

    private static final String FUEL = "1000000000";

    public static void main(String[] a) throws Exception {
        Path classes = Path.of(a[0]);
        Path out = Path.of(a[1]);
        Path casesFile = Path.of(a[2]);
        Files.createDirectories(out);
        Analysis an = Main.analyse(classes, List.of());
        Files.writeString(out.resolve("program.env"), Harness.settings(true));
        Files.writeString(out.resolve("program.ir"), Emit.irText(an, "subject"));

        Class<?> loaderClass = Class.forName("jvm2lean.Harness$SubjectLoader");
        Constructor<?> newLoader = loaderClass.getDeclaredConstructor(Path.class, ClassLoader.class, boolean.class);
        newLoader.setAccessible(true);
        Method inThread = Harness.class.getDeclaredMethod("runInThread", Method.class, Object[].class,
            Harness.Recipe[].class, ClassLoader.class, String[].class);
        inThread.setAccessible(true);
        Method inCalls = Harness.class.getDeclaredMethod("runCallsInThread", Method[].class, Harness.Recipe[][].class,
            ClassLoader.class, String[].class);
        inCalls.setAccessible(true);
        java.lang.reflect.Field ticksField = Harness.class.getDeclaredField("TICKS");
        ticksField.setAccessible(true);
        long ticks = ticksField.getLong(null);
        ClassLoader parent = Harness.class.getClassLoader();
        ClassLoader scan = (ClassLoader) newLoader.newInstance(classes, parent, false);

        List<String> programClasses = new ArrayList<>();
        try (var w = Files.walk(classes)) {
            for (Path p : (Iterable<Path>) w.filter(x -> x.toString().endsWith(".class")).sorted()::iterator) {
                String rel = classes.relativize(p).toString();
                programClasses.add(rel.substring(0, rel.length() - 6).replace(java.io.File.separatorChar, '.'));
            }
        }
        Method findLoaded = ClassLoader.class.getDeclaredMethod("findLoadedClass", String.class);
        findLoaded.setAccessible(true);
        java.io.PrintStream realOut = System.out, realErr = System.err;
        java.io.PrintStream sink = new java.io.PrintStream(java.io.OutputStream.nullOutputStream());
        int run = 0, skipped = 0;
        String stopped = null;      // why the remaining cases are not run (a thread was left behind)
        try (PrintWriter cw = new PrintWriter(Files.newBufferedWriter(out.resolve("cases.txt"), StandardCharsets.UTF_8));
             PrintWriter ew = new PrintWriter(Files.newBufferedWriter(out.resolve("expected.txt"), StandardCharsets.UTF_8));
             PrintWriter sw = new PrintWriter(Files.newBufferedWriter(out.resolve("skipped.tsv"), StandardCharsets.UTF_8));
             PrintWriter lw = new PrintWriter(Files.newBufferedWriter(out.resolve("loaded.tsv"), StandardCharsets.UTF_8));
             PrintWriter ow = new PrintWriter(Files.newBufferedWriter(out.resolve("contract.tsv"), StandardCharsets.UTF_8))) {
            System.setOut(sink);
            System.setErr(sink);
            System.setIn(java.io.InputStream.nullInputStream());
            for (String line : Files.readAllLines(casesFile, StandardCharsets.UTF_8)) {
                if (line.isEmpty()) continue;
                String[] f0 = line.split("\t", -1);
                String id = f0[0];
                String maker = f0[1];
                // the rest as architect's harness reads a case: id, entry, arguments
                String[] f = new String[f0.length - 1];
                f[0] = id;
                System.arraycopy(f0, 2, f, 1, f.length - 1);
                if (stopped != null) {
                    sw.println(id + "\t" + stopped);
                    skipped++;
                    continue;
                }
                try {
                    Method probe = resolve(f[1], scan);
                    boolean isStatic = Modifier.isStatic(probe.getModifiers());
                    String key = internal(probe.getDeclaringClass()) + "." + probe.getName() + ":" + descriptor(probe);
                    Ir.MethodIr m = an.methods.get(key);
                    if (m == null || m.id < 0) throw new Skip("the converted program has no method " + key);
                    Class<?>[] ps = probe.getParameterTypes();
                    if (!isStatic) {
                        Class<?>[] w = new Class<?>[ps.length + 1];
                        w[0] = probe.getDeclaringClass();
                        System.arraycopy(ps, 0, w, 1, ps.length);
                        ps = w;
                    }
                    if (f.length - 2 != ps.length) throw new Skip("the case has " + (f.length - 2) + " arguments, the entry takes " + ps.length);
                    Seq seq = sequence(f, maker, scan);
                    Harness.Recipe[] rs;
                    List<String> argLines = new ArrayList<>();
                    if (seq == null) {
                        rs = new Harness.Recipe[ps.length];
                        for (int i = 0; i < ps.length; i++) rs[i] = recipe(f[2 + i], ps[i]);
                        for (int i = 0; i < ps.length; i++) rs[i].lines(ps[i], an, scan, argLines);
                    } else {
                        rs = null;
                        seq.lines(an, scan, argLines);
                        Method first = seq.method(0, scan);
                        probe = first;
                        isStatic = Modifier.isStatic(first.getModifiers());
                        key = internal(first.getDeclaringClass()) + "." + first.getName() + ":" + descriptor(first);
                        m = an.methods.get(key);
                        if (m == null || m.id < 0) throw new Skip("the converted program has no method " + key);
                    }
                    String[] why = new String[1];
                    if (!maker.equals("-")) {
                        // the contract, on this JVM and this program: in a fresh loader of its
                        // own, as architect's harness runs a case (decode the arguments, admits,
                        // the call, check), with the maker's one oracle for the objects and the check
                        ClassLoader oracleL = (ClassLoader) newLoader.newInstance(classes, parent, false);
                        String v = seq == null ? contract(f[1], maker, rs, oracleL) : contractSeq(f[1], maker, seq, oracleL);
                        if (v != null && v.startsWith("skip:")) throw new Skip(v.substring(5));
                        if (v == null) {
                            stopped = "not run: an earlier case did not terminate under the contract's check";
                            ow.println(id + "\tfail:did not terminate within " + ORACLE_MILLIS + " ms");
                            ow.flush();
                            continue;
                        }
                        if (!v.equals("ok")) {
                            ow.println(id + "\t" + v);
                            continue;
                        }
                    }
                    ClassLoader instrL = (ClassLoader) newLoader.newInstance(classes, parent, true);
                    Budget.reset(ticks);
                    String preflight = seq == null ? (String) inThread.invoke(null, resolve(f[1], instrL), null, rs, instrL, why)
                        : (String) inCalls.invoke(null, seq.methods(instrL), seq.recipes(), instrL, why);
                    if (preflight == null) {
                        if ("time".equals(why[0])) stopped = "not run: an earlier case did not end in time on HotSpot";
                        throw new Skip("HotSpot: " + why[0]);
                    }
                    ClassLoader plainL = (ClassLoader) newLoader.newInstance(classes, parent, false);
                    String outcome = seq == null ? (String) inThread.invoke(null, resolve(f[1], plainL), null, rs, plainL, why)
                        : (String) inCalls.invoke(null, seq.methods(plainL), seq.recipes(), plainL, why);
                    if (outcome == null) {
                        if ("time".equals(why[0])) stopped = "not run: an earlier case did not end in time on HotSpot";
                        throw new Skip("HotSpot: " + why[0]);
                    }
                    if (!outcome.equals(preflight)) throw new Skip("HotSpot: the run differs from the instrumented run");
                    String kind = isStatic ? "" : Modifier.isPrivate(probe.getModifiers()) ? " special" : " virtual";
                    cw.println("case " + id + " " + an.cls(m.owner) + " " + m.id + " " + FUEL + kind);
                    for (String l : argLines) cw.println(l);
                    ew.println(id + " " + outcome);
                    StringBuilder loaded = new StringBuilder(id);
                    for (String cn : programClasses) {
                        if (findLoaded.invoke(plainL, cn) != null) loaded.append('\t').append(cn);
                    }
                    lw.println(loaded);
                    run++;
                } catch (Skip e) {
                    sw.println(id + "\t" + oneLine(e.getMessage()));
                    skipped++;
                } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                    Throwable c = e instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : e;
                    sw.println(id + "\tharness: " + oneLine(String.valueOf(c)));
                    skipped++;
                }
            }
        } finally {
            System.setOut(realOut);
            System.setErr(realErr);
        }
        System.out.println("architect cases: " + run + " run, " + skipped + " skipped");
        System.out.flush();
        System.exit(0);     // a run that did not end in time may have left its thread behind
    }

    static String oneLine(String s) {
        return s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    /** architect's harness's bound on one case (architect.timeout, 10 s). */
    static final long ORACLE_MILLIS = Long.getLong("architect.timeout", 10000);

    /**
     * The contract's verdict on a case, as architect's harness gives it: "pre" if the oracle
     * does not admit it, "ok" if the call's outcome meets the contract (also when the contract
     * leaves it open), else "fail:reason"; null if it did not end in time. Run in {@code cl}
     * with the maker's oracle (one instance per loader, which also made the case's objects).
     */
    static String contract(String entry, String maker, Harness.Recipe[] rs, ClassLoader cl) throws Exception {
        Class<?> mk = Class.forName(maker, true, cl);
        Object oracle = mk.getMethod("oracle").invoke(null);
        Class<?> oi = Class.forName("architect.harness.Oracle", false, cl);
        Method admits = oi.getMethod("admits", String.class, Object[].class);
        Method check = oi.getMethod("check", String.class, Object[].class, Object.class, Throwable.class);
        String pre = (String) oi.getField("PRE").get(null);
        String free = (String) oi.getField("FREE").get(null);
        String[] box = new String[1];
        Thread t = new Thread(null, () -> {
            Object[] args = new Object[rs.length];
            try {
                for (int i = 0; i < rs.length; i++) args[i] = rs[i].build(cl);
            } catch (Throwable e) {
                Throwable c = e instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : e;
                box[0] = "fail:making the arguments threw " + oneLine(String.valueOf(c));
                return;
            }
            try {
                if (!(Boolean) admits.invoke(oracle, entry, args)) { box[0] = "pre"; return; }
            } catch (Throwable e) {
                Throwable c = e instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : e;
                box[0] = "fail:oracle admits threw " + oneLine(String.valueOf(c));
                return;
            }
            Object result = null;
            Throwable thrown = null;
            try {
                Method m = resolve(entry, cl);
                if (Modifier.isStatic(m.getModifiers())) {
                    result = m.invoke(null, args);
                } else {
                    Object[] rest = new Object[args.length - 1];
                    System.arraycopy(args, 1, rest, 0, rest.length);
                    result = m.invoke(args[0], rest);
                }
            } catch (java.lang.reflect.InvocationTargetException e) {
                thrown = e.getCause();
            } catch (Throwable e) {
                thrown = e;
            }
            String r;
            try {
                r = (String) check.invoke(oracle, entry, args, result, thrown);
            } catch (Throwable e) {
                Throwable c = e instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : e;
                r = "oracle threw " + c;
            }
            box[0] = r == null || r.equals(free) ? "ok" : r.equals(pre) ? "pre" : "fail:" + oneLine(r);
        }, "case", 64L << 20);
        t.setDaemon(true);
        t.start();
        t.join(ORACLE_MILLIS);
        if (t.isAlive()) return null;
        return box[0] == null ? "fail:the contract's check gave no verdict" : box[0];
    }

    // ------------------------------------------------------------ recorded calls as sequences (§17.17)

    static java.util.Map<String, List<String[]>> SCRIPTS;

    /** architect's scripts file (-Darchitect.scripts): sid -> steps (entry, arguments). */
    static synchronized java.util.Map<String, List<String[]>> scripts() throws java.io.IOException {
        if (SCRIPTS == null) {
            java.util.Map<String, List<String[]>> m = new java.util.HashMap<>();
            String f = System.getProperty("architect.scripts");
            if (f != null) {
                for (String line : Files.readAllLines(Path.of(f), StandardCharsets.UTF_8)) {
                    if (line.isEmpty()) continue;
                    String[] p = line.split("\t", -1);
                    List<String[]> steps = m.computeIfAbsent(p[0], k -> new ArrayList<>());
                    if (Integer.parseInt(p[1]) != steps.size()) throw new IllegalStateException("script " + p[0] + " out of order");
                    steps.add(java.util.Arrays.copyOfRange(p, 2, p.length));
                }
            }
            SCRIPTS = m;
        }
        return SCRIPTS;
    }

    static final java.util.regex.Pattern YTOK = java.util.regex.Pattern.compile("(^|[{,])Y([A-Za-z0-9_-]+)\\.([0-9]+)(\\[)?");

    /** The calls of a sequence: entries, their recipes and parameter types (receiver first). */
    static final class Seq {
        final List<String> entries = new ArrayList<>();
        final List<Harness.Recipe[]> rs = new ArrayList<>();
        final List<Class<?>[]> types = new ArrayList<>();

        Method method(int c, ClassLoader cl) throws ReflectiveOperationException { return resolve(entries.get(c), cl); }

        Method[] methods(ClassLoader cl) throws ReflectiveOperationException {
            Method[] ms = new Method[entries.size()];
            for (int c = 0; c < ms.length; c++) ms[c] = method(c, cl);
            return ms;
        }

        Harness.Recipe[][] recipes() { return rs.toArray(new Harness.Recipe[0][]); }

        void lines(Analysis an, ClassLoader scan, List<String> out) throws ReflectiveOperationException, Skip {
            for (int c = 0; c < entries.size(); c++) {
                if (c > 0) {
                    Method x = method(c, scan);
                    String key = internal(x.getDeclaringClass()) + "." + x.getName() + ":" + descriptor(x);
                    Ir.MethodIr mi = an.methods.get(key);
                    if (mi == null || mi.id < 0) throw new Skip("the converted program has no method " + key);
                    String kind = Modifier.isStatic(x.getModifiers()) ? "" : Modifier.isPrivate(x.getModifiers()) ? " special" : " virtual";
                    out.add("then " + an.cls(mi.owner) + " " + mi.id + kind);
                }
                for (int i = 0; i < rs.get(c).length; i++) rs.get(c)[i].lines(types.get(c)[i], an, scan, out);
            }
        }
    }

    /** Builds a sequence from a case that names a script, or returns null if it names none. */
    static final class Builder {
        final List<String[]> steps;
        final String maker;
        final ClassLoader scan;
        final String sid;
        final boolean[] used;
        final int[] top;                      // a step's argument number among the tops, or -1
        final boolean[] nested;               // first built inside another argument
        final Harness.Recipe[] made;
        final List<Integer> order = new ArrayList<>();   // steps in the order the sequence runs them
        int tops = 0;
        boolean finalCall = false, impure = false;    // the case's own call: an object argument seen in it

        Builder(List<String[]> steps, String maker, ClassLoader scan, String sid) {
            this.steps = steps;
            this.maker = maker;
            this.scan = scan;
            this.sid = sid;
            used = new boolean[steps.size()];
            top = new int[steps.size()];
            java.util.Arrays.fill(top, -1);
            nested = new boolean[steps.size()];
            made = new Harness.Recipe[steps.size()];
        }

        boolean isCall(int j) {
            String e = steps.get(j)[0];
            if (e.equals("=") || e.contains(".<init>(")) return false;
            return !used[j] || !isStaticEntry(e);
        }

        boolean isStaticEntry(String e) {
            try {
                return Modifier.isStatic(resolve(e, scan).getModifiers());
            } catch (ReflectiveOperationException x) {
                return false;
            }
        }

        /** The step a token names (R&lt;j&gt; in a step, Y&lt;sid&gt;.&lt;j&gt; in the case), or -1. */
        int ref(String tok, boolean inStep) throws Skip {
            if (inStep && tok.startsWith("R") && tok.length() > 1 && Character.isDigit(tok.charAt(1))) {
                if (tok.indexOf('[') >= 0) throw new Skip("a recorded step uses an element of an earlier step's array");
                return Integer.parseInt(tok.substring(1));
            }
            if (!inStep && tok.startsWith("Y")) {
                java.util.regex.Matcher mt = YTOK.matcher(tok);
                if (!mt.lookingAt() || mt.group(4) != null || mt.end() != tok.length())
                    throw new Skip("a case uses an element of a recorded step's array");
                return Integer.parseInt(mt.group(3));
            }
            return -1;
        }

        String named(String tok) {
            if (tok.startsWith("X") && tok.indexOf('#') < 0 && !maker.equals("-")) return "X" + maker + "#" + tok.substring(1);
            if (tok.startsWith("V") && !maker.equals("-")) return tok.replaceAll("(?<=[{,])X(?![^{},]*#)", "X" + maker + "#");
            return tok;
        }

        /** A top-level argument of a call (counts as one of the tops). */
        Harness.Recipe topArg(String tok, Class<?> t, boolean inStep) throws Skip, ReflectiveOperationException {
            int j = ref(tok, inStep);
            Harness.Recipe r;
            if (j >= steps.size()) throw new Skip("a reference to recorded step " + j + ", which the script does not have");
            if (j < 0) {
                if (tok.startsWith("V") && YTOK.matcher(tok).find()) throw new Skip("a recorded object inside an array argument");
                if (finalCall && "XKFVG".indexOf(tok.charAt(0)) >= 0) impure = true;
                r = recipe(named(tok), t);
            } else if (top[j] >= 0) {
                r = Harness.Recipe.same(top[j], made[j]);
            } else if (nested[j]) {
                throw new Skip("a recorded object is first built inside another argument and used again");
            } else {
                // architect's harness runs the whole script at the case's first recorded argument,
                // before the case's other arguments; here a step first used by the case's call is
                // built in its place, after any object argument before it
                if (finalCall && impure) throw new Skip("an object argument of the case would be built between recorded steps");
                r = built(j, t);
                top[j] = tops;
            }
            tops++;
            return r;
        }

        /** An argument inside another one's recipe (a constructor's or static call's). */
        Harness.Recipe innerArg(String tok, Class<?> t, int at) throws Skip, ReflectiveOperationException {
            int j = ref(tok, true);
            if (j < 0) return recipe(named(tok), t);
            if (j >= at) throw new Skip("a recorded step uses the result of itself or of a later step");
            if (top[j] >= 0 || nested[j]) throw new Skip("a recorded object is used inside another argument after it was built");
            Harness.Recipe r = built(j, t);
            nested[j] = true;
            return r;
        }

        /** The recipe of a step that makes an object: a constructor, "=", or a static call. */
        Harness.Recipe built(int j, Class<?> t) throws Skip, ReflectiveOperationException {
            String[] st = steps.get(j);
            if (isCall(j)) throw new Skip("the result of a recorded instance call is used later");
            Harness.Recipe r;
            if (st[0].equals("=")) {
                if (st.length != 2) throw new Skip("an = step with " + (st.length - 1) + " arguments");
                r = innerArg(st[1], t, j);
            } else {
                int paren = st[0].indexOf('(');
                String owner = st[0].substring(0, st[0].lastIndexOf('.', paren));
                String name = st[0].substring(st[0].lastIndexOf('.', paren) + 1, paren);
                String desc = st[0].substring(paren);
                List<Class<?>> ps = params(desc, scan);
                if (ps.size() != st.length - 1) throw new Skip("a recorded step has the wrong number of arguments");
                Harness.Recipe[] as = new Harness.Recipe[ps.size()];
                for (int i = 0; i < as.length; i++) as[i] = innerArg(st[1 + i], ps.get(i), j);
                String io = owner.replace('.', '/');
                if (name.equals("<init>")) r = Harness.Recipe.make(io, desc, as);
                else {
                    Method mm = resolve(st[0], scan);
                    r = Harness.Recipe.call(internal(mm.getDeclaringClass()), name, descriptor(mm), as);
                }
            }
            made[j] = r;
            order.add(j);
            return r;
        }

        Seq build(String[] f) throws Skip, ReflectiveOperationException {
            // what is used: R<j> in later steps, Y<sid>.<j> in the case
            for (String[] st : steps) for (int i = 1; i < st.length; i++) {
                int j = ref(st[i], true);
                if (j >= 0) used[j] = true;
            }
            for (int i = 2; i < f.length; i++) {
                java.util.regex.Matcher mt = YTOK.matcher(f[i]);
                while (mt.find()) used[Integer.parseInt(mt.group(3))] = true;
            }
            Seq seq = new Seq();
            for (int j = 0; j < steps.size(); j++) {
                if (!isCall(j)) continue;
                String[] st = steps.get(j);
                if (used[j]) throw new Skip("the result of a recorded instance call is used later");
                for (int i = 1; i < st.length; i++) {
                    if (ref(st[i], true) >= j) throw new Skip("a recorded step uses the result of itself or of a later step");
                }
                call(seq, st[0], java.util.Arrays.copyOfRange(st, 1, st.length), true);
                order.add(j);
            }
            // the case's own call: an object or array argument before the first recorded object
            // would be built before the script in architect's harness, after it here
            boolean seenY = false;
            for (int i = 2; i < f.length; i++) {
                char k0 = f[i].charAt(0);
                if (k0 == 'Y') seenY = true;
                else if (!seenY && "XKFVG".indexOf(k0) >= 0) throw new Skip("an argument built before the recorded calls");
            }
            // architect's harness initialises the entry's class (Class.forName) before the script;
            // here it would be initialised where the sequence first uses it. They agree when the
            // script's first step is a constructor or static method of that class on plain values
            String owner = f[1].substring(0, f[1].lastIndexOf('.', f[1].indexOf('(')));
            String[] s0 = steps.get(0);
            boolean first = !s0[0].equals("=")
                && s0[0].substring(0, s0[0].lastIndexOf('.', s0[0].indexOf('('))).equals(owner) && plainValues(s0)
                && (s0[0].contains(".<init>(") || isStaticEntry(s0[0]));
            if (!first) throw new Skip("the entry's class would be initialised later than in architect's harness "
                + "(the script does not start by making one)");
            finalCall = true;
            call(seq, f[1], java.util.Arrays.copyOfRange(f, 2, f.length), false);
            if (order.size() < steps.size()) throw new Skip("a recorded step whose result nothing uses");
            for (int j = 0; j < order.size(); j++) {
                if (order.get(j) != j) throw new Skip("the sequence would run the recorded steps in another order");
            }
            return seq;
        }

        static boolean plainValues(String[] st) {
            for (int i = 1; i < st.length; i++) if ("NIJSDZCWBH".indexOf(st[i].charAt(0)) < 0) return false;
            return true;
        }

        void call(Seq seq, String entry, String[] args, boolean inStep) throws Skip, ReflectiveOperationException {
            Method mm = resolve(entry, scan);
            Class<?>[] ps = mm.getParameterTypes();
            if (!Modifier.isStatic(mm.getModifiers())) {
                Class<?>[] w = new Class<?>[ps.length + 1];
                w[0] = mm.getDeclaringClass();
                System.arraycopy(ps, 0, w, 1, ps.length);
                ps = w;
            }
            if (args.length != ps.length) throw new Skip("a recorded call has " + args.length + " arguments, the entry takes " + ps.length);
            Harness.Recipe[] rs = new Harness.Recipe[ps.length];
            for (int i = 0; i < ps.length; i++) rs[i] = topArg(args[i], ps[i], inStep);
            seq.entries.add(entry);
            seq.rs.add(rs);
            seq.types.add(ps);
        }
    }

    /** The sequence a case that names recorded calls stands for, or null if it names none. */
    static Seq sequence(String[] f, String maker, ClassLoader scan) throws Skip, ReflectiveOperationException, java.io.IOException {
        java.util.Set<String> sids = new java.util.TreeSet<>();
        for (int i = 2; i < f.length; i++) {
            java.util.regex.Matcher mt = YTOK.matcher(f[i]);
            while (mt.find()) sids.add(mt.group(2));
        }
        if (sids.isEmpty()) return null;
        if (sids.size() > 1) throw new Skip("a case that names more than one recorded script");
        if (maker.equals("-")) throw new Skip("recorded calls are checked to run through only with the contract's oracle");
        String sid = sids.iterator().next();
        List<String[]> steps = scripts().get(sid);
        if (steps == null) throw new Skip("no recorded script " + sid + " (architect.scripts)");
        return new Builder(steps, maker, scan, sid).build(f);
    }

    /**
     * The contract's verdict on a sequence, as architect's harness gives it for the case: the
     * recorded calls run first (here, as the sequence runs them), then admits, the case's call
     * and check. "skip:reason" if a recorded call throws (architect's harness goes on after it,
     * a sequence stops), else as contract().
     */
    static String contractSeq(String entry, String maker, Seq seq, ClassLoader cl) throws Exception {
        Class<?> mk = Class.forName(maker, true, cl);
        Object oracle = mk.getMethod("oracle").invoke(null);
        Class<?> oi = Class.forName("architect.harness.Oracle", false, cl);
        Method admits = oi.getMethod("admits", String.class, Object[].class);
        Method check = oi.getMethod("check", String.class, Object[].class, Object.class, Throwable.class);
        String pre = (String) oi.getField("PRE").get(null);
        String free = (String) oi.getField("FREE").get(null);
        Method[] ms = seq.methods(cl);
        Harness.Recipe[][] rs = seq.recipes();
        String[] box = new String[1];
        Thread t = new Thread(null, () -> {
            List<Object> tops = new ArrayList<>();
            Object[] args = null;
            for (int c = 0; c < ms.length; c++) {
                Object[] built = new Object[rs[c].length];
                try {
                    for (int i = 0; i < built.length; i++) {
                        built[i] = rs[c][i].build(cl, tops);
                        tops.add(built[i]);
                    }
                } catch (Throwable e) {
                    Throwable x = e instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : e;
                    box[0] = c == ms.length - 1 ? "fail:making the arguments threw " + oneLine(String.valueOf(x))
                        : "skip:a recorded object could not be made: " + oneLine(String.valueOf(x));
                    return;
                }
                if (c == ms.length - 1) { args = built; break; }
                try {
                    boolean st = Modifier.isStatic(ms[c].getModifiers());
                    ms[c].invoke(st ? null : built[0], st ? built : java.util.Arrays.copyOfRange(built, 1, built.length));
                } catch (java.lang.reflect.InvocationTargetException e) {
                    box[0] = "skip:a recorded call throws " + e.getCause().getClass().getName() + " (a sequence would stop there)";
                    return;
                } catch (Throwable e) {
                    box[0] = "skip:a recorded call cannot be made: " + oneLine(String.valueOf(e));
                    return;
                }
            }
            try {
                if (!(Boolean) admits.invoke(oracle, entry, args)) { box[0] = "pre"; return; }
            } catch (Throwable e) {
                Throwable x = e instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : e;
                box[0] = "fail:oracle admits threw " + oneLine(String.valueOf(x));
                return;
            }
            Object result = null;
            Throwable thrown = null;
            try {
                Method m = ms[ms.length - 1];
                result = Modifier.isStatic(m.getModifiers()) ? m.invoke(null, args)
                    : m.invoke(args[0], java.util.Arrays.copyOfRange(args, 1, args.length));
            } catch (java.lang.reflect.InvocationTargetException e) {
                thrown = e.getCause();
            } catch (Throwable e) {
                thrown = e;
            }
            String r;
            try {
                r = (String) check.invoke(oracle, entry, args, result, thrown);
            } catch (Throwable e) {
                Throwable x = e instanceof java.lang.reflect.InvocationTargetException ite ? ite.getCause() : e;
                r = "oracle threw " + x;
            }
            box[0] = r == null || r.equals(free) ? "ok" : r.equals(pre) ? "pre" : "fail:" + oneLine(r);
        }, "case", 64L << 20);
        t.setDaemon(true);
        t.start();
        t.join(ORACLE_MILLIS);
        if (t.isAlive()) return null;
        return box[0] == null ? "fail:the contract's check gave no verdict" : box[0];
    }

    static final class Skip extends Exception {
        private static final long serialVersionUID = 1L;
        Skip(String why) { super(why); }
    }

    static String internal(Class<?> c) {
        return c.getName().replace('.', '/');
    }

    static String descriptor(Method m) {
        StringBuilder b = new StringBuilder("(");
        for (Class<?> p : m.getParameterTypes()) b.append(p.descriptorString());
        return b.append(')').append(m.getReturnType().descriptorString()).toString();
    }

    /** As architect's harness resolves an entry: declared, else inherited (public). */
    static Method resolve(String entry, ClassLoader cl) throws ReflectiveOperationException {
        int paren = entry.indexOf('(');
        int dot = entry.lastIndexOf('.', paren);
        Class<?> c = Class.forName(entry.substring(0, dot), false, cl);
        String name = entry.substring(dot + 1, paren);
        List<Class<?>> ps = params(entry.substring(paren), cl);
        Method m;
        try {
            m = c.getDeclaredMethod(name, ps.toArray(new Class<?>[0]));
        } catch (NoSuchMethodException e) {
            m = c.getMethod(name, ps.toArray(new Class<?>[0]));
        }
        m.setAccessible(true);
        return m;
    }

    static List<Class<?>> params(String desc, ClassLoader cl) throws ClassNotFoundException {
        List<Class<?>> out = new ArrayList<>();
        int i = 1;
        while (desc.charAt(i) != ')') {
            int start = i;
            while (desc.charAt(i) == '[') i++;
            if (desc.charAt(i) == 'L') i = desc.indexOf(';', i);
            i++;
            out.add(type(desc.substring(start, i), cl));
        }
        return out;
    }

    static Class<?> type(String d, ClassLoader cl) throws ClassNotFoundException {
        switch (d.charAt(0)) {
            case 'I': return int.class;
            case 'J': return long.class;
            case 'Z': return boolean.class;
            case 'C': return char.class;
            case 'D': return double.class;
            case 'F': return float.class;
            case 'B': return byte.class;
            case 'S': return short.class;
            case 'L': return Class.forName(d.substring(1, d.length() - 1).replace('/', '.'), false, cl);
            case '[': return Class.forName(d.replace('/', '.'), false, cl);
            default: throw new IllegalArgumentException("descriptor " + d);
        }
    }

    /** The value of a primitive-like argument (architect's encoding), or null if it is not one. */
    static Object primitive(String s) {
        switch (s.charAt(0)) {
            case 'I': return Integer.parseInt(s.substring(1));
            case 'J': return Long.parseLong(s.substring(1));
            case 'D': return Double.longBitsToDouble(Long.parseUnsignedLong(s.substring(1), 16));
            case 'Z': return s.charAt(1) == '1';
            case 'C': return (char) Integer.parseInt(s.substring(1), 16);
            case 'W': return Float.intBitsToFloat(Integer.parseUnsignedInt(s.substring(1), 16));
            case 'B': return Byte.parseByte(s.substring(1));
            case 'H': return Short.parseShort(s.substring(1));
            default: return null;
        }
    }

    static Class<?> unboxed(Object v) {
        if (v instanceof Integer) return int.class;
        if (v instanceof Long) return long.class;
        if (v instanceof Double) return double.class;
        if (v instanceof Boolean) return boolean.class;
        if (v instanceof Character) return char.class;
        if (v instanceof Float) return float.class;
        if (v instanceof Byte) return byte.class;
        return short.class;
    }

    /** jvm2lean's description of an argument for a parameter of type t. */
    static Harness.Recipe recipe(String s, Class<?> t) throws Skip {
        char k = s.charAt(0);
        if (k == 'N') return Harness.Recipe.NULL;
        Object p = primitive(s);
        if (p != null) {
            Class<?> u = unboxed(p);
            if (t == u) return Harness.Recipe.value(p);
            if (t.isPrimitive()) {
                // as reflection passes it (architect's harness invokes the entry by reflection,
                // which widens a primitive argument)
                Object w = widen(p, t);
                if (w != null) return Harness.Recipe.value(w);
                throw new Skip("an argument " + s + " for a parameter of type " + t);
            }
            // a boxed value where the parameter is a reference: what Box.valueOf makes
            Class<?> box = java.lang.invoke.MethodType.methodType(u).wrap().returnType();
            return Harness.Recipe.call(internal(box), "valueOf", "(" + u.descriptorString() + ")" + box.descriptorString(),
                new Harness.Recipe[] {Harness.Recipe.value(p)});
        }
        switch (k) {
            case 'S': {
                char[] cs = new char[(s.length() - 1) / 4];
                for (int i = 0; i < cs.length; i++) cs[i] = (char) Integer.parseInt(s.substring(1 + 4 * i, 5 + 4 * i), 16);
                return Harness.Recipe.value(new String(cs));
            }
            case 'G':
                return Harness.Recipe.make("java/math/BigInteger", "(Ljava/lang/String;)V",
                    new Harness.Recipe[] {Harness.Recipe.value(s.substring(1))});
            case 'F': {
                int h = s.indexOf('#');
                return Harness.Recipe.constant(s.substring(1, h).replace('.', '/'), s.substring(h + 1));
            }
            case 'X': {
                int h = s.indexOf('#');
                if (h < 0) throw new Skip("an oracle object without an oracle");
                return Harness.Recipe.call(s.substring(1, h).replace('.', '/'), "object", "(Ljava/lang/String;)Ljava/lang/Object;",
                    new Harness.Recipe[] {Harness.Recipe.value(s.substring(h + 1))});
            }
            case 'V': {
                int open = s.indexOf('{');
                String compDesc = s.substring(1, open);
                List<String> parts = new ArrayList<>();
                int depth = 0, from = open + 1;
                for (int i = open + 1; i < s.length() - 1; i++) {
                    char c = s.charAt(i);
                    if (c == '{') depth++;
                    else if (c == '}') depth--;
                    else if (c == ',' && depth == 0) { parts.add(s.substring(from, i)); from = i + 1; }
                }
                if (from < s.length() - 1) parts.add(s.substring(from, s.length() - 1));
                char c0 = compDesc.charAt(0);
                if (c0 != 'L' && c0 != '[') {
                    // an array of primitives: a value
                    Class<?> comp = primitiveClass(c0);
                    Object arr = java.lang.reflect.Array.newInstance(comp, parts.size());
                    for (int i = 0; i < parts.size(); i++) {
                        Object v = primitive(parts.get(i));
                        if (v != null && unboxed(v) != comp) v = widen(v, comp);     // as Array.set does
                        if (v == null) throw new Skip("array element " + parts.get(i) + " of " + comp);
                        java.lang.reflect.Array.set(arr, i, v);
                    }
                    return Harness.Recipe.value(arr);
                }
                // an array of references (or of arrays): its elements, each described
                String elemCls = c0 == 'L' ? compDesc.substring(1, compDesc.length() - 1) : compDesc;
                Class<?> et = t.isArray() ? t.getComponentType() : Object.class;
                Harness.Recipe[] es = new Harness.Recipe[parts.size()];
                for (int i = 0; i < es.length; i++) es[i] = recipe(parts.get(i), et);
                return Harness.Recipe.array(elemCls, es);
            }
            default:
                throw new Skip("an argument encoding the model runner does not know: " + s);
        }
    }

    /** A primitive value widened to the primitive type t (JLS 5.1.2), or null if it cannot be. */
    static Object widen(Object v, Class<?> t) {
        if (v instanceof Boolean) return null;
        if (v instanceof Character c) {
            int i = c;
            if (t == int.class) return i;
            if (t == long.class) return (long) i;
            if (t == float.class) return (float) i;
            if (t == double.class) return (double) i;
            return null;
        }
        Number n = (Number) v;
        int rank = v instanceof Byte ? 0 : v instanceof Short ? 1 : v instanceof Integer ? 2 : v instanceof Long ? 3
            : v instanceof Float ? 4 : 5;
        int to = t == short.class ? 1 : t == int.class ? 2 : t == long.class ? 3 : t == float.class ? 4 : t == double.class ? 5 : -1;
        if (to <= rank) return null;
        switch (to) {
            case 1: return n.shortValue();
            case 2: return n.intValue();
            case 3: return n.longValue();
            case 4: return n.floatValue();
            default: return n.doubleValue();
        }
    }

    static Class<?> primitiveClass(char c) throws Skip {
        switch (c) {
            case 'I': return int.class;
            case 'J': return long.class;
            case 'Z': return boolean.class;
            case 'C': return char.class;
            case 'D': return double.class;
            case 'F': return float.class;
            case 'B': return byte.class;
            case 'S': return short.class;
            default: throw new Skip("array component " + c);
        }
    }
}
