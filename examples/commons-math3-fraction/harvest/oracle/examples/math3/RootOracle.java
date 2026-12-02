package examples.math3;

import architect.harness.Oracle;
import java.math.BigInteger;
import org.apache.commons.math3.exception.MathArithmeticException;
import org.apache.commons.math3.fraction.Fraction;

/**
 * Executable mirror of the root statements R1-R10 (statements/*.lean), for checks on HotSpot.
 * Untrusted, and pinned by digest next to the statements. The exact value of every operation
 * is computed with BigInteger, independently of the subject's arithmetic; the subject's
 * fractions are read only through the observers getNumerator() and getDenominator().
 *
 * Objects "f:N/D" are made with the two-int constructor (reduced, sign on the numerator), the
 * one way a client makes a fraction from two ints.
 *
 * The operands are read before the call (admits) and again after it: every statement keeps
 * its arguments unchanged (Fraction is immutable), and the expected value is the one of the
 * operands as they were.
 *
 * A result is "representable" when its lowest-terms form n/d, with d > 0, has n and d in int
 * range. An operation returns its exact value when that is representable, and may throw
 * MathArithmeticException otherwise. Where the original also throws on some representable
 * results, the statement allows exactly those (Spurious*, below, as in Fraction.lean); a
 * refactoring may throw there or return the exact value, so such a case is FREE: it is not
 * compared with the original.
 */
public final class RootOracle implements Oracle {
    static final String F = "Lorg/apache/commons/math3/fraction/Fraction;";
    static final String P = "org.apache.commons.math3.fraction.Fraction.";
    static final BigInteger MIN = BigInteger.valueOf(Integer.MIN_VALUE), MAX = BigInteger.valueOf(Integer.MAX_VALUE);

    /** The observations of the arguments taken before the call: {n, d} per Fraction, else null. */
    private BigInteger[][] before;

