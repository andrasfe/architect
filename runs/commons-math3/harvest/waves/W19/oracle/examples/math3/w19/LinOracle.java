package examples.math3.w19;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statement R114 (wave W19, statements/R114.lean):
 * MathArrays.linearCombination, bit for bit, computed here independently of the subject.
 *
 * Each factor x splits into hi(x) (its bits with the low 27 cleared) and x - hi(x); each
 * product a * b gives its rounded value and its error; the rounded products are summed left
 * to right from the first, keeping each addition's error. The forms on 2, 3 or 4 pairs
 * return the rounded sum plus (all product errors, then all addition errors, summed left to
 * right from the first); the form on two arrays of one length n >= 2 returns the rounded sum
 * plus (product errors summed from 0 plus addition errors summed from the first), and for
 * n = 1 the product. Where that result is NaN, the plain sum of the products (from the
 * first for the pairs, from 0 for the arrays). Arrays of two lengths throw exactly
 * DimensionMismatchException; two empty arrays give 0 (the Javadoc's empty sum) or the
 * original's ArrayIndexOutOfBoundsException (FREE either way). Where every factor is finite
 * but that result is not (a product or a partial sum overflowed), the Javadoc's value, the
 * exact sum of the products rounded to a double, is allowed too (FREE when the result is
 * one of the two and they differ).
 *
 * Left open (FREE): a null array, the bits of a NaN result, every exception message. Arrays
 * are left as they were.
 */
public final class LinOracle implements Oracle {
    static final String DIM = "org.apache.commons.math3.exception.DimensionMismatchException";
    static final String AIOOBE = "java.lang.ArrayIndexOutOfBoundsException";

    private double[] ba, bb;

    @Override
    public boolean admits(String entry, Object[] a) {
        ba = a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        bb = a.length > 1 && a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double w;
        double[] x, y;
        if (entry.contains("([D[D)")) {
            if (ba != null && !same(ba, (double[]) a[0])) return "argument 0 changed";
            if (bb != null && !same(bb, (double[]) a[1])) return "argument 1 changed";
            if (ba == null || bb == null) return Oracle.FREE;
            if (ba.length != bb.length) {
                return thrown != null && thrown.getClass().getName().equals(DIM) ? null
                    : "expected " + DIM + ", got " + (thrown == null ? result : thrown);
            }
            if (ba.length == 0) {
                if (thrown != null) return thrown.getClass().getName().equals(AIOOBE) ? Oracle.FREE : "threw " + thrown;
                return result instanceof Double && Double.doubleToLongBits((Double) result) == 0L ? Oracle.FREE
                    : "expected 0 or " + AIOOBE + ", got " + result;
            }
            w = arrays(ba, bb);
            x = ba;
            y = bb;
        } else {
            int n = a.length / 2;
            x = new double[n];
            y = new double[n];
            for (int i = 0; i < n; i++) { x[i] = (Double) a[2 * i]; y[i] = (Double) a[2 * i + 1]; }
            w = pairs(x, y);
        }
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (allFinite(x) && allFinite(y) && !isFinite(w)) {
            // a product or a partial sum overflowed: the Javadoc's exact sum is allowed too
            double e = exact(x, y);
            if (Double.doubleToLongBits(e) != Double.doubleToLongBits(w)) {
                return Double.valueOf(r).equals(Double.valueOf(w)) || Double.valueOf(r).equals(Double.valueOf(e))
                    ? Oracle.FREE : "expected " + w + " or " + e + ", got " + r;
            }
        }
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null : "expected " + w + ", got " + r;
    }

    static boolean isFinite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }

    static boolean allFinite(double[] v) {
        for (double d : v) if (!isFinite(d)) return false;
        return true;
    }

    /** The exact sum of the products of finite factors, rounded to the nearest double. */
    static double exact(double[] x, double[] y) {
        java.math.BigDecimal s = java.math.BigDecimal.ZERO;
        for (int i = 0; i < x.length; i++) s = s.add(new java.math.BigDecimal(x[i]).multiply(new java.math.BigDecimal(y[i])));
        return s.doubleValue();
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
