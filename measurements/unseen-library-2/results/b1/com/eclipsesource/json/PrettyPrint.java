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

  /** The characters to insert per indentation level, or <code>null</code> to keep a single line. */
  private final char[] indentChars;

  /**
   * Creates a formatting.
   *
   * @param indentation
   *          the characters to insert for every indentation level, or <code>null</code> to not break
   *          lines at all. The array is not copied.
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
    char[] spaces = new char[number];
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
   * Creates a writer that applies this formatting to a single JSON document.
   *
   * @param writer
   *          receives the formatted JSON
   * @return a new writer
   */
  @Override
  protected JsonWriter createWriter(final Writer writer) {
    return new PrettyPrintWriter(writer);
  }

  /**
   * Inserts whitespace between the tokens of a JSON text.
   */
  private final class PrettyPrintWriter extends JsonWriter {

    /** The current indentation level. */
    private int indent;

    PrettyPrintWriter(final Writer output) {
      super(output);
    }

    @Override
    void writeArrayOpen() throws IOException {
      super.writeArrayOpen();
      indent++;
      breakLine();
    }

    @Override
    void writeArrayClose() throws IOException {
      indent--;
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
      indent++;
      breakLine();
    }

    @Override
    void writeObjectClose() throws IOException {
      indent--;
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
      if (isSingleLine()) {
        writeWhitespace(' ');
      } else {
        breakLine();
      }
    }

    private void breakLine() throws IOException {
      if (isSingleLine()) {
        return;
      }
      writeWhitespace('\n');
      for (int level = 0; level < indent; level++) {
        writeWhitespace(indentChars);
      }
    }

    private boolean isSingleLine() {
      return indentChars == null;
    }

  }

}
