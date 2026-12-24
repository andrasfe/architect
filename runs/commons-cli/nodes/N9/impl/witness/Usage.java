package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The items of a usage line: every option of the Options in the comparator's order, an
 * option of a group as the whole group the first time one of its options comes up. Before,
 * this was spread over three methods of HelpFormatter.
 */
final class Usage {
    private Usage() {
    }

    static String items(final Options options, final Comparator<Option> order, final String argName,
            final String longSeparator) {
        final StringBuilder b = new StringBuilder();
        final List<OptionGroup> done = new ArrayList<OptionGroup>();
        final List<Option> list = sorted(options.getOptions(), order);
        for (int i = 0; i < list.size(); i++) {
            final Option option = list.get(i);
            final OptionGroup group = options.getOptionGroup(option);
            if (group == null) {
                item(b, option, option.isRequired(), argName, longSeparator);
            } else if (!done.contains(group)) {
                done.add(group);
                b.append(group(group, order, argName, longSeparator));
            }
            if (i + 1 < list.size()) {
                b.append(' ');
            }
        }
        return b.toString();
    }

    /** A group's clause: its options in the comparator's order joined by " | ", in brackets
     *  unless the group is required. */
    static String group(final OptionGroup group, final Comparator<Option> order, final String argName,
            final String longSeparator) {
        final StringBuilder b = new StringBuilder();
        if (!group.isRequired()) {
            b.append('[');
        }
        final List<Option> members = sorted(group.getOptions(), order);
        for (int j = 0; j < members.size(); j++) {
            if (j > 0) {
                b.append(" | ");
            }
            item(b, members.get(j), true, argName, longSeparator);
        }
        if (!group.isRequired()) {
            b.append(']');
        }
        return b.toString();
    }

    private static List<Option> sorted(final java.util.Collection<Option> options, final Comparator<Option> order) {
        final List<Option> list = new ArrayList<Option>(options);
        if (order != null) {
            Collections.sort(list, order);
        }
        return list;
    }

    private static void item(final StringBuilder b, final Option o, final boolean required, final String argName,
            final String longSeparator) {
        if (!required) {
            b.append('[');
        }
        if (o.getOpt() != null) {
            b.append('-').append(o.getOpt());
        } else {
            b.append("--").append(o.getLongOpt());
        }
        if (o.hasArg() && (o.getArgName() == null || o.getArgName().length() != 0)) {
            b.append(o.getOpt() == null ? longSeparator : " ");
            b.append('<').append(o.getArgName() != null ? o.getArgName() : argName).append('>');
        }
        if (!required) {
            b.append(']');
        }
    }
}
