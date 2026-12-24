package architect.harness;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Objects built by replaying recorded calls (DESIGN.md §17.15). A case argument Y&lt;sid&gt;.&lt;j&gt;
 * is the object that step j of script sid produced: its result, or for a constructor the new
 * object; Y&lt;sid&gt;.&lt;j&gt;[k] is element k of the array step j returned. Scripts come from -Darchitect.scripts=FILE, one step per line:
 *
 *   sid TAB j TAB entry TAB arg...
 *
 * steps in order from 0; entry is owner.name(descriptor), owner.&lt;init&gt;(descriptor), or "=" (the
 * step produces its one argument as built, e.g. an oracle's X object that later steps reuse); an
 * argument is in the case format, or R&lt;j&gt; (R&lt;j&gt;[k]) for what step j of the same script produced. A
 * script runs once per case, on the case's thread and under its timeout, before the call; a
 * step that throws produces nothing, and an argument naming it cannot be built (the case
 * then fails to build on every version alike). Objects are shared within the case: the
 * receiver and an argument built by the same script are the same objects, as in the program
 * the calls were recorded from.
 */
final class Scripts {
    static final Object NOTHING = new Object();
    static Map<String, List<String[]>> SCRIPTS;
    static final ThreadLocal<Map<String, Object[]>> BUILT = ThreadLocal.withInitial(HashMap::new);
    static final ThreadLocal<Map<String, Object>> NAMED = ThreadLocal.withInitial(HashMap::new);

    static synchronized Map<String, List<String[]>> load() {
        if (SCRIPTS == null) {
            Map<String, List<String[]>> m = new HashMap<>();
            String f = System.getProperty("architect.scripts");
            if (f != null) {
                try {
                    for (String line : Files.readAllLines(Path.of(f), StandardCharsets.UTF_8)) {
                        if (line.isEmpty()) continue;
                        String[] p = line.split("\t", -1);
                        List<String[]> steps = m.computeIfAbsent(p[0], k -> new ArrayList<>());
                        if (Integer.parseInt(p[1]) != steps.size()) throw new IllegalStateException("script " + p[0] + " out of order");
                        steps.add(p);
                    }
                } catch (java.io.IOException e) {
                    throw new IllegalStateException("scripts: " + e, e);
                }
            }
            SCRIPTS = m;
        }
        return SCRIPTS;
    }

    static void reset() {
        BUILT.get().clear();
        NAMED.get().clear();
    }

    static Object object(String ref, Oracle oracle) throws Exception {
        int dot = ref.lastIndexOf('.');
        String sid = ref.substring(1, dot);
        Object[] made = BUILT.get().get(sid);
        if (made == null) {
            made = run(sid, oracle);
            BUILT.get().put(sid, made);
        }
        return pick(made, ref.substring(dot + 1));
    }

    /** What step "j" produced, or element k of the array step "j[k]" produced. */
    static Object pick(Object[] made, String ref) {
        int b = ref.indexOf('[');
        int j = Integer.parseInt(b < 0 ? ref : ref.substring(0, b));
        if (j >= made.length || made[j] == NOTHING) throw new IllegalStateException("script step " + j + " produced nothing");
        Object o = made[j];
        if (b < 0) return o;
        int k = Integer.parseInt(ref.substring(b + 1, ref.length() - 1));
        if (o == null || !o.getClass().isArray() || k >= java.lang.reflect.Array.getLength(o)) {
            throw new IllegalStateException("script step " + j + " has no element " + k);
        }
        return java.lang.reflect.Array.get(o, k);
    }

    static Object[] run(String sid, Oracle oracle) throws Exception {
        List<String[]> steps = load().get(sid);
        if (steps == null) throw new IllegalArgumentException("no script " + sid);
        Object[] made = new Object[steps.size()];
        java.util.Arrays.fill(made, NOTHING);
        for (int j = 0; j < steps.size(); j++) {
            String[] p = steps.get(j);
            String entry = p[2];
            Object[] args = new Object[p.length - 3];
            try {
                for (int i = 3; i < p.length; i++) {
                    String v = p[i];
                    if (v.startsWith("R") && v.length() > 1 && Character.isDigit(v.charAt(1))) {
                        args[i - 3] = pick(made, v.substring(1));
                    } else {
                        args[i - 3] = Main.decode(v, oracle);
                    }
                }
            } catch (RuntimeException e) {
                continue;             // an argument this step needs was not produced
            }
            try {
                if (entry.equals("=")) {
                    made[j] = args[0];        // an object as it is built (an oracle's X object, to be used twice)
                } else if (entry.contains(".<init>(")) {
                    Constructor<?> c = constructor(entry);
                    made[j] = c.newInstance(args);
                } else {
                    Method m = Main.resolve(entry);
                    if (Modifier.isStatic(m.getModifiers())) {
                        made[j] = m.invoke(null, args);
                    } else {
                        Object[] rest = new Object[args.length - 1];
                        System.arraycopy(args, 1, rest, 0, rest.length);
                        made[j] = m.invoke(args[0], rest);
                    }
                }
            } catch (InvocationTargetException | IllegalArgumentException e) {
                // the step threw (as it may have when it was recorded): it produces nothing
            }
        }
        return made;
    }

    static Constructor<?> constructor(String entry) throws Exception {
        int paren = entry.indexOf('(');
        String owner = entry.substring(0, entry.lastIndexOf('.', paren)), desc = entry.substring(paren);
        List<Class<?>> params = new ArrayList<>();
        int i = 1;
        while (desc.charAt(i) != ')') {
            int start = i;
            while (desc.charAt(i) == '[') i++;
            if (desc.charAt(i) == 'L') i = desc.indexOf(';', i);
            i++;
            params.add(Main.type(desc.substring(start, i)));
        }
        Constructor<?> c = Class.forName(owner).getDeclaredConstructor(params.toArray(new Class<?>[0]));
        c.setAccessible(true);
        return c;
    }

    private Scripts() {}
}
