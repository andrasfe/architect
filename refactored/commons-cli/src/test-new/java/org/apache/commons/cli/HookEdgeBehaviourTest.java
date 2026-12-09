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

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/**
 * Hooks that do unusual things: throw a checked exception they do not declare, or start another
 * parse on the same parser while one is running (true of 1.4 as well).
 */
@SuppressWarnings("deprecation") // PosixParser is part of the API under test
public class HookEdgeBehaviourTest {
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(final Throwable t) throws T {
        throw (T) t;
    }

    @Test
    public void anUndeclaredIOExceptionFromAHookEndsTheWrappedBlockQuietly() {
        final HelpFormatter formatter = new HelpFormatter() {
            private int calls;

            @Override
            protected String rtrim(final String s) {
                if (++calls == 2) {
                    HookEdgeBehaviourTest.<RuntimeException>sneakyThrow(new IOException("boom"));
                }
                return super.rtrim(s);
            }
        };
        final StringWriter out = new StringWriter();
        final PrintWriter pw = new PrintWriter(out);
        formatter.printWrapped(pw, 80, "first\nsecond\nthird");
        pw.flush();
        assertEquals("first" + formatter.getNewLine() + formatter.getNewLine(), out.toString());
    }

    @Test(expected = UnrecognizedOptionException.class)
    public void posixParserReadsTheOptionsItWasGivenEvenWhenABurstStartsAnotherParse()
            throws ParseException {
        final Options outer = new Options().addOption("a", false, "").addOption("b", false, "");
        final Options alt = new Options().addOption("a", false, "").addOption("b", false, "")
                .addOption(Option.builder().longOpt("foo").hasArg().build());
        final PosixParser parser = new PosixParser() {
            private boolean nested;

            @Override
            protected void burstToken(final String token, final boolean stopAtNonOption) {
                if (!nested) {
                    nested = true;
                    try {
                        parse(alt, new String[0]);
                    } catch (final ParseException e) {
                        throw new IllegalStateException(e);
                    }
                }
                super.burstToken(token, stopAtNonOption);
            }
        };
        parser.parse(outer, new String[] {"-ab", "--foo=1"});
    }

    @Test
    public void anUnknownLongOptionIsTheParsersCurrentToken() throws ParseException {
        final DefaultParser parser = new DefaultParser();
        final Options inner = new Options().addOption("q", false, "");
        final Options options = new Options() {
            private static final long serialVersionUID = 1L;
            private boolean nested;

            @Override
            public List<String> getMatchingOptions(final String opt) {
                if (!nested && "--zz".equals(opt)) {
                    nested = true;
                    try {
                        parser.parse(inner, new String[] {"-q", "tail"}, true);
                    } catch (final ParseException e) {
                        throw new IllegalStateException(e);
                    }
                }
                return super.getMatchingOptions(opt);
            }
        };
        assertEquals(Arrays.asList("tail", "tail"), parser.parse(options, new String[] {"--zz"}, true).getArgList());
    }
}
