package examples.math3.w33;

import architect.harness.Oracle;
import java.util.IdentityHashMap;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of the root statements R143-R145 (wave W33, statements/*.lean): the
 * sub-matrix operations of AbstractRealMatrix on an Array2DRowRealMatrix receiver, evaluated
 * here independently of the subject. Matrices are read only through getRowDimension(),
 * getColumnDimension() and getEntry(r, c).
 *
 * The index checks in the original's order (ranges: start row, end row, end before start,
 * then columns; selections: null rows, null columns, empty rows, empty columns, each row
 * index, each column index), each exception exactly; results are fresh matrices sharing no
 * row with the receiver. copySubMatrix: then MatrixDimensionMismatchException (exactly) when
 * the destination has too few rows or one of its first rows is too short; otherwise the block
 * written row-major into its upper-left part and nothing else changed. The receiver and the
 * index arrays are always left as they were; with ranges, the destination too when it throws.
 *
 * Left open (FREE): a receiver of another class or with no data; a null or empty destination
 * or a null row among its first rows (once the index checks pass); with selections, the
 * destination's contents after a MatrixDimensionMismatchException.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class SubOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.AbstractRealMatrix.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String OUT = X + "OutOfRangeException", NTS = X + "NumberIsTooSmallException", NOD = X + "NoDataException",
        NUL = X + "NullArgumentException", MDM = "org.apache.commons.math3.linear.MatrixDimensionMismatchException";

    private double[][] before;
    private int[] rows0, cols0;
    private double[][] dest0;
    private double[][] destRefs;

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
        rows0 = a.length > 1 && a[1] instanceof int[] ? ((int[]) a[1]).clone() : null;
        cols0 = a.length > 2 && a[2] instanceof int[] ? ((int[]) a[2]).clone() : null;
        Object d = a[a.length - 1];
        dest0 = null;
        destRefs = null;
        if (d instanceof double[][]) {
            destRefs = (double[][]) d;
            dest0 = new double[destRefs.length][];
            for (int i = 0; i < destRefs.length; i++) dest0[i] = destRefs[i] == null ? null : destRefs[i].clone();
            destRefs = destRefs.clone();     // the row references as they were
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (a[0] == null || a[0].getClass() != Array2DRowRealMatrix.class) return Oracle.FREE;
        if (!same(before, read((RealMatrix) a[0]))) return "the receiver changed";
        if (rows0 != null && !java.util.Arrays.equals(rows0, (int[]) a[1])) return "the row selection changed";
        if (cols0 != null && !java.util.Arrays.equals(cols0, (int[]) a[2])) return "the column selection changed";
        double[][] x = before;
        if (x.length == 0 || x[0].length == 0) return Oracle.FREE;
        int n = x.length, m = x[0].length;
        String desc = entry.substring(entry.indexOf('('));
        String name = entry.substring(P.length(), entry.indexOf('('));
        if (name.equals("getRowMatrix") || name.equals("getColumnMatrix")) {
            int i = (Integer) a[1];
            boolean row = name.equals("getRowMatrix");
            if (i < 0 || i >= (row ? n : m)) return exactly(OUT, thrown);
            double[][] w = row ? new double[1][m] : new double[n][1];
            for (int k = 0; k < (row ? m : n); k++) {
                if (row) w[0][k] = x[i][k];
                else w[k][0] = x[k][i];
            }
            return matrix(w, a[0], result, thrown);
        }
        boolean ranges = desc.startsWith("(IIII");
        String fault;
        double[][] b = null;
        if (ranges) {
            int r0 = (Integer) a[1], r1 = (Integer) a[2], c0 = (Integer) a[3], c1 = (Integer) a[4];
            fault = out(r0, n) || out(r1, n) ? OUT : r1 < r0 ? NTS : out(c0, m) || out(c1, m) ? OUT : c1 < c0 ? NTS : null;
            if (fault == null) {
                b = new double[r1 - r0 + 1][c1 - c0 + 1];
                for (int r = r0; r <= r1; r++) for (int c = c0; c <= c1; c++) b[r - r0][c - c0] = x[r][c];
            }
        } else {
            int[] rs = (int[]) a[1], cs = (int[]) a[2];
            if (rs == null || cs == null) fault = NUL;
            else if (rs.length == 0 || cs.length == 0) fault = NOD;
            else {
                fault = null;
                for (int r : rs) if (out(r, n)) fault = OUT;
                for (int c : cs) if (out(c, m)) fault = OUT;
            }
            if (fault == null) {
                b = new double[rs.length][cs.length];
                for (int i = 0; i < rs.length; i++) for (int j = 0; j < cs.length; j++) b[i][j] = x[rs[i]][cs[j]];
            }
        }
        if (name.equals("getSubMatrix")) {
            if (fault != null) return exactly(fault, thrown);
            return matrix(b, a[0], result, thrown);
        }
        // copySubMatrix
        double[][] d = (double[][]) a[a.length - 1];
        if (fault != null) {
            String v = exactly(fault, thrown);
            return v != null ? v : unchanged(d);
        }
        if (d == null || dest0.length == 0) return Oracle.FREE;
        int rows = b.length, cols = b[0].length;
        for (int i = 0; i < Math.min(rows, dest0.length); i++) if (dest0[i] == null) return Oracle.FREE;
        boolean fits = rows <= dest0.length;
        for (int i = 0; fits && i < rows; i++) if (dest0[i].length < cols) fits = false;
        if (!fits) {
            String v = exactly(MDM, thrown);
            if (v != null) return v;
            return ranges ? unchanged(d) : Oracle.FREE;
        }
        if (thrown != null) return "threw " + thrown;
        // replay the row-major writes on copies of the destination's row arrays
        IdentityHashMap<double[], double[]> want = new IdentityHashMap<>();
        for (int i = 0; i < destRefs.length; i++) if (destRefs[i] != null && !want.containsKey(destRefs[i])) want.put(destRefs[i], dest0[i].clone());
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) want.get(destRefs[i])[j] = b[i][j];
        if (d.length != destRefs.length) return "the destination changed length";
        for (int i = 0; i < d.length; i++) {
            if (d[i] != destRefs[i]) return "destination row " + i + " was replaced";
            if (d[i] != null && !sameRow(want.get(d[i]), d[i])) return "destination row " + i + " is wrong";
        }
        return null;
    }

    String unchanged(double[][] d) {
        if (d == null) return null;
        for (int i = 0; i < d.length; i++) {
            if (d[i] != destRefs[i]) return "destination row " + i + " was replaced";
            if (d[i] != null && !sameRow(dest0[i], d[i])) return "the destination changed although the call threw";
        }
        return null;
    }

    static boolean out(int i, int n) {
        return i < 0 || i >= n;
    }

    String matrix(double[][] w, Object recv, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof RealMatrix)) return "expected a matrix, got " + result;
        if (result == recv) return "the result is the receiver";
        if (!same(w, read((RealMatrix) result))) return "wrong entries";
        if (result instanceof Array2DRowRealMatrix) {
            for (double[] r : ((Array2DRowRealMatrix) result).getDataRef())
                for (double[] s : ((Array2DRowRealMatrix) recv).getDataRef()) if (r == s) return "the result shares a row with the receiver";
        }
        return null;
    }

    static boolean sameRow(double[] a, double[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (Double.doubleToRawLongBits(a[i]) != Double.doubleToRawLongBits(b[i])) return false;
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

    static String exactly(String cls, Throwable thrown) {
        if (thrown == null) return "expected " + cls;
        return thrown.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + thrown;
    }
}
