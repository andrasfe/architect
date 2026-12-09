package org.apache.commons.cli;

/**
 * Wrapping text at a width: where a line breaks, how later lines are indented, padding and
 * trimming. Before, these were protected methods of HelpFormatter that called each other
 * through overridable methods.
 */
final class Wrap {
    private Wrap() {
    }

    /** The text wrapped at the width: each line right-trimmed and ended by the new line; later
     *  lines start with `tab` spaces (one when tab is not below the width) and the rest of the
     *  text without its leading and trailing blanks; a word longer than a line is cut. */
    static String wrap(final String text, final int width, final int tab, final String newLine) {
        int pos = wrapPos(text, width, 0);
        if (pos == -1) {
            return rtrim(text);
        }
        final StringBuilder sb = new StringBuilder();
        sb.append(rtrim(text.substring(0, pos))).append(newLine);
        final int indent = tab >= width ? 1 : tab;
        final String padding = pad(indent);
        String rest = text;
        while (true) {
            rest = padding + rest.substring(pos).trim();
            pos = wrapPos(rest, width, 0);
            if (pos == -1) {
                return sb.append(rest).toString();
            }
            if (rest.length() > width && pos == indent - 1) {
                pos = width;   // only the padding before the first blank: cut the word instead
            }
            sb.append(rtrim(rest.substring(0, pos))).append(newLine);
        }
    }

    /** Where the line starting at `start` breaks: after a new line or a tab within the width,
     *  -1 when the rest fits, else at the last blank (' ', '\n', '\r') within the width, else
     *  after `width` characters (-1 if that is the end). */
    static int wrapPos(final String text, final int width, final int start) {
        int pos = text.indexOf('\n', start);
        if (pos != -1 && pos <= width) {
            return pos + 1;
        }
        pos = text.indexOf('\t', start);
        if (pos != -1 && pos <= width) {
            return pos + 1;
        }
        if (start + width >= text.length()) {
            return -1;
        }
        for (pos = start + width; pos >= start; --pos) {
            final char c = text.charAt(pos);
            if (c == ' ' || c == '\n' || c == '\r') {
                break;
            }
        }
        if (pos > start) {
            return pos;
        }
        pos = start + width;
        return pos == text.length() ? -1 : pos;
    }

    /** n spaces; NegativeArraySizeException for a negative n. */
    static String pad(final int n) {
        return new String(new char[n]).replace('\0', ' ');
    }

    /** The text without trailing whitespace; null and "" unchanged. */
    static String rtrim(final String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        int end = s.length();
        while (end > 0 && Character.isWhitespace(s.charAt(end - 1))) {
            --end;
        }
        return s.substring(0, end);
    }
}
