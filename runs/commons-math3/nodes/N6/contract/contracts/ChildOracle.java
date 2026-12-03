package examples.math3.w2;

import architect.harness.Oracle;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.math3.exception.MathArithmeticException;

/**
 * Executable mirror of N5's and N6's contracts (contracts/Counting.lean, IntPrimes.lean):
 * exact counting on long, MathArithmeticException exactly on overflow; int primes. Values by
 * BigInteger, independently of the code checked.
 */
public final class ChildOracle implements Oracle {
    static final String CT = "org.apache.commons.math3.util.Counting.";
    static final String IP = "org.apache.commons.math3.primes.IntPrimes.";
    static final BigInteger LMAX = BigInteger.valueOf(Long.MAX_VALUE), OVER = LMAX.add(BigInteger.ONE);
    static final int TABLE = 301;
    static BigInteger[][] S;

    @Override
    public boolean admits(String entry, Object[] a) {
        int n = (Integer) a[0];
        if (entry.startsWith(CT + "binomial") || entry.startsWith(CT + "stirling2")) {
            int k = (Integer) a[1];
            return 0 <= k && k <= n;
        }
        if (entry.startsWith(CT + "factorial") || entry.startsWith(IP + "next")) return n >= 0;
        if (entry.startsWith(IP + "factors")) return n >= 2;
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        int n = (Integer) a[0];
        if (entry.startsWith(CT + "binomial")) return longOutcome(binomial(n, (Integer) a[1]), result, thrown);
        if (entry.startsWith(CT + "factorial")) {
            BigInteger f = BigInteger.ONE;
            for (int i = 2; i <= n && f.compareTo(LMAX) <= 0; i++) f = f.multiply(BigInteger.valueOf(i));
            return longOutcome(f, result, thrown);
        }
        if (entry.startsWith(CT + "stirling2")) {
            int k = (Integer) a[1];
            BigInteger s = stirling(n, k);
            return s == null ? "oracle: S(" + n + "," + k + ") is not computed for this case" : longOutcome(s, result, thrown);
        }
        if (thrown != null) return "threw " + thrown;
        if (entry.startsWith(IP + "isPrime")) {
            boolean want = prime(n);
            return Boolean.valueOf(want).equals(result) ? null : "expected " + want;
        }
        if (entry.startsWith(IP + "next")) {
            long p = n;
            while (!prime(p)) p++;
            return Integer.valueOf((int) p).equals(result) ? null : "expected " + p;
        }
        if (entry.startsWith(IP + "factors")) {
            List<Integer> want = new ArrayList<>();
            long m = n;
            for (long d = 2; d * d <= m; d++) {
                while (m % d == 0) { want.add((int) d); m /= d; }
            }
            if (m > 1) want.add((int) m);
            return want.equals(result) ? null : "expected " + want + ", got " + result;
        }
        return "no contract for " + entry;
    }

    static String longOutcome(BigInteger w, Object result, Throwable thrown) {
        boolean fits = w.compareTo(LMAX) <= 0;
        if (thrown != null) {
            if (thrown.getClass() != MathArithmeticException.class) return "threw " + thrown.getClass().getName();
            return fits ? "threw although " + w + " fits in a long" : null;
        }
        if (!fits) return "returned " + result + " for " + w + ", which does not fit in a long";
        return Long.valueOf(w.longValue()).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static BigInteger binomial(int n, int k) {
        k = Math.min(k, n - k);
        BigInteger r = BigInteger.ONE;
        for (int j = 1; j <= k; j++) {
            r = r.multiply(BigInteger.valueOf((long) n - k + j)).divide(BigInteger.valueOf(j));
            if (r.bitLength() > 64 && j < k) return OVER;      // the partial values only grow
        }
        return r;
    }

    /** S(n, k) for 0 <= k <= n; null where this oracle does not compute it. */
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
        if (k == 2) return OVER;                                   // 2^(n-1) - 1, n >= TABLE
        BigInteger d2 = choose(bn, 3).add(choose(bn, 4).multiply(BigInteger.valueOf(3)));   // S(n, n-2)
        if (k == n - 2) return d2;
        // 3 <= k <= n-3: the row is unimodal, so S(n, k) >= min(S(n, 3), S(n, n-2)), and
        // S(n, 3) > Long.MAX_VALUE for n >= 42
        return d2.compareTo(LMAX) > 0 ? OVER : null;
    }

    static BigInteger choose(BigInteger n, int k) {
        BigInteger r = BigInteger.ONE;
        for (int j = 0; j < k; j++) r = r.multiply(n.subtract(BigInteger.valueOf(j)));
        for (int j = 2; j <= k; j++) r = r.divide(BigInteger.valueOf(j));
        return r;
    }

    static boolean prime(long n) {
        return n >= 2 && BigInteger.valueOf(n).isProbablePrime(100);
    }
}
