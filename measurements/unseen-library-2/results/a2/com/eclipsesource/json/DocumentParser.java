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
 * Parses the JSON value in a text and reports its parts to a handler.
 *
 * @param <A>
 *          the type of the handler's arrays
 * @param <O>
 *          the type of the handler's objects
 */
final class DocumentParser<A, O> {

  /** The number of arrays and objects that may be nested in each other. */
  private static final int MAX_NESTING_LEVEL = 1000;

  /** The text to parse. */
  private final TextInput input;

  /** The tokens of the text. */
  private final Tokenizer tokens;

  /** The handler to report to. */
  private final JsonHandler<A, O> handler;

  /** The number of arrays and objects that have been entered and not left. */
  private int nestingLevel;

  /**
   * Creates a parser.
   *
   * @param text
   *          the text to parse
   * @param eventHandler
   *          the handler to report to
   */
  DocumentParser(final TextInput text, final JsonHandler<A, O> eventHandler) {
    input = text;
    tokens = new Tokenizer(text);
    handler = eventHandler;
  }

  /**
   * Parses the entire text, which must contain one value, optionally padded with whitespace. When
   * this fails, the arrays and objects that have been entered still count for the next text.
   *
   * @throws IOException
   *           if an I/O error occurs in the reader
   */
  void parse() throws IOException {
    tokens.skipWhiteSpace();
    parseValue();
    tokens.skipWhiteSpace();
    if (input.getCurrent() != TextInput.END_OF_TEXT) {
      throw input.error("Unexpected character");
    }
  }

  private void parseValue() throws IOException {
    switch (input.getCurrent()) {
      case 'n':
        handler.startNull();
        tokens.readLiteral("null");
        handler.endNull();
        break;
      case 't':
        parseBoolean(true);
        break;
      case 'f':
        parseBoolean(false);
        break;
      case '"':
        handler.startString();
        handler.endString(tokens.readString());
        break;
      case '[':
        parseArray();
        break;
      case '{':
        parseObject();
        break;
      default:
        if (!tokens.isNumber()) {
          throw tokens.expected("value");
        }
        handler.startNumber();
        handler.endNumber(tokens.readNumber());
        break;
    }
  }

  private void parseBoolean(final boolean value) throws IOException {
    handler.startBoolean();
    tokens.readLiteral(Boolean.toString(value));
    handler.endBoolean(value);
  }

  private void parseArray() throws IOException {
    final A array = handler.startArray();
    parseNested(() -> parseElement(array), ']');
    handler.endArray(array);
  }

  private void parseElement(final A array) throws IOException {
    tokens.skipWhiteSpace();
    handler.startArrayValue(array);
    parseValue();
    handler.endArrayValue(array);
    tokens.skipWhiteSpace();
  }

  private void parseObject() throws IOException {
    final O object = handler.startObject();
    parseNested(() -> parseMember(object), '}');
    handler.endObject(object);
  }

  private void parseMember(final O object) throws IOException {
    tokens.skipWhiteSpace();
    handler.startObjectName(object);
    final String name = parseName();
    handler.endObjectName(object, name);
    tokens.skipWhiteSpace();
    tokens.require(':');
    tokens.skipWhiteSpace();
    handler.startObjectValue(object, name);
    parseValue();
    handler.endObjectValue(object, name);
    tokens.skipWhiteSpace();
  }

  private String parseName() throws IOException {
    if (!tokens.isString()) {
      throw tokens.expected("name");
    }
    return tokens.readString();
  }

  /**
   * Parses the content of an array or object, from the opening bracket, which is known to be the
   * current character, to the closing one.
   *
   * @param part
   *          parses one element or member, including the whitespace around it
   * @param closingBracket
   *          the character that ends the content
   */
  private void parseNested(final Part part, final char closingBracket) throws IOException {
    input.advance();
    nestingLevel++;
    if (nestingLevel > MAX_NESTING_LEVEL) {
      throw input.error("Nesting too deep");
    }
    tokens.skipWhiteSpace();
    if (!tokens.skip(closingBracket)) {
      do {
        part.parse();
      } while (tokens.skip(','));
      if (!tokens.skip(closingBracket)) {
        throw tokens.expected("',' or '" + closingBracket + "'");
      }
    }
    nestingLevel--;
  }

  /**
   * One of the parts of an array or object that are separated by commas.
   */
  @FunctionalInterface
  private interface Part {

    /**
     * Parses the part.
     *
     * @throws IOException
     *           if an I/O error occurs in the reader
     */
    void parse() throws IOException;

  }

}
