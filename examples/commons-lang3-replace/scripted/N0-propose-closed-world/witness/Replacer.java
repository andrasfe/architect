package org.apache.commons.lang3;

/** A closed-world adapter for N3 around the old algorithm. Wrong on purpose: see proposal.json. */
final class Replacer {
    private Replacer() {
    }

    static String replace(final String text, final String pattern, final String replacement, final int max, final Matcher matcher) {
        return (matcher == Matcher.IGNORE_CASE ? Strings.CI : Strings.CS).replace(text, pattern, replacement, max);
    }
}
