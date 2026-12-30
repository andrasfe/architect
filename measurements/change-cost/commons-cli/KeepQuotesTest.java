package org.apache.commons.cli;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.junit.Test;

public class KeepQuotesTest {
    private static String value(Boolean strip, String... args) throws ParseException {
        Options o = new Options().addOption("o", "output", true, "o").addOption("a", false, "a");
        return DefaultParser.builder().setStripLeadingAndTrailingQuotes(strip).build().parse(o, args).getOptionValue("o");
    }
    private static final String[][] WAYS = {{"-o", "\"x y\""}, {"--output", "\"x y\""}, {"--output=\"x y\""}};
    // a short option and its value, or several options, in one word: the later release removes nothing there, so only what the task and it agree on is asked for
    private static final String[][] JOINED = {{"-o=\"x y\""}, {"-ao\"x y\""}, {"-o\"x y\""}};
    @Test public void neverRemoved() throws Exception { for (String[] w : WAYS) assertEquals(Arrays.toString(w), "\"x y\"", value(false, w)); for (String[] w : JOINED) assertEquals("\"x y\"", value(false, w)); }
    @Test public void alwaysRemoved() throws Exception { for (String[] w : WAYS) assertEquals(Arrays.toString(w), "x y", value(true, w)); }
    @Test public void asBeforeWhenNotSet() throws Exception {
        Options o = new Options().addOption("o", "output", true, "o").addOption("a", false, "a");
        for (String[][] ways : new String[][][] {WAYS, JOINED}) for (String[] w : ways) {
            String now = new DefaultParser().parse(o, w).getOptionValue("o");
            assertEquals(now, value(null, w)); assertEquals(now, DefaultParser.builder().build().parse(o, w).getOptionValue("o"));
        }
        assertEquals("x y", value(null, "-o", "\"x y\"")); assertEquals("\"x y\"", value(null, "-o=\"x y\""));
    }
    @Test public void onlyAPair() throws Exception { assertEquals("\"x", value(true, "-o=\"x")); }
}
