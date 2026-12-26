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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** How the default parser reads one token against the Options. */
public class TokenTest {
    private final Options options = new Options()
            .addOption("a", "alpha", false, "")
            .addOption("f", "file", true, "")
            .addOption(Option.builder("D").hasArgs().valueSeparator().build())
            .addOption(Option.builder("P").numberOfArgs(2).build())
            .addOption(Option.builder("S").numberOfArgs(1).build());

    @Test
    public void plainWordsAndLoneHyphensAreArguments() {
        assertTrue(new Token(options, "word").isArgument());
        assertTrue(new Token(options, "-").isArgument());
        assertTrue(new Token(options, "-z").isArgument());
        assertTrue(new Token(options, "--zeta").isArgument());
    }

    @Test
    public void numbersAreArgumentsEvenWhenTheyLookLikeOptions() {
        final Options digits = new Options().addOption("1", false, "");
        assertTrue(new Token(digits, "-1").isArgument());
        assertTrue(new Token(digits, "-1.5").isArgument());
    }

    @Test
    public void longNamesAndTheirPrefixesAreOptions() {
        assertFalse(new Token(options, "--alpha").isArgument());
        assertFalse(new Token(options, "--al").isArgument());
        assertFalse(new Token(options, "--file=x").isArgument());
        assertFalse(new Token(options, "-alpha").isArgument());
        assertTrue(new Token(options, "--alphabet").isArgument());
    }

    @Test
    public void aLongNameWithItsValueAttachedIsAnOptionWithOneHyphenOnly() {
        assertFalse(new Token(options, "-filename").isArgument());
        final Options longOnly = new Options().addOption(Option.builder().longOpt("file").hasArg().build());
        assertFalse(new Token(longOnly, "-filename").isArgument());
        assertTrue(new Token(longOnly, "--filename").isArgument());
    }

    @Test
    public void shortNamesAndShortNamesWithValuesAreOptions() {
        assertFalse(new Token(options, "-a").isArgument());
        assertFalse(new Token(options, "-fvalue").isArgument());
        assertFalse(new Token(options, "-f=value").isArgument());
        assertFalse(new Token(options, "-Dkey=value").isArgument());
        // "-=value": the empty name before '=' is a prefix of every long name
        assertFalse(new Token(options, "-=value").isArgument());
    }

    @Test
    public void aMultiCharacterShortNameBeforeAnEqualsSignIsAnOption() {
        final Options o = new Options().addOption(Option.builder("abc").hasArg().build());
        assertFalse(new Token(o, "-abc=x").isArgument());
        assertTrue(new Token(o, "-xbc=x").isArgument());
    }

    @Test
    public void anEmptyNameIsNoOptionWhenThereAreNoLongNames() {
        assertTrue(new Token(new Options().addOption("a", false, ""), "-=x").isArgument());
    }

    private static Option read(final Options options, final String token) throws ParseException {
        final Match match = new Token(options, token).match();
        final Option option = (Option) match.getOption().clone();
        match.addValuesTo(option);
        return option;
    }

    @Test
    public void theLongestLongNameThatLeavesTwoCharactersEndsBeforeItsValue() throws ParseException {
        final Options o = new Options();
        for (final String name : new String[] {"ab", "abc", "abcd"}) {
            o.addOption(Option.builder().longOpt(name).hasArg().build());
        }
        assertEquals("abcd", read(o, "-abcdxy").getLongOpt());
        assertEquals("xy", read(o, "-abcdxy").getValue());
        assertEquals("abc", read(o, "-abcxy").getLongOpt());
    }

    @Test
    public void onlyOptionsWithTwoOrMoreValuesTakeProperties() throws ParseException {
        assertEquals("k", read(options, "-Dk=v").getValue(0));
        assertEquals("v", read(options, "-Pk=v").getValue(1));
        assertNull(new Token(options, "-Xk=v").match());
        assertNull(new Token(options, "-Sk=v").match());
    }

    @Test
    public void aTokenOfSeveralShortOptionsIsNoOptionItself() throws ParseException {
        final Token cluster = new Token(options, "-aafx");
        assertNull(cluster.match());
        assertTrue(cluster.isClusterLike());
    }

    private void assertCluster(final String token, final int size, final String rest) {
        final Cluster cluster = new Cluster(options, token);
        assertEquals(token, size, cluster.getMatches().size());
        assertEquals(token, size, cluster.getNames().length());
        assertEquals(token, rest, cluster.getRest());
    }

    @Test
    public void severalShortOptionsInOneEndAtAValueOrAnUnknownName() {
        assertCluster("-aafx", 3, "x");
        assertCluster("-axf", 1, "xf");
        assertCluster("-xa", 0, "xa");
        assertCluster("-aa", 2, "");
        assertCluster("-", 0, "");
        assertEquals("aaf", new Cluster(options, "-aafx").getNames());
        assertTrue(new Cluster(options, "-aafx").isValueNext());
        assertFalse(new Cluster(options, "-axf").isValueNext());
        assertFalse(new Cluster(options, "-xa").isValueNext());
    }
}
