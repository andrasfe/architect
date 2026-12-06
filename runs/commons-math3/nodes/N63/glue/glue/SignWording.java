package org.apache.commons.math3.util;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N63: the message pattern of copySign's overflow, in the original's English
 * wording (an exception's message is unobservable to the roots, but people read it).
 */
final class SignWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final SignWording OVERFLOW = new SignWording("overflow");

    private final String pattern;

    private SignWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
