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
import java.util.Properties;

import org.junit.Test;

/** The default parser's reading of tokens, as the public API shows it (true of 1.4 as well). */
public class DefaultParserBehaviourTest {
    private final Options options = new Options()
            .addOption("a", "alpha", false, "")
            .addOption("b", false, "")
            .addOption("f", "file", true, "")
            .addOption(Option.builder("o").longOpt("opt").optionalArg(true).numberOfArgs(1).build())
            .addOption(Option.builder("D").hasArgs().valueSeparator().build())
            .addOption(Option.builder().longOpt("level").hasArg().build())
            .addOption(Option.builder().longOpt("alphabet").build());

    private CommandLine parse(final String... args) throws ParseException {
        return new DefaultParser().parse(options, args);
    }

    @Test(expected = NullPointerException.class)
    public void aNullOptionsIsRejected() throws ParseException {
        new DefaultParser().parse(null, new String[0]);
    }

    @Test
    public void nullArgumentsAreNoArguments() throws ParseException {
        assertEquals(0, new DefaultParser().parse(options, null).getOptions().length);
    }

    @Test
    public void everythingAfterDoubleDashIsAnArgument() throws ParseException {
        final CommandLine cmd = parse("-a", "--", "-b", "--", "x");
        assertTrue(cmd.hasOption("a"));
        assertFalse(cmd.hasOption("b"));
        assertEquals(Arrays.asList("-b", "--", "x"), cmd.getArgList());
    }

    @Test
    public void aValueMayFollowOrBeAttached() throws ParseException {
        assertEquals("x", parse("-f", "x").getOptionValue("f"));
        assertEquals("x", parse("-fx").getOptionValue("f"));
        assertEquals("x", parse("-f=x").getOptionValue("f"));
        assertEquals("x", parse("--file=x").getOptionValue("f"));
        assertEquals("x", parse("--fi=x").getOptionValue("f"));
        assertEquals("xy", parse("-filexy").getOptionValue("f"));
        assertEquals("ilex", parse("-filex").getOptionValue("f"));
        assertEquals("x y", parse("-f", "\"x y\"").getOptionValue("f"));
        assertEquals("-5", parse("-f", "-5").getOptionValue("f"));
        assertEquals("33", parse("-level33").getOptionValue("level"));
    }

    @Test
    public void anOptionThatTakesNoValueRejectsAnAttachedOne() throws ParseException {
        try {
            parse("--alpha=x");
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("--alpha=x", e.getOption());
        }
        try {
            parse("-a=x");
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-a=x", e.getOption());
        }
    }

    @Test
    public void aMissingValueIsReported() throws ParseException {
        try {
            parse("-f");
            fail();
        } catch (final MissingArgumentException e) {
            assertEquals("f", e.getOption().getOpt());
        }
        try {
            parse("-f", "-a");
            fail();
        } catch (final MissingArgumentException e) {
            assertEquals("f", e.getOption().getOpt());
        }
        assertFalse(parse("-o", "-a").hasOption("x"));
        assertNull(parse("-o", "-a").getOptionValue("o"));
    }

    @Test
    public void anOptionTakesNoMoreValuesThanItAccepts() throws ParseException {
        final CommandLine cmd = parse("-o", "x", "y");
        assertEquals("x", cmd.getOptionValue("o"));
        assertEquals(Arrays.asList("y"), cmd.getArgList());
    }

    @Test
    public void javaProperties() throws ParseException {
        assertArrayEquals(new String[] {"k", "v"}, parse("-Dk=v").getOptionValues("D"));
        assertArrayEquals(new String[] {"k", "v"}, parse("-D", "k=v").getOptionValues("D"));
        assertArrayEquals(new String[] {"k"}, parse("-Dk").getOptionValues("D"));
    }

    @Test
    public void aJavaPropertyTakesNoFurtherValues() throws ParseException {
        final CommandLine cmd = parse("-Dk", "x");
        assertArrayEquals(new String[] {"k"}, cmd.getOptionValues("D"));
        assertEquals(Arrays.asList("x"), cmd.getArgList());
    }

    @Test
    public void aWordIsAnArgumentEvenWhenItsLettersAreOptions() throws ParseException {
        assertEquals(Arrays.asList("xab"), parse("xab").getArgList());
        assertFalse(parse("xab").hasOption("a"));
    }

    @Test
    public void unknownNames() throws ParseException {
        try {
            parse("--zz");
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("--zz", e.getOption());
        }
        final Options longOnly = new Options().addOption(Option.builder().longOpt("zeta").build());
        try {
            new DefaultParser().parse(longOnly, new String[] {"-z"});
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-z", e.getOption());
        }
        assertEquals(Arrays.asList("--zz", "-a"), new DefaultParser().parse(options, new String[] {"--zz", "-a"}, true).getArgList());
        assertEquals(Arrays.asList("-zab"), new DefaultParser().parse(options, new String[] {"-zab"}, true).getArgList());
    }

    @Test
    public void aDefaultValueStaysWithTheOptionsAcrossParses() throws ParseException {
        final Properties p = new Properties();
        p.setProperty("f", "v");
        final DefaultParser parser = new DefaultParser();
        assertEquals("v", parser.parse(options, new String[0], p).getOptionValue("f"));
        assertEquals("v", parser.parse(options, new String[0], p).getOptionValue("f"));
    }

