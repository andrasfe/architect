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

  /** The indentation for every nesting level, or <code>null</code> to not break lines. */
  private final char[] indentChars;

  /**
   * Creates a new PrettyPrint instance.
   *
   * @param indentation
   *          the characters to indent a line with, once for every nesting level, or
   *          <code>null</code> to print everything on a single line. The array is not copied.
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
    final char[] spaces = new char[number];
    Arrays.fill(spaces, ' ');
    return new PrettyPrint(spaces);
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
   * Creates the writer for a single JSON text.
   *
   * @param writer
   *          the writer to write the JSON text to
   * @return a new writer that uses this formatting
   */
  @Override
  protected JsonWriter createWriter(final Writer writer) {
    return indentChars == null ? new SpacingWriter(writer) : new IndentingWriter(writer);
  }

  /**
   * Writes JSON with a space after every separator.
   */
  private static class SpacingWriter extends JsonWriter {

    SpacingWriter(final Writer output) {
      super(output);
    }

    @Override
    void writeMemberSeparator() throws IOException {
      super.writeMemberSeparator();
      writeWhitespace(' ');
    }

    @Override
    void writeSeparator() throws IOException {
      super.writeSeparator();
      writeSpacing();
    }

    /**
     * Writes the whitespace between two array elements or object members.
     *
     * @throws IOException
     *           if an I/O error occurs in the writer
     */
    void writeSpacing() throws IOException {
      writeWhitespace(' ');
    }

  }

  /**
   * Writes JSON with every value on a separate line, indented by its nesting level.
   */
  private final class IndentingWriter extends SpacingWriter {

    /** The number of arrays and objects that are currently open. */
    private int nestingLevel;

    IndentingWriter(final Writer output) {
      super(output);
    }

    @Override
    void writeOpen(final char bracket) throws IOException {
      nestingLevel++;
      super.writeOpen(bracket);
      writeSpacing();
    }

    @Override
    void writeClose(final char bracket) throws IOException {
      nestingLevel--;
      writeSpacing();
      super.writeClose(bracket);
    }

    @Override
    void writeSpacing() throws IOException {
      writeWhitespace('\n');
      for (int i = 0; i < nestingLevel; i++) {
        writeWhitespace(indentChars);
      }
    }

  }

}
