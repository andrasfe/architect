package org.apache.commons.cli;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;

import org.junit.Test;

public class MaxOccurrencesTest {

    /** The option f/file with one argument, which may be given once. */
    private static Options fileOnce() {
        return new Options().addOption(Option.builder("f").longOpt("file").hasArg().maxOccurrences(1).build());
    }

    /** The option v without argument, which may be given twice. */
    private static Options verboseTwice() {
        return new Options().addOption(Option.builder("v").maxOccurrences(2).build());
    }

    private static TooManyOccurrencesException assertTooMany(CommandLineParser parser, Options options,
            boolean stopAtNonOption, String... args) throws ParseException {
        try {
            parser.parse(options, args, stopAtNonOption);
        } catch (TooManyOccurrencesException e) {
            return e;
        }
        fail("accepted: " + Arrays.toString(args));
        return null;
    }

    @Test
    public void shortAndLongName() throws Exception {
        TooManyOccurrencesException e =
                assertTooMany(new DefaultParser(), fileOnce(), false, "-f", "a", "--file", "b");

        assertNotNull(e.getOption());
        assertEquals("f", e.getOption().getOpt());
    }

    @Test
    public void concatenatedShortNames() throws Exception {
        new DefaultParser().parse(verboseTwice(), new String[] {"-vv"});

        assertTooMany(new DefaultParser(), verboseTwice(), false, "-vvv");
    }

    @Test
    public void partialLongName() throws Exception {
        assertTooMany(new DefaultParser(), fileOnce(), false, "--fil", "a", "--file", "b");
    }

    @Test
    @SuppressWarnings("deprecation")
    public void legacyParser() throws Exception {
        assertTooMany(new GnuParser(), fileOnce(), false, "-f", "a", "--file", "b");
    }

    @Test
    public void stopAtNonOption() throws Exception {
        assertTooMany(new DefaultParser(), fileOnce(), true, "-f", "a", "-f", "b");
    }

    @Test
    public void severalValuesOneUse() throws Exception {
        Options options = new Options().addOption(Option.builder("f").hasArgs().maxOccurrences(1).build());

        CommandLine line = new DefaultParser().parse(options, new String[] {"-f", "a", "b", "c"});

        String[] values = line.getOptionValues("f");
        assertNotNull(values);
        String[] sorted = values.clone();
        Arrays.sort(sorted);
        assertArrayEquals(new String[] {"a", "b", "c"}, sorted);
    }

    @Test
    public void afterDoubleDash() throws Exception {
        CommandLine line = new DefaultParser().parse(fileOnce(), new String[] {"-f", "a", "--", "-f"});

        assertTrue(Arrays.asList(line.getArgs()).contains("-f"));
    }

    @Test
    public void secondParse() throws Exception {
        Options options = fileOnce();
        DefaultParser parser = new DefaultParser();

        parser.parse(options, new String[] {"-f", "a"});
        parser.parse(options, new String[] {"-f", "a"});
    }
}
