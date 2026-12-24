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
import static org.junit.Assert.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.Test;

/** The help formatter's output, as the public API shows it (true of 1.4 as well). */
public class HelpBehaviourTest {
    private static final String NL = System.getProperty("line.separator");

    private final Options options = new Options()
            .addOption("a", "alpha", false, "the first letter of the alphabet")
            .addOption(Option.builder("b").build())
            .addOption(Option.builder().longOpt("file").hasArg().argName("path").desc("a file").build());

    @Test
    public void renderOptionsPadsTheLeftColumnAndWrapsDescriptions() {
        final HelpFormatter f = new HelpFormatter();
        final StringBuffer sb = new StringBuffer();
        assertSame(sb, f.renderOptions(sb, 30, options, 1, 2));
        assertEquals(" -a,--alpha        the first" + NL
                + "                   letter of" + NL
                + "                   the" + NL
                + "                   alphabet" + NL
                + " -b" + NL
                + "    --file <path>  a file", sb.toString());
    }

    @Test
    public void argumentNamesInTheLeftColumn() {
        final Options o = new Options()
                .addOption(Option.builder("e").hasArg().argName("").build())
                .addOption(Option.builder("g").longOpt("gee").hasArg().argName("").build())
                .addOption(Option.builder("s").hasArg().build())
                .addOption(Option.builder("l").longOpt("ell").hasArg().build());
        final HelpFormatter f = new HelpFormatter();
        f.setNewLine("\n");
        f.setLongOptSeparator("=");
        assertEquals(" -e\n -g,--gee\n -l,--ell=<arg>\n -s <arg>", f.renderOptions(new StringBuffer(), 80, o, 1, 2).toString());
    }

    @Test
    public void theSeparatorIsTheFieldNotAnOverriddenGetterAndPaddingIsAskedOnlyWhereNeeded() {
        final HelpFormatter f = new HelpFormatter() {
            @Override
            public String getLongOptSeparator() {
                return "=";
            }

            @Override
            protected String createPadding(final int len) {
                return len == 0 ? "|" : super.createPadding(len);
            }
        };
        f.setNewLine("\n");
        final Options o = new Options().addOption(Option.builder().longOpt("file").hasArg().desc("input").build());
        final StringWriter out = new StringWriter();
        f.printUsage(new PrintWriter(out), 80, "app", o);
        assertEquals("usage: app [--file <arg>]" + NL, out.toString());
        assertEquals("|   --file <arg>   input", f.renderOptions(new StringBuffer(), 80, o, 0, 3).toString());
    }

    @Test
    public void usageShowsAGroupOnceInComparatorOrder() {
        final OptionGroup group = new OptionGroup().addOption(new Option("y", "y")).addOption(new Option("x", "x"));
        final Options o = new Options().addOption("a", false, "").addOptionGroup(group).addOption("z", false, "");
        final StringWriter out = new StringWriter();
        new HelpFormatter().printUsage(new PrintWriter(out), 80, "app", o);
        // 1.4 leaves a double blank where the group's second option would have come
        assertEquals("usage: app [-a] [-x | -y]  [-z]" + NL, out.toString());
        group.setRequired(true);
        final StringWriter required = new StringWriter();
        final HelpFormatter unsorted = new HelpFormatter();
        unsorted.setOptionComparator(null);
        unsorted.printUsage(new PrintWriter(required), 80, "app", new Options().addOptionGroup(group));
        assertEquals("usage: app -y | -x" + NL, required.toString());
    }

    @Test
    public void renderOptionsWithoutAComparatorKeepsTheOrderOfDeclaration() {
        final HelpFormatter f = new HelpFormatter();
        f.setOptionComparator(null);
        final Options o = new Options().addOption("z", false, "zed").addOption("y", false, "why");
        assertEquals(" -z  zed" + NL + " -y  why", f.renderOptions(new StringBuffer(), 80, o, 1, 2).toString());
    }

    @Test
    public void renderWrappedTextReturnsTheBuffer() {
        final StringBuffer sb = new StringBuffer();
        assertSame(sb, new HelpFormatter().renderWrappedText(sb, 10, 2, "aaaa bbbb cccc"));
        assertEquals("aaaa bbbb" + NL + "  cccc", sb.toString());
    }

    @Test
    public void headerAndFooterKeepTheirLines() {
        final StringWriter out = new StringWriter();
        new HelpFormatter().printHelp(new PrintWriter(out), 40, "app", "head\n\n  indented\r\n", new Options(),
                1, 2, "foot\rnote", false);
        assertEquals("usage: app" + NL + "head" + NL + NL + "  indented" + NL + NL + "foot" + NL + "note" + NL,
                out.toString());
    }

    @Test
    public void printHelpToStandardOutput() {
        final PrintStream old = System.out;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bytes));
        try {
            final HelpFormatter f = new HelpFormatter();
            f.setWidth(40);
            f.printHelp("app", new Options().addOption("a", false, "x"));
            f.printHelp("app", new Options().addOption("a", false, "x"), true);
            f.printHelp("app", "H", new Options(), "F");
            f.printHelp("app", "H", new Options(), "F", true);
            f.printHelp(30, "app", "H", new Options(), "F");
            f.printHelp(30, "app", "H", new Options(), "F", false);
        } finally {
            System.setOut(old);
        }
        assertEquals("usage: app" + NL + " -a   x" + NL
                + "usage: app [-a]" + NL + " -a   x" + NL
                + "usage: app" + NL + "H" + NL + NL + "F" + NL
                + "usage: app" + NL + "H" + NL + NL + "F" + NL
                + "usage: app" + NL + "H" + NL + NL + "F" + NL
                + "usage: app" + NL + "H" + NL + NL + "F" + NL, bytes.toString());
    }
}
