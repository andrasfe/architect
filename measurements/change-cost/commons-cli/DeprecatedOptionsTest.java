package org.apache.commons.cli;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.junit.Test;

public class DeprecatedOptionsTest {
    private final List<String> told = new ArrayList<>();
    private final Options options = new Options().addOption(Option.builder("o").longOpt("old").hasArg().deprecated().build())
        .addOption(Option.builder("p").deprecated().build()).addOption(Option.builder("n").hasArg().build());
    private CommandLine parse(String... args) throws Exception {
        return DefaultParser.builder().setDeprecatedHandler(x -> told.add(x.getOpt())).build().parse(options, args);
    }
    private void told(String... names) { assertEquals(new HashSet<>(Arrays.asList(names)), new HashSet<>(told)); told.clear(); }
    @Test public void theOptionKnows() { assertTrue(options.getOption("o").isDeprecated()); assertFalse(options.getOption("n").isDeprecated()); }
    @Test public void askedAndUsed() throws Exception {
        CommandLine c = parse("-o", "1", "-n", "2");
        told();
        assertTrue(c.hasOption("o")); told("o"); assertTrue(c.hasOption("old")); told("o");
        assertEquals("1", c.getOptionValue("old")); told("o"); assertEquals(1, c.getOptionValues("o").length); told("o");
    }
    @Test public void notUsedOrNotDeprecated() throws Exception {
        CommandLine c = parse("-n", "2");
        assertFalse(c.hasOption("o")); assertNull(c.getOptionValue("o")); assertFalse(c.hasOption("p")); assertTrue(c.hasOption("n")); assertEquals("2", c.getOptionValue("n")); told();
    }
    @Test public void aLineWithoutAHandler() throws Exception {
        CommandLine c = new DefaultParser().parse(options, new String[] {"-o", "1"});
        PrintStream out = System.out;
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        System.setOut(new PrintStream(b, true));
        try { c.hasOption("o"); } finally { System.setOut(out); }
        assertTrue(b.toString(), b.toString().contains("old") && b.toString().trim().indexOf('\n') < 0);
    }
}
