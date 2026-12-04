package examples.math3.w16;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.correlation.Covariance;

/**
 * Executable mirror of the root statement R108 (wave W16, statements/R108.lean):
 * Covariance.covariance on two double arrays, bit for bit, computed here independently of
 * the subject: arrays of two lengths, then fewer than two values, give exactly
 * MathIllegalArgumentException; otherwise the two-pass means (Mean's), the running mean of
 * the products of the deviations (r += (dx * dy - r) / (i + 1), from 0), and for the
 * bias-corrected form r * (n / (n - 1)). covariance(x, y) is bias-corrected. Where that
 * running mean leaves the finite doubles although every product of deviations is finite,
 * the class Javadoc's formula, the sum of the products (from 0, left to right) over n - 1 or
 * n, is allowed too (FREE when the result is one of the two).
 *
 * Left open (FREE): the bits of a NaN result (the statement compares doubles as
 * Double.equals; HotSpot may order the operands of + and * either way, which changes a NaN's
 * bits); a null array (the Javadoc does not say; the original throws
 * NullPointerException), the receiver's state, every exception message. Arrays are left as
 * they were.
 *
 * Objects: "cov:" a Covariance with no data.
 */
public final class CovOracle implements Oracle {
    static final String MIAE = "org.apache.commons.math3.exception.MathIllegalArgumentException";

    private double[] bx, by;

    @Override
    public Object object(String name) {
        return name.equals("cov:") ? new Covariance() : null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        bx = a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        by = a[2] instanceof double[] ? ((double[]) a[2]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (bx != null && !sameAll(bx, (double[]) a[1])) return "argument 1 changed";
        if (by != null && !sameAll(by, (double[]) a[2])) return "argument 2 changed";
        if (bx == null || by == null) return Oracle.FREE;
        boolean corrected = a.length < 4 || (Boolean) a[3];
        int n = bx.length;
        if (n != by.length || n < 2) {
            return thrown != null && thrown.getClass().getName().equals(MIAE) ? null
                : "expected " + MIAE + ", got " + (thrown == null ? "a result" : thrown.toString());
        }
        double mx = mean(bx), my = mean(by), r = 0d;
        for (int i = 0; i < n; i++) {
            double dx = bx[i] - mx, dy = by[i] - my;
            r += (dx * dy - r) / (i + 1);
        }
        double w = corrected ? r * ((double) n / (double) (n - 1)) : r;
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        boolean productsFinite = true;
        double s = 0.0;
        for (int i = 0; i < n; i++) {
            double p = (bx[i] - mx) * (by[i] - my);
            productsFinite &= !Double.isInfinite(p) && !Double.isNaN(p);
            s += p;
        }
        if (!Double.isInfinite(w) && !Double.isNaN(w) || !productsFinite) {
            if (!matches(w, result)) return "expected " + w + ", got " + result;
            // the statement compares doubles as Double.equals: which NaN (its bits) is left open
            return Double.isNaN(w) ? Oracle.FREE : null;
        }
        // the running mean overflowed although every product is finite: the class Javadoc's
        // formula (the sum over n - 1 or n) is allowed too
        double f = s / (corrected ? n - 1.0 : n);
        if (matches(w, result) && Double.doubleToLongBits(w) == Double.doubleToLongBits(f)) return null;
        return matches(w, result) || matches(f, result) ? Oracle.FREE : "expected " + w + " or " + f + ", got " + result;
    }

    static boolean matches(double w, Object result) {
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(w);
    }

    /** Mean's two-pass estimate (n > 0). */
    static double mean(double[] x) {
        double s = 0.0;
        for (double v : x) s += v;
        double n = x.length, xbar = s / n, c = 0;
        for (double v : x) c += v - xbar;
        return xbar + (c / n);
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
