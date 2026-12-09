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
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** How the help formatter wraps text, through its protected methods, which a subclass may
 *  override (true of 1.4 as well). */
public class WrappingBehaviourTest {
    private static final HelpFormatter F = new HelpFormatter();

    static {
        F.setNewLine("\n");
    }

    private static String wrap(final String text, final int width, final int tab) {
        return F.renderWrappedText(new StringBuffer(), width, tab, text).toString();
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void aNegativeStartFailsAsIn14() {
        F.findWrapPos("abcdef", 3, -1);
    }

    @Test
    public void anOverriddenWrapPositionIsUsed() {
        final HelpFormatter halves = new HelpFormatter() {
            @Override
            protected int findWrapPos(final String text, final int width, final int startPos) {
                return super.findWrapPos(text, width / 2, startPos);
            }
        };
        halves.setNewLine("\n");
        assertEquals("aaa\n  bbb cc\n  c", halves.renderWrappedText(new StringBuffer(), 8, 2, "aaa bbb ccc").toString());
    }

    @Test
    public void textThatFitsIsOnlyTrimmed() {
        assertEquals("ab", wrap("ab  ", 10, 2));
    }

    @Test
    public void breaksAtTheLastBlankAndIndentsLaterLines() {
        assertEquals("aaa bbb\n  ccc\n  ddd\n  eee", wrap("aaa bbb ccc ddd eee", 8, 2));
        assertEquals("aaa bbb\n  ccc ddd\n  eee", wrap("aaa bbb ccc ddd eee", 9, 2));
    }

    @Test
    public void aTabStopNotBelowTheWidthIndentsByOne() {
        assertEquals("aaa\n bbb\n ccc", wrap("aaa bbb ccc", 4, 4));
    }

    @Test
    public void aWordLongerThanALineIsCut() {
        assertEquals("abcd\n  efgh\n  ijkl\n  mno", wrap("abcd efghijklmno", 6, 2));
    }

    @Test
    public void wrapPosBreaksAfterANewLineOrATabWithinTheWidth() {
        assertEquals(3, F.findWrapPos("ab\ncdefgh", 5, 0));
        assertEquals(3, F.findWrapPos("ab\tcdefgh", 5, 0));
        assertEquals(5, F.findWrapPos("abcd\n", 5, 0));
    }

    @Test
    public void wrapPosIgnoresANewLineOrATabBeyondTheWidth() {
        assertEquals(4, F.findWrapPos("abcdefgh\nij", 4, 0));
        assertEquals(4, F.findWrapPos("abcdefgh\tij", 4, 0));
    }

    @Test
    public void wrapPosIsMinusOneWhenTheRestFits() {
        assertEquals(-1, F.findWrapPos("abc", 3, 0));
        assertEquals(-1, F.findWrapPos("abcd", 2, 2));
    }

    @Test
    public void wrapPosBreaksAtTheLastBlankAfterTheStart() {
        assertEquals(2, F.findWrapPos("ab cd ef", 4, 0));
        assertEquals(5, F.findWrapPos("ab cd\ref", 5, 0));
        assertEquals(6, F.findWrapPos("xx abc defgh", 4, 3));
        assertEquals(6, F.findWrapPos("xx abc\ndefgh", 4, 3));
    }

    @Test
    public void wrapPosCutsWhenTheOnlyBlankIsAtTheStart() {
        assertEquals(3, F.findWrapPos(" abcdefgh", 3, 0));
        assertEquals(4, F.findWrapPos("abcdefgh", 4, 0));
    }

    @Test
    public void paddingAndTrimming() {
        assertEquals("", F.createPadding(0));
        assertEquals("   ", F.createPadding(3));
        assertNull(F.rtrim(null));
        assertEquals("", F.rtrim(""));
        assertEquals("", F.rtrim(" \t "));
        assertEquals(" a", F.rtrim(" a \n"));
    }
}
