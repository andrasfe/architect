package examples.math3.w20;

import architect.harness.Oracle;

/**
 * Executable mirror of N42's contract (contracts/Triples.lean), computed here independently
 * of the witness: the three norms of (x, y, z), the accurate combination of two or three
 * products (the algorithm written out as in LinOracle, W19), and the hash with -0.0 read as
 * +0.0. Every input is inside the precondition. Results compare as Double.equals (every NaN
 * alike).
 */
public final class TriplesOracle implements Oracle {
    @Override
    public boolean admits(String entry, Object[] a) {
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        double[] d = new double[a.length];
        for (int i = 0; i < a.length; i++) d[i] = (Double) a[i];
        String op = entry.substring(entry.lastIndexOf('.') + 1, entry.indexOf('('));
        if (op.equals("hash")) {
            int w = hash(d[0] + 0.0, d[1] + 0.0, d[2] + 0.0);
            return Integer.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
        }
        double w;
        switch (op) {
            case "norm1": w = Math.abs(d[0]) + Math.abs(d[1]) + Math.abs(d[2]); break;
            case "normSq": w = d[0] * d[0] + d[1] * d[1] + d[2] * d[2]; break;
            case "normInf": w = max(max(Math.abs(d[0]), Math.abs(d[1])), Math.abs(d[2])); break;
            case "combine2":
            case "dot3": {
                int n = d.length / 2;
                double[] x = new double[n], y = new double[n];
                for (int i = 0; i < n; i++) { x[i] = d[2 * i]; y[i] = d[2 * i + 1]; }
                w = pairs(x, y);
                break;
            }
            default: return "unknown entry " + entry;
        }
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        return Double.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static int hash(double x, double y, double z) {
        if (Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)) return 642;
        return 643 * (164 * Double.hashCode(x) + 3 * Double.hashCode(y) + Double.hashCode(z));
    }

    static double max(double a, double b) {
        if (Double.isNaN(a) || Double.isNaN(b)) return Double.NaN;
        if (a == b) return (Double.doubleToRawLongBits(a) == 0x8000000000000000L) ? b : a;
        return a > b ? a : b;
    }

    static double hi(double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) & 0xFFFFFFFFF8000000L);
    }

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
