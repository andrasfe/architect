package org.apache.commons.cli;

/**
 * The one-character codes of PatternOptionBuilder's patterns: the type a code stands for, and
 * which characters are codes ('!' marks a required option and has no type).
 */
final class Patterns {
    private Patterns() {
    }

    static Class<?> valueClass(final char code) {
        switch (code) {
            case '@': return Object.class;
            case ':': return String.class;
            case '%': return Number.class;
            case '+': return Class.class;
            case '#': return java.util.Date.class;
            case '<': return java.io.FileInputStream.class;
            case '>': return java.io.File.class;
            case '*': return java.io.File[].class;
            case '/': return java.net.URL.class;
            default: return null;
        }
    }

    static boolean isCode(final char c) {
        return c == '!' || valueClass(c) != null;
    }
}
