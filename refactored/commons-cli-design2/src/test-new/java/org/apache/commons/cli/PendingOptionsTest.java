/**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.junit.Test;

/** What a parse has not been given yet: the required options, and those with a default value. */
public class PendingOptionsTest {
    private final Option flag = new Option("v", "verbose", false, "");
    private final Option file = new Option("f", "file", true, "");
    private final Options options = new Options().addOption(flag).addOption(file);

    /** The names of the options that a property turns on. */
    private static List<String> defaults(final Options options, final CommandLine given, final String name,
            final Object value) throws ParseException {
        final Properties properties = new Properties();
        properties.put(name, value);
        final List<String> applied = new ArrayList<String>();
        new PendingOptions(options, new ArrayList<Object>()).applyDefaults(properties, given,
            (option, text) -> applied.add(option.getOpt() + "=" + text));
        return applied;
    }

    @Test
    public void anOptionTakenIsACopyAndNoLongerMissing() throws Exception {
        final Option x = Option.builder("x").required().hasArg().build();
        final Options declared = new Options().addOption(x);
        final List<Object> missing = new ArrayList<Object>(declared.getRequiredOptions());
        final Option taken = new PendingOptions(declared, missing).take(x);
        assertNotSame(x, taken);
        assertEquals(x, taken);
        assertTrue(missing.isEmpty());
    }

    @Test
    public void aGivenOptionStandsForItsRequiredGroup() throws Exception {
        final Option x = new Option("x", "x");
        final Option y = new Option("y", "y");
        final OptionGroup group = new OptionGroup().addOption(x).addOption(y);
        group.setRequired(true);
        final Options declared = new Options().addOptionGroup(group);
        final List<Object> missing = new ArrayList<Object>(declared.getRequiredOptions());
        final PendingOptions pending = new PendingOptions(declared, missing);
        pending.record(x);
        assertTrue(missing.isEmpty());
        assertEquals("x", group.getSelected());
        try {
            pending.record(y);
            fail();
        } catch (final AlreadySelectedException e) {
            assertEquals("y", e.getOption().getOpt());
        }
        declared.forgetSelections();
        assertNull(group.getSelected());
    }

    @Test
    public void anOptionNoLongerRequiredLeavesItsKeyMissing() throws Exception {
        final Option x = Option.builder("x").required().build();
        final Options declared = new Options().addOption(x).addOptionGroup(new OptionGroup().addOption(x));
        final List<Object> missing = new ArrayList<Object>(declared.getRequiredOptions());
        new PendingOptions(declared, missing).record(x);
        assertEquals(Arrays.<Object>asList("x"), missing);
    }

    @Test
    public void whatIsMissingIsReported() throws Exception {
        new PendingOptions(options, new ArrayList<Object>()).checkComplete();
        try {
            new PendingOptions(options, Arrays.asList("a")).checkComplete();
            fail();
        } catch (final MissingOptionException e) {
            assertEquals("Missing required option: a", e.getMessage());
        }
    }

    @Test
    public void aFlagIsTurnedOnByYesTrueOrOneInAnyCase() throws Exception {
        for (final String yes : new String[] {"yes", "TRUE", "1", "Yes", "ye\u017f"}) {
            assertEquals(Arrays.asList("v=" + yes), defaults(options, new CommandLine(), "v", yes));
        }
        for (final Object no : new Object[] {"no", "false", "0", "", "y", "yes ", 1}) {
            assertTrue(defaults(options, new CommandLine(), "verbose", no).isEmpty());
        }
    }

    @Test
    public void anOptionWithAValueTakesAnyDefault() throws Exception {
        assertEquals(Arrays.asList("f=no"), defaults(options, new CommandLine(), "file", "no"));
    }

    @Test
    public void anOptionGivenOrWhoseGroupHasASelectionTakesNoDefault() throws Exception {
        final CommandLine given = new CommandLine();
        given.addOption(file);
        assertTrue(defaults(options, given, "f", "x").isEmpty());
        final OptionGroup group = new OptionGroup().addOption(flag).addOption(new Option("q", "quiet"));
        final Options grouped = new Options().addOptionGroup(group);
        group.setSelected(grouped.getOption("q"));
        assertTrue(defaults(grouped, new CommandLine(), "v", "true").isEmpty());
    }

    @Test
    public void aDefaultForAnUnknownNameIsRejected() throws Exception {
        try {
            defaults(options, new CommandLine(), "x", "true");
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("Default option wasn't defined", e.getMessage());
            assertEquals("x", e.getOption());
        }
    }
}
