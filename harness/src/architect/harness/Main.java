package architect.harness;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs boundary (or node) entries on HotSpot and prints what a client can observe.
 *
 *   java -cp harness:oracles:hybrid:base.jar architect.harness.Main CASES OUT [ORACLE-CLASS]
 *
 * CASES has one case per line: id TAB entry TAB arg TAB arg ... where entry is
 * owner.name(descriptor) and an argument is
 *   N           null
 *   S<hex>      a String, four hex digits per UTF-16 unit
 *   I<int>      an int
 *   J<long>     a long
 *   F<cls>#<f>  the value of a static field (a receiver such as Matcher.CASE_SENSITIVE)
 *   X<name>     an object the oracle provides
 *   K<cls>#<n>  the object an oracle class provides under name n (any oracle, not the case's)
 *   Y<sid>.<j>  the object step j of script sid built (Scripts: recorded calls, §17.15)
 *   D, Z, C, W, B, H, G, V   a double by its bits, boolean, char, float, byte, short,
 *               BigInteger and an array of these (see decode)
 * For an instance entry the first argument is the receiver.
 *
 * ORACLE-CLASS "~C" makes C only the provider of X objects: nothing is admitted or judged.
 *
 * OUT gets one line per case: id TAB outcome TAB value TAB identity TAB verdict
 *   outcome   R (returned) or T (threw)
 *   value     for R the encoded value; for T the exception's class name
 *   identity  for a returned reference: "arg<i>" if it is (==) argument i, "fresh" if it is
 *             none of them, "-" otherwise
 *   verdict   "-" without an oracle; "ok", "pre", "free" or "FAIL:<reason>" ("free": the
 *             contract leaves this outcome open, so it is not compared with the original)
 * Only observers are used: values are compared by content, never by field layout, so two
 * program versions with different internal classes can be compared (DESIGN.md §5.6, §9.4).
 */
public final class Main {
    static final long TIMEOUT_MS = Long.getLong("architect.timeout", 10000);

    static final class Diverged extends RuntimeException {
        Diverged() { super(null, null, false, false); }
    }

