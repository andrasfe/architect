package architect.harness;

import com.sun.jdi.ArrayReference;
import com.sun.jdi.Bootstrap;
import com.sun.jdi.BooleanValue;
import com.sun.jdi.ByteValue;
import com.sun.jdi.CharValue;
import com.sun.jdi.DoubleValue;
import com.sun.jdi.Field;
import com.sun.jdi.FloatValue;
import com.sun.jdi.IntegerValue;
import com.sun.jdi.LongValue;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ShortValue;
import com.sun.jdi.StackFrame;
import com.sun.jdi.StringReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.LaunchingConnector;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.EventSet;
import com.sun.jdi.event.MethodEntryEvent;
import com.sun.jdi.event.MethodExitEvent;
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.MethodEntryRequest;
import com.sun.jdi.request.MethodExitRequest;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Records the calls a program makes at given methods, with where every object passed came from
 * (DESIGN.md §17.15): the input of recorded root cases (calls the original's tests make at the
 * boundary) and of child cases (calls a split's glue makes at its children).
 *
 *   java -cp harness architect.harness.Record SPEC OUT CLASSPATH MAIN-CLASS ARG...
 *
 * runs MAIN-CLASS in a second JVM under the debugger interface (JDI). Nothing about the program
 * is changed: the debugger only observes. SPEC has one directive per line (tab separated):
 *
 *   call   OWNER  NAME(DESCRIPTOR) [ENTRY]  record entering this method, logged as ENTRY if
 *                                    given (an implementation of an interface method); NAME may be &lt;init&gt;;
 *                                    "&lt;init&gt;*" means every constructor of OWNER, "*" every
 *                                    method and constructor)
 *   lib    CLASS                     a call whose caller is CLASS (or a class nested in it) is
 *                                    not recorded: the program calling itself; CLASS ending
 *                                    in "." is a package prefix (e.g. "java.")
 *   from   CLASS                     if any are given, only calls whose caller is one of these
 *                                    (or nested in one) are recorded
 *   owner  CLASS                     static fields of CLASS may hold objects passed (F encoding)
 *   oracle CLASS                     objects returned by CLASS.object(String) are named (K lines)
 *   mark   CLASS  NAME               entering CLASS.NAME writes a mark line (a test starts)
 *
 * OUT, in the order things happened:
 *
 *   C TAB n TAB entry TAB arg...     recorded call n; arguments in the case format, receiver
 *                                    first (for a constructor the new object)
 *   R TAB n TAB value                call n returned value ("-" for void; nothing for a throw)
 *   K TAB @id:class TAB K...         that object is what an oracle's object(name) returned
 *   M                                a mark
 *   T                                the test made more than architect.record.max_calls
 *                                    recorded calls: nothing more is recorded until the next mark
 *
 * An object is written @&lt;id&gt;:&lt;class&gt; (its identity, so a later call can be seen to use it;
 * a K line names an oracle's object), a static field's value F&lt;class&gt;#&lt;field&gt;,
 * an array of values V&lt;component&gt;{...}, an array holding objects L&lt;component&gt;{...}.
 */
public final class Record {
    record Frame(int depth, int n, Method m) {}

    public static void main(String[] a) throws Exception {
        Map<String, String> calls = new HashMap<>();
        Set<String> ctorAll = new HashSet<>(), every = new HashSet<>(), lib = new HashSet<>(), from = new HashSet<>(), classes = new TreeSet<>();
        List<String> owners = new ArrayList<>(), oracles = new ArrayList<>();
        Set<String> marks = new HashSet<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(a[0]), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] f = line.split("\t", -1);
                switch (f[0]) {
                    case "call":
                        if (f[2].equals("<init>*")) ctorAll.add(f[1]);
                        else if (f[2].equals("*")) every.add(f[1]);
                        else calls.put(f[1] + "." + f[2], f.length > 3 ? f[3] : f[1] + "." + f[2]);
                        classes.add(f[1]);
                        break;
                    case "lib": lib.add(f[1]); break;
                    case "from": from.add(f[1]); break;
                    case "owner": owners.add(f[1]); break;
                    case "oracle": oracles.add(f[1]); classes.add(f[1]); break;
                    case "mark": marks.add(f[1] + "." + f[2]); classes.add(f[1]); break;
                    default: throw new IllegalArgumentException("spec: " + line);
                }
            }
        }
        LaunchingConnector lc = Bootstrap.virtualMachineManager().defaultConnector();
        Map<String, Connector.Argument> args = lc.defaultArguments();
        args.get("options").setValue("-Xss8m -XX:-OmitStackTraceInFastThrow -Darchitect.timeout=600000 -cp \"" + a[2] + "\""
                + (System.getProperty("architect.scripts") != null ? " -Darchitect.scripts=\"" + System.getProperty("architect.scripts") + "\"" : "")
                + (System.getProperty("architect.observers") != null ? " -Darchitect.observers=\"" + System.getProperty("architect.observers") + "\"" : ""));
        StringBuilder main = new StringBuilder(a[3]);
        for (int i = 4; i < a.length; i++) main.append(" \"").append(a[i]).append('"');
        args.get("main").setValue(main.toString());
        VirtualMachine vm = lc.launch(args);
        Trace.drain(vm.process().getInputStream());
        Trace.drain(vm.process().getErrorStream());
        // one request pair per group of classes that share a package prefix (at most three
        // segments): the JDWP agent checks every request's filter on every method event, so
        // one filter per class made a call-heavy program (a digest of a megabyte) crawl. Events
        // of other classes under a prefix are dropped below (wanted).
        Map<String, List<String>> groups = new TreeMap<>();
        for (String c : classes) {
            String[] seg = c.split("\\.");
            int k = Math.min(3, seg.length - 1);
            groups.computeIfAbsent(k == 0 ? c : String.join(".", Arrays.copyOf(seg, k)), x -> new ArrayList<>()).add(c);
        }
        List<String> patterns = new ArrayList<>();
        for (Map.Entry<String, List<String>> g : groups.entrySet()) {
            if (g.getValue().size() > 1) patterns.add(g.getKey() + ".*");
            else { patterns.add(g.getValue().get(0)); patterns.add(g.getValue().get(0) + "$*"); }
        }
        // requests that may pause until the next mark: those whose classes hold no mark or oracle
        List<EventRequest> pausable = new ArrayList<>();
        for (String pat : patterns) {
            MethodEntryRequest r = vm.eventRequestManager().createMethodEntryRequest();
            r.addClassFilter(pat);
            r.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
            r.enable();
            MethodExitRequest x = vm.eventRequestManager().createMethodExitRequest();
            x.addClassFilter(pat);
            x.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
            x.enable();
            String pre = pat.endsWith(".*") ? pat.substring(0, pat.length() - 1) : null;
            boolean holds = false;
            for (String c : classes) {
                boolean in = pre != null ? c.startsWith(pre) : c.equals(pat) || pat.equals(c + "$*");
                if (in && (oracles.contains(c) || marks.stream().anyMatch(k -> k.startsWith(c + ".")))) holds = true;
            }
            if (!holds) { pausable.add(r); pausable.add(x); }
        }
        // a test that makes more calls than this is cut off (a T line): its later calls would
        // only make scripts too long to replay, and recording them costs a debugger round trip each
        // only a program with marks (a test suite) is cut off; without them (root cases replayed
        // for gate child-cases) every call is recorded
        int maxCalls = marks.isEmpty() ? 0 : Integer.getInteger("architect.record.max_calls", 10000);
        int inTest = 0;
        boolean paused = false;
        Map<ThreadReference, Deque<Frame>> stacks = new HashMap<>();
        Map<ThreadReference, String> pendingName = new HashMap<>();
        int n = 0;
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(a[1]), StandardCharsets.UTF_8))) {
            loop:
            while (true) {
                EventSet set = vm.eventQueue().remove();
                for (Event e : set) {
                    if (e instanceof VMDeathEvent || e instanceof VMDisconnectEvent) break loop;
                    if (e instanceof MethodEntryEvent me) {
                        Method m = me.method();
                        String owner = m.declaringType().name();
                        if (!classes.contains(owner) && !classes.contains(top(owner))) continue;
                        ThreadReference th = me.thread();
                        if (marks.contains(owner + "." + m.name())) {
                            out.println("M");
                            inTest = 0;
                            if (paused) {
                                for (EventRequest q : pausable) q.enable();
                                paused = false;
                            }
                            continue;
                        }
                        if (paused) continue;
                        if (oracles.contains(owner) && m.name().equals("object") && m.signature().equals("(Ljava/lang/String;)Ljava/lang/Object;")) {
                            Value v = th.frame(0).getArgumentValues().get(0);
                            if (v instanceof StringReference s) pendingName.put(th, "K" + owner + "#" + s.value());
                            continue;
                        }
                        String key = owner + "." + m.name() + m.signature();
                        String entry = calls.get(key);
                        if (entry == null && (m.isConstructor() && ctorAll.contains(owner) || every.contains(owner))
                                && !m.isStaticInitializer() && !m.isSynthetic() && !m.isBridge()) entry = key;
                        int depth = th.frameCount();
                        Deque<Frame> st = stacks.computeIfAbsent(th, k -> new ArrayDeque<>());
                        while (!st.isEmpty() && st.peek().depth() >= depth) st.pop();     // left by a throw
                        if (entry != null && depth >= 2) {
                            String cc = top(th.frame(1).location().declaringType().name());
                            if (isLib(lib, cc) || !from.isEmpty() && !from.contains(cc)) entry = null;
                        } else {
                            entry = null;
                        }
                        // every entry is pushed, recorded or not, so an exit is never matched to
                        // a stale frame that a throw left behind
                        if (entry != null && maxCalls > 0 && ++inTest > maxCalls && st.stream().noneMatch(f -> f.n() >= 0) && !pausable.isEmpty()) {
                            out.println("T");
                            for (EventRequest q : pausable) q.disable();
                            paused = true;
                            stacks.clear();
                            continue;
                        }
                        st.push(new Frame(depth, entry == null ? -1 : n, m));
                        if (entry == null) continue;
                        StackFrame fr = th.frame(0);
                        StringBuilder b = new StringBuilder();
                        if (!m.isStatic()) b.append('\t').append(encode(vm, owners, fr.thisObject(), 0));
                        List<Value> argv;
                        try {
                            argv = fr.getArgumentValues();
                        } catch (com.sun.jdi.InternalException ex) {
                            // JDWP cannot read this frame's arguments (seen with an inner class's
                            // constructor): the call is kept with arguments the recorder drops
                            // as unencodable, never with made-up values
                            System.err.println("recorder: arguments of " + entry + " unreadable: " + ex.getMessage());
                            argv = null;
                        }
                        if (argv == null) for (int k = 0; k < m.argumentTypeNames().size(); k++) b.append("\t?");
                        else for (Value v : argv) b.append('\t').append(encode(vm, owners, v, 0));
                        out.println("C\t" + n + "\t" + entry + b);
                        n++;
                    } else if (e instanceof MethodExitEvent mx) {
                        ThreadReference th = mx.thread();
                        Method m = mx.method();
                        String xo = m.declaringType().name();
                        if (!classes.contains(xo) && !classes.contains(top(xo))) continue;
                        if (oracles.contains(m.declaringType().name()) && m.name().equals("object")) {
                            String name = pendingName.remove(th);
                            if (name != null && mx.returnValue() instanceof ObjectReference o) {
                                o.disableCollection();
                                out.println("K\t@" + o.uniqueID() + ":" + o.referenceType().name() + "\t" + name);
                            }
                            continue;
                        }
                        Deque<Frame> st = stacks.get(th);
                        if (st == null || st.isEmpty()) continue;
                        int depth = th.frameCount();
                        while (!st.isEmpty() && st.peek().depth() > depth) st.pop();     // left by a throw
                        if (st.isEmpty() || st.peek().depth() != depth || !st.peek().m().equals(m)) continue;
                        Frame f = st.pop();
                        if (f.n() >= 0) {
                            out.println("R\t" + f.n() + "\t" + (m.returnTypeName().equals("void") ? "-"
                                    : encode(vm, owners, mx.returnValue(), 0)));
                        }
                    }
                }
                set.resume();
            }
        }
        // a debuggee that crashed or stopped on a case that did not terminate (exit 3) left a
        // partial log: an error, never a shorter recording that passes
        int rc = vm.process().waitFor();
        if (rc != 0) {
            System.err.println("the recorded program exited with " + rc);
            System.exit(rc == 3 ? 3 : 2);
        }
    }

    static final Set<String> BOXES = Set.of("Integer", "Long", "Boolean", "Character", "Double", "Float", "Byte", "Short");

    static boolean isLib(Set<String> lib, String cls) {
        if (lib.contains(cls)) return true;
        for (int d = cls.indexOf('.'); d >= 0; d = cls.indexOf('.', d + 1)) {
            if (lib.contains(cls.substring(0, d + 1))) return true;
        }
        return false;
    }

    static String top(String cls) {
        int d = cls.indexOf('$');
        return d < 0 ? cls : cls.substring(0, d);
    }

    static String encode(VirtualMachine vm, List<String> owners, Value v, int depth) {
        if (v == null) return "N";
        if (v instanceof IntegerValue i) return "I" + i.value();
        if (v instanceof LongValue l) return "J" + l.value();
        if (v instanceof BooleanValue z) return "Z" + (z.value() ? 1 : 0);
        if (v instanceof CharValue c) return String.format("C%04x", (int) c.value());
        if (v instanceof DoubleValue d) return "D" + Long.toHexString(Double.doubleToRawLongBits(d.value()));
        if (v instanceof FloatValue f) return "W" + Integer.toHexString(Float.floatToRawIntBits(f.value()));
        if (v instanceof ByteValue b) return "B" + b.value();
        if (v instanceof ShortValue s) return "H" + s.value();
        if (v instanceof StringReference s) {
            StringBuilder b = new StringBuilder("S");
            for (char c : s.value().toCharArray()) b.append(String.format("%04x", (int) c));
            return b.toString();
        }
        if (v instanceof ArrayReference arr && depth < 4) {
            String sig = arr.referenceType().signature();       // [Ljava/lang/String; or [I
            StringBuilder b = new StringBuilder("V" + sig.substring(1) + "{");
            List<Value> vs = arr.getValues();
            boolean objects = false;
            for (int i = 0; i < vs.size(); i++) {
                String x = encode(vm, owners, vs.get(i), depth + 1);
                if (x.startsWith("?") || x.startsWith("V") && x.contains("@") || x.startsWith("L")) {
                    return "?" + arr.referenceType().name();        // nested arrays of objects are not rebuilt
                }
                objects |= x.startsWith("@") || x.startsWith("F");
                b.append(i == 0 ? "" : ",").append(x);
            }
            b.append('}');
            // an array holding objects: L<component>{...}, its elements by identity (a result
            // whose elements later calls use; it is not rebuilt as an argument)
            return objects ? "L" + b.substring(1) : b.toString();
        }
        if (v instanceof ObjectReference o) {
            String box = o.referenceType().name();
            if (box.startsWith("java.lang.") && BOXES.contains(box.substring(10))) {
                Field f = o.referenceType().fieldByName("value");
                if (f != null) return encode(vm, owners, o.getValue(f), depth);
            }
            for (String c : owners) {
                for (ReferenceType t : vm.classesByName(c)) {
                    for (Field f : t.fields()) {
                        if (f.isStatic() && !f.isSynthetic() && o.equals(t.getValue(f))) return "F" + t.name() + "#" + f.name();
                    }
                }
            }
            o.disableCollection();          // the id stays this object's for the whole run
            return "@" + o.uniqueID() + ":" + o.referenceType().name();
        }
        return "?" + v.type().name();
    }

    private Record() {}
}
