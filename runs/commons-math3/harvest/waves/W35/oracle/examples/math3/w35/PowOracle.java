package examples.math3.w35;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of the root statement R148 (wave W35, statements/R148.lean): power(p) of
 * AbstractRealMatrix on an Array2DRowRealMatrix receiver, evaluated here independently of the
 * subject. Matrices are read only through getRowDimension(), getColumnDimension() and
 * getEntry(r, c).
 *
 * NotPositiveException (exactly) for p < 0, then NonSquareMatrixException (exactly) for a
 * receiver that is not square; otherwise a fresh matrix sharing no row with the receiver,
 * holding the identity (p = 0), the receiver's entries (p = 1), or for p >= 2 the products in
 * the original's order: the squares A^(2^i) up to the highest set bit of p - 1, then A times
 * the squares for the set bits of p - 1 from the highest down. Entries compare with
 * Double.equals; a result with a NaN entry is FREE once its entries check, since the
 * original's NaN payloads (sign bit included) are not pinned. The receiver is always left as
 * it was.
 *
 * Left open (FREE): a receiver of another class.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class PowOracle implements Oracle {
    static final String NPX = "org.apache.commons.math3.exception.NotPositiveException",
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
        int top = 31 - Integer.numberOfLeadingZeros(q);
        double[][][] sq = new double[top + 1][][];
        sq[0] = x;
        for (int i = 1; i <= top; i++) sq[i] = mul(sq[i - 1], sq[i - 1]);
        double[][] r = x;
        for (int i = top; i >= 0; i--) if ((q >>> i & 1) != 0) r = mul(r, sq[i]);
        return r;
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
        int p = (Integer) a[1];
        if (p < 0) return exactly(NPX, thrown);
        if (before.length != before[0].length) return exactly(NSQ, thrown);
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof RealMatrix)) return "expected a matrix, got " + result;
        if (result == a[0]) return "the result is the receiver";
        double[][] want = pow(before, p);
        if (!same(want, read((RealMatrix) result))) return "wrong entries";
        if (result instanceof Array2DRowRealMatrix) {
            for (double[] r : ((Array2DRowRealMatrix) result).getDataRef())
                for (double[] s : ((Array2DRowRealMatrix) a[0]).getDataRef()) if (r == s) return "the result shares a row with the receiver";
        }
        // a NaN entry's payload (its sign bit included) is free: which NaN operand an IEEE
        // operation passes on is not part of the value, so the raw bits are not compared
        for (double[] r : want) for (double e : r) if (Double.isNaN(e)) return Oracle.FREE;
        return null;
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
