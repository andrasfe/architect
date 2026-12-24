/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.commons.math3.special;

import org.apache.commons.math3.exception.ConvergenceException;
import org.apache.commons.math3.exception.MaxCountExceededException;

/**
 * Beta's arithmetic, without state: NSWC's DBETLN for log B(p, q) with DGSMLN, DLGDIV, DBCORR and
 * Didonato and Morris's Delta series, and the regularized beta function I(x, a, b) by the
 * symmetry step and ContinuedFraction's modified Lentz loop with Beta's terms, written out;
 * operation for operation as Commons Math 3.6.1 computes them. It carries its own copies of
 * Gamma's logGamma, logGamma1p, invGamma1pm1, lanczos and gamma on (0, 20], of FastMath's floor,
 * rint, min and max, and (BetaExpLog) of FastMath's exp, log and log1p, since a leaf may call
 * neither Gamma nor FastMath.
 */
public final class Betas {
    private Betas() {}

    private static final double LANCZOS_G = 607.0 / 128.0;
    private static final double[] LANCZOS = {
        0.99999999999999709182,
        57.156235665862923517,
        -59.597960355475491248,
        14.136097974741747174,
        -0.49191381609762019978,
        .33994649984811888699e-4,
        .46523628927048575665e-4,
        -.98374475304879564677e-4,
        .15808870322491248884e-3,
        -.21026444172410488319e-3,
        .21743961811521264320e-3,
        -.16431810653676389022e-3,
        .84418223983852743293e-4,
        -.26190838401581408670e-4,
        .36899182659531622704e-5,
    };
    /** 0.5 * FastMath.log(2.0 * FastMath.PI). */
    private static final double HALF_LOG_2_PI = 0.5 * BetaExpLog.log(2.0 * (105414357.0 / 33554432.0 + 1.984187159361080883e-9));
    private static final double INV_GAMMA1P_M1_A0 = .611609510448141581788E-08;
    private static final double INV_GAMMA1P_M1_A1 = .624730830116465516210E-08;
    private static final double INV_GAMMA1P_M1_B1 = .203610414066806987300E+00;
    private static final double INV_GAMMA1P_M1_B2 = .266205348428949217746E-01;
    private static final double INV_GAMMA1P_M1_B3 = .493944979382446875238E-03;
    private static final double INV_GAMMA1P_M1_B4 = -.851419432440314906588E-05;
    private static final double INV_GAMMA1P_M1_B5 = -.643045481779353022248E-05;
    private static final double INV_GAMMA1P_M1_B6 = .992641840672773722196E-06;
    private static final double INV_GAMMA1P_M1_B7 = -.607761895722825260739E-07;
    private static final double INV_GAMMA1P_M1_B8 = .195755836614639731882E-09;
    private static final double INV_GAMMA1P_M1_P0 = .6116095104481415817861E-08;
    private static final double INV_GAMMA1P_M1_P1 = .6871674113067198736152E-08;
    private static final double INV_GAMMA1P_M1_P2 = .6820161668496170657918E-09;
    private static final double INV_GAMMA1P_M1_P3 = .4686843322948848031080E-10;
    private static final double INV_GAMMA1P_M1_P4 = .1572833027710446286995E-11;
    private static final double INV_GAMMA1P_M1_P5 = -.1249441572276366213222E-12;
    private static final double INV_GAMMA1P_M1_P6 = .4343529937408594255178E-14;
    private static final double INV_GAMMA1P_M1_Q1 = .3056961078365221025009E+00;
    private static final double INV_GAMMA1P_M1_Q2 = .5464213086042296536016E-01;
    private static final double INV_GAMMA1P_M1_Q3 = .4956830093825887312020E-02;
    private static final double INV_GAMMA1P_M1_Q4 = .2692369466186361192876E-03;
    private static final double INV_GAMMA1P_M1_C = -.422784335098467139393487909917598E+00;
    private static final double INV_GAMMA1P_M1_C0 = .577215664901532860606512090082402E+00;
    private static final double INV_GAMMA1P_M1_C1 = -.655878071520253881077019515145390E+00;
    private static final double INV_GAMMA1P_M1_C2 = -.420026350340952355290039348754298E-01;
    private static final double INV_GAMMA1P_M1_C3 = .166538611382291489501700795102105E+00;
    private static final double INV_GAMMA1P_M1_C4 = -.421977345555443367482083012891874E-01;
    private static final double INV_GAMMA1P_M1_C5 = -.962197152787697356211492167234820E-02;
    private static final double INV_GAMMA1P_M1_C6 = .721894324666309954239501034044657E-02;
    private static final double INV_GAMMA1P_M1_C7 = -.116516759185906511211397108401839E-02;
    private static final double INV_GAMMA1P_M1_C8 = -.215241674114950972815729963053648E-03;
    private static final double INV_GAMMA1P_M1_C9 = .128050282388116186153198626328164E-03;
    private static final double INV_GAMMA1P_M1_C10 = -.201348547807882386556893914210218E-04;
    private static final double INV_GAMMA1P_M1_C11 = -.125049348214267065734535947383309E-05;
    private static final double INV_GAMMA1P_M1_C12 = .113302723198169588237412962033074E-05;
    private static final double INV_GAMMA1P_M1_C13 = -.205633841697760710345015413002057E-06;


