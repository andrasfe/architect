package org.apache.commons.lang3;

/** N1's leaf: the JDK's own search. No old code. */
final class CsMatcher implements Matcher {
    @Override
    public int find(final String text, final String pattern, final int from) {
        return text.indexOf(pattern, from);
    }
}
