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

import java.io.IOException;

/**
 * Reads the parts of a JSON text that contain no other values: literals, strings, numbers, and the
 * whitespace between them. Each method starts at the current character of the input and stops at
 * the first one that does not belong to the part it reads.
 */
final class TokenReader {

  /**
   * The character around a string.
   */
  private static final char QUOTE = '"';

  /**
   * The character that starts an escape sequence.
   */
  private static final char BACKSLASH = '\\';

  /**
   * The character before a negative number.
   */
  private static final char MINUS = '-';

  /**
   * The characters that may follow a backslash and form an escape sequence with it.
   */
  private static final String ESCAPE_LETTERS = "\"/\\bfnrt";

  /**
   * The characters that these escape sequences stand for, in the same order.
   */
  private static final String ESCAPED_CHARACTERS = "\"/\\\b\f\n\r\t";

  /**
   * The character that starts a unicode escape after a backslash.
   */
  private static final char CODE_LETTER = 'u';

  /**
   * The first character that a string may contain unescaped.
   */
  private static final char FIRST_PRINTABLE = ' ';

  /**
   * How many hexadecimal digits a unicode escape has.
   */
  private static final int CODE_LENGTH = 4;

  /**
   * The radix of the digits in a unicode escape.
   */
  private static final int CODE_RADIX = 16;

  /**
   * The text to read.
   */
  private final JsonInput input;

  TokenReader(final JsonInput text) {
    input = text;
  }

  boolean isAtString() {
    return input.current() == QUOTE;
  }

  boolean isAtNumber() {
    return input.current() == MINUS || isDigit();
  }

  void skipWhiteSpace() throws IOException {
    while (isWhiteSpace()) {
      input.read();
    }
  }

  /**
   * Reads the rest of a literal whose first character is the current one.
   *
   * @param literal
   *          the whole literal
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void readLiteral(final String literal) throws IOException {
    input.read();
    for (int i = 1; i < literal.length(); i++) {
      final char expected = literal.charAt(i);
      if (!input.skipIf(expected)) {
        throw input.unexpected("'" + expected + "'");
      }
    }
  }

  /**
   * Reads a string whose opening quote is the current character.
   *
   * @return the content of the string, without quotes and escapes
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  String readString() throws IOException {
    input.read();
    input.startCapture();
    while (input.current() != QUOTE) {
      if (input.current() == BACKSLASH) {
        input.pauseCapture();
        readEscape();
        input.startCapture();
      } else if (input.current() < FIRST_PRINTABLE) {
        throw input.unexpected("valid string character");
      } else {
        input.read();
      }
    }
    final String string = input.endCapture();
    input.read();
    return string;
  }

  private void readEscape() throws IOException {
    input.read();
    input.capture(unescape());
    input.read();
  }

  /**
   * Finds out which character an escape sequence stands for, and stops at its last character.
   *
   * @return the character that the sequence stands for
   */
  private char unescape() throws IOException {
    if (input.current() == CODE_LETTER) {
      return readCharacterCode();
    }
    final int index = ESCAPE_LETTERS.indexOf(input.current());
    if (index < 0) {
      throw input.unexpected("valid escape sequence");
    }
    return ESCAPED_CHARACTERS.charAt(index);
  }

  private char readCharacterCode() throws IOException {
    int code = 0;
    for (int i = 0; i < CODE_LENGTH; i++) {
      input.read();
      if (!isHexDigit()) {
        throw input.unexpected("hexadecimal digit");
      }
      code = code * CODE_RADIX + Character.digit(input.current(), CODE_RADIX);
    }
    return (char) code;
  }

  /**
   * Reads a number whose first character, a digit or a minus sign, is the current one.
   *
   * @return the number as it is written
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  String readNumber() throws IOException {
    input.startCapture();
    input.skipIf(MINUS);
    if (!input.skipIf('0')) {
      readDigits();
    }
    if (input.skipIf('.')) {
      readDigits();
    }
    if (input.skipIf('e') || input.skipIf('E')) {
      if (!input.skipIf('+')) {
        input.skipIf(MINUS);
      }
      readDigits();
    }
    return input.endCapture();
  }

  private void readDigits() throws IOException {
    if (!isDigit()) {
      throw input.unexpected("digit");
    }
    while (isDigit()) {
      input.read();
    }
  }

  private boolean isWhiteSpace() {
    final int character = input.current();
    return character == ' ' || character == '\t' || character == '\n' || character == '\r';
  }

  private boolean isDigit() {
    return input.current() >= '0' && input.current() <= '9';
  }

  private boolean isHexDigit() {
    final int character = input.current();
    return isDigit()
        || character >= 'a' && character <= 'f'
        || character >= 'A' && character <= 'F';
  }

}