    public static void main(String[] a) throws Exception {
        Oracle oracle = null;
        if (a.length > 2 && !a[2].equals("-")) {
            // "~CLASS": the oracle only provides its objects (X arguments); nothing is judged
            JUDGE = !a[2].startsWith("~");
            oracle = (Oracle) Class.forName(a[2].substring(JUDGE ? 0 : 1)).getDeclaredConstructor().newInstance();
        }
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(a[0]), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(a[1]), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] f = line.split("\t", -1);
                try {
                    out.println(f[0] + "\t" + runCase(f, oracle));
                } catch (Diverged d) {
                    out.println(f[0] + "\tD\t-\t-\tFAIL:did not terminate within " + TIMEOUT_MS + " ms");
                    out.flush();
                    System.exit(3);   // the stuck thread cannot be stopped; the caller marks the rest as not run
                }
            }
        }
    }

    static boolean JUDGE = true;

    static String runCase(String[] f, Oracle oracle) throws Exception {
        String entry = f[1];
        Object[] args = new Object[f.length - 2];
        Method m = resolve(entry);
        Object[] box = new Object[4];
        Oracle o = oracle;
        // the oracle's admits, the call, its check and the encoding through observers all run
        // under the timeout: a rewritten observer is subject code too, and may loop or throw
        Thread t = new Thread(null, () -> {
            // the arguments are built by the program under test (an oracle's recipe calls its
            // constructors), so under the timeout too, and a version that breaks them fails this
            // case, not the whole run. Only the exception's class is recorded: its message may
            // hold identity hash codes, and verdicts are replayed byte for byte
            try {
                Scripts.reset();
                for (int i = 2; i < f.length; i++) args[i - 2] = decode(f[i], o);
            } catch (Throwable e) {
                box[2] = "-\t-\t-\tFAIL:building the arguments threw " + e.getClass().getName();
                return;
            }
            if (o != null && JUDGE) {
                boolean in;
                try {
                    in = o.admits(entry, args);
                } catch (Throwable e) {
                    box[2] = "-\t-\t-\tFAIL:" + ("oracle admits threw " + e).replace('\t', ' ').replace('\n', ' ');
                    return;
                }
                if (!in) {
                    box[2] = "-\t-\t-\tpre";
                    return;
                }
            }
            try {
                if (Modifier.isStatic(m.getModifiers())) {
                    box[0] = m.invoke(null, args);
                } else {
                    Object[] rest = new Object[args.length - 1];
                    System.arraycopy(args, 1, rest, 0, rest.length);
                    box[0] = m.invoke(args[0], rest);
                }
            } catch (InvocationTargetException e) {
                box[1] = e.getCause();
            } catch (ExceptionInInitializerError | NoClassDefFoundError e) {
                box[1] = e;        // the entry's class could not be initialised: what the call threw
            } catch (ReflectiveOperationException e) {
                box[1] = e;
            } catch (IllegalArgumentException e) {
                // the arguments do not fit the entry's parameters (Method.invoke's own check;
                // the method's exceptions arrive wrapped above)
                box[2] = "-\t-\t-\tFAIL:the arguments do not fit the entry";
                return;
            }
            try {
                box[2] = finish(entry, args, box[0], (Throwable) box[1], JUDGE ? o : null);
            } catch (Throwable e) {
                box[3] = e;
            }
        }, "case", 64L << 20);
        t.setDaemon(true);
        t.start();
        t.join(TIMEOUT_MS);
        if (t.isAlive()) {
            throw new Diverged();
        }
        if (box[3] != null) {
            // an observer of the version under test threw while its result was encoded
            return "-\t-\t-\tFAIL:encoding the outcome threw " + box[3].getClass().getName();
        }
        return (String) box[2];
    }

    static String finish(String entry, Object[] args, Object result, Throwable thrown, Oracle oracle) {
        String verdict = "-";
        if (oracle != null) {
            String r;
            try {
                r = oracle.check(entry, args, result, thrown);
            } catch (Throwable e) {
                r = "oracle threw " + e;
            }
            verdict = r == null ? "ok" : r.equals(Oracle.PRE) ? "pre" : r.equals(Oracle.FREE) ? "free"
                    : "FAIL:" + r.replace('\t', ' ').replace('\n', ' ');
        }
        if (thrown != null) {
            return "T\t" + thrown.getClass().getName() + "\t-\t" + verdict;
        }
        String identity = "-";
        if (result != null && !(result instanceof Number) && !(result instanceof Boolean) && !(result instanceof Character)) {
            identity = "fresh";
            for (int i = 0; i < args.length; i++) {
                if (args[i] == result) { identity = "arg" + i; break; }
            }
        }
        return "R\t" + encode(result) + "\t" + identity + "\t" + verdict;
    }

    static Method resolve(String entry) throws Exception {
        int paren = entry.indexOf('(');
        int dot = entry.lastIndexOf('.', paren);
        String owner = entry.substring(0, dot), name = entry.substring(dot + 1, paren), desc = entry.substring(paren);
        // not initialised here: a class whose static initialiser throws (a mutant's, say)
        // fails the case that calls it, inside the case, not the whole run
        Class<?> c = Class.forName(owner, false, Main.class.getClassLoader());
        List<Class<?>> params = new ArrayList<>();
        int i = 1;
        while (desc.charAt(i) != ')') {
            int start = i;
            while (desc.charAt(i) == '[') i++;
            if (desc.charAt(i) == 'L') i = desc.indexOf(';', i);
            i++;
            params.add(type(desc.substring(start, i)));
        }
        Method m;
        try {
            m = c.getDeclaredMethod(name, params.toArray(new Class<?>[0]));
        } catch (NoSuchMethodException e) {
            m = c.getMethod(name, params.toArray(new Class<?>[0]));   // inherited, e.g. after a refactoring moved it up
        }
        m.setAccessible(true);
        return m;
    }

    static Class<?> type(String d) throws ClassNotFoundException {
        switch (d.charAt(0)) {
            case 'I': return int.class;
            case 'J': return long.class;
            case 'Z': return boolean.class;
            case 'C': return char.class;
            case 'D': return double.class;
            case 'F': return float.class;
            case 'B': return byte.class;
            case 'S': return short.class;
            case 'L': return Class.forName(d.substring(1, d.length() - 1).replace('/', '.'), false, Main.class.getClassLoader());
            case '[': return Class.forName(d.replace('/', '.'), false, Main.class.getClassLoader());
            default: throw new IllegalArgumentException("descriptor " + d);
        }
    }

    static Object decode(String s, Oracle oracle) throws Exception {
        switch (s.charAt(0)) {
            case 'N': return null;
            case 'I': return Integer.parseInt(s.substring(1));
            case 'J': return Long.parseLong(s.substring(1));
            case 'S': {
                char[] cs = new char[(s.length() - 1) / 4];
                for (int i = 0; i < cs.length; i++) cs[i] = (char) Integer.parseInt(s.substring(1 + 4 * i, 5 + 4 * i), 16);
                return new String(cs);   // a new object per argument: no accidental sharing
            }
            case 'F': {
                int h = s.indexOf('#');
                Field f = Class.forName(s.substring(1, h)).getDeclaredField(s.substring(h + 1));
                f.setAccessible(true);
                return f.get(null);
            }
            case 'D': return Double.longBitsToDouble(Long.parseUnsignedLong(s.substring(1), 16));
            case 'Z': return s.charAt(1) == '1';
            case 'C': return (char) Integer.parseInt(s.substring(1), 16);   // a char, as encode writes it (C%04x)
            case 'W': return Float.intBitsToFloat(Integer.parseUnsignedInt(s.substring(1), 16));   // a float by its raw bits ('F' names a static field here)
            case 'B': return Byte.parseByte(s.substring(1));     // a byte, as encode writes it
            case 'H': return Short.parseShort(s.substring(1));   // a short, as encode writes it
            case 'G': return new java.math.BigInteger(s.substring(1));   // a BigInteger, in decimal
            case 'V': {
                // an array argument: V<component descriptor>{e1,e2,...}, elements in this same
                // encoding (nested arrays as V... in braces), a new array per argument
                int open = s.indexOf('{');
                Class<?> comp = type(s.substring(1, open));
                List<String> parts = new ArrayList<>();
                int depth = 0, from = open + 1;
                for (int i = open + 1; i < s.length() - 1; i++) {
                    char c = s.charAt(i);
                    if (c == '{') depth++;
                    else if (c == '}') depth--;
                    else if (c == ',' && depth == 0) { parts.add(s.substring(from, i)); from = i + 1; }
                }
                if (from < s.length() - 1) parts.add(s.substring(from, s.length() - 1));
                Object arr = java.lang.reflect.Array.newInstance(comp, parts.size());
                for (int i = 0; i < parts.size(); i++) java.lang.reflect.Array.set(arr, i, decode(parts.get(i), oracle));
                return arr;
            }
            case 'X': {
                Object o = oracle == null ? null : oracle.object(s.substring(1));
                if (o == null) throw new IllegalArgumentException("no oracle object " + s);
                return o;
            }
            case 'K': {
                // an object a named oracle class provides: K<oracle class>#<name> (recorded calls, §17.15)
                // one object per name within a case, as in the program it was recorded from
                Object o = Scripts.NAMED.get().get(s);
                if (o != null) return o;
                int h = s.indexOf('#');
                Oracle k = (Oracle) Class.forName(s.substring(1, h)).getDeclaredConstructor().newInstance();
                o = k.object(s.substring(h + 1));
                if (o == null) throw new IllegalArgumentException("no oracle object " + s);
                Scripts.NAMED.get().put(s, o);
                return o;
            }
            case 'Y': return Scripts.object(s, oracle);
            default: throw new IllegalArgumentException("argument " + s);
        }
    }

    /** A value by content, so two program versions can be compared through observers. A type
     *  the harness cannot observe is printed as ?<class>, which the gates treat as a failure. */
    static final int MAX_DEPTH = 8;

    static String encode(Object v) {
        return encode(v, 0);
    }

    static String encode(Object v, int depth) {
        if (v == null) return "N";
        if (v instanceof Integer) return "I" + v;
        if (v instanceof Long) return "J" + v;
        if (v instanceof Short) return "H" + v;
        if (v instanceof Byte) return "B" + v;
        if (v instanceof Boolean) return "Z" + ((Boolean) v ? 1 : 0);
        if (v instanceof Character) return "C" + String.format("%04x", (int) (Character) v);
        if (v instanceof Double) return "D" + Long.toHexString(Double.doubleToRawLongBits((Double) v));
        if (v instanceof Float) return "F" + Integer.toHexString(Float.floatToRawIntBits((Float) v));
        if (v instanceof java.math.BigInteger) return "G" + v;
        if (v instanceof java.util.List) {
            // a list by its elements in order, Q<n>[e1,...]: the list's own class is not observed
            List<?> l = (List<?>) v;
            StringBuilder b = new StringBuilder("Q" + l.size() + "[");
            for (int i = 0; i < l.size(); i++) b.append(i == 0 ? "" : ",").append(encode(l.get(i), depth + 1));
            return b.append("]").toString();
        }
        if (v instanceof String) {
            StringBuilder b = new StringBuilder("S");
            for (char c : ((String) v).toCharArray()) b.append(String.format("%04x", (int) c));
            return b.toString();
        }
        if (v.getClass().isArray() && !v.getClass().getComponentType().isPrimitive() || v instanceof int[]
                || v instanceof long[] || v instanceof char[] || v instanceof byte[] || v instanceof boolean[]
                || v instanceof short[] || v instanceof double[] || v instanceof float[]) {
            int n = java.lang.reflect.Array.getLength(v);
            StringBuilder b = new StringBuilder("A" + n + "[");
            for (int i = 0; i < n; i++) b.append(i == 0 ? "" : ",").append(encode(java.lang.reflect.Array.get(v, i), depth + 1));
            return b.append("]").toString();
        }
        if (depth >= MAX_DEPTH) return "?depth:" + v.getClass().getName();   // an observer that returns its own type
        String seen = observe(v, depth);
        return seen != null ? seen : "?" + v.getClass().getName();
    }

    /** The boundary's observers (-Darchitect.observers=FILE: one owner.name(descriptor) per
     *  line, no arguments). An object of an observed type is written O<type>{v1,v2,...}: the
     *  observers' results in the file's order, so two versions with different fields compare
     *  equal when every observer agrees. Null if no observer applies. */
    static List<Method> OBSERVERS;
    static List<Class<?>> OBSERVED;      // the owner each observer is named under in the boundary

    static synchronized void loadObservers() {
        if (OBSERVERS == null) {
            List<Method> ms = new ArrayList<>();
            List<Class<?>> os = new ArrayList<>();
            String f = System.getProperty("architect.observers");
            if (f != null) {
                try {
                    for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(f), StandardCharsets.UTF_8)) {
                        if (line.isBlank()) continue;
                        String sig = line.trim();
                        ms.add(resolve(sig));
                        os.add(Class.forName(sig.substring(0, sig.lastIndexOf('.', sig.indexOf('(')))));
                    }
                } catch (Exception e) {
                    throw new IllegalStateException("observers: " + e, e);
                }
            }
            OBSERVED = os;
            OBSERVERS = ms;
        }
    }

    static String observe(Object v, int depth) {
        loadObservers();
        Class<?> owner = null;
        StringBuilder b = null;
        for (int k = 0; k < OBSERVERS.size(); k++) {
            Method m = OBSERVERS.get(k);
            Class<?> named = OBSERVED.get(k);
            if (Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 0 || !named.isInstance(v)) continue;
            if (owner == null) {
                owner = named;
                b = new StringBuilder("O" + owner.getName() + "{");
            } else if (named != owner) {
                continue;            // the observers of the first type that applies
            } else {
                b.append(',');
            }
            try {
                b.append(encode(m.invoke(v), depth + 1));
            } catch (InvocationTargetException e) {
                b.append("T").append(e.getCause().getClass().getName());
            } catch (ReflectiveOperationException e) {
                return null;
            }
        }
        return b == null ? null : b.append('}').toString();
    }
}
