package org.apache.commons.math3.analysis.polynomials;

/**
 * Child of PolynomialFunction's split (wave W120): the arithmetic on coefficient arrays,
 * constant term first, with no state. The glue hands it arrays it has checked (not null,
 * not empty) and builds the result polynomial with the old constructor, which trims trailing
 * zeros. Each method returns a new array or a value and writes no argument.
 */
final class Polys {
    private Polys() {
    }

    /** Horner's rule from the highest coefficient. */
    static double horner(final double[] c, final double x) {
        double r = c[c.length - 1];
        for (int j = c.length - 2; j >= 0; j--) {
            r = x * r + c[j];
        }
        return r;
    }

    /** Term-by-term sum; the longer array's extra terms are copied. */
    static double[] sum(final double[] a, final double[] b) {
        final double[] r = new double[a.length > b.length ? a.length : b.length];
        for (int i = 0; i < r.length; i++) {
            if (i < a.length && i < b.length) {
                r[i] = a[i] + b[i];
            } else {
                r[i] = i < a.length ? a[i] : b[i];
            }
        }
        return r;
    }

    /** Term-by-term difference; b's extra terms are negated, a's copied. */
    static double[] difference(final double[] a, final double[] b) {
        final double[] r = new double[a.length > b.length ? a.length : b.length];
        for (int i = 0; i < r.length; i++) {
            if (i < a.length && i < b.length) {
                r[i] = a[i] - b[i];
            } else {
                r[i] = i < a.length ? a[i] : -b[i];
            }
        }
        return r;
    }

    /** Each coefficient negated. */
    static double[] negated(final double[] a) {
        final double[] r = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            r[i] = -a[i];
        }
        return r;
    }

    /** Coefficient i of the product: 0.0 plus a[j] * b[i - j] for each j in range, in increasing j. */
    static double[] product(final double[] a, final double[] b) {
        final double[] r = new double[a.length + b.length - 1];
        for (int i = 0; i < r.length; i++) {
            double s = 0.0;
            final int from = i + 1 - b.length > 0 ? i + 1 - b.length : 0;
            final int to = a.length < i + 1 ? a.length : i + 1;
            for (int j = from; j < to; j++) {
                s += a[j] * b[i - j];
            }
            r[i] = s;
        }
        return r;
    }

    /** {0.0} for one coefficient, else i * c[i] for i = 1..n-1. */
    static double[] derivative(final double[] c) {
        if (c.length == 1) {
            return new double[] {0};
        }
        final double[] r = new double[c.length - 1];
        for (int i = c.length - 1; i > 0; i--) {
            r[i - 1] = i * c[i];
        }
        return r;
    }

    /** The user-oriented text of the polynomial, lowest degree first. */
    static String text(final double[] c) {
        final StringBuilder s = new StringBuilder();
        if (c[0] == 0.0) {
            if (c.length == 1) {
                return "0";
            }
        } else {
            s.append(number(c[0]));
        }
        for (int i = 1; i < c.length; i++) {
            if (c[i] == 0) {
                continue;
            }
            if (s.length() > 0) {
                s.append(c[i] < 0 ? " - " : " + ");
            } else if (c[i] < 0) {
                s.append('-');
            }
            final double m = Double.longBitsToDouble(Double.doubleToRawLongBits(c[i]) & 0x7fffffffffffffffL);
            if ((m - 1) != 0) {
                s.append(number(m));
                s.append(' ');
            }
            s.append('x');
            if (i > 1) {
                s.append('^');
                s.append(Integer.toString(i));
            }
        }
        return s.toString();
    }

    private static String number(final double d) {
        final String t = Double.toString(d);
        return t.endsWith(".0") ? t.substring(0, t.length() - 2) : t;
    }
}
