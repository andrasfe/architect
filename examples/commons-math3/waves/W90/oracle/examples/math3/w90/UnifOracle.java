package examples.math3.w90;

import architect.harness.Oracle;
import org.apache.commons.math3.distribution.UniformIntegerDistribution;
import org.apache.commons.math3.distribution.UniformRealDistribution;
import org.apache.commons.math3.random.RandomGenerator;

/**
 * Executable mirror of the root statements R450 and R451 (wave W90, statements/*.lean):
 * UniformRealDistribution and UniformIntegerDistribution, computed here independently of
 * the subject. A distribution is read only through getSupportLowerBound() and
 * getSupportUpperBound() (lower l, upper u), on a receiver whose class is exactly the one
 * named. Doubles compare as Double.equals does (every NaN alike, -0.0 not 0.0).
 *
 * Real (R450). "Proper": l and u finite and u - l finite. On a proper receiver the
 * original's formulas are pinned, with the Javadoc's values allowed too where the two
 * differ: density 0.0 outside [l, u] and 1 / (u - l) inside, where at x = u (the
 * constructor's Javadoc calls u exclusive, and the cdf has no derivative there) 0.0 is
 * allowed too, and at NaN x NaN or the original's 1 / (u - l); cdf 0.0 at or below l, 1.0
 * at or above u, (x - l) / (u - l) between (NaN at NaN); quantile p * (u - l) + l, where
 * p = 0 also allows l and p = 1 also allows u (the Javadoc's infimum); mean 0.5 * (l + u),
 * or 0.5 * l + 0.5 * u where l + u overflows; variance (u - l)^2 / 12, or, where (u - l)^2
 * overflows or falls below the smallest normal double, also (u - l)^2 / 12 computed exactly
 * and rounded once; the lower support bound inclusive where 1 / (u - l) is finite (the
 * Javadoc: true iff the density there is finite). isSupportUpperBoundInclusive is any
 * boolean (the original says true, the constructor's Javadoc calls u exclusive). Open
 * (FREE) on a receiver that is not proper (an infinite or NaN bound, or u - l overflowing):
 * any double, and any boolean for the inclusive flags.
 * Everywhere: inverse cdf with p < 0 or p > 1 throws OutOfRangeException exactly; with NaN p
 * (which the Javadoc gives no quantile for) OutOfRangeException or NaN; the support is
 * connected.
 *
 * Integer (R451). n = u - l + 1 counted exactly (up to 2^32). probability 0.0 outside
 * [l, u], 1 / n inside; cdf 0.0 below l, 1.0 above u, (x - l + 1) / n between; mean
 * (l + u) / 2; variance (n² - 1) / 12, with n, x - l and l + u counted exactly in long and
 * the rest in double arithmetic. Where
 * the original's int arithmetic wraps (a range of more than Integer.MAX_VALUE values, or
 * l + u outside int), its value is allowed too (FREE when they differ). The support is
 * connected.
 *
 * Objects: "u:LOBITS,HIBITS" (hex raw bits) is new UniformRealDistribution(null, lo, hi);
 * "i:LO,HI" (decimal) is new UniformIntegerDistribution(null, lo, hi). No random generator
 * is made, as the Javadoc advises when no sampling is needed.
 */
public final class UnifOracle implements Oracle {
    static final String R = "org.apache.commons.math3.distribution.UniformRealDistribution.";
    static final String I = "org.apache.commons.math3.distribution.UniformIntegerDistribution.";
    static final String OOR = "org.apache.commons.math3.exception.OutOfRangeException";

    private double l, u;
    private int li, ui;

    @Override
    public Object object(String name) {
        if (name.startsWith("u:")) {
            String[] p = name.substring(2).split(",");
            return new UniformRealDistribution((RandomGenerator) null, bits(p[0]), bits(p[1]));
        }
        if (name.startsWith("i:")) {
            String[] p = name.substring(2).split(",");
            return new UniformIntegerDistribution((RandomGenerator) null, Integer.parseInt(p[0]), Integer.parseInt(p[1]));
        }
        return null;
    }

    static double bits(String h) {
        return Double.longBitsToDouble(Long.parseUnsignedLong(h, 16));
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a.length > 0 && a[0] != null && a[0].getClass() == UniformRealDistribution.class) {
            UniformRealDistribution d = (UniformRealDistribution) a[0];
            l = d.getSupportLowerBound();
            u = d.getSupportUpperBound();
        } else if (a.length > 0 && a[0] != null && a[0].getClass() == UniformIntegerDistribution.class) {
            UniformIntegerDistribution d = (UniformIntegerDistribution) a[0];
            li = d.getSupportLowerBound();
            ui = d.getSupportUpperBound();
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (a.length == 0 || a[0] == null) return Oracle.FREE;
        if (entry.startsWith(R)) {
            if (a[0].getClass() != UniformRealDistribution.class) return Oracle.FREE;
            return real(entry.substring(R.length()), a, result, thrown);
        }
        if (entry.startsWith(I)) {
            if (a[0].getClass() != UniformIntegerDistribution.class) return Oracle.FREE;
            return integer(entry.substring(I.length()), a, result, thrown);
        }
        return "unknown entry " + entry;
    }

    // ------------------------------------------------------------------ R450

