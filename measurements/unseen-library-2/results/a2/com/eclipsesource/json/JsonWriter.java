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
 * Writes the parts of JSON text in its minimal form, without any whitespace.
 */
class JsonWriter {

  /** The writer to write to. */
  private final Writer writer;

  /**
   * Creates a writer for JSON text.
   *
   * @param output
   *          the writer to write to
   */
  JsonWriter(final Writer output) {
    writer = output;
  }

  /**
   * Returns the writer, for subclasses that add whitespace.
   *
   * @return the writer to write to
   */
  final Writer getWriter() {
    return writer;
  }

  /**
   * Writes one of the literals <code>null</code>, <code>true</code>, and <code>false</code>.
   *
   * @param value
   *          the literal to write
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
   *          the text of the number
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeNumber(final String string) throws IOException {
    writer.write(string);
  }

  /**
   * Writes a string in quotes, with escape sequences where they are required.
   *
   * @param string
   *          the characters of the string
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeString(final String string) throws IOException {
    StringEscaper.write(string, writer);
  }

  /**
   * Writes the start of an array.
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
   * Writes the separator between two elements of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeArraySeparator() throws IOException {
    writer.write(',');
  }

  /**
   * Writes the start of an object.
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
   * Writes the name of a member.
   *
   * @param name
   *          the characters of the name
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeMemberName(final String name) throws IOException {
    StringEscaper.write(name, writer);
  }

  /**
   * Writes the separator between the name and the value of a member.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeMemberSeparator() throws IOException {
    writer.write(':');
  }

  /**
   * Writes the separator between two members of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  void writeObjectSeparator() throws IOException {
    writer.write(',');
  }

}
