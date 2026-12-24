package examples.math3.w120;

import architect.harness.Oracle;
import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;

/**
 * Executable mirror of the root statements R600-R603 (wave W120, statements/*.lean):
 * PolynomialFunction read through getCoefficients, its arithmetic written out here
 * independently of the subject (Horner's rule, term-by-term sums, the product's sums from
 * 0.0, i * c[i], the constructor's trimming of trailing zeros, Arrays.hashCode, the
 * user-oriented text).
 *
 * Objects: "p:H0,H1,..." a PolynomialFunction built from those raw double bits (the
 * constructor trims them); "par" a PolynomialFunction.Parametric; "s:TEXT" a String.
 * Left open: a null polynomial argument (add, subtract, multiply), a null array for
 * Parametric.gradient, the bits of a NaN value, differentiate of one coefficient ({0.0} as
 * the code, or null as the Javadoc says).
 */
public final class PolyOracle implements Oracle {
    static final String NAE = "org.apache.commons.math3.exception.NullArgumentException";
    static final String NODATA = "org.apache.commons.math3.exception.NoDataException";

    private double[][] before;

    @Override
    public Object object(String name) {
        if (name.equals("par")) return new PolynomialFunction.Parametric();
        if (name.startsWith("s:")) return name.substring(2);
        if (!name.startsWith("p:")) return null;
        String[] p = name.substring(2).split(",");
        double[] c = new double[p.length];
        for (int i = 0; i < p.length; i++) c[i] = Double.longBitsToDouble(Long.parseUnsignedLong(p[i], 16));
        return new PolynomialFunction(c);
    }

    static double[] coefs(Object o) {
        return o instanceof PolynomialFunction ? ((PolynomialFunction) o).getCoefficients() : null;
    }

