package org.apache.commons.lang3;

/** A leaf for the weak N2 contract: it returns the *last* case-insensitive match at or after
 *  `from`, which that contract allows. N0's replace loop then skips the earlier matches, and
 *  the end-to-end check catches it (DESIGN.md §14.2: a contract that was too weak). */
final class CiMatcher implements Matcher {
    @Override
    public int find(final String text, final String pattern, final int from) {
        for (int i = text.length() - pattern.length(); i >= from; i--) {
            if (text.regionMatches(true, i, pattern, 0, pattern.length())) {
                return i;
            }
        }
        return -1;
    }
}
