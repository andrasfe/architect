package examples.math3.w30;

import architect.harness.Oracle;
import java.util.Arrays;

/**
 * Executable mirror of N62's contract (contracts/Keys.lean),
 * written out here independently of the witnesses. Outside the preconditions (not run): a null
 * array for Orders, a permute whose order is not a permutation of the array's indices.
 */
public final class ChildOracle implements Oracle {
    private double[] a0;
    private int[] p0;

    @Override
    public boolean admits(String entry, Object[] a) {
        a0 = a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        p0 = null;
        if (entry.contains("Orders.")) {
            if (a[0] == null) return false;
            if (entry.contains("permute(")) {
                if (!(a[1] instanceof int[])) return false;
                int[] p = (int[]) a[1];
                if (p.length != a0.length) return false;
                boolean[] seen = new boolean[p.length];
                for (int k : p) {
                    if (k < 0 || k >= p.length || seen[k]) return false;
                    seen[k] = true;
                }
                p0 = p.clone();
            }
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (entry.contains("permutation(")) {
            if (!same((double[]) a[0], a0)) return "argument 0 changed";
            boolean inc = (Boolean) a[1];
            int n = a0.length;
            Integer[] p = new Integer[n];
            for (int i = 0; i < n; i++) p[i] = i;
            Arrays.sort(p, (i, j) -> inc ? Double.compare(a0[i], a0[j]) : Double.compare(a0[j], a0[i]));
            if (!(result instanceof int[])) return "expected an int[], got " + result;
            int[] r = (int[]) result;
            if (r.length != n) return "expected " + n + " indices, got " + Arrays.toString(r);
            for (int i = 0; i < n; i++) if (r[i] != p[i]) return "expected " + Arrays.toString(p) + ", got " + Arrays.toString(r);
            return null;
        }
        if (entry.contains("permute(")) {
            double[] x = (double[]) a[0];
            if (!Arrays.equals((int[]) a[1], p0)) return "the order changed";
            for (int i = 0; i < x.length; i++) {
                if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(a0[p0[i]])) return "a[" + i + "] is " + x[i] + ", expected " + a0[p0[i]];
            }
            return null;
        }
        if (!(result instanceof Integer)) return "expected an int, got " + result;
        int want;
        if (entry.endsWith("of(D)I")) {
            long b = Double.doubleToLongBits((Double) a[0]);
            want = (int) (b ^ (b >>> 32));
        } else {
            if (a0 != null && !same((double[]) a[0], a0)) return "argument 0 changed";
            want = Arrays.hashCode(a0);
        }
        return (Integer) result == want ? null : "expected " + want + ", got " + result;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
