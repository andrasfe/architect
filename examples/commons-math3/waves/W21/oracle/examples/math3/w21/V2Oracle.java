package examples.math3.w21;

import architect.harness.Oracle;
import org.apache.commons.math3.geometry.euclidean.twod.Vector2D;

/**
 * Executable mirror of the root statements R120-R124 (wave W21, statements/*.lean):
 * Vector2D norms, sums, products, distances, normalize, equals and hashCode, bit for bit,
 * computed here independently of the subject. Vectors are read only through getX() and
 * getY(); components are compared as Double.equals does (every NaN alike, -0.0 not 0.0).
 *
 * dotProduct and crossProduct are the accurate linear combination of W19 (LinOracle's pairs,
 * copied here); where every factor is finite but that is not, the exact value rounded to a
 * double is allowed too (FREE when the result is one of the two and they differ); for
 * crossProduct on finite points, the Javadoc's formula computed exactly is allowed too. Where the
 * original loses the norm (finite components, not both zero, x*x + y*y infinite or below
 * Double.MIN_NORMAL) getNorm and distance give some double that is not NaN and not below 0,
 * normalize a Vector2D or MathArithmeticException exactly (FREE when met), and getNormSq and
 * distanceSq may also give the exact sum of the squares rounded. hashCode is the original's,
 * or (FREE when they differ) the one of the vector with -0.0 read as +0.0. The vectors among
 * the arguments are left as they were.
 *
 * Objects "v:XBITS,YBITS" (hex raw bits) are made with Vector2D(double, double); "s:TEXT" is
 * the String TEXT. Left open (FREE): a null vector argument (or a Vector that is not a
 * Vector2D), the bits of a NaN (result or component), every exception message.
 */
public final class V2Oracle implements Oracle {
    static final String P = "org.apache.commons.math3.geometry.euclidean.twod.Vector2D.";
    static final String MAE = "org.apache.commons.math3.exception.MathArithmeticException";

    private double[][] before;

    @Override
    public Object object(String name) {
        if (name.startsWith("s:")) return name.substring(2);
        if (!name.startsWith("v:")) return null;
        String[] p = name.substring(2).split(",");
        return new Vector2D(bits(p[0]), bits(p[1]));
    }

    static double bits(String h) {
        return Double.longBitsToDouble(Long.parseUnsignedLong(h, 16));
    }

