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

import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

/**
 * The characters of a JSON text, one at a time. Reads them in chunks, knows the location of the
 * current character, and can capture a part of the text.
 * <p>
 * The current character is the one before {@code index}:
 * </p>
 *
 * <pre>
 * |                      bufferOffset
 *                        v
 * [a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p|q|r|s|t]        &lt; text
 *                       [l|m|n|o|p|q|r|s|t|?|?]    &lt; buffer
 *                          ^               ^
 *                       |  index           fill
 * </pre>
 */
final class JsonInput {

  /**
   * The current character after the end of the text. This is what a reader returns there.
   */
  private static final int END = -1;

  /**
   * The capture start while nothing is captured.
   */
  private static final int NOT_CAPTURING = -1;

  /**
   * The character that ends a line.
   */
  private static final char LINE_FEED = '\n';

  /**
   * The captured characters that the buffer no longer holds, or that did not come from it.
   * <p>
   * When a text ends in the middle of a capture with an error, they stay and become the beginning
   * of the next captured string. Callers that use a parser again after an error can see this.
   * </p>
   */
  private final CharArrayWriter captured = new CharArrayWriter();

  /**
   * Where the text comes from.
   */
  private Reader reader = new StringReader("");

  /**
   * The chunk of the text that contains the current character.
   */
  private char[] buffer = new char[0];

  /**
   * The position in the text of the first character in the buffer.
   */
  private int bufferOffset;

  /**
   * The position in the buffer of the character after the current one.
   */
  private int index;

  /**
   * How many characters are in the buffer, or {@link #END} after the end of the text.
   */
  private int fill;

  /**
   * The number of the current line, starting at 1, or 0 before the first text.
   */
  private int line;

  /**
   * The position in the text of the first character in the current line.
   */
  private int lineOffset;

  /**
   * The current character, or {@link #END}.
   */
  private int character;

  /**
   * The position in the buffer where the capture goes on, or {@link #NOT_CAPTURING}.
   */
  private int captureStart;

  /**
   * Starts over at the first character of another text.
   *
   * @param text
   *          the reader to read the text from
   * @param bufferSize
   *          how many characters to read at once
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void open(final Reader text, final int bufferSize) throws IOException {
    reader = text;
    buffer = new char[bufferSize];
    bufferOffset = 0;
    index = 0;
    fill = 0;
    line = 1;
    lineOffset = 0;
    character = 0;
    captureStart = NOT_CAPTURING;
    read();
  }

  /**
   * Returns the current character.
   *
   * @return the character, or a negative number after the end of the text
   */
  int current() {
    return character;
  }

  /**
   * Tells whether the current character is after the end of the text.
   *
   * @return whether there are no characters left
   */
  boolean isAtEnd() {
    return character == END;
  }

  /**
   * Moves on to the next character.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void read() throws IOException {
    if (index == fill) {
      fillBuffer();
      if (fill == END) {
        index++;
        character = END;
        return;
      }
    }
    final int next = index;
    index++;
    if (character == LINE_FEED) {
      line++;
      lineOffset = bufferOffset + next;
    }
    character = buffer[next];
  }

  /**
   * Moves on to the next character if the current one is the given one.
   *
   * @param expected
   *          the character to skip
   * @return whether it was there
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  boolean skipIf(final char expected) throws IOException {
    final boolean found = character == expected;
    if (found) {
      read();
    }
    return found;
  }

  private void fillBuffer() throws IOException {
    if (captureStart != NOT_CAPTURING) {
      captured.write(buffer, captureStart, fill - captureStart);
      captureStart = 0;
    }
    bufferOffset += fill;
    fill = reader.read(buffer, 0, buffer.length);
    index = 0;
  }

  /**
   * Starts a capture, or goes on with a paused one, at the current character.
   */
  void startCapture() {
    captureStart = index - 1;
  }

  /**
   * Pauses the capture before the current character.
   */
  void pauseCapture() {
    captured.write(buffer, captureStart, index - 1 - captureStart);
    captureStart = NOT_CAPTURING;
  }

  /**
   * Adds a character to the paused capture that does not stand like this in the text.
   *
   * @param replacement
   *          the character to add
   */
  void capture(final char replacement) {
    captured.write(replacement);
  }

  /**
   * Ends the capture before the current character.
   *
   * @return the captured characters
   */
  String endCapture() {
    pauseCapture();
    final String result = captured.toString();
    captured.reset();
    return result;
  }

  /**
   * Returns the location of the current character.
   *
   * @return a new location
   */
  Location getLocation() {
    return new Location(bufferOffset + index - 1, line, bufferOffset + index - lineOffset);
  }

  /**
   * Creates the exception for a current character that does not fit.
   *
   * @param expected
   *          what should be there instead
   * @return the exception to throw
   */
  ParseException unexpected(final String expected) {
    final String message = isAtEnd() ? "Unexpected end of input" : "Expected " + expected;
    return new ParseException(message, getLocation());
  }

}
