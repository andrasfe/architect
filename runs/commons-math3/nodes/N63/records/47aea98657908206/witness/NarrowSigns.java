package org.apache.commons.math3.util;

/**
 * N64 (with FloatCloseness): the sign copy behind MathUtils.copySign on byte and short, in int
 * arithmetic. No state, no objects.
 */
final class NarrowSigns {
    private NarrowSigns() {
    }

    /** |m| for s >= 0, -|m| otherwise; m is above Integer.MIN_VALUE. */
    static int signed(int m, int s) {
        final int a = m < 0 ? -m : m;
        return s >= 0 ? a : -a;
    }
}
