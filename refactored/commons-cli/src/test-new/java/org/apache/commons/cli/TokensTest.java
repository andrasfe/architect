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
public class TokensTest {
    private final Options options = new Options()
            .addOption("a", "alpha", false, "")
            .addOption("f", "file", true, "")
            .addOption(Option.builder("D").hasArgs().valueSeparator().build())
            .addOption(Option.builder("P").numberOfArgs(2).build())
            .addOption(Option.builder("S").numberOfArgs(1).build());

    @Test
    public void plainWordsAndLoneHyphensAreArguments() {
        assertTrue(Tokens.isArgument(options, "word"));
        assertTrue(Tokens.isArgument(options, "-"));
        assertTrue(Tokens.isArgument(options, "-z"));
        assertTrue(Tokens.isArgument(options, "--zeta"));
    }

    @Test
    public void numbersAreArgumentsEvenWhenTheyLookLikeOptions() {
        final Options digits = new Options().addOption("1", false, "");
        assertTrue(Tokens.isArgument(digits, "-1"));
        assertTrue(Tokens.isArgument(digits, "-1.5"));
    }

    @Test
    public void longNamesAndTheirPrefixesAreOptions() {
        assertFalse(Tokens.isArgument(options, "--alpha"));
        assertFalse(Tokens.isArgument(options, "--al"));
        assertFalse(Tokens.isArgument(options, "--file=x"));
        assertFalse(Tokens.isArgument(options, "-alpha"));
        assertTrue(Tokens.isArgument(options, "--alphabet"));
    }

    @Test
    public void aLongNameWithItsValueAttachedIsAnOptionWithOneHyphenOnly() {
        assertFalse(Tokens.isArgument(options, "-filename"));
        final Options longOnly = new Options().addOption(Option.builder().longOpt("file").hasArg().build());
        assertFalse(Tokens.isArgument(longOnly, "-filename"));
        assertTrue(Tokens.isArgument(longOnly, "--filename"));
    }

    @Test
    public void shortNamesAndShortNamesWithValuesAreOptions() {
        assertFalse(Tokens.isArgument(options, "-a"));
        assertFalse(Tokens.isArgument(options, "-fvalue"));
        assertFalse(Tokens.isArgument(options, "-f=value"));
        assertFalse(Tokens.isArgument(options, "-Dkey=value"));
        // "-=value": the empty name before '=' is a prefix of every long name
        assertFalse(Tokens.isArgument(options, "-=value"));
    }

    @Test
    public void aMultiCharacterShortNameBeforeAnEqualsSignIsAnOption() {
        final Options o = new Options().addOption(Option.builder("abc").hasArg().build());
        assertFalse(Tokens.isArgument(o, "-abc=x"));
        assertTrue(Tokens.isArgument(o, "-xbc=x"));
    }

    @Test
    public void anEmptyNameIsNoOptionWhenThereAreNoLongNames() {
        assertTrue(Tokens.isArgument(new Options().addOption("a", false, ""), "-=x"));
    }

    @Test
    public void longPrefixIsTheLongestLongNameLeavingAtLeastTwoCharacters() {
        final Options o = new Options()
                .addOption(Option.builder().longOpt("ab").build())
                .addOption(Option.builder().longOpt("abc").build())
                .addOption(Option.builder().longOpt("abcd").build());
        assertEquals("ab", Tokens.longPrefix(o, "abcd"));
        assertEquals("abc", Tokens.longPrefix(o, "abcdx"));
        assertEquals("abcd", Tokens.longPrefix(o, "--abcdxy"));
        assertNull(Tokens.longPrefix(o, "abc"));
        assertNull(Tokens.longPrefix(o, "-ab"));
        assertNull(Tokens.longPrefix(new Options().addOption(Option.builder().longOpt("a").build()), "axx"));
    }

    @Test
    public void javaPropertiesAreOptionsTakingTwoOrMoreValues() {
        assertTrue(Tokens.isJavaProperty(options, "Dk=v"));
        assertTrue(Tokens.isJavaProperty(options, "Pk=v"));
        assertFalse(Tokens.isJavaProperty(options, "Sk=v"));
        assertFalse(Tokens.isJavaProperty(options, "fk=v"));
        assertFalse(Tokens.isJavaProperty(options, "Xk=v"));
    }
}
