package examples.math3.w22;

import architect.harness.Oracle;
import java.math.BigDecimal;

/**
 * Executable mirror of N46's contract (contracts/Decimals.lean): a finite x read as the
 * decimal Double.toString prints for it, rounded to scale places with the BigDecimal mode,
 * as the nearest double (a zero of either sign), or ArithmeticException exactly for
 * ROUND_UNNECESSARY when rounding is needed. Outside the precondition (not run): a NaN or
 * infinite x, |scale| > 400, a mode outside 0..7.
 */
public final class DecimalsOracle implements Oracle {
    @Override
    public boolean admits(String entry, Object[] a) {
        double x = (Double) a[0];
        int s = (Integer) a[1], m = (Integer) a[2];
        return !Double.isNaN(x) && !Double.isInfinite(x) && Math.abs(s) <= 400 && m >= 0 && m <= 7;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double x = (Double) a[0];
        int s = (Integer) a[1], m = (Integer) a[2];
        BigDecimal r;
        try {
            r = new BigDecimal(Double.toString(x)).setScale(s, m);
        } catch (ArithmeticException ex) {
            return thrown != null && thrown.getClass() == ArithmeticException.class ? null
                : "expected java.lang.ArithmeticException, got " + (thrown == null ? result : thrown);
        }
        double w = r.doubleValue();
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double v = (Double) result;
        if (w == 0) return v == 0 ? (Double.valueOf(v).equals(w) ? null : Oracle.FREE) : "expected a zero, got " + v;
        return Double.valueOf(v).equals(w) ? null : "expected " + w + ", got " + v;
    }
}
