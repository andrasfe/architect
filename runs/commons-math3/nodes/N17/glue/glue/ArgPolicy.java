package org.apache.commons.math3.util;

import java.util.Locale;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N17: MathArrays' argument rules in one place (arrays of equal length, a non-null
 * array where the Javadoc asks for one), and a plain message pattern for the exceptions
 * that take one (an exception's message is unobservable).
 */
final class ArgPolicy implements Localizable {
    private static final long serialVersionUID = 1L;

    private final String text;

    private ArgPolicy(String text) {
        this.text = text;
    }

    static ArgPolicy message(String text) {
        return new ArgPolicy(text);
    }

    public String getSourceString() {
        return text;
    }

    public String getLocalizedString(Locale locale) {
        return text;
    }

    /** The common length of two double arrays, or DimensionMismatchException. */
    static int sameLength(double[] a, double[] b) {
        if (a.length != b.length) {
            throw new DimensionMismatchException(a.length, b.length);
        }
        return a.length;
    }

    /** checkEqualLength: true for equal lengths, else DimensionMismatchException or false. */
    static boolean lengthsMatch(double[] a, double[] b, boolean abort) {
        if (a.length == b.length) {
            return true;
        }
        if (abort) {
            throw new DimensionMismatchException(a.length, b.length);
        }
        return false;
    }

    /** The common length of two int arrays, or DimensionMismatchException. */
    static int sameLength(int[] a, int[] b) {
        if (a.length != b.length) {
            throw new DimensionMismatchException(a.length, b.length);
        }
        return a.length;
    }

    /** Both non-null and of the same length (the glue handles null arrays before). */
    static boolean comparable(double[] x, double[] y) {
        return x != null && y != null && x.length == y.length;
    }
}
