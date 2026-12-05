package examples.math3.w24;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.moment.Kurtosis;

/**
 * Executable mirror of the root statement R129 (wave W24, statements/R129.lean):
 * Kurtosis.evaluate on a whole array or a range, bit for bit, computed here independently of
 * the subject.
 *
 * Range checks, in order: a null array gives NullArgumentException, a negative begin or
 * length NotPositiveException, a range past the end NumberIsTooLargeException. Then NaN for
 * fewer than four values; otherwise Variance's one-pass mean m and corrected variance v
 * (SecondMoment's updates), std = Math.sqrt(v), the sum of the fourth powers of the
 * deviations from 0, left to right, divided by std^4, each power as FastMath.pow(x, 4.0)
 * computes it (the Split double-double product, written out here), times
 * n(n + 1) / ((n - 1)(n - 2)(n - 3)), minus 3(n - 1)^2 / ((n - 2)(n - 3)).
 *
 * The whole-array form may instead give the value of the path its inherited Javadoc
 * describes (clear, increment on each value, getResult): FourthMoment's one-pass moments, 0
 * where m2 / (n - 1) is below 10E-20, else
 * (n(n + 1) m4 - 3 m2 m2 (n - 1)) / ((n - 1)(n - 2)(n - 3) v v). Where the two differ, a
 * result that is one of them is FREE.
 *
 * Left open (FREE): a range end past Integer.MAX_VALUE; the bits of a NaN result; the
 * receiver's state after the call; every exception message. Arrays are left as they were.
 *
 * Objects: "kurt:" a Kurtosis with no data.
 */
public final class KurtOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException";

    private double[] before;

    @Override
    public Object object(String name) {
        return name.equals("kurt:") ? new Kurtosis() : null;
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
        double w = kurt(v, b, l);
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

    /** The increment path: FourthMoment's moments from a cleared state, then getResult. */
    static double incremental(double[] v) {
        long k = 0;
        double m1 = 0.0, m2 = 0.0, m3 = 0.0, m4 = 0.0;
        for (double d : v) {
            double pm2 = m2, pm3 = m3;
            k++;
            double n0 = k, dev = d - m1, nDev = dev / n0, nDevSq = nDev * nDev;
            m1 += nDev;
            m2 += (n0 - 1) * dev * nDev;
            m3 = m3 - 3.0 * nDev * pm2 + (n0 - 1) * (n0 - 2) * nDevSq * dev;
            m4 = m4 - 4.0 * nDev * pm3 + 6.0 * nDevSq * pm2 + ((n0 * n0) - 3 * (n0 - 1)) * (nDevSq * nDevSq * (n0 - 1) * n0);
        }
        if (k < 4) return Double.NaN;
        double var = m2 / (k - 1);
        if (var < 10E-20) return 0.0;
        double n = k;
        return (n * (n + 1) * m4 - 3 * m2 * m2 * (n - 1)) / ((n - 1) * (n - 2) * (n - 3) * var * var);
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

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
