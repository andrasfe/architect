package org.apache.commons.cli;

/**
 * How the default parser reads a single token against the Options: telling an
 * option from an argument (a negative number is an argument), the longest
 * long name a token starts with, and whether a token names a Java-property option ("-Dk=v").
 * Before, these lived as private methods of DefaultParser.
 */
final class Tokens {
    private Tokens() {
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

    /** The longest long name, at least two characters long, that the token (without leading
     *  hyphens) starts with and that leaves at least two characters after it; null if none. */
    static String longPrefix(final Options options, final String token) {
        final String t = Util.stripLeadingHyphens(token);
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
