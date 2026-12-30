package org.apache.commons.cli;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.junit.Test;

public class BlankHeaderTest {
    private static List<String> help(String header, String footer) {
        StringWriter s = new StringWriter();
        PrintWriter w = new PrintWriter(s);
        new HelpFormatter().printHelp(w, 80, "app", header, new Options().addOption("a", "first"), 1, 3, footer);
        w.flush();
        List<String> l = new ArrayList<>();
        for (String x : s.toString().split("\r?\n", -1)) l.add(x.trim());
        l.remove(l.size() - 1);
        return l;
    }
    @Test public void blankOnesArePrinted() {
        assertEquals(Arrays.asList("usage: app", "", "-a   first"), help(" ", null)); assertEquals(Arrays.asList("usage: app", "-a   first", ""), help(null, " "));
    }
    @Test public void emptyOnesAreNot() { for (String x : new String[] {null, ""}) assertEquals(Arrays.asList("usage: app", "-a   first"), help(x, x)); }
    @Test public void textAsBefore() { assertEquals(Arrays.asList("usage: app", "h", "-a   first", "f"), help("h", "f")); }
}
