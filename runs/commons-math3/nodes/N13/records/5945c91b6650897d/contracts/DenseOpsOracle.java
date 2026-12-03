package examples.math3.w6;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.OpenMapRealVector;
import org.apache.commons.math3.linear.RealVector;

/**
 * Executable mirror of N14's contract (contracts/DenseOps.lean): element-wise results in
 * fresh arrays, in-place updates of the first array, and left-to-right folds, bit for bit,
 * for non-null arrays of the same length; elements(v) returns a fresh array of v's
 * getEntry values. Only the in-place operations may change an
 * array, and only their first one (combineInto's x). Nothing is promised outside that.
 */
public final class DenseOpsOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.DenseOps.";

    private double[][] before;

    /** "v:x1,x2,..." an ArrayRealVector, "s:x1,x2,..." an OpenMapRealVector. */
    @Override
    public Object object(String name) {
        if (name.length() < 2 || name.charAt(1) != ':') return null;
        String body = name.substring(2);
        String[] p = body.isEmpty() ? new String[0] : body.split(",");
        double[] d = new double[p.length];
        for (int i = 0; i < p.length; i++) d[i] = Double.parseDouble(p[i]);
        if (name.charAt(0) == 'v') return new ArrayRealVector(d);
        if (name.charAt(0) == 's') return new OpenMapRealVector(d);
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        int len = -1;
        for (int i = 0; i < a.length; i++) {
            if (a[i] == null) return false;
            if (a[i] instanceof double[]) {
                before[i] = ((double[]) a[i]).clone();
                if (len >= 0 && before[i].length != len) return false;
                len = before[i].length;
            }
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        String name = entry.substring(P.length(), entry.indexOf('('));
        if (name.equals("elements")) {
            RealVector v = (RealVector) a[0];
            int n = v.getDimension();
            double[] w = new double[n];
            for (int i = 0; i < n; i++) w[i] = v.getEntry(i);
            if (!(result instanceof double[])) return "must return a double[]";
            if (v instanceof ArrayRealVector && result == ((ArrayRealVector) v).getDataRef()) return "must return a fresh array";
            return array(w, (double[]) result);
        }
        boolean inPlace = name.endsWith("InPlace") || name.equals("combineInto");
        int written = name.equals("combineInto") ? 1 : 0;
        for (int i = 0; i < a.length; i++) {
            if (before[i] != null && !(inPlace && i == written) && !sameAll(before[i], (double[]) a[i])) {
                return "argument " + i + " changed";
            }
        }
        if (name.equals("combination") || name.equals("combineInto")) {
            double ca = (Double) a[0], cb = (Double) a[2];
            double[] x = before[1], y = before[3];
            double[] w = new double[x.length];
            for (int i = 0; i < x.length; i++) w[i] = ca * x[i] + cb * y[i];
            return name.equals("combination") ? fresh(w, a, result) : array(w, (double[]) a[1]);
        }
        double[] x = before[0];
        int n = x.length;
        if (inPlace) {
            double d = (Double) a[1];
            double[] w = new double[n];
            for (int i = 0; i < n; i++) {
                w[i] = name.startsWith("add") ? x[i] + d : name.startsWith("subtract") ? x[i] - d
                    : name.startsWith("multiply") ? x[i] * d : x[i] / d;
            }
            return array(w, (double[]) a[0]);
        }
        double[] y = before.length > 1 ? before[1] : null;
        switch (name) {
            case "sum": case "difference": case "product": case "quotient": {
                double[] w = new double[n];
                for (int i = 0; i < n; i++) {
                    w[i] = name.equals("sum") ? x[i] + y[i] : name.equals("difference") ? x[i] - y[i]
                        : name.equals("product") ? x[i] * y[i] : x[i] / y[i];
                }
                return fresh(w, a, result);
            }
            case "dot": { double s = 0; for (int i = 0; i < n; i++) s += x[i] * y[i]; return value(s, result, null); }
            case "norm": case "l1Norm": case "lInfNorm": case "distance": case "l1Distance": case "lInfDistance": {
                double s = 0;
                for (int i = 0; i < n; i++) {
                    double v = y == null ? x[i] : x[i] - y[i];
                    if (name.startsWith("l1")) s += abs(v);
                    else if (name.startsWith("lInf")) s = max(s, abs(v));
                    else s += v * v;
                }
                return value(name.equals("norm") || name.equals("distance") ? Math.sqrt(s) : s, result, null);
            }
            case "hasNaN": case "hasInfinite": {
                boolean w = false;
                for (double v : x) w |= name.equals("hasNaN") ? Double.isNaN(v) : Double.isInfinite(v);
                return bool(w, result, null);
            }
            case "sameValues": {
                boolean w = true;
                for (int i = 0; i < n; i++) if (x[i] != y[i]) w = false;
                return bool(w, result, null);
            }
            default: return "no contract for " + entry;
        }
    }

    static String fresh(double[] w, Object[] a, Object result) {
        if (!(result instanceof double[])) return "must return a double[]";
        for (Object o : a) if (o == result) return "returned an argument (the result must be a fresh array)";
        return array(w, (double[]) result);
    }

    static String array(double[] w, double[] got) {
        if (got.length != w.length) return "expected length " + w.length + ", got " + got.length;
        for (int i = 0; i < w.length; i++) {
            if (!same(got[i], w[i])) return "at " + i + " expected " + w[i] + ", got " + got[i];
        }
        return null;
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

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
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
