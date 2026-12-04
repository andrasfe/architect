package examples.math3.w20;

import architect.harness.Oracle;
import org.apache.commons.math3.geometry.euclidean.threed.Vector3D;

/**
 * Executable mirror of the root statements R115-R119 (wave W20, statements/*.lean):
 * Vector3D norms, sums, products, distances, normalize, equals and hashCode, bit for bit,
 * computed here independently of the subject. Vectors are read only through getX(), getY()
 * and getZ(); components are compared as Double.equals does (every NaN alike, -0.0 not 0.0).
 *
 * dotProduct, crossProduct and add/subtract(factor, v) are the accurate linear combination
 * of W19 (LinOracle's pairs, copied here); where every factor is finite but that is not, the
 * exact value rounded to a double is allowed too (FREE when the result is one of the two and
 * they differ). Where the original loses the norm (Lost: finite components, not all zero,
 * x*x + y*y + z*z infinite or below Double.MIN_NORMAL) getNorm and distance give some double
 * that is not NaN and not below 0, normalize a Vector3D or MathArithmeticException exactly
 * (FREE when met), and getNormSq and distanceSq may also give the exact sum of the squares
 * rounded. The vectors among the arguments are left as they were.
 * hashCode is the original's, or (FREE when they differ) the one of the vector with -0.0
 * components read as +0.0.
 *
 * Objects "v:XBITS,YBITS,ZBITS" (hex raw bits) are made with Vector3D(double, double, double);
 * "s:TEXT" is the String TEXT (an object that is not a Vector3D). Left open (FREE): a null
 * vector argument (or a Vector that is not a Vector3D), the bits of a NaN (result or
 * component), every exception message.
 */
public final class V3Oracle implements Oracle {
    static final String P = "org.apache.commons.math3.geometry.euclidean.threed.Vector3D.";
    static final String MAE = "org.apache.commons.math3.exception.MathArithmeticException";

    private double[][] before;

    @Override
    public Object object(String name) {
        if (name.startsWith("s:")) return name.substring(2);
        if (!name.startsWith("v:")) return null;
        String[] p = name.substring(2).split(",");
        return new Vector3D(bits(p[0]), bits(p[1]), bits(p[2]));
    }

    static double bits(String h) {
        return Double.longBitsToDouble(Long.parseUnsignedLong(h, 16));
    }

