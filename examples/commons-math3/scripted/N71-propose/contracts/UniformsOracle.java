package examples.math3.w90;

import architect.harness.Oracle;

/**
 * Executable mirror of N72's contract (contracts/Uniforms.lean), computed here independently
 * of the witness, on any arguments: densityR, cdfR, quantileR, meanR and varianceR on doubles
 * l, u and x or p; probabilityI, cdfI, meanI and varianceI on ints l, u and x, with the
 * counts u - l + 1, x - l and l + u taken exactly (in long). Results compare as
 * Double.equals (every NaN alike, -0.0 not 0.0). Every input is inside the precondition.
 */
public final class UniformsOracle implements Oracle {
    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        String op = entry.substring(entry.lastIndexOf('.') + 1, entry.indexOf('('));
        double w;
        if (op.endsWith("R")) {
            double l = (Double) a[0], u = (Double) a[1];
            switch (op) {
                case "densityR": {
                    double x = (Double) a[2];
                    w = Double.isNaN(x) ? Double.NaN : (x < l || x > u) ? 0.0 : 1 / (u - l);
                    break;
                }
                case "cdfR": {
                    double x = (Double) a[2];
                    w = x <= l ? 0.0 : x >= u ? 1.0 : (x - l) / (u - l);
                    break;
                }
                case "quantileR": {
                    double p = (Double) a[2];
                    w = p == 0.0 ? l : p == 1.0 ? u : p * (u - l) + l;
                    break;
                }
                case "meanR": {
                    boolean fin = !Double.isNaN(l) && !Double.isInfinite(l) && !Double.isNaN(u) && !Double.isInfinite(u);
                    w = fin && Double.isInfinite(l + u) ? 0.5 * l + 0.5 * u : 0.5 * (l + u);
                    break;
                }
                case "varianceR":
                    w = (u - l) * (u - l) / 12;
                    break;
                default:
                    return "unknown entry " + entry;
            }
        } else {
            long l = (Integer) a[0], u = (Integer) a[1];
            switch (op) {
                case "probabilityI": {
                    long x = (Integer) a[2];
                    w = x < l || x > u ? 0.0 : 1.0 / (double) (u - l + 1);
                    break;
                }
                case "cdfI": {
                    long x = (Integer) a[2];
                    w = x < l ? 0.0 : x > u ? 1.0 : ((double) (x - l) + 1.0) / ((double) (u - l) + 1.0);
                    break;
                }
                case "meanI":
                    w = 0.5 * (double) (l + u);
                    break;
                case "varianceI": {
                    double n = (double) (u - l + 1);
                    w = (n * n - 1) / 12.0;
                    break;
                }
                default:
                    return "unknown entry " + entry;
            }
        }
        if (!(result instanceof Double)) return "expected " + w + ", got " + result;
        return Double.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
    }
}
