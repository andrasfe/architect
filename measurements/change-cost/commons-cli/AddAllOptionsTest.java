package org.apache.commons.cli;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.junit.Test;

public class AddAllOptionsTest {
    private static Options shared() {
        OptionGroup g = new OptionGroup().addOption(new Option("x", "x")).addOption(new Option("y", "y"));
        g.setRequired(true);
        return new Options().addOption("a", "all", true, "a").addRequiredOption("r", null, false, "r").addOptionGroup(g);
    }
    @Test public void everythingIsThere() throws Exception {
        Options o = new Options().addOption("b", "b");
        assertSame(o, o.addOptions(shared()));
        CommandLine c = new DefaultParser().parse(o, new String[] {"-b", "--all", "1", "-r", "-x"});
        assertEquals("1", c.getOptionValue("a")); assertTrue(c.hasOption("x")); assertTrue(c.hasOption("b"));
        assertNotNull(o.getOptionGroup(o.getOption("y")));
    }
    @Test public void aGroupStaysAGroup() throws Exception {
        try { new DefaultParser().parse(new Options().addOptions(shared()), new String[] {"-r", "-x", "-y"}); fail(); } catch (AlreadySelectedException e) { }
        try { new DefaultParser().parse(new Options().addOptions(shared()), new String[] {"-r"}); fail(); } catch (MissingOptionException e) { }
        try { new DefaultParser().parse(new Options().addOptions(shared()), new String[] {"-x"}); fail(); } catch (MissingOptionException e) { }
    }
    @Test public void twiceIsRefused() {
        try { new Options().addOption("a", "mine").addOptions(shared()); fail(); } catch (IllegalArgumentException e) { }
    }
}
