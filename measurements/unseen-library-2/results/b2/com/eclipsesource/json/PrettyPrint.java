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
 * Enables human readable JSON output by inserting whitespace between values, after commas and
 * colons. Example:
 *
 * <pre>
 * jsonValue.writeTo(writer, PrettyPrint.singleLine());
 * </pre>
 */
public class PrettyPrint extends WriterConfig {

  /** The characters to use for each level of indentation, {@code null} for a single line. */
  private final char[] indentChars;

  /**
   * Creates a new configuration.
   *
   * @param indentation
   *          the characters to use for each level of indentation, or {@code null} to print everything
   *          on a single line. The array is not copied.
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
    char[] chars = new char[number];
    Arrays.fill(chars, ' ');
    return new PrettyPrint(chars);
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
   * Creates a new JSON writer that applies this formatting.
   *
   * @param writer
   *          the writer to write the JSON text to
   * @return a JSON writer that can be used for a single JSON text
   */
  @Override
  protected JsonWriter createWriter(final Writer writer) {
    return indentChars == null ? new SpacingWriter(writer) : new IndentingWriter(writer);
  }

  /**
   * Inserts a space after every comma and colon.
   */
  private static class SpacingWriter extends JsonWriter {

    SpacingWriter(final Writer target) {
      super(target);
    }

    @Override
    protected final void writeArraySeparator() throws IOException {
      super.writeArraySeparator();
      writeGap();
    }

    @Override
    protected final void writeObjectSeparator() throws IOException {
      super.writeObjectSeparator();
      writeGap();
    }

    @Override
    protected final void writeMemberSeparator() throws IOException {
      super.writeMemberSeparator();
      getWriter().write(' ');
    }

    /**
     * Writes the whitespace between two array elements or object members.
     *
     * @throws IOException
     *           if an I/O error occurs in the writer
     */
    void writeGap() throws IOException {
      getWriter().write(' ');
    }

  }

  /**
   * Puts every array element and every object member on a line of its own.
   */
  private final class IndentingWriter extends SpacingWriter {

    /** The current level of indentation. */
    private int level;

    IndentingWriter(final Writer target) {
      super(target);
    }

    @Override
    protected void writeArrayOpen() throws IOException {
      super.writeArrayOpen();
      level++;
      writeNewLine();
    }

    @Override
    protected void writeArrayClose() throws IOException {
      level--;
      writeNewLine();
      super.writeArrayClose();
    }

    @Override
    protected void writeObjectOpen() throws IOException {
      super.writeObjectOpen();
      level++;
      writeNewLine();
    }

    @Override
    protected void writeObjectClose() throws IOException {
      level--;
      writeNewLine();
      super.writeObjectClose();
    }

    @Override
    void writeGap() throws IOException {
      writeNewLine();
    }

    private void writeNewLine() throws IOException {
      getWriter().write('\n');
      for (int i = 0; i < level; i++) {
        getWriter().write(indentChars);
      }
    }

  }

}
