package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** The left column of the options table. */
public class TableTest {
    @Test
    public void shortAndLongNames() {
        assertEquals("-a,--all", Table.prefix(new Option("a", "all", false, ""), "-", "--", " ", "arg"));
        assertEquals("-a", Table.prefix(new Option("a", false, ""), "-", "--", " ", "arg"));
        assertEquals("   --all", Table.prefix(Option.builder().longOpt("all").build(), "-", "--", " ", "arg"));
    }

    @Test
    public void argumentNames() {
        assertEquals("-f,--file=<path>",
                Table.prefix(Option.builder("f").longOpt("file").hasArg().argName("path").build(), "-", "--", "=", "arg"));
        assertEquals("-f <arg>", Table.prefix(Option.builder("f").hasArg().build(), "-", "--", "=", "arg"));
        assertEquals("-f ", Table.prefix(Option.builder("f").hasArg().argName("").build(), "-", "--", "=", "arg"));
        assertEquals("-f", Table.prefix(Option.builder("f").argName("path").build(), "-", "--", "=", "arg"));
    }
}
