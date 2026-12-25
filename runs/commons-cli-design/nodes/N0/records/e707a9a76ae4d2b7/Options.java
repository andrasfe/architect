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
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Predicate;

/**
 * Main entry-point into the library.
 * <p>
 * Options represents a collection of {@link Option} objects, which
 * describe the possible options for a command-line.
 * <p>
 * It may flexibly parse long and short options, with or without
 * values.  Additionally, it may parse only a portion of a commandline,
 * allowing for flexible multi-stage parsing.
 *
 * @see org.apache.commons.cli.CommandLine
 *
 * @version $Id: Options.java 1754332 2016-07-27 18:47:57Z britter $
 */
public class Options implements Serializable
{
    /** The serial version UID. */
    private static final long serialVersionUID = 1L;

    /** a map of the options with the character key */
    private final Map<String, Option> shortOpts = new LinkedHashMap<String, Option>();

    /** a map of the options with the long key */
    private final Map<String, Option> longOpts = new LinkedHashMap<String, Option>();

    /** The required options and groups in order: the key of an option, or an OptionGroup. */
    private final List<Object> requiredOpts = new ArrayList<Object>();

    /** a map of the option groups */
    private final Map<String, OptionGroup> optionGroups = new LinkedHashMap<String, OptionGroup>();

    /**
     * Add the specified option group.
     *
     * @param group the OptionGroup that is to be added
     * @return the resulting Options instance
     */
    public Options addOptionGroup(final OptionGroup group)
    {
        if (group.isRequired())
        {
            requiredOpts.add(group);
        }

        for (final Option option : group.getOptions())
        {
            // an Option cannot be required if it is in an
            // OptionGroup, either the group is required or
            // nothing is required
            option.setRequired(false);
            addOption(option);

            optionGroups.put(option.getKey(), group);
        }

        return this;
    }

    /**
     * Add an option that only contains a short name.
     *
     * <p>
     * The option does not take an argument.
     * </p>
     *
     * @param opt Short single-character name of the option.
     * @param description Self-documenting description
     * @return the resulting Options instance
     * @since 1.3
     */
    public Options addOption(final String opt, final String description)
    {
        addOption(opt, null, false, description);
        return this;
    }

    /**
     * Add an option that only contains a short-name.
     *
     * <p>
     * It may be specified as requiring an argument.
     * </p>
     *
     * @param opt Short single-character name of the option.
     * @param hasArg flag signally if an argument is required after this option
     * @param description Self-documenting description
     * @return the resulting Options instance
     */
    public Options addOption(final String opt, final boolean hasArg, final String description)
    {
        addOption(opt, null, hasArg, description);
        return this;
    }

    /**
     * Add an option that contains a short-name and a long-name.
     *
     * <p>
     * It may be specified as requiring an argument.
     * </p>
     *
     * @param opt Short single-character name of the option.
     * @param longOpt Long multi-character name of the option.
     * @param hasArg flag signally if an argument is required after this option
     * @param description Self-documenting description
     * @return the resulting Options instance
     */
    public Options addOption(final String opt, final String longOpt, final boolean hasArg, final String description)
    {
        addOption(new Option(opt, longOpt, hasArg, description));
        return this;
    }

    /**
     * Add an option that contains a short-name and a long-name.
     *
     * <p>
     * The added option is set as required. It may be specified as requiring an argument. This method is a shortcut for:
     * </p>
     *
     * <pre>
     * <code>
     * Options option = new Option(opt, longOpt, hasArg, description);
     * option.setRequired(true);
     * options.add(option);
     * </code>
     * </pre>
     *
     * @param opt Short single-character name of the option.
     * @param longOpt Long multi-character name of the option.
     * @param hasArg flag signally if an argument is required after this option
     * @param description Self-documenting description
     * @return the resulting Options instance
     * @since 1.4
     */
    public Options addRequiredOption(final String opt, final String longOpt, final boolean hasArg, final String description)
    {
        final Option option = new Option(opt, longOpt, hasArg, description);
        option.setRequired(true);
        addOption(option);
        return this;
    }

    /**
     * Adds an option instance
     *
     * @param opt the option that is to be added
     * @return the resulting Options instance
     */
    public Options addOption(final Option opt)
    {
        final String key = opt.getKey();
        if (opt.hasLongOpt())
        {
            longOpts.put(opt.getLongOpt(), opt);
        }
        if (opt.isRequired())
        {
            // a required key appears once, at the end: re-adding moves it there
            requiredOpts.remove(key);
            requiredOpts.add(key);
        }
        shortOpts.put(key, opt);
        return this;
    }

    /**
     * Retrieve a read-only list of options in this set
     *
     * @return read-only Collection of {@link Option} objects in this descriptor
     */
    public Collection<Option> getOptions()
    {
        return Collections.unmodifiableCollection(helpOptions());
    }

    /**
     * Returns the Options for use by the HelpFormatter.
     *
     * @return the List of Options
     */
    List<Option> helpOptions()
    {
        return new ArrayList<Option>(shortOpts.values());
    }

    /**
     * Returns the required options.
     *
     * @return read-only List of required options
     */
    public List getRequiredOptions()
    {
        return Collections.unmodifiableList(requiredOpts);
    }

