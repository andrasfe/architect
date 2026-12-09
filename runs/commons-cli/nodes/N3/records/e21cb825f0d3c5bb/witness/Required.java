package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.List;

/**
 * What a parse still owes the Options: the required options and groups not yet seen, and the
 * selection of each group. Before, this bookkeeping was spread over DefaultParser and Parser.
 */
final class Required {
    private Required() {
    }

    /** Clears every group's selection and returns a new list of what the Options require
     *  (keys and groups, in the Options' order). */
    static List<Object> start(final Options options) throws AlreadySelectedException {
        final List<Object> expected = new ArrayList<Object>(options.getRequiredOptions());
        for (final OptionGroup group : options.getOptionGroups()) {
            group.setSelected(null);
        }
        return expected;
    }

    /** Records that the option was seen: its key and its group (by identity) are no longer
     *  expected, and the option becomes its group's selection, which throws
     *  AlreadySelectedException when another option of the group was selected. */
    static void update(final Options options, final Option option, final List<Object> expected)
            throws AlreadySelectedException {
        if (option.isRequired()) {
            expected.remove(option.getOpt() != null ? option.getOpt() : option.getLongOpt());
        }
        final OptionGroup group = options.getOptionGroup(option);
        if (group != null) {
            if (group.isRequired()) {
                expected.remove(group);
            }
            group.setSelected(option);
        }
    }

    /** Throws MissingOptionException with the list when something is still expected. */
    static void check(final List<Object> expected) throws MissingOptionException {
        if (!expected.isEmpty()) {
            throw new MissingOptionException(expected);
        }
    }

    /** The group (possibly null, for an option in no group) has a selection. */
    static boolean selected(final OptionGroup group) {
        return group != null && group.getSelected() != null;
    }
}
