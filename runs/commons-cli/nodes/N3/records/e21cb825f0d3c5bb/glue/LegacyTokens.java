package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.List;

/**
 * The token rewriting of the two legacy parsers, as functions of the Options and the
 * arguments (before, PosixParser kept it in instance fields across calls).
 */
final class LegacyTokens {
    private LegacyTokens() {
    }

    /** GnuParser: "--name=value" and "-Dvalue" are split in two when the name is an option;
     *  an unknown option stops flattening when stopAtNonOption is set. */
    static String[] gnu(final Options options, final String[] arguments, final boolean stopAtNonOption) {
        final List<String> tokens = new ArrayList<String>();
        boolean rest = false;
        for (int i = 0; i < arguments.length; i++) {
            final String arg = arguments[i];
            if ("--".equals(arg)) {
                rest = true;
                tokens.add("--");
            } else if ("-".equals(arg)) {
                tokens.add("-");
            } else if (arg.startsWith("-")) {
                final String opt = Tokens.strip(arg);
                final int eq = opt.indexOf('=');
                if (options.hasOption(opt)) {
                    tokens.add(arg);
                } else if (eq != -1 && options.hasOption(opt.substring(0, eq))) {
                    tokens.add(arg.substring(0, arg.indexOf('=')));
                    tokens.add(arg.substring(arg.indexOf('=') + 1));
                } else if (options.hasOption(arg.substring(0, 2))) {
                    tokens.add(arg.substring(0, 2));
                    tokens.add(arg.substring(2));
                } else {
                    rest = stopAtNonOption;
                    tokens.add(arg);
                }
            } else {
                tokens.add(arg);
            }
            if (rest) {
                for (i++; i < arguments.length; i++) {
                    tokens.add(arguments[i]);
                }
            }
        }
        return tokens.toArray(new String[tokens.size()]);
    }

    /** PosixParser: long names are completed, "-abc" is burst into short names, and the first
     *  non-option stops flattening (behind an inserted "--") when stopAtNonOption is set. */
    static String[] posix(final Options options, final String[] arguments, final boolean stopAtNonOption)
            throws ParseException {
        return new Posix(options, stopAtNonOption).run(arguments);
    }

    private static final class Posix {
        private final Options options;
        private final boolean stop;
        private final List<String> tokens = new ArrayList<String>();
        private boolean rest;
        private Option current;

        Posix(final Options options, final boolean stop) {
            this.options = options;
            this.stop = stop;
        }

        String[] run(final String[] arguments) throws ParseException {
            for (int i = 0; i < arguments.length; i++) {
                token(arguments[i]);
                if (rest) {
                    for (i++; i < arguments.length; i++) {
                        tokens.add(arguments[i]);
                    }
                }
            }
            return tokens.toArray(new String[tokens.size()]);
        }

        private void token(final String token) throws ParseException {
            if ("-".equals(token) || "--".equals(token)) {
                tokens.add(token);
            } else if (token.startsWith("--")) {
                final int eq = token.indexOf('=');
                final String opt = eq == -1 ? token : token.substring(0, eq);
                final List<String> matching = options.getMatchingOptions(opt);
                if (matching.isEmpty()) {
                    nonOption(token);
                } else if (matching.size() > 1) {
                    throw new AmbiguousOptionException(opt, matching);
                } else {
                    current = options.getOption(matching.get(0));
                    tokens.add("--" + current.getLongOpt());
                    if (eq != -1) {
                        tokens.add(token.substring(eq + 1));
                    }
                }
            } else if (token.startsWith("-")) {
                if (token.length() == 2 || options.hasOption(token)) {
                    option(token);
                } else if (!options.getMatchingOptions(token).isEmpty()) {
                    final List<String> matching = options.getMatchingOptions(token);
                    if (matching.size() > 1) {
                        throw new AmbiguousOptionException(token, matching);
                    }
                    option("-" + options.getOption(matching.get(0)).getLongOpt());
                } else {
                    burst(token);
                }
            } else {
                nonOption(token);
            }
        }

        private void nonOption(final String value) {
            if (stop && (current == null || !current.hasArg())) {
                rest = true;
                tokens.add("--");
            }
            tokens.add(value);
        }

        private void option(final String token) {
            final boolean known = options.hasOption(token);
            if (stop && !known) {
                rest = true;
            }
            if (known) {
                current = options.getOption(token);
            }
            tokens.add(token);
        }

        private void burst(final String token) {
            for (int i = 1; i < token.length(); i++) {
                final String ch = String.valueOf(token.charAt(i));
                if (options.hasOption(ch)) {
                    tokens.add("-" + ch);
                    current = options.getOption(ch);
                    if (current.hasArg() && token.length() != i + 1) {
                        tokens.add(token.substring(i + 1));
                        return;
                    }
                } else if (stop) {
                    nonOption(token.substring(i));
                    return;
                } else {
                    tokens.add(token);
                    return;
                }
            }
        }
    }
}
