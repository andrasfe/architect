package examples.math3.w15;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.moment.SemiVariance;
import org.apache.commons.math3.stat.descriptive.moment.SemiVariance.Direction;

/**
 * Executable mirror of the root statements R105-R107 (wave W15, statements/*.lean): the
 * evaluate methods of SemiVariance. Two values are computed here, independently of the
 * subject: the Javadoc's (the range only; the values strictly below the cutoff (downside) or
 * strictly above it (upside); NaN for no value, 0 for one; the sum of the squared deviations
 * from 0, left to right, over n - 1 or n) and the original's (on a range, the elements
 * start .. length - 1, or for evaluate(values, start, length) the whole array against the
 * range's mean; downside takes every value whose "greater than the cutoff" is false, so also
 * the cutoff itself and NaN; the array's length decides the NaN and 0 cases; the divisor is
 * the length argument). Where they are the same double the result is pinned; where they
 * differ either is allowed (FREE when the result is one of them). The cutoff defaults to the
 * two-pass mean of the range (Mean's).
 *
 * Range checks (evaluate(values), (values, start, length), (values, direction) and the
 * six-argument form), in order: a null array gives NullArgumentException, a negative start
 * or length NotPositiveException, a range past the end NumberIsTooLargeException.
 *
 * Left open (FREE): the bits of a NaN result (the statements compare doubles as
 * Double.equals, and the original's NaN differs by path: Double.NaN or a computed 0/0); a
 * null array in the forms with a cutoff and no range (the Javadoc says
 * MathIllegalArgumentException, the original throws NullPointerException); a null direction
 * once the array and the range have passed their checks;
 * a range end past Integer.MAX_VALUE; the receiver's state after the call; every exception
 * message. Arrays are left as they were.
 *
 * Objects: "sv:1d", "sv:0d", "sv:1u", "sv:0u" a SemiVariance (bias-corrected or not,
 * downside or upside); "up" and "down" the two Directions.
 */
public final class SemiOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException";
    static final String DIR = "Lorg/apache/commons/math3/stat/descriptive/moment/SemiVariance$Direction;";

    private double[] before;

    @Override
    public Object object(String name) {
        if (name.equals("up")) return Direction.UPSIDE;
        if (name.equals("down")) return Direction.DOWNSIDE;
        if (name.startsWith("sv:") && name.length() == 5) {
            return new SemiVariance(name.charAt(3) == '1', name.charAt(4) == 'u' ? Direction.UPSIDE : Direction.DOWNSIDE);
        }
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (before != null && !sameAll(before, (double[]) a[1])) return "argument 1 changed";
        SemiVariance sv = (SemiVariance) a[0];
        String desc = entry.substring(entry.indexOf('('));
        double[] v = before;
        boolean corrected = sv.isBiasCorrected();
        boolean up = sv.getVarianceDirection() == Direction.UPSIDE;
        switch (desc) {
            case "([D)D":
            case "([DII)D": {
                if (v == null) return throwsExactly(thrown, NAE);
                boolean range = desc.equals("([DII)D");
                int b = range ? (Integer) a[2] : 0, l = range ? (Integer) a[3] : v.length;
                String bad = rangeCheck(v, b, l, thrown);
                if (bad != null) return bad.isEmpty() ? null : bad;
                double m = l == 0 ? Double.NaN : mean(v, b, l);
                return either(javadoc(v, b, l, m, up, corrected), original(v, m, up, corrected, 0, v.length), result, thrown);
            }
            case "([D" + DIR + ")D": {
                if (v == null) return throwsExactly(thrown, NAE);
                if (a[2] == null) return Oracle.FREE;
                boolean u = a[2] == Direction.UPSIDE;
                double m = v.length == 0 ? Double.NaN : mean(v, 0, v.length);
                return either(javadoc(v, 0, v.length, m, u, corrected), original(v, m, u, corrected, 0, v.length), result, thrown);
            }
            case "([DD)D":
            case "([DD" + DIR + ")D": {
                boolean withDir = desc.length() > 6;
                if (withDir && a[3] == null) return Oracle.FREE;
                if (v == null) return Oracle.FREE;
                boolean u = withDir ? a[3] == Direction.UPSIDE : up;
                double m = (Double) a[2];
                return either(javadoc(v, 0, v.length, m, u, corrected), original(v, m, u, corrected, 0, v.length), result, thrown);
            }
            case "([DD" + DIR + "ZII)D": {
                if (v == null) return throwsExactly(thrown, NAE);
                double m = (Double) a[2];
                boolean c = (Boolean) a[4];
                int b = (Integer) a[5], l = (Integer) a[6];
                String bad = rangeCheck(v, b, l, thrown);
                if (bad != null) return bad.isEmpty() ? null : bad;
                if (a[3] == null) return Oracle.FREE;
                boolean u = a[3] == Direction.UPSIDE;
                return either(javadoc(v, b, l, m, u, c), original(v, m, u, c, b, l), result, thrown);
            }
            default:
                return "no statement for " + entry;
        }
    }

    /** null when the range is valid; FREE past Integer.MAX_VALUE; otherwise the check of the exception. */
    static String rangeCheck(double[] v, int b, int l, Throwable thrown) {
        if (b < 0 || l < 0) return orPass(throwsExactly(thrown, NOTPOS));
        if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
        if (b + l > v.length) return orPass(throwsExactly(thrown, TOOLARGE));
        return null;
    }

    /** A passing exception check must still end the check: "" stands for a pass (the caller
     *  turns it into null). */
    static String orPass(String s) {
        return s == null ? "" : s;
    }

    /** The Javadoc's semivariance of x[b .. b+l-1] against m. */
    static double javadoc(double[] x, int b, int l, double m, boolean up, boolean corrected) {
        if (l == 0) return Double.NaN;
        if (l == 1) return 0.0;
        double s = 0.0;
        for (int i = b; i < b + l; i++) {
            if (up ? x[i] > m : x[i] < m) {
                double d = x[i] - m;
                s += d * d;
            }
        }
        return corrected ? s / (l - 1.0) : s / l;
    }

    /** The original's six-argument evaluate, as it is written. */
    static double original(double[] x, double m, boolean up, boolean corrected, int start, int length) {
        if (x.length == 0) return Double.NaN;
        if (x.length == 1) return 0.0;
        double s = 0.0;
        for (int i = start; i < length; i++) {
            if ((x[i] > m) == up) {
                double d = x[i] - m;
                s += d * d;
            }
        }
        return corrected ? s / (length - 1.0) : s / length;
    }

    /** Mean's two-pass estimate of x[b .. b+l-1] (l > 0). */
    static double mean(double[] x, int b, int l) {
        double s = 0.0;
        for (int i = b; i < b + l; i++) s += x[i];
        double n = l, xbar = s / n, c = 0;
        for (int i = b; i < b + l; i++) c += x[i] - xbar;
        return xbar + (c / n);
    }

    static String either(double j, double o, Object result, Throwable thrown) {
        if (same(j, o)) return value(j, result, thrown);
        if (matches(j, result, thrown) || matches(o, result, thrown)) return Oracle.FREE;
        return "expected " + j + " (Javadoc) or " + o + " (original), got " + (thrown != null ? thrown : result);
    }

    static boolean matches(double w, Object result, Throwable thrown) {
        return thrown == null && result instanceof Double && same((Double) result, w);
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double) || !same((Double) result, w)) return "expected " + w + ", got " + result;
        // the statements compare doubles as Double.equals: which NaN (its bits) is left open
        return Double.isNaN(w) ? Oracle.FREE : null;
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
