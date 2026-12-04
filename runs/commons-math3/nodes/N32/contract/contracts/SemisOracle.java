package examples.math3.w15;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.descriptive.moment.SemiVariance.Direction;

/**
 * Executable mirror of N32's contract (contracts/Semis.lean), with the formulas written out
 * here, independent of the witness. Outside the precondition (not run): a null array or
 * direction, a range outside the array, a mean of an empty range. The array is left as it was.
 *
 * Objects: "up" and "down" the two Directions.
 */
public final class SemisOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.descriptive.moment.Semis.";

    private double[] before;

    @Override
    public Object object(String name) {
        if (name.equals("up")) return Direction.UPSIDE;
        if (name.equals("down")) return Direction.DOWNSIDE;
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        for (Object o : a) if (o == null) return false;
        double[] x = (double[]) a[0];
        before = x.clone();
        boolean mean = entry.startsWith(P + "mean(");
        int b = (Integer) a[mean ? 1 : 4], l = (Integer) a[mean ? 2 : 5];
        return b >= 0 && l >= (mean ? 1 : 0) && (long) b + l <= x.length;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double[] x = (double[]) a[0];
        if (x.length != before.length) return "argument 0 changed";
        for (int i = 0; i < x.length; i++) {
            if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(before[i])) return "argument 0 changed";
        }
        if (thrown != null) return "threw " + thrown;
        double w;
        if (entry.startsWith(P + "mean(")) {
            int b = (Integer) a[1], l = (Integer) a[2];
            double s = 0.0;
            for (int i = b; i < b + l; i++) s += x[i];
            double n = l, xbar = s / n, c = 0;
            for (int i = b; i < b + l; i++) c += x[i] - xbar;
            w = xbar + (c / n);
        } else {
            double m = (Double) a[1];
            boolean up = a[2] == Direction.UPSIDE, corrected = (Boolean) a[3];
            int b = (Integer) a[4], l = (Integer) a[5];
            if (l == 0) w = Double.NaN;
            else if (l == 1) w = 0.0;
            else {
                double s = 0.0;
                for (int i = b; i < b + l; i++) {
                    if (up ? x[i] > m : x[i] < m) s += (x[i] - m) * (x[i] - m);
                }
                w = corrected ? s / (l - 1.0) : s / l;
            }
        }
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(w)
            ? null : "expected " + w + ", got " + result;
    }
}
