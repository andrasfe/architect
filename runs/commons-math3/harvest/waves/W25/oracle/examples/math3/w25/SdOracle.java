package examples.math3.w25;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.moment.SecondMoment;
import org.apache.commons.math3.stat.descriptive.moment.StandardDeviation;

/**
 * Executable mirror of the root statement R130 (wave W25, statements/R130.lean): the evaluate
 * methods of StandardDeviation, bit for bit, on a whole array or a range, around the range's
 * mean or a given one: Math.sqrt of the corrected two-pass variance (divisor n - 1 or n by
 * the receiver's isBiasCorrected), the formulas written out here independently of the subject.
 *
 * Range checks, in order: a null array gives NullArgumentException, a negative begin or
 * length NotPositiveException, a range past the end NumberIsTooLargeException; an empty range
 * gives NaN; one value gives 0.
 *
 * Left open (FREE): evaluate(values, mean) with a null values array (the original
 * dereferences it first), a range end past Integer.MAX_VALUE, the bits of a NaN result, the
 * receiver's state after the call, and every exception message. Arrays are left as they were.
 *
 * Objects: "sd:1" a bias-corrected StandardDeviation, "sd:0" a population one, "sd:set0" a
 * corrected one set to population, "sd:m2" and "sd:m2:0" ones on an external SecondMoment,
 * "sd:inc" one that has been incremented with 1 and 4, "sd:copy" a copy of a population one.
 * Only receivers of exactly this class are admitted.
 */
public final class SdOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException";

    private double[] before;

    @Override
    public Object object(String name) {
        if (name.equals("sd:1")) return new StandardDeviation(true);
        if (name.equals("sd:0")) return new StandardDeviation(false);
        if (name.equals("sd:set0")) {
            StandardDeviation s = new StandardDeviation(true);
            s.setBiasCorrected(false);
            return s;
        }
        if (name.equals("sd:m2")) return new StandardDeviation(new SecondMoment());
        if (name.equals("sd:m2:0")) return new StandardDeviation(false, new SecondMoment());
        if (name.equals("sd:inc")) {
            StandardDeviation s = new StandardDeviation();
            s.increment(1.0);
            s.increment(4.0);
            return s;
        }
        if (name.equals("sd:copy")) return new StandardDeviation(new StandardDeviation(false));
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null || a[0].getClass() != StandardDeviation.class) return false;
        before = a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (before != null && !sameAll(before, (double[]) a[1])) return "argument 1 changed";
        boolean corrected = ((StandardDeviation) a[0]).isBiasCorrected();
        String desc = entry.substring(entry.indexOf('('));
        boolean hasMean = desc.startsWith("([DD");
        boolean whole = !desc.contains("II)");
        double[] v = before;
        int k = 2;
        double m = hasMean ? (Double) a[k++] : 0;
        if (whole && v == null && hasMean) return Oracle.FREE;
        if (v == null) return throwsExactly(thrown, NAE);
        int b = whole ? 0 : (Integer) a[k];
        int l = whole ? v.length : (Integer) a[k + 1];
        if (b < 0 || l < 0) return throwsExactly(thrown, NOTPOS);
        if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
        if (b + l > v.length) return throwsExactly(thrown, TOOLARGE);
        double w;
        if (l == 0) w = Double.NaN;
        else if (l == 1) w = 0.0;
        else w = Math.sqrt(var(v, hasMean ? m : mean(v, b, l), b, l, corrected));
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null : "expected " + w + ", got " + r;
    }

    /** Mean's two-pass estimate: the sum over n, corrected by the mean deviation. */
    static double mean(double[] x, int begin, int length) {
        double s = 0.0;
        for (int i = begin; i < begin + length; i++) s += x[i];
        double n = length, xbar = s / n, c = 0;
        for (int i = begin; i < begin + length; i++) c += x[i] - xbar;
        return xbar + (c / n);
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

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
