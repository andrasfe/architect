package examples.math3.w27;

import architect.harness.Oracle;
import java.util.Arrays;

/**
 * Executable mirror of the root statement R132 (wave W27, statements/R132.lean):
 * StatUtils.mode on a whole array or a slice, the modes worked out here independently of the
 * subject (sorted copy, runs of equal bits), not through Frequency.
 *
 * NullArgumentException (exactly) for a null array; NotPositiveException (exactly) for a
 * negative begin, then a negative length; a slice past the end: some
 * MathIllegalArgumentException or ArrayIndexOutOfBoundsException, or an empty array for an
 * empty slice (FREE); otherwise a double[]
 * holding the values (NaN ignored, 0.0 and -0.0 apart) that occur most often, ascending,
 * pinned bit for bit, except where the slice holds zeros of both signs: then FREE for the
 * modes with the zeros apart (the original) or with the zeros counted as one value, reported
 * as 0.0 or as -0.0. The result is a new array. The array is left as it was. Left
 * open: a slice end beyond the int range, every message.
 */
public final class ModeOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";

    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (before != null && !same(before, (double[]) a[0])) return "the array changed";
        if (before == null) return exactly(X + "NullArgumentException", thrown, result);
        boolean whole = a.length == 1;
        int b = whole ? 0 : (Integer) a[1], l = whole ? before.length : (Integer) a[2];
        if (b < 0 || l < 0) return exactly(X + "NotPositiveException", thrown, result);
        if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
        if (b + l > before.length) {
            if (thrown == null) {
                // an empty slice past the end: the original's loop reads nothing and returns []
                if (l == 0 && result instanceof double[] && ((double[]) result).length == 0) return Oracle.FREE;
                return "expected an exception, got " + str(result);
            }
            if (thrown instanceof ArrayIndexOutOfBoundsException) return Oracle.FREE;
            return isA(X + "MathIllegalArgumentException", thrown) ? Oracle.FREE : "expected a MathIllegalArgumentException, got " + thrown;
        }
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof double[])) return "expected a double[], got " + result;
        double[] r = (double[]) result;
        if (r == a[0]) return "returned the input array";
        double[] sl = Arrays.copyOfRange(before, b, b + l);
        boolean pos = false, neg = false;
        for (double x : sl) {
            if (Double.doubleToRawLongBits(x) == 0L) pos = true;
            if (Double.doubleToRawLongBits(x) == Long.MIN_VALUE) neg = true;
        }
        if (pos && neg) {
            // the Javadoc does not say whether 0.0 and -0.0 are one value: zeros apart (the
            // original), or zeros counted together and reported with either sign
            double[] apart = modes(sl), plus = modes(zeros(sl, 0.0)), minus = modes(zeros(sl, -0.0));
            if (same(apart, r)) return Oracle.FREE;
            if (same(plus, r) || same(minus, r)) return Oracle.FREE;
            return "expected " + str(apart) + " (zeros apart), " + str(plus) + " or " + str(minus) + " (zeros together), got " + str(r);
        }
        double[] w = modes(sl);
        return same(w, r) ? null : "expected " + str(w) + ", got " + str(r);
    }

    /** sl with every zero replaced by z. */
    static double[] zeros(double[] sl, double z) {
        double[] out = sl.clone();
        for (int i = 0; i < out.length; i++) if (out[i] == 0) out[i] = z;
        return out;
    }

    static double[] modes(double[] sl) {
        int k = 0;
        double[] zs = new double[sl.length];
        for (double x : sl) if (!Double.isNaN(x)) zs[k++] = x;
        zs = Arrays.copyOf(zs, k);
        Arrays.sort(zs);
        int best = 0;
        for (int i = 0; i < k; ) {
            int j = i;
            while (j < k && Double.doubleToRawLongBits(zs[j]) == Double.doubleToRawLongBits(zs[i])) j++;
            best = Math.max(best, j - i);
            i = j;
        }
        double[] out = new double[k];
        int n = 0;
        for (int i = 0; i < k; ) {
            int j = i;
            while (j < k && Double.doubleToRawLongBits(zs[j]) == Double.doubleToRawLongBits(zs[i])) j++;
            if (j - i == best) out[n++] = zs[i];
            i = j;
        }
        return Arrays.copyOf(out, n);
    }

    static String str(Object r) {
        return r instanceof double[] ? Arrays.toString((double[]) r) : String.valueOf(r);
    }

    static boolean isA(String name, Throwable t) {
        try {
            return Class.forName(name, false, t.getClass().getClassLoader()).isInstance(t);
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    static String exactly(String name, Throwable thrown, Object result) {
        if (thrown == null) return "expected " + name + ", got " + str(result);
        return thrown.getClass().getName().equals(name) ? null : "expected " + name + ", got " + thrown;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
