package examples.math3.w29;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statement R134 (wave W29, statements/R134.lean):
 * MathArrays.verifyValues without and with weights, written out here independently of the
 * subject.
 *
 * Without weights: NullArgumentException, then NotPositiveException for a negative begin, then
 * a negative length, then NumberIsTooLargeException for a slice past the end (each exactly);
 * otherwise true, false for an empty slice unless allowEmpty. With weights:
 * NullArgumentException when either array is null, DimensionMismatchException for two lengths
 * (exactly); for a nonempty slice inside the arrays, MathIllegalArgumentException (exactly)
 * when a weight of the slice is NaN, infinite or negative or none is positive, else true.
 * FREE: a slice end beyond the int range; with weights, a slice outside the arrays (some
 * MathIllegalArgumentException or ArrayIndexOutOfBoundsException) and an empty slice
 * (MathIllegalArgumentException exactly, or false unless allowEmpty, or true). The arrays are
 * left as they were.
 */
public final class VerifyOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";

    private double[] x0, w0;

    @Override
    public boolean admits(String entry, Object[] a) {
        x0 = a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        w0 = a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (x0 != null && !same(x0, (double[]) a[0])) return "argument 0 changed";
        if (w0 != null && !same(w0, (double[]) a[1])) return "argument 1 changed";
        boolean weighted = a.length >= 4 && (a[1] == null || a[1] instanceof double[]);
        int k = weighted ? 2 : 1;
        int b = (Integer) a[k], l = (Integer) a[k + 1];
        boolean allowEmpty = a.length > k + 2 && (Boolean) a[k + 2];
        if (!weighted) {
            if (x0 == null) return exactly(X + "NullArgumentException", thrown, result);
            if (b < 0 || l < 0) return exactly(X + "NotPositiveException", thrown, result);
            if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
            if (b + l > x0.length) return exactly(X + "NumberIsTooLargeException", thrown, result);
            return bool(l != 0 || allowEmpty, thrown, result);
        }
        if (x0 == null || w0 == null) return exactly(X + "NullArgumentException", thrown, result);
        if (x0.length != w0.length) return exactly(X + "DimensionMismatchException", thrown, result);
        if (b < 0 || l < 0 || (long) b + l > x0.length) {
            if (thrown == null) return "expected an exception, got " + result;
            if (thrown instanceof ArrayIndexOutOfBoundsException) return Oracle.FREE;
            return isA(X + "MathIllegalArgumentException", thrown) ? Oracle.FREE : "expected a MathIllegalArgumentException, got " + thrown;
        }
        if (l == 0) {
            if (thrown != null) return thrown.getClass().getName().equals(X + "MathIllegalArgumentException") ? Oracle.FREE : "threw " + thrown;
            return result instanceof Boolean ? Oracle.FREE : "expected a boolean, got " + result;
        }
        boolean bad = false, positive = false;
        for (int i = b; i < b + l; i++) {
            double w = w0[i];
            if (Double.isNaN(w) || Double.isInfinite(w) || w < 0) bad = true;
            if (w > 0) positive = true;
        }
        if (bad || !positive) return exactly(X + "MathIllegalArgumentException", thrown, result);
        return bool(true, thrown, result);
    }

    static String bool(boolean want, Throwable thrown, Object result) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Boolean)) return "expected a boolean, got " + result;
        return (Boolean) result == want ? null : "expected " + want + ", got " + result;
    }

    static boolean isA(String name, Throwable t) {
        try {
            return Class.forName(name, false, t.getClass().getClassLoader()).isInstance(t);
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    static String exactly(String name, Throwable thrown, Object result) {
        if (thrown == null) return "expected " + name + ", got " + result;
        return thrown.getClass().getName().equals(name) ? null : "expected " + name + ", got " + thrown;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
