package examples.math3.w28;

import architect.harness.Oracle;

/**
 * Executable mirror of N58's contract (contracts/Norms.lean), with MINPACK's enorm written out
 * here, independent of the witness. Outside the precondition (not run): a null array. The
 * array is left as it was; a NaN value is FREE (NaN bits).
 */
public final class NormsOracle implements Oracle {
    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null) return false;
        before = ((double[]) a[0]).clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!same(before, (double[]) a[0])) return "argument 0 changed";
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double w = norm(before), r = (Double) result;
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

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
