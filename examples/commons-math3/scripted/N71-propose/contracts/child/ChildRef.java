package examples.math3.w60.child;

/**
 * The definitions of harvest/waves/W60/lean/Expo.lean, transcribed again for N72's contract (a copy of
 * W60's ExpLogRef, so that this oracle is compiled on its own): FastMath's exponential, logarithm and power
 * functions of Commons Math 3.6.1 as the original computes them, operation for operation (the
 * same IEEE double additions, multiplications and divisions in the same order, the same table
 * lookups and the same polynomials). The roots pin these doubles; this class is how the oracle
 * computes them, independently of the program it checks.
 */
final class ChildRef {
    private ChildRef() {}

    static final double HEX_40000000 = 1073741824.0;      // 2^30, as (double) 0x40000000L
    static final double LN_2_A = 0.693147063255310059;
    static final double LN_2_B = 1.17304635250823482e-7;
    static final double TWO_POWER_52 = 4503599627370496.0;

    static final double[][] LN_QUICK_COEF = {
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

    static final double[][] LN_HI_PREC_COEF = {
        {1.0, -6.032174644509064E-23},
        {-0.25, -0.25},
        {0.3333333134651184, 1.9868161777724352E-8},
        {-0.2499999701976776, -2.957007209750105E-8},
        {0.19999954104423523, 1.5830993332061267E-10},
        {-0.16624879837036133, -2.6033824355191673E-8}
    };

    // ------------------------------------------------------------------ exp

    /** expCore (Expo.lean): exp(x) with extra input bits, optionally the result in two parts. */
    static double exp(double x, double extra, double[] hiPrec) {
        double intPartA;
        double intPartB;
        int intVal = (int) x;
        if (x < 0.0) {
            if (x < -746d) {
                if (hiPrec != null) {
                    hiPrec[0] = 0.0;
                    hiPrec[1] = 0.0;
                }
                return 0.0;
            }
            if (intVal < -709) {
                final double result = exp(x + 40.19140625, extra, hiPrec) / 285040095144011776.0;
                if (hiPrec != null) {
                    hiPrec[0] /= 285040095144011776.0;
                    hiPrec[1] /= 285040095144011776.0;
                }
                return result;
            }
            if (intVal == -709) {
                final double result = exp(x + 1.494140625, extra, hiPrec) / 4.455505956692756620;
                if (hiPrec != null) {
                    hiPrec[0] /= 4.455505956692756620;
                    hiPrec[1] /= 4.455505956692756620;
                }
                return result;
            }
            intVal--;
        } else {
            if (intVal > 709) {
                if (hiPrec != null) {
                    hiPrec[0] = Double.POSITIVE_INFINITY;
                    hiPrec[1] = 0.0;
                }
                return Double.POSITIVE_INFINITY;
            }
        }
        intPartA = ChildTables.EXP_INT_A[750 + intVal];
        intPartB = ChildTables.EXP_INT_B[750 + intVal];
        final int intFrac = (int) ((x - intVal) * 1024.0);
        final double fracPartA = ChildTables.EXP_FRAC_A[intFrac];
        final double fracPartB = ChildTables.EXP_FRAC_B[intFrac];
        final double epsilon = x - (intVal + intFrac / 1024.0);
        double z = 0.04168701738764507;
        z = z * epsilon + 0.1666666505023083;
        z = z * epsilon + 0.5000000000042687;
        z = z * epsilon + 1.0;
        z = z * epsilon + -3.940510424527919E-20;
        double tempA = intPartA * fracPartA;
        double tempB = intPartA * fracPartB + intPartB * fracPartA + intPartB * fracPartB;
        final double tempC = tempB + tempA;
        if (tempC == Double.POSITIVE_INFINITY) {
            return Double.POSITIVE_INFINITY;
        }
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

    static double exp(double x) {
        return exp(x, 0.0, null);
    }

    /** expm1Lost (Expo.lean): x >= 1 whose integer part is at most 709, and whose table
     *  product tempC overflows, so that exp returns +Infinity without writing hiPrec. */
    static boolean expm1Lost(double x) {
        if (!(x >= 1.0) || (int) x > 709) return false;
        int intVal = (int) x;
        double intPartA = ChildTables.EXP_INT_A[750 + intVal];
        double intPartB = ChildTables.EXP_INT_B[750 + intVal];
        int intFrac = (int) ((x - intVal) * 1024.0);
        double fracPartA = ChildTables.EXP_FRAC_A[intFrac];
        double fracPartB = ChildTables.EXP_FRAC_B[intFrac];
        double tempA = intPartA * fracPartA;
        double tempB = intPartA * fracPartB + intPartB * fracPartA + intPartB * fracPartB;
        return tempB + tempA == Double.POSITIVE_INFINITY;
    }

    // ------------------------------------------------------------------ expm1

    static double expm1(double x) {
        if (x != x || x == 0.0) {
            return x;
        }
        if (x <= -1.0 || x >= 1.0) {
            double[] hiPrec = new double[2];
            exp(x, 0.0, hiPrec);
            if (x > 0.0) {
                return -1.0 + hiPrec[0] + hiPrec[1];
            } else {
                final double ra = -1.0 + hiPrec[0];
                double rb = -(ra + 1.0 - hiPrec[0]);
                rb += hiPrec[1];
                return ra + rb;
            }
        }
        double baseA;
        double baseB;
        double epsilon;
        boolean negative = false;
        if (x < 0.0) {
            x = -x;
            negative = true;
        }
        {
            int intFrac = (int) (x * 1024.0);
            double tempA = ChildTables.EXP_FRAC_A[intFrac] - 1.0;
            double tempB = ChildTables.EXP_FRAC_B[intFrac];
            double temp = tempA + tempB;
            tempB = -(temp - tempA - tempB);
            tempA = temp;
            temp = tempA * HEX_40000000;
            baseA = tempA + temp - temp;
            baseB = tempB + (tempA - baseA);
            epsilon = x - intFrac / 1024.0;
        }
        double zb = 0.008336750013465571;
        zb = zb * epsilon + 0.041666663879186654;
        zb = zb * epsilon + 0.16666666666745392;
        zb = zb * epsilon + 0.49999999999999994;
        zb *= epsilon;
        zb *= epsilon;
        double za = epsilon;
        double temp = za + zb;
        zb = -(temp - za - zb);
        za = temp;
        temp = za * HEX_40000000;
        temp = za + temp - temp;
        zb += za - temp;
        za = temp;
        double ya = za * baseA;
        temp = ya + za * baseB;
        double yb = -(temp - ya - za * baseB);
        ya = temp;
        temp = ya + zb * baseA;
        yb += -(temp - ya - zb * baseA);
        ya = temp;
        temp = ya + zb * baseB;
        yb += -(temp - ya - zb * baseB);
        ya = temp;
        temp = ya + baseA;
        yb += -(temp - baseA - ya);
        ya = temp;
        temp = ya + za;
        yb += -(temp - ya - za);
        ya = temp;
        temp = ya + baseB;
        yb += -(temp - ya - baseB);
        ya = temp;
        temp = ya + zb;
        yb += -(temp - ya - zb);
        ya = temp;
        if (negative) {
            double denom = 1.0 + ya;
            double denomr = 1.0 / denom;
            double denomb = -(denom - 1.0 - ya) + yb;
            double ratio = ya * denomr;
            temp = ratio * HEX_40000000;
            final double ra = ratio + temp - temp;
            double rb = ratio - ra;
            temp = denom * HEX_40000000;
            za = denom + temp - temp;
            zb = denom - za;
            rb += (ya - za * ra - za * rb - zb * ra - zb * rb) * denomr;
            rb += yb * denomr;
            rb += -ya * denomb * denomr * denomr;
            ya = -ra;
            yb = -rb;
        }
        return ya + yb;
    }

    // ------------------------------------------------------------------ log

    /** logCore (Expo.lean): ln(x), optionally the result in two parts. */
    static double log(final double x, final double[] hiPrec) {
        if (x == 0) {
            return Double.NEGATIVE_INFINITY;
        }
        long bits = Double.doubleToRawLongBits(x);
        if (((bits & 0x8000000000000000L) != 0 || x != x) && x != 0.0) {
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
            if (x == 0) {
                if (hiPrec != null) {
                    hiPrec[0] = Double.NEGATIVE_INFINITY;
                }
                return Double.NEGATIVE_INFINITY;
            }
            bits <<= 1;
            while ((bits & 0x0010000000000000L) == 0) {
                --exp;
                bits <<= 1;
            }
        }
        if ((exp == -1 || exp == 0) && x < 1.01 && x > 0.99 && hiPrec == null) {
            double xa = x - 1.0;
            double xb = xa - x + 1.0;
            double tmp = xa * HEX_40000000;
            double aa = xa + tmp - tmp;
            double ab = xa - aa;
            xa = aa;
            xb = ab;
            final double[] lnCoefLast = LN_QUICK_COEF[LN_QUICK_COEF.length - 1];
            double ya = lnCoefLast[0];
            double yb = lnCoefLast[1];
            for (int i = LN_QUICK_COEF.length - 2; i >= 0; i--) {
                aa = ya * xa;
                ab = ya * xb + yb * xa + yb * xb;
                tmp = aa * HEX_40000000;
                ya = aa + tmp - tmp;
                yb = aa - ya + ab;
                final double[] lnCoefI = LN_QUICK_COEF[i];
                aa = ya + lnCoefI[0];
                ab = yb + lnCoefI[1];
                tmp = aa * HEX_40000000;
                ya = aa + tmp - tmp;
                yb = aa - ya + ab;
            }
            aa = ya * xa;
            ab = ya * xb + yb * xa + yb * xb;
            tmp = aa * HEX_40000000;
            ya = aa + tmp - tmp;
            yb = aa - ya + ab;
            return ya + yb;
        }
        final int idx = (int) ((bits & 0x000ffc0000000000L) >> 42);
        final double lnm0 = ChildTables.LN_MANT_A[idx];
        final double lnm1 = ChildTables.LN_MANT_B[idx];
        final double epsilon = (bits & 0x3ffffffffffL) / (TWO_POWER_52 + (bits & 0x000ffc0000000000L));
        double lnza = 0.0;
        double lnzb = 0.0;
        if (hiPrec != null) {
            double tmp = epsilon * HEX_40000000;
            double aa = epsilon + tmp - tmp;
            double ab = epsilon - aa;
            double xa = aa;
            double xb = ab;
            final double numer = bits & 0x3ffffffffffL;
            final double denom = TWO_POWER_52 + (bits & 0x000ffc0000000000L);
            aa = numer - xa * denom - xb * denom;
            xb += aa / denom;
            final double[] lnCoefLast = LN_HI_PREC_COEF[LN_HI_PREC_COEF.length - 1];
            double ya = lnCoefLast[0];
            double yb = lnCoefLast[1];
            for (int i = LN_HI_PREC_COEF.length - 2; i >= 0; i--) {
                aa = ya * xa;
                ab = ya * xb + yb * xa + yb * xb;
                tmp = aa * HEX_40000000;
                ya = aa + tmp - tmp;
                yb = aa - ya + ab;
                final double[] lnCoefI = LN_HI_PREC_COEF[i];
                aa = ya + lnCoefI[0];
                ab = yb + lnCoefI[1];
                tmp = aa * HEX_40000000;
                ya = aa + tmp - tmp;
                yb = aa - ya + ab;
            }
            aa = ya * xa;
            ab = ya * xb + yb * xa + yb * xb;
            lnza = aa + ab;
            lnzb = -(lnza - aa - ab);
        } else {
            lnza = -0.16624882440418567;
            lnza = lnza * epsilon + 0.19999954120254515;
            lnza = lnza * epsilon + -0.2499999997677497;
            lnza = lnza * epsilon + 0.3333333333332802;
            lnza = lnza * epsilon + -0.5;
            lnza = lnza * epsilon + 1.0;
            lnza *= epsilon;
        }
        double a = LN_2_A * exp;
        double b = 0.0;
        double c = a + lnm0;
        double d = -(c - a - lnm0);
        a = c;
        b += d;
        c = a + lnza;
        d = -(c - a - lnza);
        a = c;
        b += d;
        c = a + LN_2_B * exp;
        d = -(c - a - LN_2_B * exp);
        a = c;
        b += d;
        c = a + lnm1;
        d = -(c - a - lnm1);
        a = c;
        b += d;
        c = a + lnzb;
        d = -(c - a - lnzb);
        a = c;
        b += d;
        if (hiPrec != null) {
            hiPrec[0] = a;
            hiPrec[1] = b;
        }
        return a + b;
    }

    static double log(double x) {
        return log(x, null);
    }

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
            final double lores = log(xpa, hiPrec);
            if (Double.isInfinite(lores)) {
                return lores;
            }
            final double fx1 = xpb / xpa;
            final double epsilon = 0.5 * fx1 + 1;
            return epsilon * fx1 + hiPrec[1] + hiPrec[0];
        } else {
            final double y = (x * (1d / 3d) - (1d / 2d)) * x + 1;
            return y * x;
        }
    }

