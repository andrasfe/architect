package org.apache.commons.math3.stat;

import java.util.Arrays;

/**
 * N54: the default percentile estimate of a checked slice of a double array (values not null,
 * the slice inside the array, p in (0, 100]), with no state: the slice without its NaNs,
 * sorted, and the class Javadoc's LEGACY estimate on it (pos = p(n + 1)/100, the smallest
 * element below position 1, the largest from position n, else lower + d(upper - lower)); NaN
 * when nothing is left.
 */
final class Pcts {
    private Pcts() {
    }

    static double legacy(final double[] values, final int begin, final int length, final double p) {
        final double[] s = new double[length];
        int n = 0;
        for (int i = begin; i < begin + length; i++) {
            if (!Double.isNaN(values[i])) {
                s[n++] = values[i];
            }
        }
        if (n == 0) {
            return Double.NaN;
        }
        Arrays.sort(s, 0, n);
        final double q = p / 100d;
        final double pos = Double.compare(q, 0d) == 0 ? 0 : Double.compare(q, 1d) == 0 ? n : q * (n + 1);
        final double fpos = Math.floor(pos);
        final int intPos = (int) fpos;
        final double dif = pos - fpos;
        if (pos < 1) {
            return s[0];
        }
        if (pos >= n) {
            return s[n - 1];
        }
        final double lower = s[intPos - 1];
        final double upper = s[intPos];
        return lower + dif * (upper - lower);
    }
}
