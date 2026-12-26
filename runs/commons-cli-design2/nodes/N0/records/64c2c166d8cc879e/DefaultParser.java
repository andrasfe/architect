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
        given.forgetSelections();
        cmd = new CommandLine();

        if (arguments != null)
        {
            for (final String argument : arguments)
            {
                currentToken = argument;
                handleCurrentToken();
            }
        }
        checkArgumentOfCurrentOption();

        if (properties != null)
        {
            final PendingOptions pending = getPending();
            pending.applyDefaults(properties, cmd, (option, value) ->
            {
                // the declared option keeps its default value for later parses
                option.addDefault(value);
                cmd.addOption(pending.take(option));
                // it has its value: a subclass sees no current option after the parse
                setCurrentOption(null);
            });
        }
        getPending().checkComplete();
        return cmd;
    }

    /**
     * Returns the options not found so far. A subclass can replace the fields they are in, so this
     * reads them anew.
     *
     * @return the options not found so far
     */
    private PendingOptions getPending()
    {
        return new PendingOptions(options, expectedOpts);
    }

    /**
     * Handles the current token.
     *
     * @throws ParseException if the token does not fit the options
     */
    private void handleCurrentToken() throws ParseException
    {
        if (skipParsing)
        {
            cmd.addArg(currentToken);
        }
        else if (Util.DOUBLE_HYPHEN.equals(currentToken))
        {
            skipParsing = true;
        }
        else
        {
            handleOptionOrValue();
        }

        if (!isValueExpected())
        {
            setCurrentOption(null);
        }
    }

    /**
     * Handles the current token before the end of the options: a value of the current option, or an option.
     *
     * @throws ParseException if the token does not fit the options
     */
    private void handleOptionOrValue() throws ParseException
    {
        final Token given = new Token(options, currentToken);
        if (isValueExpected() && given.isArgument())
        {
            currentOption.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(currentToken));
            return;
        }

        final Match match = given.match();
        if (match != null)
        {
            addOption(match);
        }
        else if (given.isClusterLike())
        {
            handleConcatenatedOptions(currentToken);
        }
        else
        {
            handleUnknownToken(currentToken);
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
     * Handles a token no option matches: an argument, or an error when it looks like an option.
     *
     * @param token the token
     * @throws ParseException if the token looks like an option and parsing does not stop there
     */
    private void handleUnknownToken(final String token) throws ParseException
    {
        if (!stopAtNonOption && Util.isHyphenated(token))
        {
            throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        cmd.addArg(token);
        skipParsing |= stopAtNonOption;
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
        final Cluster cluster = new Cluster(options, token);
        Option last = null;
        for (final Match match : cluster.getMatches())
        {
            last = addOption(match);
        }

        final String rest = cluster.getRest();
        if (rest.isEmpty())
        {
            return;
        }
        if (cluster.getNames().isEmpty())
        {
            handleUnknownToken(token);
        }
        else if (cluster.isValueNext())
        {
            last.addValueForProcessing(rest);
        }
        else
        {
            handleUnknownToken(stopAtNonOption ? rest : token);
        }
    }

    /**
     * Adds an option to the command line, with the values that are part of its token. It becomes the
     * current option if the tokens to come may be its values.
     *
     * @param match the option as the Options declare it, and the values
     * @return the option on the command line
     * @throws ParseException if the option before it lacks a value, or another option of its group was given
     */
    private Option addOption(final Match match) throws ParseException
    {
        checkArgumentOfCurrentOption();
        final Option option = getPending().take(match.getOption());
        cmd.addOption(option);
        match.addValuesTo(option);
        setCurrentOption(match.isValueSeparate() ? option : null);
        return option;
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
}
