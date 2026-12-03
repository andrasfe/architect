package examples.math3.w12;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.moment.Mean;
import org.apache.commons.math3.stat.descriptive.moment.Variance;

/**
 * Executable mirror of the root statements R95-R98 (wave W12, statements/*.lean): the evaluate
 * methods of Mean and Variance, bit for bit, on a whole array or a range, unweighted or
 * weighted, and (Variance) around a given mean. The formulas are written out here from the
 * Javadoc's algorithms (two-pass mean with its correction; the corrected two-pass variance,
 * divisor n - 1 or n by the receiver's isBiasCorrected), independently of the subject.
 *
 * Range checks (unweighted), in order: a null array gives NullArgumentException, a negative
 * begin or length NotPositiveException, a range past the end NumberIsTooLargeException; an
 * empty range gives NaN; one value gives 0 (variance). Weighted, in order: a null array
 * NullArgumentException, arrays of two lengths DimensionMismatchException, then, on a valid
 * range, a NaN, infinite or negative weight in it, or no positive weight (an empty range has
 * none), MathIllegalArgumentException.
 *
 * Left open (FREE): a weighted call on an invalid range (the original reads the weights
 * before checking the range: ArrayIndexOutOfBoundsException or MathIllegalArgumentException),
 * the whole-array forms with a null values array where the original dereferences it first
 * (NullPointerException), a range end past Integer.MAX_VALUE, the receiver's state after the
 * call (the Javadoc says it is unchanged; the original's Variance clears it), and every
 * exception message. Arrays are left as they were.
 *
 * Objects: "mean:" a Mean, "var:1" a bias-corrected Variance, "var:0" a population Variance.
 */
public final class MomentOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException", DIM = X + "DimensionMismatchException",
        MIAE = X + "MathIllegalArgumentException";

    private double[][] arrays;

    @Override
    public Object object(String name) {
        if (name.equals("mean:")) return new Mean();
        if (name.equals("var:1")) return new Variance(true);
        if (name.equals("var:0")) return new Variance(false);
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        arrays = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof double[]) arrays[i] = ((double[]) a[i]).clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (arrays[i] != null && !sameAll(arrays[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        boolean isVar = a[0] instanceof Variance;
        boolean corrected = isVar && ((Variance) a[0]).isBiasCorrected();
        String desc = entry.substring(entry.indexOf('('));
        // the arguments after the receiver, by shape
        double[] v = arrays[1], w = null;
        boolean weighted = desc.startsWith("([D[D");
        boolean hasMean = desc.startsWith("([DD") || desc.startsWith("([D[DD");
        boolean whole = !desc.contains("II)");
        int k = 2;
        if (weighted) { w = arrays[2]; k = 3; }
        double m = hasMean ? (Double) a[k++] : 0;
        if (whole && a[1] == null && (weighted || hasMean)) return Oracle.FREE;
        int b = whole ? 0 : (Integer) a[k];
        int l = whole ? (v == null ? 0 : v.length) : (Integer) a[k + 1];

        if (!weighted) {
            if (v == null) return throwsExactly(thrown, NAE);
            if (b < 0 || l < 0) return throwsExactly(thrown, NOTPOS);
            if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
            if (b + l > v.length) return throwsExactly(thrown, TOOLARGE);
            if (l == 0) return value(Double.NaN, result, thrown);
            if (!isVar) return value(mean(v, b, l), result, thrown);
            if (l == 1) return value(0.0, result, thrown);
            double mu = hasMean ? m : mean(v, b, l);
            return value(var(v, mu, b, l, corrected), result, thrown);
        }
        if (v == null || w == null) return throwsExactly(thrown, NAE);
        if (v.length != w.length) return throwsExactly(thrown, DIM);
        if (b < 0 || l < 0 || (long) b + l > v.length) return Oracle.FREE;
        boolean positive = false;
        for (int i = b; i < b + l; i++) {
            if (Double.isNaN(w[i]) || Double.isInfinite(w[i]) || w[i] < 0) return throwsExactly(thrown, MIAE);
            if (w[i] > 0) positive = true;
        }
        if (!positive) return throwsExactly(thrown, MIAE);
        if (!isVar) return value(wmean(v, w, b, l), result, thrown);
        if (l == 1) return value(0.0, result, thrown);
        double mu = hasMean ? m : wmean(v, w, b, l);
        return value(wvar(v, w, mu, b, l, corrected), result, thrown);
    }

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

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
