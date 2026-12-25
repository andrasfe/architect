/**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

/**
 * Default parser.
 *
 * @version $Id: DefaultParser.java 1783175 2017-02-16 07:52:05Z britter $
 * @since 1.3
 */
public class DefaultParser implements CommandLineParser
{
    /** The token after which all others are arguments. */
    private static final String END_OF_OPTIONS = "--";

    /** The command-line instance. */
    protected CommandLine cmd;

    /** The current options. */
    protected Options options;

    /**
     * Flag indicating how unrecognized tokens are handled. <tt>true</tt> to stop
     * the parsing and add the remaining tokens to the args list.
     * <tt>false</tt> to throw an exception.
     */
    protected boolean stopAtNonOption;

    /** The token currently processed. */
    protected String currentToken;

    /** The last option parsed, while it may take further values; else null. */
    protected Option currentOption;

    /** Flag indicating if tokens should no longer be analyzed and simply added as arguments of the command line. */
    protected boolean skipParsing;

    /** The required options and groups expected to be found when parsing the command line. */
    protected List expectedOpts;

    /**
     * Parses the arguments according to the specified options.
     *
     * @param given the options that may be given
     * @param arguments the command line arguments
     * @return the options and arguments found
     * @throws ParseException if the arguments do not fit the options
     */
    @Override
    public CommandLine parse(final Options given, final String... arguments) throws ParseException
    {
        return parse(given, arguments, null);
    }

    /**
     * Parses the arguments according to the specified options and properties.
     *
     * @param given the options that may be given
     * @param arguments the command line arguments
     * @param properties values for options that are not among the arguments
     * @return the options and arguments found
     * @throws ParseException if the arguments do not fit the options
     */
    public CommandLine parse(final Options given, final String[] arguments, final Properties properties)
            throws ParseException
    {
        return parse(given, arguments, properties, false);
    }

    /**
     * Parses the arguments according to the specified options.
     *
     * @param given the options that may be given
     * @param arguments the command line arguments
     * @param stop if <tt>true</tt> an unrecognized argument stops the parsing and the
     *     remaining arguments are added to the command line's args list; if <tt>false</tt> it
     *     triggers a ParseException
     * @return the options and arguments found
     * @throws ParseException if the arguments do not fit the options
     */
    @Override
    public CommandLine parse(final Options given, final String[] arguments, final boolean stop)
            throws ParseException
    {
        return parse(given, arguments, null, stop);
    }

    /**
     * Parses the arguments according to the specified options and properties.
     *
     * @param given the options that may be given
     * @param arguments the command line arguments
     * @param properties values for options that are not among the arguments
     * @param stop if <tt>true</tt> an unrecognized argument stops the parsing and the
     *     remaining arguments are added to the command line's args list; if <tt>false</tt> it
     *     triggers a ParseException
     * @return the options and arguments found
     * @throws ParseException if the arguments do not fit the options
     */
    public CommandLine parse(final Options given, final String[] arguments, final Properties properties,
            final boolean stop) throws ParseException
    {
        options = given;
        stopAtNonOption = stop;
        skipParsing = false;
        setCurrentOption(null);
        expectedOpts = new ArrayList(given.getRequiredOptions());
        given.resetSelections();
        cmd = new CommandLine();

        if (arguments != null)
        {
            for (final String argument : arguments)
            {
                handleToken(argument);
            }
        }
        checkArgumentOfCurrentOption();
        if (properties != null)
        {
            options.applyDefaults(properties, cmd::hasOption, (option, value) ->
            {
                // the declared option keeps its default value for later parses
                option.addDefault(value);
                take(new Token(option));
                setCurrentOption(null);
            });
        }
        if (!expectedOpts.isEmpty())
        {
            throw new MissingOptionException(expectedOpts);
        }
        return cmd;
    }

    /**
     * Handles one command line token.
     *
     * @param token the token
     * @throws ParseException if the token does not fit the options
     */
    private void handleToken(final String token) throws ParseException
    {
        currentToken = token;
        if (skipParsing)
        {
            cmd.addArg(token);
        }
        else if (END_OF_OPTIONS.equals(token))
        {
            skipParsing = true;
        }
        else if (isValueExpected() && new TokenReader(options).isArgument(token))
        {
            currentOption.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(token));
        }
        else if (token.startsWith("-") && !"-".equals(token))
        {
            handleHyphenated(token);
        }
        else
        {
            handleUnknownToken(token);
        }

