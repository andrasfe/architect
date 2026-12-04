package examples.math3.w17;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.moment.Skewness;

/**
 * Executable mirror of the root statement R109 (wave W17, statements/R109.lean):
 * Skewness.evaluate on a whole array or a range, bit for bit, computed here independently of
 * the subject.
 *
 * Range checks, in order: a null array gives NullArgumentException, a negative begin or
 * length NotPositiveException, a range past the end NumberIsTooLargeException. Then NaN for
 * fewer than three values; otherwise the two-pass mean m (Mean's), the corrected two-pass
 * variance v around it, the sum of the cubed deviations from 0, left to right, divided by
 * v * Math.sqrt(v), times n / ((n - 1)(n - 2)).
 *
 * The whole-array form may instead give the value of the path its inherited Javadoc
 * describes (clear, increment on each value, getResult): ThirdMoment's one-pass moments, 0
 * where m2 / (n - 1) is below 10E-20, else (n * m3) / ((n - 1)(n - 2) * sqrt(v) * v). Where
 * the two differ, a result that is one of them is FREE.
 *
 * Left open (FREE): a range end past Integer.MAX_VALUE; the bits of a NaN result (the
 * statement compares doubles as Double.equals; HotSpot may order the operands of + and *
 * either way, which changes a NaN's bits); the receiver's state after the call; every
 * exception message. Arrays are left as they were.
 *
 * Objects: "skew:" a Skewness with no data.
 */
public final class SkewOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException";

    private double[] before;

    @Override
    public Object object(String name) {
        return name.equals("skew:") ? new Skewness() : null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (before != null && !sameAll(before, (double[]) a[1])) return "argument 1 changed";
        double[] v = before;
        boolean whole = a.length == 2;
        if (v == null) return throwsExactly(thrown, NAE);
        int b = whole ? 0 : (Integer) a[2];
        int l = whole ? v.length : (Integer) a[3];
        if (b < 0 || l < 0) return throwsExactly(thrown, NOTPOS);
        if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
        if (b + l > v.length) return throwsExactly(thrown, TOOLARGE);
        double w = skew(v, b, l);
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (whole) {
            double u = incremental(v);
            if (!Double.valueOf(w).equals(Double.valueOf(u))) {
                return Double.valueOf(r).equals(Double.valueOf(w)) || Double.valueOf(r).equals(Double.valueOf(u))
                    ? Oracle.FREE : "expected " + w + " or " + u + ", got " + r;
            }
        }
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null : "expected " + w + ", got " + r;
    }

    /** The skewness of v[b .. b + l - 1] (a valid range). */
    static double skew(double[] v, int b, int l) {
        if (l < 3) return Double.NaN;
        double s = 0.0;
        for (int i = b; i < b + l; i++) s += v[i];
        double n = l, xbar = s / n, c = 0.0;
        for (int i = b; i < b + l; i++) c += v[i] - xbar;
        double m = xbar + (c / n);
        double acc = 0.0, acc2 = 0.0;
        for (int i = b; i < b + l; i++) {
            double d = v[i] - m;
            acc += d * d;
            acc2 += d;
        }
        double var = (acc - (acc2 * acc2 / n)) / (n - 1);
        double cubes = 0.0;
        for (int i = b; i < b + l; i++) {
            double d = v[i] - m;
            cubes += d * d * d;
        }
        return (n / ((n - 1) * (n - 2))) * (cubes / (var * Math.sqrt(var)));
    }

    /** The increment path: ThirdMoment's moments from a cleared state, then getResult. */
    static double incremental(double[] v) {
        long n = 0;
        double m1 = 0.0, m2 = 0.0, m3 = 0.0;
        for (double d : v) {
            double prevM2 = m2;
            n++;
            double n0 = n;
            double dev = d - m1;
            double nDev = dev / n0;
            m1 += nDev;
            m2 += ((double) n - 1) * dev * nDev;
            double nDevSq = nDev * nDev;
            m3 = m3 - 3.0 * nDev * prevM2 + (n0 - 1) * (n0 - 2) * nDevSq * dev;
        }
        if (n < 3) return Double.NaN;
        double variance = m2 / (n - 1);
        if (variance < 10E-20) return 0.0d;
        double n0 = n;
        return (n0 * m3) / ((n0 - 1) * (n0 - 2) * Math.sqrt(variance) * variance);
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
