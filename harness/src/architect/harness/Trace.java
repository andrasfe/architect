package architect.harness;

import com.sun.jdi.Bootstrap;
import com.sun.jdi.Field;
import com.sun.jdi.IntegerValue;
import com.sun.jdi.LongValue;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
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
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.MethodEntryRequest;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Which nodes one call passes through (DESIGN.md §14.2, §16.9 "Locating the contract").
 *
 *   java -cp harness architect.harness.Trace CASE TARGETS OUT CLASSPATH [ORACLE-CLASS]
 *
 * Runs the one case in CASE (the harness's case format) with architect.harness.Main (and the
 * oracle class, which may provide named argument objects) in a
 * second JVM under the debugger interface (JDI), and records every entry into a method that
 * TARGETS names. TARGETS has one line per target:
 *
 *   node TAB role TAB class TAB name(descriptor) TAB entry
 *
 * meaning "entering name(descriptor) in class (or a class nested in it) is a call at node,
 * which replays as entry". A line whose role is "owner" only names a class whose static
 * fields may hold the objects passed (a receiver such as Matcher.CASE_SENSITIVE). OUT gets one line per call, in the order they happened:
 *
 *   index TAB parent-index TAB node TAB role TAB entry TAB arg TAB arg ...
 *
 * where parent-index is the closest enclosing recorded call on the same thread (-1 for none),
 * and arguments (receiver first for an instance method) are in the case format. An object
 * that is the value of a static field of a target class is written F<class>#<field>; any other
 * object is ?<class>, which cannot be replayed. Nothing about the program is changed: the
 * debugger only observes.
 */
public final class Trace {
    record Target(String node, String role, String entry) {}

    public static void main(String[] a) throws Exception {
        Map<String, List<Target>> targets = new HashMap<>();
        Set<String> classes = new TreeSet<>(), owners = new TreeSet<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(a[1]), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] f = line.split("\t", -1);
                owners.add(f[2]);
                if (f[1].equals("owner")) continue;
                targets.computeIfAbsent(f[2] + "." + f[3], k -> new ArrayList<>()).add(new Target(f[0], f[1], f[4]));
                classes.add(f[2]);
            }
        }
        LaunchingConnector lc = Bootstrap.virtualMachineManager().defaultConnector();
        Map<String, Connector.Argument> args = lc.defaultArguments();
        String scripts = System.getProperty("architect.scripts");     // recorded call scripts the case names
        args.get("options").setValue("-Xss8m -XX:-OmitStackTraceInFastThrow -Darchitect.timeout=600000"
                + (scripts != null ? " \"-Darchitect.scripts=" + scripts + "\"" : "") + " -cp \"" + a[3] + "\"");
        String oracle = a.length > 4 ? a[4] : "-";
        args.get("main").setValue("architect.harness.Main \"" + a[0] + "\" \"" + a[2] + ".run\" " + oracle);
        VirtualMachine vm = lc.launch(args);
        drain(vm.process().getInputStream());
        drain(vm.process().getErrorStream());
        for (String c : classes) {
            for (String pat : new String[] {c, c + "$*"}) {
                MethodEntryRequest r = vm.eventRequestManager().createMethodEntryRequest();
                r.addClassFilter(pat);
                r.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
                r.enable();
            }
        }
        Map<ThreadReference, Deque<long[]>> stacks = new HashMap<>();
        int n = 0;
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(a[2]), StandardCharsets.UTF_8))) {
            loop:
            while (true) {
                EventSet set = vm.eventQueue().remove();
                for (Event e : set) {
                    if (e instanceof VMDeathEvent || e instanceof VMDisconnectEvent) break loop;
                    if (!(e instanceof MethodEntryEvent me)) continue;
                    Method m = me.method();
                    List<Target> ts = lookup(targets, m.declaringType().name(), m.name() + m.signature());
                    if (ts == null) continue;
                    if (m.isStatic()) {
                        // a static helper with an interface method's name is not its implementation
                        List<Target> keep = new ArrayList<>();
                        for (Target t : ts) {
                            if (t.entry().startsWith(m.declaringType().name() + ".")) keep.add(t);
                        }
                        ts = keep;
                        if (ts.isEmpty()) continue;
                    }
                    ThreadReference th = me.thread();
                    StackFrame fr = th.frame(0);
                    int depth = th.frameCount();
                    Deque<long[]> st = stacks.computeIfAbsent(th, k -> new ArrayDeque<>());
                    while (!st.isEmpty() && st.peek()[0] >= depth) st.pop();
                    long parent = st.isEmpty() ? -1 : st.peek()[1];
                    StringBuilder b = new StringBuilder();
                    if (!m.isStatic()) b.append('\t').append(encode(vm, owners, fr.thisObject()));
                    for (Value v : fr.getArgumentValues()) b.append('\t').append(encode(vm, owners, v));
                    for (Target t : ts) {
                        out.println(n + "\t" + parent + "\t" + t.node() + "\t" + t.role() + "\t" + t.entry() + b);
                    }
                    st.push(new long[] {depth, n});
                    n++;
                }
                set.resume();
            }
        }
    }

    static List<Target> lookup(Map<String, List<Target>> targets, String cls, String key) {
        for (String c = cls; ; ) {
            List<Target> ts = targets.get(c + "." + key);
            if (ts != null) return ts;
            int d = c.lastIndexOf('$');
            if (d < 0) return null;
            c = c.substring(0, d);
        }
    }

    static String encode(VirtualMachine vm, Set<String> owners, Value v) {
        if (v == null) return "N";
        if (v instanceof IntegerValue i) return "I" + i.value();
        if (v instanceof LongValue l) return "J" + l.value();
        if (v instanceof StringReference s) {
            StringBuilder b = new StringBuilder("S");
            for (char c : s.value().toCharArray()) b.append(String.format("%04x", (int) c));
            return b.toString();
        }
        if (v instanceof ObjectReference o) {
            for (String c : owners) {
                for (ReferenceType t : vm.classesByName(c)) {
                    for (Field f : t.fields()) {
                        if (f.isStatic() && o.equals(t.getValue(f))) {
                            return "F" + t.name() + "#" + f.name();
                        }
                    }
                }
            }
            return "?" + o.referenceType().name();
        }
        return "?" + v.type().name();
    }

    static void drain(InputStream s) {
        Thread t = new Thread(() -> {
            try {
                s.transferTo(OutputStreamNull.INSTANCE);
            } catch (Exception ignored) {
                // the target exited
            }
        });
        t.setDaemon(true);
        t.start();
    }

    static final class OutputStreamNull extends java.io.OutputStream {
        static final OutputStreamNull INSTANCE = new OutputStreamNull();

        @Override
        public void write(int b) {}

        @Override
        public void write(byte[] b, int off, int len) {}
    }

    private Trace() {}
}
