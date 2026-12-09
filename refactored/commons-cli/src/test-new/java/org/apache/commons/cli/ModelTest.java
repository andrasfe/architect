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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;

import org.junit.Test;

/** The option model (Option, its builders, OptionGroup, Options) as the public API shows it
 *  (true of 1.4 as well). */
@SuppressWarnings("deprecation")
public class ModelTest {
    @Test
    public void idIsTheFirstCharacterOfTheKey() {
        assertEquals('a', new Option("a", "beta", false, "").getId());
        assertEquals('b', Option.builder().longOpt("beta").build().getId());
    }

    @Test
    public void valueSeparator() {
        assertFalse(new Option("a", false, "").hasValueSeparator());
        final Option o = Option.builder("a").valueSeparator(',').numberOfArgs(3).build();
        assertTrue(o.hasValueSeparator());
        assertEquals(',', o.getValueSeparator());
    }

    @Test
    public void valuesAreSplitAtTheSeparatorUpToTheLimit() {
        final Option o = Option.builder("a").valueSeparator(',').numberOfArgs(2).build();
        o.addValueForProcessing("x,y,z");
        assertArrayEquals(new String[] {"x", "y,z"}, o.getValues());
        final Option three = Option.builder("a").valueSeparator(',').numberOfArgs(3).build();
        three.addValueForProcessing("x");
        three.addValueForProcessing("y,z,w");
        assertArrayEquals(new String[] {"x", "y", "z,w"}, three.getValues());
        final Option unlimited = Option.builder("a").valueSeparator(',').hasArgs().build();
        unlimited.addValueForProcessing("x,y,z");
        assertArrayEquals(new String[] {"x", "y", "z"}, unlimited.getValues());
        final Option plain = Option.builder("a").numberOfArgs(2).build();
        plain.addValueForProcessing("x,y");
        assertArrayEquals(new String[] {"x,y"}, plain.getValues());
    }

    @Test
    public void addingAValueToAFullOrValuelessOptionFails() {
        final Option one = Option.builder("a").hasArg().build();
        one.addValueForProcessing("x");
        try {
            one.addValueForProcessing("y");
            fail();
        } catch (final RuntimeException e) {
            assertEquals("Cannot add value, list full.", e.getMessage());
        }
        try {
            new Option("a", false, "").addValueForProcessing("x");
            fail();
        } catch (final RuntimeException e) {
            assertEquals("NO_ARGS_ALLOWED", e.getMessage());
        }
    }

    @Test
    public void acceptsAndRequiresArg() {
        final Option none = new Option("a", false, "");
        assertFalse(none.acceptsArg());
        assertFalse(none.requiresArg());
        final Option two = Option.builder("a").numberOfArgs(2).build();
        assertTrue(two.acceptsArg());
        assertTrue(two.requiresArg());
        two.addValueForProcessing("x");
        assertTrue(two.acceptsArg());
        assertTrue(two.requiresArg());
        two.addValueForProcessing("y");
        assertFalse(two.acceptsArg());
        assertFalse(two.requiresArg());
        final Option optional = Option.builder("a").optionalArg(true).numberOfArgs(1).build();
        assertTrue(optional.acceptsArg());
        assertFalse(optional.requiresArg());
        final Option many = Option.builder("a").hasArgs().build();
        assertTrue(many.requiresArg());
        many.addValueForProcessing("x");
        assertFalse(many.requiresArg());
        assertTrue(many.acceptsArg());
        assertTrue(Option.builder("a").hasArg().build().hasArg());
        final Option zeroOptional = Option.builder("a").numberOfArgs(0).optionalArg(true).build();
        assertTrue(zeroOptional.acceptsArg());
        final Option optionalOnly = Option.builder("a").optionalArg(true).build();
        assertTrue(optionalOnly.acceptsArg());
        assertFalse(Option.builder("a").numberOfArgs(0).build().hasArg());
    }

