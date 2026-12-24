package examples.math3.w121;

import architect.harness.Oracle;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunctionNewtonForm;

/**
 * Executable mirror of the root statements R604-R605 (wave W121, statements/*.lean):
 * PolynomialFunctionNewtonForm, the arithmetic written out here independently of the subject
 * (nested multiplication from a[n]; the ordinary coefficients by the original's O(n^2)
 * update).
 *
 * Objects: "n:A0,A1,...|C0,..." a PolynomialFunctionNewtonForm built from those raw double
 * bits (coefficients, then centers); "m:..." the same, with getCoefficients already called
 * once (so a later call returns the cached coefficients). Left open: the bits of a NaN value.
 */
public final class NewtonOracle implements Oracle {
    static final String NAE = "org.apache.commons.math3.exception.NullArgumentException";
    static final String NODATA = "org.apache.commons.math3.exception.NoDataException";
    static final String DIM = "org.apache.commons.math3.exception.DimensionMismatchException";

    private double[][] before;
    private double[] ra, rc;

    @Override
    public Object object(String name) {
        if (!name.startsWith("n:") && !name.startsWith("m:")) return null;
        String[] p = name.substring(2).split("\\|", -1);
        PolynomialFunctionNewtonForm f = new PolynomialFunctionNewtonForm(bits(p[0]), bits(p[1]));
        // "m:" asks for the ordinary coefficients once, so the call under test takes the cached path
        if (name.startsWith("m:")) f.getCoefficients();
        return f;
    }

    static double[] bits(String s) {
        if (s.isEmpty()) return new double[0];
        String[] p = s.split(",");
        double[] d = new double[p.length];
        for (int i = 0; i < p.length; i++) d[i] = Double.longBitsToDouble(Long.parseUnsignedLong(p[i], 16));
        return d;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof double[]) before[i] = ((double[]) a[i]).clone();
        ra = rc = null;
        if (a.length > 0 && a[0] instanceof PolynomialFunctionNewtonForm) {
            ra = ((PolynomialFunctionNewtonForm) a[0]).getNewtonCoefficients();
            rc = ((PolynomialFunctionNewtonForm) a[0]).getCenters();
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] != null && !same(before[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        if (ra != null) {
            PolynomialFunctionNewtonForm r = (PolynomialFunctionNewtonForm) a[0];
            if (!same(ra, r.getNewtonCoefficients()) || !same(rc, r.getCenters())) return "receiver changed";
        }
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1);
        if (m.startsWith("evaluate(") || m.startsWith("verifyInputArray(")) {
            String e = checks(a[0], a[1], thrown);
            if (e != GO) return e;
            if (thrown != null) return "threw " + thrown;
            if (m.startsWith("verifyInputArray(")) return null;
            return val(nested(before[0], before[1], (Double) a[2]), result);
        }
        if (thrown != null) return "threw " + thrown;
        if (m.startsWith("value(")) return val(nested(ra, rc, (Double) a[1]), result);
        if (m.startsWith("degree(")) return Integer.valueOf(rc.length).equals(result) ? null : "expected " + rc.length + ", got " + result;
        if (m.startsWith("getNewtonCoefficients(")) return arr(ra, result, a);
        if (m.startsWith("getCenters(")) return arr(rc, result, a);
        if (m.startsWith("getCoefficients(")) return arr(normal(ra, rc), result, a);
        return "unknown entry " + entry;
    }

    static final String GO = new String("go on");

    /** verifyInputArray's checks in the original's order; GO when they pass. */
    static String checks(Object va, Object vc, Throwable thrown) {
        if (va == null || vc == null) return exactly(NAE, thrown);
        double[] x = (double[]) va, y = (double[]) vc;
        if (x.length == 0 || y.length == 0) return exactly(NODATA, thrown);
        if (x.length != y.length + 1) return exactly(DIM, thrown);
        return GO;
    }

    static String exactly(String cls, Throwable thrown) {
        if (thrown == null) return "expected " + cls + ", returned";
        return thrown.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + thrown;
    }

    static String val(double w, Object result) {
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.valueOf(r).equals(w) ? null : "expected " + w + ", got " + r;
    }

    static String arr(double[] w, Object result, Object[] a) {
        if (!(result instanceof double[])) return "expected a double[], got " + result;
        for (Object x : a) if (x == result) return "result is not a new array";
        double[] r = (double[]) result;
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
        if (x == null || y == null || x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!Double.valueOf(x[i]).equals(y[i])) return false;
        return true;
    }
}
