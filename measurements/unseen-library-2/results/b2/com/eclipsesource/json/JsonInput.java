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
import java.io.Reader;
import java.io.StringReader;


/**
 * Provides the characters of a text one by one, keeps track of the current location, and allows to
 * capture parts of the text, which may be longer than the buffer. Reads the text in chunks into a
 * buffer:
 *
 * <pre>
 * |                      bufferOffset
 *                        v
 * [a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p|q|r|s|t]        &lt; input
 *                       [l|m|n|o|p|q|r|s|t|?|?]    &lt; buffer
 *                          ^               ^
 *                       |  index           fill
 * </pre>
 * <p>
 * The current character is the one before the index.
 * </p>
 */
final class JsonInput {

  /** The current character after the end of the text. */
  private static final int END_OF_TEXT = -1;

  /** The start of the capture while nothing is being captured. */
  private static final int NOT_CAPTURING = -1;

  /** Provides the text, which is empty until {@link #open(Reader, int)} is called. */
  private Reader reader = new StringReader("");

  /** The chunk of the text that has been read most recently. */
  private char[] buffer = {};

  /** The offset in the text at which the buffer starts. */
  private int bufferOffset;

  /** The position in the buffer of the character to be read next. */
  private int index;

  /** The number of characters in the buffer, -1 after the end of the text. */
  private int fill;

  /** The number of the current line, zero until a text is opened. */
  private int line;

  /** The offset in the text at which the current line starts. */
  private int lineOffset;

  /** The current character. */
  private int current;

  /** The part of the captured text that is not in the buffer anymore. */
  private final StringBuilder captured = new StringBuilder();

  /** The position in the buffer at which the rest of the captured text starts. */
  private int captureStart = NOT_CAPTURING;

  /**
   * Starts to read a new text and moves to its first character. Text that has been captured before,
   * but not been fetched with {@link #endCapture()}, is kept.
   *
   * @param textReader
   *          the reader that provides the text
   * @param bufferSize
   *          the maximum number of characters to read at once
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void open(final Reader textReader, final int bufferSize) throws IOException {
    reader = textReader;
    buffer = new char[bufferSize];
    bufferOffset = 0;
    index = 0;
    fill = 0;
    line = 1;
    lineOffset = 0;
    current = 0;
    captureStart = NOT_CAPTURING;
    advance();
  }

  /**
   * Returns the current character.
   *
   * @return the current character, or -1 after the end of the text
   */
  int getCurrent() {
    return current;
  }

  /**
   * Indicates whether the current character is the given one.
   *
   * @param ch
   *          the character to compare with
   * @return {@code true} if this is the current character
   */
  boolean isAt(final char ch) {
    return current == ch;
  }

  /**
   * Indicates whether the entire text has been read.
   *
   * @return {@code true} if there is no current character anymore
   */
  boolean isEndOfText() {
    return current == END_OF_TEXT;
  }

  /**
   * Returns the location of the current character.
   *
   * @return the current location
   */
  Location getLocation() {
    int offset = bufferOffset + index - 1;
    int column = offset - lineOffset + 1;
    return new Location(offset, line, column);
  }

  /**
   * Moves to the next character. Must not be called after the end of the text.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void advance() throws IOException {
    if (index == fill && !fillBuffer()) {
      index = 1;
      current = END_OF_TEXT;
      return;
    }
    if (isAt('\n')) {
      line++;
      lineOffset = bufferOffset + index;
    }
    index++;
    current = buffer[index - 1];
  }

  /**
   * Starts to capture the text, beginning with the current character.
   */
  void startCapture() {
    captureStart = index - 1;
  }

  /**
   * Stops to capture the text before the current character, but keeps the text that has been
   * captured so far. The capture can be continued with {@link #startCapture()}.
   */
  void pauseCapture() {
    captured.append(buffer, captureStart, index - 1 - captureStart);
    captureStart = NOT_CAPTURING;
  }

  /**
   * Adds a character to the captured text that does not appear in the text like this.
   *
   * @param ch
   *          the character to add
   */
  void capture(final char ch) {
    captured.append(ch);
  }

  /**
   * Stops to capture the text before the current character.
   *
   * @return the entire text that has been captured
   */
  String endCapture() {
    pauseCapture();
    String text = captured.toString();
    captured.setLength(0);
    return text;
  }

  /**
   * Creates an exception for a missing element at the current location.
   *
   * @param element
   *          describes what should have been there
   * @return the exception to throw
   */
  ParseException expected(final String element) {
    return error(isEndOfText() ? "Unexpected end of input" : "Expected " + element);
  }

  /**
   * Creates an exception for an error at the current location.
   *
   * @param message
   *          describes the error
   * @return the exception to throw
   */
  ParseException error(final String message) {
    return new ParseException(message, getLocation());
  }

  private boolean fillBuffer() throws IOException {
    if (captureStart != NOT_CAPTURING) {
      captured.append(buffer, captureStart, fill - captureStart);
      captureStart = 0;
    }
    bufferOffset += fill;
    fill = reader.read(buffer, 0, buffer.length);
    index = 0;
    return fill != END_OF_TEXT;
  }

}
