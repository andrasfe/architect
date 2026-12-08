package examples.math3.w63.child;

import architect.harness.Oracle;

/**
 * Executable mirror of N78's contract (contracts/TrigsC.lean): Trigs' sin, cos, tan, atan,
 * atan2, asin and acos return, bit for bit (as Double.equals), the doubles of Trig.lean,
 * computed here by TrigRef (a verbatim copy of the original's code). Every argument is
 * admitted, nothing may be thrown, and the bits of a NaN result are open (FREE).
 */
public final class TrigsChildOracle implements Oracle {
    static final String F = "org.apache.commons.math3.util.Trigs.";

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double w;
        switch (entry) {
            case F + "sin(D)D": w = TrigRef.sin((Double) a[0]); break;
            case F + "cos(D)D": w = TrigRef.cos((Double) a[0]); break;
            case F + "tan(D)D": w = TrigRef.tan((Double) a[0]); break;
            case F + "atan(D)D": w = TrigRef.atan((Double) a[0]); break;
            case F + "atan2(DD)D": w = TrigRef.atan2((Double) a[0], (Double) a[1]); break;
            case F + "asin(D)D": w = TrigRef.asin((Double) a[0]); break;
            case F + "acos(D)D": w = TrigRef.acos((Double) a[0]); break;
            default: return "not an entry of N78: " + entry;
        }
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        double r = (Double) result;
        if (Double.isNaN(w)) return Double.isNaN(r) ? Oracle.FREE : "expected NaN, got " + r;
        return Double.doubleToLongBits(r) == Double.doubleToLongBits(w) ? null
            : "expected " + w + " (" + Long.toHexString(Double.doubleToRawLongBits(w)) + "), got " + r
              + " (" + Long.toHexString(Double.doubleToRawLongBits(r)) + ")";
    }
}
