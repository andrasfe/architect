package examples.math3;

import architect.harness.Oracle;
import java.math.BigInteger;
import org.apache.commons.math3.exception.MathArithmeticException;
import org.apache.commons.math3.fraction.Fraction;

/** Executable mirror of N1's contract (contracts/Of.lean): the exact value with BigInteger. */
public final class ChildOracle implements Oracle {
    static final BigInteger MIN = BigInteger.valueOf(Integer.MIN_VALUE), MAX = BigInteger.valueOf(Integer.MAX_VALUE);

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!entry.equals("org.apache.commons.math3.fraction.Rationals.of(JJ)Lorg/apache/commons/math3/fraction/Fraction;")) {
            return "no contract for " + entry;
        }
        BigInteger n = BigInteger.valueOf((Long) a[0]), d = BigInteger.valueOf((Long) a[1]);
        boolean rep = false;
        BigInteger[] w = null;
        if (d.signum() != 0) {
            if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
            BigInteger g = n.gcd(d);
            w = new BigInteger[] {n.divide(g), d.divide(g)};
            rep = fits(w[0]) && fits(w[1]);
        }
        if (thrown != null) {
            if (!(thrown instanceof MathArithmeticException)) return "threw " + thrown.getClass().getName();
            return rep ? "threw although " + w[0] + "/" + w[1] + " is representable" : null;
        }
        if (!rep) return "returned for " + a[0] + "/" + a[1] + ", which is zero-denominator or not representable";
        if (!(result instanceof Fraction)) return "must return a Fraction";
        Fraction r = (Fraction) result;
        return r.getNumerator() == w[0].intValue() && r.getDenominator() == w[1].intValue() ? null
            : "expected " + w[0] + "/" + w[1] + ", got " + r.getNumerator() + "/" + r.getDenominator();
    }

    static boolean fits(BigInteger x) {
        return x.compareTo(MIN) >= 0 && x.compareTo(MAX) <= 0;
    }
}
