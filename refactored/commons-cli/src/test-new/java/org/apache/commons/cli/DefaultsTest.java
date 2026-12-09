package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import java.util.Properties;

import org.junit.Test;

/** The rule both parsers follow for a default given as a property. */
public class DefaultsTest {
    private final Option flag = new Option("v", "verbose", false, "");
    private final Option file = new Option("f", "file", true, "");
    private final Options options = new Options().addOption(flag).addOption(file);

    private Option pick(final String name, final String value, final CommandLine cmd) throws Exception {
        final Properties p = new Properties();
        p.setProperty(name, value);
        return Defaults.pick(options, cmd, p, name);
    }

    @Test
    public void aFlagAppliesForYesTrueOrOneInAnyCase() throws Exception {
        for (final String v : new String[] {"yes", "TRUE", "1", "Yes"}) {
            assertSame(v, flag, pick("v", v, new CommandLine()));
        }
        for (final String v : new String[] {"no", "false", "0", "", "y"}) {
            assertNull(v, pick("verbose", v, new CommandLine()));
        }
    }

    @Test
    public void anOptionWithAValueAppliesWhateverTheValue() throws Exception {
        assertSame(file, pick("file", "no", new CommandLine()));
    }

    @Test
    public void anOptionAlreadyGivenOrWhoseGroupHasASelectionDoesNotApply() throws Exception {
        final CommandLine cmd = new CommandLine();
        cmd.addOption(file);
        assertNull(pick("f", "x", cmd));
        final OptionGroup group = new OptionGroup().addOption(flag).addOption(new Option("q", "quiet"));
        final Options grouped = new Options().addOptionGroup(group);
        group.setSelected(grouped.getOption("q"));
        final Properties p = new Properties();
        p.setProperty("v", "true");
        assertNull(Defaults.pick(grouped, new CommandLine(), p, "v"));
    }

    @Test
    public void anUnknownNameIsRejected() throws Exception {
        try {
            pick("x", "true", new CommandLine());
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("Default option wasn't defined", e.getMessage());
            assertEquals("x", e.getOption());
        }
    }
}
