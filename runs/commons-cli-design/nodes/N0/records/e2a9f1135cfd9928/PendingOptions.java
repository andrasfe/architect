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

import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

/**
 * The options that a command line has not given so far: which of them are required, and which have
 * a default value. The list of the required ones is the parser's own, which keeps it where its
 * subclasses can reach it; this class only changes it.
 */
final class PendingOptions
{
    /** The options that may be given. */
    private final Options options;

    /** The required options and groups not given so far, as in {@link Options#getRequiredOptions()}. */
    private final List<?> missing;

    /**
     * Creates a view of the options a parser has not found so far.
     *
     * @param declared the options that may be given
     * @param required the parser's list of the required options and groups not given so far
     */
    PendingOptions(final Options declared, final List<?> required)
    {
        options = declared;
        missing = required;
    }

    /**
     * Copies an option for the command line that gives it, and records that it was given.
     *
     * @param declared the option as the Options declare it
     * @return the copy, which takes the values given to it
     * @throws ParseException if another option of its group was given before
     */
    Option take(final Option declared) throws ParseException
    {
        final Option option = (Option) declared.clone();
        record(option);
        return option;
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
        return Arrays.asList("YES", "TRUE", "1").contains(Objects.toString(value, "").toUpperCase(Locale.ENGLISH));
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
