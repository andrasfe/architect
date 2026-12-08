package examples.math3.w34;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;

/**
 * Executable mirror of N70's contract (contracts/Writes.lean), written out here independently
 * of the witness. Outside the preconditions (not run): a null matrix or array, an index
 * outside the matrix, an array of the wrong length.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';'.
 */
public final class ChildOracle implements Oracle {
    static final String W = "org.apache.commons.math3.linear.Writes.";

    private double[][] y0;
    private double[] a0;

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
        if (!(a[0] instanceof RealMatrix) || !(a[2] instanceof double[])) return false;
        boolean row = entry.startsWith(W + "putRow(");
        y0 = read((RealMatrix) a[0]);
        a0 = ((double[]) a[2]).clone();
        int i = (Integer) a[1];
        int n = y0.length, m = y0[0].length;
        return i >= 0 && i < (row ? n : m) && a0.length == (row ? m : n);
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        double[] now = (double[]) a[2];
        if (now.length != a0.length) return "the array changed";
        for (int k = 0; k < a0.length; k++)
            if (Double.doubleToRawLongBits(a0[k]) != Double.doubleToRawLongBits(now[k])) return "the array changed";
        boolean row = entry.startsWith(W + "putRow(");
        int i = (Integer) a[1];
        double[][] want = new double[y0.length][];
        for (int r = 0; r < y0.length; r++) want[r] = y0[r].clone();
        if (row) want[i] = a0.clone();
        else for (int r = 0; r < want.length; r++) want[r][i] = a0[r];
        double[][] got = read((RealMatrix) a[0]);
        if (got.length != want.length) return "the matrix changed shape";
        for (int r = 0; r < want.length; r++) {
            if (got[r].length != want[r].length) return "the matrix changed shape";
            for (int c = 0; c < want[r].length; c++)
                if (!Double.valueOf(want[r][c]).equals(got[r][c])) return "wrong entry at " + r + "," + c;
        }
        return null;
    }
}
