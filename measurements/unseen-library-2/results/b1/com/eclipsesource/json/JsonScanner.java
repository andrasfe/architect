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


/**
 * Recognizes the tokens of a JSON text: literals, strings, numbers, and single characters.
 */
final class JsonScanner {

  /** The characters that stand for a special character when they follow a backslash. */
  private static final String ESCAPE_CODES = "\"/\\bfnrt";

  /** The characters that the {@link #ESCAPE_CODES} stand for, in the same order. */
  private static final String ESCAPED_CHARACTERS = "\"/\\\b\f\n\r\t";

  /** The escape code that is followed by the hexadecimal digits of a character. */
  private static final char UNICODE_ESCAPE_CODE = 'u';

  /** The number of hexadecimal digits in a unicode escape sequence. */
  private static final int UNICODE_ESCAPE_LENGTH = 4;

  /** The base of the digits in a unicode escape sequence. */
  private static final int HEX_RADIX = 16;

  /** The text to scan. */
  private final CharacterInput input;

  /**
   * Creates a scanner for the given text.
   *
   * @param text
   *          the text to scan
   */
  JsonScanner(final CharacterInput text) {
    input = text;
  }

  /**
   * Detects whether the current character starts a number.
   *
   * @return <code>true</code> if the current character is a minus sign or a digit
   */
  boolean isAtNumber() {
    return input.isAt('-') || isDigit();
  }

  /**
   * Moves to the next character that is not whitespace.
   *
   * @throws IOException
   *           if the input fails
   */
  void skipWhiteSpace() throws IOException {
    while (isWhiteSpace()) {
      input.advance();
    }
  }

  /**
   * Passes the current character if it is the given one.
   *
   * @param character
   *          the character to look for
   * @return <code>true</code> if the character has been passed
   * @throws IOException
   *           if the input fails
   */
  boolean readChar(final char character) throws IOException {
    if (!input.isAt(character)) {
      return false;
    }
    input.advance();
    return true;
  }

  /**
   * Passes the given literal. The current character must be the first one of the literal.
   *
   * @param literal
   *          the literal to pass
   * @throws IOException
   *           if the input fails
   */
  void readLiteral(final String literal) throws IOException {
    input.advance();
    for (int i = 1; i < literal.length(); i++) {
      if (!readChar(literal.charAt(i))) {
        throw input.expected("'" + literal.charAt(i) + "'");
      }
    }
  }

  /**
   * Passes a string. The current character must be the opening quote.
   *
   * @return the string that has been read, without quotes and escape sequences
   * @throws IOException
   *           if the input fails
   */
  String readString() throws IOException {
    input.advance();
    input.startCapture();
    while (!input.isAt('"')) {
      if (isControlCharacter()) {
        throw input.expected("valid string character");
      }
      if (input.isAt('\\')) {
        input.pauseCapture();
        input.capture(readEscapedCharacter());
        input.advance();
        input.startCapture();
      } else {
        input.advance();
      }
    }
    String string = input.endCapture();
    input.advance();
    return string;
  }

  /**
   * Passes a number.
   *
   * @return the number as it is written in the text
   * @throws IOException
   *           if the input fails
   */
  String readNumber() throws IOException {
    input.startCapture();
    readChar('-');
    if (!readChar('0')) {
      readDigits();
    }
    if (readChar('.')) {
      readDigits();
    }
    if (readChar('e') || readChar('E')) {
      if (!readChar('+')) {
        readChar('-');
      }
      readDigits();
    }
    return input.endCapture();
  }

  private void readDigits() throws IOException {
    if (!isDigit()) {
      throw input.expected("digit");
    }
    while (isDigit()) {
      input.advance();
    }
  }

  // Starts at the backslash and stops at the last character of the escape sequence.
  private char readEscapedCharacter() throws IOException {
    input.advance();
    int code = ESCAPE_CODES.indexOf(input.getCurrent());
    if (code >= 0) {
      return ESCAPED_CHARACTERS.charAt(code);
    }
    if (!input.isAt(UNICODE_ESCAPE_CODE)) {
      throw input.expected("valid escape sequence");
    }
    return readUnicodeCharacter();
  }

  // Starts at the escape code and stops at the last of the hexadecimal digits.
  private char readUnicodeCharacter() throws IOException {
    int character = 0;
    for (int i = 0; i < UNICODE_ESCAPE_LENGTH; i++) {
      input.advance();
      if (!isHexDigit()) {
        throw input.expected("hexadecimal digit");
      }
      character = character * HEX_RADIX + Character.digit(input.getCurrent(), HEX_RADIX);
    }
    return (char)character;
  }

  private boolean isDigit() {
    int current = input.getCurrent();
    return current >= '0' && current <= '9';
  }

  private boolean isWhiteSpace() {
    return input.isAt(' ') || input.isAt('\t') || input.isAt('\n') || input.isAt('\r');
  }

  private boolean isHexDigit() {
    int current = input.getCurrent();
    return isDigit() || current >= 'a' && current <= 'f' || current >= 'A' && current <= 'F';
  }

  // The end of the text counts as well, as it is not allowed in a string either.
  private boolean isControlCharacter() {
    return input.getCurrent() < ' ';
  }

}
