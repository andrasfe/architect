package examples.math3.w10;

import java.math.BigInteger;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R84-R87 (wave W10, statements/*.lean): the powers
 * of ArithmeticUtils, computed here exactly in BigInteger, independently of the subject, and
 * isPowerOfTwo.
 *
 * Left open (FREE): the deprecated pow(int, long) and pow(long, long) when k^e does not fit
 * (they document no overflow check; the code wraps around), a null BigInteger base or
 * exponent, and BigInteger powers past 2^28 bits (BigOpen in Powers.lean: |k| >= 2 and
 * e * bitLength(|k|) > 2^28, where the original may throw ArithmeticException or run out of
 * memory). MathArithmeticException is matched with its subclasses (Checked.lean's
 * `throws`); NotPositiveException exactly (`throwsExactly`).
 */
public final class PowOracle implements Oracle {
    static final String P = "org.apache.commons.math3.util.ArithmeticUtils.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String NOTPOS = X + "NotPositiveException", MAE = X + "MathArithmeticException";
    static final BigInteger OPEN_BITS = BigInteger.ONE.shiftLeft(28);

    @Override
    public boolean admits(String entry, Object[] a) {
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        String desc = m.substring(m.indexOf('('));
        if (m.startsWith("isPowerOfTwo")) {
            long n = (Long) a[0];
            boolean w = n > 0 && BigInteger.valueOf(n).bitCount() == 1;
            if (thrown != null) return "threw " + thrown;
            return result instanceof Boolean && (Boolean) result == w ? null : "expected " + w + ", got " + result;
        }
        if (a[0] == null || a[1] == null) return Oracle.FREE;
        BigInteger e = a[1] instanceof BigInteger ? (BigInteger) a[1] : BigInteger.valueOf(((Number) a[1]).longValue());
        if (e.signum() < 0) return throwsExactly(thrown, NOTPOS);
        BigInteger k = a[0] instanceof BigInteger ? (BigInteger) a[0] : BigInteger.valueOf(((Number) a[0]).longValue());
        int bits = desc.endsWith(")I") ? 32 : desc.endsWith(")J") ? 64 : 0;
        // |k| >= 2 to a power above 64 fits in no long: not built
        boolean small = k.abs().compareTo(BigInteger.ONE) <= 0 || e.compareTo(BigInteger.valueOf(64)) <= 0;
        BigInteger w = bits > 0 && !small ? null : power(k, e);
        if (bits > 0) {
            boolean fits = w != null && w.bitLength() < bits;
            if (!fits) {
                if (desc.equals("(IJ)I") || desc.equals("(JJ)J")) return Oracle.FREE;
                return throwsA(thrown, MAE);
            }
            if (thrown != null) return "threw " + thrown + ", expected " + w;
            long r = ((Number) result).longValue();
            boolean typed = bits == 32 ? result instanceof Integer : result instanceof Long;
            return typed && r == w.longValue() ? null : "expected " + w + ", got " + result;
        }
        if (w == null) return Oracle.FREE;
        if (thrown != null) return "threw " + thrown + ", expected " + w;
        return w.equals(result) ? null : "expected " + w + ", got " + result;
    }

    /** k^e exactly for e >= 0; null in BigOpen (|k| >= 2 and e * bitLength(|k|) > 2^28). Such a
     *  power does not fit in a long either, which is all the int and long entries ask. */
    static BigInteger power(BigInteger k, BigInteger e) {
        if (k.signum() == 0) return e.signum() == 0 ? BigInteger.ONE : BigInteger.ZERO;
        if (k.abs().equals(BigInteger.ONE)) return k.signum() > 0 || !e.testBit(0) ? BigInteger.ONE : BigInteger.ONE.negate();
        if (e.multiply(BigInteger.valueOf(k.abs().bitLength())).compareTo(OPEN_BITS) > 0) return null;
        return k.pow(e.intValue());
    }

    /** t is an instance of cls (by name, through its superclasses). */
    static String throwsA(Throwable t, String cls) {
        for (Class<?> c = t == null ? null : t.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals(cls)) return null;
        }
        return "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }
}
