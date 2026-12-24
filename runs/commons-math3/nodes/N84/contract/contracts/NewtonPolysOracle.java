package examples.math3.w121;

import architect.harness.Oracle;

/**
 * Executable mirror of the contract of NewtonPolys (contracts/NewtonPolys.lean), the
 * arithmetic written out here (as in the roots' oracle of wave W121), independent of the
 * witness. Outside the precondition (not run): a null array, no centers, or a coefficient
 * array whose length is not the number of centers plus one. The arrays are left as they
 * were; array results are new; a NaN value is FREE (NaN bits).
 */
public final class NewtonPolysOracle implements Oracle {
    private double[] a0, c0;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (!(a[0] instanceof double[]) || !(a[1] instanceof double[])) return false;
        a0 = ((double[]) a[0]).clone();
        c0 = ((double[]) a[1]).clone();
        return c0.length >= 1 && a0.length == c0.length + 1;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!same(a0, (double[]) a[0]) || !same(c0, (double[]) a[1])) return "an argument changed";
        if (thrown != null) return "threw " + thrown;
        if (entry.contains(".nested(")) {
            if (!(result instanceof Double)) return "expected a double, got " + result;
            double w = nested(a0, c0, (Double) a[2]), r = (Double) result;
            if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
            return Double.valueOf(r).equals(w) ? null : "expected " + w + ", got " + r;
        }
        if (!(result instanceof double[])) return "expected a double[], got " + result;
        if (result == a[0] || result == a[1]) return "result is not a new array";
        double[] w = normal(a0, c0), r = (double[]) result;
        return same(w, r) ? null : "expected " + java.util.Arrays.toString(w) + ", got " + java.util.Arrays.toString(r);
    }

    static double nested(double[] a, double[] c, double z) {
        int n = c.length;
        double v = a[n];
        for (int i = n - 1; i >= 0; i--) v = a[i] + (z - c[i]) * v;
        return v;
    }

    static double[] normal(double[] a, double[] c) {
        int n = c.length;
        double[] k = new double[n + 1];
        k[0] = a[n];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = n - i; j > 0; j--) k[j] = k[j - 1] - c[i] * k[j];
            k[0] = a[i] - c[i] * k[0];
        }
        return k;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!Double.valueOf(x[i]).equals(y[i])) return false;
        return true;
    }
}
