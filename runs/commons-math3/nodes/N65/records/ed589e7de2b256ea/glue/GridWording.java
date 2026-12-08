package org.apache.commons.math3.linear;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N65: the message patterns of the index checks, in the original's English wording
 * (an exception's message is unobservable to the roots, but people read it).
 */
final class GridWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final GridWording ROW_INDEX = new GridWording("row index ({0})");
    static final GridWording COLUMN_INDEX = new GridWording("column index ({0})");

    private final String pattern;

    private GridWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
