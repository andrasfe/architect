package examples.math3.w29;

import architect.harness.Oracle;

/**
 * Executable mirror of N60's contract (contracts/Weights.lean), written out here independently
 * of the witness. Outside the precondition (not run): a null array, a slice outside the array.
 * The array is left as it was.
 */
public final class WeightsOracle implements Oracle {
    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null) return false;
        double[] w = (double[]) a[0];
        int b = (Integer) a[1], l = (Integer) a[2];
        if (b < 0 || l < 0 || (long) b + l > w.length) return false;
        before = w.clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double[] w = (double[]) a[0];
        for (int i = 0; i < w.length; i++) {
            if (Double.doubleToRawLongBits(w[i]) != Double.doubleToRawLongBits(before[i])) return "argument 0 changed";
        }
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Integer)) return "expected an int, got " + result;
        int b = (Integer) a[1], l = (Integer) a[2];
        int want = -2;
        boolean positive = false;
        for (int i = b; i < b + l && want == -2; i++) {
            if (Double.isNaN(before[i]) || Double.isInfinite(before[i]) || before[i] < 0) want = i;
            else if (before[i] > 0) positive = true;
        }
        if (want == -2) want = positive ? -1 : b + l;
        return (Integer) result == want ? null : "expected " + want + ", got " + result;
    }
}
