package examples.math3.w91;

import architect.harness.Oracle;
import org.apache.commons.math3.distribution.CauchyDistribution;
import org.apache.commons.math3.distribution.ExponentialDistribution;
import org.apache.commons.math3.distribution.GumbelDistribution;
import org.apache.commons.math3.distribution.LaplaceDistribution;
import org.apache.commons.math3.distribution.LevyDistribution;
import org.apache.commons.math3.distribution.LogisticDistribution;
import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.random.RandomGenerator;

/**
 * Executable mirror of the root statement R452 (wave W91, statements/R452.lean): the
 * numerical mean and variance, the support bounds and the support flags of seven continuous
 * laws, computed here independently of the subject from the parameters each receiver
 * reports through its observers (location m and scale s: getMean and getStandardDeviation
 * of a NormalDistribution, getMean of an ExponentialDistribution, getMedian and getScale of a
 * CauchyDistribution, getLocation and getScale of the others), on a receiver whose class is
 * exactly the one named. Doubles compare as Double.equals.
 *
 * Pinned: Normal mean m, variance s * s; Exponential mean m, variance m * m, support
 * [0, +inf); Laplace mean m, variance 2 * s * s; Cauchy mean and variance NaN; Levy mean and
 * variance +inf and support [m, +inf) for a positive finite scale; Logistic and Gumbel mean m (Gumbel: see below); Gumbel
 * variance pi^2 / 6 * (s * s); support (-inf, +inf) for Normal, Laplace, Logistic, Gumbel
 * and Cauchy; every support connected; the inclusive flags false at an infinite bound (the
 * Javadoc: true iff the bound is finite and the density there finite), false at Levy's lower
 * bound (the density is not finite there), and true at Exponential's lower bound 0 where its
 * density 1 / m there is finite (m positive, or +inf).
 *
 * Open, as two allowed values (FREE when they differ): the Logistic variance, which the
 * original computes as pi^2 / 3 * (1 / (s * s)) and the law has as pi^2 / 3 * (s * s); the
 * Gumbel mean, which the original computes with pi / (2e) for Euler's constant and the law
 * has with Euler's constant 0.5772156649015329; for a Levy receiver whose scale is not
 * positive and finite (no Levy law; the constructor checks nothing), the mean and the
 * variance may be +inf (the original) or NaN (the Javadoc: NaN if not defined), and the
 * lower bound m or NaN (the Javadoc: inverseCumulativeProbability(0), NaN there). Open (any
 * boolean): Exponential's lower flag where 1 / m is not finite (m NaN or below about
 * 5.6e-309).
 *
 * Objects (hex raw bits): "normal:M,S", "exp:M", "laplace:M,S", "logistic:M,S",
 * "gumbel:M,S", "cauchy:M,S", "levy:M,S", each made with a null random generator.
 */
public final class LawsOracle implements Oracle {
    static final String D = "org.apache.commons.math3.distribution.";
    static final double PI2 = Math.PI * Math.PI;
    static final double EULER_ORIG = Math.PI / (2 * Math.E);
    static final double EULER = 0.5772156649015329;
    static final double INF = Double.POSITIVE_INFINITY;

    private double m, s;

    @Override
    public Object object(String name) {
        int c = name.indexOf(':');
        if (c < 0) return null;
        String[] p = name.substring(c + 1).split(",");
        double a = bits(p[0]), b = p.length > 1 ? bits(p[1]) : 0;
        RandomGenerator r = null;
        switch (name.substring(0, c)) {
            case "normal": return new NormalDistribution(r, a, b);
            case "exp": return new ExponentialDistribution(r, a);
            case "laplace": return new LaplaceDistribution(r, a, b);
            case "logistic": return new LogisticDistribution(r, a, b);
            case "gumbel": return new GumbelDistribution(r, a, b);
            case "cauchy": return new CauchyDistribution(r, a, b);
            case "levy": return new LevyDistribution(r, a, b);
            default: return null;
        }
    }

