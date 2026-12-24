package examples.math3.w36;

import architect.harness.Oracle;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.BlockRealMatrix;
import org.apache.commons.math3.linear.OpenMapRealVector;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;

/**
 * Executable mirror of the root statements R149-R151 (wave W36, statements/*.lean): add,
 * subtract, multiply, preMultiply by a RealMatrix, equals, hashCode, setRowVector and
 * setColumnVector of AbstractRealMatrix on an Array2DRowRealMatrix receiver, evaluated here
 * independently of the subject. Matrices are read only through getRowDimension(),
 * getColumnDimension() and getEntry(r, c); vectors through getDimension() and getEntry(i).
 *
 * Matrix results compare with Double.equals; a result with a NaN entry is FREE once its
 * entries check (NaN payloads, sign bit included, are not pinned: which NaN operand IEEE
 * arithmetic passes on differs between compiled and interpreted code).
 *
 * Left open (FREE): a receiver of another class or with no data; a null argument (once the
 * index check passes, for the setters); preMultiply by a matrix of another class than
 * Array2DRowRealMatrix (the original runs that matrix's own multiply).
 *
 * Objects: "m:a,b;c,d" an Array2DRowRealMatrix with rows separated by ';', "b:..." a
 * BlockRealMatrix likewise, "v:a,b" an
 * ArrayRealVector, "s:a,b" an OpenMapRealVector.
 */
public final class OpsOracle implements Oracle {
    static final String P = "org.apache.commons.math3.linear.AbstractRealMatrix.";
    static final String OUT = "org.apache.commons.math3.exception.OutOfRangeException",
        DIM = "org.apache.commons.math3.exception.DimensionMismatchException",
        MDM = "org.apache.commons.math3.linear.MatrixDimensionMismatchException";

    private double[][] before, arg0;
    private double[] vec0;

    @Override
    public Object object(String name) {
        if (name.length() < 2 || name.charAt(1) != ':') return null;
        String body = name.substring(2);
        if (name.charAt(0) == 'm' || name.charAt(0) == 'b') {
            String[] rows = body.split(";");
            double[][] d = new double[rows.length][];
            for (int r = 0; r < rows.length; r++) d[r] = parse(rows[r]);
            return name.charAt(0) == 'm' ? new Array2DRowRealMatrix(d) : new BlockRealMatrix(d);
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

    static double[] readV(RealVector v) {
        double[] d = new double[v.getDimension()];
        for (int i = 0; i < d.length; i++) d[i] = v.getEntry(i);
        return d;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = a[0] instanceof RealMatrix ? read((RealMatrix) a[0]) : null;
        Object arg = a.length > 1 ? a[a.length - 1] : null;
        arg0 = arg instanceof RealMatrix ? read((RealMatrix) arg) : null;
        vec0 = arg instanceof RealVector ? readV((RealVector) arg) : null;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (a[0] == null || a[0].getClass() != Array2DRowRealMatrix.class) return Oracle.FREE;
        if (before.length == 0 || before[0].length == 0) return Oracle.FREE;   // no data: open
        Object arg = a.length > 1 ? a[a.length - 1] : null;
        if (arg0 != null && arg != a[0] && !same(arg0, read((RealMatrix) arg))) return "the matrix argument changed";
        if (vec0 != null && !sameRow(vec0, readV((RealVector) arg))) return "the vector argument changed";
        double[][] x = before, now = read((RealMatrix) a[0]);
        String name = entry.substring(P.length(), entry.indexOf('('));
        if (name.startsWith("set")) return setter(name.startsWith("setRow"), (Integer) a[1], arg, x, now, thrown);
        if (!same(x, now)) return "the receiver changed";
        if (name.equals("hashCode")) {
            if (thrown != null) return "threw " + thrown;
            return Integer.valueOf(hash(x)).equals(result) ? null : "hashCode " + result + ", expected " + hash(x);
        }
        if (name.equals("equals")) {
            if (thrown != null) return "threw " + thrown;
            boolean want = arg == a[0] || (arg instanceof RealMatrix && eq(x, arg0));
            return Boolean.valueOf(want).equals(result) ? null : "equals gave " + result;
        }
        if (arg == null) return Oracle.FREE;
        // preMultiply is m.multiply(this): another class of m does its own arithmetic (open)
        if (name.equals("preMultiply") && arg.getClass() != Array2DRowRealMatrix.class) return Oracle.FREE;
        double[][] y = arg0;
        String fault = null;
        double[][] want = null;
        switch (name) {
            case "add": case "subtract":
                if (x.length != y.length || x[0].length != y[0].length) fault = MDM;
                else want = zip(x, y, name.equals("add"));
                break;
            case "multiply":
                if (x[0].length != y.length) fault = DIM;
                else want = mul(x, y);
                break;
            default:   // preMultiply
                if (y[0].length != x.length) fault = DIM;
                else want = mul(y, x);
        }
        if (fault != null) return exactly(fault, thrown);
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof RealMatrix)) return "expected a matrix, got " + result;
        if (result == a[0] || result == arg) return "the result is an argument";
        if (!same(want, read((RealMatrix) result))) return "wrong entries";
        if (result instanceof Array2DRowRealMatrix) {
            for (double[] r : ((Array2DRowRealMatrix) result).getDataRef()) {
                for (double[] s : ((Array2DRowRealMatrix) a[0]).getDataRef()) if (r == s) return "the result shares a row with the receiver";
                if (arg instanceof Array2DRowRealMatrix)
                    for (double[] s : ((Array2DRowRealMatrix) arg).getDataRef()) if (r == s) return "the result shares a row with the argument";
            }
        }
        for (double[] r : want) for (double e : r) if (Double.isNaN(e)) return Oracle.FREE;
        return null;
    }

