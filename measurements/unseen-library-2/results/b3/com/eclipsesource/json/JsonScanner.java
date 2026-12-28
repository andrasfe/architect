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


/**
 * Reads the tokens of a JSON text. A method that reads a token expects its first character to be
 * the current one of the input, and proceeds to the character that follows the token.
 */
class JsonScanner {

  /** The input to read from. */
  private final JsonInput input;

  /**
   * Creates a scanner for the given input.
   *
   * @param source
   *          the input to read from
   */
  JsonScanner(final JsonInput source) {
    input = source;
  }

  /**
   * Skips all whitespace up to the next token.
   *
   * @throws IOException
   *           if the input can not be read
   */
  void skipWhiteSpace() throws IOException {
    while (isWhiteSpace(input.getCurrent())) {
      input.read();
    }
  }

  /**
   * Indicates whether the given character is the current one.
   *
   * @param character
   *          the character to look for
   * @return <code>true</code> if the next token starts with this character
   */
  boolean isAt(final char character) {
    return input.getCurrent() == character;
  }

  /**
   * Reads the given character if it is the current one.
   *
   * @param character
   *          the character to read
   * @return <code>true</code> if the character has been read, <code>false</code> if there is
   *         another one
   * @throws IOException
   *           if the input can not be read
   */
  boolean readChar(final char character) throws IOException {
    if (!isAt(character)) {
      return false;
    }
    input.read();
    return true;
  }

  /**
   * Reads the given character and fails if there is another one.
   *
   * @param character
   *          the character to read
   * @throws IOException
   *           if the input can not be read
   */
  void readRequiredChar(final char character) throws IOException {
    if (!readChar(character)) {
      throw input.expected("'" + character + "'");
    }
  }

  /**
   * Reads a literal, the first character of which has already been recognized.
   *
   * @param literal
   *          the text of the literal
   * @throws IOException
   *           if the input can not be read
   */
  void readLiteral(final String literal) throws IOException {
    input.read();
    for (int i = 1; i < literal.length(); i++) {
      readRequiredChar(literal.charAt(i));
    }
  }

  /**
   * Reads a string.
   *
   * @return the content of the string, with all escape sequences replaced
   * @throws IOException
   *           if the input can not be read
   */
  String readString() throws IOException {
    input.read();
    input.startCapture();
    while (!isAt(StringEscapes.QUOTE)) {
      if (isAt(StringEscapes.BACKSLASH)) {
        input.pauseCapture();
        input.read();
        input.appendToCapture(readEscapedChar());
        input.read();
        input.startCapture();
      } else if (input.getCurrent() < StringEscapes.FIRST_PRINTABLE) {
        throw input.expected("valid string character");
      } else {
        input.read();
      }
    }
    final String string = input.endCapture();
    input.read();
    return string;
  }

  private char readEscapedChar() throws IOException {
    if (isAt(StringEscapes.UNICODE)) {
      return readUnicodeDigits();
    }
    final int character = StringEscapes.unescape(input.getCurrent());
    if (character < 0) {
      throw input.expected("valid escape sequence");
    }
    return (char)character;
  }

  private char readUnicodeDigits() throws IOException {
    int code = 0;
    for (int i = 0; i < StringEscapes.UNICODE_DIGITS; i++) {
      input.read();
      final int digit = StringEscapes.digitValue(input.getCurrent());
      if (digit < 0) {
        throw input.expected("hexadecimal digit");
      }
      code = code * StringEscapes.UNICODE_RADIX + digit;
    }
    return (char)code;
  }

  /**
   * Indicates whether the current character can only be the beginning of a number.
   *
   * @return <code>true</code> if there is a number to read
   */
  boolean isAtNumber() {
    return isAt('-') || isDigit(input.getCurrent());
  }

  /**
   * Reads a number.
   *
   * @return the number as it is written in the input
   * @throws IOException
   *           if the input can not be read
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
    if (!isDigit(input.getCurrent())) {
      throw input.expected("digit");
    }
    while (isDigit(input.getCurrent())) {
      input.read();
    }
  }

  private static boolean isWhiteSpace(final int character) {
    return character == ' ' || character == '\t' || character == '\n' || character == '\r';
  }

  private static boolean isDigit(final int character) {
    return character >= '0' && character <= '9';
  }

}
