package org.apache.commons.math3.analysis.polynomials;

/**
 * Child of the split of LinearInterpolator and PolynomialSplineFunction (wave W123): the
 * arithmetic of piecewise-linear interpolation and of evaluating a spline, with no state.
 * Polynomials and splines are built with their constructors and evaluated through value;
 * nothing else of the old code is used.
 */
public final class Splines {
    private Splines() {
    }

    /** The slope (y1 - y0) / (x1 - x0). */
    public static double slope(final double x0, final double y0, final double x1, final double y1) {
        return (y1 - y0) / (x1 - x0);
    }

    /** The polynomial c0 + c1 t (trimmed by its constructor). */
    public static PolynomialFunction line(final double c0, final double c1) {
        return new PolynomialFunction(new double[] {c0, c1});
    }

    /** A spline on the given knots and segment polynomials. */
    public static PolynomialSplineFunction spline(final double[] knots, final PolynomialFunction[] ps) {
        return new PolynomialSplineFunction(knots, ps);
    }

    /** The first index i >= 1 with x[i] <= x[i - 1], or -1 if x is strictly increasing. */
    public static int firstUnordered(final double[] x) {
        for (int i = 1; i < x.length; i++) {
            if (x[i] <= x[i - 1]) {
                return i;
            }
        }
        return -1;
    }

    /** Whether v is neither below the first knot nor above the last one (true for NaN). */
    public static boolean inside(final double[] knots, final double v) {
        return !(v < knots[0] || v > knots[knots.length - 1]);
    }

    /**
     * The spline's value at v: segment j's polynomial at v - knots[j], for j the largest index
     * with knots[j] <= v (0 if there is none), at most the last segment.
     */
    public static double at(final double[] knots, final PolynomialFunction[] ps, final double v) {
        int j = 0;
        for (int i = knots.length - 1; i >= 0; i--) {
            if (knots[i] <= v) {
                j = i;
                break;
            }
        }
        if (j >= ps.length) {
            j = ps.length - 1;
        }
        return ps[j].value(v - knots[j]);
    }
}
