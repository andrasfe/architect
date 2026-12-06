package org.apache.commons.math3.stat;

import java.util.Arrays;

/**
 * N56: the modes of a slice of a double array that the glue has already checked (values not
 * null, the slice inside the array), with no state: the slice without its NaNs, sorted
 * (Double.compareTo's order, so -0.0 before 0.0), and every run of equal values (equal bits,
 * as Double.compareTo tells them apart) of the greatest length taken once, ascending. A new
 * array; the input is not written.
 */
final class Modes {
    private Modes() {
    }

    static double[] of(final double[] values, final int begin, final int length) {
        final double[] sorted = new double[length];
        int n = 0;
        for (int i = begin; i < begin + length; i++) {
            if (!Double.isNaN(values[i])) {
                sorted[n++] = values[i];
            }
        }
        Arrays.sort(sorted, 0, n);
        int best = 0;
        int count = 0;
        for (int i = 0; i < n; i += run(sorted, i, n)) {
            final int r = run(sorted, i, n);
            if (r > best) {
                best = r;
                count = 1;
            } else if (r == best) {
                count++;
            }
        }
        final double[] modes = new double[count];
        int k = 0;
        for (int i = 0; i < n; i += run(sorted, i, n)) {
            if (run(sorted, i, n) == best) {
                modes[k++] = sorted[i];
            }
        }
        return modes;
    }

    /** The length of the run of values with the bits of s[i], from i. */
    private static int run(final double[] s, final int i, final int n) {
        final long bits = Double.doubleToLongBits(s[i]);
        int j = i + 1;
        while (j < n && Double.doubleToLongBits(s[j]) == bits) {
            j++;
        }
        return j - i;
    }
}
