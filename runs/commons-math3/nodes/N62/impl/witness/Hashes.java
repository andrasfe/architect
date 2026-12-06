package org.apache.commons.math3.util;

/**
 * N62 (with Orders): the hash codes of a double and of a double array, as Double.hashCode and
 * Arrays.hashCode define them, written out, with no state.
 */
final class Hashes {
    private Hashes() {
    }

    static int of(final double value) {
        final long bits = Double.doubleToLongBits(value);
        return (int) (bits ^ (bits >>> 32));
    }

    static int of(final double[] values) {
        if (values == null) {
            return 0;
        }
        int h = 1;
        for (final double v : values) {
            h = 31 * h + of(v);
        }
        return h;
    }
}
