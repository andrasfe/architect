package org.apache.commons.math3.primes;

import java.util.Locale;
import org.apache.commons.math3.exception.util.Localizable;

/** The message pattern of Primes' argument errors (exception messages are unobservable). */
final class TooSmall implements Localizable {
    private static final long serialVersionUID = 20261203L;

    public String getSourceString() {
        return "{0} is smaller than the minimum ({1})";
    }

    public String getLocalizedString(Locale locale) {
        return getSourceString();
    }
}
