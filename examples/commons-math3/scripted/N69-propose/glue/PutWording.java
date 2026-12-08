package org.apache.commons.math3.linear;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N69: the message patterns of the setters' index checks, in the original's English
 * wording (an exception's message is unobservable to the roots, but people read it). The
 * locale is ignored: getLocalizedMessage gives this English text under every default locale,
 * where the original translated it (French, for example).
 */
final class PutWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final PutWording ROW_INDEX = new PutWording("row index ({0})");
    static final PutWording COLUMN_INDEX = new PutWording("column index ({0})");

    private final String pattern;

    private PutWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
