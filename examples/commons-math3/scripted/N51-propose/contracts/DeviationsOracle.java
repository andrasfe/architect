package examples.math3.w25;

import architect.harness.Oracle;

/**
 * Executable mirror of N52's contract (contracts/Deviations.lean), with the formulas written
 * out here, independent of the witness. Outside the precondition (not run): a null array, a
 * negative begin or length, a range past the end. A NaN result's bits are open (FREE). The
 * array is left as it was.
 */
public final class DeviationsOracle implements Oracle {
    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null) return false;
        before = ((double[]) a[0]).clone();
        boolean around = entry.contains(".around(");
        int b = (Integer) a[around ? 2 : 1], l = (Integer) a[around ? 3 : 2];
        return b >= 0 && l >= 0 && (long) b + l <= before.length;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!sameAll((double[]) a[0], before)) return "the array changed";
        if (thrown != null) return "threw " + thrown;
        boolean around = entry.contains(".around(");
        int b = (Integer) a[around ? 2 : 1], l = (Integer) a[around ? 3 : 2];
        boolean c = (Boolean) a[around ? 4 : 3];
        double w = l == 0 ? Double.NaN : l == 1 ? 0.0
            : Math.sqrt(var(before, around ? (Double) a[1] : mean(before, b, l), b, l, c));
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null : "expected " + w + ", got " + r;
    }

    /** Mean's two-pass estimate: the sum over n, corrected by the mean deviation. */
    static double mean(double[] x, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) s += x[i];
        double n = length, xbar = s / n, c = 0;
        for (int i = begin; i < begin + length; i++) c += x[i] - xbar;
        return xbar + (c / n);
    }

    /** The corrected two-pass variance around a mean, for length > 1. */
    static double var(double[] x, double mean, int begin, int length, boolean corrected) {
        double acc = 0.0, acc2 = 0.0;
        for (int i = begin; i < begin + length; i++) {
            double dev = x[i] - mean;
            acc += dev * dev;
            acc2 += dev;
        }
        double n = length;
        return corrected ? (acc - (acc2 * acc2 / n)) / (n - 1.0) : (acc - (acc2 * acc2 / n)) / n;
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