    String setter(boolean row, int i, Object arg, double[][] x, double[][] now, Throwable thrown) {
        int n = x.length, m = x[0].length;
        if (i < 0 || i >= (row ? n : m)) return exactly(OUT, thrown, x, now);
        if (arg == null) return Oracle.FREE;
        double[] line = vec0;
        if (line.length != (row ? m : n)) return exactly(MDM, thrown, x, now);
        if (thrown != null) return "threw " + thrown;
        double[][] want = new double[n][];
        for (int r = 0; r < n; r++) want[r] = x[r].clone();
        if (row) want[i] = line.clone();
        else for (int r = 0; r < n; r++) want[r][i] = line[r];
        return same(want, now) ? null : "the receiver holds the wrong entries";
    }

    static double[][] zip(double[][] x, double[][] y, boolean plus) {
        double[][] z = new double[x.length][x[0].length];
        for (int r = 0; r < x.length; r++) for (int c = 0; c < x[0].length; c++) z[r][c] = plus ? x[r][c] + y[r][c] : x[r][c] - y[r][c];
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

    static boolean eq(double[][] x, double[][] y) {
        if (x.length != y.length || x[0].length != y[0].length) return false;
        for (int r = 0; r < x.length; r++) for (int c = 0; c < x[0].length; c++) if (x[r][c] != y[r][c]) return false;
        return true;
    }

    static int hash(double[][] x) {
        int ret = 7;
        int n = x.length, m = n == 0 ? 0 : x[0].length;
        ret = ret * 31 + n;
        ret = ret * 31 + m;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < m; c++) {
                long b = Double.doubleToLongBits(x[r][c]);
                ret = ret * 31 + (11 * (r + 1) + 17 * (c + 1)) * (int) (b ^ (b >>> 32));
            }
        return ret;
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

    static String exactly(String cls, Throwable thrown, double[][] x, double[][] now) {
        String v = exactly(cls, thrown);
        if (v != null) return v;
        return same(x, now) ? null : "the receiver changed although the call threw";
    }
}