    private static final double HALF_LOG_TWO_PI = .9189385332046727;
    private static final double[] DELTA = {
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
    private static double min(final double a, final double b) {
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
    private static double max(final double a, final double b) {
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
    private static double rint(double x) {
        double y = floorFM(x);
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

    /** Gamma.gamma(x) on its branch |x| <= 20, the only one logBeta reaches (0 < x < 11). */
    private static double gamma(final double x) {
        if ((x == rint(x)) && (x <= 0.0)) {
            return Double.NaN;
        }
        final double ret;
        final double absX = Math.abs(x);
        if (x >= 1.0) {
            double prod = 1.0;
            double t = x;
            while (t > 2.5) {
                t -= 1.0;
                prod *= t;
            }
            ret = prod / (1.0 + invGamma1pm1(t - 1.0));
        } else {
            double prod = x;
            double t = x;
            while (t < -0.5) {
                t += 1.0;
                prod *= t;
            }
            ret = 1.0 / (prod * (1.0 + invGamma1pm1(t)));
        }
        return ret;
    }

    /** DGSMLN for 1 <= a, b <= 2 (logBeta only calls it there). */
    private static double logGammaSum(final double a, final double b) {
        final double x = (a - 1.0) + (b - 1.0);
        if (x <= 0.5) {
            return logGamma1p(1.0 + x);
        } else if (x <= 1.5) {
            return logGamma1p(x) + BetaExpLog.log1p(x);
        } else {
            return logGamma1p(x - 1.0) + BetaExpLog.log(x * (1.0 + x));
        }
    }

    /** DLGDIV for a >= 0, b >= 10. */
    private static double logGammaMinusLogGammaSum(final double a, final double b) {
        final double d;
        final double w;
        if (a <= b) {
            d = b + (a - 0.5);
            w = deltaMinusDeltaSum(a, b);
        } else {
            d = a + (b - 0.5);
            w = deltaMinusDeltaSum(b, a);
        }
        final double u = d * BetaExpLog.log1p(a / b);
        final double v = a * (BetaExpLog.log(b) - 1.0);
        return u <= v ? (w - u) - v : (w - v) - u;
    }

    /** Delta(b) - Delta(a + b) for 0 <= a <= b, b >= 10. */
    private static double deltaMinusDeltaSum(final double a, final double b) {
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
    private static double sumDeltaMinusDeltaSum(final double p, final double q) {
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

    public static double logBeta(final double p, final double q) {
        if (Double.isNaN(p) || Double.isNaN(q) || (p <= 0.0) || (q <= 0.0)) {
            return Double.NaN;
        }
        final double a = min(p, q);
        final double b = max(p, q);
        if (a >= 10.0) {
            final double w = sumDeltaMinusDeltaSum(a, b);
            final double h = a / b;
            final double c = h / (1.0 + h);
            final double u = -(a - 0.5) * BetaExpLog.log(c);
            final double v = b * BetaExpLog.log1p(h);
            if (u <= v) {
                return (((-0.5 * BetaExpLog.log(b) + HALF_LOG_TWO_PI) + w) - u) - v;
            } else {
                return (((-0.5 * BetaExpLog.log(b) + HALF_LOG_TWO_PI) + w) - v) - u;
            }
        } else if (a > 2.0) {
            if (b > 1000.0) {
                final int n = (int) floorFM(a - 1.0);
                double prod = 1.0;
                double ared = a;
                for (int i = 0; i < n; i++) {
                    ared -= 1.0;
                    prod *= ared / (1.0 + ared / b);
                }
                return (BetaExpLog.log(prod) - n * BetaExpLog.log(b)) +
                        (logGamma(ared) +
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
                    return BetaExpLog.log(prod1) +
                           BetaExpLog.log(prod2) +
                           (logGamma(ared) +
                           (logGamma(bred) -
                            logGammaSum(ared, bred)));
                } else {
                    return BetaExpLog.log(prod1) +
                           logGamma(ared) +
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
                    return BetaExpLog.log(prod) +
                           (logGamma(a) +
                            (logGamma(bred) -
                             logGammaSum(a, bred)));
                } else {
                    return logGamma(a) +
                           logGammaMinusLogGammaSum(a, b);
                }
            } else {
                return logGamma(a) +
                       logGamma(b) -
                       logGammaSum(a, b);
            }
        } else {
            if (b >= 10.0) {
                return logGamma(a) +
                       logGammaMinusLogGammaSum(a, b);
            } else {
                return BetaExpLog.log(gamma(a) * gamma(b) / gamma(a + b));
            }
        }
    }

    /** ContinuedFraction.evaluate(x, epsilon, maxIterations) with a_n = 1 and Beta's b_n. */
    private static double betaFraction(final double a, final double b, double x, double epsilon, int maxIterations) {
        final double small = 1e-50;
        double hPrev = 1.0;
        if (near(hPrev, 0.0, small)) {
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
            if (near(dN, 0.0, small)) {
                dN = small;
            }
            double cN = an + bn / cPrev;
            if (near(cN, 0.0, small)) {
                cN = small;
            }
            dN = 1 / dN;
            final double deltaN = cN * dN;
            hN = hPrev * deltaN;
            if (Double.isInfinite(hN) || Double.isNaN(hN)) {
                throw new ConvergenceException();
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
            throw new MaxCountExceededException(maxIterations);
        }
        return hN;
    }

    /** Beta.regularizedBeta(x, a, b, epsilon, maxIterations). */
    public static double regularizedBeta(double x, final double a, final double b, double epsilon, int maxIterations) {
        double ret;
        if (Double.isNaN(x) || Double.isNaN(a) || Double.isNaN(b) || x < 0 || x > 1 || a <= 0 || b <= 0) {
            ret = Double.NaN;
        } else if (x > (a + 1) / (2 + b + a) && 1 - x <= (b + 1) / (2 + b + a)) {
            ret = 1 - regularizedBeta(1 - x, b, a, epsilon, maxIterations);
        } else {
            ret = BetaExpLog.exp((a * BetaExpLog.log(x)) + (b * BetaExpLog.log1p(-x)) -
                BetaExpLog.log(a) - logBeta(a, b)) *
                1.0 / betaFraction(a, b, x, epsilon, maxIterations);
        }
        return ret;
    }

    /** FastMath.floor. */
    private static double floorFM(double x) {
        long y;
        if (x != x) {
            return x;
        }
        if (x >= 4503599627370496.0 || x <= -4503599627370496.0) {
            return x;
        }
        y = (long) x;
        if (x < 0 && y != x) {
            y--;
        }
        if (y == 0) {
            return x * y;
        }
        return y;
    }

    /** Precision.equals(x, y, 1) || |y - x| <= eps, as ContinuedFraction's zero test uses it. */
    private static boolean near(double x, double y, double eps) {
        final long xInt = Double.doubleToRawLongBits(x);
        final long yInt = Double.doubleToRawLongBits(y);
        final boolean isEqual;
        if (((xInt ^ yInt) & 0x8000000000000000L) == 0L) {
            isEqual = Math.abs(xInt - yInt) <= 1;
        } else {
            final long deltaPlus;
            final long deltaMinus;
            if (xInt < yInt) {
                deltaPlus = yInt - 0L;
                deltaMinus = xInt - 0x8000000000000000L;
            } else {
                deltaPlus = xInt - 0L;
                deltaMinus = yInt - 0x8000000000000000L;
            }
            if (deltaPlus > 1) {
                isEqual = false;
            } else {
                isEqual = deltaMinus <= (1 - deltaPlus);
            }
        }
        return (isEqual && !Double.isNaN(x) && !Double.isNaN(y)) || Math.abs(y - x) <= eps;
    }

    private static double logGamma(double x) {
        double ret;
        if (Double.isNaN(x) || (x <= 0.0)) {
            ret = Double.NaN;
        } else if (x < 0.5) {
            return logGamma1p(x) - BetaExpLog.log(x);
        } else if (x <= 2.5) {
            return logGamma1p((x - 0.5) - 0.5);
        } else if (x <= 8.0) {
            final int n = (int) floorFM(x - 1.5);
            double prod = 1.0;
            for (int i = 1; i <= n; i++) {
                prod *= x - i;
            }
            return logGamma1p(x - (n + 1)) + BetaExpLog.log(prod);
        } else {
            double sum = lanczos(x);
            double tmp = x + LANCZOS_G + .5;
            ret = ((x + .5) * BetaExpLog.log(tmp)) - tmp +
                HALF_LOG_2_PI + BetaExpLog.log(sum / x);
        }
        return ret;
    }

    private static double invGamma1pm1(final double x) {
        final double ret;
        final double t = x <= 0.5 ? x : (x - 0.5) - 0.5;
        if (t < 0.0) {
            final double a = INV_GAMMA1P_M1_A0 + t * INV_GAMMA1P_M1_A1;
            double b = INV_GAMMA1P_M1_B8;
            b = INV_GAMMA1P_M1_B7 + t * b;
            b = INV_GAMMA1P_M1_B6 + t * b;
            b = INV_GAMMA1P_M1_B5 + t * b;
            b = INV_GAMMA1P_M1_B4 + t * b;
            b = INV_GAMMA1P_M1_B3 + t * b;
            b = INV_GAMMA1P_M1_B2 + t * b;
            b = INV_GAMMA1P_M1_B1 + t * b;
            b = 1.0 + t * b;
            double c = INV_GAMMA1P_M1_C13 + t * (a / b);
            c = INV_GAMMA1P_M1_C12 + t * c;
            c = INV_GAMMA1P_M1_C11 + t * c;
            c = INV_GAMMA1P_M1_C10 + t * c;
            c = INV_GAMMA1P_M1_C9 + t * c;
            c = INV_GAMMA1P_M1_C8 + t * c;
            c = INV_GAMMA1P_M1_C7 + t * c;
            c = INV_GAMMA1P_M1_C6 + t * c;
            c = INV_GAMMA1P_M1_C5 + t * c;
            c = INV_GAMMA1P_M1_C4 + t * c;
            c = INV_GAMMA1P_M1_C3 + t * c;
            c = INV_GAMMA1P_M1_C2 + t * c;
            c = INV_GAMMA1P_M1_C1 + t * c;
            c = INV_GAMMA1P_M1_C + t * c;
            if (x > 0.5) {
                ret = t * c / x;
            } else {
                ret = x * ((c + 0.5) + 0.5);
            }
        } else {
            double p = INV_GAMMA1P_M1_P6;
            p = INV_GAMMA1P_M1_P5 + t * p;
            p = INV_GAMMA1P_M1_P4 + t * p;
            p = INV_GAMMA1P_M1_P3 + t * p;
            p = INV_GAMMA1P_M1_P2 + t * p;
            p = INV_GAMMA1P_M1_P1 + t * p;
            p = INV_GAMMA1P_M1_P0 + t * p;
            double q = INV_GAMMA1P_M1_Q4;
            q = INV_GAMMA1P_M1_Q3 + t * q;
            q = INV_GAMMA1P_M1_Q2 + t * q;
            q = INV_GAMMA1P_M1_Q1 + t * q;
            q = 1.0 + t * q;
            double c = INV_GAMMA1P_M1_C13 + (p / q) * t;
            c = INV_GAMMA1P_M1_C12 + t * c;
            c = INV_GAMMA1P_M1_C11 + t * c;
            c = INV_GAMMA1P_M1_C10 + t * c;
            c = INV_GAMMA1P_M1_C9 + t * c;
            c = INV_GAMMA1P_M1_C8 + t * c;
            c = INV_GAMMA1P_M1_C7 + t * c;
            c = INV_GAMMA1P_M1_C6 + t * c;
            c = INV_GAMMA1P_M1_C5 + t * c;
            c = INV_GAMMA1P_M1_C4 + t * c;
            c = INV_GAMMA1P_M1_C3 + t * c;
            c = INV_GAMMA1P_M1_C2 + t * c;
            c = INV_GAMMA1P_M1_C1 + t * c;
            c = INV_GAMMA1P_M1_C0 + t * c;
            if (x > 0.5) {
                ret = (t / x) * ((c - 0.5) - 0.5);
            } else {
                ret = x * c;
            }
        }
        return ret;
    }

    private static double logGamma1p(final double x) {
        return -BetaExpLog.log1p(invGamma1pm1(x));
    }

    private static double lanczos(final double x) {
        double sum = 0.0;
        for (int i = LANCZOS.length - 1; i > 0; --i) {
            sum += LANCZOS[i] / (x + i);
        }
        return sum + LANCZOS[0];
    }
}
