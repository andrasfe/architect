package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** The text-wrapping part of the help formatter. */
public class WrapTest {
    @Test
    public void textThatFitsIsOnlyTrimmed() {
        assertEquals("ab", Wrap.wrap("ab  ", 10, 2, "\n"));
    }

    @Test
    public void breaksAtTheLastBlankAndIndentsLaterLines() {
        assertEquals("aaa bbb\n  ccc\n  ddd\n  eee", Wrap.wrap("aaa bbb ccc ddd eee", 8, 2, "\n"));
        assertEquals("aaa bbb\n  ccc ddd\n  eee", Wrap.wrap("aaa bbb ccc ddd eee", 9, 2, "\n"));
    }

    @Test
    public void aTabStopNotBelowTheWidthIndentsByOne() {
        assertEquals("aaa\n bbb\n ccc", Wrap.wrap("aaa bbb ccc", 4, 4, "\n"));
    }

    @Test
    public void aWordLongerThanALineIsCut() {
        assertEquals("abcd\n  efgh\n  ijkl\n  mno", Wrap.wrap("abcd efghijklmno", 6, 2, "\n"));
    }

    @Test
    public void wrapPosBreaksAfterANewLineOrATabWithinTheWidth() {
        assertEquals(3, Wrap.wrapPos("ab\ncdefgh", 5, 0));
        assertEquals(3, Wrap.wrapPos("ab\tcdefgh", 5, 0));
        assertEquals(5, Wrap.wrapPos("abcd\n", 5, 0));
    }

    @Test
    public void wrapPosIgnoresANewLineOrATabBeyondTheWidth() {
        assertEquals(4, Wrap.wrapPos("abcdefgh\nij", 4, 0));
        assertEquals(4, Wrap.wrapPos("abcdefgh\tij", 4, 0));
    }

    @Test
    public void wrapPosIsMinusOneWhenTheRestFits() {
        assertEquals(-1, Wrap.wrapPos("abc", 3, 0));
        assertEquals(-1, Wrap.wrapPos("abcd", 2, 2));
    }

    @Test
    public void wrapPosBreaksAtTheLastBlankAfterTheStart() {
        assertEquals(2, Wrap.wrapPos("ab cd ef", 4, 0));
        assertEquals(5, Wrap.wrapPos("ab cd\ref", 5, 0));
        assertEquals(6, Wrap.wrapPos("xx abc defgh", 4, 3));
        assertEquals(6, Wrap.wrapPos("xx abc\ndefgh", 4, 3));
    }

    @Test
    public void wrapPosCutsWhenTheOnlyBlankIsAtTheStart() {
        assertEquals(3, Wrap.wrapPos(" abcdefgh", 3, 0));
        assertEquals(4, Wrap.wrapPos("abcdefgh", 4, 0));
    }

    @Test
    public void padAndRtrim() {
        assertEquals("", Wrap.pad(0));
        assertEquals("   ", Wrap.pad(3));
        assertNull(Wrap.rtrim(null));
        assertEquals("", Wrap.rtrim(""));
        assertEquals("", Wrap.rtrim(" \t "));
        assertEquals(" a", Wrap.rtrim(" a \n"));
    }
}
