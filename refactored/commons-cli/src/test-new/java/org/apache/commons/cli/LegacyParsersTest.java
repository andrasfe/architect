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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.junit.Test;

/** The deprecated parsers (BasicParser, GnuParser, PosixParser) as the public API shows them
 *  (true of 1.4 as well). */
@SuppressWarnings("deprecation")
public class LegacyParsersTest {
    private final Options options = new Options()
            .addOption("a", "alpha", false, "")
            .addOption("b", false, "")
            .addOption("f", "file", true, "")
            .addOption(Option.builder("t").numberOfArgs(2).build())
            .addOption(Option.builder("D").hasArgs().valueSeparator().build())
            .addOption(Option.builder().longOpt("alphabet").build());

    /** The tokens a flattening parser hands to the common parse loop. */
    private static String[] flatten(final Parser parser, final Options o, final boolean stop, final String... args)
            throws ParseException {
        return parser.flatten(o, args, stop);
    }

    @Test
    public void gnuSplitsNameAndValue() throws ParseException {
        assertArrayEquals(new String[] {"-f", "x", "--file", "y", "-D", "k=v", "-a", "-", "--", "-b"},
                flatten(new GnuParser(), options, false, "-fx", "--file=y", "-Dk=v", "-a", "-", "--", "-b"));
        assertArrayEquals(new String[] {"-zz", "rest"}, flatten(new GnuParser(), options, false, "-zz", "rest"));
        assertArrayEquals(new String[] {"-zz", "-a"}, flatten(new GnuParser(), options, true, "-zz", "-a"));
        assertArrayEquals(new String[] {"x", "-a"}, flatten(new GnuParser(), options, true, "x", "-a"));
        assertArrayEquals(new String[] {"--", "-fx"}, flatten(new GnuParser(), options, false, "--", "-fx"));
    }

    @Test
    public void posixBurstsAndCompletes() throws ParseException {
        assertArrayEquals(new String[] {"-a", "-b", "-f", "x"}, flatten(new PosixParser(), options, false, "-abfx"));
        assertArrayEquals(new String[] {"--file", "y"}, flatten(new PosixParser(), options, false, "--fi=y"));
        assertArrayEquals(new String[] {"--alpha"}, flatten(new PosixParser(), options, false, "--alpha"));
        assertArrayEquals(new String[] {"-alphabet"}, flatten(new PosixParser(), options, false, "-alphab"));
        assertArrayEquals(new String[] {"-a", "-b", "-abz"}, flatten(new PosixParser(), options, false, "-abz"));
        assertArrayEquals(new String[] {"-a", "-b", "--", "z"}, flatten(new PosixParser(), options, true, "-abz"));
        assertArrayEquals(new String[] {"-a", "--", "x", "-b"}, flatten(new PosixParser(), options, true, "-a", "x", "-b"));
        assertArrayEquals(new String[] {"-f", "x", "-b"}, flatten(new PosixParser(), options, true, "-f", "x", "-b"));
        assertArrayEquals(new String[] {"-z", "-a"}, flatten(new PosixParser(), options, true, "-z", "-a"));
        assertArrayEquals(new String[] {"--zz"}, flatten(new PosixParser(), options, false, "--zz"));
        assertArrayEquals(new String[] {"-a", "-a", "-b"}, flatten(new PosixParser(), options, false, "-a", "-ab"));
        assertArrayEquals(new String[] {"-f", "-a", "-b"}, flatten(new PosixParser(), options, true, "-f", "-ab"));
        assertArrayEquals(new String[] {"-z", "-ab"}, flatten(new PosixParser(), options, true, "-z", "-ab"));
        assertArrayEquals(new String[] {"-z", "-a", "-b"}, flatten(new PosixParser(), options, false, "-z", "-ab"));
        final Options longOnly = new Options().addOption(Option.builder().longOpt("zeta").build());
        assertArrayEquals(new String[] {"-z"}, flatten(new PosixParser(), longOnly, false, "-z"));
        try {
            flatten(new PosixParser(), options, false, "--al");
            fail();
        } catch (final AmbiguousOptionException e) {
            assertEquals("--al", e.getOption());
        }
        try {
            flatten(new PosixParser(), options, false, "-alp");
            fail();
        } catch (final AmbiguousOptionException e) {
            assertEquals("-alp", e.getOption());
        }
    }

    @Test
    public void burstingIsAHookOfThePosixParser() throws ParseException {
        final StringBuilder seen = new StringBuilder();
        final PosixParser p = new PosixParser() {
            @Override
            protected void burstToken(final String token, final boolean stopAtNonOption) {
                seen.append(token).append(' ').append(stopAtNonOption);
                super.burstToken(token, stopAtNonOption);
            }
        };
        assertTrue(p.parse(options, new String[] {"-ab"}).hasOption("b"));
        assertEquals("-ab false", seen.toString());
    }

