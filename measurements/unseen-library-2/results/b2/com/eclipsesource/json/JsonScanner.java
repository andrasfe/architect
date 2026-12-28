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
 * Recognizes the lexical elements of a JSON text: strings, numbers, literals, punctuation, and
 * whitespace. Every method expects its element to start at the current character of the input, and
 * leaves the input at the first character that follows the element.
 */
final class JsonScanner {

  /** The number of hexadecimal digits in a unicode escape sequence. */
  private static final int UNICODE_DIGITS = 4;

  /** The base of hexadecimal numbers. */
  private static final int HEX_RADIX = 16;

  /** The text to scan. */
  private final JsonInput input;

  JsonScanner(final JsonInput text) {
    input = text;
  }

  /**
   * Skips any whitespace.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void skipWhiteSpace() throws IOException {
    while (input.isAt(' ') || input.isAt('\t') || input.isAt('\n') || input.isAt('\r')) {
      input.advance();
    }
  }

  /**
   * Skips the given character if it is the current one.
   *
   * @param ch
   *          the character to skip
   * @return {@code true} if the character has been skipped
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  boolean skip(final char ch) throws IOException {
    boolean found = input.isAt(ch);
    if (found) {
      input.advance();
    }
    return found;
  }

  /**
   * Skips the given character.
   *
   * @param ch
   *          the character to skip
   * @throws IOException
   *           if an I/O error occurs in the reader
   * @throws ParseException
   *           if the current character is a different one
   */
  void skipRequired(final char ch) throws IOException {
    if (!skip(ch)) {
      throw input.expected("'" + ch + "'");
    }
  }

  /**
   * Skips the given literal, whose first character has been recognized already.
   *
   * @param literal
   *          the text of the literal
   * @throws IOException
   *           if an I/O error occurs in the reader
   * @throws ParseException
   *           if the text differs from the literal
   */
  void skipLiteral(final String literal) throws IOException {
    input.advance();
    for (int index = 1; index < literal.length(); index++) {
      skipRequired(literal.charAt(index));
    }
  }

  /**
   * Reads a string.
   *
   * @return the content of the string, without quotes and escape sequences
   * @throws IOException
   *           if an I/O error occurs in the reader
   * @throws ParseException
   *           if the string contains invalid characters or does not end
   */
  String readString() throws IOException {
    input.advance();
    input.startCapture();
    while (!input.isAt('"')) {
      if (input.isAt('\\')) {
        input.pauseCapture();
        readEscapeSequence();
        input.startCapture();
      } else if (input.isEndOfText() || JsonEscape.isControlCharacter(input.getCurrent())) {
        throw input.expected("valid string character");
      } else {
        input.advance();
      }
    }
    String string = input.endCapture();
    input.advance();
    return string;
  }

  /**
   * Indicates whether the current character is one that a number can start with.
   *
   * @return {@code true} if a number starts here
   */
  boolean isAtNumber() {
    return input.isAt('-') || isAtDigit();
  }

  /**
   * Reads a number.
   *
   * @return the text of the number
   * @throws IOException
   *           if an I/O error occurs in the reader
   * @throws ParseException
   *           if the number is incomplete
   */
  String readNumber() throws IOException {
    input.startCapture();
    skip('-');
    if (!skip('0')) {
      skipDigits();
    }
    if (skip('.')) {
      skipDigits();
    }
    if (skip('e') || skip('E')) {
      if (!skip('+')) {
        skip('-');
      }
      skipDigits();
    }
    return input.endCapture();
  }

  private void readEscapeSequence() throws IOException {
    input.advance();
    if (input.isAt(JsonEscape.UNICODE_CODE)) {
      input.capture(readUnicodeEscape());
    } else if (JsonEscape.isCode(input.getCurrent())) {
      input.capture(JsonEscape.decode(input.getCurrent()));
    } else {
      throw input.expected("valid escape sequence");
    }
    input.advance();
  }

  private char readUnicodeEscape() throws IOException {
    int codeUnit = 0;
    for (int i = 0; i < UNICODE_DIGITS; i++) {
      input.advance();
      if (!isAtHexDigit()) {
        throw input.expected("hexadecimal digit");
      }
      codeUnit = codeUnit * HEX_RADIX + Character.digit(input.getCurrent(), HEX_RADIX);
    }
    return (char)codeUnit;
  }

  private void skipDigits() throws IOException {
    if (!isAtDigit()) {
      throw input.expected("digit");
    }
    while (isAtDigit()) {
      input.advance();
    }
  }

  private boolean isAtHexDigit() {
    return isAtDigit() || isBetween('a', 'f') || isBetween('A', 'F');
  }

  private boolean isAtDigit() {
    return isBetween('0', '9');
  }

  private boolean isBetween(final char first, final char last) {
    return input.getCurrent() >= first && input.getCurrent() <= last;
  }

}
