package examples.math3.w4;

import architect.harness.Oracle;
import org.apache.commons.math3.complex.Complex;

/**
 * Executable mirror of the root statements R31-R38 (wave W4, statements/*.lean): Complex
 * arithmetic in IEEE double, bit for bit. Each statement gives the special-value rules of
 * the Javadoc (NaN, infinities, zero divisors) and, for finite operands, the formula the
 * Javadoc names, evaluated here in Java double arithmetic, independently of the subject.
 * Complex values are read only through getReal() and getImaginary(); parts are compared as
 * Double.equals does (every NaN alike, -0.0 not 0.0).
 *
 * Objects "c:RE,IM" are made with the two-double constructor.
 */
public final class ComplexOracle implements Oracle {
    static final String P = "org.apache.commons.math3.complex.Complex.";
    static final String NAE = "org.apache.commons.math3.exception.NullArgumentException";
    static final double NAN = Double.NaN, INF = Double.POSITIVE_INFINITY;

    private double[][] before;

    @Override
    public Object object(String name) {
        if (!name.startsWith("c:")) return null;
        String[] p = name.substring(2).split(",");
        return new Complex(Double.parseDouble(p[0]), Double.parseDouble(p[1]));
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof Complex) before[i] = parts((Complex) a[i]);
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] == null) continue;
            double[] now = parts((Complex) a[i]);
            if (!same(now[0], before[i][0]) || !same(now[1], before[i][1])) return "argument " + i + " changed";
        }
        for (Object x : a) if (x != null && result == x) return "returned an argument (identity is observed)";
        String m = entry.substring(P.length());
        String op = m.substring(0, m.indexOf('('));
        double[] u = before[0];
        double a0 = u[0], b0 = u[1];
        boolean nan = Double.isNaN(a0) || Double.isNaN(b0);
        boolean inf = !nan && (Double.isInfinite(a0) || Double.isInfinite(b0));
        if (m.equals("abs()D")) {
            if (thrown != null) return "threw " + thrown;
            double want;
            if (nan) want = NAN;
            else if (inf) want = INF;
            else if (Math.abs(a0) < Math.abs(b0)) {
                if (b0 == 0.0) want = Math.abs(a0);
                else { double q = a0 / b0; want = Math.abs(b0) * Math.sqrt(1 + q * q); }
            } else {
                if (a0 == 0.0) want = Math.abs(b0);
                else { double q = b0 / a0; want = Math.abs(a0) * Math.sqrt(1 + q * q); }
            }
            return result instanceof Double && same((Double) result, want) ? null : "expected " + want + ", got " + result;
        }
        if (op.equals("isNaN")) return Boolean.valueOf(nan).equals(result) ? null : "expected " + nan;
        if (op.equals("isInfinite")) return Boolean.valueOf(inf).equals(result) ? null : "expected " + inf;
        if (op.equals("equals")) {
            if (thrown != null) return "threw " + thrown;
            boolean want;
            if (!(a[1] instanceof Complex)) want = false;
            else {
                double c = before[1][0], d = before[1][1];
                boolean onan = Double.isNaN(c) || Double.isNaN(d);
                want = onan ? nan : same(a0, c) && same(b0, d);
            }
            return Boolean.valueOf(want).equals(result) ? null : "expected " + want;
        }
        if (op.equals("negate")) return value(nan ? nanC() : new double[] {-a0, -b0}, result, thrown);
        if (op.equals("conjugate")) return value(nan ? nanC() : new double[] {a0, -b0}, result, thrown);
        if (op.equals("reciprocal")) {
            if (nan) return value(nanC(), result, thrown);
            if (a0 == 0.0 && b0 == 0.0) return value(new double[] {INF, INF}, result, thrown);
            if (inf) return value(new double[] {0.0, 0.0}, result, thrown);
            if (Math.abs(a0) < Math.abs(b0)) {
                double q = a0 / b0, scale = 1. / (a0 * q + b0);
                return value(new double[] {scale * q, -scale}, result, thrown);
            }
            double q = b0 / a0, scale = 1. / (b0 * q + a0);
            return value(new double[] {scale, -scale * q}, result, thrown);
        }
        // binary operations: a Complex, a double or an int operand
        boolean cx = m.contains("(Lorg/apache/commons/math3/complex/Complex;)");
        if (cx && a[1] == null) return thrown != null && thrown.getClass().getName().equals(NAE) ? null : "expected " + NAE + ", got " + (thrown == null ? result : thrown);
        double c, d;
        boolean onan;
        if (cx) { c = before[1][0]; d = before[1][1]; onan = Double.isNaN(c) || Double.isNaN(d); }
        else if (a[1] instanceof Integer) { c = (Integer) a[1]; d = 0; onan = false; }
        else { c = (Double) a[1]; d = 0; onan = Double.isNaN(c); }
        int factor = a[1] instanceof Integer ? (Integer) a[1] : 0;
        if (nan || onan) return value(nanC(), result, thrown);
        switch (op) {
            case "add": return value(cx ? new double[] {a0 + c, b0 + d} : new double[] {a0 + c, b0}, result, thrown);
            case "subtract": return value(cx ? new double[] {a0 - c, b0 - d} : new double[] {a0 - c, b0}, result, thrown);
            case "multiply":
                if (Double.isInfinite(a0) || Double.isInfinite(b0) || Double.isInfinite(c) || Double.isInfinite(d)) return value(new double[] {INF, INF}, result, thrown);
                if (cx) return value(new double[] {a0 * c - b0 * d, a0 * d + b0 * c}, result, thrown);
                if (a[1] instanceof Integer) return value(new double[] {a0 * factor, b0 * factor}, result, thrown);
                return value(new double[] {a0 * c, b0 * c}, result, thrown);
            case "divide":
                if (!cx) {
                    if (c == 0d) return value(nanC(), result, thrown);
                    if (Double.isInfinite(c)) return value(!inf ? new double[] {0.0, 0.0} : nanC(), result, thrown);
                    return value(new double[] {a0 / c, b0 / c}, result, thrown);
                }
                if (c == 0.0 && d == 0.0) return value(nanC(), result, thrown);
                boolean dinf = Double.isInfinite(c) || Double.isInfinite(d);
                if (dinf && !inf) return value(new double[] {0.0, 0.0}, result, thrown);
                if (Math.abs(c) < Math.abs(d)) {
                    double q = c / d, den = c * q + d;
                    return value(new double[] {(a0 * q + b0) / den, (b0 * q - a0) / den}, result, thrown);
                }
                double q = d / c, den = d * q + c;
                return value(new double[] {(b0 * q + a0) / den, (b0 - a0 * q) / den}, result, thrown);
            default:
                return "no root statement for " + entry;
        }
    }

    static double[] nanC() {
        return new double[] {NAN, NAN};
    }

    static double[] parts(Complex z) {
        return new double[] {z.getReal(), z.getImaginary()};
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }

    static String value(double[] w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Complex)) return "must return a Complex";
        double[] r = parts((Complex) result);
        return same(r[0], w[0]) && same(r[1], w[1]) ? null
                : "expected (" + w[0] + ", " + w[1] + "), got (" + r[0] + ", " + r[1] + ")";
    }
}
