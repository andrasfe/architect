package org.apache.commons.math3.linear;

import java.util.Locale;

import org.apache.commons.math3.exception.util.Localizable;

/**
 * Glue of N67: the message patterns of the sub-matrix index checks, in the original's English
 * wording (an exception's message is unobservable to the roots, but people read it). The
 * locale is ignored: getLocalizedMessage gives this English text under every default locale,
 * where the original translated it (French, for example).
 */
final class SubWording implements Localizable {
    private static final long serialVersionUID = 1L;

    static final SubWording ROW_INDEX = new SubWording("row index ({0})");
    static final SubWording COLUMN_INDEX = new SubWording("column index ({0})");
    static final SubWording INITIAL_ROW_AFTER_FINAL_ROW = new SubWording("initial row {1} after final row {0}");
    static final SubWording INITIAL_COLUMN_AFTER_FINAL_COLUMN = new SubWording("initial column {1} after final column {0}");
    static final SubWording EMPTY_SELECTED_ROW_INDEX_ARRAY = new SubWording("empty selected row index array");
    static final SubWording EMPTY_SELECTED_COLUMN_INDEX_ARRAY = new SubWording("empty selected column index array");

    private final String pattern;

    private SubWording(String pattern) {
        this.pattern = pattern;
    }

    public String getSourceString() {
        return pattern;
    }

    public String getLocalizedString(Locale locale) {
        return pattern;
    }
}