    static double[] comps(Vector3D v) {
        return new double[] {v.getX(), v.getY(), v.getZ()};
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof Vector3D) before[i] = comps((Vector3D) a[i]);
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] == null) continue;
            double[] now = comps((Vector3D) a[i]);
            for (int k = 0; k < 3; k++) if (!same(now[k], before[i][k])) return "argument " + i + " changed";
        }
        String m = entry.substring(P.length());
        String op = m.substring(0, m.indexOf('('));
        boolean stat = m.startsWith(op + "(Lorg/apache/commons/math3/geometry/euclidean/threed/Vector3D;Lorg");
        // receiver t (or v1 for the static forms) and the vector argument u (v2), if any
        double[] t = before[0];
        if (t == null) return Oracle.FREE;
        switch (op) {
            case "getNorm1": return dbl(norm1(t), result, thrown);
            case "getNormSq": return sq(t, result, thrown);
            case "getNormInf": return dbl(normInf(t), result, thrown);
            case "getNorm": return lost(t) ? normLike(result, thrown) : dbl(Math.sqrt(normSq(t)), result, thrown);
            case "toArray": {
                if (thrown != null) return "threw " + thrown;
                if (!(result instanceof double[])) return "expected double[], got " + result;
                double[] r = (double[]) result;
                if (r.length != 3) return "expected 3 entries, got " + r.length;
                for (int k = 0; k < 3; k++) if (!same(r[k], t[k])) return "entry " + k + ": expected " + t[k] + ", got " + r[k];
                return anyNaN(r) ? Oracle.FREE : null;
            }
            case "negate": return vec(new double[] {-t[0], -t[1], -t[2]}, result, thrown);
            case "scalarMultiply": {
                double s = (Double) a[1];
                return vec(new double[] {s * t[0], s * t[1], s * t[2]}, result, thrown);
            }
            case "isNaN": return bool(anyNaN(t), result, thrown);
            case "isInfinite": return bool(!anyNaN(t) && anyInf(t), result, thrown);
            case "hashCode": {
                if (thrown != null) return "threw " + thrown;
                int h = hash(t), h0 = hash(new double[] {t[0] + 0.0, t[1] + 0.0, t[2] + 0.0});
                if (!(result instanceof Integer)) return "expected " + h + ", got " + result;
                int r = (Integer) result;
                if (h == h0) return r == h ? null : "expected " + h + ", got " + r;
                return r == h || r == h0 ? Oracle.FREE : "expected " + h + " or " + h0 + ", got " + r;
            }
            case "equals": {
                if (thrown != null) return "threw " + thrown;
                boolean want;
                if (!(a[1] instanceof Vector3D)) want = false;
                else {
                    double[] u = before[1];
                    want = anyNaN(u) ? anyNaN(t) : t[0] == u[0] && t[1] == u[1] && t[2] == u[2];
                }
                return bool(want, result, thrown);
            }
            case "normalize": {
                if (lost(t)) {
                    // the original loses the norm: a Vector3D, or MathArithmeticException exactly
                    if (thrown != null) return thrown.getClass().getName().equals(MAE) ? Oracle.FREE : "threw " + thrown;
                    return result instanceof Vector3D ? Oracle.FREE : "expected a Vector3D, got " + result;
                }
                double s = Math.sqrt(normSq(t));
                if (s == 0) {
                    return thrown != null && thrown.getClass().getName().equals(MAE) ? null
                        : "expected " + MAE + ", got " + (thrown == null ? result : thrown);
                }
                double i = 1 / s;
                return vec(new double[] {i * t[0], i * t[1], i * t[2]}, result, thrown);
            }
            default: break;
        }
        // the remaining entries take a vector (and add/subtract(factor, v) a factor first)
        int vi = m.startsWith(op + "(D") ? 2 : 1;
        double[] u = before[vi];
        if (u == null) return Oracle.FREE;
        switch (op) {
            case "add":
                if (vi == 1) return vec(new double[] {t[0] + u[0], t[1] + u[1], t[2] + u[2]}, result, thrown);
                return lin3(scaled(t, (Double) a[1], u), result, thrown);
            case "subtract":
                if (vi == 1) return vec(new double[] {t[0] - u[0], t[1] - u[1], t[2] - u[2]}, result, thrown);
                return lin3(scaled(t, -(Double) a[1], u), result, thrown);
            case "dotProduct":
                return lin(new double[] {t[0], t[1], t[2]}, new double[] {u[0], u[1], u[2]}, result, thrown);
            case "crossProduct":
                return lin3(new double[][][] {
                    {{t[1], -t[2]}, {u[2], u[1]}},
                    {{t[2], -t[0]}, {u[0], u[2]}},
                    {{t[0], -t[1]}, {u[1], u[0]}}}, result, thrown);
            default: break;
        }
        double[] d = {u[0] - t[0], u[1] - t[1], u[2] - t[2]};
        switch (op) {
            case "distance1": return dbl(norm1(d), result, thrown);
            case "distance": return lost(d) ? normLike(result, thrown) : dbl(Math.sqrt(normSq(d)), result, thrown);
            case "distanceInf": return dbl(normInf(d), result, thrown);
            case "distanceSq": return sq(d, result, thrown);
            default: return "unknown entry " + entry + (stat ? " (static)" : "");
        }
    }

    /** {{1, f}, {t_k, u_k}} for each component k. */
    static double[][][] scaled(double[] t, double f, double[] u) {
        double[][][] r = new double[3][][];
        for (int k = 0; k < 3; k++) r[k] = new double[][] {{1, f}, {t[k], u[k]}};
        return r;
    }

    static boolean same(double x, double y) {
        return Double.valueOf(x).equals(Double.valueOf(y));
    }

    static boolean finite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }

    static boolean anyNaN(double[] t) {
        return Double.isNaN(t[0]) || Double.isNaN(t[1]) || Double.isNaN(t[2]);
    }

    static boolean anyInf(double[] t) {
        return Double.isInfinite(t[0]) || Double.isInfinite(t[1]) || Double.isInfinite(t[2]);
    }

    static double norm1(double[] t) {
        return Math.abs(t[0]) + Math.abs(t[1]) + Math.abs(t[2]);
    }

    static double normSq(double[] t) {
        return t[0] * t[0] + t[1] * t[1] + t[2] * t[2];
    }

    /** FastMath.max: NaN when either is NaN, and max(-0.0, +0.0) = +0.0 either way round. */
    static double max(double a, double b) {
        if (a > b) return a;
        if (a < b) return b;
        if (a != b) return Double.NaN;
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    static double normInf(double[] t) {
        return max(max(Math.abs(t[0]), Math.abs(t[1])), Math.abs(t[2]));
    }

    static boolean lost(double[] t) {
        if (!finite(t[0]) || !finite(t[1]) || !finite(t[2])) return false;
        if (t[0] == 0 && t[1] == 0 && t[2] == 0) return false;
        double s = normSq(t);
        return !finite(s) || s < Double.MIN_NORMAL;
    }

    static int hash(double[] t) {
        if (anyNaN(t)) return 642;
        return 643 * (164 * h(t[0]) + 3 * h(t[1]) + h(t[2]));
    }

    static int h(double d) {
        long b = Double.doubleToLongBits(d);
        return (int) (b ^ (b >>> 32));
    }

    /** Where the original loses the norm: a double that is not NaN and not below 0 (FREE). */
    static String normLike(Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double r = (Double) result;
        return !Double.isNaN(r) && !(r < 0) ? Oracle.FREE : "expected a double >= 0, got " + r;
    }

    static String sq(double[] t, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        double w = normSq(t);
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (lost(t)) {
            double e = exact(t, t);
            if (!same(e, w)) return same(r, w) || same(r, e) ? Oracle.FREE : "expected " + w + " or " + e + ", got " + r;
        }
        if (same(r, w)) return Double.isNaN(w) ? Oracle.FREE : null;
        return "expected " + w + ", got " + r;
    }

    static String dbl(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double) || !same((Double) result, w)) return "expected " + w + ", got " + result;
        return Double.isNaN(w) ? Oracle.FREE : null;
    }

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static String vec(double[] w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w[0] + "," + w[1] + "," + w[2];
        if (!(result instanceof Vector3D)) return "expected a Vector3D, got " + result;
        double[] r = comps((Vector3D) result);
        for (int k = 0; k < 3; k++) if (!same(r[k], w[k])) return "component " + k + ": expected " + w[k] + ", got " + r[k];
        return anyNaN(r) ? Oracle.FREE : null;
    }

    /** One accurate combination: null if pinned and met, FREE if met where two values are allowed (or NaN), else a reason. */
    static String linVal(double[] x, double[] y, double r) {
        double w = pairs(x, y);
        if (allFinite(x) && allFinite(y) && !finite(w)) {
            double e = exact(x, y);
            if (!same(e, w)) return same(r, w) || same(r, e) ? Oracle.FREE : "expected " + w + " or " + e + ", got " + r;
        }
        if (same(r, w)) return Double.isNaN(w) ? Oracle.FREE : null;
        return "expected " + w + ", got " + r;
    }

    static String lin(double[] x, double[] y, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        return linVal(x, y, (Double) result);
    }

    /** A vector whose component k is the combination of the factors c[k][0] and c[k][1]. */
    static String lin3(double[][][] c, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Vector3D)) return "expected a Vector3D, got " + result;
        double[] r = comps((Vector3D) result);
        boolean free = false;
        for (int k = 0; k < 3; k++) {
            String s = linVal(c[k][0], c[k][1], r[k]);
            if (s == Oracle.FREE) free = true;
            else if (s != null) return "component " + k + ": " + s;
        }
        return free ? Oracle.FREE : null;
    }

    static boolean allFinite(double[] v) {
        for (double d : v) if (!finite(d)) return false;
        return true;
    }

    /** The exact sum of the products of finite factors, rounded to the nearest double. */
    static double exact(double[] x, double[] y) {
        java.math.BigDecimal s = java.math.BigDecimal.ZERO;
        for (int i = 0; i < x.length; i++) s = s.add(new java.math.BigDecimal(x[i]).multiply(new java.math.BigDecimal(y[i])));
        return s.doubleValue();
    }

    static double hi(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0xFFFFFFFFF8000000L);
    }

    /** MathArrays.linearCombination on the pairs (x[i], y[i]), as LinOracle (W19) computes it. */
    static double pairs(double[] x, double[] y) {
        int n = x.length;
        double[] ph = new double[n], pl = new double[n];
        for (int i = 0; i < n; i++) {
            double ah = hi(x[i]), al = x[i] - ah, bh = hi(y[i]), bl = y[i] - bh;
            ph[i] = x[i] * y[i];
            pl[i] = al * bl - (((ph[i] - ah * bh) - al * bh) - ah * bl);
        }
        double s = ph[0];
        double[] se = new double[n];
        for (int i = 1; i < n; i++) {
            double h = ph[i], s2 = s + h, q = s2 - h;
            se[i] = (h - (s2 - q)) + (s - q);
            s = s2;
        }
        double low = pl[0];
        for (int i = 1; i < n; i++) low += pl[i];
        for (int i = 1; i < n; i++) low += se[i];
        double r = s + low;
        if (Double.isNaN(r)) {
            r = x[0] * y[0];
            for (int i = 1; i < n; i++) r += x[i] * y[i];
        }
        return r;
    }
}
