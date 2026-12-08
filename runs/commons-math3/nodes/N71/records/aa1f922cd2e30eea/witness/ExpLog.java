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
package org.apache.commons.math3.util;

import java.nio.ByteBuffer;
import java.util.Base64;

/**
 * FastMath's exponential, logarithm and power functions, as one module with its own tables
 * (wave W60 of the architect run; FastMath's methods delegate here).
 * <p>
 * Every result is the double FastMath 3.6.1 computes, operation for operation: the tables
 * of exp at the integers and at the multiples of 1/1024 and of ln at 1 + k/1024 (the same
 * doubles as FastMathLiteralArrays, kept here as their raw bits), the same polynomials and
 * the same double-double steps in the same order. One deliberate change: expm1 of an x just
 * below 710, where e^x overflows inside exp's table product, is +Infinity; FastMath read a
 * high-precision part exp never wrote there and returned -1.0.
 * </p>
 * <p>
 * The double-double steps share three helpers: {@link #hi30} keeps the top bits of a
 * double (a + a·2^30 - a·2^30), {@link #twoSumLow} is the rounding error of a sum, and
 * {@link Split} is a double split into 26 and 27 significant bits for the integer powers.
 * </p>
 */
final class ExpLog {

    /** 2^30, to split a double: a + a·2^30 - a·2^30 keeps its top bits. */
    private static final double SPLITTER = 1073741824.0;
    /** ln 2, high part (22 significant bits). */
    private static final double LN_2_A = 0.693147063255310059;
    /** ln 2, low part. */
    private static final double LN_2_B = 1.17304635250823482e-7;
    /** 2^52. */
    private static final double TWO_POWER_52 = 4503599627370496.0;
    /** Index of exp(0) in the table of exp at the integers. */
    private static final int EXP_INT_ZERO = 750;

    /** Coefficients (two parts each) of ln(1 + x) near x = 0, for 0.99 < x < 1.01. */
    private static final double[][] LN_QUICK_COEF = {
        {1.0, 5.669184079525E-24},
        {-0.25, -0.25},
        {0.3333333134651184, 1.986821492305628E-8},
        {-0.25, -6.663542893624021E-14},
        {0.19999998807907104, 1.1921056801463227E-8},
        {-0.1666666567325592, -7.800414592973399E-9},
        {0.1428571343421936, 5.650007086920087E-9},
        {-0.12502530217170715, -7.44321345601866E-11},
        {0.11113807559013367, 9.219544613762692E-9},
    };

    /** Coefficients (two parts each) of ln(1 + e) for 0 <= e < 2^-10, high precision. */
    private static final double[][] LN_HI_PREC_COEF = {
        {1.0, -6.032174644509064E-23},
        {-0.25, -0.25},
        {0.3333333134651184, 1.9868161777724352E-8},
        {-0.2499999701976776, -2.957007209750105E-8},
        {0.19999954104423523, 1.5830993332061267E-10},
        {-0.16624879837036133, -2.6033824355191673E-8}
    };

    private ExpLog() {}

    // ------------------------------------------------------------------ helpers

    /** The top bits of a: a + a·2^30 - a·2^30. */
    private static double hi30(final double a) {
        final double t = a * SPLITTER;
        return a + t - t;
    }

    /** The rounding error of s = a + b (s already computed): -(s - a - b). */
    private static double twoSumLow(final double s, final double a, final double b) {
        return -(s - a - b);
    }

    // ------------------------------------------------------------------ exp

    /** e^x. */
    static double exp(final double x) {
        return expCore(x, 0.0, null);
    }

