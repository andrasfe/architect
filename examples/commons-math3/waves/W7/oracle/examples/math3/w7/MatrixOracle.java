package examples.math3.w7;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of the root statements R60-R65 (wave W7, statements/*.lean): the dense
 * matrix Array2DRowRealMatrix in IEEE double, bit for bit. Matrices are read only through
 * getRowDimension(), getColumnDimension() and getEntry(r, c). Each statement gives the shape
 * check (MatrixDimensionMismatchException for add and subtract, DimensionMismatchException
 * for multiply, operate and preMultiply, OutOfRangeException for a row, then a column,
 * outside the matrix) and the formula: element-wise results, and left-to-right sums from 0
 * for products. Results are fresh: a new matrix whose rows are shared with no argument, a
 * new array. Arguments are left as they were; setEntry, addToEntry and multiplyEntry change
 * exactly the one entry.
 *
 * Left open (FREE): a null matrix or array operand (the Javadoc does not cover it; the code
 * throws a NullPointerException), a matrix with no data (from the no-argument constructor), and
 * every exception message.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class MatrixOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.Array2DRowRealMatrix.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String DIM = X + "DimensionMismatchException", OUT = X + "OutOfRangeException",
        MDIM = "org.apache.commons.math3.linear.MatrixDimensionMismatchException";

    private double[][][] before;
    private double[][] arrays;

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

    static double[][] read(RealMatrix m) {
        double[][] d = new double[m.getRowDimension()][m.getColumnDimension()];
        for (int r = 0; r < d.length; r++) for (int c = 0; c < d[r].length; c++) d[r][c] = m.getEntry(r, c);
        return d;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new double[a.length][][];
        arrays = new double[a.length][];
        for (int i = 0; i < a.length; i++) {
            if (a[i] instanceof RealMatrix) before[i] = read((RealMatrix) a[i]);
            if (a[i] instanceof double[]) arrays[i] = ((double[]) a[i]).clone();
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('('));
        boolean writes = name.equals("setEntry") || name.equals("addToEntry") || name.equals("multiplyEntry");
        for (int i = 0; i < a.length; i++) {
            if (i == 0 && writes && thrown == null) continue;
            if (before[i] != null && !sameAll(before[i], read((RealMatrix) a[i]))) return "argument " + i + " changed";
            if (arrays[i] != null && !sameRow(arrays[i], (double[]) a[i])) return "argument " + i + " changed";
        }
        double[][] x = before[0];
        if (x.length == 0) return Oracle.FREE;     // a matrix with no data: outside the roots (Mat.lean's Mv)
        int rows = x.length, cols = x[0].length;
        switch (name) {
            case "add": case "subtract": {
                if (a[1] == null) return Oracle.FREE;
                double[][] y = before[1];
                if (y.length == 0) return Oracle.FREE;
                if (y.length != rows || y[0].length != cols) return throwsExactly(thrown, MDIM);
                double[][] w = new double[rows][cols];
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) w[r][c] = name.equals("add") ? x[r][c] + y[r][c] : x[r][c] - y[r][c];
                return freshMatrix(w, a, result, thrown);
            }
            case "multiply": {
                if (a[1] == null) return Oracle.FREE;
                double[][] y = before[1];
                if (y.length == 0) return Oracle.FREE;
                if (cols != y.length) return throwsExactly(thrown, DIM);
                int n = y[0].length;
                double[][] w = new double[rows][n];
                for (int r = 0; r < rows; r++) for (int c = 0; c < n; c++) {
                    double s = 0;
                    for (int i = 0; i < cols; i++) s += x[r][i] * y[i][c];
                    w[r][c] = s;
                }
                return freshMatrix(w, a, result, thrown);
            }
            case "operate": case "preMultiply": {
                if (a[1] == null) return Oracle.FREE;
                double[] v = arrays[1];
                boolean op = name.equals("operate");
                if (v.length != (op ? cols : rows)) return throwsExactly(thrown, DIM);
                double[] w = new double[op ? rows : cols];
                for (int k = 0; k < w.length; k++) {
                    double s = 0;
                    if (op) for (int i = 0; i < cols; i++) s += x[k][i] * v[i];
                    else for (int i = 0; i < rows; i++) s += x[i][k] * v[i];
                    w[k] = s;
                }
                if (thrown != null) return "threw " + thrown;
                if (!(result instanceof double[])) return "must return a double[]";
                if (result == a[1]) return "returned its argument (the result must be a fresh array)";
                return sameCanon(w, (double[]) result) ? null : "expected other values";
            }
            case "getEntry": case "setEntry": case "addToEntry": case "multiplyEntry": {
                int r = (Integer) a[1], c = (Integer) a[2];
                if (r < 0 || r >= rows || c < 0 || c >= cols) return throwsExactly(thrown, OUT);
                if (name.equals("getEntry")) return value(x[r][c], result, thrown);
                if (thrown != null) return "threw " + thrown;
                double d = (Double) a[3];
                double[][] w = new double[rows][];
                for (int i = 0; i < rows; i++) w[i] = x[i].clone();
                w[r][c] = name.equals("setEntry") ? d : name.equals("addToEntry") ? x[r][c] + d : x[r][c] * d;
                return sameAll(w, read((RealMatrix) a[0])) ? null : "expected entry (" + r + ", " + c + ") = " + w[r][c] + " and no other change";
            }
            case "getData": {
                if (thrown != null) return "threw " + thrown;
                if (!(result instanceof double[][])) return "must return a double[][]";
                double[][] got = (double[][]) result;
                double[][] ref = ((Array2DRowRealMatrix) a[0]).getDataRef();
                if (got == ref) return "returned the matrix's own array";
                for (double[] row : got) for (double[] own : ref) if (row == own) return "returned a row of the matrix itself";
                return sameAll(x, got) ? null : "expected the entries";
            }
            case "copy": return freshMatrix(x, a, result, thrown);
            case "getRowDimension": return thrown == null && Integer.valueOf(rows).equals(result) ? null : "expected " + rows;
            case "getColumnDimension": return thrown == null && Integer.valueOf(cols).equals(result) ? null : "expected " + cols;
            default: return "no statement for " + entry;
        }
    }

    static String freshMatrix(double[][] w, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof RealMatrix)) return "must return a RealMatrix";
        for (Object o : a) if (o == result) return "returned an argument (the result must be a fresh matrix)";
        if (result instanceof Array2DRowRealMatrix) {
            double[][] rr = ((Array2DRowRealMatrix) result).getDataRef();
            for (Object o : a) {
                if (!(o instanceof Array2DRowRealMatrix)) continue;
                double[][] ar = ((Array2DRowRealMatrix) o).getDataRef();
                for (double[] p : rr) for (double[] q : ar) if (p == q) return "shares a row with an argument";
            }
        }
        return sameCanonAll(w, read((RealMatrix) result)) ? null : "expected other entries";
    }

    static String value(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return result instanceof Double && same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static boolean same(double x, double y) {
        return Double.doubleToLongBits(x) == Double.doubleToLongBits(y);
    }

    /** Equal as Double.equals, element by element. */
    static boolean sameCanon(double[] x, double[] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!same(x[i], y[i])) return false;
        return true;
    }

    static boolean sameCanonAll(double[][] x, double[][] y) {
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (!sameCanon(x[i], y[i])) return false;
        return true;
    }

    /** Equal raw bits, element by element (unchanged arguments). */
    static boolean sameRow(double[] x, double[] y) {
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
