/*
 * Copyright (c) 2015, 2016 EclipseSource.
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
 */
package com.eclipsesource.json;


/**
 * The escape sequences of JSON strings. Tells the parser what a sequence stands for, and the writer
 * which characters it has to replace.
 */
final class StringEscapes {

  /** The character that starts and ends a string. */
  static final char QUOTE = '"';

  /** The character that starts an escape sequence. */
  static final char BACKSLASH = '\\';

  /** The character that follows the backslash if the escaped character is given by its code. */
  static final char UNICODE = 'u';

  /** The number of digits in the code of a character. */
  static final int UNICODE_DIGITS = 4;

  /** The radix of the code of a character. */
  static final int UNICODE_RADIX = 16;

  /** The first character that is not a control character. All preceding ones must be escaped. */
  static final char FIRST_PRINTABLE = ' ';

  /** The characters that can follow the backslash to stand for a single other character. */
  private static final String SHORT_ESCAPES = "\"\\nrt/bf";

  /** The characters that {@link #SHORT_ESCAPES} stand for, at the same positions. */
  private static final String ESCAPED_CHARACTERS = "\"\\\n\r\t/\b\f";

  /** The number of short escape sequences, from the first one, that are used for writing. */
  private static final int WRITTEN_SHORT_ESCAPES = 5;

  /** The last ASCII character that is a hexadecimal digit. */
  private static final char LAST_HEX_DIGIT = 'f';

  /** A bit above those of a character. Makes hexadecimal numbers have leading zeros. */
  private static final int LEADING_BIT = 0x10000;

  private StringEscapes() {
    // not meant to be instantiated
  }

  /**
   * Returns the character that a short escape sequence stands for.
   *
   * @param escape
   *          the character that follows the backslash
   * @return the escaped character, or a negative number if there is no such escape sequence
   */
  static int unescape(final int escape) {
    final int position = SHORT_ESCAPES.indexOf(escape);
    return position < 0 ? position : ESCAPED_CHARACTERS.charAt(position);
  }

  /**
   * Returns the value of a digit in the code of a character.
   *
   * @param digit
   *          the character to interpret as a hexadecimal digit
   * @return the value of the digit, or a negative number if it is not an ASCII hexadecimal digit
   */
  static int digitValue(final int digit) {
    return digit > LAST_HEX_DIGIT ? -1 : Character.digit(digit, UNICODE_RADIX);
  }

  /**
   * Returns the escape sequence to write for a character.
   *
   * @param character
   *          the character to be written to a JSON string
   * @return the text to write instead of the character, or <code>null</code> if the character does
   *         not need to be escaped
   */
  static String escape(final char character) {
    final int position = ESCAPED_CHARACTERS.indexOf(character);
    if (position >= 0 && position < WRITTEN_SHORT_ESCAPES) {
      return String.valueOf(new char[] {BACKSLASH, SHORT_ESCAPES.charAt(position)});
    }
    if (character < FIRST_PRINTABLE || isJavaScriptLineEnding(character)) {
      return toUnicodeEscape(character);
    }
    return null;
  }

  private static boolean isJavaScriptLineEnding(final char character) {
    // allowed in the strings of JSON, but not in the ones of JavaScript
    return character == '\u2028' || character == '\u2029';
  }

  private static String toUnicodeEscape(final char character) {
    return "\\u" + Integer.toHexString(LEADING_BIT | character).substring(1);
  }

}
