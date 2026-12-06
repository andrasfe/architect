package examples.math3.w26;

import architect.harness.Oracle;
import java.util.Arrays;

/**
 * Executable mirror of the root statement R131 (wave W26, statements/R131.lean):
 * StatUtils.percentile on a whole array or a slice, as Percentile with its defaults computes
 * it (W23's R127), the estimate written out here independently of the subject.
 *
 * Some MathIllegalArgumentException (FREE among its subclasses) for a null array, a bad slice
 * or p outside (0, 100]; NaN for an empty slice (FREE: NaN bits); the element for a slice of
 * one; otherwise the class Javadoc's LEGACY estimate on the slice sorted as Double.compareTo,
 * with NaN kept (the Javadoc's example) or removed (the original's default), FREE when the two
 * differ and the result is one of them; a zero result of either sign is FREE. The array is
 * left as it was. Left open: a slice end beyond the int range, p NaN, every message.
 */
public final class StatPctOracle implements Oracle {
    static final String MIAE = "org.apache.commons.math3.exception.MathIllegalArgumentException";

    private double[] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (before != null && !same(before, (double[]) a[0])) return "the array changed";
        double[] xs = before;
        boolean whole = entry.endsWith("percentile([DD)D");
        int b, l;
        double p;
        if (whole) { b = 0; l = xs == null ? 0 : xs.length; p = (Double) a[1]; }
        else { b = (Integer) a[1]; l = (Integer) a[2]; p = (Double) a[3]; }
        if (xs == null) return miae(thrown, result);
        if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
        if (b < 0 || l < 0 || b + l > xs.length) return miae(thrown, result);
        if (Double.isNaN(p)) return Oracle.FREE;
        if (!(p > 0 && p <= 100)) return miae(thrown, result);
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double v = (Double) result;
        if (l == 0) return Double.isNaN(v) ? Oracle.FREE : "expected NaN, got " + v;
        if (l == 1) return Double.valueOf(v).equals(xs[b]) ? (Double.isNaN(v) ? Oracle.FREE : null) : "expected " + xs[b] + ", got " + v;
        double[] sl = Arrays.copyOfRange(xs, b, b + l);
        double kept = legacy(p, sorted(sl));
        int k = 0;
        for (double x : sl) if (!Double.isNaN(x)) k++;
        double[] ys = new double[k];
        k = 0;
        for (double x : sl) if (!Double.isNaN(x)) ys[k++] = x;
        double removed = ys.length == 0 ? Double.NaN : legacy(p, sorted(ys));
        boolean zero = removed == 0 && v == 0;
        boolean okKept = Double.valueOf(v).equals(kept), okRemoved = Double.valueOf(v).equals(removed) || zero;
        if (!okKept && !okRemoved) return "expected " + removed + " (NaN removed) or " + kept + " (NaN kept), got " + v;
        boolean pinned = Double.valueOf(kept).equals(removed) && !Double.isNaN(kept) && !(kept == 0);
        return pinned ? null : Oracle.FREE;
    }

    static String miae(Throwable thrown, Object result) {
        if (thrown == null) return "expected a " + MIAE + ", got " + result;
        try {
            Class<?> c = Class.forName(MIAE, false, thrown.getClass().getClassLoader());
            return c.isInstance(thrown) ? Oracle.FREE : "expected a " + MIAE + ", got " + thrown;
        } catch (ClassNotFoundException e) {
            return "expected a " + MIAE + ", got " + thrown;
        }
    }

    /** Sorted as Double.compareTo: -0.0 before 0.0, NaN last. */
    static double[] sorted(double[] x) {
        Double[] boxed = new Double[x.length];
        for (int i = 0; i < x.length; i++) boxed[i] = x[i];
        Arrays.sort(boxed, (u, w) -> u.compareTo(w));
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) out[i] = boxed[i];
        return out;
    }

    /** The class Javadoc's LEGACY estimate on the sorted s, in IEEE double. */
    static double legacy(double p, double[] s) {
        int n = s.length;
        double q = p / 100d;
        double pos = Double.compare(q, 0d) == 0 ? 0 : Double.compare(q, 1d) == 0 ? n : q * (n + 1);
        double fpos = Math.floor(pos);
        int intPos = (int) fpos;
        double dif = pos - fpos;
        if (pos < 1) return s[0];
        if (pos >= n) return s[n - 1];
        double lower = s[intPos - 1], upper = s[intPos];
        return lower + dif * (upper - lower);
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
