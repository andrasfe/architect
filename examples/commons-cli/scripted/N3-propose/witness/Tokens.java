package org.apache.commons.cli;

/**
 * How the default parser reads a single token against the Options: stripping hyphens and
 * quotes, telling an option from an argument (a negative number is an argument), the longest
 * long name a token starts with, and whether a token names a Java-property option ("-Dk=v").
 * Before, these lived as private methods of DefaultParser and in Util.
 */
final class Tokens {
    private Tokens() {
    }

    /** At most two leading hyphens dropped; null for null. */
    static String strip(final String s) {
        if (s == null) {
            return null;
        }
        if (s.startsWith("--")) {
            return s.substring(2);
        }
        return s.startsWith("-") ? s.substring(1) : s;
    }

    /** The text between a leading and a trailing double quote, when there is no other quote. */
    static String unquote(final String s) {
        final int n = s.length();
        if (n > 1 && s.charAt(0) == '"' && s.charAt(n - 1) == '"' && s.indexOf('"', 1) == n - 1) {
            return s.substring(1, n - 1);
        }
        return s;
    }

    /** An argument is a token that is no option of the Options, or a number. */
    static boolean isArgument(final Options options, final String token) {
        return !isOption(options, token) || isNumber(token);
    }

    private static boolean isNumber(final String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (final NumberFormatException e) {
            return false;
        }
    }

    private static boolean isOption(final Options options, final String token) {
        if (!token.startsWith("-") || token.length() == 1) {
            return false;
        }
        final int eq = token.indexOf('=');
        // a long name or a prefix of one (before any '=')
        if (!options.getMatchingOptions(eq == -1 ? token : token.substring(0, eq)).isEmpty()) {
            return true;
        }
        if (!token.startsWith("--") && longPrefix(options, token) != null) {
            return true;
        }
        // a short name, or a short name followed by its value
        final String name = eq == -1 ? token.substring(1) : token.substring(1, eq);
        return options.hasShortOption(name) || !name.isEmpty() && options.hasShortOption(name.substring(0, 1));
    }

    /** The longest long name that the token (without leading hyphens) starts with and that
     *  leaves at least two characters of it and at least one after it; null if none. */
    static String longPrefix(final Options options, final String token) {
        final String t = strip(token);
        for (int i = t.length() - 2; i > 1; i--) {
            final String prefix = t.substring(0, i);
            if (options.hasLongOption(prefix)) {
                return prefix;
            }
        }
        return null;
    }

    /** The token's first character names an option of the Options that takes two or more
     *  values (a Java property such as "Dkey=value"). The token is not empty. */
    static boolean isJavaProperty(final Options options, final String token) {
        final Option option = options.getOption(token.substring(0, 1));
        return option != null && (option.getArgs() >= 2 || option.getArgs() == Option.UNLIMITED_VALUES);
    }
}
