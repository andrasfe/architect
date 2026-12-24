package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Finding options and their values in the options of a command line. Before, CommandLine
 * repeated the name test in four methods.
 */
final class Lookup {
    private Lookup() {
    }

    private static boolean named(final Option o, final String name) {
        return name.equals(o.getOpt()) || name.equals(o.getLongOpt());
    }

    private static String strip(final String s) {
        if (s == null) {
            return null;
        }
        if (s.startsWith("--")) {
            return s.substring(2);
        }
        return s.startsWith("-") ? s.substring(1) : s;
    }

    /** The first option named by the name with up to two leading hyphens dropped, or null. */
    static Option find(final Option[] options, final String name) {
        final String key = strip(name);
        for (final Option o : options) {
            if (named(o, key)) {
                return o;
            }
        }
        return null;
    }

    /** The values of every option with that name, in order; null when there are none. */
    static String[] values(final Option[] options, final String name) {
        final List<String> values = new ArrayList<String>();
        for (final Option o : options) {
            if (named(o, name)) {
                values.addAll(o.getValuesList());
            }
        }
        return values.isEmpty() ? null : values.toArray(new String[values.size()]);
    }

    /** For every option with that name: its first value maps to its second, or to "true"
     *  when it has one value. */
    static Properties properties(final Option[] options, final String name) {
        final Properties props = new Properties();
        for (final Option o : options) {
            if (named(o, name)) {
                final List<String> v = o.getValuesList();
                if (v.size() >= 2) {
                    props.put(v.get(0), v.get(1));
                } else if (v.size() == 1) {
                    props.put(v.get(0), "true");
                }
            }
        }
        return props;
    }
}
