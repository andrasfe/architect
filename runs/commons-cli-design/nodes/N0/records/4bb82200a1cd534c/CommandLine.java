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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * Represents list of arguments parsed against a {@link Options} descriptor.
 * <p>
 * It allows querying of a boolean {@link #hasOption(String opt)},
 * in addition to retrieving the {@link #getOptionValue(String opt)}
 * for options requiring arguments.
 * <p>
 * Additionally, any left-over or unrecognized arguments,
 * are available for further processing.
 *
 * @version $Id: CommandLine.java 1786144 2017-03-09 11:34:57Z britter $
 */
public class CommandLine implements Serializable
{
    /** The serial version UID. */
    private static final long serialVersionUID = 1L;

    /** the unrecognized options/arguments */
    private final List<String> args = new LinkedList<String>();

    /** the processed options */
    private final List<Option> options = new ArrayList<Option>();

    /**
     * Creates a command line.
     */
    protected CommandLine()
    {
        // nothing to do
    }

    /**
     * Query to see if an option has been set.
     *
     * @param opt Short name of the option
     * @return true if set, false if not
     */
    public boolean hasOption(final String opt)
    {
        return options.contains(resolveOption(opt));
    }

    /**
     * Query to see if an option has been set.
     *
     * @param opt character name of the option
     * @return true if set, false if not
     */
    public boolean hasOption(final char opt)
    {
        return hasOption(String.valueOf(opt));
    }

    /**
     * Return the <code>Object</code> type of this <code>Option</code>.
     *
     * @param opt the name of the option
     * @return the type of this <code>Option</code>
     * @deprecated due to System.err message. Instead use getParsedOptionValue(String)
     */
    @Deprecated
    public Object getOptionObject(final String opt)
    {
        try
        {
            return getParsedOptionValue(opt);
        }
        catch (final ParseException pe)
        {
            System.err.println("Exception found converting " + opt + " to desired type: " + pe.getMessage());
            return null;
        }
    }

    /**
     * Return a version of this <code>Option</code> converted to a particular type.
     *
     * @param opt the name of the option
     * @return the value parsed into a particular object
     * @throws ParseException if there are problems turning the option value into the desired type
     * @see PatternOptionBuilder
     * @since 1.2
     */
    public Object getParsedOptionValue(final String opt) throws ParseException
    {
        final String res = getOptionValue(opt);
        final Option option = resolveOption(opt);

        if (option == null || res == null)
        {
            return null;
        }

        return TypeHandler.createValue(res, option.getType());
    }

    /**
     * Return the <code>Object</code> type of this <code>Option</code>.
     *
     * @param opt the name of the option
     * @return the type of opt
     */
    public Object getOptionObject(final char opt)
    {
        return getOptionObject(String.valueOf(opt));
    }

    /**
     * Retrieve the first argument, if any, of this option.
     *
     * @param opt the name of the option
     * @return Value of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String getOptionValue(final String opt)
    {
        final String[] values = getOptionValues(opt);

        return (values == null) ? null : values[0];
    }

    /**
     * Retrieve the first argument, if any, of this option.
     *
     * @param opt the character name of the option
     * @return Value of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String getOptionValue(final char opt)
    {
        return getOptionValue(String.valueOf(opt));
    }

    /**
     * Retrieves the array of values, if any, of an option.
     *
     * @param opt string name of the option
     * @return Values of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String[] getOptionValues(final String opt)
    {
        final List<String> values = new ArrayList<String>();

        for (final Option option : options)
        {
            if (option.isNamed(opt))
            {
                values.addAll(option.getValuesList());
            }
        }

        return values.isEmpty() ? null : values.toArray(new String[0]);
    }

    /**
     * Retrieves the option object given the long or short option as a String
     *
     * @param opt short or long name of the option
     * @return Canonicalized option
     */
    private Option resolveOption(final String opt)
    {
        final String name = Util.stripLeadingHyphens(opt);
        for (final Option option : options)
        {
            if (option.isNamed(name))
            {
                return option;
            }
        }

        return null;
    }

    /**
     * Retrieves the array of values, if any, of an option.
     *
     * @param opt character name of the option
     * @return Values of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String[] getOptionValues(final char opt)
    {
        return getOptionValues(String.valueOf(opt));
    }

    /**
     * Retrieve the first argument, if any, of an option.
     *
     * @param opt name of the option
     * @param defaultValue is the default value to be returned if the option
     * is not specified
     * @return Value of the argument if option is set, and has an argument,
     * otherwise <code>defaultValue</code>.
     */
    public String getOptionValue(final String opt, final String defaultValue)
    {
        return Optional.ofNullable(getOptionValue(opt)).orElse(defaultValue);
    }

    /**
     * Retrieve the argument, if any, of an option.
     *
     * @param opt character name of the option
     * @param defaultValue is the default value to be returned if the option
     * is not specified
     * @return Value of the argument if option is set, and has an argument,
     * otherwise <code>defaultValue</code>.
     */
    public String getOptionValue(final char opt, final String defaultValue)
    {
        return getOptionValue(String.valueOf(opt), defaultValue);
    }

    /**
     * Retrieve the map of values associated to the option. This is convenient
     * for options specifying Java properties like <tt>-Dparam1=value1
     * -Dparam2=value2</tt>. The first argument of the option is the key, and
     * the 2nd argument is the value. If the option has only one argument
     * (<tt>-Dfoo</tt>) it is considered as a boolean flag and the value is
     * <tt>"true"</tt>.
     *
     * @param opt name of the option
     * @return The Properties mapped by the option, never <tt>null</tt>
     *         even if the option doesn't exists
     * @since 1.2
     */
    public Properties getOptionProperties(final String opt)
    {
        final Properties props = new Properties();
        for (final Option option : options)
        {
            if (option.isNamed(opt))
            {
                // the first value is the key, the second its value; a key alone is a flag
                final Iterator<String> values = option.getValuesList().iterator();
                if (values.hasNext())
                {
                    props.put(values.next(), values.hasNext() ? values.next() : "true");
                }
            }
        }

        return props;
    }

    /**
     * Retrieve any left-over non-recognized options and arguments
     *
     * @return remaining items passed in but not parsed as an array
     */
    public String[] getArgs()
    {
        return args.toArray(new String[0]);
    }

    /**
     * Retrieve any left-over non-recognized options and arguments
     *
     * @return remaining items passed in but not parsed as a <code>List</code>.
     */
    public List<String> getArgList()
    {
        return args;
    }

    /**
     * Add left-over unrecognized option/argument.
     *
     * @param arg the unrecognized option/argument.
     */
    protected void addArg(final String arg)
    {
        args.add(arg);
    }

    /**
     * Add an option to the command line.  The values of the option are stored.
     *
     * @param opt the processed option
     */
    protected void addOption(final Option opt)
    {
        options.add(opt);
    }

    /**
     * Returns an iterator over the Option members of CommandLine.
     *
     * @return an <code>Iterator</code> over the processed {@link Option}
     * members of this {@link CommandLine}
     */
    public Iterator<Option> iterator()
    {
        return options.iterator();
    }

    /**
     * Returns an array of the processed {@link Option}s.
     *
     * @return an array of the processed {@link Option}s.
     */
    public Option[] getOptions()
    {
        return options.toArray(new Option[0]);
    }

    /**
     * A nested builder class to create <code>CommandLine</code> instance
     * using descriptive methods.
     *
     * @since 1.4
     */
    public static final class Builder
    {
        /**
         * CommandLine that is being build by this Builder.
         */
        private final CommandLine commandLine = new CommandLine();

        /**
         * Add an option to the command line. The values of the option are stored.
         *
         * @param opt the processed option
         *
         * @return this Builder instance for method chaining.
         */
        public Builder addOption(final Option opt)
        {
            commandLine.addOption(opt);
            return this;
        }

        /**
         * Add left-over unrecognized option/argument.
         *
         * @param arg the unrecognized option/argument.
         *
         * @return this Builder instance for method chaining.
         */
        public Builder addArg(final String arg)
        {
            commandLine.addArg(arg);
            return this;
        }

        /**
         * Returns the command line with everything added so far.
         *
         * @return the command line
         */
        public CommandLine build()
        {
            return commandLine;
        }
    }

    /** Default values of options, which apply to those a command line does not give. */
    static final class Defaults
    {
        /** The options that may be given. */
        private final Options options;

        /** The values by option name. */
        private final Properties properties;

        /**
         * Creates defaults.
         *
         * @param declared the options that may be given
         * @param values the values by option name
         */
        Defaults(final Options declared, final Properties values)
        {
            options = declared;
            properties = values;
        }

        /**
         * Passes on the options that the properties turn on: those not given, of a group with none
         * given, whose property is a value for them, or for an option without values says yes.
         *
         * @param requirements what the options given so far have met
         * @param given the options given so far
         * @param target takes each such option before the next one is looked at
         * @throws ParseException if a property names no option, or the target throws it
         */
        void apply(final Options.Requirements requirements, final CommandLine given, final Target target)
                throws ParseException
        {
            for (final Enumeration<?> names = properties.propertyNames(); names.hasMoreElements();)
            {
                final String name = names.nextElement().toString();
                final Option option = options.getOption(name);
                if (option == null)
                {
                    throw new UnrecognizedOptionException("Default option wasn't defined", name);
                }

                final String value = properties.getProperty(name);
                if (!given.hasOption(name) && !requirements.isGroupSelected(option)
                        && (option.hasArg() || isYes(value)))
                {
                    target.accept(option, value);
                }
            }
        }

        /**
         * Returns whether a default value turns on an option that takes no values.
         *
         * @param value the value, or null
         * @return true if it is "yes", "true" or "1"
         */
        private static boolean isYes(final String value)
        {
            return value != null && value.matches("(?iu)yes|true|1");
        }

        /** Takes the options that have a default value. */
        @FunctionalInterface
        interface Target
        {
            /**
             * Takes an option.
             *
             * @param option the option
             * @param value its default value
             * @throws ParseException if the option cannot be given
             */
            void accept(Option option, String value) throws ParseException;
        }
    }

    /**
     * One token of the command line, read against the options there are. Reading it changes nothing.
     */
    static final class Token
    {
        /** The token after which all others are arguments. */
        static final String END_OF_OPTIONS = "--";

        /** The length of a hyphen and a short option's name. */
        static final int SHORT_OPTION_LENGTH = 2;

        /** What a long name starts with; one hyphen is accepted too. */
        static final String LONG_NAME_PREFIX = "--";

        /** The shortest long name that may run on into its value, as in <code>-Xmx512m</code>. */
        private static final int SHORTEST_RUN_ON = 2;

        /** The options that may be given. */
        private final Options options;

        /** The token as it was given. */
        private final String text;

        /** The part before an equals sign, with its hyphens. */
        private final String name;

        /** The part after an equals sign, or empty if there is no such sign. */
        private final List<String> values;

        /**
         * Creates a token.
         *
         * @param declared the options that may be given
         * @param given the token as it was given
         */
        Token(final Options declared, final String given)
        {
            final List<String> parts = Arrays.asList(given.split("=", 2));
            options = declared;
            text = given;
            name = parts.get(0);
            values = parts.subList(1, parts.size());
        }

        /**
         * Returns the part of this token after an equals sign.
         *
         * @return the value, or an empty list if there is no equals sign
         */
        List<String> getValues()
        {
            return Collections.unmodifiableList(values);
        }

        /**
         * Returns whether this token is written like an option: a hyphen and something after it.
         *
         * @return true if it is
         */
        boolean isHyphenated()
        {
            return text.startsWith("-") && !"-".equals(text);
        }

        /**
         * Returns the option that this whole token names.
         *
         * @return the option
         * @throws UnrecognizedOptionException if there is none
         */
        Option requireOption() throws UnrecognizedOptionException
        {
            if (!options.hasOption(text))
            {
                reject();
            }
            return options.getOption(text);
        }

        /**
         * Reports that this token should name an option and does not.
         *
         * @throws UnrecognizedOptionException always
         */
        void reject() throws UnrecognizedOptionException
        {
            throw new UnrecognizedOptionException("Unrecognized option: " + text, text);
        }

        /**
         * Returns whether this token may be the value of the option before it: it is a number, or does
         * not start like an option. More tokens start like one than {@link #match()} accepts, such as
         * <code>--flag=value</code> or a shortened name of several options. They are mistakes to
         * report, not values.
         *
         * @return true if the token can be read as an argument
         */
        boolean isArgument()
        {
            return isNumber() || !isOptionLike();
        }

        /**
         * Finds the option this token means and the values that are part of it.
         * <pre>
         * --L  --L=V  -L  -L=V  -LV  -S  -S=V  -SV1=V2
         * </pre>
         * L is a long name, whole or shortened, S a short one.
         *
         * @return the option and values, or null if no option matches the whole token
         * @throws ParseException if it is a shortened long name of several options
         */
        Match match() throws ParseException
        {
            // "-=value" names no option, even when an option is named ""
            if (!isHyphenated() || "-".equals(name))
            {
                return null;
            }
            if (text.startsWith(LONG_NAME_PREFIX))
            {
                return matchName(uniqueMatch(name));
            }
            if (name.length() == SHORT_OPTION_LENGTH)
            {
                return matchName(options.getOption(name));
            }

            final String bare = name.substring(1);
            if (values.isEmpty())
            {
                return matchWithoutEquals(bare);
            }
            final Option property = propertyOption(bare);
            return property == null ? matchName(uniqueMatch(name))
                    : new Match(property, Arrays.asList(bare.substring(1), values.get(0)));
        }

        /**
         * Returns whether this token can be several short options written as one, like <code>-abc</code>,
         * if no option matches the whole token.
         *
         * @return true if it has one hyphen, two characters or more after it, and no equals sign
         */
        boolean isClusterLike()
        {
            return isHyphenated() && !text.startsWith(LONG_NAME_PREFIX) && text.length() > SHORT_OPTION_LENGTH
                    && values.isEmpty();
        }

        /**
         * Reads the short options written as one token. The first character after the hyphen that names
         * no option ends them, and so does an option that takes a value, which is the rest of the token.
         *
         * @return the options, one for each character after the hyphen
         */
        List<Option> cluster()
        {
            final List<Option> cluster = new ArrayList<Option>();
            for (int i = 1; i < text.length(); i++)
            {
                final Option option = options.getOption(text.substring(i, i + 1));
                if (option == null)
                {
                    break;
                }
                cluster.add(option);
                if (option.hasArg())
                {
                    break;
                }
            }
            return cluster;
        }

        /**
         * Finds the option whose long name this token gives, which may be shortened as long as no other
         * starts alike. After two hyphens the name ends at an equals sign, after one it is the whole token.
         *
         * @return the option, or null if there is none
         * @throws ParseException if several names start like this
         */
        Option longOption() throws ParseException
        {
            return uniqueMatch(text.startsWith(LONG_NAME_PREFIX) ? name : text);
        }

        /**
         * Matches an option by its name, with the value after an equals sign if there is one.
         *
         * @param option the option of the name, or null if there is none
         * @return the option and value, or null if there is no option or it does not take the value
         */
        private Match matchName(final Option option)
        {
            return option == null || !values.isEmpty() && !option.acceptsArg() ? null : new Match(option, values);
        }

        /**
         * Matches one hyphen and a name of several characters, without an equals sign.
         *
         * @param bare the name without its hyphen
         * @return the option, with a value if the name runs on into one, or null
         * @throws ParseException if it is a shortened long name of several options
         */
        private Match matchWithoutEquals(final String bare) throws ParseException
        {
            final Option named = options.hasShortOption(bare) ? options.getOption(bare) : uniqueMatch(name);
            if (named != null)
            {
                return new Match(named, values);
            }

            // a name that runs on into its value: -Xmx512m, -Dproperty
            final String runOn = longNameAtStart();
            if (runOn != null && options.getOption(runOn).acceptsArg())
            {
                return new Match(options.getOption(runOn), Arrays.asList(bare.substring(runOn.length())));
            }
            final Option property = propertyOption(bare);
            return property == null ? null : new Match(property, Arrays.asList(bare.substring(1)));
        }

        /**
         * Finds the option a long name means, which may be shortened as long as no other starts alike.
         *
         * @param longName the long name or the beginning of it
         * @return the option, or null if there is none
         * @throws AmbiguousOptionException if there are several and none has the text as its whole name
         */
        private Option uniqueMatch(final String longName) throws AmbiguousOptionException
        {
            final List<String> matching = options.getMatchingOptions(longName);
            final Iterator<String> names = matching.iterator();
            final Option option = names.hasNext() ? options.getOption(names.next()) : null;
            if (names.hasNext())
            {
                throw new AmbiguousOptionException(longName, matching);
            }
            return option;
        }

        /**
         * Finds the option that a name like <code>Dproperty</code> sets a property of.
         *
         * @param bare a name without its hyphen
         * @return the option named by the first character if it takes several values, or null
         */
        private Option propertyOption(final String bare)
        {
            final Option named = options.getOption(bare.substring(0, 1));
            // asks getArgs, not hasArgs, because a subclass may override it
            final int count = named == null ? 0 : named.getArgs();
            return count > 1 || count == Option.UNLIMITED_VALUES ? named : null;
        }

        /**
         * Finds the long name this token runs on from (<code>-Xmx512m</code> from <code>Xmx</code>).
         *
         * @return the longest such name that leaves two characters or more for the value, or null
         */
        private String longNameAtStart()
        {
            final String run = text.substring(1);
            for (int end = run.length() - 2; end >= SHORTEST_RUN_ON; end--)
            {
                if (options.hasLongOption(run.substring(0, end)))
                {
                    return run.substring(0, end);
                }
            }
            return null;
        }

        /**
         * Returns whether this token starts like one of the options.
         *
         * @return true if it has a hyphen and after it the beginning of a long name, or an option's name
         */
        private boolean isOptionLike()
        {
            return isHyphenated()
                    && (!options.getMatchingOptions(name).isEmpty()
                        || !text.startsWith(LONG_NAME_PREFIX) && longNameAtStart() != null
                        || isShortOptionLike(name.substring(1)));
        }

        /**
         * Returns whether a name is a short option, or starts with one.
         *
         * @param bare a name without its first hyphen
         * @return true if it is or does
         */
        private boolean isShortOptionLike(final String bare)
        {
            return options.hasShortOption(bare) || !bare.isEmpty() && options.hasShortOption(bare.substring(0, 1));
        }

        /**
         * Returns whether this token is a number.
         *
         * @return true if it is
         */
        private boolean isNumber()
        {
            try
            {
                Double.parseDouble(text);
                return true;
            }
            catch (final NumberFormatException e)
            {
                return false;
            }
        }
    }

    /** The option a token means, and the values that are part of the token. */
    static final class Match
    {
        /** The option as the Options declare it. */
        private final Option option;

        /** The values in the token. */
        private final List<String> values;

        /**
         * Creates a match.
         *
         * @param matched the option
         * @param attached the values in the token
         */
        Match(final Option matched, final List<String> attached)
        {
            option = matched;
            values = attached;
        }

        /**
         * Returns the option.
         *
         * @return the option as the Options declare it
         */
        Option getOption()
        {
            return option;
        }

        /**
         * Adds the values that are part of the token to the option on the command line.
         *
         * @param given the copy of the option there
         * @return true if the tokens after this one may be more values of it
         */
        boolean addValuesTo(final Option given)
        {
            for (final String value : values)
            {
                given.addValueForProcessing(value);
            }
            return option.hasArg() && values.isEmpty();
        }
    }
}
