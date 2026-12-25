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
        getRun().clearSelections();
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
            getRun().applyDefaults(properties, cmd, (option, value) ->
            {
                // the declared option keeps its default value for later parses
                option.addDefault(value);
                take(option);
                setCurrentOption(null);
            });
        }
        getRun().checkComplete();
        return cmd;
    }

    /**
     * Returns the parse in progress. Its state is in the protected fields, where a subclass can
     * replace it, so this is a new view of them each time.
     *
     * @return the view
     */
    private ParseRun getRun()
    {
        return new ParseRun(options, expectedOpts);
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
        final ParseRun.Token given = new ParseRun.Token(options, token);
        if (skipParsing)
        {
            cmd.addArg(token);
        }
        else if (ParseRun.Token.DOUBLE_HYPHEN.equals(token))
        {
            skipParsing = true;
        }
        else if (isValueExpected() && given.isArgument())
        {
            currentOption.addValueForProcessing(Option.valueIn(token));
        }
        else
        {
            handleOption(given);
        }

        if (!isValueExpected())
        {
            setCurrentOption(null);
        }
    }

    /**
     * Handles a token that is not a value of the current option.
     *
     * @param token the token
     * @throws ParseException if the token does not fit the options
     */
    private void handleOption(final ParseRun.Token token) throws ParseException
    {
        final ParseRun.Match match = token.match();
        if (match != null)
        {
            final Option option = take(match.getOption());
            match.addValuesTo(option);
            setCurrentOption(match.isValueExpected() ? option : null);
        }
        else if (token.isClusterLike())
        {
            handleConcatenatedOptions(token.getText());
        }
        else
        {
            // the field, because match has called methods of Options and they can have changed it
            handleUnknownToken(new ParseRun.Token(options, currentToken));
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
    private void handleUnknownToken(final ParseRun.Token token) throws ParseException
    {
        if (!stopAtNonOption && token.isHyphenated())
        {
            token.reject();
        }
        cmd.addArg(token.getText());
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
        final ParseRun.Token given = new ParseRun.Token(options, token);
        final List<Option> cluster = given.cluster();
        for (final Option declared : cluster)
        {
            final Option option = take(declared);
            setCurrentOption(option.hasArg() ? option : null);
        }

        final String rest = token.substring(1 + cluster.size());
        if (rest.isEmpty())
        {
            return;
        }
        if (cluster.isEmpty())
        {
            handleUnknownToken(given);
        }
        else if (currentOption != null)
        {
            currentOption.addValueForProcessing(rest);
        }
        else
        {
            handleUnknownToken(stopAtNonOption ? new ParseRun.Token(options, rest) : given);
        }
    }

    /**
     * Adds an option to the command line.
     *
     * @param declared the option as the Options declare it
     * @return its copy on the command line, for the values given to it
     * @throws ParseException if the option before it lacks a value, or another option of its group was given
     */
    private Option take(final Option declared) throws ParseException
    {
        checkArgumentOfCurrentOption();
        final Option option = (Option) declared.clone();
        getRun().record(option);
        cmd.addOption(option);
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
