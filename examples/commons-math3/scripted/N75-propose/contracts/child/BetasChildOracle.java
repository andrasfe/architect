package examples.math3.w62.child;

import architect.harness.Oracle;

/**
 * Executable mirror of N76's contract (contracts/BetasC.lean): Betas' logBeta(p, q) and
 * regularizedBeta(x, a, b, epsilon, maxIterations) return, bit for bit (as Double.equals), the
 * doubles BetaRef computes (the original's), or throw exactly the exception class it throws
 * (MaxCountExceededException, ConvergenceException). The bits of a NaN result are open (FREE).
 *
 * Precondition (not run otherwise): regularizedBeta's symmetry step chains at most 64 times.
 */
public final class BetasChildOracle implements Oracle {
    static final String C = "org.apache.commons.math3.special.Betas.";

    interface Def {
        double get();
    }

    static Def def(String entry, Object[] a) {
        switch (entry.startsWith(C) ? entry.substring(C.length()) : entry) {
            case "logBeta(DD)D": return () -> BetaRef.logBeta((Double) a[0], (Double) a[1]);
            case "regularizedBeta(DDDDI)D":
                return () -> BetaRef.regularizedBeta((Double) a[0], (Double) a[1], (Double) a[2],
                    (Double) a[3], (Integer) a[4], 0);
            default: return null;
        }
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        Def d = def(entry, a);
        if (d == null || !entry.endsWith("regularizedBeta(DDDDI)D")) return true;
        try {
            d.get();
            return true;
        } catch (SpecialRef.Thrown t) {
            return !t.cls.equals(BetaRef.DEEP);
        }
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        Def d = def(entry, a);
        if (d == null) return "not an entry of N76: " + entry;
        double w;
        try {
            w = d.get();
        } catch (SpecialRef.Thrown t) {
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
