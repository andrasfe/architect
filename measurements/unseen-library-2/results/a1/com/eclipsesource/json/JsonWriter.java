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
 * Writes the parts of a JSON text without any additional whitespace. Subclasses can add some around
 * the punctuation.
 */
class JsonWriter {

  /** The characters that are written with their short escape sequence, others with their code. */
  private static final String SHORT_ESCAPED = "\"\\\n\r\t";

  /** The hexadecimal digits by their value. */
  private static final String HEX_DIGITS = "0123456789abcdef";

  /** The number of bits that a hexadecimal digit stands for. */
  private static final int BITS_PER_DIGIT = 4;

  /** The position of the first digit of a character's code, in bits. */
  private static final int FIRST_DIGIT = 12;

  /** Selects the last digit of a character's code. */
  private static final int LAST_DIGIT_MASK = 0xf;

  /** Where the text goes. */
  private final Writer writer;

  /**
   * Creates a JSON writer.
   *
   * @param output
   *          the writer to write the text to
   */
  JsonWriter(final Writer output) {
    writer = output;
  }

  /**
   * Writes whitespace, which may be between any two parts.
   *
   * @param characters
   *          the characters to write
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeWhitespace(final char... characters) throws IOException {
    writer.write(characters);
  }

  /**
   * Writes one of the literals.
   *
   * @param value
   *          the literal
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeLiteral(final String value) throws IOException {
    writer.write(value);
  }

  /**
   * Writes a number.
   *
   * @param string
   *          the number in JSON syntax
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeNumber(final String string) throws IOException {
    writer.write(string);
  }

  /**
   * Writes a string in quotes, and escapes its characters where that is needed.
   *
   * @param string
   *          the string that the text stands for
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeString(final String string) throws IOException {
    writer.write('"');
    final int length = string.length();
    int start = 0;
    for (int index = 0; index < length; index++) {
      final char character = string.charAt(index);
      if (needsEscape(character)) {
        writer.write(string, start, index - start);
        writer.write(escape(character));
        start = index + 1;
      }
    }
    writer.write(string, start, length - start);
    writer.write('"');
  }

  private static boolean needsEscape(final char character) {
    return character < StringEscapes.FIRST_PLAIN_CHARACTER || character == '"' || character == '\\'
        // In JavaScript, U+2028 and U+2029 characters count as line endings and must be encoded.
        // http://stackoverflow.com/questions/2965293/javascript-parse-error-on-u2028-unicode-character
        || character == '\u2028' || character == '\u2029';
  }

  private static String escape(final char character) {
    if (SHORT_ESCAPED.indexOf(character) >= 0) {
      return "\\" + StringEscapes.LETTERS.charAt(StringEscapes.CHARACTERS.indexOf(character));
    }
    final StringBuilder sequence = new StringBuilder("\\u");
    for (int shift = FIRST_DIGIT; shift >= 0; shift -= BITS_PER_DIGIT) {
      sequence.append(HEX_DIGITS.charAt(character >> shift & LAST_DIGIT_MASK));
    }
    return sequence.toString();
  }

  /**
   * Writes the beginning of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeArrayOpen() throws IOException {
    writer.write('[');
  }

  /**
   * Writes the end of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeArrayClose() throws IOException {
    writer.write(']');
  }

  /**
   * Writes what separates two elements of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeArraySeparator() throws IOException {
    writer.write(',');
  }

  /**
   * Writes the beginning of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeObjectOpen() throws IOException {
    writer.write('{');
  }

  /**
   * Writes the end of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeObjectClose() throws IOException {
    writer.write('}');
  }

  /**
   * Writes the name of an object member.
   *
   * @param name
   *          the name
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeMemberName(final String name) throws IOException {
    writeString(name);
  }

  /**
   * Writes what separates the name of an object member from its value.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeMemberSeparator() throws IOException {
    writer.write(':');
  }

  /**
   * Writes what separates two members of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeObjectSeparator() throws IOException {
    writer.write(',');
  }

}
