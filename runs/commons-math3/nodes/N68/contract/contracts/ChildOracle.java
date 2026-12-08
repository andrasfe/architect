package examples.math3.w33;

import architect.harness.Oracle;
import java.util.Arrays;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of N68's contract (contracts/Blocks.lean), written out here independently
 * of the witness. Outside the preconditions (not run): a null, empty or ragged array, ranges
 * or selections outside it, empty or null selections, a destination with too few rows or a
 * null or short row among its first ones, fill into a matrix of another shape or a null one.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class ChildOracle implements Oracle {
    static final String B = "org.apache.commons.math3.linear.Blocks.";

    private double[][] x0, d0;
    private double[][] dRefs;
    private int[] rs0, cs0;

    @Override
    public Object object(String name) {
        if (!name.startsWith("m:")) return null;
        String[] rows = name.substring(2).split(";");
        double[][] d = new double[rows.length][];
        for (int r = 0; r < rows.length; r++) {
            String[] p = rows[r].split(",");
            d[r] = new double[p.length];
            for (int c = 0; c < p.length; c++) d[r][c] = Double.parseDouble(p[c]);
        }
        return new Array2DRowRealMatrix(d);
    }

    static boolean rect(Object o) {
        if (!(o instanceof double[][])) return false;
        double[][] x = (double[][]) o;
        if (x.length == 0 || x[0] == null || x[0].length == 0) return false;
        for (double[] r : x) if (r == null || r.length != x[0].length) return false;
        return true;
    }

    static double[][] copy(double[][] x) {
        double[][] y = new double[x.length][];
        for (int r = 0; r < x.length; r++) y[r] = x[r] == null ? null : x[r].clone();
        return y;
    }

    static boolean in(int i, int n) {
        return i >= 0 && i < n;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        String n = entry.substring(B.length(), entry.indexOf('('));
        int k = n.equals("fill") ? 1 : 0;
        if (!rect(a[k])) return false;
        double[][] x = (double[][]) a[k];
        x0 = copy(x);
        int rows = x.length, cols = x[0].length;
        switch (n) {
            case "range": {
                int r0 = (Integer) a[1], r1 = (Integer) a[2], c0 = (Integer) a[3], c1 = (Integer) a[4];
                return in(r0, rows) && in(r1, rows) && r0 <= r1 && in(c0, cols) && in(c1, cols) && c0 <= c1;
            }
            case "pick": {
                if (!(a[1] instanceof int[]) || !(a[2] instanceof int[])) return false;
                int[] rs = (int[]) a[1], cs = (int[]) a[2];
                if (rs.length == 0 || cs.length == 0) return false;
                for (int r : rs) if (!in(r, rows)) return false;
                for (int c : cs) if (!in(c, cols)) return false;
                rs0 = rs.clone();
                cs0 = cs.clone();
                return true;
            }
            case "copyInto": {
                if (!(a[1] instanceof double[][])) return false;
                double[][] d = (double[][]) a[1];
                if (d.length < rows) return false;
                for (int i = 0; i < rows; i++) if (d[i] == null || d[i].length < cols) return false;
                d0 = copy(d);
                dRefs = d.clone();
                return true;
            }
            case "fill": {
                if (!(a[0] instanceof RealMatrix)) return false;
                RealMatrix m = (RealMatrix) a[0];
                return m.getRowDimension() == rows && m.getColumnDimension() == cols;
            }
            default:
                return true;
        }
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        String n = entry.substring(B.length(), entry.indexOf('('));
        int k = n.equals("fill") ? 1 : 0;
        if (!same(x0, (double[][]) a[k])) return "the array argument changed";
        double[][] x = x0;
        switch (n) {
            case "range": case "pick": {
                double[][] w;
                if (n.equals("range")) {
                    int r0 = (Integer) a[1], r1 = (Integer) a[2], c0 = (Integer) a[3], c1 = (Integer) a[4];
                    w = new double[r1 - r0 + 1][c1 - c0 + 1];
                    for (int r = r0; r <= r1; r++) for (int c = c0; c <= c1; c++) w[r - r0][c - c0] = x[r][c];
                } else {
                    if (!Arrays.equals(rs0, (int[]) a[1]) || !Arrays.equals(cs0, (int[]) a[2])) return "a selection changed";
                    w = new double[rs0.length][cs0.length];
                    for (int i = 0; i < rs0.length; i++) for (int j = 0; j < cs0.length; j++) w[i][j] = x[rs0[i]][cs0[j]];
                }
                if (!(result instanceof double[][])) return "expected a double[][]";
                double[][] got = (double[][]) result;
                if (got == a[0]) return "not fresh";
                for (double[] g : got) for (double[] s : (double[][]) a[0]) if (g == s) return "shares a row";
                return same(w, got) ? null : "wrong entries";
            }
            case "copyInto": {
                double[][] d = (double[][]) a[1];
                java.util.IdentityHashMap<double[], double[]> want = new java.util.IdentityHashMap<>();
                for (int i = 0; i < dRefs.length; i++) if (dRefs[i] != null && !want.containsKey(dRefs[i])) want.put(dRefs[i], d0[i].clone());
                for (int i = 0; i < x.length; i++) for (int j = 0; j < x[i].length; j++) want.get(dRefs[i])[j] = x[i][j];
                for (int i = 0; i < d.length; i++) {
                    if (d[i] != dRefs[i]) return "destination row " + i + " replaced";
                    if (d[i] != null && !same(new double[][] {want.get(d[i])}, new double[][] {d[i]})) return "destination row " + i + " wrong";
                }
                return result == null ? null : "expected no result";
            }
            case "fill": {
                if (result != a[0]) return "must return the matrix it filled";
                RealMatrix m = (RealMatrix) a[0];
                for (int r = 0; r < x.length; r++) for (int c = 0; c < x[r].length; c++)
                    if (!Double.valueOf(m.getEntry(r, c)).equals(x[r][c])) return "entry " + r + "," + c + " wrong";
                return null;
            }
            default:
                return "no contract for " + entry;
        }
    }

    static boolean same(double[][] a, double[][] b) {
        if (a.length != b.length) return false;
        for (int r = 0; r < a.length; r++) {
            if (a[r] == null || b[r] == null) {
                if (a[r] != b[r]) return false;
                continue;
            }
            if (a[r].length != b[r].length) return false;
            for (int c = 0; c < a[r].length; c++) if (Double.doubleToRawLongBits(a[r][c]) != Double.doubleToRawLongBits(b[r][c])) return false;
        }
        return true;
    }
}
