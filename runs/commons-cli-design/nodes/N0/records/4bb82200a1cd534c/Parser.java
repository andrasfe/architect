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
import java.util.List;
import java.util.ListIterator;
import java.util.Properties;

/**
 * <code>Parser</code> creates {@link CommandLine}s.
 *
 * @version $Id: Parser.java 1744812 2016-05-20 23:36:20Z ggregory $
 * @deprecated since 1.3, the two-pass parsing with the flatten method is not enough flexible to handle complex cases
 */
@Deprecated
public abstract class Parser implements CommandLineParser
{
    /** The command line instance. */
    protected CommandLine cmd;

    /** The current options. */
    private Options options;

    /** The required options and groups not found so far. */
    private List requiredOptions;

    /**
     * Sets the options of the parse under way, and with them the options it requires.
     *
     * @param opts the options that may be given
     */
    protected void setOptions(final Options opts)
    {
        options = opts;
        requiredOptions = new ArrayList(opts.getRequiredOptions());
    }

    /**
     * Returns the options of the parse under way.
     *
     * @return the options that may be given
     */
    protected Options getOptions()
    {
        return options;
    }

    /**
     * Returns the required options and groups not found so far.
     *
     * @return the keys of the options, and the groups
     */
    protected List getRequiredOptions()
    {
        return requiredOptions;
    }

    /**
     * Subclasses must implement this method to reduce
     * the <code>arguments</code> that have been passed to the parse method.
     *
     * @param opts The Options to parse the arguments by.
     * @param arguments The arguments that have to be flattened.
     * @param stopAtNonOption specifies whether to stop
     * flattening when a non option has been encountered
     * @return a String array of the flattened arguments
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line tokens.
     */
    protected abstract String[] flatten(Options opts, String[] arguments, boolean stopAtNonOption)
            throws ParseException;

    /**
     * Parses the specified <code>arguments</code> based
     * on the specified {@link Options}.
     *
     * @param opts the <code>Options</code>
     * @param arguments the <code>arguments</code>
     * @return the <code>CommandLine</code>
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line tokens.
     */
    @Override
    public CommandLine parse(final Options opts, final String... arguments) throws ParseException
    {
        return parse(opts, arguments, null, false);
    }

    /**
     * Parse the arguments according to the specified options and properties.
     *
     * @param opts       the specified Options
     * @param arguments  the command line arguments
     * @param properties command line option name-value pairs
     * @return the list of atomic option and value tokens
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line tokens.
     *
     * @since 1.1
     */
    public CommandLine parse(final Options opts, final String[] arguments, final Properties properties)
            throws ParseException
    {
        return parse(opts, arguments, properties, false);
    }

    /**
     * Parses the specified <code>arguments</code>
     * based on the specified {@link Options}.
     *
     * @param opts            the <code>Options</code>
     * @param arguments       the <code>arguments</code>
     * @param stopAtNonOption if <tt>true</tt> an unrecognized argument stops
     *     the parsing and the remaining arguments are added to the
     *     {@link CommandLine}s args list. If <tt>false</tt> an unrecognized
     *     argument triggers a ParseException.
     * @return the <code>CommandLine</code>
     * @throws ParseException if an error occurs when parsing the arguments.
     */
    @Override
    public CommandLine parse(final Options opts, final String[] arguments, final boolean stopAtNonOption)
            throws ParseException
    {
        return parse(opts, arguments, null, stopAtNonOption);
    }

