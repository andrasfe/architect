package examples.math3.w1;

import architect.harness.Oracle;
import java.math.BigInteger;
import org.apache.commons.math3.exception.MathArithmeticException;

/**
 * Executable mirror of the root statements R11-R15 (wave W1, statements/*.lean): checked
 * int and long arithmetic of ArithmeticUtils. The exact value is computed with BigInteger,
 * independently of the subject; a result is returned when it fits (gcd and lcm: as a
 * non-negative value), and MathArithmeticException is thrown exactly when it does not.
 */
public final class CheckedOracle implements Oracle {
    static final String P = "org.apache.commons.math3.util.ArithmeticUtils.";
    static final BigInteger IMIN = BigInteger.valueOf(Integer.MIN_VALUE), IMAX = BigInteger.valueOf(Integer.MAX_VALUE);
    static final BigInteger LMIN = BigInteger.valueOf(Long.MIN_VALUE), LMAX = BigInteger.valueOf(Long.MAX_VALUE);

    @Override
    public Object object(String name) {
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        boolean isLong = m.endsWith("(JJ)J");
        BigInteger x = big(a[0]), y = big(a[1]), w;
        String op = m.substring(0, m.indexOf('('));
        switch (op) {
            case "addAndCheck": w = x.add(y); break;
            case "subAndCheck": w = x.subtract(y); break;
            case "mulAndCheck": w = x.multiply(y); break;
            case "gcd": w = x.gcd(y); break;
            case "lcm": w = x.signum() == 0 || y.signum() == 0 ? BigInteger.ZERO
                                                               : x.multiply(y).abs().divide(x.gcd(y)); break;
            default: return "no root statement for " + entry;
        }
        boolean fits = isLong ? w.compareTo(LMIN) >= 0 && w.compareTo(LMAX) <= 0
                              : w.compareTo(IMIN) >= 0 && w.compareTo(IMAX) <= 0;
        if (thrown != null) {
            if (!(thrown instanceof MathArithmeticException)) return "threw " + thrown.getClass().getName();
            return fits ? "threw although " + w + " is representable" : null;
        }
        if (!fits) return "returned " + result + " for " + w + ", which is not representable";
        Object want = isLong ? (Object) w.longValue() : (Object) w.intValue();
        return want.equals(result) ? null : "expected " + w + ", got " + result;
    }

    static BigInteger big(Object o) {
        return BigInteger.valueOf(((Number) o).longValue());
    }
}
