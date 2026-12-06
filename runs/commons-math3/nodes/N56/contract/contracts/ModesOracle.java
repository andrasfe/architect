package examples.math3.w27;

import architect.harness.Oracle;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

/**
 * Executable mirror of N56's contract (contracts/Modes.lean), with the modes counted here in
 * a TreeMap ordered by Double.compareTo, independent of the witness. Outside the precondition
 * (not run): a null array, a slice outside the array. The result is a new array; the input is
 * left as it was.
 */
public final class ModesOracle implements Oracle {
    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null) return false;
        double[] x = (double[]) a[0];
        int b = (Integer) a[1], l = (Integer) a[2];
        if (b < 0 || l < 0 || (long) b + l > x.length) return false;
        before = x.clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double[] x = (double[]) a[0];
        if (!same(before, x)) return "argument 0 changed";
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof double[])) return "expected a double[], got " + result;
        if (result == x) return "returned the input array";
        int b = (Integer) a[1], l = (Integer) a[2];
        TreeMap<Double, Integer> count = new TreeMap<>();
        for (int i = b; i < b + l; i++) if (!Double.isNaN(x[i])) count.merge(x[i], 1, Integer::sum);
        int best = 0;
        for (int c : count.values()) best = Math.max(best, c);
        double[] w = new double[count.size()];
        int n = 0;
        for (Map.Entry<Double, Integer> e : count.entrySet()) if (e.getValue() == best) w[n++] = e.getKey();
        w = Arrays.copyOf(w, n);
        double[] r = (double[]) result;
        return same(w, r) ? null : "expected " + Arrays.toString(w) + ", got " + Arrays.toString(r);
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
