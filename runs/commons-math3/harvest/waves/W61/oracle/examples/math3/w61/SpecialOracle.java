package examples.math3.w61;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R303-R305 (wave W61, statements/R303.lean to
 * R305.lean): Gamma's logGamma, logGamma1p, invGamma1pm1, regularizedGammaP and Q (both
 * forms), digamma, trigamma, lanczos, and Erf's erf, erfc, erf(x1, x2), erfInv, erfcInv, bit
 * for bit as the original computes them (Special.lean), computed here by SpecialRef with W60's
 * ExpLogRef (a copy of W60's), independently of the program it checks.
 *
 * A result must be the expected double (as Double.equals; a NaN's bits are FREE); an expected
 * exception must be thrown with exactly its class (messages are free).
 *
 * Precondition (not run otherwise): digamma and trigamma of NaN, an infinity or x >= -5000.
 * Left open (FREE): where the original throws ConvergenceException (P and Q), that exception
 * or any double in [0, 1].
 */
public final class SpecialOracle implements Oracle {
    static final String G = "org.apache.commons.math3.special.Gamma.";
    static final String E = "org.apache.commons.math3.special.Erf.";

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.equals(G + "digamma(D)D") || entry.equals(G + "trigamma(D)D")) {
            double x = (Double) a[0];
            return Double.isNaN(x) || Double.isInfinite(x) || x >= -5000;
        }
        return true;
    }

    interface Def {
        double get();
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        Def d;
        switch (entry) {
            case G + "logGamma(D)D": d = () -> SpecialRef.logGamma((Double) a[0]); break;
            case G + "logGamma1p(D)D": d = () -> SpecialRef.logGamma1p((Double) a[0]); break;
            case G + "invGamma1pm1(D)D": d = () -> SpecialRef.invGamma1pm1((Double) a[0]); break;
            case G + "digamma(D)D": d = () -> SpecialRef.digamma((Double) a[0]); break;
            case G + "trigamma(D)D": d = () -> SpecialRef.trigamma((Double) a[0]); break;
            case G + "lanczos(D)D": d = () -> SpecialRef.lanczos((Double) a[0]); break;
            case G + "regularizedGammaP(DD)D":
                d = () -> SpecialRef.regularizedGammaP((Double) a[0], (Double) a[1], SpecialRef.DEFAULT_EPSILON, Integer.MAX_VALUE);
                break;
            case G + "regularizedGammaQ(DD)D":
                d = () -> SpecialRef.regularizedGammaQ((Double) a[0], (Double) a[1], SpecialRef.DEFAULT_EPSILON, Integer.MAX_VALUE);
                break;
            case G + "regularizedGammaP(DDDI)D":
                d = () -> SpecialRef.regularizedGammaP((Double) a[0], (Double) a[1], (Double) a[2], (Integer) a[3]);
                break;
            case G + "regularizedGammaQ(DDDI)D":
                d = () -> SpecialRef.regularizedGammaQ((Double) a[0], (Double) a[1], (Double) a[2], (Integer) a[3]);
                break;
            case E + "erf(D)D": d = () -> SpecialRef.erf((Double) a[0]); break;
            case E + "erfc(D)D": d = () -> SpecialRef.erfc((Double) a[0]); break;
            case E + "erf(DD)D": d = () -> SpecialRef.erf((Double) a[0], (Double) a[1]); break;
            case E + "erfInv(D)D": d = () -> SpecialRef.erfInv((Double) a[0]); break;
            case E + "erfcInv(D)D": d = () -> SpecialRef.erfcInv((Double) a[0]); break;
            default: return "not an entry of R303-R305: " + entry;
        }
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
