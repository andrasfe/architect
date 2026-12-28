/*******************************************************************************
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
 ******************************************************************************/
package com.eclipsesource.json;

import java.io.IOException;
import java.io.Writer;


/**
 * Writes strings as they appear in JSON text.
 */
final class StringEscaper {

  /** The character that starts and ends a string. */
  private static final char QUOTE = '"';

  /** The first character that is not a control character. */
  private static final char FIRST_PRINTABLE = ' ';

  /**
   * In JavaScript, this character and the next one count as line endings and must be encoded.
   *
   * @see <a href=
   *      "http://stackoverflow.com/questions/2965293/javascript-parse-error-on-u2028-unicode-character">
   *      JavaScript parse error on U+2028</a>
   */
  private static final char LINE_SEPARATOR = '\u2028';

  /** The character after LINE_SEPARATOR. */
  private static final char PARAGRAPH_SEPARATOR = '\u2029';

  /** A number that adds a leading digit to the hexadecimal text of any character. */
  private static final int LEADING_DIGIT = 0x10000;

  private StringEscaper() {
    // not meant to be instantiated
  }

  /**
   * Writes a string in quotes, with escape sequences where they are required.
   *
   * @param string
   *          the string to write
   * @param writer
   *          the writer to write to
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  static void write(final String string, final Writer writer) throws IOException {
    writer.write(QUOTE);
    final int length = string.length();
    int start = 0;
    for (int index = 0; index < length; index++) {
      final char character = string.charAt(index);
      if (mustBeEscaped(character)) {
        writer.write(string, start, index - start);
        writer.write(escape(character));
        start = index + 1;
      }
    }
    writer.write(string, start, length - start);
    writer.write(QUOTE);
  }

  private static boolean mustBeEscaped(final char character) {
    return character < FIRST_PRINTABLE || character == QUOTE || character == '\\'
        || character == LINE_SEPARATOR || character == PARAGRAPH_SEPARATOR;
  }

  private static String escape(final char character) {
    switch (character) {
      case QUOTE:
        return "\\\"";
      case '\\':
        return "\\\\";
      case '\n':
        return "\\n";
      case '\r':
        return "\\r";
      case '\t':
        return "\\t";
      default:
        return "\\u" + Integer.toHexString(LEADING_DIGIT + character).substring(1);
    }
  }

}
