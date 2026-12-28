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
 * Writes the elements of a JSON text in minimal form. Subclasses may override the methods that write
 * brackets and separators in order to add whitespace.
 */
class JsonWriter {

  /** The writer that receives the JSON text. */
  private final Writer writer;

  JsonWriter(final Writer target) {
    writer = target;
  }

  /**
   * Returns the writer that receives the JSON text. Allows subclasses to insert whitespace.
   *
   * @return the underlying writer
   */
  protected final Writer getWriter() {
    return writer;
  }

  /**
   * Writes a JSON literal.
   *
   * @param value
   *          the text of the literal
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeLiteral(final String value) throws IOException {
    writer.write(value);
  }

  /**
   * Writes a JSON number.
   *
   * @param string
   *          the text of the number
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeNumber(final String string) throws IOException {
    writer.write(string);
  }

  /**
   * Writes a JSON string.
   *
   * @param string
   *          the content of the string, neither quoted nor escaped
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeString(final String string) throws IOException {
    writeQuoted(string);
  }

  /**
   * Writes the beginning of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeArrayOpen() throws IOException {
    writer.write('[');
  }

  /**
   * Writes the end of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeArrayClose() throws IOException {
    writer.write(']');
  }

  /**
   * Writes the separator between two elements of an array.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeArraySeparator() throws IOException {
    writer.write(',');
  }

  /**
   * Writes the beginning of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeObjectOpen() throws IOException {
    writer.write('{');
  }

  /**
   * Writes the end of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeObjectClose() throws IOException {
    writer.write('}');
  }

  /**
   * Writes the name of an object member.
   *
   * @param name
   *          the name, neither quoted nor escaped
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeMemberName(final String name) throws IOException {
    writeQuoted(name);
  }

  /**
   * Writes the separator between the name and the value of an object member.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeMemberSeparator() throws IOException {
    writer.write(':');
  }

  /**
   * Writes the separator between two members of an object.
   *
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  protected void writeObjectSeparator() throws IOException {
    writer.write(',');
  }

  private void writeQuoted(final String string) throws IOException {
    writer.write('"');
    int length = string.length();
    int start = 0;
    for (int index = 0; index < length; index++) {
      char ch = string.charAt(index);
      if (JsonEscape.isRequired(ch)) {
        writer.write(string, start, index - start);
        writer.write(JsonEscape.encode(ch));
        start = index + 1;
      }
    }
    writer.write(string, start, length - start);
    writer.write('"');
  }

}
