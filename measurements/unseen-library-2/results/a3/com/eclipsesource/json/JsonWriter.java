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

import java.io.IOException;
import java.io.Writer;

/**
 * Writes the parts of a JSON text in their minimal form, without any whitespace. Subclasses insert
 * whitespace around brackets and separators.
 */
class JsonWriter {

  /**
   * The first character that a string may contain unescaped.
   */
  private static final char FIRST_PRINTABLE = ' ';

  /**
   * The escape sequence of the character 0. The code of another character replaces its end.
   */
  private static final String UNICODE_ESCAPE = "\\u0000";

  /**
   * Receives the text.
   */
  private final Writer writer;

  JsonWriter(final Writer output) {
    writer = output;
  }

  void writeLiteral(final String literal) throws IOException {
    writer.write(literal);
  }

  void writeNumber(final String number) throws IOException {
    writer.write(number);
  }

  void writeString(final String string) throws IOException {
    writer.write('"');
    writeEscaped(string);
    writer.write('"');
  }

  void writeArrayOpen() throws IOException {
    writeOpen('[');
  }

  void writeArrayClose() throws IOException {
    writeClose(']');
  }

  void writeArraySeparator() throws IOException {
    writeSeparator();
  }

  void writeObjectOpen() throws IOException {
    writeOpen('{');
  }

  void writeObjectClose() throws IOException {
    writeClose('}');
  }

  void writeMemberName(final String name) throws IOException {
    writeString(name);
  }

  void writeMemberSeparator() throws IOException {
    writer.write(':');
  }

  void writeObjectSeparator() throws IOException {
    writeSeparator();
  }

  /**
   * Writes the bracket that opens an array or an object.
   *
   * @param bracket
   *          the opening bracket
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeOpen(final char bracket) throws IOException {
    writer.write(bracket);
  }

  /**
   * Writes the bracket that closes an array or an object.
   *
   * @param bracket
   *          the closing bracket
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeClose(final char bracket) throws IOException {
    writer.write(bracket);
  }

  /**
   * Writes the separator between two array elements or object members.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeSeparator() throws IOException {
    writer.write(',');
  }

  /**
   * Writes whitespace as it is.
   *
   * @param whitespace
   *          the characters to write
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  final void writeWhitespace(final char... whitespace) throws IOException {
    writer.write(whitespace);
  }

  private void writeEscaped(final String string) throws IOException {
    final int length = string.length();
    int start = 0;
    for (int index = 0; index < length; index++) {
      final String escape = escapeSequence(string.charAt(index));
      if (escape != null) {
        writer.write(string, start, index - start);
        writer.write(escape);
        start = index + 1;
      }
    }
    writer.write(string, start, length - start);
  }

  /**
   * Returns what a string has to contain instead of the given character.
   *
   * @param character
   *          a character of a string
   * @return the escape sequence, or {@code null} if the character is written as it is
   */
  private static String escapeSequence(final char character) {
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
      case '\u2028':
      case '\u2029':
        // JavaScript takes these two for line ends
        return unicodeEscape(character);
      default:
        return character < FIRST_PRINTABLE ? unicodeEscape(character) : null;
    }
  }

  private static String unicodeEscape(final char character) {
    final String code = Integer.toHexString(character);
    return UNICODE_ESCAPE.substring(0, UNICODE_ESCAPE.length() - code.length()) + code;
  }

}
