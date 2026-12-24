package org.apache.commons.math3.linear;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N75: the message patterns of the vector setters' index checks, in the original's English
 * wording (an exception's message is unobservable to the roots, but people read it). The
 * locale is ignored: getLocalizedMessage gives this English text under every default locale,
 * where the original translated it (French, for example).
 */
final class PairWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final PairWording ROW_INDEX = new PairWording("row index ({0})");
    static final PairWording COLUMN_INDEX = new PairWording("column index ({0})");

    private final String pattern;

    private PairWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
