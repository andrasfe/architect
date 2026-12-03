package examples.math3.w8;

import architect.harness.Oracle;

/**
 * Executable mirror of N18's contract (contracts/ArrayKernels.lean): on non-null arrays of
 * equal length where two are given (and a valid range for range, a length or size >= 0 for
 * copy and sequence, two non-empty arrays for convolution, non-null rows for concat), fresh
 * results bit for bit (as Double.equals; the int distances and sequence in Java's 32-bit
 * arithmetic), the arguments left as they were except scaleInto's own array. Outside the
 * precondition nothing is promised.
 */
public final class ArrayKernelsOracle implements Oracle {
    static final String P = "org.apache.commons.math3.util.ArrayKernels.";

    private Object[] before;
    private Object[] inner;

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new Object[a.length];
        inner = null;
        for (int i = 0; i < a.length; i++) before[i] = ArraysOracleCopy.copy(a[i]);
        String m = entry.substring(P.length());
        String desc = m.substring(m.indexOf('('));
        for (Object x : a) if (x == null) return false;
        if (a.length == 1 && a[0] instanceof double[][]) {
            double[][] x = (double[][]) a[0];
            for (double[] r : x) if (r == null) return false;
            inner = x.clone();
            return true;
        }
        switch (desc) {
            case "([D[D)[D": case "([D[D)D": case "([D[DZ)Z": {
                double[] x = (double[]) a[0], y = (double[]) a[1];
                if (m.startsWith("convolution")) return x.length > 0 && y.length > 0;
                return x.length == y.length;
            }
            case "([I[I)I": case "([I[I)D":
                return ((int[]) a[0]).length == ((int[]) a[1]).length;
            case "([DI)[D": return (Integer) a[1] >= 0;
            case "([DII)[D": {
                int n = ((double[]) a[0]).length, from = (Integer) a[1], to = (Integer) a[2];
                return from >= 0 && from <= n && to >= from;
            }
            case "(III)[I":
                return (Integer) a[0] >= 0;
            default: return true;
        }
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('(')), desc = m.substring(m.indexOf('('));
        for (int i = 0; i < a.length; i++) {
            if (name.equals("scaleInto") && i == 1) continue;
            if (!ArraysOracleCopy.sameObj(before[i], a[i])) return "argument " + i + " changed";
        }
        if (inner != null) {
            double[][] x = (double[][]) a[0];
            for (int i = 0; i < x.length; i++) if (x[i] != inner[i]) return "argument row " + i + " replaced";
            for (Object r : inner) if (r == result) return "returned an argument row (the result must be a fresh array)";
        }
        if (thrown != null) return "threw " + thrown;
        switch (name) {
            case "scaled": case "scaleInto": {
                double c = (Double) a[0];
                double[] x = (double[]) before[1], w = new double[x.length];
                for (int i = 0; i < x.length; i++) w[i] = x[i] * c;
                if (name.equals("scaled")) return fresh(w, a, result);
                double[] r = (double[]) a[1];
                if (r.length != w.length) return "the array changed length";
                for (int i = 0; i < w.length; i++) if (!ArraysOracleCopy.same(r[i], w[i])) return "at " + i + " expected " + w[i] + ", got " + r[i];
                return null;
            }
            case "sum": case "difference": case "product": case "quotient": {
                double[] x = (double[]) before[0], y = (double[]) before[1], w = new double[x.length];
                for (int i = 0; i < x.length; i++) {
                    w[i] = name.equals("sum") ? x[i] + y[i] : name.equals("difference") ? x[i] - y[i]
                        : name.equals("product") ? x[i] * y[i] : x[i] / y[i];
                }
                return fresh(w, a, result);
            }
            case "l1": case "l2": case "lInf": {
                if (desc.startsWith("([I")) {
                    // Java's 32-bit arithmetic: wrap(a - b), its abs wrapped (MIN_VALUE stays), the sum wrapped
                    int[] x = (int[]) before[0], y = (int[]) before[1];
                    int l1 = 0, inf = 0;
                    double sq = 0;
                    for (int i = 0; i < x.length; i++) {
                        int d = x[i] - y[i];
                        int ad = d < 0 ? -d : d;
                        l1 = l1 + ad;
                        inf = ad > inf ? ad : inf;
                        sq = sq + (double) d * (double) d;
                    }
                    if (name.equals("l2")) return value(Math.sqrt(sq), result);
                    int w = name.equals("l1") ? l1 : inf;
                    return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
                }
                double[] x = (double[]) before[0], y = (double[]) before[1];
                double w = 0;
                for (int i = 0; i < x.length; i++) {
                    double d = x[i] - y[i];
                    if (name.equals("l1")) w = w + ArraysOracleCopy.absD(d);
                    else if (name.equals("l2")) w = w + d * d;
                    else w = ArraysOracleCopy.maxD(w, ArraysOracleCopy.absD(d));
                }
                return value(name.equals("l2") ? Math.sqrt(w) : w, result);
            }
            case "allNear": {
                double[] x = (double[]) before[0], y = (double[]) before[1];
                boolean nan = (Boolean) a[2], w = true;
                for (int i = 0; i < x.length; i++) {
                    boolean e = (nan && Double.isNaN(x[i]) && Double.isNaN(y[i])) || ArraysOracleCopy.near(x[i], y[i]);
                    if (!e) w = false;
                }
                return result instanceof Boolean && (Boolean) result == w ? null : "expected " + w + ", got " + result;
            }
            case "copy": {
                double[] x = (double[]) before[0], w = new double[(Integer) a[1]];
                for (int i = 0; i < w.length && i < x.length; i++) w[i] = x[i];
                return fresh(w, a, result);
            }
            case "range": {
                double[] x = (double[]) before[0];
                int from = (Integer) a[1], to = (Integer) a[2];
                double[] w = new double[to - from];
                for (int i = 0; i < w.length && from + i < x.length; i++) w[i] = x[from + i];
                return fresh(w, a, result);
            }
            case "sequence": {
                int n = (Integer) a[0];
                int[] w = new int[n];
                for (int i = 0; i < n; i++) w[i] = (Integer) a[1] + i * (Integer) a[2];
                if (!(result instanceof int[])) return "must return an int[]";
                return java.util.Arrays.equals((int[]) result, w) ? null : "expected " + java.util.Arrays.toString(w);
            }
            case "convolution": {
                double[] x = (double[]) before[0], h = (double[]) before[1];
                double[] w = new double[x.length + h.length - 1];
                for (int n = 0; n < w.length; n++) {
                    double s = 0;
                    for (int k = 0; k < h.length; k++) if (n + 1 <= x.length + k && k <= n) s = s + x[n - k] * h[k];
                    w[n] = s;
                }
                return fresh(w, a, result);
            }
            case "concat": {
                double[][] x = (double[][]) before[0];
                int n = 0;
                for (double[] r : x) n += r.length;
                double[] w = new double[n];
                int k = 0;
                for (double[] r : x) for (double v : r) w[k++] = v;
                return fresh(w, a, result);
            }
            case "distinctDescending": {
                double[] x = (double[]) before[0];
                if (!(result instanceof double[])) return "must return a double[]";
                if (result == a[0]) return "returned its argument (the result must be a fresh array)";
                double[] r = (double[]) result;
                for (int i = 0; i + 1 < r.length; i++) if (Double.compare(r[i], r[i + 1]) <= 0) return "not strictly descending at " + i;
                for (double v : x) if (!ArraysOracleCopy.contains(r, v)) return "missing " + v;
                for (double v : r) if (!ArraysOracleCopy.contains(x, v)) return "extra " + v;
                return null;
            }
            case "firstInfinite": {
                double[] x = (double[]) before[0];
                int w = -1;
                for (int i = x.length - 1; i >= 0; i--) if (Double.isInfinite(x[i])) w = i;
                return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
            }
            case "sumOfNumbers": {
                double s = 0;
                for (double v : (double[]) before[0]) if (!Double.isNaN(v)) s = s + v;
                return value(s, result);
            }
            case "normalized": {
                double[] x = (double[]) before[0], w = new double[x.length];
                double t = (Double) a[1], s = (Double) a[2];
                for (int i = 0; i < x.length; i++) w[i] = Double.isNaN(x[i]) ? Double.NaN : x[i] * t / s;
                return fresh(w, a, result);
            }
            default:
                return "no contract for " + entry;
        }
    }

    static String fresh(double[] w, Object[] a, Object result) {
        if (!(result instanceof double[])) return "must return a double[]";
        for (Object x : a) if (x == result) return "returned an argument (the result must be a fresh array)";
        double[] r = (double[]) result;
        if (r.length != w.length) return "expected " + w.length + " values, got " + r.length;
        for (int i = 0; i < w.length; i++) if (!ArraysOracleCopy.same(r[i], w[i])) return "at " + i + " expected " + w[i] + ", got " + r[i];
        return null;
    }

    static String value(double w, Object result) {
        return result instanceof Double && ArraysOracleCopy.same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }
}

/** Copies and bit-exact comparisons of the argument arrays, and the FastMath and Precision rules. */
final class ArraysOracleCopy {
    private ArraysOracleCopy() {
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

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }

    static boolean contains(double[] r, double v) {
        for (double w : r) if (same(w, v)) return true;
        return false;
    }

    static boolean near(double x, double y) {
        if (Double.isNaN(x) || Double.isNaN(y)) return false;
        long d = ord(x) - ord(y);
        return d >= -1 && d <= 1;
    }

    static long ord(double x) {
        long b = Double.doubleToRawLongBits(x), mag = b & 0x7FFFFFFFFFFFFFFFL;
        return b < 0 ? -mag : mag;
    }

    static double absD(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0x7FFFFFFFFFFFFFFFL);
    }

    static double maxD(double a, double b) {
        if (a > b) return a;
        if (a < b) return b;
        if (a != b) return Double.NaN;
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }
}
