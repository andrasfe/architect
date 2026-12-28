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

/**
 * The letters that stand for control characters after an escape character, such as the n of {@code \n}. Reading and
 * writing share this one table.
 */
final class EscapeSequences {

    /** The letters, each at the index of its control character in {@link #CONTROLS}. */
    private static final String LETTERS = "rntbf";

    /** The control characters. */
    private static final String CONTROLS = "\r\n\t\b\f";

    private EscapeSequences() {
        // only static methods
    }

    /**
     * Tells whether a character is a letter that stands for a control character.
     *
     * @param ch
     *            the character after the escape character
     * @return true if {@link #controlFor(int)} knows it
     */
    static boolean isLetter(final int ch) {
        return LETTERS.indexOf(ch) >= 0;
    }

    /**
     * Tells whether a character is one of the control characters that have a letter.
     *
     * @param ch
     *            a character
     * @return true if {@link #letterFor(char)} knows it
     */
    static boolean isControl(final int ch) {
        return CONTROLS.indexOf(ch) >= 0;
    }

    /**
     * Returns the control character a letter stands for.
     *
     * @param letter
     *            a letter, see {@link #isLetter(int)}
     * @return its control character
     */
    static char controlFor(final int letter) {
        return CONTROLS.charAt(LETTERS.indexOf(letter));
    }

    /**
     * Returns the letter that stands for a control character.
     *
     * @param control
     *            a control character, see {@link #isControl(int)}
     * @return its letter
     */
    static char letterFor(final char control) {
        return LETTERS.charAt(CONTROLS.indexOf(control));
    }
}
