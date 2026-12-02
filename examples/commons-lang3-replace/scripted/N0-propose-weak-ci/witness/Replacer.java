package org.apache.commons.lang3;

/**
 * N3's witness: a direct implementation (DESIGN.md §10.5). The old algorithm in
 * Strings.replace is parametric over Strings subclasses, not over Matcher, so it cannot
 * realize ReplaceSpec for an arbitrary matcher.
 */
final class Replacer {
    private Replacer() {
    }

    static String replace(final String text, final String pattern, final String replacement, int max, final Matcher matcher) {
        final StringBuilder out = new StringBuilder(text.length());
        int start = 0;
        int end = matcher.find(text, pattern, 0);
        while (end != -1) {
            out.append(text, start, end).append(replacement);
            start = end + pattern.length();
            if (--max == 0) {
                break;
            }
            end = matcher.find(text, pattern, start);
        }
        return out.append(text, start, text.length()).toString();
    }
}
