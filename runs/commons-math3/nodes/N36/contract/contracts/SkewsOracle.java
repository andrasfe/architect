package examples.math3.w17;

import architect.harness.Oracle;

/**
 * Executable mirror of N36's contract (contracts/Skews.lean), with the formula written out
 * here, independent of the witness. Outside the precondition (not run): a null array, a
 * negative begin or length, a range past the end. A NaN result's bits are open (the contract
 * compares as Double.equals). The array is left as it was.
 */
public final class SkewsOracle implements Oracle {
    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null) return false;
        before = ((double[]) a[0]).clone();
        int b = (Integer) a[1], l = (Integer) a[2];
        return b >= 0 && l >= 0 && (long) b + l <= before.length;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!same((double[]) a[0], before)) return "the array changed";
        if (thrown != null) return "threw " + thrown;
        double w = skew(before, (Integer) a[1], (Integer) a[2]);
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? null : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null : "expected " + w + ", got " + r;
    }

    static double skew(double[] v, int b, int l) {
        if (l < 3) return Double.NaN;
        double s = 0.0;
        for (int i = b; i < b + l; i++) s += v[i];
        double n = l, xbar = s / n, c = 0.0;
        for (int i = b; i < b + l; i++) c += v[i] - xbar;
        double m = xbar + (c / n);
        double acc = 0.0, acc2 = 0.0;
        for (int i = b; i < b + l; i++) {
            double d = v[i] - m;
            acc += d * d;
            acc2 += d;
        }
        double var = (acc - (acc2 * acc2 / n)) / (n - 1);
        double cubes = 0.0;
        for (int i = b; i < b + l; i++) {
            double d = v[i] - m;
            cubes += d * d * d;
        }
        return (n / ((n - 1) * (n - 2))) * (cubes / (var * Math.sqrt(var)));
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
