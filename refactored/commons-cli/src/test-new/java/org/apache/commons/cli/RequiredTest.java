package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** What a parse still owes the Options. */
public class RequiredTest {
    @Test
    public void startListsTheRequiredKeysAndGroupsAndClearsSelections() throws Exception {
        final Option x = new Option("x", "x");
        final OptionGroup group = new OptionGroup().addOption(x).addOption(new Option("y", "y"));
        group.setRequired(true);
        final Options options = new Options()
                .addOption(Option.builder("r").required().build())
                .addOption(Option.builder().longOpt("long").required().build())
                .addOptionGroup(group);
        group.setSelected(x);
        final List<Object> expected = Required.start(options);
        assertEquals(Arrays.<Object>asList("r", "long", group), expected);
        assertNull(group.getSelected());
        expected.clear();
        assertEquals(3, options.getRequiredOptions().size());
    }

    @Test
    public void updateRemovesTheOptionAndItsGroupAndSelects() throws Exception {
        final Option r = Option.builder().longOpt("long").required().build();
        final Option x = new Option("x", "x");
        final OptionGroup group = new OptionGroup().addOption(x).addOption(new Option("y", "y"));
        group.setRequired(true);
        final Options options = new Options().addOption(r).addOptionGroup(group);
        final List<Object> expected = Required.start(options);
        Required.update(options, r, expected);
        assertEquals(Arrays.<Object>asList(group), expected);
        Required.update(options, x, expected);
        assertTrue(expected.isEmpty());
        assertEquals("x", group.getSelected());
        try {
            Required.update(options, options.getOption("y"), expected);
            fail();
        } catch (final AlreadySelectedException e) {
            assertEquals("y", e.getOption().getOpt());
        }
    }

    @Test
    public void anOptionNoLongerRequiredLeavesItsKeyExpected() throws Exception {
        final Option x = Option.builder("x").required().build();
        final Options options = new Options().addOption(x).addOptionGroup(new OptionGroup().addOption(x));
        final List<Object> expected = Required.start(options);
        Required.update(options, x, expected);
        assertEquals(Arrays.<Object>asList("x"), expected);
    }

    @Test
    public void anOptionalGroupIsSelectedButNotExpected() throws Exception {
        final Option x = new Option("x", "x");
        final OptionGroup group = new OptionGroup().addOption(x);
        final Options options = new Options().addOption("r", false, "").addOptionGroup(group);
        final List<Object> expected = Required.start(options);
        expected.add(group);
        Required.update(options, options.getOption("r"), expected);
        assertEquals(1, expected.size());
        Required.update(options, x, expected);
        assertEquals(1, expected.size());
        assertEquals("x", group.getSelected());
    }

    @Test
    public void checkAndSelected() throws Exception {
        Required.check(Arrays.<Object>asList());
        try {
            Required.check(Arrays.<Object>asList("a"));
            fail();
        } catch (final MissingOptionException e) {
            assertEquals("Missing required option: a", e.getMessage());
        }
        final OptionGroup group = new OptionGroup().addOption(new Option("x", "x"));
        assertFalse(Required.selected(null));
        assertFalse(Required.selected(group));
        group.setSelected(new Option("x", "x"));
        assertTrue(Required.selected(group));
    }
}
