package examples.math3.w120;

import architect.harness.Oracle;

/**
 * Executable mirror of the contract of Polys (contracts/Polys.lean), the arithmetic written
 * out here (as in the roots' oracle of wave W120), independent of the witness. Outside the
 * precondition (not run): a null or empty array. The arrays are left as they were; array
 * results are new; a NaN value is FREE (NaN bits).
 */
public final class PolysOracle implements Oracle {
    private double[][] before;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            if (a[i] instanceof double[]) {
                if (((double[]) a[i]).length == 0) return false;
                before[i] = ((double[]) a[i]).clone();
            } else if (a[i] == null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] != null && !same(before[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        String m = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1);
        double[] x = before[0];
        if (m.startsWith("horner(")) return val(horner(x, (Double) a[1]), result, thrown);
        if (m.startsWith("text(")) {
            if (thrown != null) return "threw " + thrown;
            String w = text(x);
            return w.equals(result) ? null : "expected \"" + w + "\", got " + result;
        }
        double[] w;
        if (m.startsWith("sum(")) w = add(x, before[1]);
        else if (m.startsWith("difference(")) w = sub(x, before[1]);
        else if (m.startsWith("product(")) w = mul(x, before[1]);
        else if (m.startsWith("derivative(")) w = derivRaw(x);
        else if (m.startsWith("negated(")) {
            w = new double[x.length];
            for (int i = 0; i < x.length; i++) w[i] = -x[i];
        } else return "unknown entry " + entry;
        return arr(w, result, thrown, a);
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
