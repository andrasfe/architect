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
import java.io.Reader;
import java.io.StringReader;


/**
 * The characters of a JSON text, one at a time. The input is read in chunks into a buffer. Knows
 * the location of the current character and can capture a range of the text, even if this range
 * exceeds the buffer. Without a call to {@link #open(Reader, int)}, the text is empty.
 *
 * <pre>
 * |                      bufferOffset
 *                        v
 * [a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p|q|r|s|t]        &lt; input
 *                       [l|m|n|o|p|q|r|s|t|?|?]    &lt; buffer
 *                          ^               ^
 *                       |  index           fill
 * </pre>
 */
class JsonInput {

  /** The current character after the end of the text, also returned by readers at their end. */
  private static final int END_OF_TEXT = -1;

  /** The character that ends a line. */
  private static final char LINE_FEED = '\n';

  /** The value of {@link #captureStart} while no text is captured. */
  private static final int NOT_CAPTURING = -1;

  /** The captured text that is not in the buffer anymore. */
  private final StringBuilder captured = new StringBuilder();

  /** The reader that provides the text. */
  private Reader reader = new StringReader("");

  /** The chunk of the text that has been read last. */
  private char[] buffer = new char[1];

  /** The position of the buffer's first character in the text. */
  private int bufferOffset;

  /** The position in the buffer that follows the current character. */
  private int index;

  /** The number of characters in the buffer, or {@link #END_OF_TEXT} if there are no more. */
  private int fill;

  /** The number of the current line, starting at 1. */
  private int line;

  /** The position of the current line's first character in the text. */
  private int lineOffset;

  /** The current character or {@link #END_OF_TEXT}. */
  private int current = END_OF_TEXT;

  /** The position in the buffer where the captured range starts, or {@link #NOT_CAPTURING}. */
  private int captureStart;

  /**
   * Starts to read a new text. The first character becomes the current one with the first call to
   * {@link #read()}. Text that has been captured before without a call to {@link #endCapture()}
   * is kept.
   *
   * @param source
   *          the reader to read the text from
   * @param bufferSize
   *          the number of characters to read at once
   */
  void open(final Reader source, final int bufferSize) {
    reader = source;
    buffer = new char[bufferSize];
    bufferOffset = 0;
    index = 0;
    fill = 0;
    line = 1;
    lineOffset = 0;
    current = 0;
    captureStart = NOT_CAPTURING;
  }

  /**
   * Returns the current character.
   *
   * @return the current character, or a negative number at the end of the text
   */
  int getCurrent() {
    return current;
  }

  /**
   * Indicates whether all characters have been read.
   *
   * @return <code>true</code> if there is no current character anymore
   */
  boolean isEndOfText() {
    return current == END_OF_TEXT;
  }

  /**
   * Proceeds to the next character. Must not be called again after the end of the text has been
   * reached.
   *
   * @throws IOException
   *           if the reader fails
   */
  void read() throws IOException {
    if (index == fill) {
      fillBuffer();
      if (fill == END_OF_TEXT) {
        current = END_OF_TEXT;
        index++;
        return;
      }
    }
    if (current == LINE_FEED) {
      line++;
      lineOffset = bufferOffset + index;
    }
    index++;
    current = buffer[index - 1];
  }

  private void fillBuffer() throws IOException {
    if (captureStart != NOT_CAPTURING) {
      captured.append(buffer, captureStart, fill - captureStart);
      captureStart = 0;
    }
    bufferOffset += fill;
    fill = reader.read(buffer, 0, buffer.length);
    index = 0;
  }

  /**
   * Starts or continues to capture text, beginning with the current character.
   */
  void startCapture() {
    captureStart = index - 1;
  }

  /**
   * Interrupts capturing. The current character is not captured anymore.
   */
  void pauseCapture() {
    captured.append(buffer, captureStart, index - 1 - captureStart);
    captureStart = NOT_CAPTURING;
  }

  /**
   * Adds a character to the captured text that is not taken from the input. To be used while
   * capturing is paused.
   *
   * @param character
   *          the character to add
   */
  void appendToCapture(final char character) {
    captured.append(character);
  }

  /**
   * Ends capturing. The current character is not captured anymore.
   *
   * @return the entire captured text
   */
  String endCapture() {
    final int length = index - 1 - captureStart;
    final String text;
    if (captured.length() == 0) {
      text = new String(buffer, captureStart, length);
    } else {
      text = captured.append(buffer, captureStart, length).toString();
      captured.setLength(0);
    }
    captureStart = NOT_CAPTURING;
    return text;
  }

  /**
   * Creates an exception which tells that something else than the current character is required.
   *
   * @param expected
   *          a description of the required input
   * @return the exception to throw
   */
  ParseException expected(final String expected) {
    return error(isEndOfText() ? "Unexpected end of input" : "Expected " + expected);
  }

  /**
   * Creates an exception for an error at the current character.
   *
   * @param message
   *          a description of the error, without the location
   * @return the exception to throw
   */
  ParseException error(final String message) {
    return new ParseException(message, getLocation());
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

}
