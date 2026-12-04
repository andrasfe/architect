package examples.math3.w14;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.rank.Max;
import org.apache.commons.math3.stat.descriptive.rank.Min;

/**
 * Executable mirror of the root statements R103-R104 (wave W14, statements/*.lean): the
 * evaluate methods of Max and Min, bit for bit, on a whole array or a range. The fold is
 * written out here, independently of the subject: start from the first element of the range,
 * skip NaN, and replace the running value by each later value it does not strictly exceed
 * (Max) or is not strictly below (Min), so a tie between 0.0 and -0.0 goes to the later one.
 *
 * Range checks, in order: a null array gives NullArgumentException, a negative begin or
 * length NotPositiveException, a range past the end NumberIsTooLargeException; an empty
 * range gives NaN.
 *
 * In evaluate(values), whose inherited Javadoc describes clear, increment and getResult, a tie
 * between 0.0 and -0.0 may also go to the earlier one, as increment does (from NaN, a value
 * replaces the running one when it is strictly larger (Max) or smaller (Min), or the running
 * one is NaN): FREE when the two answers differ and the result is one of them.
 *
 * Left open (FREE): that tie, a range end past Integer.MAX_VALUE, the receiver's state after
 * the call, every exception message. Arrays are left as they were.
 *
 * Objects: "max:" a Max, "min:" a Min.
 */
public final class ExtremeOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";
    static final String NAE = X + "NullArgumentException", NOTPOS = X + "NotPositiveException",
        TOOLARGE = X + "NumberIsTooLargeException";

    private double[] before;

    @Override
    public Object object(String name) {
        if (name.equals("max:")) return new Max();
        if (name.equals("min:")) return new Min();
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = a[1] instanceof double[] ? ((double[]) a[1]).clone() : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (before != null && !sameAll(before, (double[]) a[1])) return "argument 1 changed";
        boolean whole = !entry.endsWith("II)D");
        double[] v = before;
        if (v == null) return throwsExactly(thrown, NAE);
        int b = whole ? 0 : (Integer) a[2];
        int l = whole ? v.length : (Integer) a[3];
        if (b < 0 || l < 0) return throwsExactly(thrown, NOTPOS);
        if ((long) b + l > Integer.MAX_VALUE) return Oracle.FREE;
        if (b + l > v.length) return throwsExactly(thrown, TOOLARGE);
        if (l == 0) return value(Double.NaN, result, thrown);
        boolean max = a[0] instanceof Max;
        double r = v[b];
        for (int i = b; i < b + l; i++) {
            if (Double.isNaN(v[i])) continue;
            boolean keep = max ? r > v[i] : r < v[i];
            if (!keep) r = v[i];
        }
        if (!whole) return value(r, result, thrown);
        // evaluate(values): the inherited Javadoc describes clear, increment and getResult, which
        // keeps the earlier of two equal zeros; the code's fold keeps the later. Either is allowed.
        double inc = Double.NaN;
        for (int i = b; i < b + l; i++) {
            if ((max ? v[i] > inc : v[i] < inc) || Double.isNaN(inc)) inc = v[i];
        }
        if (Double.doubleToLongBits(inc) == Double.doubleToLongBits(r)) return value(r, result, thrown);
        if (value(r, result, thrown) == null || value(inc, result, thrown) == null) return Oracle.FREE;
        return "expected " + r + " or " + inc + ", got " + (thrown != null ? thrown : result);
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(w)
            ? null : "expected " + w + ", got " + result;
    }

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
