/*******************************************************************************
 * Copyright (c) 2015 EclipseSource.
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
 * Enables human readable JSON output by inserting whitespace between values, after commas
 * and colons. Example:
 *
 * <pre>
 * jsonValue.writeTo(writer, PrettyPrint.singleLine());
 * </pre>
 */
public class PrettyPrint extends WriterConfig {

  /** What a line is indented with for each level, or <code>null</code> to not break lines. */
  private final char[] indentChars;

  /**
   * Creates a configuration with the given indentation.
   *
   * @param indentation
   *          the characters to indent a line with for each level of nesting, or <code>null</code> to
   *          not break lines
   */
  protected PrettyPrint(final char[] indentation) {
    indentChars = indentation;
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
    final char[] chars = new char[number];
    Arrays.fill(chars, ' ');
    return new PrettyPrint(chars);
  }

  /**
   * Print every value on a separate line. Use tabs (<code>\t</code>) for indentation.
   *
   * @return A PrettyPrint instance for wrapped mode with tab indentation
   */
  public static PrettyPrint indentWithTabs() {
    return new PrettyPrint(new char[] {'\t'});
  }

  /**
   * Creates a JSON writer that formats the text this way.
   *
   * @param writer
   *          the writer to write the text to
   * @return a new JSON writer
   */
  @Override
  protected JsonWriter createWriter(final Writer writer) {
    return PrettyPrintWriter.create(indentChars, writer);
  }

  /**
   * Adds line breaks, indentation and spaces to the punctuation.
   */
  private static final class PrettyPrintWriter extends JsonWriter {

    /** What a line is indented with for each level, or <code>null</code> to not break lines. */
    private final char[] indentation;

    /** The number of arrays and objects that are open. */
    private int level;

    private PrettyPrintWriter(final char[] lineIndentation, final Writer writer) {
      super(writer);
      indentation = lineIndentation;
    }

    /**
     * Creates a writer that is not in an array or object yet.
     *
     * @param lineIndentation
     *          what to indent a line with for each level, or <code>null</code> to not break lines
     * @param writer
     *          the writer to write the text to
     * @return the new writer
     */
    static JsonWriter create(final char[] lineIndentation, final Writer writer) {
      return new PrettyPrintWriter(lineIndentation, writer);
    }

    @Override
    void writeArrayOpen() throws IOException {
      super.writeArrayOpen();
      level++;
      breakLine();
    }

    @Override
    void writeArrayClose() throws IOException {
      level--;
      breakLine();
      super.writeArrayClose();
    }

    @Override
    void writeArraySeparator() throws IOException {
      super.writeArraySeparator();
      separateValues();
    }

    @Override
    void writeObjectOpen() throws IOException {
      super.writeObjectOpen();
      level++;
      breakLine();
    }

    @Override
    void writeObjectClose() throws IOException {
      level--;
      breakLine();
      super.writeObjectClose();
    }

    @Override
    void writeMemberSeparator() throws IOException {
      super.writeMemberSeparator();
      writeWhitespace(' ');
    }

    @Override
    void writeObjectSeparator() throws IOException {
      super.writeObjectSeparator();
      separateValues();
    }

    private void separateValues() throws IOException {
      if (indentation == null) {
        writeWhitespace(' ');
      } else {
        breakLine();
      }
    }

    private void breakLine() throws IOException {
      if (indentation != null) {
        writeWhitespace('\n');
        for (int i = 0; i < level; i++) {
          writeWhitespace(indentation);
        }
      }
    }

  }

}
