package org.apache.commons.lang3;

/**
 * N0's glue: the null/empty/max guards, the choice of Matcher, identity on a no-op, and one
 * call to the Replacer. It calls nothing but its children's interfaces and the JDK.
 */
final class ReplaceApi {
    private ReplaceApi() {
    }

    static String replace(final String text, final String search, final String replacement, final int max, final Matcher matcher) {
        if (text == null || text.isEmpty() || search == null || search.isEmpty() || replacement == null || max == 0) {
            return text;
        }
        if (matcher.find(text, search, 0) == -1) {
            return text;
        }
        return Replacer.replace(text, search, replacement, max, matcher);
    }
}