    /**
     * Retrieve the {@link Option} matching the long or short name specified.
     *
     * <p>
     * The leading hyphens in the name are ignored (up to 2).
     * </p>
     *
     * @param opt short or long name of the {@link Option}
     * @return the option represented by opt
     */
    public Option getOption(final String opt)
    {
        final String key = Util.stripLeadingHyphens(opt);
        return shortOpts.containsKey(key) ? shortOpts.get(key) : longOpts.get(key);
    }

    /**
     * Returns the options with a long name starting with the name specified.
     *
     * @param opt the partial name of the option
     * @return the options matching the partial name specified, or an empty list if none matches
     * @since 1.3
     */
    public List<String> getMatchingOptions(final String opt)
    {
        final String name = Util.stripLeadingHyphens(opt);
        // a long name given in full selects itself only
        if (longOpts.containsKey(name))
        {
            return Collections.singletonList(name);
        }
        final List<String> matching = new ArrayList<String>();
        for (final String longOpt : longOpts.keySet())
        {
            if (longOpt.startsWith(name))
            {
                matching.add(longOpt);
            }
        }
        return matching;
    }

    /**
     * Returns whether the named {@link Option} is a member of this {@link Options}.
     *
     * @param opt short or long name of the {@link Option}
     * @return true if the named {@link Option} is a member of this {@link Options}
     */
    public boolean hasOption(final String opt)
    {
        final String key = Util.stripLeadingHyphens(opt);
        return shortOpts.containsKey(key) || longOpts.containsKey(key);
    }

    /**
     * Returns whether the named {@link Option} is a member of this {@link Options}.
     *
     * @param opt long name of the {@link Option}
     * @return true if the named {@link Option} is a member of this {@link Options}
     * @since 1.3
     */
    public boolean hasLongOption(final String opt)
    {
        return longOpts.containsKey(Util.stripLeadingHyphens(opt));
    }

    /**
     * Returns whether the named {@link Option} is a member of this {@link Options}.
     *
     * @param opt short name of the {@link Option}
     * @return true if the named {@link Option} is a member of this {@link Options}
     * @since 1.3
     */
    public boolean hasShortOption(final String opt)
    {
        return shortOpts.containsKey(Util.stripLeadingHyphens(opt));
    }

    /**
     * Returns the OptionGroup the <code>opt</code> belongs to.
     *
     * @param opt the option whose OptionGroup is being queried.
     * @return the OptionGroup if <code>opt</code> is part of an OptionGroup, otherwise return null
     */
    public OptionGroup getOptionGroup(final Option opt)
    {
        return optionGroups.get(opt.getKey());
    }

    /**
     * Returns the option a token names.
     *
     * @param token the token
     * @return the option
     * @throws UnrecognizedOptionException if there is none
     */
    Option requireOption(final String token) throws UnrecognizedOptionException
    {
        if (!hasOption(token))
        {
            throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        return getOption(token);
    }

    /**
     * Lists the option groups.
     *
     * @return each group once
     */
    Collection<OptionGroup> getOptionGroups()
    {
        return new HashSet<OptionGroup>(optionGroups.values());
    }

    /**
     * Forgets which option of each group was given, before a parse.
     *
     * @throws ParseException never, unless a subclass of OptionGroup does
     */
    void resetSelections() throws ParseException
    {
        for (final OptionGroup group : getOptionGroups())
        {
            group.setSelected(null);
        }
    }

    /**
     * Records that an option was given: it is not missing any more, nor is its group, whose
     * selected option it becomes.
     *
     * @param option the option
     * @param missing the required options and groups not given so far, as in {@link #getRequiredOptions()}
     * @throws ParseException if another option of its group was given before
     */
    void recordGiven(final Option option, final List<?> missing) throws ParseException
    {
        if (option.isRequired())
        {
            missing.remove(option.getKey());
        }

        final OptionGroup group = getOptionGroup(option);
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
     * Passes on the options that default properties turn on: those not given, of a group with none
     * given, whose property is a value for them, or for an option without values says yes.
     *
     * @param defaults the values by option name
     * @param given tells whether the option of a name was given
     * @param target takes each such option before the next one is looked at
     * @throws ParseException if a property names no option, or the target throws it
     */
    void applyDefaults(final Properties defaults, final Predicate<String> given, final DefaultTarget target)
            throws ParseException
    {
        for (final Enumeration<?> names = defaults.propertyNames(); names.hasMoreElements();)
        {
            final String name = names.nextElement().toString();
            final Option option = getOption(name);
            if (option == null)
            {
                throw new UnrecognizedOptionException("Default option wasn't defined", name);
            }

            final String value = defaults.getProperty(name);
            if (!given.test(name) && !isGroupSelected(option) && (option.hasArg() || isYes(value)))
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
        final OptionGroup group = getOptionGroup(option);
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
        return "yes".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value) || "1".equals(value);
    }

    /**
     * Dump state, suitable for debugging.
     *
     * @return Stringified form of this object
     */
    @Override
    public String toString()
    {
        return "[ Options: [ short " + shortOpts + " ] [ long " + longOpts + " ]";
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
}
