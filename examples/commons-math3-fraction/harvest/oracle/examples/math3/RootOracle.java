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
 * A result is "representable" when its lowest-terms form n/d, with d > 0, has n and d in int
 * range. Where the statements allow MathArithmeticException beyond the unrepresentable case,
 * it is for intermediate values the Javadoc names (the products of the operands' parts, or an
 * operand at Integer.MIN_VALUE): see each statement.
 */
public final class RootOracle implements Oracle {
    static final String F = "Lorg/apache/commons/math3/fraction/Fraction;";
    static final String P = "org.apache.commons.math3.fraction.Fraction.";
    static final BigInteger MIN = BigInteger.valueOf(Integer.MIN_VALUE), MAX = BigInteger.valueOf(Integer.MAX_VALUE);

    @Override
    public Object object(String name) {
        if (!name.startsWith("f:")) return null;
        String[] nd = name.substring(2).split("/");
        return new Fraction(Integer.parseInt(nd[0]), Integer.parseInt(nd[1]));
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        for (Object x : a) if (x == null) return false;     // null arguments are outside every statement
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        if (m.equals("getReducedFraction(II)" + F)) {
            int n = (Integer) a[0], d = (Integer) a[1];
            if (d == 0) return mustThrow(thrown);
            return value(q(BigInteger.valueOf(n), BigInteger.valueOf(d)), result, thrown,
                         n == Integer.MIN_VALUE || d == Integer.MIN_VALUE);
        }
        if (m.equals("toString()Ljava/lang/String;")) {
            if (thrown != null) return "threw " + thrown;
            Fraction x = (Fraction) a[0];
            int n = x.getNumerator(), d = x.getDenominator();
            String want = d == 1 ? Integer.toString(n) : n == 0 ? "0" : n + " / " + d;
            return want.equals(result) ? null : "expected \"" + want + "\"";
        }
        Fraction x = (Fraction) a[0];
        BigInteger[] u = parts(x);
        boolean xmin = x.getNumerator() == Integer.MIN_VALUE;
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
                BigInteger[] v = parts((Fraction) a[1]);
                int want = u[0].multiply(v[1]).compareTo(v[0].multiply(u[1]));
                return Integer.valueOf(want).equals(result) ? null : "expected " + want;
            }
            case "doubleValue()D": {
                if (thrown != null) return "threw " + thrown;
                double want = (double) x.getNumerator() / (double) x.getDenominator();
                return Double.valueOf(want).equals(result) ? null : "expected " + want;
            }
            default:
                break;
        }
        boolean isInt = m.endsWith("(I)" + F);
        BigInteger[] v = isInt ? new BigInteger[] {BigInteger.valueOf((Integer) a[1]), BigInteger.ONE} : parts((Fraction) a[1]);
        boolean vmin = isInt ? (Integer) a[1] == Integer.MIN_VALUE : ((Fraction) a[1]).getNumerator() == Integer.MIN_VALUE;
        boolean products = !fits(u[0].multiply(v[1])) || !fits(v[0].multiply(u[1])) || !fits(u[1].multiply(v[1]));
        String op = m.substring(0, m.indexOf('('));
        if (isInt && (op.equals("add") || op.equals("subtract"))) {
            // R5: exact while numerator +/- i * denominator fits in an int; beyond that the
            // statement says nothing (the old code wraps silently: observations.json)
            BigInteger t = op.equals("add") ? u[0].add(v[0].multiply(u[1])) : u[0].subtract(v[0].multiply(u[1]));
            if (!fits(v[0].multiply(u[1])) || !fits(t)) return null;
            return value(q(t, u[1]), result, thrown, false);
        }
        switch (op) {
            case "add":
                return value(q(u[0].multiply(v[1]).add(v[0].multiply(u[1])), u[1].multiply(v[1])), result, thrown, products || xmin || vmin);
            case "subtract":
                return value(q(u[0].multiply(v[1]).subtract(v[0].multiply(u[1])), u[1].multiply(v[1])), result, thrown, products || xmin || vmin);
            case "multiply":
                return value(q(u[0].multiply(v[0]), u[1].multiply(v[1])), result, thrown, products || xmin || vmin);
            case "divide":
                if (v[0].signum() == 0) return mustThrow(thrown);
                return value(q(u[0].multiply(v[1]), u[1].multiply(v[0])), result, thrown, products || xmin || vmin);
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

    /** The exact value w: returned when representable and nothing else allows a throw;
     *  MathArithmeticException allowed when w is not representable or `mayThrow`. */
    static String value(BigInteger[] w, Object result, Throwable thrown, boolean mayThrow) {
        boolean rep = fits(w[0]) && fits(w[1]);
        if (thrown != null) {
            if (!(thrown instanceof MathArithmeticException)) return "threw " + thrown.getClass().getName();
            return !rep || mayThrow ? null : "threw although " + w[0] + "/" + w[1] + " is representable";
        }
        if (!(result instanceof Fraction)) return "must return a Fraction";
        Fraction r = (Fraction) result;
        if (!rep) return "returned " + r.getNumerator() + "/" + r.getDenominator() + " for " + w[0] + "/" + w[1] + ", which is not representable";
        return r.getNumerator() == w[0].intValue() && r.getDenominator() == w[1].intValue() ? null
            : "expected " + w[0] + "/" + w[1] + ", got " + r.getNumerator() + "/" + r.getDenominator();
    }
}
