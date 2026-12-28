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

import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;


/**
 * The characters of a JSON text, read in chunks from a reader and visited one by one. Keeps track of
 * the location of the current character to report errors there, and can capture the characters that
 * are passed.
 * <pre>
 *                        bufferOffset
 *                        v
 * [a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p|q|r|s|t]        &lt; input
 *                       [l|m|n|o|p|q|r|s|t|?|?]    &lt; buffer
 *                          ^               ^
 *                          index           fill
 * </pre>
 */
final class CharacterInput {

  /** Takes the place of the current character when there are no more characters. */
  private static final int END_OF_TEXT = -1;

  /** The capture start while nothing is captured. */
  private static final int NOT_CAPTURING = -1;

  /** Provides the text. */
  private Reader reader;

  /** The chunk of the text that has been read last. */
  private char[] buffer;

  /** The offset of the buffer in the text. */
  private int bufferOffset;

  /** The position in the buffer that follows the current character. */
  private int index;

  /** The number of characters in the buffer, or -1 if the reader is exhausted. */
  private int fill;

  /** The number of the current line. */
  private int line;

  /** The offset of the current line in the text. */
  private int lineOffset;

  /** The current character, or -1 at the end of the text. */
  private int current;

  /** The position in the buffer where the characters to capture start. */
  private int captureStart = NOT_CAPTURING;

  /**
   * The part of the capture that is no longer in the buffer. Not affected by {@link #open}: what a
   * failed parse leaves here becomes part of the next captured string. Callers that parse again with
   * the same parser can observe this.
   */
  private final CharArrayWriter captured = new CharArrayWriter();

  /**
   * Creates an input that has no characters until it is opened.
   */
  CharacterInput() {
    reader = new StringReader("");
    buffer = new char[0];
  }

  /**
   * Starts over with a new text and moves to its first character.
   *
   * @param textReader
   *          the reader that provides the text
   * @param bufferSize
   *          the maximum number of characters to read at once
   * @throws IOException
   *           if the reader fails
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
   * @return the current character, or -1 if there are no more characters
   */
  int getCurrent() {
    return current;
  }

  /**
   * Detects whether all characters have been passed.
   *
   * @return <code>true</code> if there is no current character
   */
  boolean isEndOfText() {
    return current == END_OF_TEXT;
  }

  /**
   * Detects whether the current character is the given one.
   *
   * @param character
   *          the character to look for
   * @return <code>true</code> if this is the current character
   */
  boolean isAt(final char character) {
    return current == character;
  }

  /**
   * Returns the location of the current character.
   *
   * @return the current location
   */
  Location getLocation() {
    int offset = bufferOffset + index - 1;
    return new Location(offset, line, offset - lineOffset + 1);
  }

  /**
   * Moves to the next character.
   *
   * @throws IOException
   *           if the reader fails
   */
  void advance() throws IOException {
    if (index == fill) {
      readChunk();
      if (fill == -1) {
        index++;
        current = END_OF_TEXT;
        return;
      }
    }
    if (isAt('\n')) {
      line++;
      lineOffset = bufferOffset + index;
    }
    index++;
    current = buffer[index - 1];
  }

  /**
   * Starts or resumes capturing, beginning with the current character.
   */
  void startCapture() {
    captureStart = index - 1;
  }

  /**
   * Stops capturing before the current character. What has been captured so far is kept.
   */
  void pauseCapture() {
    captured.write(buffer, captureStart, index - 1 - captureStart);
    captureStart = NOT_CAPTURING;
  }

  /**
   * Appends a character to the captured ones while capturing is paused.
   *
   * @param character
   *          the character to append
   */
  void capture(final char character) {
    captured.write(character);
  }

  /**
   * Stops capturing before the current character.
   *
   * @return everything that has been captured
   */
  String endCapture() {
    if (captured.size() == 0) {
      // All of it is still in the buffer, which is the usual case and saves copying it twice.
      int start = captureStart;
      captureStart = NOT_CAPTURING;
      return new String(buffer, start, index - 1 - start);
    }
    pauseCapture();
    String string = captured.toString();
    captured.reset();
    return string;
  }

  /**
   * Creates an exception for a current character that is not the expected one.
   *
   * @param expected
   *          describes what has been expected
   * @return the exception to throw
   */
  ParseException expected(final String expected) {
    if (isEndOfText()) {
      return error("Unexpected end of input");
    }
    return error("Expected " + expected);
  }

  /**
   * Creates an exception for an error at the current character.
   *
   * @param message
   *          describes the error
   * @return the exception to throw
   */
  ParseException error(final String message) {
    return new ParseException(message, getLocation());
  }

  private void readChunk() throws IOException {
    if (captureStart != NOT_CAPTURING) {
      captured.write(buffer, captureStart, fill - captureStart);
      captureStart = 0;
    }
    bufferOffset += fill;
    fill = reader.read(buffer, 0, buffer.length);
    index = 0;
  }

}
