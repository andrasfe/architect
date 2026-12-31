package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

public class FrozenOptionsTest {

    private static void assertRefused(Runnable change) {
        try {
            change.run();
        } catch (IllegalStateException expected) {
            return;
        }
        fail("no IllegalStateException");
    }

    private static Options frozenWithOption() {
        Options options = new Options();
        options.addOption("o", "output", true, "old text");
        options.freeze();
        return options;
    }

    /** A frozen set with the optional group of a/alpha and b/beta. */
    private static Options frozenWithGroup() {
        OptionGroup group = new OptionGroup();
        group.addOption(new Option("a", "alpha", false, "first"));
        group.addOption(new Option("b", "beta", false, "second"));
        Options options = new Options();
        options.addOptionGroup(group);
        options.freeze();
        return options;
    }

    private static OptionGroup groupOf(Options options) {
        return options.getOptionGroup(options.getOption("a"));
    }

    @Test
    public void addOptionObject() {
        Options options = frozenWithOption();

        assertRefused(() -> options.addOption(new Option("n", "new option")));

        assertFalse(options.hasOption("n"));
    }

    @Test
    public void addRequiredByNames() {
        Options options = new Options();
        options.addRequiredOption("r", "required", false, "needed");
        options.freeze();
        List<Object> before = new ArrayList<Object>(options.getRequiredOptions());

        assertRefused(() -> options.addRequiredOption("n", "new", false, "new option"));

        assertEquals(before, new ArrayList<Object>(options.getRequiredOptions()));
    }

    @Test
    public void addGroup() {
        Options options = frozenWithOption();
        OptionGroup group = new OptionGroup();
        group.addOption(new Option("a", "first"));
        group.addOption(new Option("b", "second"));

        assertRefused(() -> options.addOptionGroup(group));

        assertFalse(options.hasOption("a"));
        assertFalse(options.hasOption("b"));
    }

    @Test
    public void changeOption() {
        Option option = frozenWithOption().getOption("o");

        assertRefused(() -> option.setDescription("new text"));

        assertEquals("old text", option.getDescription());
    }

    @Test
    public void changeOptionInGroup() {
        Option option = frozenWithGroup().getOption("a");

        assertRefused(() -> option.setLongOpt("other"));

        assertEquals("alpha", option.getLongOpt());
    }

    @Test
    public void addToGroup() {
        OptionGroup group = groupOf(frozenWithGroup());
        Set<Option> before = new HashSet<Option>(group.getOptions());

        assertRefused(() -> group.addOption(new Option("c", "third")));

        assertEquals(before, new HashSet<Option>(group.getOptions()));
    }

    @Test
    public void changeGroup() {
        OptionGroup group = groupOf(frozenWithGroup());

        assertRefused(() -> group.setRequired(true));

        assertFalse(group.isRequired());
    }

    @Test
    public void parseWithGroup() throws Exception {
        Options options = frozenWithGroup();

        CommandLine first = new DefaultParser().parse(options, new String[] {"-a"});
        CommandLine second = new DefaultParser().parse(options, new String[] {"-b"});

        assertTrue(first.hasOption("a"));
        assertTrue(second.hasOption("b"));
    }
}
