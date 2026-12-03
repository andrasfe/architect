package examples.math3.w3;

import architect.harness.Oracle;
import java.math.BigInteger;
import org.apache.commons.math3.fraction.BigFraction;

/** Executable mirror of N8's contract (contracts/BigRationals.lean). */
public final class OfOracle implements Oracle {
    @Override
    public boolean admits(String entry, Object[] a) {
        return a[0] != null && a[1] != null;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        BigInteger n = (BigInteger) a[0], d = (BigInteger) a[1];
        if (d.signum() == 0) {
            if (thrown == null) return "returned, expected ZeroException";
            return thrown.getClass().getName().equals("org.apache.commons.math3.exception.ZeroException") ? null
                    : "threw " + thrown.getClass().getName();
        }
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof BigFraction)) return "must return a BigFraction";
        if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
        BigInteger g = n.gcd(d);
        BigInteger wn = n.divide(g), wd = d.divide(g);
        BigFraction r = (BigFraction) result;
        return r.getNumerator().equals(wn) && r.getDenominator().equals(wd) ? null
                : "expected " + wn + "/" + wd + ", got " + r.getNumerator() + "/" + r.getDenominator();
    }
}