    private String real(String m, Object[] a, Object result, Throwable thrown) {
        boolean proper = finite(l) && finite(u) && finite(u - l);
        String op = m.substring(0, m.indexOf('('));
        switch (op) {
            case "density": {
                double x = (Double) a[1];
                if (!proper) return anyD(result, thrown);
                if (Double.isNaN(x)) return either(Double.NaN, 1 / (u - l), result, thrown);
                if (x == u) return either(0.0, 1 / (u - l), result, thrown);
                return dbl(x < l || x > u ? 0.0 : 1 / (u - l), result, thrown);
            }
            case "cumulativeProbability": {
                double x = (Double) a[1];
                if (!proper) return anyD(result, thrown);
                return dbl(x <= l ? 0.0 : x >= u ? 1.0 : (x - l) / (u - l), result, thrown);
            }
            case "inverseCumulativeProbability": {
                double p = (Double) a[1];
                if (p < 0.0 || p > 1.0) return oor(thrown, result);
                if (Double.isNaN(p)) {
                    if (thrown != null) return thrown.getClass().getName().equals(OOR) ? Oracle.FREE : "threw " + thrown;
                    return result instanceof Double && Double.isNaN((Double) result) ? Oracle.FREE
                        : "expected NaN or " + OOR + ", got " + result;
                }
                if (!proper) return anyD(result, thrown);
                double w = p * (u - l) + l;
                if (p == 0.0) return either(w, l, result, thrown);
                if (p == 1.0) return either(w, u, result, thrown);
                return dbl(w, result, thrown);
            }
            case "getNumericalMean": {
                if (!proper) return anyD(result, thrown);
                double s = l + u;
                if (finite(s)) return dbl(0.5 * s, result, thrown);
                return either(0.5 * s, 0.5 * l + 0.5 * u, result, thrown);
            }
            case "getNumericalVariance": {
                if (!proper) return anyD(result, thrown);
                double d = u - l, sq = d * d;
                if (!finite(sq) || sq < Double.MIN_NORMAL) return either(sq / 12, exactVar(d), result, thrown);
                return dbl(sq / 12, result, thrown);
            }
            case "isSupportLowerBoundInclusive":
                if (!proper || !finite(1 / (u - l))) return anyZ(result, thrown);
                return bool(true, result, thrown);
            case "isSupportUpperBoundInclusive":
                return anyZ(result, thrown);
            case "isSupportConnected":
                return bool(true, result, thrown);
            default:
                return "unknown entry " + m;
        }
    }

    // ------------------------------------------------------------------ R451

    private String integer(String m, Object[] a, Object result, Throwable thrown) {
        long n = (long) ui - li + 1;
        String op = m.substring(0, m.indexOf('('));
        switch (op) {
            case "probability": {
                int x = (Integer) a[1];
                if (x < li || x > ui) return dbl(0.0, result, thrown);
                return either(1.0 / (double) n, 1.0 / (ui - li + 1), result, thrown);
            }
            case "cumulativeProbability": {
                int x = (Integer) a[1];
                if (x < li) return dbl(0.0, result, thrown);
                if (x > ui) return dbl(1.0, result, thrown);
                double exact = ((double) ((long) x - li) + 1.0) / ((double) ((long) ui - li) + 1.0);
                double orig = (x - li + 1.0) / (ui - li + 1.0);
                return either(exact, orig, result, thrown);
            }
            case "getNumericalMean":
                return either(0.5 * (double) ((long) li + ui), 0.5 * (li + ui), result, thrown);
            case "getNumericalVariance": {
                double ne = (double) n, no = ui - li + 1;
                return either((ne * ne - 1) / 12.0, (no * no - 1) / 12.0, result, thrown);
            }
            case "isSupportConnected":
                return bool(true, result, thrown);
            default:
                return "unknown entry " + m;
        }
    }

    // ------------------------------------------------------------------ helpers

    static boolean finite(double x) {
        return !Double.isNaN(x) && !Double.isInfinite(x);
    }

    static boolean same(double x, double y) {
        return Double.valueOf(x).equals(y);
    }

    static String dbl(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        return same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    /** One of two allowed doubles: pinned (null) where they are the same, else FREE. */
    static String either(double w1, double w2, Object result, Throwable thrown) {
        if (same(w1, w2)) return dbl(w1, result, thrown);
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected " + w1 + " or " + w2 + ", got " + result;
        double r = (Double) result;
        return same(r, w1) || same(r, w2) ? Oracle.FREE : "expected " + w1 + " or " + w2 + ", got " + r;
    }

    static String anyD(Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return result instanceof Double ? Oracle.FREE : "expected a double, got " + result;
    }

    /** (d * d) / 12 computed exactly, then rounded once to the nearest double. */
    static double exactVar(double d) {
        java.math.BigDecimal b = new java.math.BigDecimal(d);
        return exactDiv(b.multiply(b), java.math.BigDecimal.valueOf(12));
    }

    /** num / den over the reals rounded once to the nearest double (ties to even): the
     *  quotient is truncated to 1100 digits (more than any midpoint of two doubles has) and,
     *  where that is inexact, a sticky digit is appended, so the one rounding in
     *  doubleValue() sees the exact value's side of every midpoint. */
    static double exactDiv(java.math.BigDecimal num, java.math.BigDecimal den) {
        java.math.BigDecimal q = num.divide(den, new java.math.MathContext(1100, java.math.RoundingMode.DOWN));
        if (q.multiply(den).compareTo(num) != 0) {
            java.math.BigDecimal sticky = q.ulp().movePointLeft(1);
            q = q.signum() < 0 ? q.subtract(sticky) : q.add(sticky);
        }
        return q.doubleValue();
    }

    static String anyZ(Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return result instanceof Boolean ? Oracle.FREE : "expected a boolean, got " + result;
    }

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static String oor(Throwable thrown, Object result) {
        if (thrown == null) return "expected " + OOR + ", got " + result;
        return thrown.getClass().getName().equals(OOR) ? null : "expected " + OOR + ", got " + thrown;
    }
}
