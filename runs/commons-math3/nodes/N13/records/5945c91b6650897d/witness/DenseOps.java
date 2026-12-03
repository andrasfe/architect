package org.apache.commons.math3.linear;

/**
 * N14: the arithmetic of dense double vectors, left to right, on plain arrays: element-wise
 * results in fresh arrays, in-place updates, and folds. It replaces the two copies of each
 * loop in ArrayRealVector (one for an ArrayRealVector operand, one through getEntry or an
 * iterator for any other RealVector). Arrays of a binary operation have the same length;
 * nothing is read past it, and only the in-place operations write.
 */
final class DenseOps {
    private DenseOps() {
    }

    /** The elements of any RealVector, in a fresh array (its toArray()). */
    static double[] elements(RealVector v) {
        return v.toArray();
    }

    static double[] sum(double[] x, double[] y) {
        final double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            r[i] = x[i] + y[i];
        }
        return r;
    }

    static double[] difference(double[] x, double[] y) {
        final double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            r[i] = x[i] - y[i];
        }
        return r;
    }

    static double[] product(double[] x, double[] y) {
        final double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            r[i] = x[i] * y[i];
        }
        return r;
    }

    static double[] quotient(double[] x, double[] y) {
        final double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            r[i] = x[i] / y[i];
        }
        return r;
    }

    /** a * x[i] + b * y[i], in a fresh array. */
    static double[] combination(double a, double[] x, double b, double[] y) {
        final double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            r[i] = a * x[i] + b * y[i];
        }
        return r;
    }

    /** x[i] = a * x[i] + b * y[i] (y may be x itself). */
    static void combineInto(double a, double[] x, double b, double[] y) {
        for (int i = 0; i < x.length; i++) {
            x[i] = a * x[i] + b * y[i];
        }
    }

    static void addInPlace(double[] x, double d) {
        for (int i = 0; i < x.length; i++) {
            x[i] += d;
        }
    }

    static void subtractInPlace(double[] x, double d) {
        for (int i = 0; i < x.length; i++) {
            x[i] -= d;
        }
    }

    static void multiplyInPlace(double[] x, double d) {
        for (int i = 0; i < x.length; i++) {
            x[i] *= d;
        }
    }

    static void divideInPlace(double[] x, double d) {
        for (int i = 0; i < x.length; i++) {
            x[i] /= d;
        }
    }

    static double dot(double[] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            s += x[i] * y[i];
        }
        return s;
    }

    static double norm(double[] x) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            s += x[i] * x[i];
        }
        return Math.sqrt(s);
    }

    static double l1Norm(double[] x) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            s += abs(x[i]);
        }
        return s;
    }

    static double lInfNorm(double[] x) {
        double m = 0;
        for (int i = 0; i < x.length; i++) {
            m = max(m, abs(x[i]));
        }
        return m;
    }

    static double distance(double[] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            final double delta = x[i] - y[i];
            s += delta * delta;
        }
        return Math.sqrt(s);
    }

    static double l1Distance(double[] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            s += abs(x[i] - y[i]);
        }
        return s;
    }

    static double lInfDistance(double[] x, double[] y) {
        double m = 0;
        for (int i = 0; i < x.length; i++) {
            m = max(m, abs(x[i] - y[i]));
        }
        return m;
    }

    static boolean hasNaN(double[] x) {
        for (double v : x) {
            if (Double.isNaN(v)) {
                return true;
            }
        }
        return false;
    }

    static boolean hasInfinite(double[] x) {
        for (double v : x) {
            if (Double.isInfinite(v)) {
                return true;
            }
        }
        return false;
    }

    /** Whether x[i] == y[i] (Java ==) for every i, for arrays of the same length. */
    static boolean sameValues(double[] x, double[] y) {
        for (int i = 0; i < x.length; i++) {
            if (x[i] != y[i]) {
                return false;
            }
        }
        return true;
    }

    /** The absolute value with the sign bit cleared (as the library's abs: NaN keeps its payload). */
    private static double abs(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & Long.MAX_VALUE);
    }

    /** max with NaN for a NaN argument and +0.0 above -0.0 (as the library's max). */
    private static double max(double a, double b) {
        if (a > b) {
            return a;
        }
        if (a < b) {
            return b;
        }
        if (a != b) {
            return Double.NaN;
        }
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }
}
