package org.apache.commons.cli;

import static org.junit.Assert.*;

import java.io.*;
import java.util.*;
import org.junit.Test;

public class AllPropertiesTest {
    private static Properties props(String... args) throws Exception {
        Options o = new Options().addOption(Option.builder("D").longOpt("define").hasArgs().valueSeparator().build());
        return new DefaultParser().parse(o, args).getOptionProperties("D");
    }
    private static Map<String, String> map(String... kv) { Map<String, String> m = new HashMap<>(); for (int i = 0; i < kv.length; i += 2) m.put(kv[i], kv[i + 1]); return m; }
    @Test public void allPairs() throws Exception { assertEquals(map("a", "1", "b", "2", "c", "3"), props("-D", "a=1", "b=2", "c=3")); }
    @Test public void aLastKeyAlone() throws Exception { assertEquals(map("a", "1", "b", "true"), props("-D", "a=1", "b")); }
    @Test public void overSeveralUses() throws Exception { assertEquals(map("a", "1", "b", "2", "c", "3"), props("-D", "a=1", "b=2", "--define", "c=3")); }
    @Test public void oneAsBefore() throws Exception { assertEquals(map("a", "1"), props("-Da=1")); assertEquals(map("a", "true"), props("-D", "a")); }
}
