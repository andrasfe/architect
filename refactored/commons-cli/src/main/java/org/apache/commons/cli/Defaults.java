package org.apache.commons.cli;

import java.util.Properties;

/**
 * The rule both parsers follow for a default given as a property: which option it names, and
 * whether it applies. Before, Parser and DefaultParser each had a copy.
 */
final class Defaults {
    private Defaults() {
    }

    /**
     * The option the property names, when its default applies; null when the command line
     * already has it, another option of its group was chosen, or it takes no value and the
     * property's value is not yes, true or 1 (in any case).
     *
     * @throws UnrecognizedOptionException when no option has that name
     */
    static Option pick(final Options options, final CommandLine cmd, final Properties properties, final String name)
            throws UnrecognizedOptionException {
        final Option option = options.getOption(name);
        if (option == null) {
            throw new UnrecognizedOptionException("Default option wasn't defined", name);
        }
        if (cmd.hasOption(name) || Required.selected(options.getOptionGroup(option))) {
            return null;
        }
        return option.hasArg() || isTrue(properties.getProperty(name)) ? option : null;
    }

    private static boolean isTrue(final String value) {
        return "yes".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value) || "1".equalsIgnoreCase(value);
    }
}
