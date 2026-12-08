package examples.math3.w62;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R306-R307 (wave W62, statements/R306.lean and
 * R307.lean): Beta's logBeta (both forms) and regularizedBeta (all four forms), bit for bit as
 * the original computes them (BetaFn.lean), computed here by BetaRef with W61's SpecialRef and
 * W60's ExpLogRef (copies), independently of the program it checks.
 *
 * A result must be the expected double (as Double.equals; a NaN's bits are FREE); an expected
 * exception must be thrown with exactly its class (messages are free).
 *
 * Precondition (not run otherwise): regularizedBeta's symmetry step chains at most 64 times (it
 * chains at most twice, so every input is admitted).
 * Left open (FREE): where the original throws ConvergenceException, that exception or any
 * double in [0, 1].
 */
public final class BetaOracle implements Oracle {
    static final String B = "org.apache.commons.math3.special.Beta.";

    interface Def {
        double get();
    }

    static Def def(String entry, Object[] a) {
        switch (entry) {
            case B + "logBeta(DD)D": return () -> BetaRef.logBeta((Double) a[0], (Double) a[1]);
            case B + "logBeta(DDDI)D": return () -> BetaRef.logBeta((Double) a[0], (Double) a[1]);
            case B + "regularizedBeta(DDD)D":
                return () -> BetaRef.regularizedBeta((Double) a[0], (Double) a[1], (Double) a[2],
                    BetaRef.DEFAULT_EPSILON, Integer.MAX_VALUE, 0);
            case B + "regularizedBeta(DDDD)D":
                return () -> BetaRef.regularizedBeta((Double) a[0], (Double) a[1], (Double) a[2],
                    (Double) a[3], Integer.MAX_VALUE, 0);
            case B + "regularizedBeta(DDDI)D":
                return () -> BetaRef.regularizedBeta((Double) a[0], (Double) a[1], (Double) a[2],
                    BetaRef.DEFAULT_EPSILON, (Integer) a[3], 0);
            case B + "regularizedBeta(DDDDI)D":
                return () -> BetaRef.regularizedBeta((Double) a[0], (Double) a[1], (Double) a[2],
                    (Double) a[3], (Integer) a[4], 0);
            default: return null;
        }
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (!entry.startsWith(B + "regularizedBeta(")) return true;
        try {
            def(entry, a).get();
            return true;
        } catch (SpecialRef.Thrown t) {
            return !t.cls.equals(BetaRef.DEEP);
        }
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        Def d = def(entry, a);
        if (d == null) return "not an entry of R306-R307: " + entry;
        double w;
        try {
            w = d.get();
        } catch (SpecialRef.Thrown t) {
            if (t.cls.equals(SpecialRef.CE)) {
                if (thrown != null && thrown.getClass().getName().equals(SpecialRef.CE)) return Oracle.FREE;
                if (thrown == null && result instanceof Double && (Double) result >= 0 && (Double) result <= 1) return Oracle.FREE;
                return "expected ConvergenceException or a double in [0, 1], got " + (thrown != null ? thrown : result);
            }
            return thrown != null && thrown.getClass().getName().equals(t.cls) ? null
                : "expected " + t.cls + ", got " + (thrown != null ? thrown : result);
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
