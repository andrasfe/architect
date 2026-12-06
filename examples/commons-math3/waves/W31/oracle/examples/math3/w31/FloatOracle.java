package examples.math3.w31;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R137-R139 (wave W31, statements/*.lean): Precision's
 * comparisons of floats (within ulps, within an absolute tolerance) and MathUtils.copySign on
 * byte and short, evaluated here in Java arithmetic, independently of the subject.
 *
 * Left open (FREE): maxUlps = 0 with the same float or the two zeros (the Javadoc allows -1
 * floats between and 0 lie between, so false; the code compares the distance 0 with 0, so true).
 */
public final class FloatOracle implements Oracle {
    static final String PR = "org.apache.commons.math3.util.Precision.", MU = "org.apache.commons.math3.util.MathUtils.";
    static final String MAE = "org.apache.commons.math3.exception.MathArithmeticException";

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        boolean pr = entry.startsWith(PR);
        String m = entry.substring((pr ? PR : MU).length());
        String name = m.substring(0, m.indexOf('(')), desc = m.substring(m.indexOf('('));
        if (pr) {
            float x = (Float) a[0], y = (Float) a[1];
            boolean incl = name.equals("equalsIncludingNaN");
            boolean both = Float.isNaN(x) && Float.isNaN(y);
            switch (desc) {
                case "(FF)Z":
                    return bool(incl && both || ulps(x, y, 1), result, thrown);
                case "(FFI)Z": {
                    int n = (Integer) a[2];
                    if (n == 0 && !Float.isNaN(x) && !Float.isNaN(y) && ord(x) == ord(y)) return Oracle.FREE;
                    return bool(incl && both || ulps(x, y, n), result, thrown);
                }
                case "(FFF)Z": {
                    float e = (Float) a[2];
                    return bool(incl && both || ulps(x, y, 1) || absF(y - x) <= e, result, thrown);
                }
                default:
                    return "no statement for " + entry;
            }
        }
        long mg, s, min;
        switch (desc) {
            case "(BB)B": mg = (Byte) a[0]; s = (Byte) a[1]; min = Byte.MIN_VALUE; break;
            case "(SS)S": mg = (Short) a[0]; s = (Short) a[1]; min = Short.MIN_VALUE; break;
            default: return "no statement for " + entry;
        }
        if (mg == min && s >= 0) return throwsExactly(thrown, MAE);
        if (thrown != null) return "threw " + thrown;
        long w = s >= 0 ? Math.abs(mg) : -Math.abs(mg);
        boolean ok = desc.equals("(BB)B") ? result instanceof Byte && (Byte) result == w
                                          : result instanceof Short && (Short) result == w;
        return ok ? null : "expected " + w + ", got " + result;
    }

    /** The float's place on the line of floats: magnitude bits, negated when the sign is set. */
    static long ord(float x) {
        int b = Float.floatToRawIntBits(x);
        long mag = b & 0x7fffffff;
        return b < 0 ? -mag : mag;
    }

    static boolean ulps(float x, float y, int n) {
        return !Float.isNaN(x) && !Float.isNaN(y) && Math.abs(ord(x) - ord(y)) <= n;
    }

    static float absF(float d) {
        return Float.intBitsToFloat(Float.floatToRawIntBits(d) & 0x7fffffff);
    }

    static String bool(boolean want, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return result instanceof Boolean && (Boolean) result == want ? null : "expected " + want + ", got " + result;
    }

    static String throwsExactly(Throwable thrown, String cls) {
        if (thrown == null) return "expected " + cls;
        return thrown.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + thrown;
    }
}