    static double[] comps(Vector2D v) {
        return new double[] {v.getX(), v.getY()};
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof Vector2D) before[i] = comps((Vector2D) a[i]);
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] == null) continue;
            double[] now = comps((Vector2D) a[i]);
            for (int k = 0; k < 2; k++) if (!same(now[k], before[i][k])) return "argument " + i + " changed";
        }
        String m = entry.substring(P.length());
        String op = m.substring(0, m.indexOf('('));
        double[] t = before[0];
        if (t == null) return Oracle.FREE;
        switch (op) {
            case "getNorm1": return dbl(Math.abs(t[0]) + Math.abs(t[1]), result, thrown);
            case "getNormSq": return sq(t, result, thrown);
            case "getNormInf": return dbl(max(Math.abs(t[0]), Math.abs(t[1])), result, thrown);
            case "getNorm": return lost(t) ? normLike(result, thrown) : dbl(Math.sqrt(normSq(t)), result, thrown);
            case "toArray": {
                if (thrown != null) return "threw " + thrown;
                if (!(result instanceof double[])) return "expected double[], got " + result;
                double[] r = (double[]) result;
                if (r.length != 2) return "expected 2 entries, got " + r.length;
                for (int k = 0; k < 2; k++) if (!same(r[k], t[k])) return "entry " + k + ": expected " + t[k] + ", got " + r[k];
                return anyNaN(r) ? Oracle.FREE : null;
            }
            case "negate": return vec(new double[] {-t[0], -t[1]}, result, thrown);
            case "scalarMultiply": {
                double s = (Double) a[1];
                return vec(new double[] {s * t[0], s * t[1]}, result, thrown);
            }
            case "isNaN": return bool(anyNaN(t), result, thrown);
            case "isInfinite": return bool(!anyNaN(t) && (Double.isInfinite(t[0]) || Double.isInfinite(t[1])), result, thrown);
            case "hashCode": {
                if (thrown != null) return "threw " + thrown;
                int h = hash(t), h0 = hash(new double[] {t[0] + 0.0, t[1] + 0.0});
                if (!(result instanceof Integer)) return "expected " + h + ", got " + result;
                int r = (Integer) result;
                if (h == h0) return r == h ? null : "expected " + h + ", got " + r;
                return r == h || r == h0 ? Oracle.FREE : "expected " + h + " or " + h0 + ", got " + r;
            }
            case "equals": {
                boolean want;
                if (!(a[1] instanceof Vector2D)) want = false;
                else {
                    double[] u = before[1];
                    want = anyNaN(u) ? anyNaN(t) : t[0] == u[0] && t[1] == u[1];
                }
                return bool(want, result, thrown);
            }
            case "normalize": {
                if (lost(t)) {
                    if (thrown != null) return thrown.getClass().getName().equals(MAE) ? Oracle.FREE : "threw " + thrown;
                    return result instanceof Vector2D ? Oracle.FREE : "expected a Vector2D, got " + result;
                }
                double s = Math.sqrt(normSq(t));
                if (s == 0) {
                    return thrown != null && thrown.getClass().getName().equals(MAE) ? null
                        : "expected " + MAE + ", got " + (thrown == null ? result : thrown);
                }
                double i = 1 / s;
                return vec(new double[] {i * t[0], i * t[1]}, result, thrown);
            }
            case "crossProduct": {
                double[] p1 = before[1], p2 = before[2];
                if (p1 == null || p2 == null) return Oracle.FREE;
                String pinned = lin(new double[] {p2[0] - p1[0], -(t[0] - p1[0])}, new double[] {t[1] - p1[1], p2[1] - p1[1]}, result, thrown);
                if (thrown != null || !(result instanceof Double) || !(finite(t[0]) && finite(t[1]) && finite(p1[0]) && finite(p1[1]) && finite(p2[0]) && finite(p2[1]))) return pinned;
                // the Javadoc's formula, computed exactly on the finite points, is allowed too
                double w = pairs(new double[] {p2[0] - p1[0], -(t[0] - p1[0])}, new double[] {t[1] - p1[1], p2[1] - p1[1]});
                double e = crossExact(t, p1, p2), r = (Double) result;
                if (same(e, w)) return pinned;
                return pinned == null || pinned == Oracle.FREE || same(r, e) ? Oracle.FREE : pinned + " (or " + e + ")";
            }
            default: break;
        }
        int vi = m.startsWith(op + "(D") ? 2 : 1;
        double[] u = before[vi];
        if (u == null) return Oracle.FREE;
        switch (op) {
            case "add":
                if (vi == 1) return vec(new double[] {t[0] + u[0], t[1] + u[1]}, result, thrown);
                double fa = (Double) a[1];
                return vec(new double[] {t[0] + fa * u[0], t[1] + fa * u[1]}, result, thrown);
            case "subtract":
                if (vi == 1) return vec(new double[] {t[0] - u[0], t[1] - u[1]}, result, thrown);
                double fs = (Double) a[1];
                return vec(new double[] {t[0] - fs * u[0], t[1] - fs * u[1]}, result, thrown);
            case "dotProduct":
                return lin(new double[] {t[0], t[1]}, new double[] {u[0], u[1]}, result, thrown);
            default: break;
        }
        double[] d = {u[0] - t[0], u[1] - t[1]};
        switch (op) {
            case "distance1": return dbl(Math.abs(d[0]) + Math.abs(d[1]), result, thrown);
            case "distance": return lost(d) ? normLike(result, thrown) : dbl(Math.sqrt(normSq(d)), result, thrown);
            case "distanceInf": return dbl(max(Math.abs(d[0]), Math.abs(d[1])), result, thrown);
            case "distanceSq": return sq(d, result, thrown);
            default: return "unknown entry " + entry;
        }
    }

    static boolean same(double x, double y) {
        return Double.valueOf(x).equals(Double.valueOf(y));
    }

    static boolean finite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }

    static boolean anyNaN(double[] t) {
        for (double d : t) if (Double.isNaN(d)) return true;
        return false;
    }

    static double normSq(double[] t) {
        return t[0] * t[0] + t[1] * t[1];
    }

    /** FastMath.max: NaN when either is NaN, and max(-0.0, +0.0) = +0.0 either way round. */
    static double max(double a, double b) {
        if (a > b) return a;
        if (a < b) return b;
        if (a != b) return Double.NaN;
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    static boolean lost(double[] t) {
        if (!finite(t[0]) || !finite(t[1])) return false;
        if (t[0] == 0 && t[1] == 0) return false;
        double s = normSq(t);
        return !finite(s) || s < Double.MIN_NORMAL;
    }

    static int hash(double[] t) {
        if (anyNaN(t)) return 542;
        return 122 * (76 * h(t[0]) + h(t[1]));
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
        if (thrown != null) return "threw " + thrown + ", expected " + w[0] + "," + w[1];
        if (!(result instanceof Vector2D)) return "expected a Vector2D, got " + result;
        double[] r = comps((Vector2D) result);
        for (int k = 0; k < 2; k++) if (!same(r[k], w[k])) return "component " + k + ": expected " + w[k] + ", got " + r[k];
        return anyNaN(r) ? Oracle.FREE : null;
    }

    static String lin(double[] x, double[] y, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        double r = (Double) result;
        double w = pairs(x, y);
        if (allFinite(x) && allFinite(y) && !finite(w)) {
            double e = exact(x, y);
            if (!same(e, w)) return same(r, w) || same(r, e) ? Oracle.FREE : "expected " + w + " or " + e + ", got " + r;
        }
        if (same(r, w)) return Double.isNaN(w) ? Oracle.FREE : null;
        return "expected " + w + ", got " + r;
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

    /** (p2.x - p1.x)(p3.y - p1.y) - (p2.y - p1.y)(p3.x - p1.x) exactly, rounded to a double. */
    static double crossExact(double[] p3, double[] p1, double[] p2) {
        java.math.BigDecimal x21 = new java.math.BigDecimal(p2[0]).subtract(new java.math.BigDecimal(p1[0]));
        java.math.BigDecimal y31 = new java.math.BigDecimal(p3[1]).subtract(new java.math.BigDecimal(p1[1]));
        java.math.BigDecimal y21 = new java.math.BigDecimal(p2[1]).subtract(new java.math.BigDecimal(p1[1]));
        java.math.BigDecimal x31 = new java.math.BigDecimal(p3[0]).subtract(new java.math.BigDecimal(p1[0]));
        return x21.multiply(y31).subtract(y21.multiply(x31)).doubleValue();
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
            double hv = ph[i], s2 = s + hv, q = s2 - hv;
            se[i] = (hv - (s2 - q)) + (s - q);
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