    @Test
    public void toStringShowsNamesValuesDescriptionAndType() {
        assertEquals("[ option: a  :: desc :: class java.lang.String ]", new Option("a", "desc").toString());
        assertEquals("[ option: a alpha  [ARG] :: desc :: class java.lang.Integer ]",
                Option.builder("a").longOpt("alpha").hasArg().desc("desc").type(Integer.class).build().toString());
        assertEquals("[ option: a [ARG...] :: null :: class java.lang.String ]",
                Option.builder("a").hasArgs().type(String.class).build().toString());
        assertEquals("[ option: null alpha  :: null :: class java.lang.String ]",
                Option.builder().longOpt("alpha").build().toString());
        final Option untyped = new Option("a", "desc");
        untyped.setType((Class<?>) null);
        assertEquals("[ option: a  :: desc ]", untyped.toString());
    }

    @Test
    public void equalityIsByNames() {
        final Option a = new Option("a", "alpha", false, "x");
        assertEquals(a, a);
        assertEquals(a, new Option("a", "alpha", true, "y"));
        assertEquals(a.hashCode(), new Option("a", "alpha", true, "y").hashCode());
        assertNotEquals(a, new Option("a", "beta", false, "x"));
        assertNotEquals(a, new Option("b", "alpha", false, "x"));
        assertNotEquals(a, null);
        assertNotEquals(a, "a");
        assertNotEquals(a.hashCode(), new Option("b", "alpha", false, "x").hashCode());
        assertNotEquals(a.hashCode(), new Option("a", "beta", false, "x").hashCode());
        assertEquals(Option.builder().longOpt("x").build(), Option.builder().longOpt("x").build());
    }

    @Test
    public void builderChecksTheName() {
        try {
            Option.builder("#");
            fail();
        } catch (final IllegalArgumentException e) {
            assertEquals("Illegal option name '#'", e.getMessage());
        }
        assertEquals(Option.UNLIMITED_VALUES, Option.builder("a").hasArgs().build().getArgs());
    }

    @Test
    public void setTypeWithAnObject() {
        final Option o = new Option("a", false, "");
        o.setType((Object) Integer.class);
        assertEquals(Integer.class, o.getType());
    }

    @Test
    public void optionBuilderReturnsItselfAndResets() {
        final Object b = OptionBuilder.withLongOpt("long");
        assertNotNull(b);
        assertSame(b, OptionBuilder.hasArg());
        assertSame(b, OptionBuilder.hasArg(false));
        assertSame(b, OptionBuilder.withArgName("n"));
        assertSame(b, OptionBuilder.isRequired());
        assertSame(b, OptionBuilder.isRequired(false));
        assertSame(b, OptionBuilder.withValueSeparator(':'));
        assertSame(b, OptionBuilder.withValueSeparator());
        assertSame(b, OptionBuilder.hasArgs());
        assertSame(b, OptionBuilder.hasArgs(2));
        assertSame(b, OptionBuilder.hasOptionalArg());
        assertSame(b, OptionBuilder.hasOptionalArgs());
        assertSame(b, OptionBuilder.hasOptionalArgs(2));
        assertSame(b, OptionBuilder.withType((Object) Integer.class));
        assertSame(b, OptionBuilder.withType(Integer.class));
        assertSame(b, OptionBuilder.withDescription("d"));
        final Option o = OptionBuilder.create('x');
        assertEquals("x", o.getOpt());
        assertEquals("long", o.getLongOpt());
        assertEquals("n", o.getArgName());
        assertEquals(Integer.class, o.getType());
        assertEquals(2, o.getArgs());
        assertTrue(o.hasOptionalArg());
        final Option fresh = OptionBuilder.create("y");
        assertNull(fresh.getLongOpt());
        assertNull(fresh.getArgName());
        assertFalse(fresh.hasArg());
    }

    @Test
    public void optionBuilderHasArgFlag() {
        assertTrue(OptionBuilder.hasArg(true).create('a').hasArg());
        assertFalse(OptionBuilder.hasArg(false).create('a').hasArg());
        assertTrue(OptionBuilder.isRequired(true).create('a').isRequired());
    }

    @Test
    public void groupSelection() throws AlreadySelectedException {
        final Option x = new Option("x", "x");
        final OptionGroup g = new OptionGroup();
        assertSame(g, g.addOption(x).addOption(new Option(null, "yy", false, "why")));
        g.setSelected(x);
        g.setSelected(new Option("x", "again"));
        assertEquals("x", g.getSelected());
        g.setSelected(null);
        assertNull(g.getSelected());
        assertEquals("[-x x, --yy why]", g.toString());
        assertEquals("[]", new OptionGroup().toString());
        final OptionGroup plain = new OptionGroup().addOption(Option.builder("p").build());
        assertEquals("[-p]", plain.toString());
    }

