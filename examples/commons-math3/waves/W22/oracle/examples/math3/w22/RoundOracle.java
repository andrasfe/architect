package examples.math3.w22;

import architect.harness.Oracle;
import java.math.BigDecimal;

/**
 * Executable mirror of the root statements R125-R126 (wave W22, statements/*.lean),
 * computed here independently of the subject.
 *
 * Precision.round(x, scale[, mode]): NaN for NaN, x for an infinite x; for a finite x,
 * IllegalArgumentException (exactly) for a mode outside 0..7, otherwise the rounding with
 * BigDecimal's mode of either reading of x, its exact value (new BigDecimal(x)) or the
 * decimal Double.toString prints for it, a zero carrying the sign of x, and
 * ArithmeticException (exactly) for ROUND_UNNECESSARY when that reading needs rounding.
 * Pinned where the two readings give the same outcome; FREE when they differ and the
 * outcome is one of them. Not run (left open): |scale| > 400.
 *
 * MathUtils.normalizeAngle(a, center): a - 2π·floor((a + π - center) / 2π), bit for bit.
 * NaN bits and exception messages are open.
 */
public final class RoundOracle implements Oracle {
    static final String AE = "java.lang.ArithmeticException";
    static final String IAE = "java.lang.IllegalArgumentException";
    static final double PI = Double.longBitsToDouble(0x400921FB54442D18L);
    static final double TWO_PI = 2 * PI;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.contains(".round(")) return Math.abs((Integer) a[1]) <= 400;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (entry.contains("normalizeAngle")) {
            double x = (Double) a[0], c = (Double) a[1];
            double w = x - TWO_PI * Math.floor((x + PI - c) / TWO_PI);
            if (thrown != null) return "threw " + thrown;
            if (!(result instanceof Double) || !Double.valueOf(w).equals(result)) return "expected " + w + ", got " + result;
            return Double.isNaN(w) ? Oracle.FREE : null;
        }
        double x = (Double) a[0];
        int scale = (Integer) a[1];
        int mode = a.length > 2 ? (Integer) a[2] : BigDecimal.ROUND_HALF_UP;
        if (Double.isNaN(x)) {
            if (thrown != null) return "threw " + thrown;
            return result instanceof Double && Double.isNaN((Double) result) ? Oracle.FREE : "expected NaN, got " + result;
        }
        if (Double.isInfinite(x)) return value(x, result, thrown);
        if (mode < 0 || mode > 7) {
            return thrown != null && thrown.getClass().getName().equals(IAE) ? null
                : "expected " + IAE + ", got " + (thrown == null ? result : thrown);
        }
        Object exact = outcome(new BigDecimal(x), x, scale, mode);
        Object shortest = outcome(new BigDecimal(Double.toString(x)), x, scale, mode);
        String e = meets(exact, result, thrown), s = meets(shortest, result, thrown);
        if (exact.equals(shortest)) return e;
        if (e == null || s == null) return Oracle.FREE;
        return "expected " + exact + " or " + shortest + ", got " + (thrown != null ? thrown : result);
    }

    /** The double (as a Double) or the exception class name (as a String) of rounding d. */
    static Object outcome(BigDecimal d, double x, int scale, int mode) {
        BigDecimal r;
        try {
            r = d.setScale(scale, mode);
        } catch (ArithmeticException ex) {
            return AE;
        }
        double v = r.doubleValue();
        return v == 0 ? Double.valueOf(0.0 * x) : Double.valueOf(v);
    }

    static String meets(Object want, Object result, Throwable thrown) {
        if (want instanceof String) {
            return thrown != null && thrown.getClass().getName().equals(want) ? null : "expected " + want;
        }
        return value((Double) want, result, thrown);
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && Double.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }
}
