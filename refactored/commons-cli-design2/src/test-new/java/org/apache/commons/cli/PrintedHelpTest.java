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

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.Test;

/** What the overloads of printHelp without a PrintWriter print to System.out; the expected texts are 1.4's. */
public class PrintedHelpTest {
    private static final String NL = System.getProperty("line.separator");

    private static final String TABLE = " -a,--all           all" + NL + " -f,--file <path>   read it" + NL;

    private static final String AUTO = "usage: app [-a] -f <path>" + NL;

    private static Options options() {
        return new Options().addOption("a", "all", false, "all").addOption(
                Option.builder("f").longOpt("file").hasArg().argName("path").desc("read it").required().build());
    }

    private static String printed(final Runnable print) {
        final PrintStream out = System.out;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bytes, true));
        try {
            print.run();
        } finally {
            System.setOut(out);
        }
        return bytes.toString();
    }

    @Test
    public void syntaxOnly() {
        assertEquals("usage: app" + NL + TABLE, printed(() -> new HelpFormatter().printHelp("app", options())));
        assertEquals("usage: app" + NL + TABLE, printed(() -> new HelpFormatter().printHelp("app", options(), false)));
        assertEquals(AUTO + TABLE, printed(() -> new HelpFormatter().printHelp("app", options(), true)));
    }

    @Test
    public void headerAndFooter() {
        assertEquals("usage: app" + NL + "head" + NL + TABLE + "foot" + NL,
                printed(() -> new HelpFormatter().printHelp("app", "head", options(), "foot")));
        assertEquals(AUTO + "head" + NL + TABLE + "foot" + NL,
                printed(() -> new HelpFormatter().printHelp("app", "head", options(), "foot", true)));
    }

    @Test
    public void width() {
        final String text = "a header" + NL + "of words" + NL + NL;
        assertEquals("usage: app" + NL + text,
                printed(() -> new HelpFormatter().printHelp(10, "app", "a header of words", new Options(), null)));
        // the generated usage ends in a space, which 1.4 wraps onto an indented line of its own
        assertEquals("usage: app" + NL + "       " + NL + text,
                printed(() -> new HelpFormatter().printHelp(10, "app", "a header of words", new Options(), null, true)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void noSyntax() {
        new HelpFormatter().printHelp("", options());
    }
}
