package examples.math3.w9;

import architect.harness.Oracle;

/**
 * Executable mirror of N20's contract (contracts/Closeness.lean): the distance in ulps (for
 * every n), the absolute and relative tolerances, x + d - x, the reduce formula, the sign copy
 * in int and long arithmetic, and the first non-finite entry of a non-null array, bit for bit
 * (as Double.equals), leaving the array as it was. A null array is outside the precondition.
 */
public final class ClosenessOracle implements Oracle {
    static final String P = "org.apache.commons.math3.util.Closeness.";

    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = null;
        if (entry.endsWith("([D)I")) {
            if (a[0] == null) return false;
            before = ((double[]) a[0]).clone();
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('(')), desc = m.substring(m.indexOf('('));
        switch (desc) {
            case "(DDI)Z":
                return bool(ulps((Double) a[0], (Double) a[1], (Integer) a[2]), result);
            case "(DDD)Z": {
                double x = (Double) a[0], y = (Double) a[1], e = (Double) a[2];
                boolean w = name.equals("absWithin") ? absD(y - x) <= e
                    : absD((x - y) / maxD(absD(x), absD(y))) <= e;
                return bool(w, result);
            }
            case "(DD)D": {
                double x = (Double) a[0], d = (Double) a[1];
                return value(x + d - x, result);
            }
            case "(DDD)D": {
                double x = (Double) a[0], p = absD((Double) a[1]), c = (Double) a[2];
                return value(x - p * Math.floor((x - c) / p) - c, result);
            }
            case "(II)I": {
                int mg = (Integer) a[0], s = (Integer) a[1];
                int abs = mg < 0 ? -mg : mg, w = s >= 0 ? abs : -abs;
                return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
            }
            case "(JJ)J": {
                long mg = (Long) a[0], s = (Long) a[1];
                long abs = mg < 0 ? -mg : mg, w = s >= 0 ? abs : -abs;
                return result instanceof Long && (Long) result == w ? null : "expected " + w + ", got " + result;
            }
            case "([D)I": {
                double[] now = (double[]) a[0];
                for (int i = 0; i < before.length; i++) {
                    if (Double.doubleToRawLongBits(before[i]) != Double.doubleToRawLongBits(now[i])) return "argument changed";
                }
                int w = -1;
                for (int i = before.length - 1; i >= 0; i--) if (Double.isInfinite(before[i]) || Double.isNaN(before[i])) w = i;
                return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
            }
            default:
                return "no contract for " + entry;
        }
    }

    static String bool(boolean w, Object result) {
        return result instanceof Boolean && (Boolean) result == w ? null : "expected " + w + ", got " + result;
    }

    static String value(double w, Object result) {
        return result instanceof Double && same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    /** Neither NaN, and the distance in ulps (-0.0 with +0.0 at 0) at most n; exact, in BigInteger. */
    static boolean ulps(double x, double y, long n) {
        if (Double.isNaN(x) || Double.isNaN(y)) return false;
        return ord(x).subtract(ord(y)).abs().compareTo(java.math.BigInteger.valueOf(n)) <= 0;
    }

    static java.math.BigInteger ord(double x) {
        long b = Double.doubleToRawLongBits(x);
        java.math.BigInteger mag = java.math.BigInteger.valueOf(b & 0x7FFFFFFFFFFFFFFFL);
        return b < 0 ? mag.negate() : mag;
    }

    static double absD(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0x7FFFFFFFFFFFFFFFL);
    }

    static double maxD(double a, double b) {
        if (a > b) return a;
        if (a < b) return b;
        if (a != b) return Double.NaN;
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }
}
