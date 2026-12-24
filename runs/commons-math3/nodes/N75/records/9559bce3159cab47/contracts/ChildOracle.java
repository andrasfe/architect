package examples.math3.w36;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.OpenMapRealVector;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;

/**
 * Executable mirror of N76's contract (contracts/Pairwise.lean), written out here
 * independently of the witness. Outside the preconditions (not run): null arguments, ragged
 * arrays, shapes that do not match, a negative index. FREE where the contract says only that
 * setEntry is called for each entry (fill or putRow/putColumn into another class, an index
 * past the end or an array of the wrong length) or read meets a matrix with no data. The
 * aliasing preconditions (distinct rows, an array not one of the matrix's rows) cannot be
 * built by the cases, so they are not tested here.
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix, "v:a,b" an ArrayRealVector, "s:a,b" an
 * OpenMapRealVector.
 */
public final class ChildOracle implements Oracle {
    static final String W = "org.apache.commons.math3.linear.Pairwise.";

    private double[][] m0, x0, y0;
    private double[] a0;

    @Override
    public Object object(String name) {
        if (name.length() < 2 || name.charAt(1) != ':') return null;
        String body = name.substring(2);
        if (name.charAt(0) == 'm') {
            String[] rows = body.split(";");
            double[][] d = new double[rows.length][];
            for (int r = 0; r < rows.length; r++) d[r] = parse(rows[r]);
            return new Array2DRowRealMatrix(d);
        }
        if (name.charAt(0) == 'v') return new ArrayRealVector(parse(body));
        if (name.charAt(0) == 's') return new OpenMapRealVector(parse(body));
        return null;
    }

    static double[] parse(String s) {
        String[] p = s.isEmpty() ? new String[0] : s.split(",");
        double[] d = new double[p.length];
        for (int i = 0; i < p.length; i++) d[i] = Double.parseDouble(p[i]);
        return d;
    }

    static double[][] read(RealMatrix m) {
        double[][] d = new double[m.getRowDimension()][m.getColumnDimension()];
        for (int r = 0; r < d.length; r++) for (int c = 0; c < d[r].length; c++) d[r][c] = m.getEntry(r, c);
        return d;
    }

    static boolean rect(Object o) {
        if (!(o instanceof double[][])) return false;
        double[][] x = (double[][]) o;
        for (double[] r : x) if (r == null || r.length != x[0].length) return false;
        return true;
    }

    static double[][] copy(double[][] x) {
        double[][] y = new double[x.length][];
        for (int r = 0; r < x.length; r++) y[r] = x[r].clone();
        return y;
    }

    static int cols(double[][] x) {
        return x.length == 0 ? 0 : x[0].length;
    }

