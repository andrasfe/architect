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

import java.util.Properties;

/**
 * The rule both parsers follow for a default given as a property: which option it names, and
 * whether it applies. Whether the property's value is then added is
 * {@link Option#takesDefaultValue()}'s answer.
 */
final class Defaults {
    private Defaults() {
    }

    /**
     * The option the property names, when its default applies; null when the command line
     * already has it, another option of its group was chosen, or it takes no value and the
     * property's value is not yes, true or 1 (ignoring case).
     *
     * @throws UnrecognizedOptionException when no option has that name
     */
    static Option pick(final Options options, final CommandLine cmd, final Properties properties, final String name)
            throws UnrecognizedOptionException {
        final Option option = options.getOption(name);
        if (option == null) {
            throw new UnrecognizedOptionException("Default option wasn't defined", name);
        }
        if (cmd.hasOption(name) || groupChosen(options, option)) {
            return null;
        }
        final String value = properties.getProperty(name);
        return option.hasArg() || isTrue(value) ? option : null;
    }

    /** Whether the option is part of a group in which an option was chosen. */
    private static boolean groupChosen(final Options options, final Option option) {
        final OptionGroup group = options.getOptionGroup(option);
        return group != null && group.getSelected() != null;
    }

    /** "yes", "true" or "1", in any case: the values that give a flag (an option without a value). */
    private static boolean isTrue(final String value) {
        return "yes".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value) || "1".equalsIgnoreCase(value);
    }
}
