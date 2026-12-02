package org.apache.commons.lang3;

/** N2's leaf: a scan with the JDK's case-insensitive region match (evidence E8). No old code. */
final class CiMatcher implements Matcher {
    @Override
    public int find(final String text, final String pattern, final int from) {
        final int last = text.length() - pattern.length();
        for (int i = from; i <= last; i++) {
            // invariant: no match at any j with from <= j < i
            if (text.regionMatches(true, i, pattern, 0, pattern.length())) {
                return i;
            }
        }
        return -1;
    }
}
