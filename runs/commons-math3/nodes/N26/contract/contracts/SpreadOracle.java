package examples.math3.w12;

import architect.harness.Oracle;

/**
 * Executable mirror of N26's contract (contracts/Spread.lean), with the formulas of
 * MomentOracle (the root oracle), independent of the witness. Outside the precondition (not
 * run): a null array, arrays of two lengths, a range outside the array, a mean of an empty
 * range, a variance of fewer than two values, and weighted calls whose weights in the range
 * are not usable (a NaN, infinite or negative one, or none positive). Arrays are left as
 * they were.
 */
public final class SpreadOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.descriptive.moment.Spread.";

    private double[][] arrays;

    static boolean inside(double[] x, int b, int l) {
        return b >= 0 && l >= 0 && (long) b + l <= x.length;
    }

    static boolean usable(double[] w, int b, int l) {
        boolean pos = false;
        for (int i = b; i < b + l; i++) {
            if (Double.isNaN(w[i]) || Double.isInfinite(w[i]) || w[i] < 0) return false;
            if (w[i] > 0) pos = true;
        }
        return pos;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        for (Object o : a) if (o == null) return false;
        arrays = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof double[]) arrays[i] = ((double[]) a[i]).clone();
        String name = entry.substring(P.length(), entry.indexOf('('));
        double[] x = (double[]) a[0];
        int n = a.length;
        int b, l;
        switch (name) {
            case "mean": b = (Integer) a[1]; l = (Integer) a[2]; return inside(x, b, l) && l >= 1;
            case "variance": b = (Integer) a[2]; l = (Integer) a[3]; return inside(x, b, l) && l >= 2;
            case "weightFault": b = (Integer) a[1]; l = (Integer) a[2]; return inside(x, b, l);
            default: {
                double[] w = (double[]) a[1];
                boolean withMean = name.equals("weightedVariance");
                b = (Integer) a[withMean ? 3 : 2];
                l = (Integer) a[withMean ? 4 : 3];
                return x.length == w.length && inside(x, b, l) && usable(w, b, l) && (!withMean || l >= 2);
            }
        }
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (arrays[i] != null && !SpreadFormulas.sameAll(arrays[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        if (thrown != null) return "threw " + thrown;
        String name = entry.substring(P.length(), entry.indexOf('('));
        double[] x = (double[]) a[0];
        switch (name) {
            case "mean":
                return SpreadFormulas.value(SpreadFormulas.mean(x, (Integer) a[1], (Integer) a[2]), result, null);
            case "variance":
                return SpreadFormulas.value(SpreadFormulas.var(x, (Double) a[1], (Integer) a[2], (Integer) a[3], (Boolean) a[4]), result, null);
            case "weightedMean":
                return SpreadFormulas.value(SpreadFormulas.wmean(x, (double[]) a[1], (Integer) a[2], (Integer) a[3]), result, null);
            case "weightedVariance":
                return SpreadFormulas.value(SpreadFormulas.wvar(x, (double[]) a[1], (Double) a[2], (Integer) a[3], (Integer) a[4], (Boolean) a[5]), result, null);
            case "weightFault": {
                int b = (Integer) a[1], l = (Integer) a[2], w = -1;
                boolean pos = false;
                for (int i = b; i < b + l; i++) {
                    if (Double.isNaN(x[i]) || Double.isInfinite(x[i]) || x[i] < 0) { w = i; break; }
                    if (x[i] > 0) pos = true;
                }
                if (w == -1 && !pos) w = -2;
                return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
            }
            default:
                return "no contract for " + entry;
        }
    }
}

/** The formulas of MomentOracle (the root oracle), copied so this oracle stands alone. */
final class SpreadFormulas {
    /** Mean's two-pass estimate: the sum over n, corrected by the mean deviation. */
    static double mean(double[] x, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) s += x[i];
        double n = length, xbar = s / n, c = 0;
        for (int i = begin; i < begin + length; i++) c += x[i] - xbar;
        return xbar + (c / n);
    }

    /** The weighted two-pass mean: sum of x*w over the sum of w, corrected likewise. */
    static double wmean(double[] x, double[] w, int begin, int length) {
        double sw = 0.0, sxw = 0.0;
        for (int i = begin; i < begin + length; i++) sw += w[i];
        for (int i = begin; i < begin + length; i++) sxw += x[i] * w[i];
        double xbar = sxw / sw, c = 0;
        for (int i = begin; i < begin + length; i++) c += w[i] * (x[i] - xbar);
        return xbar + (c / sw);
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

    /** The weighted form: weights on each term, the sum of the weights in place of n. */
    static double wvar(double[] x, double[] w, double mean, int begin, int length, boolean corrected) {
        double acc = 0.0, acc2 = 0.0, sw = 0;
        for (int i = begin; i < begin + length; i++) {
            double dev = x[i] - mean;
            acc += w[i] * (dev * dev);
            acc2 += w[i] * dev;
        }
        for (int i = begin; i < begin + length; i++) sw += w[i];
        return corrected ? (acc - (acc2 * acc2 / sw)) / (sw - 1.0) : (acc - (acc2 * acc2 / sw)) / sw;
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(w)
            ? null : "expected " + w + ", got " + result;
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
