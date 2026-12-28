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

  /** The characters for each level of indentation, or <code>null</code> to print a single line. */
  private final char[] indentChars;

  /**
   * Creates an instance with a given indentation.
   *
   * @param indentation
   *          the characters to use for each level of indentation, or <code>null</code> to print
   *          everything on a single line. This array is not copied, so later changes to it show in
   *          the output.
   */
  protected PrettyPrint(final char[] indentation) {
    super();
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
   * Creates the writer that inserts the whitespace.
   *
   * @param writer
   *          the writer to write to
   * @return the new writer
   */
  @Override
  protected JsonWriter createWriter(final Writer writer) {
    return new PrettyPrintWriter(writer);
  }

  /**
   * Starts a new line with the given indentation. Does nothing in single-line mode.
   *
   * @param writer
   *          the writer to write to
   * @param level
   *          the level of indentation
   * @return <code>true</code> if a new line has been started
   * @throws IOException
   *           if an I/O error occurs in the writer
   */
  final boolean writeNewLine(final Writer writer, final int level) throws IOException {
    if (indentChars == null) {
      return false;
    }
    writer.write('\n');
    for (int i = 0; i < level; i++) {
      writer.write(indentChars);
    }
    return true;
  }

  /**
   * Writes the parts of JSON text with the whitespace that the enclosing instance demands.
   */
  private final class PrettyPrintWriter extends JsonWriter {

    /** The number of arrays and objects that are open. */
    private int level;

    PrettyPrintWriter(final Writer output) {
      super(output);
    }

    @Override
    void writeArrayOpen() throws IOException {
      super.writeArrayOpen();
      startContent();
    }

    @Override
    void writeArrayClose() throws IOException {
      endContent();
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
      startContent();
    }

    @Override
    void writeObjectClose() throws IOException {
      endContent();
      super.writeObjectClose();
    }

    @Override
    void writeMemberSeparator() throws IOException {
      super.writeMemberSeparator();
      getWriter().write(' ');
    }

    @Override
    void writeObjectSeparator() throws IOException {
      super.writeObjectSeparator();
      separateValues();
    }

    private void startContent() throws IOException {
      level++;
      writeNewLine(getWriter(), level);
    }

    private void endContent() throws IOException {
      level--;
      writeNewLine(getWriter(), level);
    }

    private void separateValues() throws IOException {
      if (!writeNewLine(getWriter(), level)) {
        getWriter().write(' ');
      }
    }

  }

}