    @Test
    public void optionsInAGroupAreNotRequiredThemselves() {
        final Option r = Option.builder("r").required().build();
        final Options o = new Options().addOptionGroup(new OptionGroup().addOption(r));
        assertFalse(o.getOption("r").isRequired());
        assertTrue(o.getRequiredOptions().isEmpty());
    }

    @Test
    public void optionsConvenienceMethods() {
        final Options o = new Options();
        assertSame(o, o.addOption("a", "alpha", true, "d"));
        assertSame(o, o.addRequiredOption("r", "req", false, "d"));
        assertSame(o, o.addOption("s", "short only"));
        assertEquals("short only", o.getOption("s").getDescription());
        assertTrue(o.getOption("r").isRequired());
        assertTrue(o.getOption("alpha").hasArg());
        assertEquals(Arrays.asList("r"), o.getRequiredOptions());
        assertEquals(Arrays.asList("alpha"), o.getMatchingOptions("--al"));
        assertEquals(Arrays.asList("alpha"), o.getMatchingOptions("alpha"));
        assertTrue(o.getMatchingOptions("x").isEmpty());
    }

    @Test
    public void theShortAddOptionMethodsGoThroughTheFullOne() {
        final StringBuilder seen = new StringBuilder();
        final Options o = new Options() {
            private static final long serialVersionUID = 1L;

            @Override
            public Options addOption(final String opt, final String longOpt, final boolean hasArg, final String description) {
                seen.append(opt).append(' ');
                return super.addOption(opt, longOpt, hasArg, description);
            }
        };
        assertSame(o, o.addOption("a", "x"));
        assertSame(o, o.addOption("b", true, "y"));
        assertEquals("a b ", seen.toString());
    }

    @Test
    public void groupToStringListsTheGroupsOptionsAsGetOptionsGivesThem() {
        final OptionGroup g = new OptionGroup() {
            private static final long serialVersionUID = 1L;

            @Override
            public java.util.Collection<Option> getOptions() {
                final java.util.List<Option> l = new java.util.ArrayList<Option>(super.getOptions());
                java.util.Collections.reverse(l);
                return l;
            }
        };
        g.addOption(new Option("a", "x")).addOption(new Option("b", "y"));
        assertEquals("[-b y, -a x]", g.toString());
    }

    @Test
    public void commandLineBuilder() {
        final CommandLine.Builder b = new CommandLine.Builder();
        assertSame(b, b.addOption(new Option("a", "")));
        assertSame(b, b.addArg("x"));
        final CommandLine cmd = b.build();
        assertTrue(cmd.hasOption('a'));
        assertEquals(Arrays.asList("x"), cmd.getArgList());
    }

    @Test
    public void optionsWithoutAShortNameAreEqualByLongName() {
        final Option a = Option.builder().longOpt("alpha").build();
        assertEquals(a, Option.builder().longOpt("alpha").hasArg().build());
        assertEquals(a.hashCode(), Option.builder().longOpt("alpha").build().hashCode());
        assertNotEquals(a, Option.builder().longOpt("beta").build());
        assertNotEquals(a, Option.builder("alpha").build());
        assertNotEquals(Option.builder("alpha").build(), a);
        assertEquals("alpha".hashCode(), a.hashCode());
    }

    @Test
    public void optionsAreEqualByNamesAlone() {
        assertEquals(new Option("a", "d"), new Option("a", "e"));
        assertEquals(new Option("a", "d").hashCode(), new Option("a", "e").hashCode());
        final Option longOnly = Option.builder().longOpt("alpha").build();
        final Option both = Option.builder("x").longOpt("alpha").build();
        assertNotEquals(longOnly, both);
        assertNotEquals(both, longOnly);
        assertNotEquals(Option.builder("a").build(), Option.builder("a").longOpt("x").build());
        assertNotEquals(Option.builder("a").longOpt("x").build(), Option.builder("a").build());
    }
}
