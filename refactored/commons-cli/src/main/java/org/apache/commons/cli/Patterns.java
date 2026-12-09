package org.apache.commons.cli;

/**
 * The one-character codes of PatternOptionBuilder's patterns, as one table: the type each
 * code stands for, and which characters are codes ('!' marks a required option and has no
 * type).
 */
final class Patterns {
    /** The codes that stand for a type, in the order of {@link #TYPES}. */
    private static final String CODES = "@:%+#<>*/";

    private static final Class<?>[] TYPES = {
        Object.class, String.class, Number.class, Class.class, java.util.Date.class,
        java.io.FileInputStream.class, java.io.File.class, java.io.File[].class, java.net.URL.class,
    };

    private Patterns() {
    }

    /** The type the code stands for, or null when it stands for none. */
    static Class<?> valueClass(final char code) {
        final int i = CODES.indexOf(code);
        return i < 0 ? null : TYPES[i];
    }

    static boolean isCode(final char c) {
        return c == '!' || CODES.indexOf(c) >= 0;
    }
}
