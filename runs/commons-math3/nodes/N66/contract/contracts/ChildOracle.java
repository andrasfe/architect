package examples.math3.w32;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of N66's contract (contracts/Grids.lean), written out here independently of
 * the witness. Outside the preconditions (not run): a null, empty or ragged double[][], a row
 * of length 0, trace of a non-square array, column outside the rows, fill into a matrix of
 * another shape or a null one.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class ChildOracle implements Oracle {
    static final String G = "org.apache.commons.math3.linear.Grids.";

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

    @Override
    public boolean admits(String entry, Object[] a) {
        String n = entry.substring(G.length(), entry.indexOf('('));
        int k = n.equals("fill") ? 1 : 0;
        if (!rect(a[k])) return false;
        double[][] x = (double[][]) a[k];
        x0 = copy(x);
        if (n.equals("trace")) return x.length == x[0].length;
        if (n.equals("column")) return (Integer) a[1] >= 0 && (Integer) a[1] < x[0].length;
        if (n.equals("fill")) {
            if (!(a[0] instanceof RealMatrix)) return false;
            RealMatrix m = (RealMatrix) a[0];
            return m.getRowDimension() == x.length && m.getColumnDimension() == x[0].length;
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        String n = entry.substring(G.length(), entry.indexOf('('));
        int k = n.equals("fill") ? 1 : 0;
        if (!same(x0, (double[][]) a[k])) return "the array argument changed";
        double[][] x = x0;
        int rows = x.length, cols = x[0].length;
        switch (n) {
            case "shifted": case "scaled": case "transposed": {
                double[][] w = n.equals("transposed") ? new double[cols][rows] : new double[rows][cols];
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
                    if (n.equals("transposed")) w[c][r] = x[r][c];
                    else w[r][c] = n.equals("shifted") ? x[r][c] + (Double) a[1] : x[r][c] * (Double) a[1];
                }
                if (!(result instanceof double[][])) return "expected a double[][]";
                double[][] got = (double[][]) result;
                if (got == a[0]) return "not fresh";
                for (double[] g : got) for (double[] s : (double[][]) a[0]) if (g == s) return "shares a row";
                return same(w, got) ? null : "wrong entries";
            }
            case "maxColumnSum": {
                double m = 0;
                for (int c = 0; c < cols; c++) {
                    double s = 0;
                    for (int r = 0; r < rows; r++) s += Math.abs(x[r][c]);
                    m = fmax(m, s);
                }
                return dbl(m, result);
            }
            case "frobenius": {
                double s = 0;
                for (double[] row : x) for (double e : row) s += e * e;
                return dbl(Math.sqrt(s), result);
            }
            case "trace": {
                double t = 0;
                for (int i = 0; i < rows; i++) t += x[i][i];
                return dbl(t, result);
            }
            case "column": {
                int c = (Integer) a[1];
                if (!(result instanceof double[])) return "expected a double[]";
                double[] v = (double[]) result;
                if (v.length != rows) return "wrong length";
                for (double[] s : (double[][]) a[0]) if (v == s) return "shares a row";
                for (int r = 0; r < rows; r++) if (!same(v[r], x[r][c])) return "entry " + r + " wrong";
                return null;
            }
            case "fill": {
                if (result != a[0]) return "must return the matrix it filled";
                RealMatrix m = (RealMatrix) a[0];
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
                    if (!same(m.getEntry(r, c), x[r][c])) return "entry " + r + "," + c + " wrong";
                return null;
            }
            default:
                return "no contract for " + entry;
        }
    }

    static String dbl(double want, Object result) {
        return result instanceof Double && same((Double) result, want) ? null : "expected " + want + ", got " + result;
    }

    static double fmax(double a, double b) {
        if (a > b) return a;
        if (a < b) return b;
        if (a != b) return Double.NaN;
        return Double.doubleToRawLongBits(a) == 0x8000000000000000L ? b : a;
    }

    static boolean same(double a, double b) {
        return Double.valueOf(a).equals(b);
    }

    static boolean same(double[][] a, double[][] b) {
        if (a.length != b.length) return false;
        for (int r = 0; r < a.length; r++) {
            if (a[r].length != b[r].length) return false;
            for (int c = 0; c < a[r].length; c++) if (!same(a[r][c], b[r][c])) return false;
        }
        return true;
    }
}
