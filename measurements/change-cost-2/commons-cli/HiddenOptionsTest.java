package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.Test;

public class HiddenOptionsTest {

    /** Wide enough for every line printed here, so that nothing is wrapped. */
    private static final int WIDTH = 200;

    private static Option visible(String opt) {
        return new Option(opt, "visible text");
    }

    private static Option hidden(String opt) {
        return Option.builder(opt).desc("secret text").hidden().build();
    }

    private static String printOptions(Options options) {
        StringWriter text = new StringWriter();
        PrintWriter out = new PrintWriter(text);
        new HelpFormatter().printOptions(out, WIDTH, options, 1, 3);
        out.flush();
        return text.toString();
    }

    private static String printUsage(Options options) {
        StringWriter text = new StringWriter();
        PrintWriter out = new PrintWriter(text);
        new HelpFormatter().printUsage(out, WIDTH, "app", options);
        out.flush();
        return text.toString();
    }

    private static void assertNotInMessage(String secret, Exception e) {
        assertFalse("message: " + e.getMessage(), String.valueOf(e.getMessage()).contains(secret));
    }

    @Test
    public void optionsTable() {
        String expected = printOptions(new Options().addOption(visible("m")));

        // sorted before and after the visible option
        for (String name : new String[] {"a", "z"}) {
            Options options = new Options().addOption(visible("m")).addOption(hidden(name));
            assertEquals(expected, printOptions(options));
        }
    }

    @Test
    public void descriptionColumn() {
        Options visibleOnly = new Options();
        visibleOnly.addOption("v", "verbose", false, "visible text");
        Options withHidden = new Options();
        withHidden.addOption("v", "verbose", false, "visible text");
        withHidden.addOption(Option.builder("x").longOpt("a-very-much-longer-long-name")
                .desc("secret").hidden().build());

        assertEquals(columnOf("visible text", printOptions(visibleOnly)),
                columnOf("visible text", printOptions(withHidden)));
    }

    private static int columnOf(String description, String output) {
        for (String line : output.split("\\r?\\n")) {
            if (line.contains(description)) {
                return line.indexOf(description);
            }
        }
        throw new AssertionError("no description in: " + output);
    }

    @Test
    public void usageLine() {
        String expected = printUsage(new Options().addOption(visible("m")));

        for (String name : new String[] {"a", "z"}) {
            Options options = new Options().addOption(visible("m")).addOption(hidden(name));
            assertEquals(expected, printUsage(options));
        }
    }

    @Test
    public void usageOfMixedGroup() {
        OptionGroup visibleOnly = new OptionGroup().addOption(visible("k")).addOption(visible("p"));
        String expected = printUsage(new Options().addOptionGroup(visibleOnly));

        // sorted before, between and after the visible options
        for (String name : new String[] {"a", "m", "z"}) {
            OptionGroup mixed = new OptionGroup();
            mixed.addOption(visible("k")).addOption(visible("p")).addOption(hidden(name));
            assertEquals(expected, printUsage(new Options().addOptionGroup(mixed)));
        }
    }

    @Test
    public void usageOfHiddenGroup() {
        String expected = printUsage(new Options().addOption(visible("m")));

        for (String[] names : new String[][] {{"a", "b"}, {"y", "z"}}) {
            OptionGroup group = new OptionGroup().addOption(hidden(names[0])).addOption(hidden(names[1]));
            Options options = new Options().addOption(visible("m")).addOptionGroup(group);
            assertEquals(expected, printUsage(options));
        }
    }

    @Test
    public void missingRequiredOption() throws Exception {
        Options options = new Options();
        options.addOption(Option.builder().longOpt("backdoor").required().hidden().build());
        try {
            new DefaultParser().parse(options, new String[0]);
        } catch (MissingOptionException e) {
            assertTrue("missing: " + e.getMissingOptions(), e.getMissingOptions().contains("backdoor"));
            assertNotInMessage("backdoor", e);
            return;
        }
        fail("no MissingOptionException");
    }

    @Test
    public void missingRequiredGroup() throws Exception {
        OptionGroup group = new OptionGroup();
        group.addOption(visible("v"));
        group.addOption(Option.builder().longOpt("backdoor").desc("opens the cellar").hidden().build());
        group.setRequired(true);
        try {
            new DefaultParser().parse(new Options().addOptionGroup(group), new String[0]);
        } catch (MissingOptionException e) {
            assertNotInMessage("backdoor", e);
            assertNotInMessage("opens the cellar", e);
            return;
        }
        fail("no MissingOptionException");
    }

    @Test
    public void ambiguousPartialName() throws Exception {
        Options options = new Options();
        options.addOption(Option.builder().longOpt("verbose").build());
        options.addOption(Option.builder().longOpt("verify").hidden().build());
        try {
            new DefaultParser().parse(options, new String[] {"--ver"});
        } catch (AmbiguousOptionException e) {
            assertTrue("matching: " + e.getMatchingOptions(), e.getMatchingOptions().contains("verify"));
            assertNotInMessage("verify", e);
            return;
        }
        fail("no AmbiguousOptionException");
    }
}
