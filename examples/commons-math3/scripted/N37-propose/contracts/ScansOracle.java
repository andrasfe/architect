package examples.math3.w18;

import architect.harness.Oracle;

/**
 * Executable mirror of N38's contract (contracts/Scans.lean), written out here independently
 * of the witness. Outside the precondition (not run): a null array. The arrays are left as
 * they were.
 */
public final class ScansOracle implements Oracle {
    private Object before;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null) return false;
        before = a[0] instanceof double[] ? (Object) ((double[]) a[0]).clone() : (Object) ((long[]) a[0]).clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (a[0] instanceof double[] ? !same((double[]) a[0], (double[]) before)
                                     : !java.util.Arrays.equals((long[]) a[0], (long[]) before)) return "the array changed";
        if (thrown != null) return "threw " + thrown;
        int w = -1;
        if (entry.contains(".orderBreak(")) {
            double[] v = (double[]) before;
            boolean inc = (Boolean) a[1], strict = (Boolean) a[2];
            for (int i = 1; i < v.length && w < 0; i++) {
                double p = v[i - 1], x = v[i];
                if (inc ? (strict ? !(x > p) && !Double.isNaN(x) && !Double.isNaN(p) : x < p)
                        : (strict ? !(x < p) && !Double.isNaN(x) && !Double.isNaN(p) : x > p)) w = i;
            }
        } else if (entry.contains(".firstNonPositive(")) {
            double[] v = (double[]) before;
            for (int i = 0; i < v.length && w < 0; i++) if (!Double.isNaN(v[i]) && !(v[i] > 0)) w = i;
        } else if (entry.contains(".firstNaN(")) {
            double[] v = (double[]) before;
            for (int i = 0; i < v.length && w < 0; i++) if (v[i] != v[i]) w = i;
        } else {
            long[] v = (long[]) before;
            for (int i = 0; i < v.length && w < 0; i++) if (v[i] < 0) w = i;
        }
        return Integer.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
