package examples.math3.w61.child;

/**
 * The definitions of wave W61's Special.lean, transcribed: Gamma's logGamma, logGamma1p,
 * invGamma1pm1, regularizedGammaP and Q, digamma, trigamma, lanczos, and Erf's erf, erfc,
 * erf(x1, x2), erfInv, erfcInv, as Commons Math 3.6.1 computes them, operation for operation,
 * with FastMath's exp, log and log1p as wave W60's ExpLogRef computes them (ExpLogRef and
 * RefTables here are copies of W60's: a wave's oracle is compiled on its own). The continued
 * fraction of Q is ContinuedFraction.evaluate written out (gammaQFraction). A copy of the roots'
 * SpecialRef (a child's oracle is compiled on its own); the child's two changes are in
 * SpecialsChildOracle.
 */
final class ChildRef {
    private ChildRef() {}

    static final double GAMMA = 0.577215664901532860606512090082;
    static final double LANCZOS_G = 607.0 / 128.0;
    static final double DEFAULT_EPSILON = 10e-15;
    static final double[] LANCZOS = {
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
    static final double HALF_LOG_2_PI = 0.5 * ExpLogRef.log(2.0 * (105414357.0 / 33554432.0 + 1.984187159361080883e-9));
    static final double C_LIMIT = 49;
    static final double S_LIMIT = 1e-5;
    static final double X_CRIT = 0.4769362762044697;
    static final double INV_GAMMA1P_M1_A0 = .611609510448141581788E-08;
    static final double INV_GAMMA1P_M1_A1 = .624730830116465516210E-08;
    static final double INV_GAMMA1P_M1_B1 = .203610414066806987300E+00;
    static final double INV_GAMMA1P_M1_B2 = .266205348428949217746E-01;
    static final double INV_GAMMA1P_M1_B3 = .493944979382446875238E-03;
    static final double INV_GAMMA1P_M1_B4 = -.851419432440314906588E-05;
    static final double INV_GAMMA1P_M1_B5 = -.643045481779353022248E-05;
    static final double INV_GAMMA1P_M1_B6 = .992641840672773722196E-06;
    static final double INV_GAMMA1P_M1_B7 = -.607761895722825260739E-07;
    static final double INV_GAMMA1P_M1_B8 = .195755836614639731882E-09;
    static final double INV_GAMMA1P_M1_P0 = .6116095104481415817861E-08;
    static final double INV_GAMMA1P_M1_P1 = .6871674113067198736152E-08;
    static final double INV_GAMMA1P_M1_P2 = .6820161668496170657918E-09;
    static final double INV_GAMMA1P_M1_P3 = .4686843322948848031080E-10;
    static final double INV_GAMMA1P_M1_P4 = .1572833027710446286995E-11;
    static final double INV_GAMMA1P_M1_P5 = -.1249441572276366213222E-12;
    static final double INV_GAMMA1P_M1_P6 = .4343529937408594255178E-14;
    static final double INV_GAMMA1P_M1_Q1 = .3056961078365221025009E+00;
    static final double INV_GAMMA1P_M1_Q2 = .5464213086042296536016E-01;
    static final double INV_GAMMA1P_M1_Q3 = .4956830093825887312020E-02;
    static final double INV_GAMMA1P_M1_Q4 = .2692369466186361192876E-03;
    static final double INV_GAMMA1P_M1_C = -.422784335098467139393487909917598E+00;
    static final double INV_GAMMA1P_M1_C0 = .577215664901532860606512090082402E+00;
    static final double INV_GAMMA1P_M1_C1 = -.655878071520253881077019515145390E+00;
    static final double INV_GAMMA1P_M1_C2 = -.420026350340952355290039348754298E-01;
    static final double INV_GAMMA1P_M1_C3 = .166538611382291489501700795102105E+00;
    static final double INV_GAMMA1P_M1_C4 = -.421977345555443367482083012891874E-01;
    static final double INV_GAMMA1P_M1_C5 = -.962197152787697356211492167234820E-02;
    static final double INV_GAMMA1P_M1_C6 = .721894324666309954239501034044657E-02;
    static final double INV_GAMMA1P_M1_C7 = -.116516759185906511211397108401839E-02;
    static final double INV_GAMMA1P_M1_C8 = -.215241674114950972815729963053648E-03;
    static final double INV_GAMMA1P_M1_C9 = .128050282388116186153198626328164E-03;
    static final double INV_GAMMA1P_M1_C10 = -.201348547807882386556893914210218E-04;
    static final double INV_GAMMA1P_M1_C11 = -.125049348214267065734535947383309E-05;
    static final double INV_GAMMA1P_M1_C12 = .113302723198169588237412962033074E-05;
    static final double INV_GAMMA1P_M1_C13 = -.205633841697760710345015413002057E-06;

    static final String MCE = "org.apache.commons.math3.exception.MaxCountExceededException";
    static final String CE = "org.apache.commons.math3.exception.ConvergenceException";

    /** Thrown by the definitions where the original throws: the class it throws, by name. */
    static final class Thrown extends RuntimeException {
        final String cls;
        Thrown(String cls) {
            super(cls, null, false, false);
            this.cls = cls;
        }
    }

    /** FastMath.floor. */
    static double floorFM(double x) {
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
    static boolean near(double x, double y, double eps) {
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

    /** ContinuedFraction.evaluate(x, epsilon, maxIterations) with Q's terms
     *  a_n = (2n + 1) - a + x and b_n = n (a - n). */
    static double gammaQFraction(final double a, double x, double epsilon, int maxIterations) {
        final double small = 1e-50;
        double hPrev = ((2.0 * 0) + 1.0) - a + x;
        if (near(hPrev, 0.0, small)) {
            hPrev = small;
        }
        int n = 1;
        double dPrev = 0.0;
        double cPrev = hPrev;
        double hN = hPrev;
        while (n < maxIterations) {
            final double an = ((2.0 * n) + 1.0) - a + x;
            final double bn = n * (a - n);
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
                throw new Thrown(CE);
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
            throw new Thrown(MCE);
        }
        return hN;
    }

    static double logGamma(double x) {
        double ret;
        if (Double.isNaN(x) || (x <= 0.0)) {
            ret = Double.NaN;
        } else if (x < 0.5) {
            return logGamma1p(x) - ExpLogRef.log(x);
        } else if (x <= 2.5) {
            return logGamma1p((x - 0.5) - 0.5);
        } else if (x <= 8.0) {
            final int n = (int) floorFM(x - 1.5);
            double prod = 1.0;
            for (int i = 1; i <= n; i++) {
                prod *= x - i;
            }
            return logGamma1p(x - (n + 1)) + ExpLogRef.log(prod);
        } else {
            double sum = lanczos(x);
            double tmp = x + LANCZOS_G + .5;
            ret = ((x + .5) * ExpLogRef.log(tmp)) - tmp +
                HALF_LOG_2_PI + ExpLogRef.log(sum / x);
        }
        return ret;
    }

    static double regularizedGammaP(double a,
                                           double x,
                                           double epsilon,
                                           int maxIterations) {
        double ret;
        if (Double.isNaN(a) || Double.isNaN(x) || (a <= 0.0) || (x < 0.0)) {
            ret = Double.NaN;
        } else if (x == 0.0) {
            ret = 0.0;
        } else if (x >= a + 1) {
            ret = 1.0 - regularizedGammaQ(a, x, epsilon, maxIterations);
        } else {
            double n = 0.0; 
            double an = 1.0 / a; 
            double sum = an; 
            while (Math.abs(an/sum) > epsilon &&
                   n < maxIterations &&
                   sum < Double.POSITIVE_INFINITY) {
                n += 1.0;
                an *= x / (a + n);
                sum += an;
            }
            if (n >= maxIterations) {
                throw new Thrown(MCE);
            } else if (Double.isInfinite(sum)) {
                ret = 1.0;
            } else {
                ret = ExpLogRef.exp(-x + (a * ExpLogRef.log(x)) - logGamma(a)) * sum;
            }
        }
        return ret;
    }

    static double invGamma1pm1(final double x) {
        if (x < -0.5) {
            throw new Thrown("org.apache.commons.math3.exception.NumberIsTooSmallException");
        }
        if (x > 1.5) {
            throw new Thrown("org.apache.commons.math3.exception.NumberIsTooLargeException");
        }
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

    static double logGamma1p(final double x) {
        if (x < -0.5) {
            throw new Thrown("org.apache.commons.math3.exception.NumberIsTooSmallException");
        }
        if (x > 1.5) {
            throw new Thrown("org.apache.commons.math3.exception.NumberIsTooLargeException");
        }
        return -ExpLogRef.log1p(invGamma1pm1(x));
    }

    /** The recursion digamma(x) = digamma(x + 1) - 1 / x unrolled into a loop (same doubles, no stack). */
    static double digamma(double x) {
        if (Double.isNaN(x) || Double.isInfinite(x)) {
            return x;
        }
        java.util.ArrayList<Double> xs = new java.util.ArrayList<>();
        while (!((x > 0 && x <= S_LIMIT) || x >= C_LIMIT)) {
            xs.add(x);
            x = x + 1;
        }
        double r;
        if (x > 0 && x <= S_LIMIT) {
            r = -GAMMA - 1 / x;
        } else {
            double inv = 1 / (x * x);
            r = ExpLogRef.log(x) - 0.5 / x - inv * ((1.0 / 12) + inv * (1.0 / 120 - inv / 252));
        }
        for (int j = xs.size() - 1; j >= 0; j--) {
            r = r - 1 / xs.get(j);
        }
        return r;
    }

    /** trigamma(x) = trigamma(x + 1) + 1 / x^2, unrolled the same way. */
    static double trigamma(double x) {
        if (Double.isNaN(x) || Double.isInfinite(x)) {
            return x;
        }
        java.util.ArrayList<Double> xs = new java.util.ArrayList<>();
        while (!((x > 0 && x <= S_LIMIT) || x >= C_LIMIT)) {
            xs.add(x);
            x = x + 1;
        }
        double r;
        if (x > 0 && x <= S_LIMIT) {
            r = 1 / (x * x);
        } else {
            double inv = 1 / (x * x);
            r = 1 / x + inv / 2 + inv / x * (1.0 / 6 - inv * (1.0 / 30 + inv / 42));
        }
        for (int j = xs.size() - 1; j >= 0; j--) {
            double y = xs.get(j);
            r = r + 1 / (y * y);
        }
        return r;
    }

    static double lanczos(final double x) {
        double sum = 0.0;
        for (int i = LANCZOS.length - 1; i > 0; --i) {
            sum += LANCZOS[i] / (x + i);
        }
        return sum + LANCZOS[0];
    }

    static double regularizedGammaQ(final double a,
                                           double x,
                                           double epsilon,
                                           int maxIterations) {
        double ret;
        if (Double.isNaN(a) || Double.isNaN(x) || (a <= 0.0) || (x < 0.0)) {
            ret = Double.NaN;
        } else if (x == 0.0) {
            ret = 1.0;
        } else if (x < a + 1.0) {
            ret = 1.0 - regularizedGammaP(a, x, epsilon, maxIterations);
        } else {
            ret = 1.0 / gammaQFraction(a, x, epsilon, maxIterations);
            ret = ExpLogRef.exp(-x + (a * ExpLogRef.log(x)) - logGamma(a)) * ret;
        }
        return ret;
    }

    static double erf(double x) {
        if (Math.abs(x) > 40) {
            return x > 0 ? 1 : -1;
        }
        final double ret = regularizedGammaP(0.5, x * x, 1.0e-15, 10000);
        return x < 0 ? -ret : ret;
    }

    static double erfc(double x) {
        if (Math.abs(x) > 40) {
            return x > 0 ? 0 : 2;
        }
        final double ret = regularizedGammaQ(0.5, x * x, 1.0e-15, 10000);
        return x < 0 ? 2 - ret : ret;
    }

    static double erf(double x1, double x2) {
        if(x1 > x2) {
            return -erf(x2, x1);
        }
        return
        x1 < -X_CRIT ?
            x2 < 0.0 ?
                erfc(-x2) - erfc(-x1) :
                erf(x2) - erf(x1) :
            x2 > X_CRIT && x1 > 0.0 ?
                erfc(x1) - erfc(x2) :
                erf(x2) - erf(x1);
    }

    static double erfInv(final double x) {
        double w = - ExpLogRef.log((1.0 - x) * (1.0 + x));
        double p;
        if (w < 6.25) {
            w -= 3.125;
            p =  -3.6444120640178196996e-21;
            p =   -1.685059138182016589e-19 + p * w;
            p =   1.2858480715256400167e-18 + p * w;
            p =    1.115787767802518096e-17 + p * w;
            p =   -1.333171662854620906e-16 + p * w;
            p =   2.0972767875968561637e-17 + p * w;
            p =   6.6376381343583238325e-15 + p * w;
            p =  -4.0545662729752068639e-14 + p * w;
            p =  -8.1519341976054721522e-14 + p * w;
            p =   2.6335093153082322977e-12 + p * w;
            p =  -1.2975133253453532498e-11 + p * w;
            p =  -5.4154120542946279317e-11 + p * w;
            p =    1.051212273321532285e-09 + p * w;
            p =  -4.1126339803469836976e-09 + p * w;
            p =  -2.9070369957882005086e-08 + p * w;
            p =   4.2347877827932403518e-07 + p * w;
            p =  -1.3654692000834678645e-06 + p * w;
            p =  -1.3882523362786468719e-05 + p * w;
            p =    0.0001867342080340571352 + p * w;
            p =  -0.00074070253416626697512 + p * w;
            p =   -0.0060336708714301490533 + p * w;
            p =      0.24015818242558961693 + p * w;
            p =       1.6536545626831027356 + p * w;
        } else if (w < 16.0) {
            w = Math.sqrt(w) - 3.25;
            p =   2.2137376921775787049e-09;
            p =   9.0756561938885390979e-08 + p * w;
            p =  -2.7517406297064545428e-07 + p * w;
            p =   1.8239629214389227755e-08 + p * w;
            p =   1.5027403968909827627e-06 + p * w;
            p =   -4.013867526981545969e-06 + p * w;
            p =   2.9234449089955446044e-06 + p * w;
            p =   1.2475304481671778723e-05 + p * w;
            p =  -4.7318229009055733981e-05 + p * w;
            p =   6.8284851459573175448e-05 + p * w;
            p =   2.4031110387097893999e-05 + p * w;
            p =   -0.0003550375203628474796 + p * w;
            p =   0.00095328937973738049703 + p * w;
            p =   -0.0016882755560235047313 + p * w;
            p =    0.0024914420961078508066 + p * w;
            p =   -0.0037512085075692412107 + p * w;
            p =     0.005370914553590063617 + p * w;
            p =       1.0052589676941592334 + p * w;
            p =       3.0838856104922207635 + p * w;
        } else if (!Double.isInfinite(w)) {
            w = Math.sqrt(w) - 5.0;
            p =  -2.7109920616438573243e-11;
            p =  -2.5556418169965252055e-10 + p * w;
            p =   1.5076572693500548083e-09 + p * w;
            p =  -3.7894654401267369937e-09 + p * w;
            p =   7.6157012080783393804e-09 + p * w;
            p =  -1.4960026627149240478e-08 + p * w;
            p =   2.9147953450901080826e-08 + p * w;
            p =  -6.7711997758452339498e-08 + p * w;
            p =   2.2900482228026654717e-07 + p * w;
            p =  -9.9298272942317002539e-07 + p * w;
            p =   4.5260625972231537039e-06 + p * w;
            p =  -1.9681778105531670567e-05 + p * w;
            p =   7.5995277030017761139e-05 + p * w;
            p =  -0.00021503011930044477347 + p * w;
            p =  -0.00013871931833623122026 + p * w;
            p =       1.0103004648645343977 + p * w;
            p =       4.8499064014085844221 + p * w;
        } else {
            p = Double.POSITIVE_INFINITY;
        }
        return p * x;
    }

    static double erfcInv(final double x) {
        return erfInv(1 - x);
    }
}