    static double bits(String h) {
        return Double.longBitsToDouble(Long.parseUnsignedLong(h, 16));
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        Object r = a.length > 0 ? a[0] : null;
        if (r == null) return true;
        Class<?> k = r.getClass();
        if (k == NormalDistribution.class) { m = ((NormalDistribution) r).getMean(); s = ((NormalDistribution) r).getStandardDeviation(); }
        else if (k == ExponentialDistribution.class) { m = ((ExponentialDistribution) r).getMean(); s = 0; }
        else if (k == LaplaceDistribution.class) { m = ((LaplaceDistribution) r).getLocation(); s = ((LaplaceDistribution) r).getScale(); }
        else if (k == LogisticDistribution.class) { m = ((LogisticDistribution) r).getLocation(); s = ((LogisticDistribution) r).getScale(); }
        else if (k == GumbelDistribution.class) { m = ((GumbelDistribution) r).getLocation(); s = ((GumbelDistribution) r).getScale(); }
        else if (k == CauchyDistribution.class) { m = ((CauchyDistribution) r).getMedian(); s = ((CauchyDistribution) r).getScale(); }
        else if (k == LevyDistribution.class) { m = ((LevyDistribution) r).getLocation(); s = ((LevyDistribution) r).getScale(); }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (a.length == 0 || a[0] == null) return Oracle.FREE;
        String owner = entry.substring(D.length(), entry.lastIndexOf('.', entry.indexOf('(')));
        String op = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1, entry.indexOf('('));
        if (!a[0].getClass().getName().equals(D + owner)) return Oracle.FREE;
        switch (op) {
            case "isSupportConnected": return bool(true, result, thrown);
            case "isSupportUpperBoundInclusive": return bool(false, result, thrown);
            case "getSupportUpperBound": return dbl(INF, result, thrown);
            default: break;
        }
        switch (owner) {
            case "NormalDistribution":
            case "LaplaceDistribution":
            case "LogisticDistribution":
            case "GumbelDistribution":
            case "CauchyDistribution":
                if (op.equals("getSupportLowerBound")) return dbl(-INF, result, thrown);
                if (op.equals("isSupportLowerBoundInclusive")) return bool(false, result, thrown);
                break;
            case "ExponentialDistribution":
                if (op.equals("getSupportLowerBound")) return dbl(0.0, result, thrown);
                if (op.equals("isSupportLowerBoundInclusive")) {
                    double inv = 1 / m;
                    boolean finiteDensity = m == INF || (!Double.isNaN(inv) && !Double.isInfinite(inv) && m > 0);
                    return finiteDensity ? bool(true, result, thrown) : anyZ(result, thrown);
                }
                break;
            case "LevyDistribution":
                if (op.equals("getSupportLowerBound")) return levyProper(s) ? dbl(m, result, thrown) : either(m, Double.NaN, result, thrown);
                if (op.equals("isSupportLowerBoundInclusive")) return bool(false, result, thrown);
                break;
            default:
                return "unknown entry " + entry;
        }
        boolean mean = op.equals("getNumericalMean");
        if (!mean && !op.equals("getNumericalVariance")) return "unknown entry " + entry;
        switch (owner) {
            case "NormalDistribution": return dbl(mean ? m : s * s, result, thrown);
            case "ExponentialDistribution": return dbl(mean ? m : m * m, result, thrown);
            case "LaplaceDistribution": return dbl(mean ? m : 2.0 * s * s, result, thrown);
            case "LogisticDistribution":
                return mean ? dbl(m, result, thrown)
                    : either((PI2 / 3.0) * (1.0 / (s * s)), (PI2 / 3.0) * (s * s), result, thrown);
            case "GumbelDistribution":
                return mean ? either(m + EULER_ORIG * s, m + EULER * s, result, thrown)
                    : dbl(PI2 / 6.0 * (s * s), result, thrown);
            case "CauchyDistribution": return dbl(Double.NaN, result, thrown);
            case "LevyDistribution": return levyProper(s) ? dbl(INF, result, thrown) : either(INF, Double.NaN, result, thrown);
            default: return "unknown entry " + entry;
        }
    }

    /** A Levy law exists for a positive finite scale only (the constructor checks nothing). */
    static boolean levyProper(double c) {
        return c > 0 && c < INF;
    }

    static boolean same(double x, double y) {
        return Double.valueOf(x).equals(y);
    }

    static String dbl(double w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        return same((Double) result, w) ? null : "expected " + w + ", got " + result;
    }

    static String either(double w1, double w2, Object result, Throwable thrown) {
        if (same(w1, w2)) return dbl(w1, result, thrown);
        if (thrown != null) return "threw " + thrown;
        if (!(result instanceof Double)) return "expected " + w1 + " or " + w2 + ", got " + result;
        double r = (Double) result;
        return same(r, w1) || same(r, w2) ? Oracle.FREE : "expected " + w1 + " or " + w2 + ", got " + r;
    }

    static String bool(boolean w, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return Boolean.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }

    static String anyZ(Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        return result instanceof Boolean ? Oracle.FREE : "expected a boolean, got " + result;
    }
}
