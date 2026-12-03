package org.apache.commons.math3.fraction;

import org.apache.commons.math3.exception.MathArithmeticException;

/**
 * N1: the one place where Fraction's overflow policy lives. The glue computes every result
 * exactly as a pair of longs (products of two ints always fit); this reduces it and decides
 * whether it fits a Fraction.
 */
final class Rationals {
    private Rationals() {
    }

    /** n/d in lowest terms with a positive denominator, as a Fraction; MathArithmeticException
     *  when d is zero or the reduced form does not fit in two ints. */
    static Fraction of(long n, long d) {
        if (d == 0) {
            throw new MathArithmeticException();
        }
        if (n == 0) {
            return new Fraction(0, 1);
        }
        // the gcd on non-positive values, where negation cannot overflow
        long a = n > 0 ? -n : n, b = d > 0 ? -d : d;
        while (b != 0) {
            long t = a % b;
            a = b;
            b = t;
        }
        if (a == Long.MIN_VALUE) {          // n = d = Long.MIN_VALUE
            return new Fraction(1, 1);
        }
        long g = -a;
        n /= g;
        d /= g;
        if (d < 0) {
            if (d == Long.MIN_VALUE || n == Long.MIN_VALUE) {
                throw new MathArithmeticException();
            }
            n = -n;
            d = -d;
        }
        if (n < Integer.MIN_VALUE || n > Integer.MAX_VALUE || d > Integer.MAX_VALUE) {
            throw new MathArithmeticException();
        }
        return new Fraction((int) n, (int) d);
    }
}
