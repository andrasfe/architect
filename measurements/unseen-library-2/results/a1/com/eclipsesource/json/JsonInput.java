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
 * The text a {@link JsonParser} reads, one character or one run of characters at a time. Keeps track
 * of the location of the current character and can capture characters while they are read.
 */
final class JsonInput {

  /**
   * The value of {@link #getCurrent()} after the last character.
   */
  private static final int END_OF_TEXT = -1;

  /**
   * The value of {@link #captureStart} while no characters are captured.
   */
  private static final int NOT_CAPTURING = -1;

  /*
   * |                      bufferOffset
   *                        v
   * [a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p|q|r|s|t]        < input
   *                       [l|m|n|o|p|q|r|s|t|?|?]    < buffer
   *                          ^               ^
   *                       |  index           fill
   */

  /** Where the text comes from. There is none before {@link #open(Reader, int)}. */
  private Reader reader = new StringReader("");

  /** The part of the text that was read from the reader last. */
  private char[] buffer = {};

  /** The offset of the first character of the buffer in the text. */
  private int bufferOffset;

  /** The index of the character that follows the current one in the buffer. */
  private int index;

  /** The number of characters in the buffer, or -1 when the reader has no more. */
  private int fill;

  /** The number of the current line, starting at 1. */
  private int line;

  /** The offset of the first character of the current line in the text. */
  private int lineOffset;

  /** The current character, or {@link #END_OF_TEXT}. */
  private int current;

  /**
   * The captured characters that are no longer in the buffer. They outlive a parse that fails while
   * capturing: the next capture of this input then starts with them. Kept for
   * compatibility.
   */
  private final CharArrayWriter captured = new CharArrayWriter();

  /** The index of the first captured character in the buffer, or {@link #NOT_CAPTURING}. */
  private int captureStart = NOT_CAPTURING;

  /**
   * Starts to read a new text. Its first character has to be {@link #read()} before it is current.
   *
   * @param textReader
   *          the reader to read the text from
   * @param bufferSize
   *          the number of characters to request from the reader at once
   */
  void open(final Reader textReader, final int bufferSize) {
    reader = textReader;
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
   * Makes the next character of the text the current one.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void read() throws IOException {
    if (index == fill) {
      refill();
      if (fill == END_OF_TEXT) {
        current = END_OF_TEXT;
        index++;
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

  private void refill() throws IOException {
    if (captureStart != NOT_CAPTURING) {
      captured.write(buffer, captureStart, fill - captureStart);
      captureStart = 0;
    }
    bufferOffset += fill;
    fill = reader.read(buffer, 0, buffer.length);
    index = 0;
  }

  /**
   * Reads on to the first character that is not whitespace.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void skipWhiteSpace() throws IOException {
    while (current == ' ' || current == '\t' || current == '\n' || current == '\r') {
      read();
    }
  }

  /**
   * Reads on to the first character that is not a decimal digit.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void skipDigits() throws IOException {
    while (isAtDigit()) {
      read();
    }
  }

  /**
   * Reads on to the first character that does not stand for itself in a string: a quote, a
   * backslash, a control character, or the end of the text.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void skipPlainCharacters() throws IOException {
    while (current >= StringEscapes.FIRST_PLAIN_CHARACTER && current != '"' && current != '\\') {
      read();
    }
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
   * Tells whether the current character is the given one.
   *
   * @param character
   *          the character to compare with
   * @return whether it is the current one
   */
  boolean isAt(final char character) {
    return current == character;
  }

  /**
   * Tells whether the current character is a decimal digit.
   *
   * @return whether the current character is one of 0 to 9
   */
  boolean isAtDigit() {
    return current >= '0' && current <= '9';
  }

  /**
   * Tells whether all characters have been read.
   *
   * @return whether there is no current character any more
   */
  boolean isAtEnd() {
    return current == END_OF_TEXT;
  }

  /**
   * Starts or resumes to capture characters, beginning with the current one.
   */
  void startCapture() {
    captureStart = index - 1;
  }

  /**
   * Interrupts capturing before the current character.
   */
  void pauseCapture() {
    captured.write(buffer, captureStart, index - 1 - captureStart);
    captureStart = NOT_CAPTURING;
  }

  /**
   * Adds a character that is not in the text to the captured ones, while capturing is paused.
   *
   * @param character
   *          the character to add
   */
  void capture(final char character) {
    captured.write(character);
  }

  /**
   * Ends capturing before the current character.
   *
   * @return all characters captured since the last call of this method
   */
  String endCapture() {
    if (captured.size() == 0) {
      final String result = new String(buffer, captureStart, index - 1 - captureStart);
      captureStart = NOT_CAPTURING;
      return result;
    }
    pauseCapture();
    final String result = captured.toString();
    captured.reset();
    return result;
  }

  /**
   * Returns the location of the current character.
   *
   * @return the current location
   */
  Location getLocation() {
    return new Location(bufferOffset + index - 1, line, bufferOffset + index - lineOffset);
  }

  /**
   * Something that reads from a string or writes to one, and so causes no I/O error itself.
   */
  @FunctionalInterface
  interface StringAction {

    /**
     * Reads or writes.
     *
     * @throws IOException
     *           if code of a caller that runs meanwhile, such as a handler or an iterator, throws one
     */
    void run() throws IOException;

    /**
     * Runs an action for a caller that does not expect an {@link IOException}. If there is one all
     * the same, it becomes the cause of a <code>RuntimeException</code>.
     *
     * @param action
     *          the action to run
     */
    static void perform(final StringAction action) {
      try {
        action.run();
      } catch (IOException exception) {
        throw new RuntimeException(exception);
      }
    }

  }

}
