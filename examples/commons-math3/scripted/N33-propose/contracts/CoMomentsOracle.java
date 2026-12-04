package examples.math3.w16;

import architect.harness.Oracle;

/**
 * Executable mirror of N34's contract (contracts/CoMoments.lean), with the formula written out
 * here, independent of the witness. Outside the precondition (not run): a null array, arrays
 * of two lengths, fewer than two values. The arrays are left as they were.
 */
public final class CoMomentsOracle implements Oracle {
    private double[] bx, by;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null || a[1] == null) return false;
        bx = ((double[]) a[0]).clone();
        by = ((double[]) a[1]).clone();
        return bx.length == by.length && bx.length >= 2;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!same((double[]) a[0], bx) || !same((double[]) a[1], by)) return "an argument changed";
        if (thrown != null) return "threw " + thrown;
        int n = bx.length;
        double mx = mean(bx), my = mean(by), r = 0d;
        for (int i = 0; i < n; i++) r += ((bx[i] - mx) * (by[i] - my) - r) / (i + 1);
        double w = (Boolean) a[2] ? r * ((double) n / (double) (n - 1)) : r;
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(w)
            ? null : "expected " + w + ", got " + result;
    }

    static double mean(double[] x) {
        double s = 0.0;
        for (double v : x) s += v;
        double n = x.length, xbar = s / n, c = 0;
        for (double v : x) c += v - xbar;
        return xbar + (c / n);
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
