package examples.math3.w5;

import architect.harness.Oracle;

/**
 * Executable mirror of N12's contract (contracts/Moments.lean): the kernels of a valid range
 * of a double array, bit for bit with the folds of Stats.lean, leaving the arrays as they
 * were. Outside the precondition (a null array, an invalid range, too short a range for
 * mean, max, min or variance, arrays of different lengths) nothing is promised.
 */
public final class MomentsOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.Moments.";

    private double[][] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            if (a[i] == null) return false;
            if (a[i] instanceof double[]) before[i] = ((double[]) a[i]).clone();
        }
        String name = entry.substring(P.length(), entry.indexOf('('));
        double[] x = before[0];
        if (name.endsWith("Differences")) {
            int n = x.length;
            return n == before[1].length && (name.startsWith("sum") || n >= 2);
        }
        int bi = name.equals("variance") ? 2 : 1;
        int b = (Integer) a[bi], l = (Integer) a[bi + 1];
        if (b < 0 || l < 0 || (long) b + l > x.length) return false;
        if (name.equals("variance")) return l >= 2;
        if (name.equals("mean") || name.equals("max") || name.equals("min")) return l >= 1;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] != null && !sameAll(before[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        String name = entry.substring(P.length(), entry.indexOf('('));
        double[] x = before[0];
        double w;
        if (name.equals("sumOfDifferences")) {
            w = 0;
            for (int i = 0; i < x.length; i++) w += x[i] - before[1][i];
        } else if (name.equals("varianceOfDifferences")) {
            double md = (Double) a[2], s1 = 0, s2 = 0;
            int n = x.length;
            for (int i = 0; i < n; i++) {
                double d = x[i] - before[1][i];
                s1 += (d - md) * (d - md);
                s2 += d - md;
            }
            w = (s1 - (s2 * s2 / n)) / (n - 1);
        } else if (name.equals("variance")) {
            w = var(x, (Double) a[1], (Integer) a[2], (Integer) a[3], (Boolean) a[4]);
        } else {
            int b = (Integer) a[1], l = (Integer) a[2], end = b + l;
            switch (name) {
                case "sum": w = 0.0; for (int i = b; i < end; i++) w += x[i]; break;
                case "sumSq": w = 0.0; for (int i = b; i < end; i++) w += x[i] * x[i]; break;
                case "product": w = 1.0; for (int i = b; i < end; i++) w *= x[i]; break;
                case "mean": w = mean(x, b, l); break;
                case "max":
                case "min":
                    w = x[b];
                    for (int i = b; i < end; i++) {
                        if (!Double.isNaN(x[i])) {
                            if (name.equals("max")) w = (w > x[i]) ? w : x[i];
                            else w = (w < x[i]) ? w : x[i];
                        }
                    }
                    break;
                default: return "no contract for " + entry;
            }
        }
        return value(w, result, thrown);
    }

    /** Mean's two-pass estimate: the sum over n, corrected by the mean deviation. */
    static double mean(double[] x, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) s += x[i];
        double n = length, xbar = s / n, c = 0;
        for (int i = begin; i < begin + length; i++) c += x[i] - xbar;
        return xbar + (c / n);
    }

    /** Variance's corrected two-pass formula around a given mean, for length > 1. */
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

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
