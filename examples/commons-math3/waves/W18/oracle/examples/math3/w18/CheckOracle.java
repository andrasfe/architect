package examples.math3.w18;

import architect.harness.Oracle;
import org.apache.commons.math3.util.MathArrays.OrderDirection;

/**
 * Executable mirror of the root statements R110-R113 (wave W18, statements/*.lean): the
 * argument checks of MathArrays, computed here independently of the subject.
 *
 * R110, checkOrder / isMonotonic on a nonempty array and a direction: unsorted when an entry
 * before the first NaN breaks the order after the one before it (increasing: entry <=
 * previous when strict, entry < previous when not; decreasing: >= and >), which gives
 * NonMonotonicSequenceException when the check aborts (the void forms always do), false
 * otherwise; sorted, on an array without NaN, gives true (or nothing). R111, checkPositive: NotStrictlyPositiveException when an entry is <= 0;
 * where an entry is NaN and none is <= 0, nothing or NotStrictlyPositiveException;
 * otherwise nothing. checkNotNaN: NotANumberException when an entry is NaN. R112,
 * checkNonNegative on long[] and long[][]: NotPositiveException when an entry is negative;
 * checkRectangular: NullArgumentException for null, DimensionMismatchException when a row's
 * length differs from the first's. R113, checkEqualLength on int[] (abort or not) and the
 * void form on double[]: DimensionMismatchException (or false) for two lengths.
 *
 * Left open (FREE): an empty or null array in the order checks, an array there whose only
 * breaks involve or follow a NaN, a null direction; a null array in the other checks except checkRectangular; a null row;
 * which of the two outcomes checkPositive gives on a NaN; every exception message. Arrays
 * are left as they were.
 *
 * Objects: "inc" and "dec", the two OrderDirections.
 */
public final class CheckOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NMSE = X + "NonMonotonicSequenceException", NSPE = X + "NotStrictlyPositiveException",
        NANX = X + "NotANumberException", NOTPOS = X + "NotPositiveException",
        NAE = X + "NullArgumentException", DIM = X + "DimensionMismatchException";

    private Object[] before;

    @Override
    public Object object(String name) {
        if (name.equals("inc")) return OrderDirection.INCREASING;
        if (name.equals("dec")) return OrderDirection.DECREASING;
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new Object[a.length];
        for (int i = 0; i < a.length; i++) before[i] = deepCopy(a[i]);
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (!java.util.Objects.deepEquals(rawBits(before[i]), rawBits(a[i]))) return "argument " + i + " changed";
        }
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1, entry.indexOf('('));
        String desc = entry.substring(entry.indexOf('('));
        switch (m) {
            case "checkOrder":
            case "isMonotonic": {
                double[] v = (double[]) a[0];
                boolean inc = true, strict = true, abort = true;
                if (a.length > 1) {
                    if (a[1] == null) return Oracle.FREE;
                    inc = a[1] == OrderDirection.INCREASING;
                    strict = (Boolean) a[2];
                    abort = m.equals("checkOrder") && (a.length < 4 || (Boolean) a[3]);
                }
                if (v == null || v.length == 0) return Oracle.FREE;
                int k = 0;                       // the first NaN, or the length
                while (k < v.length && !Double.isNaN(v[k])) k++;
                boolean sorted = true;
                for (int i = 1; i < k && sorted; i++) {
                    double p = v[i - 1], x = v[i];
                    sorted = !(inc ? (strict ? x <= p : x < p) : (strict ? x >= p : x > p));
                }
                if (!sorted) return abort ? exactly(thrown, NMSE) : bool(false, result, thrown);
                if (k < v.length) return Oracle.FREE;
                return desc.endsWith(")Z") ? bool(true, result, thrown) : none(result, thrown);
            }
            case "checkPositive": {
                double[] v = (double[]) a[0];
                if (v == null) return Oracle.FREE;
                boolean nonPos = false, nan = false;
                for (double x : v) { nonPos |= x <= 0; nan |= Double.isNaN(x); }
                if (nonPos) return exactly(thrown, NSPE);
                if (!nan) return none(result, thrown);
                return none(result, thrown) == null || exactly(thrown, NSPE) == null ? Oracle.FREE
                    : "expected nothing or " + NSPE + ", got " + (thrown == null ? result : thrown);
            }
            case "checkNotNaN": {
                double[] v = (double[]) a[0];
                if (v == null) return Oracle.FREE;
                for (double x : v) if (Double.isNaN(x)) return exactly(thrown, NANX);
                return none(result, thrown);
            }
            case "checkNonNegative": {
                if (a[0] == null) return Oracle.FREE;
                long[][] rows = a[0] instanceof long[][] ? (long[][]) a[0] : new long[][] {(long[]) a[0]};
                for (long[] r : rows) if (r == null) return Oracle.FREE;
                for (long[] r : rows) for (long x : r) if (x < 0) return exactly(thrown, NOTPOS);
                return none(result, thrown);
            }
            case "checkRectangular": {
                long[][] rows = (long[][]) a[0];
                if (rows == null) return exactly(thrown, NAE);
                for (long[] r : rows) if (r == null) return Oracle.FREE;
                for (long[] r : rows) if (r.length != rows[0].length) return exactly(thrown, DIM);
                return none(result, thrown);
            }
            case "checkEqualLength": {
                if (a[0] == null || a[1] == null) return Oracle.FREE;
                boolean same = java.lang.reflect.Array.getLength(a[0]) == java.lang.reflect.Array.getLength(a[1]);
                boolean abort = a.length < 3 || (Boolean) a[2];
                if (same) return desc.endsWith(")Z") ? bool(true, result, thrown) : none(result, thrown);
                return abort ? exactly(thrown, DIM) : bool(false, result, thrown);
            }
            default:
                return "no rule for " + entry;
        }
    }

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static String none(Object result, Throwable thrown) {
        return thrown == null ? null : "threw " + thrown + ", expected nothing";
    }

    static String exactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static Object deepCopy(Object o) {
        if (o instanceof double[]) return ((double[]) o).clone();
        if (o instanceof int[]) return ((int[]) o).clone();
        if (o instanceof long[]) return ((long[]) o).clone();
        if (o instanceof long[][]) {
            long[][] x = ((long[][]) o).clone();
            for (int i = 0; i < x.length; i++) if (x[i] != null) x[i] = x[i].clone();
            return x;
        }
        return o;
    }

    /** Doubles by their raw bits, so a changed NaN or signed zero counts as a change. */
    static Object rawBits(Object o) {
        if (o instanceof double[]) {
            double[] d = (double[]) o;
            long[] b = new long[d.length];
            for (int i = 0; i < d.length; i++) b[i] = Double.doubleToRawLongBits(d[i]);
            return b;
        }
        return o;
    }
}
