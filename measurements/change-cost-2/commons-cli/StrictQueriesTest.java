package org.apache.commons.cli;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

public class StrictQueriesTest {

    /** Not defined by the options of any test here. */
    private static final String UNDEFINED = "ouput";

    private interface Query {
        Object ask(CommandLine line) throws ParseException;
    }

    private static CommandLine parseStrictly(Options options, String... args) throws ParseException {
        DefaultParser parser = new DefaultParser();
        parser.setStrictQueries(true);
        return parser.parse(options, args);
    }

    private static Options outputOption() {
        return new Options().addOption("o", "output", true, "where to write");
    }

    /** Asks a strictly parsed command line and returns the exception that must follow. */
    private static IllegalArgumentException assertRefused(Query query) throws ParseException {
        CommandLine line = parseStrictly(outputOption(), "--output", "file");
        Object answer;
        try {
            answer = query.ask(line);
        } catch (IllegalArgumentException e) {
            return e;
        }
        fail("no IllegalArgumentException, but the answer " + answer);
        return null;
    }

    @Test
    public void presence() throws Exception {
        IllegalArgumentException e = assertRefused(line -> line.hasOption(UNDEFINED));

        assertTrue("message: " + e.getMessage(), String.valueOf(e.getMessage()).contains(UNDEFINED));
    }

    @Test
    public void singleValue() throws Exception {
        assertRefused(line -> line.getOptionValue(UNDEFINED));
    }

    @Test
    public void valueWithCallDefault() throws Exception {
        assertRefused(line -> line.getOptionValue(UNDEFINED, "x"));
    }

    @Test
    public void allValues() throws Exception {
        assertRefused(line -> line.getOptionValues(UNDEFINED));
    }

    @Test
    public void convertedValue() throws Exception {
        assertRefused(line -> line.getParsedOptionValue(UNDEFINED));
    }

    @Test
    public void propertiesOfOption() throws Exception {
        assertRefused(line -> line.getOptionProperties(UNDEFINED));
    }

    @Test
    public void definedButNotGiven() throws Exception {
        CommandLine line = parseStrictly(outputOption());

        assertFalse(line.hasOption("o"));
        assertFalse(line.hasOption("output"));
        assertNull(line.getOptionValue("o"));
        assertNull(line.getOptionValue("output"));
    }

    @Test
    public void groupMemberNotGiven() throws Exception {
        OptionGroup group = new OptionGroup();
        group.addOption(new Option("a", "first"));
        group.addOption(new Option("b", "second"));

        CommandLine line = parseStrictly(new Options().addOptionGroup(group));

        assertFalse(line.hasOption("a"));
    }
}
