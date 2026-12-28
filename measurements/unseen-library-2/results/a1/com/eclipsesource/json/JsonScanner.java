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
 * Reads the smallest parts of a JSON text: literals, strings, numbers and punctuation. Every method
 * expects the first character of its part to be the current one of the input, and leaves the
 * character that follows the part as the current one.
 */
final class JsonScanner {

  /** The number of hexadecimal digits in a Unicode escape sequence. */
  private static final int UNICODE_ESCAPE_DIGITS = 4;

  /** The base of the digits in a Unicode escape sequence. */
  private static final int HEX_RADIX = 16;

  /** The text to read from. */
  private final JsonInput input;

  /**
   * Creates a scanner for the given text.
   *
   * @param text
   *          the text to read from
   */
  JsonScanner(final JsonInput text) {
    input = text;
  }

  /**
   * Reads on if the current character is the given one.
   *
   * @param expected
   *          the character to accept
   * @return whether the character was there
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  boolean accept(final char expected) throws IOException {
    final boolean found = input.isAt(expected);
    if (found) {
      input.read();
    }
    return found;
  }

  /**
   * Reads a character that has to be there.
   *
   * @param character
   *          the character to read
   * @param expected
   *          describes what could have been there, for the error message
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void readRequired(final char character, final String expected) throws IOException {
    if (!accept(character)) {
      throw expected(expected);
    }
  }

  /**
   * Reads a literal.
   *
   * @param literal
   *          the literal that begins with the current character
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void readLiteral(final String literal) throws IOException {
    input.read();
    for (int i = 1; i < literal.length(); i++) {
      final char character = literal.charAt(i);
      if (!accept(character)) {
        throw expected("'" + character + "'");
      }
    }
  }

  /**
   * Reads a string, including its quotes.
   *
   * @return the characters the string stands for
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  String readString() throws IOException {
    input.read();
    input.startCapture();
    input.skipPlainCharacters();
    while (!input.isAt('"')) {
      if (!input.isAt('\\')) {
        throw expected("valid string character");
      }
      input.pauseCapture();
      readEscape();
      input.startCapture();
      input.skipPlainCharacters();
    }
    final String string = input.endCapture();
    input.read();
    return string;
  }

  private void readEscape() throws IOException {
    input.read();
    if (input.isAt('u')) {
      input.capture(readUnicodeDigits());
    } else if (StringEscapes.isShortEscape(input.getCurrent())) {
      input.capture(StringEscapes.unescape((char)input.getCurrent()));
    } else {
      throw expected("valid escape sequence");
    }
    input.read();
  }

  private char readUnicodeDigits() throws IOException {
    int code = 0;
    for (int i = 0; i < UNICODE_ESCAPE_DIGITS; i++) {
      input.read();
      if (!isHexDigit(input.getCurrent())) {
        throw expected("hexadecimal digit");
      }
      code = code * HEX_RADIX + Character.digit(input.getCurrent(), HEX_RADIX);
    }
    return (char)code;
  }

  private static boolean isHexDigit(final int character) {
    return character >= '0' && character <= '9'
        || character >= 'a' && character <= 'f'
        || character >= 'A' && character <= 'F';
  }

  /**
   * Reads a number.
   *
   * @return the number as it is written in the text
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  String readNumber() throws IOException {
    input.startCapture();
    accept('-');
    if (!accept('0')) {
      readDigits();
    }
    if (accept('.')) {
      readDigits();
    }
    if (accept('e') || accept('E')) {
      if (!accept('+')) {
        accept('-');
      }
      readDigits();
    }
    return input.endCapture();
  }

  private void readDigits() throws IOException {
    if (!input.isAtDigit()) {
      throw expected("digit");
    }
    input.skipDigits();
  }

  /**
   * Creates the exception for a current character that is not what the syntax asks for.
   *
   * @param expected
   *          describes what should have been there
   * @return the exception to throw
   */
  ParseException expected(final String expected) {
    return error(input.isAtEnd() ? "Unexpected end of input" : "Expected " + expected);
  }

  /**
   * Creates an exception that names the current location.
   *
   * @param message
   *          describes the error
   * @return the exception to throw
   */
  ParseException error(final String message) {
    return new ParseException(message, input.getLocation());
  }

}
