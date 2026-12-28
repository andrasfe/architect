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
 * Writes the tokens of a JSON text in minimal form. Subclasses can insert whitespace around the
 * tokens that make up the structure.
 */
class JsonWriter {

  /** Receives the JSON text. */
  private final Writer writer;

  /**
   * Creates a JSON writer.
   *
   * @param output
   *          receives the JSON text
   */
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
    StringEscaper.writeEscaped(string, writer);
    writer.write('"');
  }

  void writeArrayOpen() throws IOException {
    writer.write('[');
  }

  void writeArrayClose() throws IOException {
    writer.write(']');
  }

  void writeArraySeparator() throws IOException {
    writer.write(',');
  }

  void writeObjectOpen() throws IOException {
    writer.write('{');
  }

  void writeObjectClose() throws IOException {
    writer.write('}');
  }

  void writeMemberName(final String name) throws IOException {
    writeString(name);
  }

  void writeMemberSeparator() throws IOException {
    writer.write(':');
  }

  void writeObjectSeparator() throws IOException {
    writer.write(',');
  }

  /**
   * Inserts whitespace between tokens.
   *
   * @param whitespace
   *          the characters to insert
   * @throws IOException
   *           if the output fails
   */
  final void writeWhitespace(final char... whitespace) throws IOException {
    writer.write(whitespace);
  }

}
