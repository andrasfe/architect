package examples.math3.w14;

import architect.harness.Oracle;

/**
 * Executable mirror of N30's contract (contracts/Extremes.lean), with the fold written out
 * here, independent of the witness. Outside the precondition (not run): a null array, a range
 * outside the array, an empty range. The array is left as it was.
 */
public final class ExtremesOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.descriptive.rank.Extremes.";

    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null) return false;
        double[] x = (double[]) a[0];
        int b = (Integer) a[1], l = (Integer) a[2];
        before = x.clone();
        return b >= 0 && l >= 1 && (long) b + l <= x.length;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double[] x = (double[]) a[0];
        if (x.length != before.length) return "argument 0 changed";
        for (int i = 0; i < x.length; i++) {
            if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(before[i])) return "argument 0 changed";
        }
        if (thrown != null) return "threw " + thrown;
        boolean max = entry.startsWith(P + "max(");
        int b = (Integer) a[1], l = (Integer) a[2];
        double r = x[b];
        for (int i = b; i < b + l; i++) {
            if (Double.isNaN(x[i])) continue;
            if (!(max ? r > x[i] : r < x[i])) r = x[i];
        }
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(r)
            ? null : "expected " + r + ", got " + result;
    }
}
