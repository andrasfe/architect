package org.apache.commons.math3.distribution;

/**
 * The variances of the Normal, Exponential, Laplace, Logistic and Gumbel laws and the Gumbel
 * mean, from their parameters, with no state. The Logistic variance is the law's
 * pi^2 / 3 * s^2, and the Gumbel mean uses Euler's constant itself.
 */
final class LawMoments {
    /** pi^2, as Math.PI * Math.PI. */
    private static final double PI_SQUARED = Math.PI * Math.PI;
    /** Euler's constant (Euler-Mascheroni), the double nearest it. */
    private static final double EULER = 0.5772156649015329;

    private LawMoments() {
    }

    /** x * x. */
    static double square(double x) {
        return x * x;
    }

    /** 2 * b * b, the Laplace variance. */
    static double laplaceVariance(double b) {
        return 2.0 * b * b;
    }

    /** pi^2 / 3 * s^2, the Logistic variance. */
    static double logisticVariance(double s) {
        return (PI_SQUARED / 3.0) * (s * s);
    }

    /** mu + gamma * beta, the Gumbel mean. */
    static double gumbelMean(double mu, double beta) {
        return mu + EULER * beta;
    }

    /** pi^2 / 6 * beta^2, the Gumbel variance. */
    static double gumbelVariance(double beta) {
        return PI_SQUARED / 6.0 * (beta * beta);
    }
}
