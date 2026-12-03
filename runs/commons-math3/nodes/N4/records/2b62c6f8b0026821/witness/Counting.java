package org.apache.commons.math3.util;

import org.apache.commons.math3.exception.MathArithmeticException;

/**
 * N5: exact counting on long, the one place for its overflow policy. Each function returns
 * the exact value, or throws MathArithmeticException exactly when that value does not fit
 * in a long. The arguments are checked by the caller (0 <= k <= n, n >= 0).
 */
final class Counting {
    private Counting() {
    }

    /** n choose k, by C(m, j) = C(m - 1, j - 1) * m / j over the smaller of k and n - k. The
     *  partial values C(n - k + j, j) only grow, so the first overflow is final. */
    static long binomial(int n, int k) {
        final int m = Math.min(k, n - k);
        long r = 1;
        for (int j = 1; j <= m; j++) {
            final long i = (long) n - m + j;
            final long d = gcd(i, j);
            r = times(r / (j / d), i / d);      // j/d divides r: it is coprime to i/d
        }
        return r;
    }

    /** n! for n >= 0. */
    static long factorial(int n) {
        long r = 1;
        for (int i = 2; i <= n; i++) {
            r = times(r, i);
        }
        return r;
    }

    /**
     * S(n, k), the Stirling number of the second kind, for 0 <= k <= n. Along the diagonals
     * D_j(m) = S(m, m - j): D_0 = 1, D_j(j) = 0 for j > 0, and, from
     * S(m, k) = k S(m - 1, k) + S(m - 1, k - 1),
     * D_j(m) = (m - j) * D_(j-1)(m - 1) + D_j(m - 1). Every term is non-negative, so a value
     * past Long.MAX_VALUE is kept as OVER and stays OVER in every sum and product it enters:
     * the result is exact or OVER, and OVER only when S(n, k) does not fit.
     */
    static long stirling2(int n, int k) {
        if (k == n) {
            return 1;
        }
        if (k == 0) {
            return 0;
        }
        if (k == 1) {
            return 1;
        }
        if (k == 2) {
            if (n >= 65) {
                throw new MathArithmeticException();       // 2^(n-1) - 1 >= 2^64 - 1
            }
            return (1L << (n - 1)) - 1;
        }
        if (k == n - 1) {
            return binomial(n, 2);
        }
        // 3 <= k <= n - 2: S(n, k) >= min(S(n, 3), S(n, n - 2)) (the row is unimodal), and
        // S(n, n - 2) >= 3 C(n, 4) > Long.MAX_VALUE once n >= 200000
        if (n >= 200000) {
            throw new MathArithmeticException();
        }
        final int jmax = n - k;
        long[] prev = new long[n + 1];                     // D_(j-1)(m), m = 0..n
        java.util.Arrays.fill(prev, 1);                    // D_0(m) = 1
        long[] cur = new long[n + 1];
        for (int j = 1; j <= jmax; j++) {
            cur[j] = 0;                                    // D_j(j) = S(j, 0) = 0
            for (int m = j + 1; m <= n; m++) {
                cur[m] = plus(timesOver(m - j, prev[m - 1]), cur[m - 1]);
            }
            if (cur[n] == OVER && n >= 42) {
                // S(n, n - j) and S(n, 3) (>= (3^n)/6 - 2^(n-1)) are past Long.MAX_VALUE,
                // and so is every S(n, k) between them
                throw new MathArithmeticException();
            }
            final long[] t = prev;
            prev = cur;
            cur = t;
        }
        if (prev[n] == OVER) {
            throw new MathArithmeticException();
        }
        return prev[n];
    }

    private static final long OVER = -1;

    private static long timesOver(long a, long b) {
        if (b == OVER) {
            return a == 0 ? 0 : OVER;
        }
        try {
            return Math.multiplyExact(a, b);
        } catch (ArithmeticException e) {
            return OVER;                       // both are non-negative: the product is past MAX
        }
    }

    private static long plus(long a, long b) {
        if (a == OVER || b == OVER) {
            return OVER;
        }
        final long s = a + b;
        return s < 0 ? OVER : s;
    }

    private static long times(long a, long b) {
        try {
            return Math.multiplyExact(a, b);
        } catch (ArithmeticException e) {
            throw new MathArithmeticException();
        }
    }

    private static long gcd(long a, long b) {
        while (b != 0) {
            final long t = a % b;
            a = b;
            b = t;
        }
        return a;
    }
}
