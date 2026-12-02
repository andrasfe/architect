package org.apache.commons.lang3;

/** N4's witness: an adapter around the old code (DESIGN.md §10.5). */
final class CsMatcher implements Matcher {
    @Override
    public int find(final String text, final String pattern, final int from) {
        return Strings.CS.indexOf(text, pattern, from);
    }
}
