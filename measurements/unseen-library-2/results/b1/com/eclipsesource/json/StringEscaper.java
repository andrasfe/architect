/*******************************************************************************
 * Copyright (c) 2013, 2016 EclipseSource.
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
 * Replaces the characters that must not appear literally in a JSON string.
 */
final class StringEscaper {

  /** The escape sequence with four hexadecimal digits, to be overwritten from the right. */
  private static final String UNICODE_ESCAPE = "\\u0000";

  private StringEscaper() {
    // not meant to be instantiated
  }

  /**
   * Writes the content of a JSON string.
   *
   * @param string
   *          the string to escape
   * @param writer
   *          receives the escaped string
   * @throws IOException
   *           if the writer fails
   */
  static void writeEscaped(final String string, final Writer writer) throws IOException {
    int length = string.length();
    int start = 0;
    for (int index = 0; index < length; index++) {
      char character = string.charAt(index);
      if (mustBeEscaped(character)) {
        writer.write(string, start, index - start);
        writer.write(escapeSequenceFor(character));
        start = index + 1;
      }
    }
    writer.write(string, start, length - start);
  }

  // In JavaScript, U+2028 and U+2029 characters count as line endings and must be encoded.
  // http://stackoverflow.com/questions/2965293/javascript-parse-error-on-u2028-unicode-character
  private static boolean mustBeEscaped(final char character) {
    return character < ' ' || character == '"' || character == '\\'
        || character == '\u2028' || character == '\u2029';
  }

  private static String escapeSequenceFor(final char character) {
    switch (character) {
      case '"':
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
        String digits = Integer.toHexString(character);
        return UNICODE_ESCAPE.substring(0, UNICODE_ESCAPE.length() - digits.length()) + digits;
    }
  }

}
