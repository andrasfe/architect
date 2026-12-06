package examples.math3.w31;

import architect.harness.Oracle;

/**
 * Executable mirror of N64's contract (contracts/Floats.lean), written out here independently
 * of the witnesses. Outside the precondition (not run): NarrowSigns.signed of Integer.MIN_VALUE.
 */
public final class ChildOracle implements Oracle {
    static final String C = "org.apache.commons.math3.util.";

    @Override
    public boolean admits(String entry, Object[] a) {
        return !(entry.startsWith(C + "NarrowSigns.") && (Integer) a[0] == Integer.MIN_VALUE);
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (entry.equals(C + "NarrowSigns.signed(II)I")) {
            long m = (Integer) a[0], s = (Integer) a[1];
            long w = s >= 0 ? Math.abs(m) : -Math.abs(m);
            return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
        }
        float x = (Float) a[0], y = (Float) a[1];
        boolean want;
        if (entry.equals(C + "FloatCloseness.withinUlps(FFI)Z")) {
            int n = (Integer) a[2];
            want = !Float.isNaN(x) && !Float.isNaN(y) && Math.abs(ord(x) - ord(y)) <= n;
        } else if (entry.equals(C + "FloatCloseness.absWithin(FFF)Z")) {
            float d = Float.intBitsToFloat(Float.floatToRawIntBits(y - x) & 0x7fffffff);
            want = d <= (Float) a[2];
        } else {
            return "no contract for " + entry;
        }
        return result instanceof Boolean && (Boolean) result == want ? null : "expected " + want + ", got " + result;
    }

    static long ord(float x) {
        int b = Float.floatToRawIntBits(x);
        long mag = b & 0x7fffffff;
        return b < 0 ? -mag : mag;
    }
}
