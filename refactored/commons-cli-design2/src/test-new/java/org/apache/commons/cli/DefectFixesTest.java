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
import static org.junit.Assert.fail;

import java.util.Arrays;

import org.junit.Test;

/**
 * 1.4 defects fixed on purpose (README.md, "Behaviour"). These tests fail on 1.4.
 */
public class DefectFixesTest {
    @Test
    @SuppressWarnings("deprecation")
    public void aPosixParserKeepsNoStateBetweenParses() throws ParseException {
        // 1.4 keeps the last option of the previous parse, and so bursts "-ab" here
        final Options o = new Options().addOption("f", true, "").addOption("a", false, "").addOption("b", false, "");
        final PosixParser p = new PosixParser();
        p.parse(o, new String[] {"-f", "v"});
        assertEquals(Arrays.asList("foo", "-ab"), p.parse(o, new String[] {"foo", "-ab"}, true).getArgList());
    }

    @Test
    public void aTokenWithAnEmptyNameIsUnrecognized() throws ParseException {
        // 1.4 throws StringIndexOutOfBoundsException
        try {
            new DefaultParser().parse(new Options().addOption("a", false, ""), new String[] {"-=x"});
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-=x", e.getOption());
        }
    }

    @Test
    public void aTokenWithAnEmptyNameIsUnrecognizedEvenWithAnOptionNamedEmpty() throws ParseException {
        // 1.4 throws StringIndexOutOfBoundsException
        try {
            new DefaultParser().parse(new Options().addOption(new Option("", true, "")), new String[] {"-=x"});
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-=x", e.getOption());
        }
    }

    @Test
    public void aTokenWithAnEmptyNameIsAnArgumentWhenStoppingAtNonOptions() throws ParseException {
        // 1.4 throws StringIndexOutOfBoundsException
        final CommandLine cmd = new DefaultParser().parse(new Options().addOption("a", false, ""),
                new String[] {"-=x", "-a"}, true);
        assertEquals(Arrays.asList("-=x", "-a"), cmd.getArgList());
    }

    @Test
    public void aLongNameThatStartsWithAHyphenIsUnrecognized() throws ParseException {
        // 1.4 finds the name but cannot look it up again, and throws NullPointerException
        for (final String token : new String[] {"---z", "---z=v"}) {
            try {
                new DefaultParser().parse(new Options().addOption(new Option("f", "-z", true, "")), new String[] {token});
                fail();
            } catch (final UnrecognizedOptionException e) {
                assertEquals(token, e.getOption());
            }
        }
    }
}
