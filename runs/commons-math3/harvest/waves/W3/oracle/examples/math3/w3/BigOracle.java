package examples.math3.w3;

import architect.harness.Oracle;
import java.math.BigInteger;
import org.apache.commons.math3.fraction.BigFraction;

/**
 * Executable mirror of the root statements R22-R30 (wave W3, statements/*.lean): BigFraction
 * as exact rational arithmetic. Values are computed with BigInteger, independently of the
 * subject; BigFractions are read only through getNumerator() and getDenominator().
 *
 * Objects "b:N/D" are made with the BigInteger constructor (reduced, sign on the numerator),
 * the way a client makes a BigFraction. Every statement keeps its arguments unchanged.
 */
public final class BigOracle implements Oracle {
    static final String P = "org.apache.commons.math3.fraction.BigFraction.";
    static final String BF = "Lorg/apache/commons/math3/fraction/BigFraction;";
    static final String MAE = "org.apache.commons.math3.exception.MathArithmeticException";
    static final String NAE = "org.apache.commons.math3.exception.NullArgumentException";
    static final String ZE = "org.apache.commons.math3.exception.ZeroException";

    private BigInteger[][] before;

    @Override
    public Object object(String name) {
        if (!name.startsWith("b:")) return null;
        String[] nd = name.substring(2).split("/");
        return new BigFraction(new BigInteger(nd[0]), new BigInteger(nd[1]));
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new BigInteger[a.length][];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof BigFraction) before[i] = parts((BigFraction) a[i]);
        String m = entry.substring(P.length());
        if (m.startsWith("getReducedFraction")) return (Integer) a[1] != 0;
        if (m.startsWith("compareTo") && a[1] == null) return false;
        if (m.startsWith("pow(")) {
            if (a[1] == null) return false;
            BigInteger e = a[1] instanceof BigInteger ? (BigInteger) a[1] : BigInteger.valueOf(((Number) a[1]).longValue());
            if (e.abs().compareTo(BigInteger.valueOf(1000)) > 0) return false;
            if (e.signum() < 0 && ((BigFraction) a[0]).getNumerator().signum() == 0) return false;
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        for (int i = 0; i < a.length; i++) {
            if (before[i] == null) continue;
            BigInteger[] now = parts((BigFraction) a[i]);
            if (!now[0].equals(before[i][0]) || !now[1].equals(before[i][1])) return "argument " + i + " changed";
        }
        String m = entry.substring(P.length());
        if (m.startsWith("getReducedFraction")) {
            int n = (Integer) a[0], d = (Integer) a[1];
            if (d == 0) return throwsExactly(thrown, ZE);
            return value(q(BigInteger.valueOf(n), BigInteger.valueOf(d)), result, thrown);
        }
        BigInteger[] u = before[0];
        String op = m.substring(0, m.indexOf('('));
        switch (op) {
            case "negate": return value(new BigInteger[] {u[0].negate(), u[1]}, result, thrown);
            case "abs": return value(new BigInteger[] {u[0].abs(), u[1]}, result, thrown);
            case "reduce": return value(u, result, thrown);
            case "reciprocal":
                if (u[0].signum() == 0) return throwsExactly(thrown, ZE);
                return value(q(u[1], u[0]), result, thrown);
            case "toString": {
                if (thrown != null) return "threw " + thrown;
                String want = u[1].equals(BigInteger.ONE) ? u[0].toString() : u[0] + " / " + u[1];
                return want.equals(result) ? null : "expected \"" + want + "\", got " + result;
            }
            case "compareTo": {
                if (thrown != null) return "threw " + thrown;
                BigInteger[] v = before[1];
                int want = u[0].multiply(v[1]).compareTo(v[0].multiply(u[1]));
                return Integer.valueOf(want).equals(result) ? null : "expected " + want + ", got " + result;
            }
            case "equals": {
                if (thrown != null) return "threw " + thrown;
                boolean want = a[1] instanceof BigFraction && before[1][0].equals(u[0]) && before[1][1].equals(u[1]);
                return Boolean.valueOf(want).equals(result) ? null : "expected " + want;
            }
            case "pow": {
                BigInteger e = a[1] instanceof BigInteger ? (BigInteger) a[1] : BigInteger.valueOf(((Number) a[1]).longValue());
                int k = e.abs().intValue();
                BigInteger n = u[0].pow(k), d = u[1].pow(k);
                return value(e.signum() < 0 ? q(d, n) : new BigInteger[] {n, d}, result, thrown);
            }
            default:
                break;
        }
        if (a[1] == null) return throwsExactly(thrown, NAE);
        BigInteger[] v = a[1] instanceof BigFraction ? before[1]
                : new BigInteger[] {a[1] instanceof BigInteger ? (BigInteger) a[1] : BigInteger.valueOf(((Number) a[1]).longValue()), BigInteger.ONE};
        switch (op) {
            case "add": return value(q(u[0].multiply(v[1]).add(v[0].multiply(u[1])), u[1].multiply(v[1])), result, thrown);
            case "subtract": return value(q(u[0].multiply(v[1]).subtract(v[0].multiply(u[1])), u[1].multiply(v[1])), result, thrown);
            case "multiply": return value(q(u[0].multiply(v[0]), u[1].multiply(v[1])), result, thrown);
            case "divide":
                if (v[0].signum() == 0) return throwsExactly(thrown, MAE);
                return value(q(u[0].multiply(v[1]), u[1].multiply(v[0])), result, thrown);
            default:
                return "no root statement for " + entry;
        }
    }

    static BigInteger[] parts(BigFraction f) {
        return new BigInteger[] {f.getNumerator(), f.getDenominator()};
    }

    /** n/d in lowest terms with a positive denominator (0 as 0/1). */
    static BigInteger[] q(BigInteger n, BigInteger d) {
        if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
        BigInteger g = n.gcd(d);
        if (g.signum() == 0) g = BigInteger.ONE;
        return new BigInteger[] {n.divide(g), d.divide(g)};
    }

    static String throwsExactly(Throwable thrown, String cls) {
        if (thrown == null) return "returned, expected " + cls;
        return thrown.getClass().getName().equals(cls) ? null : "threw " + thrown.getClass().getName() + ", expected " + cls;
    }

    static String value(BigInteger[] w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof BigFraction)) return "must return a BigFraction";
        BigInteger[] r = parts((BigFraction) result);
        return r[0].equals(w[0]) && r[1].equals(w[1]) ? null : "expected " + w[0] + "/" + w[1] + ", got " + r[0] + "/" + r[1];
    }
}