    /**
     * e^x, with extra bits of the argument (extra, 0 if none), and optionally the result in
     * two parts in hiPrec. Where the table product overflows the result is +Infinity and
     * hiPrec is left as it was.
     */
    private static double expCore(final double x, final double extra, final double[] hiPrec) {
        int intVal = (int) x;
        if (x < 0.0) {
            // x itself is compared: the conversion of a large negative double is not trusted
            if (x < -746d) {
                if (hiPrec != null) {
                    hiPrec[0] = 0.0;
                    hiPrec[1] = 0.0;
                }
                return 0.0;
            }
            if (intVal < -709) {
                // a subnormal result: e^x = e^(x + 40.19140625) / 2^58 (nearly)
                return scaledDown(x + 40.19140625, extra, hiPrec, 285040095144011776.0);
            }
            if (intVal == -709) {
                // e^1.494140625 is nearly a machine number
                return scaledDown(x + 1.494140625, extra, hiPrec, 4.455505956692756620);
            }
            intVal--;
        } else if (intVal > 709) {
            if (hiPrec != null) {
                hiPrec[0] = Double.POSITIVE_INFINITY;
                hiPrec[1] = 0.0;
            }
            return Double.POSITIVE_INFINITY;
        }

        // e^x = e^intVal · e^(intFrac/1024) · e^epsilon, 0 <= epsilon < 2^-10
        final double intPartA = Tables.EXP_INT_A[EXP_INT_ZERO + intVal];
        final double intPartB = Tables.EXP_INT_B[EXP_INT_ZERO + intVal];
        final int intFrac = (int) ((x - intVal) * 1024.0);
        final double fracPartA = Tables.EXP_FRAC_A[intFrac];
        final double fracPartB = Tables.EXP_FRAC_B[intFrac];
        final double epsilon = x - (intVal + intFrac / 1024.0);

        // z = e^epsilon - 1, a Remez polynomial on [0, 2^-10]
        double z = 0.04168701738764507;
        z = z * epsilon + 0.1666666505023083;
        z = z * epsilon + 0.5000000000042687;
        z = z * epsilon + 1.0;
        z = z * epsilon + -3.940510424527919E-20;

        // (intPartA + intPartB)(fracPartA + fracPartB): tempA is exact (22 bits each)
        final double tempA = intPartA * fracPartA;
        final double tempB = intPartA * fracPartB + intPartB * fracPartA + intPartB * fracPartB;
        final double tempC = tempB + tempA;
        if (tempC == Double.POSITIVE_INFINITY) {
            // (1 + z) tempC would give NaN for a negative z
            return Double.POSITIVE_INFINITY;
        }

        // (1 + z)(tempA + tempB), smallest terms first
        final double result;
        if (extra != 0.0) {
            result = tempC * extra * z + tempC * extra + tempC * z + tempB + tempA;
        } else {
            result = tempC * z + tempB + tempA;
        }
        if (hiPrec != null) {
            hiPrec[0] = tempA;
            hiPrec[1] = tempC * extra * z + tempC * extra + tempC * z + tempB;
        }
        return result;
    }

    /** e^shifted / divisor, the two parts of hiPrec divided too. */
    private static double scaledDown(final double shifted, final double extra, final double[] hiPrec, final double divisor) {
        final double result = expCore(shifted, extra, hiPrec) / divisor;
        if (hiPrec != null) {
            hiPrec[0] /= divisor;
            hiPrec[1] /= divisor;
        }
        return result;
    }

    // ------------------------------------------------------------------ expm1

