package examples.math3.w34;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of the root statements R146-R147 (wave W34, statements/*.lean): setRow,
 * setColumn, setRowMatrix and setColumnMatrix of AbstractRealMatrix on an Array2DRowRealMatrix
 * receiver, evaluated here independently of the subject. Matrices are read only through
 * getRowDimension(), getColumnDimension() and getEntry(r, c).
 *
 * OutOfRangeException (exactly) for an index outside the receiver, then
 * MatrixDimensionMismatchException (exactly) for an argument of the wrong shape, each leaving
 * the receiver as it was; otherwise the receiver holds the new row or column and nothing else
 * changed. The argument is always left as it was.
 *
 * The index check holds whatever the argument. An argument matrix is read only through its
 * observers, whatever its class.
 *
 * Left open (FREE): a receiver of another class; a null argument once the index check passes.
 * (An argument sharing row arrays with the receiver, and a receiver two of whose rows are the
 * same array, also open, cannot be built by the cases.)
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class PutOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.AbstractRealMatrix.";
    static final String OUT = "org.apache.commons.math3.exception.OutOfRangeException",
        MDM = "org.apache.commons.math3.linear.MatrixDimensionMismatchException";

    private double[][] before;
    private double[] array0;
    private double[][] arg0;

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
        array0 = a[2] instanceof double[] ? ((double[]) a[2]).clone() : null;
        arg0 = a[2] instanceof RealMatrix ? read((RealMatrix) a[2]) : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (a[0] == null || a[0].getClass() != Array2DRowRealMatrix.class) return Oracle.FREE;
        if (array0 != null && !sameRow(array0, (double[]) a[2])) return "the array argument changed";
        if (arg0 != null && !same(arg0, read((RealMatrix) a[2]))) return "the matrix argument changed";
        double[][] x = before, now = read((RealMatrix) a[0]);
        int n = x.length, m = x[0].length;
        String name = entry.substring(P.length(), entry.indexOf('('));
        boolean row = name.startsWith("setRow");
        int i = (Integer) a[1];
        if (i < 0 || i >= (row ? n : m)) return exactly(OUT, thrown, x, now);
        if (a[2] == null) return Oracle.FREE;
        double[] line;
        boolean fits;
        if (a[2] instanceof double[]) {
            line = array0;
            fits = line.length == (row ? m : n);
        } else {
            double[][] y = arg0;
            if (row) {
                fits = y.length == 1 && y[0].length == m;
                line = y[0];
            } else {
                fits = y.length == n && y[0].length == 1;
                line = new double[y.length];
                for (int k = 0; k < y.length; k++) line[k] = y[k][0];
            }
        }
        if (!fits) return exactly(MDM, thrown, x, now);
        if (thrown != null) return "threw " + thrown;
        double[][] want = new double[n][];
        for (int r = 0; r < n; r++) want[r] = x[r].clone();
        if (row) want[i] = line.clone();
        else for (int r = 0; r < n; r++) want[r][i] = line[r];
        return same(want, now) ? null : "the receiver holds the wrong entries";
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

    static String exactly(String cls, Throwable thrown, double[][] x, double[][] now) {
        if (thrown == null) return "expected " + cls;
        if (!thrown.getClass().getName().equals(cls)) return "expected " + cls + ", got " + thrown;
        return same(x, now) ? null : "the receiver changed although the call threw";
    }
}
