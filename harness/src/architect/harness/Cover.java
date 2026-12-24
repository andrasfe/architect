package architect.harness;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.Bootstrap;
import com.sun.jdi.Location;
import com.sun.jdi.Method;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.Connector;
import com.sun.jdi.connect.LaunchingConnector;
import com.sun.jdi.event.BreakpointEvent;
import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.EventSet;
import com.sun.jdi.event.StepEvent;
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.request.BreakpointRequest;
import com.sun.jdi.request.ClassPrepareRequest;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.StepRequest;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Line and branch coverage of given classes while a program runs (DESIGN.md §17.15), through
 * the debugger interface (JDI), so no class file is rewritten and no coverage library is needed.
 *
 *   java -cp harness architect.harness.Cover SPEC OUT CLASSPATH MAIN-CLASS ARG...
 *
 * SPEC, tab separated:
 *
 *   class  CLS                              cover every line of CLS's methods
 *   branch CLS  NAME(DESCRIPTOR)  OFFSET  N  the conditional branch or switch at bytecode
 *                                           OFFSET, which has N destinations
 *
 * A breakpoint is set on every line when the class is loaded and removed at its first hit. A
 * branch keeps its breakpoint until all of its destinations were taken (or it was hit
 * HIT_CAP times): at each hit the debugger steps one instruction and notes where it landed.
 * OUT gets "L cls line" for each line run and "B cls sig offset destination" for each
 * destination taken, in no particular order (the caller sorts).
 */
public final class Cover {
    static final int HIT_CAP = 2000;

    record Branch(String cls, String sig, long offset, int n) {}

    public static void main(String[] a) throws Exception {
        Set<String> classes = new TreeSet<>();
        Map<String, Map<String, Map<Long, Integer>>> branches = new HashMap<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(a[0]), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] f = line.split("\t", -1);
                if (f[0].equals("class")) classes.add(f[1]);
                else if (f[0].equals("branch")) {
                    branches.computeIfAbsent(f[1], k -> new HashMap<>()).computeIfAbsent(f[2], k -> new HashMap<>())
                            .put(Long.parseLong(f[3]), Integer.parseInt(f[4]));
                } else throw new IllegalArgumentException("spec: " + line);
            }
        }
        LaunchingConnector lc = Bootstrap.virtualMachineManager().defaultConnector();
        Map<String, Connector.Argument> args = lc.defaultArguments();
        StringBuilder opts = new StringBuilder("-Xss8m -XX:-OmitStackTraceInFastThrow -Darchitect.timeout=600000 -cp \"" + a[2] + "\"");
        for (String p : new String[] {"architect.scripts", "architect.observers"}) {
            if (System.getProperty(p) != null) opts.append(" -D").append(p).append("=\"").append(System.getProperty(p)).append('"');
        }
        args.get("options").setValue(opts.toString());
        StringBuilder main = new StringBuilder(a[3]);
        for (int i = 4; i < a.length; i++) main.append(" \"").append(a[i]).append('"');
        args.get("main").setValue(main.toString());
        VirtualMachine vm = lc.launch(args);
        Trace.drain(vm.process().getInputStream());
        Trace.drain(vm.process().getErrorStream());
        for (String c : classes) {
            ClassPrepareRequest r = vm.eventRequestManager().createClassPrepareRequest();
            r.addClassFilter(c);
            r.setSuspendPolicy(EventRequest.SUSPEND_ALL);
            r.enable();
        }
        Set<String> lines = new TreeSet<>(), taken = new TreeSet<>();
        Map<BreakpointRequest, Branch> byReq = new HashMap<>();
        Map<Branch, Set<Long>> seen = new HashMap<>();
        Map<Branch, Integer> hits = new HashMap<>();
        Map<ThreadReference, Branch> stepping = new HashMap<>();
        loop:
        while (true) {
            EventSet set = vm.eventQueue().remove();
            for (Event e : set) {
                if (e instanceof VMDeathEvent || e instanceof VMDisconnectEvent) break loop;
                if (e instanceof ClassPrepareEvent cp) {
                    ReferenceType t = cp.referenceType();
                    if (!classes.contains(t.name())) continue;
                    Map<String, Map<Long, Integer>> bs = branches.getOrDefault(t.name(), Map.of());
                    for (Method m : t.methods()) {
                        if (m.isAbstract() || m.isNative()) continue;
                        List<Location> locs;
                        try {
                            locs = m.allLineLocations();
                        } catch (AbsentInformationException x) {
                            continue;
                        }
                        Set<Integer> done = new HashSet<>();
                        for (Location l : locs) {
                            if (!done.add(l.lineNumber())) continue;
                            BreakpointRequest br = vm.eventRequestManager().createBreakpointRequest(l);
                            br.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
                            br.putProperty("line", t.name() + "\t" + l.lineNumber());
                            br.enable();
                        }
                        String sig = m.name() + m.signature();
                        for (Map.Entry<Long, Integer> b : bs.getOrDefault(sig, Map.of()).entrySet()) {
                            Location l = m.locationOfCodeIndex(b.getKey());
                            if (l == null) continue;
                            BreakpointRequest br = vm.eventRequestManager().createBreakpointRequest(l);
                            br.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
                            Branch k = new Branch(t.name(), sig, b.getKey(), b.getValue());
                            byReq.put(br, k);
                            seen.put(k, new HashSet<>());
                            br.enable();
                        }
                    }
                } else if (e instanceof BreakpointEvent be) {
                    BreakpointRequest br = (BreakpointRequest) be.request();
                    Object ln = br.getProperty("line");
                    if (ln != null) {
                        lines.add((String) ln);
                        br.disable();
                        continue;
                    }
                    Branch k = byReq.get(br);
                    if (k == null || stepping.containsKey(be.thread())) continue;
                    int h = hits.merge(k, 1, Integer::sum);
                    if (h >= HIT_CAP) br.disable();
                    StepRequest sr = vm.eventRequestManager().createStepRequest(be.thread(), StepRequest.STEP_MIN, StepRequest.STEP_OVER);
                    sr.addCountFilter(1);
                    sr.setSuspendPolicy(EventRequest.SUSPEND_EVENT_THREAD);
                    sr.enable();
                    stepping.put(be.thread(), k);
                } else if (e instanceof StepEvent se) {
                    vm.eventRequestManager().deleteEventRequest(se.request());
                    Branch k = stepping.remove(se.thread());
                    if (k == null) continue;
                    long dest = se.location().codeIndex();
                    Set<Long> s = seen.get(k);
                    if (s.add(dest)) taken.add(k.cls() + "\t" + k.sig() + "\t" + k.offset() + "\t" + dest);
                    if (s.size() >= k.n()) {
                        for (Map.Entry<BreakpointRequest, Branch> x : byReq.entrySet()) {
                            if (x.getValue().equals(k)) x.getKey().disable();
                        }
                    }
                }
            }
            set.resume();
        }
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(a[1]), StandardCharsets.UTF_8))) {
            for (String l : lines) out.println("L\t" + l);
            for (String b : taken) out.println("B\t" + b);
        }
    }

    private Cover() {}
}