    @Test
    public void subclassesSeeTheParseStateAndTheConcatenatedOptionsHook() throws ParseException {
        final StringBuilder seen = new StringBuilder();
        final DefaultParser p = new DefaultParser() {
            @Override
            protected void handleConcatenatedOptions(final String token) throws ParseException {
                seen.append(token).append(' ').append(currentToken).append(' ').append(stopAtNonOption);
                super.handleConcatenatedOptions(token);
            }
        };
        assertTrue(p.parse(options, new String[] {"-ab"}).hasOption("b"));
        assertEquals("-ab -ab false", seen.toString());
    }

    @Test
    public void shortNamesTogether() throws ParseException {
        final CommandLine cmd = parse("-abfx");
        assertTrue(cmd.hasOption("a"));
        assertTrue(cmd.hasOption("b"));
        assertEquals("x", cmd.getOptionValue("f"));
        try {
            parse("-abz");
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-abz", e.getOption());
        }
    }

    @Test
    public void partialAndAmbiguousLongNames() throws ParseException {
        assertTrue(parse("--alphabe").hasOption("alphabet"));
        assertTrue(parse("--alpha").hasOption("alpha"));
        assertTrue(parse("-alpha").hasOption("alpha"));
        try {
            parse("--al");
            fail();
        } catch (final AmbiguousOptionException e) {
            assertEquals("--al", e.getOption());
            assertEquals(Arrays.asList("alpha", "alphabet"), e.getMatchingOptions());
            assertEquals("Ambiguous option: '--al'  (could be: 'alpha', 'alphabet')", e.getMessage());
        }
        try {
            parse("--al=x");
            fail();
        } catch (final AmbiguousOptionException e) {
            assertEquals("--al", e.getOption());
        }
        try {
            parse("--zz=x");
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("--zz=x", e.getOption());
        }
    }

    @Test
    public void unknownTokensStopTheParseWhenAsked() throws ParseException {
        final CommandLine cmd = new DefaultParser().parse(options, new String[] {"-a", "-z", "-b"}, true);
        assertTrue(cmd.hasOption("a"));
        assertEquals(Arrays.asList("-z", "-b"), cmd.getArgList());
        final CommandLine cmd2 = new DefaultParser().parse(options, new String[] {"-abz", "-b"}, true);
        assertEquals(Arrays.asList("z", "-b"), cmd2.getArgList());
        final CommandLine cmd3 = new DefaultParser().parse(options, new String[] {"x", "-a"}, true);
        assertFalse(cmd3.hasOption("a"));
        assertEquals(Arrays.asList("x", "-a"), cmd3.getArgList());
        assertEquals(Arrays.asList("-", "x"), parse("-", "x").getArgList());
    }

    @Test
    public void defaultsFillWhatTheCommandLineLacks() throws ParseException {
        final Properties p = new Properties();
        p.setProperty("f", "fromdefault");
        p.setProperty("a", "true");
        p.setProperty("b", "no");
        final CommandLine cmd = new DefaultParser().parse(options, new String[] {"-f", "given"}, p);
        assertEquals("given", cmd.getOptionValue("f"));
        assertTrue(cmd.hasOption("a"));
        assertFalse(cmd.hasOption("b"));
        final CommandLine cmd2 = new DefaultParser().parse(options, new String[0], p);
        assertEquals("fromdefault", cmd2.getOptionValue("f"));
    }

    @Test
    public void aDefaultEndsTheValuesOfTheLastOption() throws ParseException {
        final Properties p = new Properties();
        p.setProperty("a", "yes");
        final CommandLine cmd = new DefaultParser().parse(options, new String[] {"-o"}, p);
        assertTrue(cmd.hasOption("o"));
        assertTrue(cmd.hasOption("a"));
        assertEquals(0, cmd.getArgs().length);
    }

    @Test
    public void requiredOptionsAndGroups() throws ParseException {
        final OptionGroup group = new OptionGroup().addOption(new Option("x", "x")).addOption(new Option("y", "y"));
        group.setRequired(true);
        final Options o = new Options().addOption(Option.builder("r").required().build()).addOptionGroup(group);
        try {
            new DefaultParser().parse(o, new String[] {"-x"});
            fail();
        } catch (final MissingOptionException e) {
            assertEquals(Arrays.asList("r"), e.getMissingOptions());
        }
        try {
            new DefaultParser().parse(o, new String[] {"-r", "-x", "-y"});
            fail();
        } catch (final AlreadySelectedException e) {
            assertEquals("y", e.getOption().getOpt());
        }
        assertTrue(new DefaultParser().parse(o, new String[] {"-r", "-y"}).hasOption("y"));
    }

    /** A long name that starts with "-" matches but cannot be looked up again (1.4 fails the same way). */
    @Test(expected = NullPointerException.class)
    public void aLongNameStartingWithHyphenIsNotSilentlyDropped() throws ParseException {
        new DefaultParser().parse(new Options().addOption(new Option("f", "-z", true, "")), new String[] {"---z", "x"});
    }

    @Test(expected = NullPointerException.class)
    public void aLongNameStartingWithHyphenAndAValueIsNotSilentlyDropped() throws ParseException {
        new DefaultParser().parse(new Options().addOption(new Option("f", "-z", true, "")), new String[] {"---z=v"});
    }

    @Test
    public void anUnknownShortNameWithAValueIsUnrecognized() throws ParseException {
        try {
            parse("-z=x");
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-z=x", e.getOption());
        }
    }
}
