package examples.math3.w122;

import architect.harness.Oracle;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;

/**
 * Executable mirror of the contract of Brackets (contracts/Brackets.lean), written out here
 * independently of the witness. Functions are PolynomialFunctions ("p:H0,H1,..." from raw
 * double bits); their values are computed here by Horner's rule. Outside the precondition
 * (not run): a null function. A NaN value is FREE (NaN bits).
 */
public final class BracketsOracle implements Oracle {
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
        coefs = null;
        if (entry.contains(".at(") || entry.contains(".bracketing(")) {
            if (!(a[0] instanceof PolynomialFunction)) return false;
            coefs = ((PolynomialFunction) a[0]).getCoefficients();
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (coefs != null && !same(coefs, ((PolynomialFunction) a[0]).getCoefficients())) return "function changed";
        if (thrown != null) return "threw " + thrown;
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1);
        if (m.startsWith("midpoint(")) return dbl(((Double) a[0] + (Double) a[1]) * 0.5, result);
        if (m.startsWith("sequence(")) return bool((Double) a[0] < (Double) a[1] && (Double) a[1] < (Double) a[2], result);
        if (m.startsWith("ordered(")) return bool(!((Double) a[0] >= (Double) a[1]), result);
        if (m.startsWith("at(")) return dbl(horner(coefs, (Double) a[1]), result);
        if (m.startsWith("bracketing(")) {
            double flo = horner(coefs, (Double) a[1]), fhi = horner(coefs, (Double) a[2]);
            return bool((flo >= 0 && fhi <= 0) || (flo <= 0 && fhi >= 0), result);
        }
        return "unknown entry " + entry;
    }

    static String dbl(double w, Object result) {
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.valueOf(r).equals(w) ? null : "expected " + w + ", got " + r;
    }

    static String bool(boolean w, Object result) {
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!Double.valueOf(x[i]).equals(y[i])) return false;
        return true;
    }

    static double horner(double[] c, double x) {
        double r = c[c.length - 1];
        for (int j = c.length - 2; j >= 0; j--) r = x * r + c[j];
        return r;
    }
}
