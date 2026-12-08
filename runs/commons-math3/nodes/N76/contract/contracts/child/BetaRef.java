package examples.math3.w62.child;

/**
 * The definitions of wave W62's Beta.lean, transcribed: Beta's logBeta and regularizedBeta as
 * Commons Math 3.6.1 computes them, operation for operation (DBETLN with DGSMLN, DLGDIV,
 * DBCORR and Didonato and Morris's Delta series; the regularized beta function by
 * ContinuedFraction's modified Lentz loop with Beta's terms, written out here), with Gamma's
 * logGamma, logGamma1p, invGamma1pm1, lanczos as wave W61 pins them (SpecialRef, a copy of W61's)
 * and gamma(x) for 0 < x <= 20 (the only arguments logBeta passes it), and FastMath's exp, log,
 * log1p as wave W60 pins them (ExpLogRef, a copy of W60's), min, max, floor and rint. A copy of
 * the roots' BetaRef (a child's oracle is compiled on its own).
 */
final class BetaRef {
    private BetaRef() {}

    /** The class name the self-call bound reports (none reaches it: the step chains at most twice). */
    static final String DEEP = "java.lang.StackOverflowError";
    static final double DEFAULT_EPSILON = 1E-14;
    static final double HALF_LOG_TWO_PI = .9189385332046727;
    static final double SQRT_TWO_PI = 2.506628274631000502;
    static final double[] DELTA = {
        .833333333333333333333333333333E-01,
        -.277777777777777777777777752282E-04,
        .793650793650793650791732130419E-07,
        -.595238095238095232389839236182E-09,
        .841750841750832853294451671990E-11,
        -.191752691751854612334149171243E-12,
        .641025640510325475730918472625E-14,
        -.295506514125338232839867823991E-15,
        .179643716359402238723287696452E-16,
        -.139228964661627791231203060395E-17,
        .133802855014020915603275339093E-18,
        -.154246009867966094273710216533E-19,
        .197701992980957427278370133333E-20,
        -.234065664793997056856992426667E-21,
        .171348014966398575409015466667E-22
    };

    /** FastMath.min(double, double). */
    static double min(final double a, final double b) {
        if (a > b) {
            return b;
        }
        if (a < b) {
            return a;
        }
        if (a != b) {
            return Double.NaN;
        }
        long bits = Double.doubleToRawLongBits(a);
        if (bits == 0x8000000000000000L) {
            return a;
        }
        return b;
    }

    /** FastMath.max(double, double). */
    static double max(final double a, final double b) {
        if (a > b) {
            return a;
        }
        if (a < b) {
            return b;
        }
        if (a != b) {
            return Double.NaN;
        }
        long bits = Double.doubleToRawLongBits(a);
        if (bits == 0x8000000000000000L) {
            return b;
        }
        return a;
    }

    /** FastMath.rint. */
    static double rint(double x) {
        double y = SpecialRef.floorFM(x);
        double d = x - y;
        if (d > 0.5) {
            if (y == -1.0) {
                return -0.0;
            }
            return y + 1.0;
        }
        if (d < 0.5) {
            return y;
        }
        long z = (long) y;
        return (z & 1) == 0 ? y : y + 1.0;
    }

    /** Gamma.gamma(x) for x not a non-positive integer and |x| <= 20 (the branch logBeta reaches). */
    static double gamma(final double x) {
        if ((x == rint(x)) && (x <= 0.0)) {
            return Double.NaN;
        }
        final double ret;
        final double absX = Math.abs(x);
        if (!(absX <= 20.0)) {
            throw new IllegalStateException("gamma outside |x| <= 20 is not part of W62: " + x);
        }
        if (x >= 1.0) {
            double prod = 1.0;
            double t = x;
            while (t > 2.5) {
                t -= 1.0;
                prod *= t;
            }
            ret = prod / (1.0 + SpecialRef.invGamma1pm1(t - 1.0));
        } else {
            double prod = x;
            double t = x;
            while (t < -0.5) {
                t += 1.0;
                prod *= t;
            }
            ret = 1.0 / (prod * (1.0 + SpecialRef.invGamma1pm1(t)));
        }
        return ret;
    }

