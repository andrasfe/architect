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
import java.util.Arrays;

/**
 * Enables human readable JSON output by inserting whitespace between values, after commas and
 * colons. Example:
 *
 * <pre>
 * jsonValue.writeTo(writer, PrettyPrint.singleLine());
 * </pre>
 */
public class PrettyPrint extends WriterConfig {

  /**
   * The characters of one indentation level, or {@code null} to keep everything on one line.
   */
  private final char[] indentation;

  /**
   * Creates a pretty print configuration.
   *
   * @param indentChars
   *          the characters to indent each level with, or {@code null} to not break lines. The
   *          array is not copied.
   */
  protected PrettyPrint(final char[] indentChars) {
    indentation = indentChars;
  }

  /**
   * Do not break lines, but still insert whitespace between values.
   *
   * @return A PrettyPrint instance for single-line mode
   */
  public static PrettyPrint singleLine() {
    return new PrettyPrint(null);
  }

  /**
   * Print every value on a separate line. Use the given number of spaces for indentation.
   *
   * @param number
   *          the number of spaces to use
   * @return A PrettyPrint instance for wrapped mode with spaces indentation
   */
  public static PrettyPrint indentWithSpaces(final int number) {
    if (number < 0) {
      throw new IllegalArgumentException("number is negative");
    }
    final char[] spaces = new char[number];
    Arrays.fill(spaces, ' ');
    return new PrettyPrint(spaces);
  }

  /**
   * Print every value on a separate line. Use tabs ({@code \t}) for indentation.
   *
   * @return A PrettyPrint instance for wrapped mode with tab indentation
   */
  public static PrettyPrint indentWithTabs() {
    return new PrettyPrint(new char[] {'\t'});
  }

  /**
   * Creates a writer that inserts the whitespace.
   *
   * @param writer
   *          the writer that receives the formatted text
   * @return a new JSON writer
   */
  @Override
  protected JsonWriter createWriter(final Writer writer) {
    return new PrettyPrintWriter(writer);
  }

  /**
   * Starts a new line with the given indentation, unless everything is to stay on one line.
   *
   * @param writer
   *          the writer to write the line break to
   * @param level
   *          how many times to write the indentation
   * @return whether there is a new line
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  final boolean breakLine(final JsonWriter writer, final int level) throws IOException {
    if (indentation == null) {
      return false;
    }
    writer.writeWhitespace('\n');
    for (int i = 0; i < level; i++) {
      writer.writeWhitespace(indentation);
    }
    return true;
  }

  /**
   * Writes a space after commas and colons or, if there is an indentation, a line break after
   * commas and inside brackets.
   */
  final class PrettyPrintWriter extends JsonWriter {

    /**
     * How many arrays and objects are open.
     */
    private int level;

    PrettyPrintWriter(final Writer writer) {
      super(writer);
    }

    @Override
    void writeOpen(final char bracket) throws IOException {
      super.writeOpen(bracket);
      level++;
      breakLine(this, level);
    }

    @Override
    void writeClose(final char bracket) throws IOException {
      level--;
      breakLine(this, level);
      super.writeClose(bracket);
    }

    @Override
    void writeSeparator() throws IOException {
      super.writeSeparator();
      if (!breakLine(this, level)) {
        writeWhitespace(' ');
      }
    }

    @Override
    void writeMemberSeparator() throws IOException {
      super.writeMemberSeparator();
      writeWhitespace(' ');
    }

  }

}
