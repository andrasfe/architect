package examples.math3.w122;

import architect.harness.Oracle;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;

/**
 * Executable mirror of the root statements R606-R607 (wave W122, statements/*.lean): the
 * interval and bracketing checks of UnivariateSolverUtils, written out here independently of
 * the subject. A function argument is a PolynomialFunction ("p:H0,H1,..." from raw double
 * bits, as in wave W120); its values are computed here by Horner's rule from its
 * coefficients (R600). Left open: the bits of a NaN midpoint.
 */
public final class BracketOracle implements Oracle {
    static final String NAE = "org.apache.commons.math3.exception.NullArgumentException";
    static final String TOOLARGE = "org.apache.commons.math3.exception.NumberIsTooLargeException";
    static final String NOBRACKET = "org.apache.commons.math3.exception.NoBracketingException";

    private double[] coefs;

    @Override
    public Object object(String name) {
        if (!name.startsWith("p:")) return null;
        String[] p = name.substring(2).split(",");
        double[] c = new double[p.length];
        for (int i = 0; i < p.length; i++) c[i] = Double.longBitsToDouble(Long.parseUnsignedLong(p[i], 16));
        return new PolynomialFunction(c);
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        coefs = a.length > 0 && a[0] instanceof PolynomialFunction ? ((PolynomialFunction) a[0]).getCoefficients() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (coefs != null && !same(coefs, ((PolynomialFunction) a[0]).getCoefficients())) return "function changed";
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1);
        if (m.startsWith("midpoint(")) {
            if (thrown != null) return "threw " + thrown;
            double w = ((Double) a[0] + (Double) a[1]) * 0.5, r = (Double) result;
            if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
            return Double.valueOf(r).equals(w) ? null : "expected " + w + ", got " + r;
        }
        if (m.startsWith("isSequence(")) {
            if (thrown != null) return "threw " + thrown;
            double s = (Double) a[0], md = (Double) a[1], e = (Double) a[2];
            return bool(s < md && md < e, result);
        }
        if (m.startsWith("verifyInterval(")) return interval((Double) a[0], (Double) a[1], thrown);
        if (m.startsWith("verifySequence(")) {
            double l = (Double) a[0], i = (Double) a[1], u = (Double) a[2];
            if (l >= i) return exactly(TOOLARGE, thrown);
            return interval(i, u, thrown);
        }
        double lo = (Double) a[1], hi = (Double) a[2];
        if (a[0] == null) return exactly(NAE, thrown);
        boolean b = brackets(horner(coefs, lo), horner(coefs, hi));
        if (m.startsWith("isBracketing(")) {
            if (thrown != null) return "threw " + thrown;
            return bool(b, result);
        }
        if (m.startsWith("verifyBracketing(")) {
            if (lo >= hi) return exactly(TOOLARGE, thrown);
            if (!b) return exactly(NOBRACKET, thrown);
            return thrown == null ? null : "threw " + thrown;
        }
        return "unknown entry " + entry;
    }

    static boolean brackets(double flo, double fhi) {
        return (flo >= 0 && fhi <= 0) || (flo <= 0 && fhi >= 0);
    }

    static String interval(double l, double u, Throwable thrown) {
        if (l >= u) return exactly(TOOLARGE, thrown);
        return thrown == null ? null : "threw " + thrown;
    }

    static String bool(boolean w, Object result) {
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static String exactly(String cls, Throwable thrown) {
        if (thrown == null) return "expected " + cls + ", returned";
        return thrown.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + thrown;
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
