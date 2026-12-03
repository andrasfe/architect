package org.apache.commons.math3.util;

import java.math.BigInteger;

/**
 * N22: the arithmetic of ArithmeticUtils' powers. Whether k^e fits in an int or a long, k^e
 * wrapped to 32 or 64 bits (Java's int and long multiplication), and k^e in BigInteger.
 * No state, no exceptions of its own.
 */
final class Exponentiation {
    private Exponentiation() {
    }

    /** e >= 0 and k^e lies in [-2^31, 2^31). */
    static boolean fits(int k, int e) {
        return fitsIn(BigInteger.valueOf(k), e, 31);
    }

    /** e >= 0 and k^e lies in [-2^63, 2^63). */
    static boolean fits(long k, int e) {
        return fitsIn(BigInteger.valueOf(k), e, 63);
    }

    /** k^e (e >= 0) has at most `bits` bits besides the sign, in two's complement. */
    private static boolean fitsIn(BigInteger k, int e, int bits) {
        if (e < 0) {
            return false;
        }
        if (k.abs().compareTo(BigInteger.ONE) <= 0) {
            return true;                         // 0, 1 and -1 to any power: 0, 1 or -1
        }
        return e <= bits + 1 && k.pow(e).bitLength() <= bits;
    }

    /** k^e mod 2^32 as a signed int, for e >= 0: square and multiply in int arithmetic. */
    static int wrapped(int k, long e) {
        int result = 1;
        int k2p = k;
        while (e != 0) {
            if ((e & 0x1) != 0) {
                result *= k2p;
            }
            k2p *= k2p;
            e >>= 1;
        }
        return result;
    }

    /** k^e mod 2^64 as a signed long, for e >= 0: square and multiply in long arithmetic. */
    static long wrapped(long k, long e) {
        long result = 1L;
        long k2p = k;
        while (e != 0) {
            if ((e & 0x1) != 0) {
                result *= k2p;
            }
            k2p *= k2p;
            e >>= 1;
        }
        return result;
    }

    /** k^e for a non-null k and e >= 0 (past 2^28 bits the contract leaves the outcome open). */
    static BigInteger big(BigInteger k, BigInteger e) {
        if (k.signum() == 0) {
            return e.signum() == 0 ? BigInteger.ONE : BigInteger.ZERO;
        }
        if (k.abs().equals(BigInteger.ONE)) {
            return k.signum() > 0 || !e.testBit(0) ? BigInteger.ONE : BigInteger.ONE.negate();
        }
        if (e.bitLength() >= 32) {
            // |k| >= 2 and e >= 2^31: k^e has more than 2^31 bits, past BigInteger's range
            throw new ArithmeticException("BigInteger would overflow supported range");
        }
        return k.pow(e.intValue());
    }
}
