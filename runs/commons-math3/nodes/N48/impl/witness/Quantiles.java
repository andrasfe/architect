package org.apache.commons.math3.stat.descriptive.rank;

import java.util.Arrays;
import org.apache.commons.math3.exception.NotANumberException;
import org.apache.commons.math3.stat.ranking.NaNStrategy;
import org.apache.commons.math3.util.KthSelector;

/**
 * N48: the percentile estimate of a slice of a double array that the glue has already checked
 * (values not null, the slice inside the array, p in (0, 100] or NaN), with no state.
 *
 * One straight path for every configuration (the defaults, and the others reachable only
 * through withEstimationType, withNaNStrategy and withKthSelector, which are not entries of
 * the system): the work array the NaN strategy gives (the stored data as it is), the
 * estimation type's index and interpolation written out here (the class Javadoc's LEGACY
 * formula and the nine Hyndman-Fan ones, in the original's IEEE operations), and the order
 * statistics picked by the KthSelector it is handed with the pivot cache it is handed, so the
 * selection, and what it does with NaN under FIXED, is the receiver's own.
 */
final class Quantiles {
    private Quantiles() {
    }

    static double estimate(final double[] values, final int begin, final int length, final double p,
                           final Percentile.EstimationType type, final NaNStrategy nan,
                           final KthSelector selector, final int[] pivots, final boolean stored) {
        if (stored) {
            // the stored data is used as it is (setData did the NaN handling, if any) and the
            // selection reorders it in place, with the cache setData made
            return values.length == 0 ? Double.NaN : selected(type, values, pivots, p, selector);
        }
        final double[] work;
        switch (nan) {
        case MAXIMAL:
            work = replaced(values, begin, length, Double.POSITIVE_INFINITY);
            break;
        case MINIMAL:
            work = replaced(values, begin, length, Double.NEGATIVE_INFINITY);
            break;
        case REMOVED:
            work = withoutNaN(values, begin, length);
            break;
        case FAILED:
            work = Arrays.copyOfRange(values, begin, begin + length);
            for (final double x : work) {
                if (Double.isNaN(x)) {
                    throw new NotANumberException();
                }
            }
            break;
        default:
            work = Arrays.copyOfRange(values, begin, begin + length);
            break;
        }
        return work.length == 0 ? Double.NaN : selected(type, work, pivots, p, selector);
    }

    /** The estimate of the type on work through the selector, as the original computes it. */
    private static double selected(final Percentile.EstimationType type, final double[] work, final int[] pivots,
                                   final double p, final KthSelector selector) {
        final int n = work.length;
        final double pos = index(type, p / 100d, n);
        switch (type) {
        case R_1:
            return interpolated(work, pivots, Math.ceil(pos - 0.5), n, selector);
        case R_2:
            final double low = interpolated(work, pivots, Math.ceil(pos - 0.5), n, selector);
            final double high = interpolated(work, pivots, Math.floor(pos + 0.5), n, selector);
            return (low + high) / 2;
        default:
            return interpolated(work, pivots, pos, n, selector);
        }
    }

    /** The element at the 1-based position pos, interpolated linearly between neighbours. */
    private static double interpolated(final double[] work, final int[] pivots, final double pos,
                                       final int length, final KthSelector selector) {
        final double fpos = Math.floor(pos);
        final int intPos = (int) fpos;
        final double dif = pos - fpos;
        if (pos < 1) {
            return selector.select(work, pivots, 0);
        }
        if (pos >= length) {
            return selector.select(work, pivots, length - 1);
        }
        final double lower = selector.select(work, pivots, intPos - 1);
        final double upper = selector.select(work, pivots, intPos);
        return lower + dif * (upper - lower);
    }

    /** The 1-based position of the q-quantile (q = p/100) among n values, per type. */
    private static double index(final Percentile.EstimationType type, final double q, final int n) {
        switch (type) {
        case LEGACY:
            return Double.compare(q, 0d) == 0 ? 0 : Double.compare(q, 1d) == 0 ? n : q * (n + 1);
        case R_1:
            return Double.compare(q, 0d) == 0 ? 0 : n * q + 0.5;
        case R_2:
            return Double.compare(q, 1d) == 0 ? n : Double.compare(q, 0d) == 0 ? 0 : n * q + 0.5;
        case R_3:
            return Double.compare(q, 1d / 2 / n) <= 0 ? 0 : Math.rint(n * q);
        case R_4:
            return Double.compare(q, 1d / n) < 0 ? 0 : Double.compare(q, 1d) == 0 ? n : n * q;
        case R_5:
            return Double.compare(q, 1d / 2 / n) < 0 ? 0 : Double.compare(q, (n - 0.5) / n) >= 0 ? n : n * q + 0.5;
        case R_6:
            return Double.compare(q, 1d / (n + 1)) < 0 ? 0 : Double.compare(q, 1d * n / (n + 1)) >= 0 ? n : (n + 1) * q;
        case R_7:
            return Double.compare(q, 0d) == 0 ? 0 : Double.compare(q, 1d) == 0 ? n : 1 + (n - 1) * q;
        case R_8:
            return Double.compare(q, 2 * (1d / 3) / (n + 1d / 3)) < 0 ? 0
                 : Double.compare(q, (n - 1d / 3) / (n + 1d / 3)) >= 0 ? n : (n + 1d / 3) * q + 1d / 3;
        default: // R_9
            return Double.compare(q, 5d / 8 / (n + 0.25)) < 0 ? 0
                 : Double.compare(q, (n - 3d / 8) / (n + 0.25)) >= 0 ? n : (n + 0.25) * q + 3d / 8;
        }
    }

    private static double[] withoutNaN(final double[] values, final int begin, final int length) {
        final double[] out = new double[length];
        int n = 0;
        for (int i = begin; i < begin + length; i++) {
            if (!Double.isNaN(values[i])) {
                out[n++] = values[i];
            }
        }
        return n == length ? out : Arrays.copyOf(out, n);
    }

    private static double[] replaced(final double[] values, final int begin, final int length, final double with) {
        final double[] out = Arrays.copyOfRange(values, begin, begin + length);
        for (int i = 0; i < length; i++) {
            if (Double.isNaN(out[i])) {
                out[i] = with;
            }
        }
        return out;
    }
}