    /** e^x - 1. */
    static double expm1(final double x) {
        if (x != x || x == 0.0) {
            // NaN or a zero of either sign
            return x;
        }
        if (x <= -1.0 || x >= 1.0) {
            final double[] hiPrec = new double[2];
            if (expCore(x, 0.0, hiPrec) == Double.POSITIVE_INFINITY) {
                // e^x overflows (FastMath lost this where the table product overflowed, and gave -1.0)
                return Double.POSITIVE_INFINITY;
            }
            if (x > 0.0) {
                return -1.0 + hiPrec[0] + hiPrec[1];
            }
            final double ra = -1.0 + hiPrec[0];
            final double rb = -(ra + 1.0 - hiPrec[0]) + hiPrec[1];
            return ra + rb;
        }

        // |x| < 1: expm1(a + b) = expm1(a) + expm1(b) + expm1(a)·expm1(b), a a multiple of 1/1024
        final boolean negative = x < 0.0;
        final double ax = negative ? -x : x;

        final int intFrac = (int) (ax * 1024.0);
        double tempA = Tables.EXP_FRAC_A[intFrac] - 1.0;
        double tempB = Tables.EXP_FRAC_B[intFrac];
        double temp = tempA + tempB;
        tempB = twoSumLow(temp, tempA, tempB);
        tempA = temp;
        final double baseA = hi30(tempA);
        final double baseB = tempB + (tempA - baseA);
        final double epsilon = ax - intFrac / 1024.0;

        // expm1(epsilon), in two parts za + zb
        double zb = 0.008336750013465571;
        zb = zb * epsilon + 0.041666663879186654;
        zb = zb * epsilon + 0.16666666666745392;
        zb = zb * epsilon + 0.49999999999999994;
        zb *= epsilon;
        zb *= epsilon;
        double za = epsilon;
        temp = za + zb;
        zb = twoSumLow(temp, za, zb);
        za = temp;
        temp = hi30(za);
        zb += za - temp;
        za = temp;

        // combine: ya + yb accumulates za·baseA + za·baseB + zb·baseA + zb·baseB + baseA + za + baseB + zb
        double ya = za * baseA;
        temp = ya + za * baseB;
        double yb = twoSumLow(temp, ya, za * baseB);
        ya = temp;
        temp = ya + zb * baseA;
        yb += twoSumLow(temp, ya, zb * baseA);
        ya = temp;
        temp = ya + zb * baseB;
        yb += twoSumLow(temp, ya, zb * baseB);
        ya = temp;
        temp = ya + baseA;
        yb += twoSumLow(temp, baseA, ya);
        ya = temp;
        temp = ya + za;
        yb += twoSumLow(temp, ya, za);
        ya = temp;
        temp = ya + baseB;
        yb += twoSumLow(temp, ya, baseB);
        ya = temp;
        temp = ya + zb;
        yb += twoSumLow(temp, ya, zb);
        ya = temp;

        if (negative) {
            // expm1(-x) = -expm1(x) / (expm1(x) + 1)
            final double denom = 1.0 + ya;
            final double denomr = 1.0 / denom;
            final double denomb = -(denom - 1.0 - ya) + yb;
            final double ratio = ya * denomr;
            final double ra = hi30(ratio);
            double rb = ratio - ra;
            final double da = hi30(denom);
            final double db = denom - da;
            rb += (ya - da * ra - da * rb - db * ra - db * rb) * denomr;
            rb += yb * denomr;                      // the numerator's low part
            rb += -ya * denomb * denomr * denomr;   // the denominator's low part
            ya = -ra;
            yb = -rb;
        }
        return ya + yb;
    }

    // ------------------------------------------------------------------ log

    /** ln x. */
    static double log(final double x) {
        return logCore(x, null);
    }