    @Test
    public void processArgsLeavesATokenAnOptionCannotTake() throws ParseException {
        final Option d = new Option("d", "desc");
        d.setOptionalArg(true);
        final BasicParser p = new BasicParser() {
            {
                setOptions(new Options().addOption(d));
            }
        };
        final java.util.ListIterator<String> it = Arrays.asList("v").listIterator();
        p.processArgs(d, it);
        assertEquals(0, it.nextIndex());
        assertNull(d.getValues());
    }

    @Test
    public void anUnknownShortTokenKeepsTheCurrentOptionOfThePosixParser() throws ParseException {
        final Options o = new Options().addOption("a", true, "");
        final PosixParser p = new PosixParser() {
            @Override
            protected void burstToken(final String token, final boolean stopAtNonOption) {
                super.burstToken(token, true);
            }
        };
        assertArrayEquals(new String[] {"-a", "-q", "xy", "-a", "v"}, p.flatten(o, new String[] {"-a", "-q", "-xy", "-a", "v"}, false));
    }

    @Test
    public void theParseLoop() throws ParseException {
        for (final Parser p : new Parser[] {new BasicParser(), new GnuParser(), new PosixParser()}) {
            final CommandLine cmd = p.parse(options, new String[] {"-a", "-f", "\"x\"", "arg", "--", "-b", "--"});
            assertTrue(cmd.hasOption("a"));
            assertEquals("x", cmd.getOptionValue("f"));
            assertFalse(cmd.hasOption("b"));
            assertEquals(Arrays.asList("arg", "-b"), cmd.getArgList());
            assertEquals(Arrays.asList("-"), p.parse(options, new String[] {"-"}).getArgList());
            assertEquals(Arrays.asList("x", "-a"), p.parse(options, new String[] {"x", "-a"}, true).getArgList());
            assertEquals(Arrays.asList("x"), p.parse(options, new String[] {"-", "x"}, true).getArgList());
            assertEquals(0, p.parse(options, null).getArgs().length);
            assertEquals("a", p.parse(options, new String[] {"-f", "a"}).getOptionValue("f"));
            final CommandLine t = p.parse(options, new String[] {"-t", "1", "2", "3"});
            assertArrayEquals(new String[] {"1", "2"}, t.getOptionValues("t"));
            assertEquals(Arrays.asList("3"), t.getArgList());
            assertArrayEquals(new String[] {"1"}, p.parse(options, new String[] {"-t", "1", "-a"}).getOptionValues("t"));
            try {
                p.parse(options, new String[] {"-f"});
                fail();
            } catch (final MissingArgumentException e) {
                assertEquals("f", e.getOption().getOpt());
            }
        }
    }

    @Test
    public void unknownOptionsWhenNotStopping() throws ParseException {
        try {
            new BasicParser().parse(options, new String[] {"-z"});
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("Unrecognized option: -z", e.getMessage());
        }
        final CommandLine cmd = new BasicParser().parse(options, new String[] {"-a", "-z", "-b"}, true);
        assertTrue(cmd.hasOption("a"));
        assertFalse(cmd.hasOption("b"));
        assertEquals(Arrays.asList("-z", "-b"), cmd.getArgList());
    }

    @Test
    public void optionValuesAreClearedBetweenParses() throws ParseException {
        final Parser p = new BasicParser();
        p.parse(options, new String[] {"-f", "one"});
        final Properties props = new Properties();
        props.setProperty("f", "two");
        assertEquals("two", p.parse(options, new String[0], props).getOptionValue("f"));
        assertEquals("two", p.parse(options, new String[0], props).getOptionValue("f"));
    }

    @Test
    public void defaults() throws ParseException {
        final Properties props = new Properties();
        props.setProperty("a", "TRUE");
        props.setProperty("b", "0");
        props.setProperty("f", "v");
        final CommandLine cmd = new BasicParser().parse(options, new String[0], props);
        assertTrue(cmd.hasOption("a"));
        assertFalse(cmd.hasOption("b"));
        assertEquals("v", cmd.getOptionValue("f"));
        final CommandLine given = new BasicParser().parse(options, new String[] {"-f", "w"}, props);
        assertEquals("w", given.getOptionValue("f"));
        try {
            props.setProperty("zz", "1");
            new BasicParser().parse(options, new String[0], props);
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("zz", e.getOption());
        }
    }

