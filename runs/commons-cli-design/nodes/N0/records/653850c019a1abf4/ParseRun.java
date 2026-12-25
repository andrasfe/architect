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
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

/**
 * One parse of a command line, as all parsers see it: how the {@link Options} read each
 * {@link Token} of it, what they still require, and which default values apply.
 */
final class ParseRun
{
    /** The options that may be given. */
    private final Options options;

    /** The required options and groups not given so far, as in {@link Options#getRequiredOptions()}. */
    private final List<?> missing;

    /**
     * Creates the view of a parse whose state the parser keeps in fields its subclasses can reach.
     *
     * @param declared the options that may be given
     * @param required the parser's list of the required options and groups not given so far
     */
    ParseRun(final Options declared, final List<?> required)
    {
        options = declared;
        missing = required;
    }

    /**
     * Forgets which option of each group an earlier parse selected.
     *
     * @throws ParseException never, unless a subclass of OptionGroup does
     */
    void clearSelections() throws ParseException
    {
        for (final OptionGroup group : options.getOptionGroups())
        {
            group.setSelected(null);
        }
    }

    /**
     * Records that an option was given: it is not missing any more, nor is its group, whose
     * selected option it becomes.
     *
     * @param option the option
     * @throws ParseException if another option of its group was given before
     */
    void record(final Option option) throws ParseException
    {
        if (option.isRequired())
        {
            missing.remove(option.getKey());
        }

        final OptionGroup group = options.getOptionGroup(option);
        if (group != null)
        {
            if (group.isRequired())
            {
                missing.remove(group);
            }
            group.setSelected(option);
        }
    }

    /**
     * Checks that nothing required is missing.
     *
     * @throws MissingOptionException if something is
     */
    void checkComplete() throws MissingOptionException
    {
        if (!missing.isEmpty())
        {
            throw new MissingOptionException(missing);
        }
    }

    /**
     * Passes on the options that the properties turn on: those not given, of a group with none
     * given, whose property is a value for them, or for an option without values says yes.
     *
     * @param defaults the values by option name
     * @param given the options given so far
     * @param target takes each such option before the next one is looked at
     * @throws ParseException if a property names no option, or the target throws it
     */
    void applyDefaults(final Properties defaults, final CommandLine given, final DefaultTarget target)
            throws ParseException
    {
        for (final Enumeration<?> names = defaults.propertyNames(); names.hasMoreElements();)
        {
            final String name = names.nextElement().toString();
            final Option option = options.getOption(name);
            if (option == null)
            {
                throw new UnrecognizedOptionException("Default option wasn't defined", name);
            }

            final String value = defaults.getProperty(name);
            if (!given.hasOption(name) && !isGroupSelected(option) && (option.hasArg() || isYes(value)))
            {
                target.accept(option, value);
            }
        }
    }

    /**
     * Returns whether an option of the same group was given.
     *
     * @param option the option
     * @return true if it is in a group and one was
     */
    private boolean isGroupSelected(final Option option)
    {
        final OptionGroup group = options.getOptionGroup(option);
        return group != null && group.getSelected() != null;
    }

    /**
     * Returns whether a default value turns on an option that takes no values.
     *
     * @param value the value, or null
     * @return true if it is "yes", "true" or "1"
     */
    private static boolean isYes(final String value)
    {
        return String.valueOf(value).matches("(?iu)yes|true|1");
    }

    /** Takes the options that have a default value. */
    @FunctionalInterface
    interface DefaultTarget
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

    /**
     * One token of the command line, read against the options there are. Reading it changes nothing.
     */
    static final class Token
    {
        /** The length of a hyphen and a short option's name. */
        static final int SHORT_OPTION_LENGTH = 2;

        /** Two hyphens: they start a long name, and alone they end the options. */
        static final String DOUBLE_HYPHEN = "--";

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
         * Returns this token as it was given.
         *
         * @return its text
         */
        String getText()
        {
            return text;
        }

        /**
         * Returns the part of this token after an equals sign.
         *
         * @return a List of the one value, empty if there is no such sign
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
            if (text.startsWith(DOUBLE_HYPHEN))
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
            return isHyphenated() && !text.startsWith(DOUBLE_HYPHEN) && text.length() > SHORT_OPTION_LENGTH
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
            return uniqueMatch(text.startsWith(DOUBLE_HYPHEN) ? name : text);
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
            // asks getArgs, which a subclass may override; Option.hasArgs reads the field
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
                        || !text.startsWith(DOUBLE_HYPHEN) && longNameAtStart() != null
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
         * @param given the copy of the option for this command line
         */
        void addValuesTo(final Option given)
        {
            for (final String value : values)
            {
                given.addValueForProcessing(value);
            }
        }

        /**
         * Returns whether the tokens to come may be values of the option.
         *
         * @return true if it takes values and none is part of the token
         */
        boolean isValueExpected()
        {
            return option.hasArg() && values.isEmpty();
        }
    }
}
