package examples.math3.w24;

import architect.harness.Oracle;

/**
 * Executable mirror of N50's contract (contracts/Kurts.lean), with the formula (and FastMath.pow's double-double
 * power) written out
 * here, independent of the witness. Outside the precondition (not run): a null array, a
 * negative begin or length, a range past the end. A NaN result's bits are open (the contract
 * compares as Double.equals). The array is left as it was.
 */
public final class KurtsOracle implements Oracle {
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
        double w = kurt(before, (Integer) a[1], (Integer) a[2]);
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? null : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null : "expected " + w + ", got " + r;
    }

    /** The kurtosis of v[b .. b + l - 1] (a valid range). */
    static double kurt(double[] v, int b, int l) {
        if (l < 4) return Double.NaN;
        long k = 0;
        double m1 = 0.0, m2 = 0.0;
        for (int i = b; i < b + l; i++) {
            k++;
            double n0 = k, dev = v[i] - m1, nDev = dev / n0;
            m1 += nDev;
            m2 += (n0 - 1) * dev * nDev;
        }
        double n = l;
        double sd = Math.sqrt(m2 / (n - 1));
        double acc = 0.0;
        for (int i = b; i < b + l; i++) acc += pow(v[i] - m1, 4);
        acc /= pow(sd, 4);
        double c1 = (n * (n + 1)) / ((n - 1) * (n - 2) * (n - 3));
        double t2 = (3 * pow(n - 1, 2)) / ((n - 2) * (n - 3));
        return c1 * acc - t2;
    }

    /** x^e (e >= 1) as FastMath.pow(x, (double) e): square and multiply on (full, high, low)
     *  triples split at 27 bits, then the repair of an overflowed intermediate. */
    static double pow(double x, int e) {
        double[] r = split(1.0), d = split(x);
        for (int p = e; p != 0; p >>>= 1) {
            if ((p & 1) != 0) r = mul(r, d);
            d = mul(d, d);
        }
        if (!Double.isNaN(r[0])) return r[0];
        if (Double.isNaN(x)) return Double.NaN;
        if (Math.abs(x) < 1) return Math.copySign(0.0, x);
        if (x < 0 && (e & 1) == 1) return Double.NEGATIVE_INFINITY;
        return Double.POSITIVE_INFINITY;
    }

    static double[] split(double x) {
        double h = Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0xFFFFFFFFF8000000L);
        return new double[] {x, h, x - h};
    }

    static double[] split(double h, double l) {
        double f = h == 0.0 ? (l == 0.0 && Double.doubleToRawLongBits(h) == Long.MIN_VALUE ? -0.0 : l) : h + l;
        return new double[] {f, h, l};
    }

    static double[] mul(double[] a, double[] b) {
        double[] m = split(a[0] * b[0]);
        double err = a[2] * b[2] - (((m[0] - a[1] * b[1]) - a[2] * b[1]) - a[1] * b[2]);
        return split(m[1], m[2] + err);
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
