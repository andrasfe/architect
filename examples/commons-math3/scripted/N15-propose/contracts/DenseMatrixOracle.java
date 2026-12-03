package examples.math3.w7;

import architect.harness.Oracle;

/**
 * Executable mirror of N16's contract (contracts/DenseMatrix.lean): for row arrays of the
 * stated shape (x: rows rows of exactly cols entries, y: inner x cols for product, v of the
 * matching length), fresh results of the element-wise sums and differences, the products with
 * left-to-right sums from 0, and the copy, bit for bit (as Double.equals); no argument
 * changes and no result row is an argument's row. Nothing is promised for other shapes.
 */
public final class DenseMatrixOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.DenseMatrix.";

    private Object[] before;

    /** rows x cols; a matrix with no data (rows 0) may be null, as the glue passes it. */
    static boolean shape(Object o, int rows, int cols) {
        if (o == null) return rows == 0;
        if (!(o instanceof double[][])) return false;
        double[][] x = (double[][]) o;
        if (x.length != rows) return false;
        for (double[] r : x) if (r == null || r.length != cols) return false;
        return true;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        String name = entry.substring(P.length(), entry.indexOf('('));
        before = new Object[a.length];
        for (int i = 0; i < a.length; i++) {
            if (a[i] instanceof double[][]) {
                double[][] x = (double[][]) a[i], c = new double[x.length][];
                for (int r = 0; r < x.length; r++) c[r] = x[r] == null ? null : x[r].clone();
                before[i] = c;
            } else if (a[i] instanceof double[]) {
                before[i] = ((double[]) a[i]).clone();
            }
        }
        switch (name) {
            case "sum": case "difference": {
                int rows = (Integer) a[2], cols = (Integer) a[3];
                return shape(a[0], rows, cols) && shape(a[1], rows, cols);
            }
            case "product": {
                int rows = (Integer) a[2], inner = (Integer) a[3], cols = (Integer) a[4];
                return shape(a[0], rows, inner) && shape(a[1], inner, cols);
            }
            case "operate": case "preMultiply": {
                int rows = (Integer) a[2], cols = (Integer) a[3];
                return shape(a[0], rows, cols) && a[1] instanceof double[]
                    && ((double[]) a[1]).length == (name.equals("operate") ? cols : rows);
            }
            case "copy": return shape(a[0], (Integer) a[1], (Integer) a[2]);
            default: return false;
        }
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        for (int i = 0; i < a.length; i++) {
            if (before[i] instanceof double[][] && !sameAll((double[][]) before[i], (double[][]) a[i])) return "argument " + i + " changed";
            if (before[i] instanceof double[] && !sameRow((double[]) before[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        String name = entry.substring(P.length(), entry.indexOf('('));
        double[][] x = before[0] == null ? new double[0][] : (double[][]) before[0];
        switch (name) {
            case "sum": case "difference": {
                double[][] y = (double[][]) before[1];
                int rows = (Integer) a[2], cols = (Integer) a[3];
                if (y == null) y = new double[0][];
                double[][] w = new double[rows][cols];
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) w[r][c] = name.equals("sum") ? x[r][c] + y[r][c] : x[r][c] - y[r][c];
                return fresh(w, a, result);
            }
            case "product": {
                double[][] y = (double[][]) before[1];
                int rows = (Integer) a[2], inner = (Integer) a[3], cols = (Integer) a[4];
                if (y == null) y = new double[0][];
                double[][] w = new double[rows][cols];
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
                    double s = 0;
                    for (int i = 0; i < inner; i++) s += x[r][i] * y[i][c];
                    w[r][c] = s;
                }
                return fresh(w, a, result);
            }
            case "operate": case "preMultiply": {
                double[] v = (double[]) before[1];
                int rows = (Integer) a[2], cols = (Integer) a[3];
                boolean op = name.equals("operate");
                double[] w = new double[op ? rows : cols];
                for (int k = 0; k < w.length; k++) {
                    double s = 0;
                    if (op) for (int i = 0; i < cols; i++) s += x[k][i] * v[i];
                    else for (int i = 0; i < rows; i++) s += x[i][k] * v[i];
                    w[k] = s;
                }
                if (!(result instanceof double[]) || result == a[1]) return "must return a fresh double[]";
                return sameCanon(w, (double[]) result) ? null : "expected other values";
            }
            case "copy": return fresh(x, a, result);
            default: return "no contract for " + entry;
        }
    }

    static String fresh(double[][] w, Object[] a, Object result) {
        if (!(result instanceof double[][])) return "must return a double[][]";
        double[][] got = (double[][]) result;
        for (Object o : a) {
            if (o == result) return "returned an argument";
            if (o instanceof double[][]) for (double[] p : (double[][]) o) for (double[] q : got) if (p == q) return "shares a row with an argument";
        }
        if (got.length != w.length) return "expected " + w.length + " rows";
        for (int r = 0; r < w.length; r++) if (!sameCanon(w[r], got[r])) return "row " + r + " differs";
        return null;
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }

    static boolean sameCanon(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!same(x[i], y[i])) return false;
        return true;
    }

    static boolean sameRow(double[] x, double[] y) {
        if (x == null || y == null) return x == y;
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (Double.doubleToRawLongBits(x[i]) != Double.doubleToRawLongBits(y[i])) return false;
        return true;
    }

    static boolean sameAll(double[][] x, double[][] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!sameRow(x[i], y[i])) return false;
        return true;
    }
}
