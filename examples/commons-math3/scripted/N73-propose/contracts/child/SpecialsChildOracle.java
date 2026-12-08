package examples.math3.w61.child;

import architect.harness.Oracle;

/**
 * Executable mirror of N74's contract (contracts/SpecialsC.lean): Specials' logGamma, lanczos,
 * digamma, trigamma, invGamma1pm1, logGamma1p, regularizedGammaP and Q (four arguments), erf,
 * erfc and erfInv return, bit for bit (as Double.equals), the doubles ChildRef computes (the
 * original's), or throw exactly the exception class it throws, with two changes: P and Q at
 * x = +Infinity, where the original's continued fraction throws ConvergenceException, are 1
 * and 0; digamma and trigamma below -100000 are NaN. The bits of a NaN result are open (FREE).
 *
 * Precondition (not run otherwise): invGamma1pm1 and logGamma1p of x in [-0.5, 1.5] or NaN
 * (Gamma keeps the range checks).
 */
public final class SpecialsChildOracle implements Oracle {
    static final String C = "org.apache.commons.math3.special.Specials.";

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.equals(C + "invGamma1pm1(D)D") || entry.equals(C + "logGamma1p(D)D")) {
            double x = (Double) a[0];
            return !(x < -0.5) && !(x > 1.5);
        }
        return true;
    }

    interface Def {
        double get();
    }

    static boolean low(double x) {
        return x < -100000 && !Double.isInfinite(x);
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        Def d;
        double atInf = Double.NaN;
        switch (entry.startsWith(C) ? entry.substring(C.length()) : entry) {
            case "logGamma(D)D": d = () -> ChildRef.logGamma((Double) a[0]); break;
            case "lanczos(D)D": d = () -> ChildRef.lanczos((Double) a[0]); break;
            case "digamma(D)D":
                d = () -> low((Double) a[0]) ? Double.NaN : ChildRef.digamma((Double) a[0]);
                break;
            case "trigamma(D)D":
                d = () -> low((Double) a[0]) ? Double.NaN : ChildRef.trigamma((Double) a[0]);
                break;
            case "invGamma1pm1(D)D": d = () -> ChildRef.invGamma1pm1((Double) a[0]); break;
            case "logGamma1p(D)D": d = () -> ChildRef.logGamma1p((Double) a[0]); break;
            case "regularizedGammaP(DDDI)D":
                d = () -> ChildRef.regularizedGammaP((Double) a[0], (Double) a[1], (Double) a[2], (Integer) a[3]);
                atInf = 1.0;
                break;
            case "regularizedGammaQ(DDDI)D":
                d = () -> ChildRef.regularizedGammaQ((Double) a[0], (Double) a[1], (Double) a[2], (Integer) a[3]);
                atInf = 0.0;
                break;
            case "erf(D)D": d = () -> ChildRef.erf((Double) a[0]); break;
            case "erfc(D)D": d = () -> ChildRef.erfc((Double) a[0]); break;
            case "erfInv(D)D": d = () -> ChildRef.erfInv((Double) a[0]); break;
            default: return "not an entry of N74: " + entry;
        }
        double w;
        try {
            w = d.get();
        } catch (ChildRef.Thrown t) {
            if (t.cls.equals(ChildRef.CE) && !Double.isNaN(atInf) && (Double) a[1] == Double.POSITIVE_INFINITY) {
                w = atInf;
            } else {
                return thrown != null && thrown.getClass().getName().equals(t.cls) ? null
                    : "expected " + t.cls + ", got " + (thrown != null ? thrown : result);
            }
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
