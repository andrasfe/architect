/*******************************************************************************
 * Copyright (c) 2015, 2016 EclipseSource.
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
 * The text to parse, read in chunks into a buffer. Provides one character at a time, keeps track of
 * its location, and captures parts of the text. Before it is opened, there is no text.
 */
final class TextInput {

  /** The current character after the end of the text. */
  static final int END_OF_TEXT = -1;

  /** What a reader returns instead of a number of characters after the end of the text. */
  private static final int END_OF_READER = -1;

  /** The last character of a line. */
  private static final char LINE_FEED = '\n';

  /** The start of the capture while nothing is captured. */
  private static final int NOT_CAPTURING = -1;

  /*
   * |                      bufferOffset
   *                        v
   * [a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p|q|r|s|t]        < input
   *                       [l|m|n|o|p|q|r|s|t|?|?]    < buffer
   *                          ^               ^
   *                       |  index           fill
   */

  /** The source of the text. */
  private Reader reader = new StringReader("");

  /** The chunk of the text that has been read last. */
  private char[] buffer = {};

  /** The offset of the buffer in the text. */
  private int bufferOffset;

  /** The index in the buffer of the character after the current one. */
  private int index;

  /** The number of characters in the buffer, or END_OF_READER. */
  private int fill;

  /** The number of the current line. */
  private int line;

  /** The offset of the current line in the text. */
  private int lineOffset;

  /** The current character, or END_OF_TEXT. */
  private int current;

  /** The captured text that is no longer in the buffer or differs from it. */
  private final CharArrayWriter captured = new CharArrayWriter();

  /** The index in the buffer of the first captured character, or NOT_CAPTURING. */
  private int captureStart;

  /**
   * Starts to read a text and moves to its first character. Captured text that has not been taken by
   * {@link #endCapture()} is kept.
   *
   * @param source
   *          the reader to read the text from
   * @param bufferSize
   *          the size of the buffer in chars
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void open(final Reader source, final int bufferSize) throws IOException {
    reader = source;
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
   * @return the current character, or END_OF_TEXT
   */
  int getCurrent() {
    return current;
  }

  /**
   * Returns the location of the current character.
   *
   * @return the current location
   */
  Location getLocation() {
    final int offset = bufferOffset + index - 1;
    return new Location(offset, line, offset - lineOffset + 1);
  }

  /**
   * Moves to the next character. Callers have to check for the end of the text before, as this
   * method does not.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void advance() throws IOException {
    if (index == fill && !fillBuffer()) {
      current = END_OF_TEXT;
      index++;
      return;
    }
    if (current == LINE_FEED) {
      line++;
      lineOffset = bufferOffset + index;
    }
    index++;
    current = buffer[index - 1];
  }

  private boolean fillBuffer() throws IOException {
    if (captureStart != NOT_CAPTURING) {
      captured.write(buffer, captureStart, fill - captureStart);
      captureStart = 0;
    }
    bufferOffset += fill;
    fill = reader.read(buffer, 0, buffer.length);
    index = 0;
    return fill != END_OF_READER;
  }

  /**
   * Creates an exception for an error at the current character.
   *
   * @param message
   *          a description of the error
   * @return the exception to throw
   */
  ParseException error(final String message) {
    return new ParseException(message, getLocation());
  }

  /**
   * Starts to capture the text from the current character on.
   */
  void startCapture() {
    captureStart = index - 1;
  }

  /**
   * Stops to capture the text before the current character.
   */
  void pauseCapture() {
    captured.write(buffer, captureStart, index - 1 - captureStart);
    captureStart = NOT_CAPTURING;
  }

  /**
   * Continues to capture the text after the current character. Instead of the text since the
   * capture was paused, up to and including the current character, a single one is captured.
   *
   * @param replacement
   *          the character to capture instead
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void resumeCapture(final char replacement) throws IOException {
    captured.write(replacement);
    advance();
    startCapture();
  }

  /**
   * Ends the capture before the current character.
   *
   * @return the captured text
   */
  String endCapture() {
    pauseCapture();
    final String text = captured.toString();
    captured.reset();
    return text;
  }

}
