package examples.math3.w9;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R77-R83 (wave W9, statements/*.lean): Precision's
 * comparisons of doubles (within ulps, an absolute or a relative tolerance), its
 * representableDelta, and MathUtils' equals, reduce, copySign on int and long and
 * checkFinite, evaluated here in Java arithmetic, independently of the subject. compareTo is
 * checked by the sign of its result only.
 *
 * Left open (FREE): maxUlps = 0 with the same double or the two zeros (the Javadoc counts -1
 * doubles between, so false; the code compares the distance 0 with 0, so true), and
 * checkFinite of a null array.
 */
public final class CompareOracle implements Oracle {
    static final String PR = "org.apache.commons.math3.util.Precision.", MU = "org.apache.commons.math3.util.MathUtils.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String MAE = X + "MathArithmeticException", NFX = X + "NotFiniteNumberException";

    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = a.length == 1 && a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        boolean pr = entry.startsWith(PR);
        String m = entry.substring((pr ? PR : MU).length());
        String name = m.substring(0, m.indexOf('(')), desc = m.substring(m.indexOf('('));
        if (pr) {
            double x = (Double) a[0], y = (Double) a[1];
            switch (desc) {
                case "(DD)Z":
                    return bool(name.equals("equals") ? ulps(x, y, 1) : bothNaN(x, y) || ulps(x, y, 1), result, thrown);
                case "(DDI)Z": {
                    int n = (Integer) a[2];
                    if (open(x, y, n)) return Oracle.FREE;
                    return bool(name.equals("equals") ? ulps(x, y, n) : bothNaN(x, y) || ulps(x, y, n), result, thrown);
                }
                case "(DDD)Z": {
                    double e = (Double) a[2];
                    boolean w;
                    if (name.equals("equals")) w = ulps(x, y, 1) || absD(y - x) <= e;
                    else if (name.equals("equalsIncludingNaN")) w = bothNaN(x, y) || ulps(x, y, 1) || absD(y - x) <= e;
                    else w = ulps(x, y, 1) || absD((x - y) / maxD(absD(x), absD(y))) <= e;
                    return bool(w, result, thrown);
                }
                case "(DDD)I":
                case "(DDI)I": {
                    boolean eq;
                    if (desc.equals("(DDI)I")) {
                        int n = (Integer) a[2];
                        if (open(x, y, n)) return Oracle.FREE;
                        eq = ulps(x, y, n);
                    } else {
                        eq = ulps(x, y, 1) || absD(y - x) <= (Double) a[2];
                    }
                    int w = eq ? 0 : x < y ? -1 : 1;
                    if (thrown != null) return "threw " + thrown;
                    if (!(result instanceof Integer)) return "must return an int";
                    return Integer.signum((Integer) result) == w ? null : "expected the sign " + w + ", got " + result;
                }
                case "(DD)D":
                    return value(x + y - x, result, thrown);
                default:
                    return "no statement for " + entry;
            }
        }
        switch (desc) {
            case "(DD)Z":
                return bool(same((Double) a[0], (Double) a[1]), result, thrown);
            case "(DDD)D": {
                double x = (Double) a[0], p = absD((Double) a[1]), c = (Double) a[2];
                return value(x - p * Math.floor((x - c) / p) - c, result, thrown);
            }
            case "(II)I": {
                long mg = (Integer) a[0], s = (Integer) a[1];
                if (mg == Integer.MIN_VALUE && s >= 0) return throwsExactly(thrown, MAE);
                long w = s >= 0 ? Math.abs(mg) : -Math.abs(mg);
                if (thrown != null) return "threw " + thrown;
                return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
            }
            case "(JJ)J": {
                long mg = (Long) a[0], s = (Long) a[1];
                if (mg == Long.MIN_VALUE) {
                    if (s >= 0) return throwsExactly(thrown, MAE);
                    if (thrown != null) return "threw " + thrown;
                    return result instanceof Long && (Long) result == Long.MIN_VALUE ? null : "expected " + Long.MIN_VALUE + ", got " + result;
                }
                long w = s >= 0 ? Math.abs(mg) : -Math.abs(mg);
                if (thrown != null) return "threw " + thrown;
                return result instanceof Long && (Long) result == w ? null : "expected " + w + ", got " + result;
            }
            case "(D)V": {
                double x = (Double) a[0];
                if (Double.isInfinite(x) || Double.isNaN(x)) return throwsExactly(thrown, NFX);
                return thrown == null ? null : "threw " + thrown;
            }
            case "([D)V": {
                if (before == null) return Oracle.FREE;
                double[] now = (double[]) a[0];
                for (int i = 0; i < before.length; i++) {
                    if (Double.doubleToRawLongBits(before[i]) != Double.doubleToRawLongBits(now[i])) return "argument changed";
                }
                for (double x : before) if (Double.isInfinite(x) || Double.isNaN(x)) return throwsExactly(thrown, NFX);
                return thrown == null ? null : "threw " + thrown;
            }
            default:
                return "no statement for " + entry;
        }
    }

    static boolean bothNaN(double x, double y) {
        return Double.isNaN(x) && Double.isNaN(y);
    }

    /** Neither NaN, and the distance in ulps (-0.0 with +0.0 at 0) at most n; exact, in BigInteger. */
    static boolean ulps(double x, double y, long n) {
        if (Double.isNaN(x) || Double.isNaN(y)) return false;
        return ord(x).subtract(ord(y)).abs().compareTo(java.math.BigInteger.valueOf(n)) <= 0;
    }

    /** The doubles on a line: the magnitude bits, negated for a set sign bit. */
    static java.math.BigInteger ord(double x) {
        long b = Double.doubleToRawLongBits(x);
        java.math.BigInteger mag = java.math.BigInteger.valueOf(b & 0x7FFFFFFFFFFFFFFFL);
        return b < 0 ? mag.negate() : mag;
    }

    /** maxUlps = 0 and the same double (or the two zeros): the Javadoc says false, the code true. */
    static boolean open(double x, double y, int n) {
        return n == 0 && !Double.isNaN(x) && !Double.isNaN(y) && ord(x).equals(ord(y));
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

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Boolean && (Boolean) result == w ? null : "expected " + w + ", got " + result;
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }
}
