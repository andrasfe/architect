package org.apache.commons.cli;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.junit.Test;

public class PartialMatchingTest {
    private static Options options() {
        return new Options().addOption(null, "version", false, "v").addOption(null, "verbose", false, "v").addOption("o", "output", true, "o");
    }
    private static void unknown(String... args) throws ParseException {
        try { new DefaultParser(false).parse(options(), args); fail(Arrays.toString(args)); }
        catch (UnrecognizedOptionException e) { assertEquals(args[0], e.getOption()); }
    }
    @Test public void aBeginningIsUnknownWhenOff() throws Exception { unknown("--ver"); unknown("--verb"); unknown("--out=f"); unknown("--outp", "f"); }
    @Test public void fullNamesStillWork() throws Exception {
        CommandLine c = new DefaultParser(false).parse(options(), new String[] {"--version", "--output=f", "-o", "g", "rest"});
        assertTrue(c.hasOption("version")); assertFalse(c.hasOption("verbose"));
        assertArrayEquals(new String[] {"f", "g"}, c.getOptionValues("output")); assertEquals(Arrays.asList("rest"), c.getArgList());
    }
    @Test public void shortenedStopsAtNonOption() throws Exception {
        CommandLine c = new DefaultParser(false).parse(options(), new String[] {"--out", "f"}, true);
        assertFalse(c.hasOption("output")); assertEquals(Arrays.asList("--out", "f"), c.getArgList());
    }
    @Test public void onAsBefore() throws Exception {
        for (DefaultParser p : new DefaultParser[] {new DefaultParser(), new DefaultParser(true)}) {
            assertEquals("f", p.parse(options(), new String[] {"--out=f"}).getOptionValue("output"));
            assertTrue(p.parse(options(), new String[] {"--verb"}).hasOption("verbose"));
            try { p.parse(options(), new String[] {"--ver"}); fail(); } catch (AmbiguousOptionException e) { assertEquals("--ver", e.getOption()); }
        }
    }
}
