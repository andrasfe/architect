package org.apache.commons.math3.fraction;

import java.math.BigInteger;
import org.apache.commons.math3.exception.ZeroException;

/**
 * N8: the one place where BigFraction's normal form is made: lowest terms, the sign on the
 * numerator, zero as 0/1, and ZeroException for a zero denominator. The glue computes every
 * result as an unreduced pair of BigIntegers and hands it here.
 */
final class BigRationals {
    private BigRationals() {
    }

    static BigFraction of(BigInteger n, BigInteger d) {
        if (d.signum() == 0) {
            throw new ZeroException();
        }
        if (n.signum() == 0) {
            return new BigFraction(BigInteger.ZERO, BigInteger.ONE);
        }
        final BigInteger g = n.gcd(d);
        n = n.divide(g);
        d = d.divide(g);
        if (d.signum() < 0) {
            n = n.negate();
            d = d.negate();
        }
        return new BigFraction(n, d);
    }
}
