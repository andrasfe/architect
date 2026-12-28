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
 * Defines which characters are escaped in JSON strings, and how. An escape sequence consists of a
 * backslash and a code, which is followed by four hexadecimal digits if it is
 * {@link #UNICODE_CODE}.
 */
final class JsonEscape {

  /** The code that is followed by the digits of a UTF-16 code unit. */
  static final char UNICODE_CODE = 'u';

  /** The codes that stand for a single character. */
  private static final String CODES = "\"\\/bfnrt";

  /** The characters that the codes stand for, in the same order. */
  private static final String CHARACTERS = "\"\\/\b\f\n\r\t";

  /** The last one of the control characters, which start at zero. */
  private static final char LAST_CONTROL_CHARACTER = '\u001f';

  /** Counts as a line ending in JavaScript, although JSON allows it in strings. */
  private static final char LINE_SEPARATOR = '\u2028';

  /** Counts as a line ending in JavaScript, although JSON allows it in strings. */
  private static final char PARAGRAPH_SEPARATOR = '\u2029';

  private JsonEscape() {
    // not meant to be instantiated
  }

  /**
   * Indicates whether a character is a control character. These must not appear in a string.
   *
   * @param ch
   *          the character to check
   * @return {@code true} for a control character
   */
  static boolean isControlCharacter(final int ch) {
    return ch >= 0 && ch <= LAST_CONTROL_CHARACTER;
  }

  /**
   * Indicates whether a character has to be escaped when it is written.
   *
   * @param ch
   *          the character to check
   * @return {@code true} if the character must not be written as it is
   */
  static boolean isRequired(final char ch) {
    return ch == '"'
        || ch == '\\'
        || ch == LINE_SEPARATOR
        || ch == PARAGRAPH_SEPARATOR
        || isControlCharacter(ch);
  }

  /**
   * Returns the escape sequence to write for a character.
   *
   * @param ch
   *          the character to escape
   * @return the entire escape sequence, including the backslash
   */
  static char[] encode(final char ch) {
    switch (ch) {
      case '"':
      case '\\':
        return new char[] {'\\', ch};
      case '\n':
        return new char[] {'\\', 'n'};
      case '\r':
        return new char[] {'\\', 'r'};
      case '\t':
        return new char[] {'\\', 't'};
      default:
        return String.format("\\u%04x", (int)ch).toCharArray();
    }
  }

  /**
   * Indicates whether a character is a code that stands for a single character.
   *
   * @param ch
   *          the character that follows the backslash
   * @return {@code true} if the character can be passed to {@link #decode(int)}
   */
  static boolean isCode(final int ch) {
    return CODES.indexOf(ch) >= 0;
  }

  /**
   * Returns the character that a code stands for.
   *
   * @param code
   *          the character that follows the backslash
   * @return the character that is meant
   */
  static char decode(final int code) {
    return CHARACTERS.charAt(CODES.indexOf(code));
  }

}