    /** DGSMLN for 1 <= a, b <= 2 (logBeta only calls it there). */
    static double logGammaSum(final double a, final double b) {
        final double x = (a - 1.0) + (b - 1.0);
        if (x <= 0.5) {
            return SpecialRef.logGamma1p(1.0 + x);
        } else if (x <= 1.5) {
            return SpecialRef.logGamma1p(x) + ExpLogRef.log1p(x);
        } else {
            return SpecialRef.logGamma1p(x - 1.0) + ExpLogRef.log(x * (1.0 + x));
        }
    }

    /** DLGDIV for a >= 0, b >= 10. */
    static double logGammaMinusLogGammaSum(final double a, final double b) {
        final double d;
        final double w;
        if (a <= b) {
            d = b + (a - 0.5);
            w = deltaMinusDeltaSum(a, b);
        } else {
            d = a + (b - 0.5);
            w = deltaMinusDeltaSum(b, a);
        }
        final double u = d * ExpLogRef.log1p(a / b);
        final double v = a * (ExpLogRef.log(b) - 1.0);
        return u <= v ? (w - u) - v : (w - v) - u;
    }

    /** Delta(b) - Delta(a + b) for 0 <= a <= b, b >= 10. */
    static double deltaMinusDeltaSum(final double a, final double b) {
        final double h = a / b;
        final double p = h / (1.0 + h);
        final double q = 1.0 / (1.0 + h);
        final double q2 = q * q;
        final double[] s = new double[DELTA.length];
        s[0] = 1.0;
        for (int i = 1; i < s.length; i++) {
            s[i] = 1.0 + (q + q2 * s[i - 1]);
        }
        final double sqrtT = 10.0 / b;
        final double t = sqrtT * sqrtT;
        double w = DELTA[DELTA.length - 1] * s[s.length - 1];
        for (int i = DELTA.length - 2; i >= 0; i--) {
            w = t * w + DELTA[i] * s[i];
        }
        return w * p / b;
    }

    /** DBCORR for p, q >= 10. */
    static double sumDeltaMinusDeltaSum(final double p, final double q) {
        final double a = min(p, q);
        final double b = max(p, q);
        final double sqrtT = 10.0 / a;
        final double t = sqrtT * sqrtT;
        double z = DELTA[DELTA.length - 1];
        for (int i = DELTA.length - 2; i >= 0; i--) {
            z = t * z + DELTA[i];
        }
        return z / a + deltaMinusDeltaSum(a, b);
    }

    static double logBeta(final double p, final double q) {
        if (Double.isNaN(p) || Double.isNaN(q) || (p <= 0.0) || (q <= 0.0)) {
            return Double.NaN;
        }
        final double a = min(p, q);
        final double b = max(p, q);
        if (a >= 10.0) {
            final double w = sumDeltaMinusDeltaSum(a, b);
            final double h = a / b;
            final double c = h / (1.0 + h);
            final double u = -(a - 0.5) * ExpLogRef.log(c);
            final double v = b * ExpLogRef.log1p(h);
            if (u <= v) {
                return (((-0.5 * ExpLogRef.log(b) + HALF_LOG_TWO_PI) + w) - u) - v;
            } else {
                return (((-0.5 * ExpLogRef.log(b) + HALF_LOG_TWO_PI) + w) - v) - u;
            }
        } else if (a > 2.0) {
            if (b > 1000.0) {
                final int n = (int) SpecialRef.floorFM(a - 1.0);
                double prod = 1.0;
                double ared = a;
                for (int i = 0; i < n; i++) {
                    ared -= 1.0;
                    prod *= ared / (1.0 + ared / b);
                }
                return (ExpLogRef.log(prod) - n * ExpLogRef.log(b)) +
                        (SpecialRef.logGamma(ared) +
                         logGammaMinusLogGammaSum(ared, b));
            } else {
                double prod1 = 1.0;
                double ared = a;
                while (ared > 2.0) {
                    ared -= 1.0;
                    final double h = ared / b;
                    prod1 *= h / (1.0 + h);
                }
                if (b < 10.0) {
                    double prod2 = 1.0;
                    double bred = b;
                    while (bred > 2.0) {
                        bred -= 1.0;
                        prod2 *= bred / (ared + bred);
                    }
                    return ExpLogRef.log(prod1) +
                           ExpLogRef.log(prod2) +
                           (SpecialRef.logGamma(ared) +
                           (SpecialRef.logGamma(bred) -
                            logGammaSum(ared, bred)));
                } else {
                    return ExpLogRef.log(prod1) +
                           SpecialRef.logGamma(ared) +
                           logGammaMinusLogGammaSum(ared, b);
                }
            }
        } else if (a >= 1.0) {
            if (b > 2.0) {
                if (b < 10.0) {
                    double prod = 1.0;
                    double bred = b;
                    while (bred > 2.0) {
                        bred -= 1.0;
                        prod *= bred / (a + bred);
                    }
                    return ExpLogRef.log(prod) +
                           (SpecialRef.logGamma(a) +
                            (SpecialRef.logGamma(bred) -
                             logGammaSum(a, bred)));
                } else {
                    return SpecialRef.logGamma(a) +
                           logGammaMinusLogGammaSum(a, b);
                }
            } else {
                return SpecialRef.logGamma(a) +
                       SpecialRef.logGamma(b) -
                       logGammaSum(a, b);
            }
        } else {
            if (b >= 10.0) {
                return SpecialRef.logGamma(a) +
                       logGammaMinusLogGammaSum(a, b);
            } else {
                return ExpLogRef.log(gamma(a) * gamma(b) / gamma(a + b));
            }
        }
    }

