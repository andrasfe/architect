package examples.math3.w123;

import architect.harness.Oracle;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;

/**
 * Executable mirror of the contract of Splines (contracts/Splines.lean), written out here
 * independently of the witness. Objects: "ps:C,C;C;..." an array of PolynomialFunctions from
 * raw double bits (one coefficient list per polynomial, separated by ';'). Outside the
 * precondition (not run): null arrays, empty knots, and for spline and at
 * knots and polynomials that do not fit (spline also needs strictly increasing knots). The
 * arrays, and the polynomials in them, are left as they were (also for a NaN point); a NaN value is FREE (NaN bits).
 */
public final class SplinesOracle implements Oracle {
    private double[] k0;
    private double[][] p0;

    @Override
    public Object object(String name) {
        if (!name.startsWith("ps:")) return null;
        String[] segs = name.substring(3).split(";", -1);
        PolynomialFunction[] ps = new PolynomialFunction[segs.length];
        for (int i = 0; i < segs.length; i++) {
            String[] p = segs[i].split(",");
            double[] c = new double[p.length];
            for (int j = 0; j < p.length; j++) c[j] = Double.longBitsToDouble(Long.parseUnsignedLong(p[j], 16));
            ps[i] = new PolynomialFunction(c);
        }
        return ps;
    }

    static double[][] polys(PolynomialFunction[] ps) {
        double[][] r = new double[ps.length][];
        for (int i = 0; i < ps.length; i++) r[i] = ps[i].getCoefficients();
        return r;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        k0 = null;
        p0 = null;
        if (entry.contains(".slope(") || entry.contains(".line(")) return true;
        if (!(a[0] instanceof double[])) return false;
        k0 = ((double[]) a[0]).clone();
        if (entry.contains(".firstUnordered(")) return true;
        if (k0.length == 0) return false;
        if (entry.contains(".inside(")) return true;
        if (!(a[1] instanceof PolynomialFunction[])) return false;
        p0 = polys((PolynomialFunction[]) a[1]);
        if (k0.length < 2 || p0.length + 1 != k0.length) return false;
        if (entry.contains(".spline(")) {
            for (int i = 1; i < k0.length; i++) if (k0[i] <= k0[i - 1]) return false;
            return true;
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (k0 != null && !same(k0, (double[]) a[0])) return "argument 0 changed";
        if (p0 != null) {
            double[][] now = polys((PolynomialFunction[]) a[1]);
            for (int i = 0; i < p0.length; i++) if (!same(p0[i], now[i])) return "argument 1 changed";
        }
        if (thrown != null) return "threw " + thrown;
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1);
        if (m.startsWith("slope(")) {
            double x0 = (Double) a[0], y0 = (Double) a[1], x1 = (Double) a[2], y1 = (Double) a[3];
            return dbl((y1 - y0) / (x1 - x0), result);
        }
        if (m.startsWith("line(")) {
            if (!(result instanceof PolynomialFunction)) return "expected a PolynomialFunction, got " + result;
            double[] w = trim(new double[] {(Double) a[0], (Double) a[1]});
            return same(w, ((PolynomialFunction) result).getCoefficients()) ? null : "coefficients differ";
        }
        if (m.startsWith("firstUnordered(")) {
            int w = -1;
            for (int i = 1; i < k0.length; i++) if (k0[i] <= k0[i - 1]) { w = i; break; }
            return Integer.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
        }
        if (m.startsWith("inside(")) {
            double v = (Double) a[1];
            boolean w = !(v < k0[0] || v > k0[k0.length - 1]);
            return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
        }
        if (m.startsWith("spline(")) {
            if (!(result instanceof PolynomialSplineFunction) || result == a[0] || result == a[1]) return "expected a new spline, got " + result;
            PolynomialSplineFunction s = (PolynomialSplineFunction) result;
            if (!same(k0, s.getKnots())) return "knots differ";
            double[][] r = polys(s.getPolynomials());
            for (int i = 0; i < p0.length; i++) if (!same(p0[i], r[i])) return "polynomials differ";
            return null;
        }
        if (m.startsWith("at(")) {
            double v = (Double) a[2];
            if (Double.isNaN(v)) return result instanceof Double ? Oracle.FREE : "expected a double, got " + result;
            int j = 0;
            for (int i = 0; i < k0.length; i++) if (k0[i] <= v) j = i;
            j = Math.min(j, k0.length - 2);
            return dbl(horner(p0[j], v - k0[j]), result);
        }
        return "unknown entry " + entry;
    }

    static String dbl(double w, Object result) {
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.valueOf(r).equals(w) ? null : "expected " + w + ", got " + r;
    }

    static double[] trim(double[] c) {
        int n = c.length;
        while (n > 1 && c[n - 1] == 0) n--;
        return java.util.Arrays.copyOf(c, n);
    }

    static double horner(double[] c, double x) {
        double r = c[c.length - 1];
        for (int j = c.length - 2; j >= 0; j--) r = x * r + c[j];
        return r;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!Double.valueOf(x[i]).equals(y[i])) return false;
        return true;
    }
}
