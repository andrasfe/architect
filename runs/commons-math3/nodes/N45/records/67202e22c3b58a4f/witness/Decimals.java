package org.apache.commons.math3.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * N46: decimal rounding of a finite double, with no state. x is read as the decimal
 * Double.toString prints for it and rounded to scale places with one of BigDecimal's eight
 * modes; the result is the double nearest to the rounded decimal.
 */
final class Decimals {
    private Decimals() {
    }

    /**
     * The finite x rounded to scale decimal places with mode (0 to 7, as BigDecimal's
     * ROUND_* constants); ArithmeticException for ROUND_UNNECESSARY when rounding is needed.
     */
    static double round(final double x, final int scale, final int mode) {
        return new BigDecimal(Double.toString(x)).setScale(scale, RoundingMode.valueOf(mode)).doubleValue();
    }
}
