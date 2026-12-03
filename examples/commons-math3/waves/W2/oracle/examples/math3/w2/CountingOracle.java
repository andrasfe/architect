package examples.math3.w2;

import architect.harness.Oracle;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.math3.exception.MathArithmeticException;

/**
 * Executable mirror of the root statements R16-R21 (wave W2, statements/*.lean): exact
 * counting (binomial coefficients, factorials, Stirling numbers of the second kind) and
 * primes. Values are computed with BigInteger, independently of the subject.
 */
public final class CountingOracle implements Oracle {
    static final String CU = "org.apache.commons.math3.util.CombinatoricsUtils.";
    static final String PR = "org.apache.commons.math3.primes.Primes.";
    static final String NPE = "org.apache.commons.math3.exception.NotPositiveException";
    static final String NTL = "org.apache.commons.math3.exception.NumberIsTooLargeException";
    static final String MIAE = "org.apache.commons.math3.exception.MathIllegalArgumentException";
    static final BigInteger LMAX = BigInteger.valueOf(Long.MAX_VALUE);
    static final int TABLE = 301;           // Stirling numbers S(n, k) for n < TABLE, exactly
    static BigInteger[][] S;

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.startsWith(CU + "binomialCoefficient")) {
            int n = (Integer) a[0], k = (Integer) a[1];
            return !(k < 0 && n >= 0);          // outside 0 <= k <= n, and not an argument error
        }
        if (entry.startsWith(CU + "stirlingS2")) {
            int n = (Integer) a[0], k = (Integer) a[1];
            return !(k == 2 && n >= 65);        // the original's undocumented wraparound: open
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (entry.startsWith(CU + "binomialCoefficient")) {
            int n = (Integer) a[0], k = (Integer) a[1];
            if (k > n) return throwsExactly(thrown, NTL);
            if (n < 0) return throwsExactly(thrown, NPE);
            return longOutcome(binomial(n, k), result, thrown, false);
        }
        if (entry.startsWith(CU + "factorial")) {
            int n = (Integer) a[0];
            if (n < 0) return throwsExactly(thrown, NPE);
            BigInteger f = BigInteger.ONE;
            for (int i = 2; i <= n && f.compareTo(LMAX) <= 0; i++) f = f.multiply(BigInteger.valueOf(i));
            return longOutcome(f, result, thrown, false);
        }
        if (entry.startsWith(CU + "stirlingS2")) {
            int n = (Integer) a[0], k = (Integer) a[1];
            if (k < 0) return throwsExactly(thrown, NPE);
            if (k > n) return throwsExactly(thrown, NTL);
            return longOutcome(stirling(n, k), result, thrown, n >= 26 && 3 <= k && k <= n - 2);
        }
        if (entry.startsWith(PR + "isPrime")) {
            if (thrown != null) return "threw " + thrown;
            boolean want = prime((Integer) a[0]);
            return Boolean.valueOf(want).equals(result) ? null : "expected " + want;
        }
        if (entry.startsWith(PR + "nextPrime")) {
            int n = (Integer) a[0];
            if (n < 0) return throwsExactly(thrown, MIAE);
            if (thrown != null) return "threw " + thrown;
            long p = n;
            while (!prime(p)) p++;
            return Integer.valueOf((int) p).equals(result) && p <= Integer.MAX_VALUE ? null : "expected " + p;
        }
        if (entry.startsWith(PR + "primeFactors")) {
            int n = (Integer) a[0];
            if (n < 2) return throwsExactly(thrown, MIAE);
            if (thrown != null) return "threw " + thrown;
            List<Integer> want = new ArrayList<>();
            long m = n;
            for (long d = 2; d * d <= m; d++) {
                while (m % d == 0) { want.add((int) d); m /= d; }
            }
            if (m > 1) want.add((int) m);
            return want.equals(result) ? null : "expected " + want + ", got " + result;
        }
        return "no root statement for " + entry;
    }

    /** A long-valued outcome whose exact value is w: w if it fits, MathArithmeticException
     *  exactly when it does not. With `overflowAllowed`, MathArithmeticException is also
     *  allowed for a value that fits, and both outcomes are left open (FREE). */
    static String longOutcome(BigInteger w, Object result, Throwable thrown, boolean overflowAllowed) {
        boolean fits = w.compareTo(LMAX) <= 0;
        if (thrown != null) {
            if (thrown.getClass() != MathArithmeticException.class) return "threw " + thrown.getClass().getName();
            if (!fits) return null;
            return overflowAllowed ? FREE : "threw although " + w + " fits in a long";
        }
        if (!fits) return "returned " + result + " for " + w + ", which does not fit in a long";
        if (!Long.valueOf(w.longValue()).equals(result)) return "expected " + w + ", got " + result;
        return overflowAllowed ? FREE : null;
    }

    static String throwsExactly(Throwable thrown, String cls) {
        if (thrown == null) return "returned, expected " + cls;
        return thrown.getClass().getName().equals(cls) ? null : "threw " + thrown.getClass().getName() + ", expected " + cls;
    }

    static BigInteger binomial(int n, int k) {
        k = Math.min(k, n - k);
        BigInteger r = BigInteger.ONE;
        for (int j = 1; j <= k; j++) {
            r = r.multiply(BigInteger.valueOf((long) n - k + j)).divide(BigInteger.valueOf(j));
            if (r.bitLength() > 64 && j < k) {
                // the partial products C(n-k+j, j) only grow: past 2^64 the result cannot fit
                return LMAX.add(BigInteger.ONE);
            }
        }
        return r;
    }

    /** S(n, k) for 0 <= k <= n, exactly, or a value just past Long.MAX_VALUE when it is past it. */
    static synchronized BigInteger stirling(int n, int k) {
        if (n < TABLE) {
            if (S == null) {
                S = new BigInteger[TABLE][];
                for (int i = 0; i < TABLE; i++) {
                    S[i] = new BigInteger[i + 1];
                    for (int j = 0; j <= i; j++) {
                        S[i][j] = i == 0 ? BigInteger.ONE : j == 0 ? BigInteger.ZERO
                                : (j < i ? S[i - 1][j].multiply(BigInteger.valueOf(j)) : BigInteger.ZERO).add(S[i - 1][j - 1]);
                    }
                }
            }
            return S[n][k];
        }
        BigInteger bn = BigInteger.valueOf(n);
        if (k == 0) return BigInteger.ZERO;
        if (k == 1 || k == n) return BigInteger.ONE;
        if (k == n - 1) return choose(bn, 2);
        if (k == 2) return n >= 65 ? LMAX.add(BigInteger.ONE) : BigInteger.ONE.shiftLeft(n - 1).subtract(BigInteger.ONE);
        // 3 <= k <= n-2, n >= TABLE: S(n, k) >= min(S(n, 3), S(n, n-2)) (rows are log-concave,
        // so unimodal), and S(n, 3) > Long.MAX_VALUE for n >= 42; so once S(n, n-2) is past
        // it, so is S(n, k). Otherwise walk the diagonals S(m, m-j), capped past MAX.
        BigInteger d2 = choose(bn, 3).add(choose(bn, 4).multiply(BigInteger.valueOf(3)));
        if (k == n - 2 || d2.compareTo(LMAX) > 0) return k == n - 2 ? d2 : LMAX.add(BigInteger.ONE);
        BigInteger over = LMAX.add(BigInteger.ONE);
        BigInteger[] prev = new BigInteger[n + 1], cur = new BigInteger[n + 1];
        java.util.Arrays.fill(prev, BigInteger.ONE);
        for (int j = 1; j <= n - k; j++) {
            cur[j] = BigInteger.ZERO;
            for (int m = j + 1; m <= n; m++) {
                BigInteger v = BigInteger.valueOf(m - j).multiply(prev[m - 1]).add(cur[m - 1]);
                cur[m] = v.compareTo(LMAX) > 0 ? over : v;
            }
            if (cur[n].equals(over)) return over;
            BigInteger[] t = prev; prev = cur; cur = t;
        }
        return prev[n];
    }

    static BigInteger choose(BigInteger n, int k) {
        BigInteger r = BigInteger.ONE;
        for (int j = 0; j < k; j++) r = r.multiply(n.subtract(BigInteger.valueOf(j)));
        for (int j = 2; j <= k; j++) r = r.divide(BigInteger.valueOf(j));
        return r;
    }

    /** Trial division: deterministic, and at most 46341 steps for an int. */
    static boolean prime(long n) {
        if (n < 2) return false;
        for (long d = 2; d * d <= n; d++) if (n % d == 0) return false;
        return true;
    }
}
