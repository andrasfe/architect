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
public class DefaultParserTokenRulesTest {
    private final Options options = new Options()
            .addOption("a", "alpha", false, "")
            .addOption("f", "file", true, "")
            .addOption(Option.builder("D").hasArgs().valueSeparator().build())
            .addOption(Option.builder("P").numberOfArgs(2).build())
            .addOption(Option.builder("S").numberOfArgs(1).build());

    @Test
    public void plainWordsAndLoneHyphensAreArguments() {
        assertTrue(DefaultParser.isArgument(options, "word"));
        assertTrue(DefaultParser.isArgument(options, "-"));
        assertTrue(DefaultParser.isArgument(options, "-z"));
        assertTrue(DefaultParser.isArgument(options, "--zeta"));
    }

    @Test
    public void numbersAreArgumentsEvenWhenTheyLookLikeOptions() {
        final Options digits = new Options().addOption("1", false, "");
        assertTrue(DefaultParser.isArgument(digits, "-1"));
        assertTrue(DefaultParser.isArgument(digits, "-1.5"));
    }

    @Test
    public void longNamesAndTheirPrefixesAreOptions() {
        assertFalse(DefaultParser.isArgument(options, "--alpha"));
        assertFalse(DefaultParser.isArgument(options, "--al"));
        assertFalse(DefaultParser.isArgument(options, "--file=x"));
        assertFalse(DefaultParser.isArgument(options, "-alpha"));
        assertTrue(DefaultParser.isArgument(options, "--alphabet"));
    }

    @Test
    public void aLongNameWithItsValueAttachedIsAnOptionWithOneHyphenOnly() {
        assertFalse(DefaultParser.isArgument(options, "-filename"));
        final Options longOnly = new Options().addOption(Option.builder().longOpt("file").hasArg().build());
        assertFalse(DefaultParser.isArgument(longOnly, "-filename"));
        assertTrue(DefaultParser.isArgument(longOnly, "--filename"));
    }

    @Test
    public void shortNamesAndShortNamesWithValuesAreOptions() {
        assertFalse(DefaultParser.isArgument(options, "-a"));
        assertFalse(DefaultParser.isArgument(options, "-fvalue"));
        assertFalse(DefaultParser.isArgument(options, "-f=value"));
        assertFalse(DefaultParser.isArgument(options, "-Dkey=value"));
        // "-=value": the empty name before '=' is a prefix of every long name
        assertFalse(DefaultParser.isArgument(options, "-=value"));
    }

    @Test
    public void aMultiCharacterShortNameBeforeAnEqualsSignIsAnOption() {
        final Options o = new Options().addOption(Option.builder("abc").hasArg().build());
        assertFalse(DefaultParser.isArgument(o, "-abc=x"));
        assertTrue(DefaultParser.isArgument(o, "-xbc=x"));
    }

    @Test
    public void anEmptyNameIsNoOptionWhenThereAreNoLongNames() {
        assertTrue(DefaultParser.isArgument(new Options().addOption("a", false, ""), "-=x"));
    }

    @Test
    public void longPrefixIsTheLongestLongNameLeavingAtLeastTwoCharacters() {
        final Options o = new Options()
                .addOption(Option.builder().longOpt("ab").build())
                .addOption(Option.builder().longOpt("abc").build())
                .addOption(Option.builder().longOpt("abcd").build());
        assertEquals("ab", DefaultParser.longPrefix(o, "abcd"));
        assertEquals("abc", DefaultParser.longPrefix(o, "abcdx"));
        assertEquals("abcd", DefaultParser.longPrefix(o, "--abcdxy"));
        assertNull(DefaultParser.longPrefix(o, "abc"));
        assertNull(DefaultParser.longPrefix(o, "-ab"));
        assertNull(DefaultParser.longPrefix(new Options().addOption(Option.builder().longOpt("a").build()), "axx"));
    }

    @Test
    public void javaPropertiesAreOptionsTakingTwoOrMoreValues() {
        assertTrue(DefaultParser.isJavaProperty(options, "Dk=v"));
        assertTrue(DefaultParser.isJavaProperty(options, "Pk=v"));
        assertFalse(DefaultParser.isJavaProperty(options, "Sk=v"));
        assertFalse(DefaultParser.isJavaProperty(options, "fk=v"));
        assertFalse(DefaultParser.isJavaProperty(options, "Xk=v"));
    }
}
