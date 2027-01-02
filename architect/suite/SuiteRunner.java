import java.io.PrintStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import org.junit.runner.Description;
import org.junit.runner.JUnitCore;
import org.junit.runner.Request;
import org.junit.runner.notification.Failure;
import org.junit.runner.notification.RunListener;

/** Runs the original's JUnit 3/4 test classes one by one and writes one line per test:
 *  PASS|FAIL|SKIP, class, method, and for a failure the exception class. architect's
 *  check-tree runs it on the original and on a tree and compares (DESIGN.md §17.11). */
public final class SuiteRunner {
    /** Called as each test starts: a mark for architect's recorder (Record.java), which keeps
     *  the calls of one test apart from the next one's. Does nothing. */
    static void started(String test) {}

    public static void main(String[] args) throws Exception {
        List<String> classes = Files.readAllLines(Paths.get(args[0]));
        final PrintStream out = new PrintStream(new FileOutputStream(args[1]), true, "UTF-8");
        PrintStream quiet = new PrintStream(new java.io.ByteArrayOutputStream());
        PrintStream realOut = System.out, realErr = System.err;
        for (String name : classes) {
            Class<?> c;
            try {
                c = Class.forName(name, false, SuiteRunner.class.getClassLoader());
            } catch (Throwable t) {
                out.println("FAIL\t" + name + "\t<load>\t" + t.getClass().getName());
                continue;
            }
            JUnitCore core = new JUnitCore();
            core.addListener(new RunListener() {
                private final java.util.Set<String> failed = new java.util.HashSet<String>();
                @Override public void testStarted(Description d) {
                    started(d.getDisplayName());
                }
                @Override public void testFailure(Failure f) {
                    Description d = f.getDescription();
                    failed.add(d.getDisplayName());
                    out.println("FAIL\t" + d.getClassName() + "\t" + d.getMethodName() + "\t" + f.getException().getClass().getName());
                }
                @Override public void testAssumptionFailure(Failure f) {
                    failed.add(f.getDescription().getDisplayName());
                    out.println("SKIP\t" + f.getDescription().getClassName() + "\t" + f.getDescription().getMethodName() + "\t-");
                }
                @Override public void testIgnored(Description d) {
                    out.println("SKIP\t" + d.getClassName() + "\t" + d.getMethodName() + "\t-");
                }
                @Override public void testFinished(Description d) {
                    if (!failed.contains(d.getDisplayName()))
                        out.println("PASS\t" + d.getClassName() + "\t" + d.getMethodName() + "\t-");
                }
            });
            System.setOut(quiet);
            System.setErr(quiet);
            try {
                core.run(Request.aClass(c));
            } finally {
                System.setOut(realOut);
                System.setErr(realErr);
            }
        }
        out.close();
        System.exit(0);     // a test may leave a thread running (an executor it never shut down): the results are written, so end here
    }
}
