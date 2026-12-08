package examples.math3.w60;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R300-R302 (wave W60, statements/R300.lean to
 * R302.lean): FastMath's exponential (exp, expm1), logarithms (log, log1p, log10, log in a
 * base) and powers (pow of two doubles, of a double and an int, of a double and a long), bit
 * for bit as the original computes them (Expo.lean; computed here by ExpLogRef from the
 * same tables, independently of the program it checks).
 *
 * Every entry returns a double and throws nothing. Results compare as Double.equals: a NaN
 * result must be NaN, and its bits are left open (FREE). Nothing else is observable: the
 * entries are static and take only primitives.
 *
 * Left open (FREE when the result is one of the allowed values): expm1 where the original
 * loses an overflow and returns -1.0 (ExpLogRef.expm1Lost: -1.0 or +Infinity); log(base, x)
 * with base 0 and x positive (0 of either sign, as its Javadoc says, or the original's value)
 * and with base positive and x 0 (-Infinity, as its Javadoc says, or the original's value).
 */
public final class ExpLogOracle implements Oracle {
    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double w;
        switch (entry.substring(entry.indexOf("FastMath.") + 9)) {
            case "exp(D)D": w = ExpLogRef.exp((Double) a[0]); break;
            case "expm1(D)D": w = ExpLogRef.expm1((Double) a[0]); break;
            case "log(D)D": w = ExpLogRef.log((Double) a[0]); break;
            case "log1p(D)D": w = ExpLogRef.log1p((Double) a[0]); break;
            case "log10(D)D": w = ExpLogRef.log10((Double) a[0]); break;
            case "log(DD)D": w = ExpLogRef.log((Double) a[0], (Double) a[1]); break;
            case "pow(DD)D": w = ExpLogRef.pow((Double) a[0], (Double) a[1]); break;
            case "pow(DI)D": w = ExpLogRef.pow((Double) a[0], (int) (Integer) a[1]); break;
            case "pow(DJ)D": w = ExpLogRef.pow((Double) a[0], (long) (Long) a[1]); break;
            default: return "not an entry of R300-R302: " + entry;
        }
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        double[] alt = null;
        if (entry.endsWith("expm1(D)D") && ExpLogRef.expm1Lost((Double) a[0])) {
            alt = new double[] {-1.0, Double.POSITIVE_INFINITY};
        } else if (entry.endsWith("log(DD)D")) {
            double b = (Double) a[0], x = (Double) a[1];
            if (b == 0 && x > 0) alt = new double[] {0.0, -0.0, w};
            else if (b > 0 && x == 0) alt = new double[] {Double.NEGATIVE_INFINITY, w};
        }
        if (alt != null) {
            for (double v : alt) if (same(v, r)) return Oracle.FREE;
            return "expected one of " + java.util.Arrays.toString(alt) + ", got " + r;
        }
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return same(r, w) ? null
            : "expected " + w + " (" + Long.toHexString(Double.doubleToRawLongBits(w)) + "), got " + r
              + " (" + Long.toHexString(Double.doubleToRawLongBits(r)) + ")";
    }

    /** Double.equals: equal bits, every NaN alike. */
    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }
}
