package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

public class OptionAliasesTest {

    /** One option with an argument, the long name color and the alias colour. */
    private static Options options() {
        Option color = Option.builder().longOpt("color").aliases("colour").hasArg().build();
        return new Options().addOption(color);
    }

    private static CommandLine parse(String... args) throws ParseException {
        return new DefaultParser().parse(options(), args);
    }

    @Test
    public void separateValue() throws Exception {
        assertEquals("red", parse("--colour", "red").getOptionValue("color"));
    }

    @Test
    public void valueAfterEquals() throws Exception {
        assertEquals("red", parse("--colour=red").getOptionValue("color"));
    }

    @Test
    public void partialAlias() throws Exception {
        assertEquals("red", parse("--colou", "red").getOptionValue("color"));
    }

    @Test
    public void partialNameOfBoth() throws Exception {
        assertTrue(parse("--colo", "red").hasOption("color"));
    }

    @Test
    public void matchingOptions() {
        assertEquals(Collections.singletonList("color"), options().getMatchingOptions("colou"));
    }

    @Test
    public void commandLineQuery() throws Exception {
        CommandLine line = parse("--color", "red");

        assertTrue(line.hasOption("colour"));
        assertEquals("red", line.getOptionValue("colour"));
    }

    @Test
    public void optionsLookup() {
        Options options = options();

        assertTrue(options.hasLongOption("colour"));
        Option found = options.getOption("colour");
        assertNotNull(found);
        assertEquals("color", found.getLongOpt());
    }

    @Test
    @SuppressWarnings("deprecation")
    public void legacyParser() throws Exception {
        CommandLine line = new GnuParser().parse(options(), new String[] {"--colour", "red"});

        assertEquals("red", line.getOptionValue("color"));
    }
}