    /**
     * ln x; with hiPrec, the result in two parts there, from the high-precision polynomial
     * (without hiPrec, a quick polynomial near 1 and a plain one elsewhere).
     */
    private static double logCore(final double x, final double[] hiPrec) {
        if (x == 0) {
            return Double.NEGATIVE_INFINITY;
        }
        long bits = Double.doubleToRawLongBits(x);
        if ((bits & 0x8000000000000000L) != 0 || x != x) {
            // negative, or NaN
            if (hiPrec != null) {
                hiPrec[0] = Double.NaN;
            }
            return Double.NaN;
        }
        if (x == Double.POSITIVE_INFINITY) {
            if (hiPrec != null) {
                hiPrec[0] = Double.POSITIVE_INFINITY;
            }
            return Double.POSITIVE_INFINITY;
        }

        int exp = (int) (bits >> 52) - 1023;
        if ((bits & 0x7ff0000000000000L) == 0) {
            // subnormal: normalise
            bits <<= 1;
            while ((bits & 0x0010000000000000L) == 0) {
                --exp;
                bits <<= 1;
            }
        }

        if ((exp == -1 || exp == 0) && x < 1.01 && x > 0.99 && hiPrec == null) {
            // near 1: a polynomial in x - 1, in two parts
            final double xm1 = x - 1.0;
            final double xa = hi30(xm1);
            final double xb = xm1 - xa;
            final double[] y = polynomial(LN_QUICK_COEF, xa, xb);
            final double aa = y[0] * xa;
            final double ab = y[0] * xb + y[1] * xa + y[1] * xb;
            final double ya = hi30(aa);
            return ya + (aa - ya + ab);
        }

        // ln x = exp·ln 2 + ln(mantissa's top 10 bits) + ln(1 + epsilon)
        final int index = (int) ((bits & 0x000ffc0000000000L) >> 42);
        final double lnmA = Tables.LN_MANT_A[index];
        final double lnmB = Tables.LN_MANT_B[index];
        final double epsilon = (bits & 0x3ffffffffffL) / (TWO_POWER_52 + (bits & 0x000ffc0000000000L));

        double lnza;
        double lnzb = 0.0;
        if (hiPrec != null) {
            // epsilon in two parts, its low part corrected by the division's remainder
            final double xa = hi30(epsilon);
            double xb = epsilon - xa;
            final double numer = bits & 0x3ffffffffffL;
            final double denom = TWO_POWER_52 + (bits & 0x000ffc0000000000L);
            xb += (numer - xa * denom - xb * denom) / denom;

            final double[] y = polynomial(LN_HI_PREC_COEF, xa, xb);
            final double aa = y[0] * xa;
            final double ab = y[0] * xb + y[1] * xa + y[1] * xb;
            lnza = aa + ab;
            lnzb = twoSumLow(lnza, aa, ab);
        } else {
            lnza = -0.16624882440418567;
            lnza = lnza * epsilon + 0.19999954120254515;
            lnza = lnza * epsilon + -0.2499999997677497;
            lnza = lnza * epsilon + 0.3333333333332802;
            lnza = lnza * epsilon + -0.5;
            lnza = lnza * epsilon + 1.0;
            lnza *= epsilon;
        }

        // exp·ln2A + lnmA + lnza + exp·ln2B + lnmB + lnzb, largest first, errors kept in b
        double a = LN_2_A * exp;
        double b = 0.0;
        final double[] terms = {lnmA, lnza, LN_2_B * exp, lnmB, lnzb};
        for (final double t : terms) {
            final double c = a + t;
            b += twoSumLow(c, a, t);
            a = c;
        }
        if (hiPrec != null) {
            hiPrec[0] = a;
            hiPrec[1] = b;
        }
        return a + b;
    }

    /**
     * The polynomial with coefficients c (two parts each, lowest degree first) in x = xa + xb,
     * by Horner's rule from the top down to the constant term, in two parts, each product
     * and sum split again: {ya, yb}. The caller multiplies by x once more.
     */
    private static double[] polynomial(final double[][] c, final double xa, final double xb) {
        double ya = c[c.length - 1][0];
        double yb = c[c.length - 1][1];
        for (int i = c.length - 2; i >= 0; i--) {
            double aa = ya * xa;
            double ab = ya * xb + yb * xa + yb * xb;
            ya = hi30(aa);
            yb = aa - ya + ab;
            aa = ya + c[i][0];
            ab = yb + c[i][1];
            ya = hi30(aa);
            yb = aa - ya + ab;
        }
        return new double[] {ya, yb};
    }

