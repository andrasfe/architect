package examples.math3.w13;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.summary.Product;
import org.apache.commons.math3.stat.descriptive.summary.Sum;
import org.apache.commons.math3.stat.descriptive.summary.SumOfSquares;

/**
 * Executable mirror of the root statements R99-R102 (wave W13, statements/*.lean): the
 * evaluate methods of Sum, SumOfSquares and Product, bit for bit, on a whole array or a
 * range, and Sum's weighted forms. The folds are written out here (from 0, or 1 for the
 * product, left to right), independently of the subject.
 *
 * Range checks, in order: a null array gives NullArgumentException, a negative begin or
 * length NotPositiveException, a range past the end NumberIsTooLargeException. Sum of an
 * empty range is 0. Weighted, in order: a null array NullArgumentException, arrays of two
 * lengths DimensionMismatchException, then, on a valid nonempty range, a NaN, infinite or
 * negative weight in it, or no positive weight, MathIllegalArgumentException.
 *
 * An invalid weighted range throws MathIllegalArgumentException, NotPositiveException or
 * NumberIsTooLargeException where the original's scan of the weights (before its range check)
 * stays inside the array. SumOfSquares and Product of an empty whole array are 0 and 1.
 *
 * Left open (FREE): SumOfSquares and Product of an empty range in the range form (its Javadoc
 * says both NaN and 0 or 1); a weighted call on an invalid range whose scan of the weights
 * reads past the array (ArrayIndexOutOfBoundsException in the original) or on an empty range
 * (the range form's Javadoc says 0, the whole-array form's NaN; the original throws); the weighted
 * whole-array form with a null values array (NullPointerException in the original); an
 * unweighted range end past Integer.MAX_VALUE; the receiver's state after the call; every exception message.
 * Arrays are left as they were.
 *
 * Objects: "sum:" a Sum, "sumsq:" a SumOfSquares, "prod:" a Product.
 */
public final class SumOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException", DIM = X + "DimensionMismatchException",
        MIAE = X + "MathIllegalArgumentException";

    private double[][] arrays;

    @Override
    public Object object(String name) {
        if (name.equals("sum:")) return new Sum();
        if (name.equals("sumsq:")) return new SumOfSquares();
        if (name.equals("prod:")) return new Product();
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        arrays = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof double[]) arrays[i] = ((double[]) a[i]).clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (arrays[i] != null && !sameAll(arrays[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        String desc = entry.substring(entry.indexOf('('));
        double[] v = arrays[1], w = null;
        boolean weighted = desc.startsWith("([D[D");
        boolean whole = !desc.contains("II)");
        int k = weighted ? 3 : 2;
        if (weighted) w = arrays[2];
        if (whole && weighted && a[1] == null) return Oracle.FREE;
        int b = whole ? 0 : (Integer) a[k];
        int l = whole ? (v == null ? 0 : v.length) : (Integer) a[k + 1];

        if (!weighted) {
            if (v == null) return throwsExactly(thrown, NAE);
            if (b < 0 || l < 0) return throwsExactly(thrown, NOTPOS);
            if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
            if (b + l > v.length) return throwsExactly(thrown, TOOLARGE);
            if (a[0] instanceof Sum) {
                double s = 0.0;
                for (int i = b; i < b + l; i++) s += v[i];
                return value(s, result, thrown);
            }
            if (l == 0 && !whole) return Oracle.FREE;
            if (a[0] instanceof SumOfSquares) {
                double s = 0.0;
                for (int i = b; i < b + l; i++) s += v[i] * v[i];
                return value(s, result, thrown);
            }
            if (a[0] instanceof Product) {
                double p = 1.0;
                for (int i = b; i < b + l; i++) p *= v[i];
                return value(p, result, thrown);
            }
            return "no statement for " + entry;
        }
        if (v == null || w == null) return throwsExactly(thrown, NAE);
        if (v.length != w.length) return throwsExactly(thrown, DIM);
        if (b < 0 || l < 0 || (long) b + l > v.length) {
            // the original scans the weights first, over i < b + l as an int sum
            int end = b + l;
            for (int i = b; i < end; i++) {
                if (i < 0 || i >= w.length) return Oracle.FREE;     // ArrayIndexOutOfBoundsException
                if (Double.isNaN(w[i]) || Double.isInfinite(w[i]) || w[i] < 0) break;
            }
            return throwsMIAE(thrown);
        }
        if (l == 0) return Oracle.FREE;
        boolean positive = false;
        for (int i = b; i < b + l; i++) {
            if (Double.isNaN(w[i]) || Double.isInfinite(w[i]) || w[i] < 0) return throwsExactly(thrown, MIAE);
            if (w[i] > 0) positive = true;
        }
        if (!positive) return throwsExactly(thrown, MIAE);
        double s = 0.0;
        for (int i = b; i < b + l; i++) s += v[i] * w[i];
        return value(s, result, thrown);
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(w)
            ? null : "expected " + w + ", got " + result;
    }

    /** MathIllegalArgumentException itself or the range's NotPositiveException or
     *  NumberIsTooLargeException: FREE, since which of them is left open (so the case is not
     *  compared with the original), otherwise a reason. */
    static String throwsMIAE(Throwable t) {
        String n = t == null ? null : t.getClass().getName();
        return MIAE.equals(n) || NOTPOS.equals(n) || TOOLARGE.equals(n) ? Oracle.FREE
            : "expected a MathIllegalArgumentException, got " + (t == null ? "a result" : t.toString());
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
