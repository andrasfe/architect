package examples.math3.w28;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statement R133 (wave W28, statements/R133.lean):
 * MathArrays.safeNorm and cosAngle, the arithmetic written out here independently of the
 * subject (MINPACK's enorm as the original translates it; W19's accurate sum of products).
 *
 * safeNorm: the enorm value bit for bit (FREE when it is NaN). cosAngle:
 * DimensionMismatchException (exactly) for two lengths; for one length n >= 1, the accurate
 * sum over the product of the norms, bit for bit, or where every factor is finite and the
 * accurate sum is not, the exact sum over the product of the norms too (FREE then). The arrays
 * are left as they were. Left open: null arrays, two empty arrays for cosAngle, NaN bits.
 */
public final class NormOracle implements Oracle {
    static final String DIM = "org.apache.commons.math3.exception.DimensionMismatchException";

    private double[] x0, y0;

    @Override
    public boolean admits(String entry, Object[] a) {
        x0 = a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        y0 = a.length > 1 && a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (x0 != null && !same(x0, (double[]) a[0])) return "argument 0 changed";
        if (y0 != null && !same(y0, (double[]) a[1])) return "argument 1 changed";
        boolean cos = entry.contains("cosAngle");
        if (x0 == null || (cos && y0 == null)) return Oracle.FREE;
        if (cos && x0.length != y0.length) {
            if (thrown == null) return "expected " + DIM + ", got " + result;
            return thrown.getClass().getName().equals(DIM) ? null : "expected " + DIM + ", got " + thrown;
        }
        if (cos && x0.length == 0) return Oracle.FREE;
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double r = (Double) result;
        if (!cos) return expect(norm(x0), r);
        double d = norm(x0) * norm(y0);
        double v = arrays(x0, y0);
        double w = v / d;
        if (allFinite(x0) && allFinite(y0) && !isFinite(v)) {
            double e = exact(x0, y0) / d;
            if (Double.valueOf(r).equals(w) || Double.valueOf(r).equals(e)) return Oracle.FREE;
            return "expected " + w + " or " + e + ", got " + r;
        }
        return expect(w, r);
    }

    static String expect(double w, double r) {
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.valueOf(r).equals(w) ? null : "expected " + w + ", got " + r;
    }

    /** MINPACK's enorm, as MathArrays.safeNorm translates it. */
    static double norm(double[] v) {
        final double rdwarf = 3.834e-20, rgiant = 1.304e+19;
        double s1 = 0, s2 = 0, s3 = 0, x1max = 0, x3max = 0;
        double agiant = rgiant / v.length;
        for (double x : v) {
            double xabs = Double.longBitsToDouble(Double.doubleToRawLongBits(x) & Long.MAX_VALUE);
            if (xabs < rdwarf || xabs > agiant) {
                if (xabs > rdwarf) {
                    if (xabs > x1max) {
                        double r = x1max / xabs;
                        s1 = 1 + s1 * r * r;
                        x1max = xabs;
                    } else {
                        double r = xabs / x1max;
                        s1 += r * r;
                    }
                } else if (xabs > x3max) {
                    double r = x3max / xabs;
                    s3 = 1 + s3 * r * r;
                    x3max = xabs;
                } else if (xabs != 0) {
                    double r = xabs / x3max;
                    s3 += r * r;
                }
            } else {
                s2 += xabs * xabs;
            }
        }
        if (s1 != 0) return x1max * Math.sqrt(s1 + (s2 / x1max) / x1max);
        if (s2 == 0) return x3max * Math.sqrt(s3);
        if (s2 >= x3max) return Math.sqrt(s2 * (1 + (x3max / s2) * (x3max * s3)));
        return Math.sqrt(x3max * ((s2 / x3max) + (x3max * s3)));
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

    /** W19's accurate sum of the products of two arrays of one length n >= 1. */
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
