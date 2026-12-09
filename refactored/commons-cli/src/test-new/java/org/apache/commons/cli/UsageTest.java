package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;

import java.util.Comparator;

import org.junit.Test;

/** The usage-line part of the help formatter. */
public class UsageTest {
    private static final Comparator<Option> BY_KEY = new Comparator<Option>() {
        @Override
        public int compare(final Option a, final Option b) {
            return a.getKey().compareTo(b.getKey());
        }
    };

    @Test
    public void optionsInOrderWithArgumentNamesAndNoTrailingBlank() {
        final Options options = new Options()
                .addOption("b", false, "")
                .addOption(Option.builder("a").hasArg().argName("file").required().build())
                .addOption(Option.builder().longOpt("long").hasArg().build())
                .addOption(Option.builder("c").hasArg().argName("").build());
        assertEquals("-a <file> [-b] [-c] [--long=<arg>]", Usage.items(options, BY_KEY, "arg", "="));
        assertEquals("[-b] -a <file> [--long=<arg>] [-c]", Usage.items(options, null, "arg", "="));
    }

    @Test
    public void aGroupAppearsOnceWhereItsFirstOptionComesUp() {
        final OptionGroup group = new OptionGroup()
                .addOption(new Option("y", "y"))
                .addOption(new Option("x", "x"));
        final Options options = new Options().addOption("a", false, "").addOptionGroup(group).addOption("z", false, "");
        assertEquals("[-a] [-x | -y]  [-z]", Usage.items(options, BY_KEY, "arg", " "));
    }

    @Test
    public void aRequiredGroupHasNoBrackets() {
        final OptionGroup group = new OptionGroup().addOption(new Option("y", "y")).addOption(new Option("x", "x"));
        group.setRequired(true);
        assertEquals("-x | -y", Usage.group(group, BY_KEY, "arg", " "));
        group.setRequired(false);
        assertEquals("[-x | -y]", Usage.group(group, BY_KEY, "arg", " "));
    }
}
