package examples.math3.w23;

import architect.harness.Oracle;
import java.util.Arrays;
import org.apache.commons.math3.util.CentralPivotingStrategy;
import org.apache.commons.math3.util.KthSelector;
import org.apache.commons.math3.util.MedianOf3PivotingStrategy;
import org.apache.commons.math3.stat.descriptive.rank.Percentile.EstimationType;
import org.apache.commons.math3.stat.ranking.NaNStrategy;

/**
 * Executable mirror of N48's contract (contracts/Quantiles.lean), with the estimate written
 * out here (PctOracle's), independent of the witness. Outside the precondition (not run): a
 * null array, a slice outside the array, p outside (0, 100] or NaN, an estimation type other
 * than LEGACY, a NaN strategy other than REMOVED, a KthSelector with another pivoting
 * strategy, or the stored data. The array is left as it was.
 *
 * Objects: "leg" and "r1" estimation types LEGACY and R_1, "rem" and "max" NaN strategies
 * REMOVED and MAXIMAL, "ks" a new KthSelector(), "odd" one with central pivoting.
 */
public final class QuantOracle implements Oracle {
    private double[] before;

    @Override
    public Object object(String name) {
        if (name.equals("leg")) return EstimationType.LEGACY;
        if (name.equals("r1")) return EstimationType.R_1;
        if (name.equals("rem")) return NaNStrategy.REMOVED;
        if (name.equals("max")) return NaNStrategy.MAXIMAL;
        if (name.equals("ks")) return new KthSelector();
        if (name.equals("odd")) return new KthSelector(new CentralPivotingStrategy());
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null || a[4] != EstimationType.LEGACY || a[5] != NaNStrategy.REMOVED || (Boolean) a[8]) return false;
        if (a[6] == null || ((KthSelector) a[6]).getPivotingStrategy().getClass() != MedianOf3PivotingStrategy.class) return false;
        double[] x = (double[]) a[0];
        int b = (Integer) a[1], l = (Integer) a[2];
        double p = (Double) a[3];
        if (b < 0 || l < 0 || (long) b + l > x.length || !(p > 0 && p <= 100)) return false;
        before = x.clone();
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double[] x = (double[]) a[0];
        if (!same(before, x)) return "argument 0 changed";
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected a double, got " + result;
        int b = (Integer) a[1], l = (Integer) a[2];
        double p = (Double) a[3], v = (Double) result;
        int k = 0;
        for (int i = b; i < b + l; i++) if (!Double.isNaN(x[i])) k++;
        if (k == 0) return Double.isNaN(v) ? Oracle.FREE : "expected NaN, got " + v;
        double[] ys = new double[k];
        k = 0;
        for (int i = b; i < b + l; i++) if (!Double.isNaN(x[i])) ys[k++] = x[i];
        double w = legacy(p, sorted(ys));
        if (w == 0 && v == 0) return null;
        return Double.valueOf(v).equals(w) ? null : "expected " + w + ", got " + v;
    }

    /** Sorted as Double.compareTo: -0.0 before 0.0, NaN last. */
    static double[] sorted(double[] x) {
        Double[] boxed = new Double[x.length];
        for (int i = 0; i < x.length; i++) boxed[i] = x[i];
        Arrays.sort(boxed, (u, w) -> u.compareTo(w));
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) out[i] = boxed[i];
        return out;
    }

    /** The class Javadoc's LEGACY estimate on the sorted s, in IEEE double. */
    static double legacy(double p, double[] s) {
        int n = s.length;
        double q = p / 100d;
        double pos = Double.compare(q, 0d) == 0 ? 0 : Double.compare(q, 1d) == 0 ? n : q * (n + 1);
        double fpos = Math.floor(pos);
        int intPos = (int) fpos;
        double dif = pos - fpos;
        if (pos < 1) return s[0];
        if (pos >= n) return s[n - 1];
        double lower = s[intPos - 1], upper = s[intPos];
        return lower + dif * (upper - lower);
    }

    static boolean same(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
