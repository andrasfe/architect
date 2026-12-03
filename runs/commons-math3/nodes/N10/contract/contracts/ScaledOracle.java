package examples.math3.w4;

import architect.harness.Oracle;

/** Executable mirror of N10's contract (contracts/Scaled.lean), formulas evaluated here. */
public final class ScaledOracle implements Oracle {
    static final String S = "org.apache.commons.math3.complex.Scaled.";

    @Override
    public boolean admits(String entry, Object[] a) {
        for (Object x : a) if (Double.isNaN((Double) x)) return false;
        if (entry.startsWith(S + "quotient")) return !((Double) a[2] == 0.0 && (Double) a[3] == 0.0);
        for (Object x : a) if (Double.isInfinite((Double) x)) return false;
        if (entry.startsWith(S + "inverse")) return !((Double) a[0] == 0.0 && (Double) a[1] == 0.0);
        return true;
    }

    @Override
    public String check(String entry, Object[] x, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        double a = (Double) x[0], b = (Double) x[1];
        if (entry.startsWith(S + "modulus")) {
            double want;
            if (Math.abs(a) < Math.abs(b)) {
                if (b == 0.0) want = Math.abs(a);
                else { double q = a / b; want = Math.abs(b) * Math.sqrt(1 + q * q); }
            } else if (a == 0.0) want = Math.abs(b);
            else { double q = b / a; want = Math.abs(a) * Math.sqrt(1 + q * q); }
            return result instanceof Double && same((Double) result, want) ? null : "expected " + want + ", got " + result;
        }
        double[] w;
        if (entry.startsWith(S + "inverse")) {
            if (Math.abs(a) < Math.abs(b)) { double q = a / b, s = 1. / (a * q + b); w = new double[] {s * q, -s}; }
            else { double q = b / a, s = 1. / (b * q + a); w = new double[] {s, -s * q}; }
        } else {
            double c = (Double) x[2], d = (Double) x[3];
            if (Math.abs(c) < Math.abs(d)) { double q = c / d, den = c * q + d; w = new double[] {(a * q + b) / den, (b * q - a) / den}; }
            else { double q = d / c, den = d * q + c; w = new double[] {(b * q + a) / den, (b - a * q) / den}; }
        }
        if (!(result instanceof double[]) || ((double[]) result).length != 2) return "must return a double[2]";
        double[] r = (double[]) result;
        return same(r[0], w[0]) && same(r[1], w[1]) ? null : "expected {" + w[0] + ", " + w[1] + "}, got {" + r[0] + ", " + r[1] + "}";
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }
}
