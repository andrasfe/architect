package examples.math3.w5;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R39-R49 (wave W5, statements/*.lean): the
 * descriptive statistics of StatUtils on double arrays, bit for bit. Each statement gives the
 * argument checks (null array, negative begin or length, a range past the end) and the fold
 * the Javadoc and the Variance class describe (two-pass mean, corrected two-pass variance),
 * evaluated here in Java double arithmetic, independently of the subject. Every argument
 * array must be left as it was, and a returned array must be fresh.
 *
 * Left open (FREE): sum, sumSq and product of an empty range (the Javadoc says NaN, the
 * code returns 0.0 and 1.0); a range whose end overflows int (begin + length > Integer.MAX_VALUE: the
 * original's check wraps around); variance(values, mean) and populationVariance(values, mean)
 * with a null array (the Javadoc says MathIllegalArgumentException, the code throws a
 * NullPointerException); and a null array for sumDifference, meanDifference,
 * varianceDifference and normalize, which the Javadoc does not cover.
 */
public final class StatsOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.StatUtils.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException", DIM = X + "DimensionMismatchException",
        NODATA = X + "NoDataException", TOOSMALL = X + "NumberIsTooSmallException";

    private double[][] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof double[]) before[i] = ((double[]) a[i]).clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] != null && !sameAll(before[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('(')), desc = m.substring(m.indexOf('('));
        if (name.equals("sumDifference") || name.equals("meanDifference") || name.equals("varianceDifference")) {
            double[] x = before[0], y = before[1];
            if (x == null || y == null) return Oracle.FREE;
            int n = x.length;
            if (n != y.length) return throwsExactly(thrown, DIM);
            if (name.equals("varianceDifference")) {
                if (n < 2) return throwsExactly(thrown, TOOSMALL);
                double md = (Double) a[2], s1 = 0, s2 = 0;
                for (int i = 0; i < n; i++) {
                    double d = x[i] - y[i];
                    s1 += (d - md) * (d - md);
                    s2 += d - md;
                }
                return value((s1 - (s2 * s2 / n)) / (n - 1), result, thrown);
            }
            if (n == 0) return throwsExactly(thrown, NODATA);
            double s = 0;
            for (int i = 0; i < n; i++) s += x[i] - y[i];
            return value(name.equals("sumDifference") ? s : s / n, result, thrown);
        }
        if (name.equals("normalize")) {
            double[] x = before[0];
            if (x == null) return Oracle.FREE;
            int n = x.length;
            double mu = mean(x, 0, n);
            double sd = n > 1 ? Math.sqrt(var(x, mu, 0, n, true)) : 0.0;
            if (thrown != null) return "threw " + thrown;
            if (!(result instanceof double[])) return "must return a double[]";
            if (result == a[0]) return "returned its argument (the result must be a fresh array)";
            double[] r = (double[]) result;
            if (r.length != n) return "expected " + n + " values, got " + r.length;
            for (int i = 0; i < n; i++) {
                double w = (x[i] - mu) / sd;
                if (!same(r[i], w)) return "at " + i + " expected " + w + ", got " + r[i];
            }
            return null;
        }
        // the range statistics: (values[, mean][, begin, length])
        double[] x = before[0];
        boolean withMean = desc.startsWith("([DD"), range = desc.contains("II)");
        if (x == null) {
            if (withMean && !range) return Oracle.FREE;      // NullPointerException in the original
            return throwsExactly(thrown, NAE);
        }
        int mi = 1, bi = withMean ? 2 : 1;
        int begin = range ? (Integer) a[bi] : 0, length = range ? (Integer) a[bi + 1] : x.length;
        if (begin < 0 || length < 0) return throwsExactly(thrown, NOTPOS);
        if ((long) begin + length > Integer.MAX_VALUE) return Oracle.FREE;
        if (begin + length > x.length) return throwsExactly(thrown, TOOLARGE);
        double w;
        int end = begin + length;
        if (length == 0 && (name.equals("sum") || name.equals("sumSq") || name.equals("product"))) {
            return Oracle.FREE;     // the Javadoc says NaN, the code returns 0.0 (1.0 for product)
        }
        switch (name) {
            case "sum": w = 0.0; for (int i = begin; i < end; i++) w += x[i]; break;
            case "sumSq": w = 0.0; for (int i = begin; i < end; i++) w += x[i] * x[i]; break;
            case "product": w = 1.0; for (int i = begin; i < end; i++) w *= x[i]; break;
            case "mean": w = length == 0 ? Double.NaN : mean(x, begin, length); break;
            case "max":
            case "min":
                if (length == 0) { w = Double.NaN; break; }
                w = x[begin];
                for (int i = begin; i < end; i++) {
                    if (!Double.isNaN(x[i])) {
                        if (name.equals("max")) w = (w > x[i]) ? w : x[i];
                        else w = (w < x[i]) ? w : x[i];
                    }
                }
                break;
            case "variance":
            case "populationVariance": {
                boolean corrected = name.equals("variance");
                if (length == 0) w = Double.NaN;
                else if (length == 1) w = 0.0;
                else w = var(x, withMean ? (Double) a[mi] : mean(x, begin, length), begin, length, corrected);
                break;
            }
            default: return "no statement for " + entry;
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

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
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