    static double[] snap(Object o) {
        if (o instanceof double[]) return ((double[]) o).clone();
        return coefs(o);
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) before[i] = snap(a[i]);
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] != null && !same(before[i], snap(a[i]))) return "argument " + i + " changed";
        }
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1);
        boolean par = entry.contains("$Parametric.");
        double[] c = before[0];
        if (par) {
            double x = (Double) a[1];
            double[] q = before[2];
            if (m.startsWith("value(")) {
                String e = coefArr(a[2], q, thrown);
                return e != GO ? e : val(horner(q, x), result, thrown);
            }
            if (m.startsWith("gradient(")) {
                if (a[2] == null) return Oracle.FREE;
                return arr(grad(x, q.length), result, thrown, a);
            }
            return "unknown entry " + entry;
        }
        if (m.startsWith("evaluate(")) {
            String e = coefArr(a[0], c, thrown);
            return e != GO ? e : val(horner(c, (Double) a[1]), result, thrown);
        }
        if (m.startsWith("differentiate(")) {
            String e = coefArr(a[0], c, thrown);
            if (e != GO) return e;
            if (thrown != null) return "threw " + thrown;
            if (c.length == 1) {
                if (result == null) return Oracle.FREE;
                return arr(new double[] {0.0}, result, null, a);
            }
            return arr(derivRaw(c), result, null, a);
        }
        if (thrown != null) {
            if ((m.startsWith("add(") || m.startsWith("subtract(") || m.startsWith("multiply(")) && a[1] == null) return Oracle.FREE;
            return "threw " + thrown;
        }
        if (m.startsWith("value(")) return val(horner(c, (Double) a[1]), result, null);
        if (m.startsWith("add(")) return a[1] == null ? Oracle.FREE : poly(trim(add(c, before[1])), result, a);
        if (m.startsWith("subtract(")) return a[1] == null ? Oracle.FREE : poly(trim(sub(c, before[1])), result, a);
        if (m.startsWith("multiply(")) return a[1] == null ? Oracle.FREE : poly(trim(mul(c, before[1])), result, a);
        if (m.startsWith("negate(")) {
            double[] n = new double[c.length];
            for (int i = 0; i < c.length; i++) n[i] = -c[i];
            return poly(trim(n), result, a);
        }
        if (m.startsWith("polynomialDerivative(") || m.startsWith("derivative(")) return poly(trim(derivRaw(c)), result, a);
        if (m.startsWith("degree(")) return Integer.valueOf(c.length - 1).equals(result) ? null : "expected " + (c.length - 1) + ", got " + result;
        if (m.startsWith("hashCode(")) {
            int h = 1;
            for (double d : c) {
                long b = Double.doubleToLongBits(d);
                h = 31 * h + (int) (b ^ (b >>> 32));
            }
            h = 31 + h;
            return Integer.valueOf(h).equals(result) ? null : "expected " + h + ", got " + result;
        }
        if (m.startsWith("equals(")) {
            boolean w = before[1] != null && a[1] instanceof PolynomialFunction && same(c, before[1]);
            return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
        }
        if (m.startsWith("toString(")) {
            String w = text(c);
            return w.equals(result) ? null : "expected \"" + w + "\", got " + result;
        }
        return "unknown entry " + entry;
    }

    /** Returned by coefArr when the array has coefficients (the checks do not apply). */
    static final String GO = new String("go on");

    /** null/empty checks of evaluate and differentiate; GO when the array has coefficients. */
    static String coefArr(Object v, double[] c, Throwable thrown) {
        if (v == null) return exactly(NAE, thrown);
        if (c.length == 0) return exactly(NODATA, thrown);
        return GO;
    }

    static String exactly(String cls, Throwable thrown) {
        if (thrown == null) return "expected " + cls + ", returned";
        return thrown.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + thrown;
    }

    static String val(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.valueOf(r).equals(w) ? null : "expected " + w + ", got " + r;
    }

    static boolean fresh(Object r, Object[] a) {
        for (Object x : a) if (x == r) return false;
        return true;
    }

    static String poly(double[] w, Object result, Object[] a) {
        if (!(result instanceof PolynomialFunction)) return "expected a PolynomialFunction, got " + result;
        if (!fresh(result, a)) return "result is not a new polynomial";
        double[] r = ((PolynomialFunction) result).getCoefficients();
        return same(w, r) ? null : "expected " + java.util.Arrays.toString(w) + ", got " + java.util.Arrays.toString(r);
    }

    static String arr(double[] w, Object result, Throwable thrown, Object[] a) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof double[])) return "expected a double[], got " + result;
        if (!fresh(result, a)) return "result is not a new array";
        double[] r = (double[]) result;
        return same(w, r) ? null : "expected " + java.util.Arrays.toString(w) + ", got " + java.util.Arrays.toString(r);
    }

    static double horner(double[] c, double x) {
        double r = c[c.length - 1];
        for (int j = c.length - 2; j >= 0; j--) r = x * r + c[j];
        return r;
    }

    static double[] trim(double[] c) {
        int n = c.length;
        while (n > 1 && c[n - 1] == 0) n--;
        return java.util.Arrays.copyOf(c, n);
    }

    static double[] add(double[] x, double[] y) {
        double[] r = new double[Math.max(x.length, y.length)];
        for (int i = 0; i < r.length; i++) {
            if (i < x.length && i < y.length) r[i] = x[i] + y[i];
            else r[i] = i < x.length ? x[i] : y[i];
        }
        return r;
    }

    static double[] sub(double[] x, double[] y) {
        double[] r = new double[Math.max(x.length, y.length)];
        for (int i = 0; i < r.length; i++) {
            if (i < x.length && i < y.length) r[i] = x[i] - y[i];
            else r[i] = i < x.length ? x[i] : -y[i];
        }
        return r;
    }

    static double[] mul(double[] x, double[] y) {
        double[] r = new double[x.length + y.length - 1];
        for (int i = 0; i < r.length; i++) {
            double s = 0.0;
            for (int j = 0; j < x.length; j++) if (j <= i && i - j < y.length) s += x[j] * y[i - j];
            r[i] = s;
        }
        return r;
    }

    static double[] derivRaw(double[] c) {
        if (c.length == 1) return new double[] {0.0};
        double[] r = new double[c.length - 1];
        for (int i = 1; i < c.length; i++) r[i - 1] = (double) i * c[i];
        return r;
    }

    static double[] grad(double x, int n) {
        double[] g = new double[n];
        double p = 1.0;
        for (int i = 0; i < n; i++) {
            g[i] = p;
            p *= x;
        }
        return g;
    }

    static String num(double d) {
        String s = Double.toString(d);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    static String text(double[] c) {
        if (c[0] == 0.0 && c.length == 1) return "0";
        StringBuilder s = new StringBuilder(c[0] == 0.0 ? "" : num(c[0]));
        for (int i = 1; i < c.length; i++) {
            if (c[i] == 0) continue;
            if (s.length() > 0) s.append(c[i] < 0 ? " - " : " + ");
            else if (c[i] < 0) s.append("-");
            double m = Double.longBitsToDouble(Double.doubleToRawLongBits(c[i]) & Long.MAX_VALUE);
            if (m - 1 != 0) s.append(num(m)).append(' ');
            s.append('x');
            if (i > 1) s.append('^').append(i);
        }
        return s.toString();
    }

    static boolean same(double[] x, double[] y) {
        if (x == null || y == null || x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!Double.valueOf(x[i]).equals(y[i])) return false;
        return true;
    }
}
