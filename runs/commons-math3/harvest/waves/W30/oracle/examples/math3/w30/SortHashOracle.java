package examples.math3.w30;

import architect.harness.Oracle;
import java.util.Arrays;
import org.apache.commons.math3.util.MathArrays.OrderDirection;

/**
 * Executable mirror of the root statements R135 and R136 (wave W30, statements/R135.lean and
 * R136.lean), written out here independently of the subject.
 *
 * sortInPlace: NullArgumentException (exactly) for a null x, then for each y in order
 * NullArgumentException for a null y, DimensionMismatchException for another length (each
 * exactly), with every array unchanged; otherwise x sorted stably by Double.compare
 * (increasing, or decreasing for DECREASING) and every y reordered by the same permutation,
 * bit for bit. FREE: a null yList, a null dir, and an array that occurs twice among x and
 * the list when nothing throws (the original reorders it twice).
 * hash: Double.hashCode of a double; Arrays.hashCode of a double[] (0 for null), the array
 * left as it was.
 */
public final class SortHashOracle implements Oracle {
    static final String X = "org.apache.commons.math3.exception.";

    private double[] x0;
    private double[][] y0;

    @Override
    public Object object(String name) {
        if (name.equals("inc")) return OrderDirection.INCREASING;
        if (name.equals("dec")) return OrderDirection.DECREASING;
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        x0 = a[0] instanceof double[] ? ((double[]) a[0]).clone() : null;
        y0 = null;
        Object yl = a[a.length - 1];
        if (entry.contains("sortInPlace") && yl instanceof double[][]) {
            double[][] ys = (double[][]) yl;
            y0 = new double[ys.length][];
            for (int j = 0; j < ys.length; j++) y0[j] = ys[j] == null ? null : ys[j].clone();
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (entry.contains("hash")) return hash(entry, a, result, thrown);
        boolean inc = true;
        if (a.length == 3) {
            if (a[1] == null) return Oracle.FREE;
            inc = a[1] == OrderDirection.INCREASING;
        }
        Object yl = a[a.length - 1];
        if (x0 == null) return unchanged(a, exactly(X + "NullArgumentException", thrown));
        if (yl == null) return Oracle.FREE;
        double[][] ys = (double[][]) yl;
        for (double[] y : y0) {
            if (y == null) return unchanged(a, exactly(X + "NullArgumentException", thrown));
            if (y.length != x0.length) return unchanged(a, exactly(X + "DimensionMismatchException", thrown));
        }
        for (int j = 0; j < ys.length; j++) {
            if (ys[j] == a[0]) return Oracle.FREE;
            for (int k = 0; k < j; k++) if (ys[k] == ys[j]) return Oracle.FREE;
        }
        if (thrown != null) return "threw " + thrown;
        int n = x0.length;
        Integer[] p = new Integer[n];
        for (int i = 0; i < n; i++) p[i] = i;
        final boolean up = inc;
        Arrays.sort(p, (i, j) -> up ? Double.compare(x0[i], x0[j]) : Double.compare(x0[j], x0[i]));
        double[] x = (double[]) a[0];
        for (int i = 0; i < n; i++) {
            if (bits(x[i]) != bits(x0[p[i]])) return "x[" + i + "] is " + x[i] + ", expected " + x0[p[i]] + " (x now " + Arrays.toString(x) + ")";
        }
        for (int j = 0; j < ys.length; j++) {
            for (int i = 0; i < n; i++) {
                if (bits(ys[j][i]) != bits(y0[j][p[i]])) return "y" + j + "[" + i + "] is " + ys[j][i] + ", expected " + y0[j][p[i]];
            }
        }
        return null;
    }

    String hash(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Integer)) return "expected an int, got " + result;
        int want;
        if (entry.endsWith("hash(D)I")) {
            want = Double.hashCode((Double) a[0]);
        } else {
            if (x0 != null) {
                double[] x = (double[]) a[0];
                for (int i = 0; i < x.length; i++) if (bits(x[i]) != bits(x0[i])) return "the array changed";
            }
            want = Arrays.hashCode(x0);
        }
        return (Integer) result == want ? null : "expected " + want + ", got " + result;
    }

    String unchanged(Object[] a, String verdict) {
        if (x0 != null) {
            double[] x = (double[]) a[0];
            for (int i = 0; i < x.length; i++) if (bits(x[i]) != bits(x0[i])) return "x changed although the call threw";
        }
        Object yl = a[a.length - 1];
        if (yl instanceof double[][]) {
            double[][] ys = (double[][]) yl;
            for (int j = 0; j < ys.length; j++) {
                if (ys[j] == null) continue;
                for (int i = 0; i < ys[j].length; i++) if (bits(ys[j][i]) != bits(y0[j][i])) return "y" + j + " changed although the call threw";
            }
        }
        return verdict;
    }

    static long bits(double d) {
        return Double.doubleToRawLongBits(d);
    }

    static String exactly(String name, Throwable thrown) {
        if (thrown == null) return "expected " + name + ", returned";
        return thrown.getClass().getName().equals(name) ? null : "expected " + name + ", got " + thrown;
    }
}
