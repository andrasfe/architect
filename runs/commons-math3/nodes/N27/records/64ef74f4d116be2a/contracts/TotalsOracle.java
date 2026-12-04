package examples.math3.w13;

import architect.harness.Oracle;

/**
 * Executable mirror of N28's contract (contracts/Totals.lean), with the folds written out
 * here, independent of the witness. Outside the precondition (not run): a null array, arrays
 * of two lengths, a range outside the array. Empty ranges are inside. Arrays are left as
 * they were.
 */
public final class TotalsOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.descriptive.summary.Totals.";

    private double[][] arrays;

    static boolean inside(double[] x, int b, int l) {
        return b >= 0 && l >= 0 && (long) b + l <= x.length;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        for (Object o : a) if (o == null) return false;
        arrays = new double[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof double[]) arrays[i] = ((double[]) a[i]).clone();
        String name = entry.substring(P.length(), entry.indexOf('('));
        double[] x = (double[]) a[0];
        if (name.equals("weightedSum")) {
            double[] w = (double[]) a[1];
            return x.length == w.length && inside(x, (Integer) a[2], (Integer) a[3]);
        }
        return inside(x, (Integer) a[1], (Integer) a[2]);
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (arrays[i] != null && !sameAll(arrays[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        if (thrown != null) return "threw " + thrown;
        String name = entry.substring(P.length(), entry.indexOf('('));
        double[] x = (double[]) a[0];
        if (name.equals("weightedSum")) {
            double[] w = (double[]) a[1];
            int b = (Integer) a[2], l = (Integer) a[3];
            double s = 0.0;
            for (int i = b; i < b + l; i++) s += x[i] * w[i];
            return value(s, result);
        }
        int b = (Integer) a[1], l = (Integer) a[2];
        switch (name) {
            case "sum": {
                double s = 0.0;
                for (int i = b; i < b + l; i++) s += x[i];
                return value(s, result);
            }
            case "sumSq": {
                double s = 0.0;
                for (int i = b; i < b + l; i++) s += x[i] * x[i];
                return value(s, result);
            }
            case "product": {
                double p = 1.0;
                for (int i = b; i < b + l; i++) p *= x[i];
                return value(p, result);
            }
            case "weightFault": {
                int f = -1;
                boolean pos = false;
                for (int i = b; i < b + l; i++) {
                    if (Double.isNaN(x[i]) || Double.isInfinite(x[i]) || x[i] < 0) { f = i; break; }
                    if (x[i] > 0) pos = true;
                }
                if (f == -1 && !pos) f = -2;
                return result instanceof Integer && (Integer) result == f ? null : "expected " + f + ", got " + result;
            }
            default:
                return "no contract for " + entry;
        }
    }

    static String value(double w, Object result) {
        return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits(w)
            ? null : "expected " + w + ", got " + result;
    }

    static boolean sameAll(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }
}
