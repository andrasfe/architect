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
import com.sun.jdi.event.BreakpointEvent;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.EventSet;
import com.sun.jdi.event.MethodEntryEvent;
import com.sun.jdi.event.MethodExitEvent;
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.request.BreakpointRequest;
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
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
 *   cap    N                         at most N calls are recorded between two marks. After that the
 *                                    debugger lets go until the next mark, so a test that makes
 *                                    a call 50,000 times runs at full speed instead of taking hours
 *
 * OUT, in the order things happened:
 *
 *   C TAB n TAB entry TAB arg...     recorded call n; arguments in the case format, receiver
 *                                    first (for a constructor the new object)
 *   R TAB n TAB value                call n returned value ("-" for void; nothing for a throw)
 *   K TAB @id:class TAB K...         that object is what an oracle's object(name) returned
 *   M                                a mark
 *   T                                the cap was reached: calls up to the next mark are missing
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
        int cap = Integer.MAX_VALUE;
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
                    case "cap": cap = Integer.parseInt(f[1]); break;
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
        List<EventRequest> watch = new ArrayList<>();
        List<BreakpointRequest> next = new ArrayList<>();      // set while a capped test runs on
        for (String c : classes) {
            for (String pat : new String[] {c, c + "$*"}) {
                MethodEntryRequest r = vm.eventRequestManager().createMethodEntryRequest();
                r.addClassFilter(pat);
                r.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
                r.enable();
                watch.add(r);
                MethodExitRequest x = vm.eventRequestManager().createMethodExitRequest();
                x.addClassFilter(pat);
                x.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
                x.enable();
                watch.add(x);
            }
        }
        Map<ThreadReference, Deque<Frame>> stacks = new HashMap<>();
        Map<ThreadReference, String> pendingName = new HashMap<>();
        int n = 0, since = 0;           // recorded calls, and those since the last mark
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(a[1]), StandardCharsets.UTF_8))) {
            loop:
            while (true) {
                EventSet set = vm.eventQueue().remove();
                for (Event e : set) {
                    if (e instanceof VMDeathEvent || e instanceof VMDisconnectEvent) break loop;
                    if (e instanceof BreakpointEvent) {        // the next test starts: watch again
                        out.println("M");
                        since = 0;
                        stacks.clear();
                        vm.eventRequestManager().deleteEventRequests(next);
                        next.clear();
                        for (EventRequest r : watch) r.enable();
                    } else if (!next.isEmpty()) {
                        continue;                              // sent before the debugger let go
                    } else if (e instanceof MethodEntryEvent me) {
                        Method m = me.method();
                        String owner = m.declaringType().name();
                        ThreadReference th = me.thread();
                        if (marks.contains(owner + "." + m.name())) {
                            out.println("M");
                            since = 0;
                            continue;
                        }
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
                        st.push(new Frame(depth, entry == null ? -1 : n, m));
                        if (entry == null) continue;
                        if (since >= cap && letGo(vm, marks, next)) {
                            // no method event may stay on: one is enough to keep the JVM interpreting
                            for (EventRequest r : watch) r.disable();
                            out.println("T");
                            continue;
                        }
                        since++;
                        StackFrame fr = th.frame(0);
                        StringBuilder b = new StringBuilder();
                        if (!m.isStatic()) b.append('\t').append(encode(vm, owners, fr.thisObject(), 0));
                        for (Value v : fr.getArgumentValues()) b.append('\t').append(encode(vm, owners, v, 0));
                        out.println("C\t" + n + "\t" + entry + b);
                        n++;
                    } else if (e instanceof MethodExitEvent mx) {
                        ThreadReference th = mx.thread();
                        Method m = mx.method();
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

    /** Breakpoints on every mark method; false (nothing set) if one of their classes is not loaded yet. */
    static boolean letGo(VirtualMachine vm, Set<String> marks, List<BreakpointRequest> next) {
        List<Method> at = new ArrayList<>();
        for (String k : marks) {
            int before = at.size(), d = k.lastIndexOf('.');
            for (ReferenceType t : vm.classesByName(k.substring(0, d))) {
                for (Method m : t.methodsByName(k.substring(d + 1))) if (m.location() != null) at.add(m);
            }
            if (at.size() == before) return false;
        }
        for (Method m : at) {
            BreakpointRequest b = vm.eventRequestManager().createBreakpointRequest(m.location());
            b.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
            b.enable();
            next.add(b);
        }
        return !at.isEmpty();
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
