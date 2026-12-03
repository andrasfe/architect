package org.apache.commons.math3.primes;

import java.util.ArrayList;
import java.util.List;

/**
 * N6: primes of int, deterministic. isPrime by Miller-Rabin with the bases 2, 7 and 61,
 * which decide every n < 4,759,123,141 exactly (Jaeschke 1993), so every int; next and
 * factors by plain search and trial division. The callers check the arguments.
 */
final class IntPrimes {
    private IntPrimes() {
    }

    static boolean isPrime(int n) {
        if (n < 2) {
            return false;
        }
        for (int p : new int[] {2, 3, 5, 7, 11, 13, 61}) {
            if (n % p == 0) {
                return n == p;
            }
        }
        long d = n - 1;
        int s = 0;
        while ((d & 1) == 0) {
            d >>= 1;
            s++;
        }
        for (int a : new int[] {2, 7, 61}) {
            if (!passes(a, d, s, n)) {
                return false;
            }
        }
        return true;
    }

    /** One Miller-Rabin round: n - 1 = d 2^s with d odd; products of residues fit in a long. */
    private static boolean passes(long a, long d, int s, long n) {
        long x = pow(a, d, n);
        if (x == 1 || x == n - 1) {
            return true;
        }
        for (int r = 1; r < s; r++) {
            x = x * x % n;
            if (x == n - 1) {
                return true;
            }
        }
        return false;
    }

    private static long pow(long b, long e, long n) {
        long r = 1;
        b %= n;
        while (e > 0) {
            if ((e & 1) == 1) {
                r = r * b % n;
            }
            b = b * b % n;
            e >>= 1;
        }
        return r;
    }

    /** The smallest prime >= n, for n >= 0 (it fits: 2^31 - 1 is prime). */
    static int next(int n) {
        if (n <= 2) {
            return 2;
        }
        long c = n | 1;
        while (!isPrime((int) c)) {
            c += 2;
        }
        return (int) c;
    }

    /** The prime factors of n >= 2 with multiplicity, smallest first. */
    static List<Integer> factors(int n) {
        final List<Integer> out = new ArrayList<Integer>();
        long m = n;
        for (long p = 2; p * p <= m; p += p == 2 ? 1 : 2) {
            while (m % p == 0) {
                out.add((int) p);
                m /= p;
            }
        }
        if (m > 1) {
            out.add((int) m);
        }
        return out;
    }
}
