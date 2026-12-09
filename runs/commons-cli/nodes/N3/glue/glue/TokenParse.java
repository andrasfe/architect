package org.apache.commons.cli;

import java.util.Enumeration;
import java.util.List;
import java.util.Properties;

/**
 * One run of the default parser over a token vector: a state machine with one dispatch per
 * token. Tokens says what a token is, Required keeps what the Options still require. The
 * option that takes the next values is `current`; after "--" (or the first non-option when
 * stopping there) every token is a left-over argument.
 */
final class TokenParse {
    private final Options options;
    private final boolean stopAtNonOption;
    private final List<Object> expected;
    private final CommandLine cmd = new CommandLine();
    private Option current;
    private boolean rest;

    TokenParse(final Options options, final boolean stopAtNonOption) throws ParseException {
        this.options = options;
        this.stopAtNonOption = stopAtNonOption;
        this.expected = Required.start(options);
    }

    CommandLine parse(final String[] arguments, final Properties properties) throws ParseException {
        if (arguments != null) {
            for (final String token : arguments) {
                token(token);
            }
        }
        checkArgument();
        defaults(properties);
        Required.check(expected);
        return cmd;
    }

    private void token(final String token) throws ParseException {
        if (rest) {
            cmd.addArg(token);
        } else if ("--".equals(token)) {
            rest = true;
        } else if (current != null && current.acceptsArg() && Tokens.isArgument(options, token)) {
            current.addValueForProcessing(Tokens.unquote(token));
        } else if (token.startsWith("--")) {
            if (token.indexOf('=') == -1) {
                longName(token, token);
            } else {
                longNameWithValue(token);
            }
        } else if (token.startsWith("-") && !"-".equals(token)) {
            shortName(token);
        } else {
            unknown(token);
        }
        if (current != null && !current.acceptsArg()) {
            current = null;
        }
    }

    /** A default property names an option not given on the command line. */
    private void defaults(final Properties properties) throws ParseException {
        if (properties == null) {
            return;
        }
        for (final Enumeration<?> e = properties.propertyNames(); e.hasMoreElements();) {
            final String name = e.nextElement().toString();
            final Option option = options.getOption(name);
            if (option == null) {
                throw new UnrecognizedOptionException("Default option wasn't defined", name);
            }
            if (cmd.hasOption(name) || Required.selected(options.getOptionGroup(option))) {
                continue;
            }
            final String value = properties.getProperty(name);
            if (option.hasArg()) {
                if (option.getValues() == null || option.getValues().length == 0) {
                    option.addValueForProcessing(value);
                }
            } else if (!("yes".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value) || "1".equalsIgnoreCase(value))) {
                continue;
            }
            take(option);
            current = null;
        }
    }

    private void checkArgument() throws ParseException {
        if (current != null && current.requiresArg()) {
            throw new MissingArgumentException(current);
        }
    }

    /** The option is given: a copy goes into the command line and may take the next values. */
    private void take(final Option given) throws ParseException {
        checkArgument();
        final Option option = (Option) given.clone();
        Required.update(options, option, expected);
        cmd.addOption(option);
        current = option.hasArg() ? option : null;
    }

    /** The option is given with this one value. */
    private void takeWith(final Option option, final String value) throws ParseException {
        take(option);
        current.addValueForProcessing(value);
        current = null;
    }

    private void unknown(final String token) throws ParseException {
        if (token.startsWith("-") && token.length() > 1 && !stopAtNonOption) {
            throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        cmd.addArg(token);
        if (stopAtNonOption) {
            rest = true;
        }
    }

    /** "--name" or "-name": a long name or the prefix of exactly one. */
    private void longName(final String name, final String token) throws ParseException {
        final List<String> matching = options.getMatchingOptions(name);
        if (matching.isEmpty()) {
            unknown(token);
        } else if (matching.size() > 1) {
            throw new AmbiguousOptionException(name, matching);
        } else {
            take(options.getOption(matching.get(0)));
        }
    }

    /** "--name=value" or "-name=value". */
    private void longNameWithValue(final String token) throws ParseException {
        final int eq = token.indexOf('=');
        final String name = token.substring(0, eq);
        final List<String> matching = options.getMatchingOptions(name);
        if (matching.isEmpty()) {
            unknown(token);
        } else if (matching.size() > 1) {
            throw new AmbiguousOptionException(name, matching);
        } else {
            final Option option = options.getOption(matching.get(0));
            if (option.acceptsArg()) {
                takeWith(option, token.substring(eq + 1));
            } else {
                unknown(token);
            }
        }
    }

    /** A token with one leading hyphen: a short name, a long name, a long name followed by
     *  its value, a Java property, or several short names together. */
    private void shortName(final String token) throws ParseException {
        final String t = Tokens.strip(token);
        final int eq = t.indexOf('=');
        if (t.length() == 1) {
            if (options.hasShortOption(t)) {
                take(options.getOption(t));
            } else {
                unknown(token);
            }
        } else if (eq == -1) {
            if (options.hasShortOption(t)) {
                take(options.getOption(t));
            } else if (!options.getMatchingOptions(t).isEmpty()) {
                longName(token, token);
            } else {
                final String prefix = Tokens.longPrefix(options, t);
                if (prefix != null && options.getOption(prefix).acceptsArg()) {
                    takeWith(options.getOption(prefix), t.substring(prefix.length()));
                } else if (Tokens.isJavaProperty(options, t)) {
                    takeWith(options.getOption(t.substring(0, 1)), t.substring(1));
                } else {
                    together(token);
                }
            }
        } else {
            final String name = t.substring(0, eq);
            final String value = t.substring(eq + 1);
            if (name.length() == 1) {
                final Option option = options.getOption(name);
                if (option != null && option.acceptsArg()) {
                    takeWith(option, value);
                } else {
                    unknown(token);
                }
            } else if (name.isEmpty()) {
                // "-=value": the original fails here, reading the first character of an empty name
                throw new StringIndexOutOfBoundsException("begin 0, end 1, length 0");
            } else if (Tokens.isJavaProperty(options, name)) {
                take(options.getOption(name.substring(0, 1)));
                current.addValueForProcessing(name.substring(1));
                current.addValueForProcessing(value);
                current = null;
            } else {
                longNameWithValue(token);
            }
        }
    }

    /** "-abc": short names together; the first that takes a value takes the rest. */
    private void together(final String token) throws ParseException {
        for (int i = 1; i < token.length(); i++) {
            final String name = String.valueOf(token.charAt(i));
            if (!options.hasOption(name)) {
                unknown(stopAtNonOption && i > 1 ? token.substring(i) : token);
                return;
            }
            take(options.getOption(name));
            if (current != null && token.length() != i + 1) {
                current.addValueForProcessing(token.substring(i + 1));
                return;
            }
        }
    }
}