    /**
     * Parse the arguments according to the specified options and
     * properties.
     *
     * @param opts the specified Options
     * @param arguments the command line arguments
     * @param properties command line option name-value pairs
     * @param stopAtNonOption if <tt>true</tt> an unrecognized argument stops
     *     the parsing and the remaining arguments are added to the
     *     {@link CommandLine}s args list. If <tt>false</tt> an unrecognized
     *     argument triggers a ParseException.
     *
     * @return the list of atomic option and value tokens
     *
     * @throws ParseException if there are any problems encountered
     * while parsing the command line tokens.
     *
     * @since 1.1
     */
    public CommandLine parse(final Options opts, final String[] arguments, final Properties properties,
            final boolean stopAtNonOption) throws ParseException
    {
        // clear out the data in options in case it's been used before (CLI-71)
        for (final Option option : opts.helpOptions())
        {
            option.clearValues();
        }
        new Options.Requirements(opts, opts.getRequiredOptions()).clearSelections();

        setOptions(opts);
        cmd = new CommandLine();

        final String[] given = arguments == null ? new String[0] : arguments;
        final ListIterator<String> tokens =
                Arrays.asList(flatten(getOptions(), given, stopAtNonOption)).listIterator();
        boolean onlyArguments = false;
        while (tokens.hasNext())
        {
            final String token = tokens.next();
            if (isEndOfOptions(token, stopAtNonOption && !onlyArguments))
            {
                onlyArguments = true;
            }
            else if (!onlyArguments && isOption(token, stopAtNonOption))
            {
                processOption(token, tokens);
            }
            else
            {
                cmd.addArg(token);
                onlyArguments |= stopAtNonOption;
            }
        }

        processProperties(properties);
        checkRequiredOptions();
        return cmd;
    }

    /**
     * Returns whether a token only marks where the options end.
     *
     * @param token the token
     * @param isHyphenEnd whether a single hyphen marks it, too
     * @return true if it does
     */
    private static boolean isEndOfOptions(final String token, final boolean isHyphenEnd)
    {
        return CommandLine.Token.END_OF_OPTIONS.equals(token) || isHyphenEnd && "-".equals(token);
    }

    /**
     * Returns whether a token is to be processed as an option.
     *
     * @param token the token
     * @param stopAtNonOption whether a token that names no option is an argument instead of an error
     * @return true if it is
     */
    private boolean isOption(final String token, final boolean stopAtNonOption)
    {
        return new CommandLine.Token(getOptions(), token).isHyphenated() && (!stopAtNonOption || getOptions().hasOption(token));
    }

    /**
     * Sets the values of Options using the values in <code>properties</code>.
     *
     * @param properties The value properties to be processed.
     * @throws ParseException if there are any problems encountered
     *                        while processing the properties.
     */
    protected void processProperties(final Properties properties) throws ParseException
    {
        if (properties != null)
        {
            final Options.Requirements requirements = new Options.Requirements(getOptions(), getRequiredOptions());
            new CommandLine.Defaults(getOptions(), properties).apply(requirements, cmd, (option, value) ->
            {
                // no value (a property that is no string) has no parts between separators
                if (value != null || !option.hasValueSeparator())
                {
                    option.addDefault(value);
                }
                cmd.addOption(option);
                requirements.record(option);
            });
        }
    }

    /**
     * Throws a {@link MissingOptionException} if all of the required options
     * are not present.
     *
     * @throws MissingOptionException if any of the required Options
     * are not present.
     */
    protected void checkRequiredOptions() throws MissingOptionException
    {
        if (!getRequiredOptions().isEmpty())
        {
            throw new MissingOptionException(getRequiredOptions());
        }
    }

    /**
     * Process the argument values for the specified Option
     * <code>opt</code> using the values retrieved from the
     * specified iterator <code>iter</code>.
     *
     * @param opt The current Option
     * @param iter The iterator over the flattened command line Options.
     *
     * @throws ParseException if an argument value is required
     * and it is has not been found.
     */
    public void processArgs(final Option opt, final ListIterator<String> iter) throws ParseException
    {
        // take values until a token is an option, or the option takes no more
        while (iter.hasNext())
        {
            final String token = iter.next();
            if (token == null || getOptions().hasOption(token) && token.startsWith("-")
                    || !opt.canTakeValue())
            {
                iter.previous();
                break;
            }
            opt.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(token));
        }

        if (opt.getValues() == null && !opt.hasOptionalArg())
        {
            throw new MissingArgumentException(opt);
        }
    }

    /**
     * Process the Option specified by <code>arg</code> using the values
     * retrieved from the specified iterator <code>iter</code>.
     *
     * @param arg The String value representing an Option
     * @param iter The iterator over the flattened command line arguments.
     *
     * @throws ParseException if <code>arg</code> does not represent an Option
     */
    protected void processOption(final String arg, final ListIterator<String> iter) throws ParseException
    {
        final Option option = (Option) new CommandLine.Token(getOptions(), arg).requireOption().clone();
        new Options.Requirements(getOptions(), getRequiredOptions()).record(option);
        if (option.hasArg())
        {
            processArgs(option, iter);
        }
        cmd.addOption(option);
    }
}
