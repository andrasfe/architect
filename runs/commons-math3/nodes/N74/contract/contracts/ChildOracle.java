package examples.math3.w35;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of N74's contract (contracts/Squarings.lean), written out here
 * independently of the witness. Outside the preconditions (not run): a null, empty, ragged or
 * non-square array or p < 0 for power; fill into a matrix of another shape or a null one.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class ChildOracle implements Oracle {
    static final String S = "org.apache.commons.math3.linear.Squarings.";

    private double[][] x0;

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
        for (int r = 0; r < x.length; r++) y[r] = x[r].clone();
        return y;
    }

    static double[][] read(RealMatrix m) {
        double[][] d = new double[m.getRowDimension()][m.getColumnDimension()];
        for (int r = 0; r < d.length; r++) for (int c = 0; c < d[r].length; c++) d[r][c] = m.getEntry(r, c);
        return d;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        boolean fill = entry.startsWith(S + "fill(");
        Object arr = fill ? a[1] : a[0];
        if (!rect(arr)) return false;
        x0 = copy((double[][]) arr);
        if (fill) {
            if (!(a[0] instanceof RealMatrix)) return false;
            RealMatrix m = (RealMatrix) a[0];
            return m.getRowDimension() == x0.length && m.getColumnDimension() == x0[0].length;
        }
        return x0.length == x0[0].length && (Integer) a[1] >= 0;
    }

    static double[][] mul(double[][] x, double[][] y) {
        int n = x.length, k = y.length, m = y[0].length;
        double[][] z = new double[n][m];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < m; c++) {
                double s = 0;
                for (int i = 0; i < k; i++) s += x[r][i] * y[i][c];
                z[r][c] = s;
            }
        return z;
    }

    static double[][] pow(double[][] x, int p) {
        int n = x.length;
        if (p == 0) {
            double[][] e = new double[n][n];
            for (int i = 0; i < n; i++) e[i][i] = 1.0;
            return e;
        }
        if (p == 1) return x;
        int q = p - 1;
        java.util.List<double[][]> sq = new java.util.ArrayList<>();
        sq.add(x);
        for (int i = 1; (q >>> i) != 0; i++) sq.add(mul(sq.get(i - 1), sq.get(i - 1)));
        double[][] r = x;
        for (int i = sq.size() - 1; i >= 0; i--) if ((q >>> i & 1) != 0) r = mul(r, sq.get(i));
        return r;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        boolean fill = entry.startsWith(S + "fill(");
        // fill into another class: the contract says only that it calls out.setEntry for every
        // entry in row-major order, which this mirror does not replay
        if (fill && a[0].getClass() != Array2DRowRealMatrix.class) return Oracle.FREE;
        if (thrown != null) return "threw " + thrown;
        double[][] arr = (double[][]) (fill ? a[1] : a[0]);
        if (!bits(x0, arr)) return "the array argument changed";
        if (fill) {
            if (result != a[0]) return "must return the matrix it filled";
            return same(x0, read((RealMatrix) result)) ? null : "wrong entries";
        }
        if (!(result instanceof double[][])) return "expected double[][]";
        double[][] r = (double[][]) result;
        if (r == arr) return "the result is the argument";
        for (double[] row : r) for (double[] s : arr) if (row == s) return "the result shares a row with the argument";
        return same(pow(x0, (Integer) a[1]), r) ? null : "wrong entries";
    }

    static boolean bits(double[][] a, double[][] b) {
        if (a.length != b.length) return false;
        for (int r = 0; r < a.length; r++) {
            if (b[r] == null || a[r].length != b[r].length) return false;
            for (int c = 0; c < a[r].length; c++)
                if (Double.doubleToRawLongBits(a[r][c]) != Double.doubleToRawLongBits(b[r][c])) return false;
        }
        return true;
    }

    static boolean same(double[][] a, double[][] b) {
        if (a.length != b.length) return false;
        for (int r = 0; r < a.length; r++) {
            if (a[r].length != b[r].length) return false;
            for (int c = 0; c < a[r].length; c++) if (!Double.valueOf(a[r][c]).equals(b[r][c])) return false;
        }
        return true;
    }
}
