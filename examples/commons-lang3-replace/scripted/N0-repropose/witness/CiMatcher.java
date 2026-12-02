package org.apache.commons.lang3;

/** N5's witness: an adapter around the old code (DESIGN.md §10.5). */
final class CiMatcher implements Matcher {
    @Override
    public int find(final String text, final String pattern, final int from) {
        return Strings.CI.indexOf(text, pattern, from);
    }
}
