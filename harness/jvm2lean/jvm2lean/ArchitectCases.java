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
                    Harness.Recipe[] rs = new Harness.Recipe[ps.length];
                    for (int i = 0; i < ps.length; i++) rs[i] = recipe(f[2 + i], ps[i]);
                    List<String> argLines = new ArrayList<>();
                    for (int i = 0; i < ps.length; i++) rs[i].lines(ps[i], an, scan, argLines);
                    String[] why = new String[1];
                    if (!maker.equals("-")) {
                        // the contract, on this JVM and this program: in a fresh loader of its
                        // own, as architect's harness runs a case (decode the arguments, admits,
                        // the call, check), with the maker's one oracle for the objects and the check
                        ClassLoader oracleL = (ClassLoader) newLoader.newInstance(classes, parent, false);
                        String v = contract(f[1], maker, rs, oracleL);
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
                    String preflight = (String) inThread.invoke(null, resolve(f[1], instrL), null, rs, instrL, why);
                    if (preflight == null) {
                        if ("time".equals(why[0])) stopped = "not run: an earlier case did not end in time on HotSpot";
                        throw new Skip("HotSpot: " + why[0]);
                    }
                    ClassLoader plainL = (ClassLoader) newLoader.newInstance(classes, parent, false);
                    String outcome = (String) inThread.invoke(null, resolve(f[1], plainL), null, rs, plainL, why);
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
