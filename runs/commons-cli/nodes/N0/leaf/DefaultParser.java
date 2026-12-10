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
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;

/**
 * Default parser: a state machine with one dispatch per token. What a token is (an option, an
 * argument, a Java property) is decided by its token rules (below); the required options
 * and groups, and the defaults given as properties, follow the rules both parsers share.
 * 
 * @version $Id: DefaultParser.java 1783175 2017-02-16 07:52:05Z britter $
 * @since 1.3
 */
public class DefaultParser implements CommandLineParser
{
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

    /** The last option parsed, while the next tokens may still be its values. */
    protected Option currentOption;

    /** Flag indicating if tokens should no longer be analyzed and simply added as arguments of the command line. */
    protected boolean skipParsing;

    /** The required options and groups expected to be found when parsing the command line. */
    protected List expectedOpts;

    public CommandLine parse(Options options, String[] arguments) throws ParseException
    {
        return parse(options, arguments, null);
    }

    /**
     * Parse the arguments according to the specified options and properties.
     *
     * @param options    the specified Options
     * @param arguments  the command line arguments
     * @param properties command line option name-value pairs
     * @return the parsed CommandLine
     *
     * @throws ParseException if there are any problems encountered
     * while parsing the command line tokens.
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties) throws ParseException
    {
        return parse(options, arguments, properties, false);
    }

    public CommandLine parse(Options options, String[] arguments, boolean stopAtNonOption) throws ParseException
    {
        return parse(options, arguments, null, stopAtNonOption);
    }

    /**
     * Parse the arguments according to the specified options and properties.
     *
     * @param options         the specified Options
     * @param arguments       the command line arguments
     * @param properties      command line option name-value pairs
     * @param stopAtNonOption if <tt>true</tt> an unrecognized argument stops
     *     the parsing and the remaining arguments are added to the 
     *     {@link CommandLine}s args list. If <tt>false</tt> an unrecognized
     *     argument triggers a ParseException.
     *
     * @return the parsed CommandLine
     * @throws ParseException if there are any problems encountered
     * while parsing the command line tokens.
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties, boolean stopAtNonOption)
            throws ParseException
    {
        this.options = options;
        this.stopAtNonOption = stopAtNonOption;
        skipParsing = false;
        currentOption = null;
        expectedOpts = new ArrayList(options.getRequiredOptions());
        Required.clearSelections(options);
        cmd = new CommandLine();
        if (arguments != null)
        {
            for (final String argument : arguments)
            {
                handleToken(argument);
            }
        }
        checkArgument();
        applyDefaults(properties);
        Required.check(expectedOpts);
        return cmd;
    }

    private void handleToken(final String token) throws ParseException
    {
        currentToken = token;
        if (skipParsing)
        {
            cmd.addArg(token);
        }
        else if ("--".equals(token))
        {
            skipParsing = true;
        }
        else if (takesValue() && isArgument(options, token))
        {
            currentOption.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(token));
        }
        else
        {
            handleNonValueToken(token);
        }
        if (!takesValue())
        {
            currentOption = null;
        }
    }

    /** Whether there is a current option and it can take another value. */
    private boolean takesValue()
    {
        return currentOption != null && currentOption.acceptsArg();
    }

    /** A token that is not a value of the current option: "--name[=value]", "-..." or anything else. */
    private void handleNonValueToken(final String token) throws ParseException
    {
        if (token.startsWith("--"))
        {
            if (token.indexOf('=') == -1)
            {
                handleLongName(token);
            }
            else
            {
                handleLongNameWithValue(token);
            }
        }
        else if (token.startsWith("-") && !"-".equals(token))
        {
            handleShortAndLongOption(token);
        }
        else
        {
            handleUnknown(token);
        }
    }

    /** Applies each default property whose option {@link Defaults#pick} accepts. */
    private void applyDefaults(final Properties properties) throws ParseException
    {
        if (properties == null)
        {
            return;
        }
        for (final Enumeration<?> e = properties.propertyNames(); e.hasMoreElements();)
        {
            final String name = e.nextElement().toString();
            final Option option = Defaults.pick(options, cmd, properties, name);
            if (option == null)
            {
                continue;
            }
            // the Options' own option keeps a default value across parses; the command line gets a copy
            if (option.takesDefaultValue())
            {
                option.addValueForProcessing(properties.getProperty(name));
            }
            take(option);
            currentOption = null;
        }
    }

