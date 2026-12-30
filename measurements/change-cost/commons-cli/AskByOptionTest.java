package org.apache.commons.cli;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.junit.Test;

public class AskByOptionTest {
    private final Option file = Option.builder("f").longOpt("file").hasArgs().build();
    private final Option size = Option.builder("s").hasArg().type(Number.class).build();
    private final Option prop = Option.builder("D").numberOfArgs(2).valueSeparator().build();
    private final Option longOnly = Option.builder().longOpt("long").build();
    private final Option absent = Option.builder("x").hasArg().build();
    private CommandLine parse(String... args) throws Exception {
        Options o = new Options();
        for (Option x : new Option[] {file, size, prop, longOnly, absent}) o.addOption(x);
        return new DefaultParser().parse(o, args);
    }
    @Test public void present() throws Exception {
        CommandLine c = parse("-f", "a", "b", "-s", "12", "-Dk=v", "-Dl=w", "--long");
        assertTrue(c.hasOption(file)); assertTrue(c.hasOption(longOnly));
        assertEquals("a", c.getOptionValue(file)); assertEquals("a", c.getOptionValue(file, "z"));
        assertArrayEquals(new String[] {"a", "b"}, c.getOptionValues(file));
        Object parsed = c.getParsedOptionValue(size);
        assertEquals(Long.valueOf(12), parsed);
        Properties p = c.getOptionProperties(prop);
        assertEquals(2, p.size()); assertEquals("w", p.getProperty("l"));
    }
    @Test public void absent() throws Exception {
        CommandLine c = parse("-s", "12");
        assertFalse(c.hasOption(absent)); assertNull(c.getOptionValue(absent)); assertNull(c.getOptionValues(absent));
        assertEquals("z", c.getOptionValue(absent, "z")); Object parsed = c.getParsedOptionValue(absent);
        assertNull(parsed); assertTrue(c.getOptionProperties(absent).isEmpty());
    }
    @Test public void nothing() throws Exception {
        CommandLine c = parse("-s", "12");
        Option none = null;
        assertFalse(c.hasOption(none)); assertNull(c.getOptionValue(none)); assertNull(c.getOptionValues(none)); assertEquals("z", c.getOptionValue(none, "z"));
        Object parsed = c.getParsedOptionValue(none);
        assertNull(parsed);
    }
}