    /** ContinuedFraction.evaluate(x, epsilon, maxIterations) with a_n = 1 and Beta's b_n. */
    static double betaFraction(final double a, final double b, double x, double epsilon, int maxIterations) {
        final double small = 1e-50;
        double hPrev = 1.0;
        if (SpecialRef.near(hPrev, 0.0, small)) {
            hPrev = small;
        }
        int n = 1;
        double dPrev = 0.0;
        double cPrev = hPrev;
        double hN = hPrev;
        while (n < maxIterations) {
            final double an = 1.0;
            final double bn;
            double m;
            if (n % 2 == 0) {
                m = n / 2.0;
                bn = (m * (b - m) * x) / ((a + (2 * m) - 1) * (a + (2 * m)));
            } else {
                m = (n - 1.0) / 2.0;
                bn = -((a + m) * (a + b + m) * x) / ((a + (2 * m)) * (a + (2 * m) + 1.0));
            }
            double dN = an + bn * dPrev;
            if (SpecialRef.near(dN, 0.0, small)) {
                dN = small;
            }
            double cN = an + bn / cPrev;
            if (SpecialRef.near(cN, 0.0, small)) {
                cN = small;
            }
            dN = 1 / dN;
            final double deltaN = cN * dN;
            hN = hPrev * deltaN;
            if (Double.isInfinite(hN) || Double.isNaN(hN)) {
                throw new SpecialRef.Thrown(SpecialRef.CE);
            }
            if (Math.abs(deltaN - 1.0) < epsilon) {
                break;
            }
            dPrev = dN;
            cPrev = cN;
            hPrev = hN;
            n++;
        }
        if (n >= maxIterations) {
            throw new SpecialRef.Thrown(SpecialRef.MCE);
        }
        return hN;
    }

    /** Beta.regularizedBeta(x, a, b, epsilon, maxIterations); depth counts the original's
     *  self-calls (1 - I(1 - x, b, a)), which the oracle bounds. */
    static double regularizedBeta(double x, final double a, final double b, double epsilon, int maxIterations, int depth) {
        double ret;
        if (Double.isNaN(x) || Double.isNaN(a) || Double.isNaN(b) || x < 0 || x > 1 || a <= 0 || b <= 0) {
            ret = Double.NaN;
        } else if (x > (a + 1) / (2 + b + a) && 1 - x <= (b + 1) / (2 + b + a)) {
            if (depth >= 64) {
                throw new SpecialRef.Thrown(DEEP);
            }
            ret = 1 - regularizedBeta(1 - x, b, a, epsilon, maxIterations, depth + 1);
        } else {
            ret = ExpLogRef.exp((a * ExpLogRef.log(x)) + (b * ExpLogRef.log1p(-x)) -
                ExpLogRef.log(a) - logBeta(a, b)) *
                1.0 / betaFraction(a, b, x, epsilon, maxIterations);
        }
        return ret;
    }
}
