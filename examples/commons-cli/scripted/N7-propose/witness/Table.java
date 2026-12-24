package org.apache.commons.cli;

/**
 * The left column of the options table for one option: "-o,--long <arg>", or "   --long <arg>"
 * for an option without a short name. Before, a block inside HelpFormatter.renderOptions.
 */
final class Table {
    private Table() {
    }

    static String prefix(final Option o, final String optPrefix, final String longOptPrefix, final String longSeparator,
            final String argName) {
        final StringBuilder b = new StringBuilder();
        if (o.getOpt() == null) {
            b.append("   ").append(longOptPrefix).append(o.getLongOpt());
        } else {
            b.append(optPrefix).append(o.getOpt());
            if (o.hasLongOpt()) {
                b.append(',').append(longOptPrefix).append(o.getLongOpt());
            }
        }
        if (o.hasArg()) {
            final String name = o.getArgName();
            if (name != null && name.length() == 0) {
                b.append(' ');
            } else {
                b.append(o.hasLongOpt() ? longSeparator : " ");
                b.append('<').append(name != null ? name : argName).append('>');
            }
        }
        return b.toString();
    }
}
