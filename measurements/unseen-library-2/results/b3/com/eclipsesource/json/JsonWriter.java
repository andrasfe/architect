/*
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
 */
package com.eclipsesource.json;

import java.io.IOException;
import java.io.Writer;


/**
 * Writes the parts of a JSON text in its minimal form. Subclasses can add whitespace by overriding
 * the methods that write the punctuation.
 */
class JsonWriter {

  /** The writer to write the JSON text to. */
  private final Writer writer;

  /**
   * Creates a new JsonWriter.
   *
   * @param output
   *          the writer to write the JSON text to
   */
  JsonWriter(final Writer output) {
    writer = output;
  }

  /**
   * Writes one of the literals <code>true</code>, <code>false</code>, and <code>null</code>.
   *
   * @param literal
   *          the text of the literal
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeLiteral(final String literal) throws IOException {
    writer.write(literal);
  }

  /**
   * Writes a number.
   *
   * @param number
   *          the number in its JSON representation
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeNumber(final String number) throws IOException {
    writer.write(number);
  }

  /**
   * Writes a string, enclosed in quotes and with all special characters escaped.
   *
   * @param string
   *          the content of the string
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeString(final String string) throws IOException {
    writer.write(StringEscapes.QUOTE);
    final int length = string.length();
    int start = 0;
    for (int index = 0; index < length; index++) {
      final String replacement = StringEscapes.escape(string.charAt(index));
      if (replacement != null) {
        writer.write(string, start, index - start);
        writer.write(replacement);
        start = index + 1;
      }
    }
    writer.write(string, start, length - start);
    writer.write(StringEscapes.QUOTE);
  }

  /**
   * Writes the opening bracket of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeArrayOpen() throws IOException {
    writeOpen('[');
  }

  /**
   * Writes the closing bracket of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeArrayClose() throws IOException {
    writeClose(']');
  }

  /**
   * Writes the separator between two elements of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeArraySeparator() throws IOException {
    writeSeparator();
  }

  /**
   * Writes the opening bracket of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeObjectOpen() throws IOException {
    writeOpen('{');
  }

  /**
   * Writes the closing bracket of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeObjectClose() throws IOException {
    writeClose('}');
  }

  /**
   * Writes the separator between two members of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeObjectSeparator() throws IOException {
    writeSeparator();
  }

  /**
   * Writes the name of an object member.
   *
   * @param name
   *          the name of the member
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeMemberName(final String name) throws IOException {
    writeString(name);
  }

  /**
   * Writes the separator between the name and the value of an object member.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeMemberSeparator() throws IOException {
    writer.write(':');
  }

  /**
   * Writes the opening bracket of an array or object.
   *
   * @param bracket
   *          the bracket to write
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeOpen(final char bracket) throws IOException {
    writer.write(bracket);
  }

  /**
   * Writes the closing bracket of an array or object.
   *
   * @param bracket
   *          the bracket to write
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
   * Writes characters that are not a part of the minimal form.
   *
   * @param whitespace
   *          the characters to write
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  final void writeWhitespace(final char... whitespace) throws IOException {
    writer.write(whitespace);
  }

}
