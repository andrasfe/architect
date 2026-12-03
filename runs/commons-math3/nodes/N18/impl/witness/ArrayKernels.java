package org.apache.commons.math3.util;

/**
 * N18: the arithmetic of MathArrays' helpers on arrays the glue has already checked (equal
 * lengths, non-null, valid ranges). Every result is a fresh array; sums run left to right from
 * 0. Arguments are only read, except by scaleInto, which writes its own array.
 */
final class ArrayKernels {
    private ArrayKernels() {
    }

    static double[] scaled(double c, double[] x) {
        final double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] * c;
        }
        return out;
    }

    static void scaleInto(double c, double[] x) {
        for (int i = 0; i < x.length; i++) {
            x[i] *= c;
        }
    }

    static double[] sum(double[] x, double[] y) {
        final double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] + y[i];
        }
        return out;
    }

    static double[] difference(double[] x, double[] y) {
        final double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] - y[i];
        }
        return out;
    }

    static double[] product(double[] x, double[] y) {
        final double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] * y[i];
        }
        return out;
    }

    static double[] quotient(double[] x, double[] y) {
        final double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] / y[i];
        }
        return out;
    }

    /** |d| with the sign bit cleared, as FastMath.abs. */
    private static double abs(double d) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(d) & 0x7FFFFFFFFFFFFFFFL);
    }

    static double l1(double[] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            s += abs(x[i] - y[i]);
        }
        return s;
    }

    static double l2(double[] x, double[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            final double d = x[i] - y[i];
            s += d * d;
        }
        return Math.sqrt(s);
    }

    static double lInf(double[] x, double[] y) {
        double m = 0;
        for (int i = 0; i < x.length; i++) {
            final double d = abs(x[i] - y[i]);
            // FastMath.max: NaN if either is NaN, +0.0 above -0.0
            if (d > m) {
                m = d;
            } else if (!(d < m) && d != m) {
                m = Double.NaN;
            } else if (d == m && Double.doubleToRawLongBits(m) == 0x8000000000000000L) {
                m = d;
            }
        }
        return m;
    }

    static int l1(int[] x, int[] y) {
        int s = 0;
        for (int i = 0; i < x.length; i++) {
            final int d = x[i] - y[i];
            s += d < 0 ? -d : d;
        }
        return s;
    }

    static double l2(int[] x, int[] y) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            final double d = x[i] - y[i];
            s += d * d;
        }
        return Math.sqrt(s);
    }

    static int lInf(int[] x, int[] y) {
        int m = 0;
        for (int i = 0; i < x.length; i++) {
            final int d = x[i] - y[i];
            final int a = d < 0 ? -d : d;
            if (a > m) {
                m = a;
            }
        }
        return m;
    }

    /** Precision.equals(x, y, 1) at every index (or both NaN, when nanEqual). */
    static boolean allNear(double[] x, double[] y, boolean nanEqual) {
        for (int i = 0; i < x.length; i++) {
            final boolean xn = Double.isNaN(x[i]);
            final boolean yn = Double.isNaN(y[i]);
            if (xn || yn) {
                if (!(nanEqual && xn && yn)) {
                    return false;
                }
            } else {
                final long d = ord(x[i]) - ord(y[i]);
                if (d < -1 || d > 1) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Adjacent doubles 1 apart, -0.0 and +0.0 both at 0. */
    private static long ord(double x) {
        final long b = Double.doubleToRawLongBits(x);
        final long mag = b & 0x7FFFFFFFFFFFFFFFL;
        return b < 0 ? -mag : mag;
    }

    /** The first len entries of x, with zeros past its end. */
    static double[] copy(double[] x, int len) {
        final double[] out = new double[len];
        for (int i = 0; i < len && i < x.length; i++) {
            out[i] = x[i];
        }
        return out;
    }

    /** Entries from, ..., to - 1 of x, with zeros past its end (0 <= from <= x.length, from <= to). */
    static double[] range(double[] x, int from, int to) {
        final double[] out = new double[to - from];
        for (int i = 0; i < out.length && from + i < x.length; i++) {
            out[i] = x[from + i];
        }
        return out;
    }

    static int[] sequence(int size, int start, int stride) {
        final int[] out = new int[size];
        for (int i = 0; i < size; i++) {
            out[i] = start + i * stride;
        }
        return out;
    }

    /** The convolution sums of two non-empty sequences, each left to right from 0. */
    static double[] convolution(double[] x, double[] h) {
        final double[] out = new double[x.length + h.length - 1];
        for (int n = 0; n < out.length; n++) {
            double s = 0;
            final int k0 = n + 1 - x.length > 0 ? n + 1 - x.length : 0;
            for (int k = k0; k < h.length && k <= n; k++) {
                s += x[n - k] * h[k];
            }
            out[n] = s;
        }
        return out;
    }

    /** The entries of non-null rows, in order. */
    static double[] concat(double[][] rows) {
        int n = 0;
        for (double[] r : rows) {
            n += r.length;
        }
        final double[] out = new double[n];
        int at = 0;
        for (double[] r : rows) {
            System.arraycopy(r, 0, out, at, r.length);
            at += r.length;
        }
        return out;
    }

    /** The distinct values (as Double.equals) in descending Double.compare order, NaN first. */
    static double[] distinctDescending(double[] x) {
        final double[] s = x.clone();
        java.util.Arrays.sort(s);
        int n = 0;
        for (int i = 0; i < s.length; i++) {
            if (n == 0 || Double.doubleToLongBits(s[i]) != Double.doubleToLongBits(s[n - 1])) {
                s[n++] = s[i];
            }
        }
        final double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            out[i] = s[n - 1 - i];
        }
        return out;
    }

    /** The index of the first infinite entry, or -1. */
    static int firstInfinite(double[] x) {
        for (int i = 0; i < x.length; i++) {
            if (Double.isInfinite(x[i])) {
                return i;
            }
        }
        return -1;
    }

    /** The left-to-right sum from 0 of the entries that are not NaN. */
    static double sumOfNumbers(double[] x) {
        double s = 0;
        for (int i = 0; i < x.length; i++) {
            if (!Double.isNaN(x[i])) {
                s += x[i];
            }
        }
        return s;
    }

    /** NaN kept, every other entry v as v * target / sum. */
    static double[] normalized(double[] x, double target, double sum) {
        final double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = Double.isNaN(x[i]) ? Double.NaN : x[i] * target / sum;
        }
        return out;
    }
}