    private void checkArgument() throws ParseException
    {
        if (currentOption != null && currentOption.requiresArg())
        {
            throw new MissingArgumentException(currentOption);
        }
    }

    /** The option is given: a copy goes into the command line and may take the next values. */
    private void take(final Option given) throws ParseException
    {
        checkArgument();
        final Option option = (Option) given.clone();
        Required.update(() -> options, option, () -> expectedOpts);
        cmd.addOption(option);
        currentOption = option.hasArg() ? option : null;
    }

    /** The option is given with these values, and takes no more. */
    private void takeWith(final Option option, final String... values) throws ParseException
    {
        take(option);
        for (final String value : values)
        {
            currentOption.addValueForProcessing(value);
        }
        currentOption = null;
    }

    private void handleUnknown(final String token) throws ParseException
    {
        if (token.startsWith("-") && token.length() > 1 && !stopAtNonOption)
        {
            throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        cmd.addArg(token);
        if (stopAtNonOption)
        {
            skipParsing = true;
        }
    }

    /** "--name" or "-name": a long name or the prefix of exactly one. */
    private void handleLongName(final String token) throws ParseException
    {
        final String name = uniqueMatch(token);
        if (name != null)
        {
            take(options.getOption(name));
        }
    }

    /** "--name=value" or "-name=value". */
    private void handleLongNameWithValue(final String token) throws ParseException
    {
        final int eq = token.indexOf('=');
        final String name = uniqueMatch(token.substring(0, eq));
        if (name == null)
        {
            return;
        }
        final Option option = options.getOption(name);
        if (option.acceptsArg())
        {
            takeWith(option, token.substring(eq + 1));
        }
        else
        {
            handleUnknown(currentToken);
        }
    }

    /**
     * The one long name that is or starts with name; null, after handling the current token as
     * unknown, when there is none.
     *
     * @throws AmbiguousOptionException when several match
     * @throws UnrecognizedOptionException when none matches and unknown tokens are not arguments
     */
    private String uniqueMatch(final String name) throws ParseException
    {
        final List<String> matching = options.getMatchingOptions(name);
        if (matching.isEmpty())
        {
            handleUnknown(currentToken);
            return null;
        }
        if (matching.size() > 1)
        {
            throw new AmbiguousOptionException(name, matching);
        }
        return matching.get(0);
    }

    /**
     * A token with one leading hyphen: a short name, a long name, a long name followed by its
     * value, a Java property, or several short names together.
     */
    private void handleShortAndLongOption(final String token) throws ParseException
    {
        final String t = Util.stripLeadingHyphens(token);
        final int eq = t.indexOf('=');
        if (t.length() == 1 || eq == -1)
        {
            handleWithoutEquals(token, t);
        }
        else
        {
            handleWithEquals(token, t.substring(0, eq), t.substring(eq + 1));
        }
    }

    /**
     * "-S", "-L", "-Lvalue", "-Kkey" or concatenated short options: no "=" in <code>name</code>, or
     * <code>name</code> is one character (even "="), which is a short name or unknown.
     */
    private void handleWithoutEquals(final String token, final String name) throws ParseException
    {
        if (options.hasShortOption(name))
        {
            take(options.getOption(name));
        }
        else if (name.length() == 1)
        {
            handleUnknown(token);
        }
        else if (!options.getMatchingOptions(name).isEmpty())
        {
            handleLongName(token);
        }
        else
        {
            final String prefix = longPrefix(options, name);
            if (prefix != null && options.getOption(prefix).acceptsArg())
            {
                takeWith(options.getOption(prefix), name.substring(prefix.length()));
            }
            else if (isJavaProperty(options, name))
            {
                takeWith(options.getOption(name.substring(0, 1)), name.substring(1));
            }
            else
            {
                handleConcatenatedOptions(token);
            }
        }
    }

    /** "-S=value", "-Kkey=value" or "-L=value": <code>name</code> before the first "=", <code>value</code> after it. */
    private void handleWithEquals(final String token, final String name, final String value) throws ParseException
    {
        if (name.isEmpty())
        {
            // "-=value" names no option, even when an option is named ""
            handleUnknown(token);
        }
        else if (name.length() == 1)
        {
            final Option option = options.getOption(name);
            if (option != null && option.acceptsArg())
            {
                takeWith(option, value);
            }
            else
            {
                handleUnknown(token);
            }
        }
        else if (isJavaProperty(options, name))
        {
            takeWith(options.getOption(name.substring(0, 1)), name.substring(1), value);
        }
        else
        {
            handleLongNameWithValue(token);
        }
    }

    /**
     * Breaks <code>token</code> into its constituent parts
     * using the following algorithm.
     *
     * <ul>
     *  <li>ignore the first character ("<b>-</b>")</li>
     *  <li>for each remaining character check if an {@link Option}
     *  exists with that id.</li>
     *  <li>if an {@link Option} does exist then it is given; if it
     *  can have an argument value and there are remaining characters
     *  in the token, they are its value and the token is done.</li>
     *  <li>if an {@link Option} does <b>NOT</b> exist, the token is
     *  handled as an unknown token: for a token starting with "-", an
     *  exception unless <code>stopAtNonOption</code> is set, in which case
     *  the rest of the token (from that character, or the whole token if it
     *  is the first) and every token after it are arguments.</li>
     * </ul>
     *
     * @param token The current token to be <b>burst</b>
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line token.
     */
    protected void handleConcatenatedOptions(final String token) throws ParseException
    {
        for (int i = 1; i < token.length(); i++)
        {
            final String name = String.valueOf(token.charAt(i));
            if (!options.hasOption(name))
            {
                handleUnknown(stopAtNonOption && i > 1 ? token.substring(i) : token);
                return;
            }
            take(options.getOption(name));
            if (currentOption != null && token.length() != i + 1)
            {
                currentOption.addValueForProcessing(token.substring(i + 1));
                return;
            }
        }
    }

    // ---- token rules: how a token reads against the Options

    /** An argument is a token that is no option of the Options, or a number. */
    static boolean isArgument(final Options options, final String token)
    {
        return !isOption(options, token) || isNumber(token);
    }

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

    private static boolean isOption(final Options options, final String token)
    {
        if (!token.startsWith("-") || token.length() == 1)
        {
            return false;
        }
        // the token before any '=' (an '=' is never at index 0, since the token starts with "-")
        final int eq = token.indexOf('=');
        final String head = eq == -1 ? token : token.substring(0, eq);
        // a long name or a prefix of one
        if (!options.getMatchingOptions(head).isEmpty())
        {
            return true;
        }
        if (!token.startsWith("--") && longPrefix(options, token) != null)
        {
            return true;
        }
        return isShortOption(options, head.substring(1));
    }

    /** A short name, or a short name followed by its value (<code>name</code> without the hyphen and any "=value"). */
    private static boolean isShortOption(final Options options, final String name)
    {
        return options.hasShortOption(name) || !name.isEmpty() && options.hasShortOption(name.substring(0, 1));
    }

    /**
     * The longest long name, at least two characters long, that the token (without leading
     * hyphens) starts with and that leaves at least two characters after it; null if none.
     */
    static String longPrefix(final Options options, final String token)
    {
        final String t = Util.stripLeadingHyphens(token);
        for (int i = t.length() - 2; i > 1; i--)
        {
            final String prefix = t.substring(0, i);
            if (options.hasLongOption(prefix))
            {
                return prefix;
            }
        }
        return null;
    }

    /**
     * The token's first character names an option of the Options that takes two or more values
     * (a Java property such as "Dkey=value"). The token is not empty.
     */
    static boolean isJavaProperty(final Options options, final String token)
    {
        final Option option = options.getOption(token.substring(0, 1));
        return option != null && (option.getArgs() >= 2 || option.getArgs() == Option.UNLIMITED_VALUES);
    }
}
