package org.apache.commons.math3.util;

import org.apache.commons.math3.exception.MathArithmeticException;

/**
 * N3: the one place for the overflow policy of ArithmeticUtils' checked arithmetic. The
 * glue computes sums, differences and products exactly (in long, or with the JDK's exact
 * operations) and asks this class whether a result fits, and for the gcd.
 */
final class Exact {
    private Exact() {
    }

    /** x as an int; MathArithmeticException when it does not fit. */
    static int toInt(long x) {
        if (x < Integer.MIN_VALUE || x > Integer.MAX_VALUE) {
            throw new MathArithmeticException();
        }
        return (int) x;
    }

    /** The greatest common divisor of |p| and |q| (0 only for gcd(0, 0));
     *  MathArithmeticException when it is 2^63, which a long cannot hold. */
    static long gcd(long p, long q) {
        // Euclid on non-positive values, where negation cannot overflow
        long a = p > 0 ? -p : p, b = q > 0 ? -q : q;
        while (b != 0) {
            long t = a % b;
            a = b;
            b = t;
        }
        if (a == Long.MIN_VALUE) {
            throw new MathArithmeticException();
        }
        return -a;
    }
}
