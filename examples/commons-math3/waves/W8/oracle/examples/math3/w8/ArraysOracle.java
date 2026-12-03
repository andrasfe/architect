package examples.math3.w8;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R66-R76 (wave W8, statements/*.lean): the static
 * helpers of MathArrays on double[] and int[], bit for bit (doubles as Double.equals),
 * evaluated here in Java arithmetic, independently of the subject. Every argument array must
 * be left as it was (scaleInPlace changes exactly its own array), and a returned array must
 * be fresh.
 *
 * Left open (FREE): a null array where the Javadoc does not cover it (every entry but
 * equals, equalsIncludingNaN, convolve and unique); int distances where a step the method
 * takes is not a 32-bit int (a difference; its absolute value for distance1 and distanceInf;
 * a partial L1 sum for distance1); copyOf with a negative length and copyOfRange with
 * from < 0, from > source.length or to < from; natural and sequence with a negative size,
 * start or stride or an entry outside 32 bits; concatenate with a null argument list; unique
 * of data holding both 0.0 and -0.0; and normalizeArray of an array with an infinite entry
 * (the Javadoc names MathArithmeticException, the code throws MathIllegalArgumentException)
 * or of an array that sums to zero with an infinite or NaN target (both exceptions, no
 * order).
 */
public final class ArraysOracle implements Oracle {
    static final String P = "org.apache.commons.math3.util.MathArrays.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String DIM = X + "DimensionMismatchException", NAE = X + "NullArgumentException",
        NODATA = X + "NoDataException", MIAE = X + "MathIllegalArgumentException",
        MAE = X + "MathArithmeticException", NPE = "java.lang.NullPointerException";

    private Object[] before;
    private Object[] inner;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new Object[a.length];
        inner = null;
        for (int i = 0; i < a.length; i++) before[i] = copy(a[i]);
        if (a.length == 1 && a[0] instanceof double[][]) {
            double[][] x = (double[][]) a[0];
            inner = new Object[x.length];
            for (int i = 0; i < x.length; i++) inner[i] = x[i];
        }
        return true;
    }

    static Object copy(Object o) {
        if (o instanceof double[]) return ((double[]) o).clone();
        if (o instanceof int[]) return ((int[]) o).clone();
        if (o instanceof double[][]) {
            double[][] x = (double[][]) o, c = new double[x.length][];
            for (int i = 0; i < x.length; i++) c[i] = x[i] == null ? null : x[i].clone();
            return c;
        }
        return o;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('(')), desc = m.substring(m.indexOf('('));
        // the frame: every argument array as it was, except scaleInPlace's own array
        for (int i = 0; i < a.length; i++) {
            if (name.equals("scaleInPlace") && i == 1) continue;
            if (!sameObj(before[i], a[i])) return "argument " + i + " changed";
        }
        if (inner != null) {
            double[][] x = (double[][]) a[0];
            for (int i = 0; i < x.length; i++) if (x[i] != inner[i]) return "argument row " + i + " replaced";
        }
        switch (desc) {
            case "(D[D)[D":
            case "(D[D)V": {
                double c = (Double) a[0];
                double[] x = (double[]) before[1];
                if (x == null) return Oracle.FREE;
                double[] w = new double[x.length];
                for (int i = 0; i < x.length; i++) w[i] = x[i] * c;
                if (name.equals("scale")) return fresh(w, a, result, thrown);
                if (thrown != null) return "threw " + thrown;
                double[] r = (double[]) a[1];
                if (r.length != w.length) return "the array changed length";
                for (int i = 0; i < w.length; i++) if (!same(r[i], w[i])) return "at " + i + " expected " + w[i] + ", got " + r[i];
                return null;
            }
            case "([D[D)[D": {
                double[] x = (double[]) before[0], y = (double[]) before[1];
                if (name.equals("convolve")) return convolve(x, y, a, result, thrown);
                if (x == null || y == null) return Oracle.FREE;
                if (x.length != y.length) return throwsExactly(thrown, DIM);
                double[] w = new double[x.length];
                for (int i = 0; i < x.length; i++) {
                    switch (name) {
                        case "ebeAdd": w[i] = x[i] + y[i]; break;
                        case "ebeSubtract": w[i] = x[i] - y[i]; break;
                        case "ebeMultiply": w[i] = x[i] * y[i]; break;
                        case "ebeDivide": w[i] = x[i] / y[i]; break;
                        default: return "no statement for " + entry;
                    }
                }
                return fresh(w, a, result, thrown);
            }
            case "([D[DZ)Z": {
                double[] x = (double[]) before[0], y = (double[]) before[1];
                if (x == null || y == null) return Oracle.FREE;
                if (x.length == y.length) return bool(true, result, thrown);
                return (Boolean) a[2] ? throwsExactly(thrown, DIM) : bool(false, result, thrown);
            }
            case "([D[D)D": {
                double[] x = (double[]) before[0], y = (double[]) before[1];
                if (x == null || y == null) return Oracle.FREE;
                if (x.length != y.length) return throwsExactly(thrown, DIM);
                double w = 0;
                for (int i = 0; i < x.length; i++) {
                    double d = x[i] - y[i];
                    switch (name) {
                        case "distance1": w = w + absD(d); break;
                        case "distance": w = w + d * d; break;
                        case "distanceInf": w = maxD(w, absD(d)); break;
                        default: return "no statement for " + entry;
                    }
                }
                if (name.equals("distance")) w = Math.sqrt(w);
                return value(w, result, thrown);
            }
            case "([I[I)I":
            case "([I[I)D": {
                int[] x = (int[]) before[0], y = (int[]) before[1];
                if (x == null || y == null) return Oracle.FREE;
                if (x.length != y.length) return throwsExactly(thrown, DIM);
                long l1 = 0, inf = 0;
                double sq = 0;
                for (int i = 0; i < x.length; i++) {
                    long d = (long) x[i] - y[i];
                    // the steps each method needs inside 32 bits (DiffsFit, AbsFit, Fits)
                    if (!i32(d)) return Oracle.FREE;
                    if (!name.equals("distance") && !i32(Math.abs(d))) return Oracle.FREE;
                    l1 += Math.abs(d);
                    if (name.equals("distance1") && !i32(l1)) return Oracle.FREE;
                    inf = Math.max(inf, Math.abs(d));
                    sq = sq + (double) d * (double) d;
                }
                if (name.equals("distance")) return value(Math.sqrt(sq), result, thrown);
                long w = name.equals("distance1") ? l1 : inf;
                if (thrown != null) return "threw " + thrown + ", expected " + w;
                return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
            }
            case "([D[D)Z": {
                double[] x = (double[]) before[0], y = (double[]) before[1];
                boolean w;
                if (x == null || y == null) w = x == null && y == null;
                else if (x.length != y.length) w = false;
                else {
                    w = true;
                    for (int i = 0; i < x.length; i++) {
                        boolean e = name.equals("equals") ? near(x[i], y[i])
                            : (Double.isNaN(x[i]) && Double.isNaN(y[i])) || near(x[i], y[i]);
                        if (!e) w = false;
                    }
                }
                return bool(w, result, thrown);
            }
            case "([D)[D": {
                double[] x = (double[]) before[0];
                if (name.equals("unique")) return unique(x, a, result, thrown);
                if (x == null) return Oracle.FREE;
                return fresh(x.clone(), a, result, thrown);
            }
            case "([DI)[D": {
                double[] x = (double[]) before[0];
                int n = (Integer) a[1];
                if (x == null || n < 0) return Oracle.FREE;
                double[] w = new double[n];
                for (int i = 0; i < n && i < x.length; i++) w[i] = x[i];
                return fresh(w, a, result, thrown);
            }
            case "([DII)[D": {
                double[] x = (double[]) before[0];
                int from = (Integer) a[1], to = (Integer) a[2];
                if (x == null || from < 0 || from > x.length || to < from) return Oracle.FREE;
                double[] w = new double[to - from];
                for (int i = 0; i < w.length && from + i < x.length; i++) w[i] = x[from + i];
                return fresh(w, a, result, thrown);
            }
            case "(I)[I":
            case "(III)[I": {
                int n = (Integer) a[0];
                long start = name.equals("natural") ? 0 : (Integer) a[1], stride = name.equals("natural") ? 1 : (Integer) a[2];
                if (n < 0 || start < 0 || stride < 0) return Oracle.FREE;
                int[] w = new int[n];
                for (int i = 0; i < n; i++) {
                    long v = start + i * stride;
                    if (!i32(v)) return Oracle.FREE;
                    w[i] = (int) v;
                }
                if (thrown != null) return "threw " + thrown;
                if (!(result instanceof int[])) return "must return an int[]";
                if (!java.util.Arrays.equals((int[]) result, w)) return "expected " + java.util.Arrays.toString(w);
                return null;
            }
            case "([[D)[D": {
                double[][] x = (double[][]) before[0];
                if (x == null) return Oracle.FREE;
                int n = 0;
                for (double[] r : x) {
                    if (r == null) return throwsExactly(thrown, NPE);
                    n += r.length;
                }
                double[] w = new double[n];
                int k = 0;
                for (double[] r : x) for (double v : r) w[k++] = v;
                if (result != null && inner != null) {
                    for (Object r : inner) if (r == result) return "returned an argument row (the result must be a fresh array)";
                }
                return fresh(w, a, result, thrown);
            }
            case "([DD)[D": {
                double[] x = (double[]) before[0];
                double t = (Double) a[1];
                if (x == null) return Oracle.FREE;
                double s = 0;
                for (double v : x) {
                    if (Double.isInfinite(v)) return Oracle.FREE;
                    if (!Double.isNaN(v)) s = s + v;
                }
                if (Double.isInfinite(t) || Double.isNaN(t)) return s == 0 ? Oracle.FREE : throwsExactly(thrown, MIAE);
                if (s == 0) return throwsExactly(thrown, MAE);
                double[] w = new double[x.length];
                for (int i = 0; i < x.length; i++) w[i] = Double.isNaN(x[i]) ? Double.NaN : x[i] * t / s;
                return fresh(w, a, result, thrown);
            }
            default:
                return "no statement for " + entry;
        }
    }

    String convolve(double[] x, double[] h, Object[] a, Object result, Throwable thrown) {
        if (x == null || h == null) return throwsExactly(thrown, NAE);
        if (x.length == 0 || h.length == 0) return throwsExactly(thrown, NODATA);
        int n = x.length + h.length - 1;
        double[] w = new double[n];
        for (int i = 0; i < n; i++) {
            double s = 0;
            for (int k = 0; k < h.length; k++) {
                if (i + 1 <= x.length + k && k <= i) s = s + x[i - k] * h[k];
            }
            w[i] = s;
        }
        return fresh(w, a, result, thrown);
    }

    String unique(double[] x, Object[] a, Object result, Throwable thrown) {
        if (x == null) return throwsExactly(thrown, NPE);
        boolean pos = false, neg = false;
        for (double v : x) {
            if (Double.doubleToRawLongBits(v) == 0L) pos = true;
            if (Double.doubleToRawLongBits(v) == 0x8000000000000000L) neg = true;
        }
        if (pos && neg) return Oracle.FREE;     // one value or two? the Javadoc does not say
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof double[])) return "must return a double[]";
        if (result == a[0]) return "returned its argument (the result must be a fresh array)";
        double[] r = (double[]) result;
        for (int i = 0; i + 1 < r.length; i++) {
            if (Double.compare(r[i], r[i + 1]) <= 0) return "not strictly descending at " + i;
        }
        for (double v : x) if (!contains(r, v)) return "missing " + v;
        for (double v : r) if (!contains(x, v)) return "extra " + v;
        return null;
    }

    static boolean contains(double[] r, double v) {
        for (double w : r) if (same(w, v)) return true;
        return false;
    }

    static boolean i32(long v) {
        return v >= Integer.MIN_VALUE && v <= Integer.MAX_VALUE;
    }

    /** Precision.equals(x, y, 1): neither NaN, and no double strictly between them. */
    static boolean near(double x, double y) {
        if (Double.isNaN(x) || Double.isNaN(y)) return false;
        long d = ord(x) - ord(y);
        return d >= -1 && d <= 1;
    }

    /** The bit patterns as a line: adjacent doubles 1 apart, -0.0 and +0.0 both at 0. */
    static long ord(double x) {
        long b = Double.doubleToRawLongBits(x), mag = b & 0x7FFFFFFFFFFFFFFFL;
        return b < 0 ? -mag : mag;
    }

    /** FastMath.abs: the sign bit cleared. */
    static double absD(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0x7FFFFFFFFFFFFFFFL);
    }

    /** FastMath.max: NaN if either is NaN, +0.0 above -0.0. */
    static double maxD(double a, double b) {
        if (a > b) return a;
        if (a < b) return b;
        if (a != b) return Double.NaN;
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    static String fresh(double[] w, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof double[])) return "must return a double[]";
        for (Object x : a) if (x == result) return "returned an argument (the result must be a fresh array)";
        double[] r = (double[]) result;
        if (r.length != w.length) return "expected " + w.length + " values, got " + r.length;
        for (int i = 0; i < w.length; i++) if (!same(r[i], w[i])) return "at " + i + " expected " + w[i] + ", got " + r[i];
        return null;
    }

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Boolean && (Boolean) result == w ? null : "expected " + w + ", got " + result;
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }

    static boolean sameObj(Object b, Object a) {
        if (b instanceof double[]) return sameAll((double[]) b, (double[]) a);
        if (b instanceof int[]) return java.util.Arrays.equals((int[]) b, (int[]) a);
        if (b instanceof double[][]) {
            double[][] x = (double[][]) b, y = (double[][]) a;
            if (x.length != y.length) return false;
            for (int i = 0; i < x.length; i++) {
                if ((x[i] == null) != (y[i] == null)) return false;
                if (x[i] != null && !sameAll(x[i], y[i])) return false;
            }
        }
        return true;
    }
}