        if (!isValueExpected())
        {
            setCurrentOption(null);
        }
    }

    /**
     * Returns whether the current option takes a further value.
     *
     * @return true if there is a current option and it takes a value
     */
    private boolean isValueExpected()
    {
        return currentOption != null && currentOption.acceptsArg();
    }

    /**
     * Sets the option that the tokens to come may be values of.
     *
     * @param option the option, or null for none
     */
    private void setCurrentOption(final Option option)
    {
        currentOption = option;
    }

    /**
     * Handles a token that starts with a hyphen and is not a value of the current option.
     *
     * @param token the token
     * @throws ParseException if the token does not fit the options
     */
    private void handleHyphenated(final String token) throws ParseException
    {
        final Token meaning = new TokenReader(options).read(token);
        if (meaning == Token.CONCATENATED)
        {
            handleConcatenatedOptions(token);
        }
        else if (meaning.isUnknown())
        {
            handleUnknownToken(currentToken);
        }
        else
        {
            take(meaning);
        }
    }

    /**
     * Handles a token no option matches: an argument, or an error when it looks like an option.
     *
     * @param token the token
     * @throws UnrecognizedOptionException if the token looks like an option and parsing does not stop there
     */
    private void handleUnknownToken(final String token) throws UnrecognizedOptionException
    {
        if (!stopAtNonOption && token.startsWith("-") && !"-".equals(token))
        {
            throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }

        cmd.addArg(token);
        if (stopAtNonOption)
        {
            skipParsing = true;
        }
    }

    /**
     * Takes a token like <code>-abc</code> as several short options written as one.
     *
     * <ul>
     *  <li>Each character after the hyphen that names an {@link Option} is that option.</li>
     *  <li>If the option can have a value and characters are left, they are its value.</li>
     *  <li>At a character that names no option, the characters left are an argument if parsing
     *  stops there (the whole token, if it is the first character); otherwise the token is
     *  unrecognized.</li>
     * </ul>
     *
     * @param token the token
     * @throws ParseException if the token does not fit the options
     */
    protected void handleConcatenatedOptions(final String token) throws ParseException
    {
        final TokenReader reader = new TokenReader(options);
        for (int i = 1; i < token.length(); i++)
        {
            final Token shortOption = reader.named(String.valueOf(token.charAt(i)));
            if (shortOption.isUnknown())
            {
                handleUnknownToken(stopAtNonOption && i > 1 ? token.substring(i) : token);
                return;
            }
            take(shortOption);
            if (currentOption != null && token.length() != i + 1)
            {
                // the rest of the token is the option's value
                currentOption.addValueForProcessing(token.substring(i + 1));
                return;
            }
        }
    }

    /**
     * Adds the option a token names to the command line, with the values in the token.
     *
     * @param token the token's option and values
     * @throws ParseException if the option before it lacks a value, or another option of its group was given
     */
    private void take(final Token token) throws ParseException
    {
        checkArgumentOfCurrentOption();
        final Option option = token.copyOption();
        options.recordGiven(option, expectedOpts);
        cmd.addOption(option);
        token.addValuesTo(option);
        setCurrentOption(token.isValueExpected() ? option : null);
    }

    /**
     * Checks that the current option has the values it needs.
     *
     * @throws MissingArgumentException if it lacks one
     */
    private void checkArgumentOfCurrentOption() throws MissingArgumentException
    {
        if (currentOption != null && currentOption.requiresArg())
        {
            throw new MissingArgumentException(currentOption);
        }
    }

    /**
     * What a command line token means: the option it names among the {@link Options}, and the
     * values that are part of the same token.
     */
    static final class Token
    {
        /** A token that may be several short options in one, like <code>-abc</code>. */
        static final Token CONCATENATED = new Token(null);

        /** A token that names no option. */
        static final Token UNKNOWN = new Token(null);

        /** The option as the Options declare it, or null. */
        private final Option option;

        /** The values in the token. */
        private final List<String> values;

        /**
         * Creates the meaning of a token.
         *
         * @param named the option it names, or null
         * @param attached the values in the token
         */
        Token(final Option named, final String... attached)
        {
            option = named;
            values = Arrays.asList(attached);
        }

        /**
         * Returns whether this token names no option.
         *
         * @return true if it names none
         */
        boolean isUnknown()
        {
            return option == null;
        }

        /**
         * Adds the value given after an equals sign.
         *
         * @param value the value
         * @return the option with the value, or an unknown token if no option takes it
         */
        Token withValue(final String value)
        {
            return option != null && option.acceptsArg() ? new Token(option, value) : UNKNOWN;
        }

        /**
         * Copies the option this token names, for the command line.
         *
         * @return the copy
         */
        Option copyOption()
        {
            return (Option) option.clone();
        }

        /**
         * Returns whether the tokens after this one may be values of its option.
         *
         * @return true if the option takes values and this token has none
         */
        boolean isValueExpected()
        {
            return option.hasArg() && values.isEmpty();
        }

        /**
         * Adds the values that are part of this token to an option.
         *
         * @param given the option
         */
        void addValuesTo(final Option given)
        {
            for (final String value : values)
            {
                given.addValueForProcessing(value);
            }
        }

    }

    /**
     * Reads what command line tokens mean, given the options there are. Reading a token changes nothing.
     */
    static final class TokenReader
    {
        /** The shortest long name that may run on into its value, as in <code>-Xmx512m</code>. */
        private static final int SHORTEST_PREFIX = 2;

        /** The options that may be given. */
        private final Options options;

        /**
         * Creates a reader.
         *
         * @param declared the options that may be given
         */
        TokenReader(final Options declared)
        {
            options = declared;
        }

        /**
         * Finds the option a long name means, which may be shortened as long as no other starts alike.
         *
         * @param name the long name or the beginning of it
         * @return the option, or null if there is none
         * @throws AmbiguousOptionException if there are several and none has the text as its whole name
         */
        Option uniqueMatch(final String name) throws AmbiguousOptionException
        {
            final List<String> matching = options.getMatchingOptions(name);
            final Iterator<String> names = matching.iterator();
            final Option option = names.hasNext() ? options.getOption(names.next()) : null;
            if (names.hasNext())
            {
                throw new AmbiguousOptionException(name, matching);
            }
            return option;
        }

        /**
         * Reads a token that starts with a hyphen.
         * <pre>
         * --L  --L=V  -L  -L=V  -LV  -S  -S=V  -SV1=V2  -S1S2
         * </pre>
         *
         * @param token the token
         * @return what it means
         * @throws ParseException if it is a shortened long name of several options
         */
        Token read(final String token) throws ParseException
        {
            if (token.startsWith("--"))
            {
                return readLongName(token);
            }
            final String text = token.substring(1);
            final int equals = text.indexOf('=');
            if (equals < 0 || isSingleCharacter(text))
            {
                return readWithoutEquals(token, text);
            }
            if (equals == 0)
            {
                // "-=value" names no option, even when an option is named ""
                return Token.UNKNOWN;
            }
            return readWithEquals(token, text.substring(0, equals), text.substring(equals + 1));
        }

        /**
         * Reads the name of an option.
         *
         * @param name the name, without a hyphen
         * @return the option of that name, or an unknown token
         */
        Token named(final String name)
        {
            return new Token(options.getOption(name));
        }

        /**
         * Returns whether a token may be the value of an option: it names no option, or is a negative number.
         *
         * @param token the token
         * @return true if the token can be read as an argument
         */
        boolean isArgument(final String token)
        {
            return !startsWithOption(token) || isNumber(token);
        }

        /**
         * Reads a long name, whole or shortened, that may carry a value.
         *
         * @param token the token, with one hyphen or two
         * @return what it means
         * @throws ParseException if the shortened name is that of several options
         */
        private Token readLongName(final String token)
                throws ParseException
        {
            final int equals = token.indexOf('=');
            final Token named = new Token(uniqueMatch(equals < 0 ? token : token.substring(0, equals)));
            return equals < 0 ? named : named.withValue(token.substring(equals + 1));
        }

        /**
         * Reads a token with one hyphen and no equals sign.
         *
         * @param token the token
         * @param text the token without its hyphen
         * @return what it means
         * @throws ParseException if it is a shortened long name of several options
         */
        private Token readWithoutEquals(final String token, final String text)
                throws ParseException
        {
            if (options.hasShortOption(text))
            {
                return named(text);
            }
            if (isSingleCharacter(text))
            {
                return Token.UNKNOWN;
            }
            if (!options.getMatchingOptions(text).isEmpty())
            {
                return readLongName(token);
            }

            // a name that runs on into its value: -Xmx512m, -Dproperty
            final String name = longNamePrefix(text);
            if (name != null && options.getOption(name).acceptsArg())
            {
                return new Token(options.getOption(name), text.substring(name.length()));
            }
            final Option property = propertyOption(text);
            return property == null ? Token.CONCATENATED : new Token(property, text.substring(1));
        }

        /**
         * Reads a token with one hyphen and an equals sign.
         *
         * @param token the token
         * @param name the text between the hyphen and the equals sign
         * @param value the text after the equals sign
         * @return what it means
         * @throws ParseException if the name is a shortened long name of several options
         */
        private Token readWithEquals(final String token, final String name,
                final String value) throws ParseException
        {
            if (isSingleCharacter(name))
            {
                return named(name).withValue(value);
            }
            final Option property = propertyOption(name);
            return property == null ? readLongName(token) : new Token(property, name.substring(1), value);
        }

        /**
         * Finds the long name a text starts with (<code>Xmx512m</code> starts with <code>Xmx</code>).
         *
         * @param text a token without its hyphen
         * @return the longest such name that leaves two characters or more for the value, or null
         */
        private String longNamePrefix(final String text)
        {
            for (int end = text.length() - 2; end >= SHORTEST_PREFIX; end--)
            {
                final String name = text.substring(0, end);
                if (options.hasLongOption(name))
                {
                    return name;
                }
            }
            return null;
        }

        /**
         * Finds the option a text like <code>Dproperty</code> sets a property of.
         *
         * @param text a token without its hyphen
         * @return the option named by the first character if it takes several values, or null
         */
        private Option propertyOption(final String text)
        {
            final Option named = options.getOption(text.substring(0, 1));
            // asks getArgs, not hasArgs, because a subclass may override it
            final int count = named == null ? 0 : named.getArgs();
            return count > 1 || count == Option.UNLIMITED_VALUES ? named : null;
        }

        /**
         * Returns whether a token starts like one of the options.
         *
         * @param token the token
         * @return true if it has a hyphen and after it the beginning of a long name, or an option's name
         */
        private boolean startsWithOption(final String token)
        {
            if (!token.startsWith("-") || isSingleCharacter(token))
            {
                return false;
            }
            final int equals = token.indexOf('=');
            final String name = equals < 0 ? token : token.substring(0, equals);
            return !options.getMatchingOptions(name).isEmpty()
                    || !token.startsWith("--") && longNamePrefix(token.substring(1)) != null
                    || startsWithShortOption(name.substring(1));
        }

        /**
         * Returns whether a name is a short option, or starts with one.
         *
         * @param name a token's name without its first hyphen
         * @return true if it is or does
         */
        private boolean startsWithShortOption(final String name)
        {
            return options.hasShortOption(name) || !name.isEmpty() && options.hasShortOption(name.substring(0, 1));
        }

        /**
         * Returns whether a text is one character long, as the names of short options are.
         *
         * @param text the text
         * @return true if it is
         */
        private static boolean isSingleCharacter(final String text)
        {
            return text.length() == 1;
        }

        /**
         * Returns whether a token is a number.
         *
         * @param token the token
         * @return true if it is
         */
        private static boolean isNumber(final String token)
        {
            try
            {
                Double.parseDouble(token);
                return true;
            }
            catch (final NumberFormatException e)
            {
                return false;
            }
        }
    }
}
