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

import java.io.IOException;


/**
 * Reads the tokens of JSON text: strings, numbers, literals, and structural characters.
 */
final class Tokenizer {

  /** The first character that may appear in a string without being escaped. */
  private static final char FIRST_STRING_CHARACTER = ' ';

  /** The character that starts and ends a string. */
  private static final char QUOTE = '"';

  /** The character that starts an escape sequence. */
  private static final char ESCAPE = '\\';

  /** The characters that follow ESCAPE in the sequences that stand for a certain character. */
  private static final String ESCAPE_CODES = "\"/\\bfnrt";

  /** The characters that these sequences stand for, in the same order. */
  private static final String ESCAPED_CHARACTERS = "\"/\\\b\f\n\r\t";

  /** The character that follows ESCAPE in the sequences that contain the code of a character. */
  private static final char UNICODE_ESCAPE = 'u';

  /** The digits in unicode escape sequences. */
  private static final String HEX_DIGITS = "0123456789abcdefABCDEF";

  /** The number of digits in a unicode escape sequence. */
  private static final int UNICODE_ESCAPE_LENGTH = 4;

  /** The base of the digits in unicode escape sequences. */
  private static final int HEX_RADIX = 16;

  /** The text to read from. */
  private final TextInput input;

  /**
   * Creates a tokenizer.
   *
   * @param text
   *          the text to read from
   */
  Tokenizer(final TextInput text) {
    input = text;
  }

  /**
   * Skips any whitespace.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void skipWhiteSpace() throws IOException {
    while (isWhiteSpace(input.getCurrent())) {
      input.advance();
    }
  }

  /**
   * Skips the given character if it is the current one.
   *
   * @param character
   *          the character to skip
   * @return <code>true</code> if the character has been skipped
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  boolean skip(final char character) throws IOException {
    if (input.getCurrent() != character) {
      return false;
    }
    input.advance();
    return true;
  }

  /**
   * Skips the given character, which must be the current one.
   *
   * @param character
   *          the character to skip
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void require(final char character) throws IOException {
    if (!skip(character)) {
      throw expected("'" + character + "'");
    }
  }

  /**
   * Reads a literal. Its first character is known to be the current one.
   *
   * @param literal
   *          the text of the literal
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void readLiteral(final String literal) throws IOException {
    input.advance();
    for (int index = 1; index < literal.length(); index++) {
      require(literal.charAt(index));
    }
  }

  /**
   * Reads a string. Its opening quote is known to be the current character.
   *
   * @return the characters of the string
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  String readString() throws IOException {
    input.advance();
    input.startCapture();
    while (input.getCurrent() != QUOTE) {
      if (input.getCurrent() == ESCAPE) {
        input.pauseCapture();
        input.resumeCapture(readEscapedCharacter());
      } else if (input.getCurrent() < FIRST_STRING_CHARACTER) {
        throw expected("valid string character");
      } else {
        input.advance();
      }
    }
    final String string = input.endCapture();
    input.advance();
    return string;
  }

  private char readEscapedCharacter() throws IOException {
    input.advance();
    if (input.getCurrent() == UNICODE_ESCAPE) {
      return readHexCode();
    }
    final int index = ESCAPE_CODES.indexOf(input.getCurrent());
    if (index < 0) {
      throw expected("valid escape sequence");
    }
    return ESCAPED_CHARACTERS.charAt(index);
  }

  private char readHexCode() throws IOException {
    int code = 0;
    for (int i = 0; i < UNICODE_ESCAPE_LENGTH; i++) {
      input.advance();
      if (HEX_DIGITS.indexOf(input.getCurrent()) < 0) {
        throw expected("hexadecimal digit");
      }
      code = code * HEX_RADIX + Character.digit(input.getCurrent(), HEX_RADIX);
    }
    return (char)code;
  }

  /**
   * Returns whether the current character starts a string.
   *
   * @return <code>true</code> if there is a quote
   */
  boolean isString() {
    return input.getCurrent() == QUOTE;
  }

  /**
   * Returns whether the current character starts a number.
   *
   * @return <code>true</code> if there is a digit or a minus sign
   */
  boolean isNumber() {
    return input.getCurrent() == '-' || isDigit(input.getCurrent());
  }

  /**
   * Reads a number.
   *
   * @return the text of the number
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  String readNumber() throws IOException {
    input.startCapture();
    skip('-');
    if (!skip('0')) {
      readDigits();
    }
    if (skip('.')) {
      readDigits();
    }
    if (skip('e') || skip('E')) {
      if (!skip('+')) {
        skip('-');
      }
      readDigits();
    }
    return input.endCapture();
  }

  private void readDigits() throws IOException {
    if (!isDigit(input.getCurrent())) {
      throw expected("digit");
    }
    while (isDigit(input.getCurrent())) {
      input.advance();
    }
  }

  /**
   * Creates an exception for a current character that is not allowed.
   *
   * @param expected
   *          a description of what is allowed
   * @return the exception to throw
   */
  ParseException expected(final String expected) {
    return input.error(input.getCurrent() == TextInput.END_OF_TEXT ? "Unexpected end of input"
                                                                   : "Expected " + expected);
  }

  private static boolean isWhiteSpace(final int character) {
    return character == ' ' || character == '\t' || character == '\n' || character == '\r';
  }

  private static boolean isDigit(final int character) {
    return character >= '0' && character <= '9';
  }

}