    /** ln(1 + x). */
    static double log1p(final double x) {
        if (x == -1) {
            return Double.NEGATIVE_INFINITY;
        }
        if (x == Double.POSITIVE_INFINITY) {
            return Double.POSITIVE_INFINITY;
        }
        if (x > 1e-6 || x < -1e-6) {
            final double xpa = 1 + x;
            final double xpb = -(xpa - 1 - x);
            final double[] hiPrec = new double[2];
            final double lores = logCore(xpa, hiPrec);
            if (Double.isInfinite(lores)) {
                return lores;
            }
            // f(xpa + xpb) = f(xpa) + f'(xpa) xpb + f''(xpa)/2 xpb^2
            final double fx1 = xpb / xpa;
            final double epsilon = 0.5 * fx1 + 1;
            return epsilon * fx1 + hiPrec[1] + hiPrec[0];
        }
        // |x| <= 1e-6 (or NaN): x - x^2/2 + x^3/3
        final double y = (x * (1d / 3d) - (1d / 2d)) * x + 1;
        return y * x;
    }

    /** log10 x. */
    static double log10(final double x) {
        final double[] hiPrec = new double[2];
        final double lores = logCore(x, hiPrec);
        if (Double.isInfinite(lores)) {
            return lores;
        }
        final double lna = hi30(hiPrec[0]);
        final double lnb = hiPrec[0] - lna + hiPrec[1];
        // 1 / ln 10 in two parts
        final double rln10a = 0.4342944622039795;
        final double rln10b = 1.9699272335463627E-8;
        return rln10b * lnb + rln10b * lna + rln10a * lnb + rln10a * lna;
    }

    // ------------------------------------------------------------------ pow

    /** x^y. */
    static double pow(final double x, final double y) {
        if (y == 0) {
            return 1.0;
        }
        final long yBits = Double.doubleToRawLongBits(y);
        final int yRawExp = (int) ((yBits & 0x7ff0000000000000L) >> 52);
        final long yRawMantissa = yBits & 0x000fffffffffffffL;
        final long xBits = Double.doubleToRawLongBits(x);
        final int xRawExp = (int) ((xBits & 0x7ff0000000000000L) >> 52);
        final long xRawMantissa = xBits & 0x000fffffffffffffL;

        if (yRawExp > 1085) {
            // |y| >= 2^63: an even integer, an infinity or NaN
            if ((yRawExp == 2047 && yRawMantissa != 0) || (xRawExp == 2047 && xRawMantissa != 0)) {
                return Double.NaN;
            }
            if (xRawExp == 1023 && xRawMantissa == 0) {
                // |x| = 1
                return yRawExp == 2047 ? Double.NaN : 1.0;
            }
            return (y > 0) ^ (xRawExp < 1023) ? Double.POSITIVE_INFINITY : +0.0;
        }

        if (yRawExp >= 1023) {
            // |y| >= 1: an integral y goes to the integer power
            final long yFullMantissa = 0x0010000000000000L | yRawMantissa;
            if (yRawExp < 1075) {
                final long integralMask = (-1L) << (1075 - yRawExp);
                if ((yFullMantissa & integralMask) == yFullMantissa) {
                    final long l = yFullMantissa >> (1075 - yRawExp);
                    return pow(x, (y < 0) ? -l : l);
                }
            } else {
                final long l = yFullMantissa << (yRawExp - 1075);
                return pow(x, (y < 0) ? -l : l);
            }
        }

        // y is not an integer
        if (x == 0) {
            return y < 0 ? Double.POSITIVE_INFINITY : +0.0;
        }
        if (xRawExp == 2047) {
            if (xRawMantissa == 0) {
                return (y < 0) ? +0.0 : Double.POSITIVE_INFINITY;
            }
            return Double.NaN;
        }
        if (x < 0) {
            return Double.NaN;
        }

        // e^(y ln x), y and ln x in two parts
        final double ya = hi30(y);
        final double yb = y - ya;
        final double[] lns = new double[2];
        final double lores = logCore(x, lns);
        if (Double.isInfinite(lores)) {
            return lores;
        }
        final double lna0 = hi30(lns[0]);
        final double lnb0 = lns[1] + (lns[0] - lna0);
        final double aa = lna0 * ya;
        final double ab = lna0 * yb + lnb0 * ya + lnb0 * yb;
        final double lna = aa + ab;
        final double lnb = twoSumLow(lna, aa, ab);

        // e^lnb - 1, for the extra bits
        double z = 1.0 / 120.0;
        z = z * lnb + (1.0 / 24.0);
        z = z * lnb + (1.0 / 6.0);
        z = z * lnb + 0.5;
        z = z * lnb + 1.0;
        z *= lnb;
        return expCore(lna, z, null);
    }

