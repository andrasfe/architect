package examples.math3.w91;

import architect.harness.Oracle;

/**
 * Executable mirror of N74's contract (contracts/LawMoments.lean), on any doubles:
 * square(x) is x * x; laplaceVariance(b) is 2.0 * b * b; logisticVariance(s) is
 * (pi^2 / 3.0) * (s * s); gumbelMean(mu, beta) is mu + 0.5772156649015329 * beta;
 * gumbelVariance(beta) is pi^2 / 6.0 * (beta * beta); pi^2 is Math.PI * Math.PI. Bit for bit
 * (as Double.equals). Every input is inside the precondition.
 */
public final class LawMomentsOracle implements Oracle {
    static final double PI2 = Math.PI * Math.PI;

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        String op = entry.substring(entry.lastIndexOf('.', entry.indexOf('(')) + 1, entry.indexOf('('));
        double x = (Double) a[0], w;
        switch (op) {
            case "square": w = x * x; break;
            case "laplaceVariance": w = 2.0 * x * x; break;
            case "logisticVariance": w = (PI2 / 3.0) * (x * x); break;
            case "gumbelMean": w = x + 0.5772156649015329 * (Double) a[1]; break;
            case "gumbelVariance": w = PI2 / 6.0 * (x * x); break;
            default: return "unknown entry " + entry;
        }
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        return Double.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }
}
