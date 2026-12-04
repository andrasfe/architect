package examples.math3.w19;

import architect.harness.Oracle;

/**
 * Executable mirror of N40's contract (contracts/Accurate.lean), with the algorithm written
 * out here, independent of the witness. Outside the precondition (not run): a null array,
 * arrays of two lengths, an empty array for dot, fewer than two pairs for terms. A NaN
 * result's bits are open (the contract compares as Double.equals). The arrays are left as
 * they were.
 */
public final class AccurateOracle implements Oracle {
    private double[] ba, bb;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null || a[1] == null) return false;
        ba = ((double[]) a[0]).clone();
        bb = ((double[]) a[1]).clone();
        return ba.length == bb.length && ba.length >= (entry.contains(".terms(") ? 2 : 1);
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!same((double[]) a[0], ba) || !same((double[]) a[1], bb)) return "an argument changed";
        if (thrown != null) return "threw " + thrown;
        double w = entry.contains(".terms(") ? pairs(ba, bb) : arrays(ba, bb);
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? null : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null : "expected " + w + ", got " + r;
    }

    static double hi(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0xFFFFFFFFF8000000L);
    }

    /** {rounded product, error} of x[i] * y[i] for each i. */
    static double[][] products(double[] x, double[] y) {
        double[][] p = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            double ah = hi(x[i]), al = x[i] - ah, bh = hi(y[i]), bl = y[i] - bh, ph = x[i] * y[i];
            p[i] = new double[] {ph, al * bl - (((ph - ah * bh) - al * bh) - ah * bl)};
        }
        return p;
    }

    /** The rounded sum of the rounded products (first), then each addition's error. */
    static double[] chain(double[][] p) {
        double[] out = new double[p.length];
        double s = p[0][0];
        for (int i = 1; i < p.length; i++) {
            double h = p[i][0], s2 = s + h, q = s2 - h;
            out[i] = (h - (s2 - q)) + (s - q);
            s = s2;
        }
        out[0] = s;
        return out;
    }

    static double pairs(double[] x, double[] y) {
        double[][] p = products(x, y);
        double[] c = chain(p);
        double low = p[0][1];
        for (int i = 1; i < p.length; i++) low += p[i][1];
        for (int i = 1; i < c.length; i++) low += c[i];
        double r = c[0] + low;
        if (Double.isNaN(r)) {
            r = x[0] * y[0];
            for (int i = 1; i < x.length; i++) r += x[i] * y[i];
        }
        return r;
    }

    static double arrays(double[] x, double[] y) {
        if (x.length == 1) return x[0] * y[0];
        double[][] p = products(x, y);
        double[] c = chain(p);
        double pl = 0;
        for (double[] q : p) pl += q[1];
        double sl = c[1];
        for (int i = 2; i < c.length; i++) sl += c[i];
        double r = c[0] + (pl + sl);
        if (Double.isNaN(r)) {
            r = 0;
            for (int i = 0; i < x.length; i++) r += x[i] * y[i];
        }
        return r;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
