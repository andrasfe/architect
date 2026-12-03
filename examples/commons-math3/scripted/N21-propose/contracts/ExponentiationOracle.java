package examples.math3.w10;

import java.math.BigInteger;

import architect.harness.Oracle;

/**
 * Executable mirror of N22's contract (contracts/Exponentiation.lean), computed exactly in
 * BigInteger, independently of the witness: fits is e >= 0 with k^e in the int (long) range,
 * wrapped is k^e reduced to 32 (64) bit two's complement, big is k^e. A negative exponent for
 * wrapped and big, and a null BigInteger, are outside the precondition; big past 2^28 bits
 * (BigOpen: |k| >= 2 and e * bitLength(|k|) > 2^28) is left open (FREE).
 */
public final class ExponentiationOracle implements Oracle {
    static final String P = "org.apache.commons.math3.util.Exponentiation.";
    static final BigInteger OPEN_BITS = BigInteger.ONE.shiftLeft(28);
    static final BigInteger TWO_64 = BigInteger.ONE.shiftLeft(64);

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.startsWith(P + "fits(")) return true;
        if (a[0] == null || a[1] == null) return false;
        return exp(a[1]).signum() >= 0;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        String desc = m.substring(m.indexOf('('));
        BigInteger e = exp(a[1]);
        BigInteger k = a[0] instanceof BigInteger ? (BigInteger) a[0] : BigInteger.valueOf(((Number) a[0]).longValue());
        if (desc.endsWith("BigInteger;") && power(k, e) == null) return Oracle.FREE;
        if (thrown != null) return "threw " + thrown;
        switch (desc) {
            case "(II)Z":
            case "(JI)Z": {
                int bits = desc.equals("(II)Z") ? 32 : 64;
                boolean w = false;
                if (e.signum() >= 0) {
                    if (k.abs().compareTo(BigInteger.ONE) <= 0) {
                        w = true;
                    } else if (e.compareTo(BigInteger.valueOf(bits)) <= 0) {
                        w = k.pow(e.intValue()).bitLength() < bits;
                    }
                }
                return result instanceof Boolean && (Boolean) result == w ? null : "expected " + w + ", got " + result;
            }
            case "(IJ)I":
            case "(JJ)J": {
                // k^e mod 2^64 by square and multiply on exact residues (independent of Java's overflow)
                BigInteger r = k.modPow(e, TWO_64);
                long w64 = r.longValue();
                if (desc.equals("(IJ)I")) {
                    int w = (int) w64;   // the low 32 bits of k^e mod 2^64 are k^e mod 2^32
                    return result instanceof Integer && (Integer) result == w ? null : "expected " + w + ", got " + result;
                }
                return result instanceof Long && (Long) result == w64 ? null : "expected " + w64 + ", got " + result;
            }
            default: {
                BigInteger w = power(k, e);
                if (w == null) return Oracle.FREE;
                return w.equals(result) ? null : "expected " + w + ", got " + result;
            }
        }
    }

    static BigInteger exp(Object x) {
        return x instanceof BigInteger ? (BigInteger) x : BigInteger.valueOf(((Number) x).longValue());
    }

    /** k^e exactly for e >= 0; null in BigOpen (|k| >= 2 and e * bitLength(|k|) > 2^28). */
    static BigInteger power(BigInteger k, BigInteger e) {
        if (k.signum() == 0) return e.signum() == 0 ? BigInteger.ONE : BigInteger.ZERO;
        if (k.abs().equals(BigInteger.ONE)) return k.signum() > 0 || !e.testBit(0) ? BigInteger.ONE : BigInteger.ONE.negate();
        if (e.multiply(BigInteger.valueOf(k.abs().bitLength())).compareTo(OPEN_BITS) > 0) return null;
        return k.pow(e.intValue());
    }
}