    /** d^e for a long e (Long.MIN_VALUE included). */
    static double pow(final double d, final long e) {
        if (e == 0) {
            return 1.0;
        } else if (e > 0) {
            return new Split(d).pow(e).full;
        } else {
            return new Split(d).reciprocal().pow(-e).full;
        }
    }

    /** A double split into a 26-bit high part and the rest, for exact products. */
    private static final class Split {
        private final double full;
        private final double high;
        private final double low;

        Split(final double x) {
            full = x;
            high = Double.longBitsToDouble(Double.doubleToRawLongBits(x) & ((-1L) << 27));
            low = x - high;
        }

        /** high + low, but low (or -0.0) when high is a zero. */
        Split(final double high, final double low) {
            this(high == 0.0 ? (low == 0.0 && Double.doubleToRawLongBits(high) == Long.MIN_VALUE ? -0.0 : low) : high + low,
                 high, low);
        }

        Split(final double full, final double high, final double low) {
            this.full = full;
            this.high = high;
            this.low = low;
        }

        /** The product, with the error of full·b.full (Veltkamp / Dekker); order matters. */
        Split multiply(final Split b) {
            final Split mulBasic = new Split(full * b.full);
            final double mulError = low * b.low - (((mulBasic.full - high * b.high) - low * b.high) - high * b.low);
            return new Split(mulBasic.high, mulBasic.low + mulError);
        }

        /** 1 / full, refined by one correction step unless it is NaN. */
        Split reciprocal() {
            final double approximateInv = 1.0 / full;
            final Split splitInv = new Split(approximateInv);
            final Split product = multiply(splitInv);
            final double error = (product.high - 1) + product.low;
            return Double.isNaN(error) ? splitInv : new Split(splitInv.high, splitInv.low - error / full);
        }

        /** this^e for e > 0, or Long.MIN_VALUE read as 2^63. */
        Split pow(final long e) {
            Split result = new Split(1);
            Split d2p = new Split(full, high, low);
            for (long p = e; p != 0; p >>>= 1) {
                if ((p & 0x1) != 0) {
                    result = result.multiply(d2p);
                }
                d2p = d2p.multiply(d2p);
            }
            if (!Double.isNaN(result.full)) {
                return result;
            }
            if (Double.isNaN(full)) {
                return new Split(Double.NaN, 0);
            }
            // an intermediate overflowed (infinity - infinity in a low part)
            if (Math.abs(full) < 1) {
                return new Split(Math.copySign(0.0, full), 0.0);
            } else if (full < 0 && (e & 0x1) == 1) {
                return new Split(Double.NEGATIVE_INFINITY, 0);
            } else {
                return new Split(Double.POSITIVE_INFINITY, 0);
            }
        }
    }

    // ------------------------------------------------------------------ tables

    /**
     * exp(i - 750) and exp(i / 1024) in two parts (a with 22 significant bits, b the rest),
     * and ln(1 + i / 1024) in two parts, as the raw bits of each double, big-endian, Base64.
     * Loaded on first use.
     */
    private static final class Tables {
        static final double[] EXP_INT_A = decode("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", 1500);
        static final double[] EXP_INT_B = decode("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", 1500);
        static final double[] EXP_FRAC_A = decode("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", 1025);
        static final double[] EXP_FRAC_B = decode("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", 1025);
        static final double[] LN_MANT_A = decode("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", 1024);
        static final double[] LN_MANT_B = decode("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", 1024);

        private Tables() {}

        private static double[] decode(final String base64, final int n) {
            final double[] t = new double[n];
            ByteBuffer.wrap(Base64.getDecoder().decode(base64)).asDoubleBuffer().get(t);
            return t;
        }
    }
}
