package examples.math3.w123;

import architect.harness.Oracle;
import org.apache.commons.math3.analysis.interpolation.LinearInterpolator;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;
import org.apache.commons.math3.analysis.polynomials.PolynomialSplineFunction;

/**
 * Executable mirror of the root statements R608-R609 (wave W123, statements/*.lean):
 * LinearInterpolator and PolynomialSplineFunction, written out here independently of the
 * subject (slopes, W120's trimming and Horner's rule, the segment search both as the Javadoc
 * defines it and as Arrays.binarySearch orders signed zeros).
 *
 * Objects: "li" a LinearInterpolator; "s:K0,K1,...|C,C;C;..." a PolynomialSplineFunction from
 * raw double bits: the knots, then each segment's coefficients (segments separated by ';').
 * Left open: a null array for interpolate, the value at NaN or on a spline with a NaN knot, the bits of a NaN value, and
 * value(-0.0) below a first knot 0.0 (the original throws ArrayIndexOutOfBoundsException;
 * the Javadoc's value is allowed too).
 */
public final class SplineOracle implements Oracle {
    static final String DIM = "org.apache.commons.math3.exception.DimensionMismatchException";
    static final String TOOSMALL = "org.apache.commons.math3.exception.NumberIsTooSmallException";
    static final String NONMONO = "org.apache.commons.math3.exception.NonMonotonicSequenceException";
    static final String OUTRANGE = "org.apache.commons.math3.exception.OutOfRangeException";

    private double[][] before;
    private double[] ks;
    private double[][] pss;

    @Override
    public Object object(String name) {
        if (name.equals("li")) return new LinearInterpolator();
        if (!name.startsWith("s:")) return null;
        String[] p = name.substring(2).split("\\|", -1);
        String[] segs = p[1].split(";", -1);
        PolynomialFunction[] ps = new PolynomialFunction[segs.length];
        for (int i = 0; i < segs.length; i++) ps[i] = new PolynomialFunction(bits(segs[i]));
        return new PolynomialSplineFunction(bits(p[0]), ps);
    }

    static double[] bits(String s) {
        String[] p = s.split(",");
        double[] d = new double[p.length];
        for (int i = 0; i < p.length; i++) d[i] = Double.longBitsToDouble(Long.parseUnsignedLong(p[i], 16));
        return d;
    }

