package examples.math3.w1;

import architect.harness.Oracle;
import java.math.BigInteger;
import org.apache.commons.math3.exception.MathArithmeticException;

/** Executable mirror of N3's contract (contracts/Exact.lean), with BigInteger. */
public final class ExactOracle implements Oracle {
    static final String E = "org.apache.commons.math3.util.Exact.";

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        BigInteger w;
        boolean fits;
        if (entry.equals(E + "toInt(J)I")) {
            w = BigInteger.valueOf((Long) a[0]);
            fits = w.bitLength() < 32;
        } else if (entry.equals(E + "gcd(JJ)J")) {
            w = BigInteger.valueOf((Long) a[0]).gcd(BigInteger.valueOf((Long) a[1]));
            fits = w.bitLength() < 64;
        } else {
            return "no contract for " + entry;
        }
        if (thrown != null) {
            if (!(thrown instanceof MathArithmeticException)) return "threw " + thrown.getClass().getName();
            return fits ? "threw although " + w + " fits" : null;
        }
        if (!fits) return "returned " + result + " for " + w + ", which does not fit";
        Object want = entry.endsWith("I") ? (Object) w.intValue() : (Object) w.longValue();
        return want.equals(result) ? null : "expected " + w + ", got " + result;
    }
}
