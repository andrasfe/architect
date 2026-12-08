package examples.math3.w32;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of the root statements R140-R142 (wave W32, statements/*.lean): the
 * generic operations of AbstractRealMatrix on an Array2DRowRealMatrix receiver, evaluated here
 * in Java arithmetic, independently of the subject. Matrices are read only through
 * getRowDimension(), getColumnDimension() and getEntry(r, c).
 *
 * scalarAdd, scalarMultiply, transpose: a fresh matrix, element-wise, sharing no row with the
 * receiver. getNorm: the largest absolute column sum (the code) or the largest absolute row
 * sum (the Javadoc); FREE when the result is the one of the two the other reading does not
 * give. getFrobeniusNorm: sqrt of the row-order sum of squares, except where a square of
 * finite entries overflows or underflows (FREE when the result is a double >= 0, not NaN).
 * getTrace: NonSquareMatrixException (exactly) unless square, else the diagonal sum from 0.
 * isSquare. getRow, getColumn: OutOfRangeException (exactly) outside, else a fresh array.
 * The receiver is left as it was in every case. A receiver of another class, or with no data,
 * is outside the statements (FREE).
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class GridOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.AbstractRealMatrix.";
    static final String OUT = "org.apache.commons.math3.exception.OutOfRangeException",
        NSQ = "org.apache.commons.math3.linear.NonSquareMatrixException";

    private double[][] before;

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
        before = a[0] instanceof RealMatrix ? read((RealMatrix) a[0]) : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (a[0] == null || a[0].getClass() != Array2DRowRealMatrix.class) return Oracle.FREE;
        if (!same(before, read((RealMatrix) a[0]))) return "the receiver changed";
        double[][] x = before;
        if (x.length == 0 || x[0].length == 0) return Oracle.FREE;
        int rows = x.length, cols = x[0].length;
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('('));
        switch (name) {
            case "scalarAdd": case "scalarMultiply": {
                double d = (Double) a[1];
                double[][] w = new double[rows][cols];
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++)
                    w[r][c] = name.equals("scalarAdd") ? x[r][c] + d : x[r][c] * d;
                return matrix(w, a[0], result, thrown);
            }
            case "transpose": {
                double[][] w = new double[cols][rows];
                for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) w[c][r] = x[r][c];
                return matrix(w, a[0], result, thrown);
            }
            case "getNorm": {
                if (thrown != null) return "threw " + thrown;
                double code = 0, doc = 0;
                for (int c = 0; c < cols; c++) {
                    double s = 0;
                    for (int r = 0; r < rows; r++) s += Math.abs(x[r][c]);
                    code = fmax(code, s);
                }
                for (int r = 0; r < rows; r++) {
                    double s = 0;
                    for (int c = 0; c < cols; c++) s += Math.abs(x[r][c]);
                    doc = fmax(doc, s);
                }
                double got = (Double) result;
                if (same(got, code) && same(got, doc)) return null;
                if (same(got, code) || same(got, doc)) return Oracle.FREE;
                return "expected " + code + " (column sums) or " + doc + " (row sums), got " + got;
            }
            case "getFrobeniusNorm": {
                if (thrown != null) return "threw " + thrown;
                double s = 0;
                boolean finite = true, lost = false;
                for (double[] row : x) for (double e : row) {
                    s += e * e;
                    if (Double.isNaN(e) || Double.isInfinite(e)) finite = false;
                    if (e != 0 && e * e == 0) lost = true;
                }
                double got = (Double) result;
                if (finite && (Double.isInfinite(s) || lost)) {
                    return !Double.isNaN(got) && got >= 0 ? Oracle.FREE : "expected a double >= 0, got " + got;
                }
                double want = Math.sqrt(s);
                return same(got, want) ? null : "expected " + want + ", got " + got;
            }
            case "getTrace": {
                if (rows != cols) return exactly(NSQ, thrown);
                if (thrown != null) return "threw " + thrown;
                double t = 0;
                for (int i = 0; i < rows; i++) t += x[i][i];
                return same((Double) result, t) ? null : "expected " + t + ", got " + result;
            }
            case "isSquare": {
                if (thrown != null) return "threw " + thrown;
                return result.equals(rows == cols) ? null : "expected " + (rows == cols) + ", got " + result;
            }
            case "getRow": case "getColumn": {
                int i = (Integer) a[1];
                boolean row = name.equals("getRow");
                if (i < 0 || i >= (row ? rows : cols)) return exactly(OUT, thrown);
                if (thrown != null) return "threw " + thrown;
                if (!(result instanceof double[])) return "expected a double[], got " + result;
                double[] v = (double[]) result;
                int n = row ? cols : rows;
                if (v.length != n) return "expected length " + n + ", got " + v.length;
                for (int k = 0; k < n; k++) {
                    double want = row ? x[i][k] : x[k][i];
                    if (!same(v[k], want)) return "entry " + k + ": expected " + want + ", got " + v[k];
                }
                if (a[0] instanceof Array2DRowRealMatrix) {
                    for (double[] r : ((Array2DRowRealMatrix) a[0]).getDataRef()) if (r == v) return "the array is a row of the matrix";
                }
                return null;
            }
            default:
                return "no statement for " + entry;
        }
    }

    String matrix(double[][] w, Object recv, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof RealMatrix)) return "expected a matrix, got " + result;
        if (result == recv) return "the result is the receiver";
        if (!same(w, read((RealMatrix) result))) return "wrong entries";
        if (result instanceof Array2DRowRealMatrix && recv instanceof Array2DRowRealMatrix) {
            for (double[] r : ((Array2DRowRealMatrix) result).getDataRef())
                for (double[] s : ((Array2DRowRealMatrix) recv).getDataRef()) if (r == s) return "the result shares a row with the receiver";
        }
        return null;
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

    static String exactly(String cls, Throwable thrown) {
        if (thrown == null) return "expected " + cls;
        return thrown.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + thrown;
    }
}