    static double log10(final double x) {
        final double[] hiPrec = new double[2];
        final double lores = log(x, hiPrec);
        if (Double.isInfinite(lores)) {
            return lores;
        }
        final double tmp = hiPrec[0] * HEX_40000000;
        final double lna = hiPrec[0] + tmp - tmp;
        final double lnb = hiPrec[0] - lna + hiPrec[1];
        final double rln10a = 0.4342944622039795;
        final double rln10b = 1.9699272335463627E-8;
        return rln10b * lnb + rln10b * lna + rln10a * lnb + rln10a * lna;
    }

    static double log(double base, double x) {
        return log(x) / log(base);
    }

    // ------------------------------------------------------------------ pow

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
            if ((yRawExp == 2047 && yRawMantissa != 0) || (xRawExp == 2047 && xRawMantissa != 0)) {
                return Double.NaN;
            } else if (xRawExp == 1023 && xRawMantissa == 0) {
                if (yRawExp == 2047) {
                    return Double.NaN;
                } else {
                    return 1.0;
                }
            } else {
                if ((y > 0) ^ (xRawExp < 1023)) {
                    return Double.POSITIVE_INFINITY;
                } else {
                    return +0.0;
                }
            }
        }
        if (yRawExp >= 1023) {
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
        if (x == 0) {
            return y < 0 ? Double.POSITIVE_INFINITY : +0.0;
        } else if (xRawExp == 2047) {
            if (xRawMantissa == 0) {
                return (y < 0) ? +0.0 : Double.POSITIVE_INFINITY;
            } else {
                return Double.NaN;
            }
        } else if (x < 0) {
            return Double.NaN;
        }
        final double tmp = y * HEX_40000000;
        final double ya = (y + tmp) - tmp;
        final double yb = y - ya;
        final double[] lns = new double[2];
        final double lores = log(x, lns);
        if (Double.isInfinite(lores)) {
            return lores;
        }
        double lna = lns[0];
        double lnb = lns[1];
        final double tmp1 = lna * HEX_40000000;
        final double tmp2 = (lna + tmp1) - tmp1;
        lnb += lna - tmp2;
        lna = tmp2;
        final double aa = lna * ya;
        final double ab = lna * yb + lnb * ya + lnb * yb;
        lna = aa + ab;
        lnb = -(lna - aa - ab);
        double z = 1.0 / 120.0;
        z = z * lnb + (1.0 / 24.0);
        z = z * lnb + (1.0 / 6.0);
        z = z * lnb + 0.5;
        z = z * lnb + 1.0;
        z *= lnb;
        return exp(lna, z, null);
    }

    static double pow(double d, int e) {
        return pow(d, (long) e);
    }

    /** powL (Expo.lean): d^e by square and multiply on splits (full, high, low). */
    static double pow(double d, long e) {
        if (e == 0) {
            return 1.0;
        } else if (e > 0) {
            return spow(split(d), e)[0];
        } else {
            return spow(reciprocal(split(d)), -e)[0];
        }
    }

    static double[] split(double x) {
        double h = Double.longBitsToDouble(Double.doubleToRawLongBits(x) & ((-1L) << 27));
        return new double[] {x, h, x - h};
    }

    static double[] split(double high, double low) {
        double full = high == 0.0 ? (low == 0.0 && Double.doubleToRawLongBits(high) == Long.MIN_VALUE ? -0.0 : low) : high + low;
        return new double[] {full, high, low};
    }

    static double[] mul(double[] a, double[] b) {
        double[] m = split(a[0] * b[0]);
        double err = a[2] * b[2] - (((m[0] - a[1] * b[1]) - a[2] * b[1]) - a[1] * b[2]);
        return split(m[1], m[2] + err);
    }

    static double[] reciprocal(double[] s) {
        double inv = 1.0 / s[0];
        double[] si = split(inv);
        double[] p = mul(s, si);
        double error = (p[1] - 1) + p[2];
        return Double.isNaN(error) ? si : split(si[1], si[2] - error / s[0]);
    }

    /** Split.pow: e > 0, or Long.MIN_VALUE (read as unsigned). */
    static double[] spow(double[] s, long e) {
        double[] r = split(1);
        double[] d2p = new double[] {s[0], s[1], s[2]};
        for (long p = e; p != 0; p >>>= 1) {
            if ((p & 0x1) != 0) {
                r = mul(r, d2p);
            }
            d2p = mul(d2p, d2p);
        }
        if (Double.isNaN(r[0])) {
            if (Double.isNaN(s[0])) {
                return new double[] {Double.NaN, Double.NaN, 0};
            } else if (Math.abs(s[0]) < 1) {
                return split(Math.copySign(0.0, s[0]), 0.0);
            } else if (s[0] < 0 && (e & 0x1) == 1) {
                return new double[] {Double.NEGATIVE_INFINITY, 0, 0};
            } else {
                return new double[] {Double.POSITIVE_INFINITY, 0, 0};
            }
        }
        return r;
    }
}
