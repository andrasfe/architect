package org.apache.commons.math3.stat.descriptive.moment;

/**
 * N50: the kurtosis of a range of a double array, in IEEE double, with no state and no checks
 * of its own (the range is valid): NaN for fewer than four values; otherwise the one-pass
 * mean and corrected variance (the updates Variance's SecondMoment makes), std = sqrt(v), the
 * sum of the fourth powers of the deviations over std^4, times n(n + 1) / ((n - 1)(n - 2)(n - 3)),
 * minus 3(n - 1)^2 / ((n - 2)(n - 3)). The powers are computed as FastMath.pow(x, 4.0) does,
 * the double-double square and multiply written out below.
 */
final class Kurts {
    private Kurts() {
    }

    static double kurtosis(final double[] values, final int begin, final int length) {
        if (length < 4) {
            return Double.NaN;
        }
        final int end = begin + length;
        double m1 = 0.0;
        double m2 = 0.0;
        long k = 0;
        for (int i = begin; i < end; i++) {
            k++;
            final double n0 = k;
            final double dev = values[i] - m1;
            final double nDev = dev / n0;
            m1 += nDev;
            m2 += (n0 - 1) * dev * nDev;
        }
        final double n = length;
        final double std = Math.sqrt(m2 / (n - 1));
        double fourths = 0.0;
        for (int i = begin; i < end; i++) {
            fourths += power(values[i] - m1, 4);
        }
        fourths /= power(std, 4);
        final double coefficientOne = (n * (n + 1)) / ((n - 1) * (n - 2) * (n - 3));
        final double termTwo = (3 * power(n - 1, 2)) / ((n - 2) * (n - 3));
        return (coefficientOne * fourths) - termTwo;
    }

    /**
     * x^e for e >= 1, as FastMath.pow(x, (double) e): square and multiply on double-double
     * values (full, high, low), high keeping the top 26 bits of the significand (Veltkamp), and
     * where an intermediate overflowed, NaN for NaN, a zero with x's sign for |x| < 1, -inf for
     * a negative x and odd e, else +inf.
     */
    private static double power(final double x, final int e) {
        double rf = 1.0;
        double rh = high(1.0);
        double rl = 1.0 - rh;
        double df = x;
        double dh = high(x);
        double dl = x - dh;
        for (int p = e; p != 0; p >>>= 1) {
            if ((p & 1) != 0) {
                final double f = rf * df;
                final double h = high(f);
                final double l = (f - h) + (rl * dl - (((f - rh * dh) - rl * dh) - rh * dl));
                rf = full(h, l);
                rh = h;
                rl = l;
            }
            final double f = df * df;
            final double h = high(f);
            final double l = (f - h) + (dl * dl - (((f - dh * dh) - dl * dh) - dh * dl));
            df = full(h, l);
            dh = h;
            dl = l;
        }
        if (!Double.isNaN(rf)) {
            return rf;
        }
        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (Math.abs(x) < 1) {
            return Math.copySign(0.0, x);
        }
        return x < 0 && (e & 1) == 1 ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
    }

    private static double high(final double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0xFFFFFFFFF8000000L);
    }

    /** The full part of a pair (high, low): low (or -0.0) when high is a zero, else the sum. */
    private static double full(final double h, final double l) {
        if (h == 0.0) {
            return l == 0.0 && Double.doubleToRawLongBits(h) == Long.MIN_VALUE ? -0.0 : l;
        }
        return h + l;
    }
}