    @Override
    public Object object(String name) {
        if (!name.startsWith("f:")) return null;
        String[] nd = name.substring(2).split("/");
        return new Fraction(Integer.parseInt(nd[0]), Integer.parseInt(nd[1]));
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        for (Object x : a) if (x == null) return false;     // null arguments are outside every statement
        before = new BigInteger[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof Fraction) before[i] = parts((Fraction) a[i]);
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] == null) continue;
            BigInteger[] now = parts((Fraction) a[i]);
            if (!now[0].equals(before[i][0]) || !now[1].equals(before[i][1])) {
                return "argument " + i + " changed from " + before[i][0] + "/" + before[i][1] + " to " + now[0] + "/" + now[1];
            }
        }
        String m = entry.substring(P.length());
        if (m.equals("getReducedFraction(II)" + F)) {
            int n = (Integer) a[0], d = (Integer) a[1];
            if (d == 0) return mustThrow(thrown);
            // R1: the original throws for MIN_VALUE / d with d < 0, d != MIN_VALUE
            return value(q(BigInteger.valueOf(n), BigInteger.valueOf(d)), result, thrown,
                         n == Integer.MIN_VALUE && d < 0 && d != Integer.MIN_VALUE);
        }
        BigInteger[] u = before[0];
        if (m.equals("toString()Ljava/lang/String;")) {
            if (thrown != null) return "threw " + thrown;
            String want = u[1].equals(BigInteger.ONE) ? u[0].toString() : u[0].signum() == 0 ? "0" : u[0] + " / " + u[1];
            return want.equals(result) ? null : "expected \"" + want + "\"";
        }
        switch (m) {
            case "negate()" + F:
                return value(new BigInteger[] {u[0].negate(), u[1]}, result, thrown, false);
            case "abs()" + F:
                return value(new BigInteger[] {u[0].abs(), u[1]}, result, thrown, false);
            case "reciprocal()" + F:
                if (u[0].signum() == 0) return mustThrow(thrown);
                return value(q(u[1], u[0]), result, thrown, false);
            case "compareTo(" + F + ")I": {
                if (thrown != null) return "threw " + thrown;
                BigInteger[] v = before[1];
                int want = u[0].multiply(v[1]).compareTo(v[0].multiply(u[1]));
                return Integer.valueOf(want).equals(result) ? null : "expected " + want;
            }
            case "doubleValue()D": {
                if (thrown != null) return "threw " + thrown;
                double want = u[0].doubleValue() / u[1].doubleValue();
                return Double.valueOf(want).equals(result) ? null : "expected " + want;
            }
            default:
                break;
        }
        boolean isInt = m.endsWith("(I)" + F);
        BigInteger[] v = isInt ? new BigInteger[] {BigInteger.valueOf((Integer) a[1]), BigInteger.ONE} : before[1];
        String op = m.substring(0, m.indexOf('('));
        if (isInt && (op.equals("add") || op.equals("subtract"))) {
            // R6, R7: exact while n +/- i*d fits in an int; beyond that the statement leaves the
            // value open (the old code wraps around: observations.json), but it is still a
            // Fraction or a MathArithmeticException
            BigInteger t = op.equals("add") ? u[0].add(v[0].multiply(u[1])) : u[0].subtract(v[0].multiply(u[1]));
            if (fits(t)) return value(q(t, u[1]), result, thrown, false);
            if (thrown != null) return thrown instanceof MathArithmeticException ? FREE : "threw " + thrown.getClass().getName();
            if (!(result instanceof Fraction)) return "must return a Fraction";
            parts((Fraction) result);               // its observers answer (SomeFraction)
            return FREE;
        }
        switch (op) {
            case "add":
            case "subtract": {
                // R2, R3: exact; the original also throws when gcd(d, d') = 1 and a product of
                // the parts, or the numerator sum, leaves int range (its 32-bit branch)
                BigInteger t = op.equals("add") ? u[0].multiply(v[1]).add(v[0].multiply(u[1]))
                                                : u[0].multiply(v[1]).subtract(v[0].multiply(u[1]));
                boolean spurious = u[1].gcd(v[1]).equals(BigInteger.ONE)
                        && (!fits(u[0].multiply(v[1])) || !fits(v[0].multiply(u[1])) || !fits(u[1].multiply(v[1])) || !fits(t));
                return value(q(t, u[1].multiply(v[1])), result, thrown, spurious);
            }
            case "multiply":
                // R4, R8: exact; the original cross-cancels, so it throws only when the result is
                // not representable
                return value(q(u[0].multiply(v[0]), u[1].multiply(v[1])), result, thrown, false);
            case "divide":
                // R5, R8: dividing by zero throws; the original also throws when the divisor's
                // numerator is Integer.MIN_VALUE (its reciprocal is not representable)
                if (v[0].signum() == 0) return mustThrow(thrown);
                return value(q(u[0].multiply(v[1]), u[1].multiply(v[0])), result, thrown, v[0].equals(MIN));
            default:
                return "no root statement for " + entry;
        }
    }

    static BigInteger[] parts(Fraction f) {
        return new BigInteger[] {BigInteger.valueOf(f.getNumerator()), BigInteger.valueOf(f.getDenominator())};
    }

    /** n/d in lowest terms with a positive denominator. */
    static BigInteger[] q(BigInteger n, BigInteger d) {
        if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
        BigInteger g = n.gcd(d);
        if (g.signum() == 0) g = BigInteger.ONE;
        return new BigInteger[] {n.divide(g), d.divide(g)};
    }

    static boolean fits(BigInteger x) {
        return x.compareTo(MIN) >= 0 && x.compareTo(MAX) <= 0;
    }

    static String mustThrow(Throwable thrown) {
        return thrown instanceof MathArithmeticException ? null : "expected MathArithmeticException, got " + thrown;
    }

    /** The exact value w: returned when representable and `spurious` does not hold;
     *  MathArithmeticException allowed when w is not representable or `spurious`. Where
     *  `spurious` holds and w is representable, either is fine: FREE. */
    static String value(BigInteger[] w, Object result, Throwable thrown, boolean spurious) {
        boolean rep = fits(w[0]) && fits(w[1]);
        if (thrown != null) {
            if (!(thrown instanceof MathArithmeticException)) return "threw " + thrown.getClass().getName();
            return !rep ? null : spurious ? FREE : "threw although " + w[0] + "/" + w[1] + " is representable";
        }
        if (!(result instanceof Fraction)) return "must return a Fraction";
        Fraction r = (Fraction) result;
        if (!rep) return "returned " + r.getNumerator() + "/" + r.getDenominator() + " for " + w[0] + "/" + w[1] + ", which is not representable";
        if (r.getNumerator() != w[0].intValue() || r.getDenominator() != w[1].intValue()) {
            return "expected " + w[0] + "/" + w[1] + ", got " + r.getNumerator() + "/" + r.getDenominator();
        }
        return spurious ? FREE : null;
    }
}