    @Test
    public void aDefaultThatIsNoStringAddsTheOptionWithoutAValue() throws ParseException {
        final Options o = new Options().addOption(Option.builder("D").hasArgs().valueSeparator().build())
                .addOption(Option.builder("e").hasArg().build());
        final Properties props = new Properties();
        props.put("D", Integer.valueOf(1));
        props.put("e", Integer.valueOf(1));
        final CommandLine cmd = new BasicParser().parse(o, new String[0], props);
        assertTrue(cmd.hasOption("D"));
        assertNull(cmd.getOptionValue("D"));
        assertTrue(cmd.hasOption("e"));
        assertArrayEquals(new String[] {null}, cmd.getOptionValues("e"));
    }

    @Test
    public void anOptionWhoseKeyWasTakenOverKeepsItsDefaultValue() throws ParseException {
        final Options o = new Options().addOption(Option.builder("a").longOpt("alpha").hasArg().build())
                .addOption(Option.builder().longOpt("a").build());
        final Properties x = new Properties();
        x.setProperty("alpha", "x");
        final Properties y = new Properties();
        y.setProperty("alpha", "y");
        assertEquals("x", new GnuParser().parse(o, new String[0], x).getOptionValue("alpha"));
        assertEquals("x", new GnuParser().parse(o, new String[0], y).getOptionValue("alpha"));
    }

    @Test
    public void aRequiredOptionPutInAGroupCanNeverBeSatisfied() throws ParseException {
        final Option x = Option.builder("x").required().build();
        final Options o = new Options().addOption(x).addOptionGroup(new OptionGroup().addOption(x));
        for (final CommandLineParser p : new CommandLineParser[] {new BasicParser(), new DefaultParser()}) {
            try {
                p.parse(o, new String[] {"-x"});
                fail();
            } catch (final MissingOptionException e) {
                assertEquals(Arrays.asList("x"), e.getMissingOptions());
            }
        }
    }

    @Test
    public void requiredOptionsAndGroups() throws ParseException {
        final OptionGroup group = new OptionGroup().addOption(new Option("x", "x")).addOption(new Option("y", "y"));
        group.setRequired(true);
        final Options o = new Options().addOption(Option.builder("r").required().build()).addOptionGroup(group);
        try {
            new BasicParser().parse(o, new String[] {"-r"});
            fail();
        } catch (final MissingOptionException e) {
            assertEquals(1, e.getMissingOptions().size());
        }
        new BasicParser().parse(o, new String[] {"-x", "-r"});
        final Properties props = new Properties();
        props.setProperty("y", "true");
        assertFalse(new BasicParser().parse(o, new String[] {"-x", "-r"}, props).hasOption("y"));
        assertTrue(new BasicParser().parse(o, new String[] {"-r"}, props).hasOption("y"));
    }

    /** A parser whose required list may not be read until the check at the end. */
    private static final class LateRequired extends BasicParser {
        private boolean checking;

        @Override
        protected List getRequiredOptions() {
            if (!checking) {
                throw new IllegalStateException("required list read during parsing");
            }
            return super.getRequiredOptions();
        }

        @Override
        protected void checkRequiredOptions() throws MissingOptionException {
            checking = true;
            super.checkRequiredOptions();
        }
    }

    @Test
    public void theRequiredListIsReadOnlyForRequiredOptions() throws ParseException {
        final Options options = new Options().addOption("a", false, "");
        final Properties props = new Properties();
        props.setProperty("a", "true");
        assertTrue(new LateRequired().parse(options, new String[] {"-a"}).hasOption("a"));
        assertTrue(new LateRequired().parse(options, new String[0], props).hasOption("a"));
    }

    @Test
    public void aGroupMadeOptionalAfterItWasAddedIsStillRequired() throws ParseException {
        final OptionGroup group = new OptionGroup();
        group.addOption(new Option("x", ""));
        group.setRequired(true);
        final Options options = new Options().addOptionGroup(group);
        group.setRequired(false);
        try {
            new BasicParser().parse(options, new String[] {"-x"});
            fail();
        } catch (final MissingOptionException e) {
            assertEquals(1, e.getMissingOptions().size());
        }
    }

    @Test
    public void posixParserTakesAMultiCharacterShortName() throws ParseException {
        final Options options = new Options().addOption("ab", false, "").addOption("b", false, "");
        assertTrue(new PosixParser().parse(options, new String[] {"-ab"}).hasOption("ab"));
    }

    @Test
    public void posixParserKeepsAnUnknownShortTokenWholeWhenStopping() throws ParseException {
        final Options options = new Options().addOption("a", false, "");
        assertEquals(Arrays.asList("-z", "x"),
                new PosixParser().parse(options, new String[] {"-z", "x"}, true).getArgList());
    }

    @Test
    public void posixParserRejectsAShortTokenThatOnlyStartsALongName() throws ParseException {
        final Options options = new Options().addOption(Option.builder().longOpt("zeta").build());
        try {
            new PosixParser().parse(options, new String[] {"-z"});
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-z", e.getOption());
        }
    }
}