    static double[][] polys(PolynomialFunction[] ps) {
        double[][] r = new double[ps.length][];
        for (int i = 0; i < ps.length; i++) r[i] = ps[i].getCoefficients();
        return r;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof double[]) before[i] = ((double[]) a[i]).clone();
        ks = null;
        pss = null;
        if (a[0] instanceof PolynomialSplineFunction) {
            ks = ((PolynomialSplineFunction) a[0]).getKnots();
            pss = polys(((PolynomialSplineFunction) a[0]).getPolynomials());
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] != null && !same(before[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        if (ks != null) {
            PolynomialSplineFunction s = (PolynomialSplineFunction) a[0];
            if (!same(ks, s.getKnots()) || !sameAll(pss, polys(s.getPolynomials()))) return "receiver changed";
        }
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1);
        if (m.startsWith("interpolate(")) {
            if (a[1] == null || a[2] == null) return Oracle.FREE;
            double[] x = before[1], y = before[2];
            if (x.length != y.length) return exactly(DIM, thrown);
            if (x.length < 2) return exactly(TOOSMALL, thrown);
            for (int i = 1; i < x.length; i++) if (x[i] <= x[i - 1]) return exactly(NONMONO, thrown);
            if (thrown != null) return "threw " + thrown;
            double[][] w = new double[x.length - 1][];
            for (int i = 0; i < w.length; i++) w[i] = trim(new double[] {y[i], (y[i + 1] - y[i]) / (x[i + 1] - x[i])});
            return spline(x, w, result, a);
        }
        if (m.startsWith("value(")) {
            double v = (Double) a[1];
            if (Double.isNaN(v)) return Oracle.FREE;
            for (double k : ks) if (Double.isNaN(k)) return Oracle.FREE;   // no order for the search: open
            if (v < ks[0] || v > ks[ks.length - 1]) return exactly(OUTRANGE, thrown);
            int j = segJ(v), c = segC(v);
            if (c < 0) {
                // the original finds no segment (-0.0 below a first knot 0.0) and throws
                // ArrayIndexOutOfBoundsException; the Javadoc's value is allowed too
                if (thrown != null) return thrown.getClass() == ArrayIndexOutOfBoundsException.class ? Oracle.FREE : "threw " + thrown;
                if (!(result instanceof Double)) return "expected a double, got " + result;
                double w = horner(pss[j], v - ks[j]), r = (Double) result;
                if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
                return Double.valueOf(r).equals(w) ? Oracle.FREE : "expected " + w + ", got " + r;
            }
            if (thrown != null) return "threw " + thrown;
            if (!(result instanceof Double)) return "expected a double, got " + result;
            double r = (Double) result;
            double wj = horner(pss[j], v - ks[j]), wc = horner(pss[c], v - ks[c]);
            if (Double.isNaN(wj) && Double.isNaN(r)) return Oracle.FREE;
            boolean ok = Double.valueOf(r).equals(wj) || Double.valueOf(r).equals(wc);
            if (!ok) return "expected " + wj + (j == c ? "" : " or " + wc) + ", got " + r;
            return j == c ? null : Oracle.FREE;
        }
        if (thrown != null) return "threw " + thrown;
        if (m.startsWith("isValidPoint(")) {
            double v = (Double) a[1];
            boolean w = !(v < ks[0] || v > ks[ks.length - 1]);
            return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
        }
        if (m.startsWith("getN(")) return Integer.valueOf(pss.length).equals(result) ? null : "expected " + pss.length + ", got " + result;
        if (m.startsWith("getKnots(")) {
            if (!(result instanceof double[]) || result == a[0]) return "expected a new double[], got " + result;
            return same(ks, (double[]) result) ? null : "knots differ";
        }
        if (m.startsWith("getPolynomials(")) {
            if (!(result instanceof PolynomialFunction[])) return "expected a PolynomialFunction[], got " + result;
            return sameAll(pss, polys((PolynomialFunction[]) result)) ? null : "polynomials differ";
        }
        if (m.startsWith("polynomialSplineDerivative(") || m.startsWith("derivative(")) {
            double[][] w = new double[pss.length][];
            for (int i = 0; i < w.length; i++) w[i] = trim(deriv(pss[i]));
            return spline(ks, w, result, a);
        }
        return "unknown entry " + entry;
    }

    /** The Javadoc's segment: the largest j with k[j] <= v, at most n - 1. */
    int segJ(double v) {
        int j = 0;
        for (int i = 0; i < ks.length; i++) if (ks[i] <= v) j = i;
        return Math.min(j, ks.length - 2);
    }

    /** The segment in Double.compare's order (-0.0 before 0.0), at most n - 1; -1 if none. */
    int segC(double v) {
        int j = -1;
        for (int i = 0; i < ks.length; i++) if (Double.compare(ks[i], v) <= 0) j = i;
        return Math.min(j, ks.length - 2);
    }

    static String spline(double[] k, double[][] w, Object result, Object[] a) {
        if (!(result instanceof PolynomialSplineFunction)) return "expected a PolynomialSplineFunction, got " + result;
        for (Object x : a) if (x == result) return "result is not a new spline";
        PolynomialSplineFunction s = (PolynomialSplineFunction) result;
        if (!same(k, s.getKnots())) return "knots differ";
        return sameAll(w, polys(s.getPolynomials())) ? null : "polynomials differ";
    }

    static double[] trim(double[] c) {
        int n = c.length;
        while (n > 1 && c[n - 1] == 0) n--;
        return java.util.Arrays.copyOf(c, n);
    }

    static double[] deriv(double[] c) {
        if (c.length == 1) return new double[] {0.0};
        double[] r = new double[c.length - 1];
        for (int i = 1; i < c.length; i++) r[i - 1] = (double) i * c[i];
        return r;
    }

    static double horner(double[] c, double x) {
        double r = c[c.length - 1];
        for (int j = c.length - 2; j >= 0; j--) r = x * r + c[j];
        return r;
    }

    static String exactly(String cls, Throwable thrown) {
        if (thrown == null) return "expected " + cls + ", returned";
        return thrown.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + thrown;
    }

    static boolean sameAll(double[][] x, double[][] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!same(x[i], y[i])) return false;
        return true;
    }

    static boolean same(double[] x, double[] y) {
        if (x == null || y == null || x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!Double.valueOf(x[i]).equals(y[i])) return false;
        return true;
    }
}