    static String name(String entry) {
        return entry.substring(W.length(), entry.indexOf('('));
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        m0 = x0 = y0 = null;
        a0 = null;
        switch (name(entry)) {
            case "read":
                if (!(a[0] instanceof RealMatrix)) return false;
                m0 = read((RealMatrix) a[0]);
                return true;
            case "readVector":
                if (!(a[0] instanceof RealVector)) return false;
                a0 = ((RealVector) a[0]).toArray();
                return true;
            case "plus": case "minus": case "same": case "times": {
                if (!rect(a[0]) || !rect(a[1])) return false;
                x0 = copy((double[][]) a[0]);
                y0 = copy((double[][]) a[1]);
                if (name(entry).equals("times")) return y0.length > 0 && cols(x0) == y0.length;
                return x0.length == y0.length && cols(x0) == cols(y0);
            }
            case "hash":
                if (!rect(a[2])) return false;
                x0 = copy((double[][]) a[2]);
                return (Integer) a[0] == x0.length && (Integer) a[1] == cols(x0);
            case "fill":
                if (!(a[0] instanceof RealMatrix) || !rect(a[1])) return false;
                m0 = read((RealMatrix) a[0]);
                x0 = copy((double[][]) a[1]);
                return m0.length > 0 && m0.length == x0.length && m0[0].length == cols(x0);
            default: {   // putRow, putColumn
                if (!(a[0] instanceof RealMatrix) || !(a[2] instanceof double[])) return false;
                m0 = read((RealMatrix) a[0]);
                a0 = ((double[]) a[2]).clone();
                return (Integer) a[1] >= 0;
            }
        }
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String n = name(entry);
        if (n.equals("fill") && a[0].getClass() != Array2DRowRealMatrix.class) return Oracle.FREE;
        if (n.equals("read") && (m0.length == 0 || m0[0].length == 0)) return Oracle.FREE;
        if (n.startsWith("put")) {
            // pinned only for an Array2DRowRealMatrix with the index inside and a of the right
            // length; otherwise the contract says only that setEntry is called for each entry
            boolean row = n.equals("putRow");
            int i = (Integer) a[1];
            if (a[0].getClass() != Array2DRowRealMatrix.class || m0.length == 0
                || i >= (row ? m0.length : m0[0].length) || a0.length != (row ? m0[0].length : m0.length)) return Oracle.FREE;
        }
        if (thrown != null) return "threw " + thrown;
        switch (n) {
            case "read": {
                if (!same(m0, read((RealMatrix) a[0]))) return "the matrix changed";
                if (!(result instanceof double[][])) return "expected double[][]";
                return same(m0, (double[][]) result) ? null : "wrong entries";
            }
            case "readVector": {
                if (!bits(a0, ((RealVector) a[0]).toArray())) return "the vector changed";
                if (!(result instanceof double[])) return "expected double[]";
                return equalsD(a0, (double[]) result) ? null : "wrong entries";
            }
            case "plus": case "minus": case "times": {
                if (!bitsAll(x0, (double[][]) a[0]) || !bitsAll(y0, (double[][]) a[1])) return "an argument changed";
                double[][] r = (double[][]) result;
                for (double[] row : r) {
                    for (double[] s : (double[][]) a[0]) if (row == s) return "shares a row with an argument";
                    for (double[] s : (double[][]) a[1]) if (row == s) return "shares a row with an argument";
                }
                double[][] want = n.equals("times") ? mul(x0, y0) : zip(x0, y0, n.equals("plus"));
                return same(want, r) ? null : "wrong entries";
            }
            case "same": {
                if (!bitsAll(x0, (double[][]) a[0]) || !bitsAll(y0, (double[][]) a[1])) return "an argument changed";
                boolean want = true;
                for (int r = 0; r < x0.length; r++) for (int c = 0; c < x0[r].length; c++) if (x0[r][c] != y0[r][c]) want = false;
                return Boolean.valueOf(want).equals(result) ? null : "same gave " + result;
            }
            case "hash": {
                if (!bitsAll(x0, (double[][]) a[2])) return "the array changed";
                int ret = 7;
                ret = ret * 31 + x0.length;
                ret = ret * 31 + cols(x0);
                for (int r = 0; r < x0.length; r++)
                    for (int c = 0; c < x0[r].length; c++) {
                        long b = Double.doubleToLongBits(x0[r][c]);
                        ret = ret * 31 + (11 * (r + 1) + 17 * (c + 1)) * (int) (b ^ (b >>> 32));
                    }
                return Integer.valueOf(ret).equals(result) ? null : "hash " + result + ", expected " + ret;
            }
            case "fill": {
                if (result != a[0]) return "must return the matrix it filled";
                if (!bitsAll(x0, (double[][]) a[1])) return "the array changed";
                return same(x0, read((RealMatrix) result)) ? null : "wrong entries";
            }
            default: {
                if (!bits(a0, (double[]) a[2])) return "the array changed";
                boolean row = n.equals("putRow");
                int i = (Integer) a[1];
                double[][] want = copy(m0);
                if (row) want[i] = a0.clone();
                else for (int r = 0; r < want.length; r++) want[r][i] = a0[r];
                return same(want, read((RealMatrix) a[0])) ? null : "wrong entries";
            }
        }
    }

    static double[][] zip(double[][] x, double[][] y, boolean plus) {
        double[][] z = new double[x.length][];
        for (int r = 0; r < x.length; r++) {
            z[r] = new double[x[r].length];
            for (int c = 0; c < x[r].length; c++) z[r][c] = plus ? x[r][c] + y[r][c] : x[r][c] - y[r][c];
        }
        return z;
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

    static boolean equalsD(double[] a, double[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (!Double.valueOf(a[i]).equals(b[i])) return false;
        return true;
    }

    static boolean bits(double[] a, double[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (Double.doubleToRawLongBits(a[i]) != Double.doubleToRawLongBits(b[i])) return false;
        return true;
    }

    static boolean bitsAll(double[][] a, double[][] b) {
        if (a.length != b.length) return false;
        for (int r = 0; r < a.length; r++) if (b[r] == null || !bits(a[r], b[r])) return false;
        return true;
    }

    static boolean same(double[][] a, double[][] b) {
        if (a.length != b.length) return false;
        for (int r = 0; r < a.length; r++) {
            if (b[r] == null || a[r].length != b[r].length) return false;
            for (int c = 0; c < a[r].length; c++) if (!Double.valueOf(a[r][c]).equals(b[r][c])) return false;
        }
        return true;
    }
}
