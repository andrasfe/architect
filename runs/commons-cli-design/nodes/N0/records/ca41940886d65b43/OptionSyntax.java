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

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * How {@link HelpFormatter} writes one option: its names, and the name of its argument.
 */
final class OptionSyntax
{
    /** Goes before a short name in the options table. */
    private final String optPrefix;

    /** Goes before a long name in the options table. */
    private final String longOptPrefix;

    /** Stands between a long name and its argument. */
    private final String longOptSeparator;

    /** The argument's name for options that do not name it. */
    private final String defaultArgName;

    /**
     * Creates the syntax of a formatter's settings.
     *
     * @param shortPrefix goes before a short name in the options table
     * @param longPrefix goes before a long name in the options table
     * @param separator stands between a long name and its argument
     * @param argName the argument's name for options that do not name it
     */
    OptionSyntax(final String shortPrefix, final String longPrefix, final String separator, final String argName)
    {
        optPrefix = shortPrefix;
        longOptPrefix = longPrefix;
        longOptSeparator = separator;
        defaultArgName = argName;
    }

    /**
     * Writes the usage clause of an option, e.g. <code>[-f &lt;file&gt;]</code>.
     *
     * @param option the option
     * @return its name and argument, in square brackets unless it is required
     */
    String usageClause(final Option option)
    {
        return usageClause(Collections.singletonList(option), option.isRequired());
    }

    /**
     * Writes the usage clause of options that exclude each other, e.g. <code>[-a | -b]</code>.
     *
     * @param options the options, in the order to show them
     * @param required whether one of them must be given
     * @return the options, in square brackets unless one is required
     */
    String usageClause(final List<Option> options, final boolean required)
    {
        final String text = options.stream().map(this::inUsage).collect(Collectors.joining(" | "));
        return required ? text : '[' + text + ']';
    }

    /**
     * Writes what the options table says about an option.
     *
     * @param option the option
     * @return its description, empty if it has none
     */
    String description(final Option option)
    {
        final String text = option.getDescription();
        return text == null ? "" : text;
    }

    /**
     * Writes an option for the usage line, e.g. <code>-f &lt;file&gt;</code>. The usage line shows
     * the hyphens a parser reads, whatever the prefixes of the options table.
     *
     * @param option the option
     * @return its short name, or else its long name, and its argument
     */
    private String inUsage(final Option option)
    {
        if (option.getOpt() == null)
        {
            return "--" + option.getLongOpt() + argument(option, longOptSeparator, "");
        }
        return "-" + option.getOpt() + argument(option, " ", "");
    }

    /**
     * Writes an option for the options table, e.g. <code>-f,--file &lt;file&gt;</code>.
     *
     * @param option the option
     * @return both its names, the long one aligned with those of other options, and its argument
     */
    String inTable(final Option option)
    {
        final StringBuilder text = new StringBuilder();
        if (option.getOpt() == null)
        {
            text.append("   ").append(longOptPrefix).append(option.getLongOpt());
        }
        else
        {
            text.append(optPrefix).append(option.getOpt());
            if (option.hasLongOpt())
            {
                text.append(',').append(longOptPrefix).append(option.getLongOpt());
            }
        }
        return text.append(argument(option, option.hasLongOpt() ? longOptSeparator : " ", " ")).toString();
    }

    /**
     * Writes the argument of an option.
     *
     * @param option the option
     * @param separator stands before the argument's name
     * @param unnamed what to write when the argument's name is set to be empty
     * @return the separator and the name in angle brackets, or nothing if the option takes no argument
     */
    private String argument(final Option option, final String separator, final String unnamed)
    {
        if (!option.hasArg())
        {
            return "";
        }
        final String name = option.getArgName() == null ? defaultArgName : option.getArgName();
        return "".equals(option.getArgName()) ? unnamed : separator + '<' + name + '>';
    }
}
