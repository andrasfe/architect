/*******************************************************************************
 * Copyright (c) 2013, 2015 EclipseSource.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 ******************************************************************************/
package com.eclipsesource.json;

/**
 * Knows what reading and writing the strings of a JSON text have in common: which characters cannot
 * be in a string as they are, and the short escape sequences.
 */
final class StringEscapes {

  /** The first character that is not a control character. Those before it have to be escaped. */
  static final char FIRST_PLAIN_CHARACTER = ' ';

  /** The characters that have a short escape sequence, a backslash and a letter or sign. */
  static final String CHARACTERS = "\"\\/\b\f\n\r\t";

  /** What follows the backslash in the short escape sequence of each of {@link #CHARACTERS}. */
  static final String LETTERS = "\"\\/bfnrt";

  private StringEscapes() {
    // not meant to be instantiated
  }

  /**
   * Tells whether a backslash and the given character are a short escape sequence.
   *
   * @param letter
   *          the character that follows the backslash, or a negative number for none
   * @return whether {@link #unescape(char)} knows what it stands for
   */
  static boolean isShortEscape(final int letter) {
    return LETTERS.indexOf(letter) >= 0;
  }

  /**
   * Returns what a short escape sequence stands for.
   *
   * @param letter
   *          the character that follows the backslash, must be one of a short escape sequence
   * @return the character that is meant
   */
  static char unescape(final char letter) {
    return CHARACTERS.charAt(LETTERS.indexOf(letter));
  }

}
