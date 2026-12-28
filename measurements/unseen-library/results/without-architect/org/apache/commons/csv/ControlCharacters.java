/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.csv;

import static org.apache.commons.csv.Constants.BACKSPACE;
import static org.apache.commons.csv.Constants.CR;
import static org.apache.commons.csv.Constants.FF;
import static org.apache.commons.csv.Constants.LF;
import static org.apache.commons.csv.Constants.SP;
import static org.apache.commons.csv.Constants.TAB;

/**
 * Knows the control characters that matter in CSV data: which of them break a line, which are blank, and which letters
 * stand for them in an escape sequence such as {@code \n}.
 */
final class ControlCharacters {

    /** The control characters that can be written as an escaped letter. */
    private static final String CHARACTERS = String.valueOf(new char[] {CR, LF, TAB, BACKSPACE, FF});

    /** The letters for {@link #CHARACTERS}, in the same order. */
    private static final String LETTERS = "rntbf";

    private ControlCharacters() {
        // not meant to be instantiated
    }

    /**
     * Tells whether a character breaks a line.
     *
     * @param ch
     *            the character to check, or a negative value if there is none
     * @return {@code true} if the character is a CR or a LF
     */
    static boolean isLineBreak(final int ch) {
        return ch == LF || ch == CR;
    }

    /**
     * Tells whether a character is blank in the sense of {@link String#trim()}: the space and all control characters.
     *
     * @param ch
     *            the character to check
     * @return {@code true} if trimming removes the character
     */
    static boolean isBlank(final int ch) {
        return ch <= SP;
    }

    /**
     * Tells whether there is a letter that stands for a character.
     *
     * @param ch
     *            the character to check
     * @return {@code true} if the character is a control character with a letter
     */
    static boolean hasLetter(final int ch) {
        return CHARACTERS.indexOf(ch) >= 0;
    }

    /**
     * Translates a control character to the letter that stands for it.
     *
     * @param ch
     *            the character to translate
     * @return the letter, or the character itself if no letter stands for it
     */
    static char toLetter(final char ch) {
        return translate(ch, CHARACTERS, LETTERS);
    }

    /**
     * Translates a letter to the control character it stands for.
     *
     * @param ch
     *            the character to translate
     * @return the control character, or the character itself if it does not stand for one
     */
    static char fromLetter(final char ch) {
        return translate(ch, LETTERS, CHARACTERS);
    }

    private static char translate(final char ch, final String from, final String to) {
        final int index = from.indexOf(ch);
        return index < 0 ? ch : to.charAt(index);
    }
}
