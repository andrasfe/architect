package examples.math3.w60.child;

import architect.harness.Oracle;

/**
 * Executable mirror of N72's contract (contracts/ExpLogC.lean): ExpLog's exp, expm1, log,
 * log1p, log10, pow on two doubles and pow on a double and a long return, bit for bit (as
 * Double.equals), the doubles of Expo.lean, computed here by ChildRef from its own copy of the
 * tables; expm1 where the original lost an overflow (ChildRef.expm1Lost) is +Infinity. Every
 * argument is admitted, nothing may be thrown, and the bits of a NaN result are open (FREE).
 */
public final class ExpLogChildOracle implements Oracle {
    static final String C = "org.apache.commons.math3.util.ExpLog.";

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        double w;
        switch (entry.startsWith(C) ? entry.substring(C.length()) : entry) {
            case "exp(D)D": w = ChildRef.exp((Double) a[0]); break;
            case "expm1(D)D": {
                double x = (Double) a[0];
                w = ChildRef.expm1Lost(x) ? Double.POSITIVE_INFINITY : ChildRef.expm1(x);
                break;
            }
            case "log(D)D": w = ChildRef.log((Double) a[0]); break;
            case "log1p(D)D": w = ChildRef.log1p((Double) a[0]); break;
            case "log10(D)D": w = ChildRef.log10((Double) a[0]); break;
            case "pow(DD)D": w = ChildRef.pow((Double) a[0], (Double) a[1]); break;
            case "pow(DJ)D": w = ChildRef.pow((Double) a[0], (long) (Long) a[1]); break;
            default: return "not an entry of N72: " + entry;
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
