package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Properties;

import org.junit.Test;

public class GroupMaxSelectedTest {

    /** A group of -a, -b and -c of which two may be selected. */
    private static OptionGroup groupOfThree() {
        OptionGroup group = new OptionGroup();
        group.addOption(new Option("a", "first"));
        group.addOption(new Option("b", "second"));
        group.addOption(new Option("c", "third"));
        group.setMaxSelected(2);
        return group;
    }

    private static Options optionsWith(OptionGroup group) {
        return new Options().addOptionGroup(group);
    }

    private static String[] args(String... args) {
        return args;
    }

    @Test
    public void twoMembersAccepted() throws Exception {
        CommandLine line = new DefaultParser().parse(optionsWith(groupOfThree()), args("-a", "-b"));

        assertTrue(line.hasOption("a"));
        assertTrue(line.hasOption("b"));
    }

    @Test
    public void oneTooMany() throws Exception {
        OptionGroup group = groupOfThree();
        try {
            new DefaultParser().parse(optionsWith(group), args("-a", "-b", "-c"));
        } catch (AlreadySelectedException e) {
            assertSame(group, e.getOptionGroup());
            assertEquals("c", e.getOption().getOpt());
            return;
        }
        fail("a third option was accepted");
    }

    @Test
    public void repeatedMember() throws Exception {
        new DefaultParser().parse(optionsWith(groupOfThree()), args("-a", "-b", "-a"));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void legacyParser() throws Exception {
        new GnuParser().parse(optionsWith(groupOfThree()), args("-a", "-b"));

        try {
            new GnuParser().parse(optionsWith(groupOfThree()), args("-a", "-b", "-c"));
        } catch (AlreadySelectedException expected) {
            return;
        }
        fail("a third option was accepted");
    }

    @Test
    public void directSelection() throws Exception {
        Option a = new Option("a", "first");
        Option b = new Option("b", "second");
        OptionGroup group = new OptionGroup().addOption(a).addOption(b);
        group.setMaxSelected(2);

        group.setSelected(b);
        group.setSelected(a);

        assertEquals(Arrays.asList("b", "a"), new ArrayList<String>(group.getSelectedNames()));
        assertEquals("b", group.getSelected());
    }

    @Test
    public void propertiesFillTheGroup() throws Exception {
        Properties properties = new Properties();
        properties.setProperty("b", "true");

        CommandLine line = new DefaultParser().parse(optionsWith(groupOfThree()), args("-a"), properties);

        assertTrue(line.hasOption("a"));
        assertTrue(line.hasOption("b"));
    }

    @Test
    public void requiredGroupNeedsOne() throws Exception {
        OptionGroup group = groupOfThree();
        group.setRequired(true);

        new DefaultParser().parse(optionsWith(group), args("-a"));
    }

    @Test
    public void secondParseStartsEmpty() throws Exception {
        OptionGroup group = groupOfThree();
        Options options = optionsWith(group);
        new DefaultParser().parse(options, args("-a", "-b"));

        new DefaultParser().parse(options, args("-c"));

        assertEquals(Collections.singletonList("c"), new ArrayList<String>(group.getSelectedNames()));
    }
}
