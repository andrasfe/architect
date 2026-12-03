package examples.math3.w6;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.OpenMapRealVector;
import org.apache.commons.math3.linear.RealVector;

/**
 * Executable mirror of the root statements R50-R59 (wave W6, statements/*.lean): the
 * arithmetic of ArrayRealVector in IEEE double, bit for bit, with an operand that is another
 * ArrayRealVector or any other RealVector (here an OpenMapRealVector, read through
 * getEntry). Vectors are read only through getDimension() and getEntry(i) of the operands and
 * toArray() of the results. Each statement gives the dimension check (DimensionMismatchException
 * before anything is computed) and the element-wise formula, left to right; the map*ToSelf
 * and combineToSelf entries must return the receiver itself, updated, and every other entry
 * a fresh vector, leaving receiver and operand as they were.
 *
 * Left open (FREE): a null RealVector operand (the Javadoc does not cover it; the code throws
 * a NullPointerException).
 *
 * Objects: "v:x1,x2,..." an ArrayRealVector, "s:x1,x2,..." an OpenMapRealVector, "z:N" an
 * OpenMapRealVector of N zeros (a huge operand must be rejected by its dimension alone).
 */
public final class VectorOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.ArrayRealVector.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String DIM = X + "DimensionMismatchException", OUT = X + "OutOfRangeException";

    private double[][] before;
    private int[] dims;

    /** Vectors longer than this are only measured, not read (a huge sparse operand). */
    static final int READ_LIMIT = 1 << 16;

    @Override
    public Object object(String name) {
        if (name.length() < 2 || name.charAt(1) != ':') return null;
        String body = name.substring(2);
        String[] p = body.isEmpty() ? new String[0] : body.split(",");
        double[] d = new double[p.length];
        for (int i = 0; i < p.length; i++) d[i] = Double.parseDouble(p[i]);
        if (name.charAt(0) == 'v') return new ArrayRealVector(d);
        if (name.charAt(0) == 's') return new OpenMapRealVector(d);
        if (name.charAt(0) == 'z') return new OpenMapRealVector(Integer.parseInt(body));   // all zeros, of that dimension
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        dims = new int[a.length];
        for (int i = 0; i < a.length; i++) {
            if (a[i] instanceof RealVector) {
                dims[i] = ((RealVector) a[i]).getDimension();
                if (dims[i] <= READ_LIMIT) before[i] = read((RealVector) a[i]);
            }
        }
        return true;
    }

    static double[] read(RealVector v) {
        double[] d = new double[v.getDimension()];
        for (int i = 0; i < d.length; i++) d[i] = v.getEntry(i);
        return d;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('('));
        boolean toSelf = name.endsWith("ToSelf");
        for (int i = (toSelf && thrown == null) ? 1 : 0; i < a.length; i++) {
            if (toSelf && thrown == null && a[i] == a[0]) continue;     // the receiver as its own operand
            if (before[i] != null && !sameAll(before[i], read((RealVector) a[i]))) return "argument " + i + " changed";
        }
        double[] x = before[0];
        int n = x.length;
        // the operand, for the binary entries
        int oi = name.startsWith("combine") ? 3 : 1;
        boolean binary = name.equals("add") || name.equals("subtract") || name.startsWith("ebe") || name.equals("dotProduct")
            || name.endsWith("Distance") || name.startsWith("combine");
        if (binary) {
            if (a[oi] == null) return Oracle.FREE;
            if (dims[oi] != n) return throwsExactly(thrown, DIM);
        }
        double[] y = binary ? before[oi] : null;
        switch (name) {
            case "add": case "subtract": case "ebeMultiply": case "ebeDivide": {
                double[] w = new double[n];
                for (int i = 0; i < n; i++) {
                    w[i] = name.equals("add") ? x[i] + y[i] : name.equals("subtract") ? x[i] - y[i]
                        : name.equals("ebeMultiply") ? x[i] * y[i] : x[i] / y[i];
                }
                return fresh(w, a, result, thrown);
            }
            case "combine": case "combineToSelf": {
                double ca = (Double) a[1], cb = (Double) a[2];
                double[] w = new double[n];
                for (int i = 0; i < n; i++) w[i] = ca * x[i] + cb * y[i];
                return toSelf ? self(w, a, result, thrown) : fresh(w, a, result, thrown);
            }
            case "mapAddToSelf": case "mapSubtractToSelf": case "mapMultiplyToSelf": case "mapDivideToSelf": {
                double d = (Double) a[1];
                double[] w = new double[n];
                for (int i = 0; i < n; i++) {
                    w[i] = name.equals("mapAddToSelf") ? x[i] + d : name.equals("mapSubtractToSelf") ? x[i] - d
                        : name.equals("mapMultiplyToSelf") ? x[i] * d : x[i] / d;
                }
                return self(w, a, result, thrown);
            }
            case "dotProduct": {
                double s = 0;
                for (int i = 0; i < n; i++) s += x[i] * y[i];
                return value(s, result, thrown);
            }
            case "getDistance": case "getL1Distance": case "getLInfDistance": {
                double s = 0;
                for (int i = 0; i < n; i++) {
                    double delta = x[i] - y[i];
                    if (name.equals("getDistance")) s += delta * delta;
                    else if (name.equals("getL1Distance")) s += abs(delta);
                    else s = max(s, abs(delta));
                }
                return value(name.equals("getDistance") ? Math.sqrt(s) : s, result, thrown);
            }
            case "getNorm": case "getL1Norm": case "getLInfNorm": {
                double s = 0;
                for (int i = 0; i < n; i++) {
                    if (name.equals("getNorm")) s += x[i] * x[i];
                    else if (name.equals("getL1Norm")) s += abs(x[i]);
                    else s = max(s, abs(x[i]));
                }
                return value(name.equals("getNorm") ? Math.sqrt(s) : s, result, thrown);
            }
            case "isNaN": case "isInfinite": {
                boolean nan = false, inf = false;
                for (double v : x) { nan |= Double.isNaN(v); inf |= Double.isInfinite(v); }
                return bool(name.equals("isNaN") ? nan : !nan && inf, result, thrown);
            }
            case "equals": {
                Object o = a[1];
                boolean want;
                if (o == a[0]) want = true;
                else if (!(o instanceof RealVector)) want = false;
                else {
                    if (dims[1] != n) return bool(false, result, thrown);
                    double[] z = before[1];
                    boolean onan = false, nan = false;
                    for (double v : z) onan |= Double.isNaN(v);
                    for (double v : x) nan |= Double.isNaN(v);
                    if (z.length != n) want = false;
                    else if (onan) want = nan;
                    else {
                        want = true;
                        for (int i = 0; i < n; i++) if (x[i] != z[i]) want = false;
                    }
                }
                return bool(want, result, thrown);
            }
            case "append": {
                double[] w = new double[n + 1];
                System.arraycopy(x, 0, w, 0, n);
                w[n] = (Double) a[1];
                return fresh(w, a, result, thrown);
            }
            case "getEntry": {
                int i = (Integer) a[1];
                if (i < 0 || i >= n) return throwsExactly(thrown, OUT);
                return value(x[i], result, thrown);
            }
            default: return "no statement for " + entry;
        }
    }

    /** FastMath.abs: the sign bit cleared, NaN payload kept. */
    static double abs(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & Long.MAX_VALUE);
    }

    /** FastMath.max: NaN if either is NaN, +0.0 above -0.0. */
    static double max(double a, double b) {
        if (a > b) return a;
        if (a < b) return b;
        if (a != b) return Double.NaN;
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    static String fresh(double[] w, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof RealVector)) return "must return a RealVector";
        for (Object o : a) {
            if (o == result) return "returned an argument (the result must be a fresh vector)";
            if (o instanceof ArrayRealVector && result instanceof ArrayRealVector
                && ((ArrayRealVector) o).getDataRef() == ((ArrayRealVector) result).getDataRef()) {
                return "shares its elements with an argument (the result must be a fresh vector)";
            }
        }
        return entries(w, (RealVector) result);
    }

    static String self(double[] w, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (result != a[0]) return "must return the receiver itself";
        return entries(w, (RealVector) result);
    }

    static String entries(double[] w, RealVector r) {
        double[] got = r.toArray();
        if (got.length != w.length) return "expected dimension " + w.length + ", got " + got.length;
        for (int i = 0; i < w.length; i++) {
            if (!same(got[i], w[i])) return "at " + i + " expected " + w[i] + ", got " + got[i];
        }
        return null;
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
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
}
