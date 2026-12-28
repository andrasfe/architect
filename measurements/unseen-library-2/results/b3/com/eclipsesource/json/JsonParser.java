/*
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
 */
package com.eclipsesource.json;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.Objects;


/**
 * A streaming parser for JSON text. The parser reports all events to a given handler.
 * <p>
 * A parser can be used for any number of texts, one after the other. However, once a call to one
 * of the <code>parse()</code> methods has ended with an exception, a new parser should be created
 * for further texts. The failed one still holds the nesting level and the beginning of a string or
 * number of the text it could not finish, and applies them to the next text.
 * </p>
 */
public class JsonParser {

  /** The number of arrays and objects that may be nested in each other. */
  private static final int MAX_NESTING_LEVEL = 1000;

  /** The size of the input buffer for very short strings. */
  private static final int MIN_BUFFER_SIZE = 10;

  /** The size of the input buffer unless the text is known to be shorter. */
  private static final int DEFAULT_BUFFER_SIZE = 1024;

  /** Receives the parser events. */
  private final JsonHandler<?, ?> handler;

  /** The text to parse. */
  private final JsonInput input = new JsonInput();

  /** Reads the tokens from the input. */
  private final JsonScanner scanner = new JsonScanner(input);

  /** The number of arrays and objects that are currently open. */
  private int nestingLevel;

  /**
   * Creates a new JsonParser with the given handler. The parser will report all parser events to
   * this handler.
   *
   * @param eventHandler
   *          the handler to process parser events
   */
  public JsonParser(final JsonHandler<?, ?> eventHandler) {
    handler = Objects.requireNonNull(eventHandler, "handler is null");
    handler.setLocationSource(input::getLocation);
  }

  /**
   * Parses the given input string. The input must contain a valid JSON value, optionally padded
   * with whitespace.
   *
   * @param string
   *          the input string, must be valid JSON
   * @throws ParseException
   *           if the input is not valid JSON
   */
  public void parse(final String string) {
    Objects.requireNonNull(string, "string is null");
    final int bufferSize =
        Math.max(MIN_BUFFER_SIZE, Math.min(DEFAULT_BUFFER_SIZE, string.length()));
    try {
      parse(new StringReader(string), bufferSize);
    } catch (IOException exception) {
      // StringReader does not throw IOException
      throw new RuntimeException(exception);
    }
  }

  /**
   * Reads the entire input from the given reader and parses it as JSON. The input must contain a
   * valid JSON value, optionally padded with whitespace.
   * <p>
   * Characters are read in chunks into a default-sized input buffer. Hence, wrapping a reader in an
   * additional <code>BufferedReader</code> likely won't improve reading performance.
   * </p>
   *
   * @param reader
   *          the reader to read the input from
   * @throws IOException
   *           if an I/O error occurs in the reader
   * @throws ParseException
   *           if the input is not valid JSON
   */
  public void parse(final Reader reader) throws IOException {
    parse(reader, DEFAULT_BUFFER_SIZE);
  }

  /**
   * Reads the entire input from the given reader and parses it as JSON. The input must contain a
   * valid JSON value, optionally padded with whitespace.
   * <p>
   * Characters are read in chunks into an input buffer of the given size. Hence, wrapping a reader
   * in an additional <code>BufferedReader</code> likely won't improve reading performance.
   * </p>
   *
   * @param reader
   *          the reader to read the input from
   * @param buffersize
   *          the size of the input buffer in chars
   * @throws IOException
   *           if an I/O error occurs in the reader
   * @throws ParseException
   *           if the input is not valid JSON
   */
  public void parse(final Reader reader, final int buffersize) throws IOException {
    Objects.requireNonNull(reader, "reader is null");
    if (buffersize <= 0) {
      throw new IllegalArgumentException("buffersize is zero or negative");
    }
    input.open(reader, buffersize);
    input.read();
    scanner.skipWhiteSpace();
    readValue();
    scanner.skipWhiteSpace();
    if (!input.isEndOfText()) {
      throw input.error("Unexpected character");
    }
  }

  private void readValue() throws IOException {
    switch (input.getCurrent()) {
      case 'n':
        handler.startNull();
        scanner.readLiteral(JsonLiteral.NULL_TEXT);
        handler.endNull();
        break;
      case 't':
        readBoolean(true, JsonLiteral.TRUE_TEXT);
        break;
      case 'f':
        readBoolean(false, JsonLiteral.FALSE_TEXT);
        break;
      case '[':
        readArray(handler);
        break;
      case '{':
        readObject(handler);
        break;
      case StringEscapes.QUOTE:
        handler.startString();
        handler.endString(scanner.readString());
        break;
      default:
        if (!scanner.isAtNumber()) {
          throw input.expected("value");
        }
        handler.startNumber();
        handler.endNumber(scanner.readNumber());
        break;
    }
  }

  private void readBoolean(final boolean value, final String literal) throws IOException {
    handler.startBoolean();
    scanner.readLiteral(literal);
    handler.endBoolean(value);
  }

  private <A> void readArray(final JsonHandler<A, ?> arrayHandler) throws IOException {
    final A array = arrayHandler.startArray();
    readOpeningBracket();
    if (!scanner.isAt(']')) {
      do {
        scanner.skipWhiteSpace();
        arrayHandler.startArrayValue(array);
        readValue();
        arrayHandler.endArrayValue(array);
        scanner.skipWhiteSpace();
      } while (scanner.readChar(','));
    }
    readClosingBracket(']');
    arrayHandler.endArray(array);
  }

  private <O> void readObject(final JsonHandler<?, O> objectHandler) throws IOException {
    final O object = objectHandler.startObject();
    readOpeningBracket();
    if (!scanner.isAt('}')) {
      do {
        scanner.skipWhiteSpace();
        readMember(objectHandler, object);
        scanner.skipWhiteSpace();
      } while (scanner.readChar(','));
    }
    readClosingBracket('}');
    objectHandler.endObject(object);
  }

  private <O> void readMember(final JsonHandler<?, O> objectHandler, final O object)
      throws IOException {
    objectHandler.startObjectName(object);
    if (!scanner.isAt(StringEscapes.QUOTE)) {
      throw input.expected("name");
    }
    final String name = scanner.readString();
    objectHandler.endObjectName(object, name);
    scanner.skipWhiteSpace();
    scanner.readRequiredChar(':');
    scanner.skipWhiteSpace();
    objectHandler.startObjectValue(object, name);
    readValue();
    objectHandler.endObjectValue(object, name);
  }

  /** Reads the bracket that starts an array or object, and the whitespace that follows. */
  private void readOpeningBracket() throws IOException {
    input.read();
    nestingLevel++;
    if (nestingLevel > MAX_NESTING_LEVEL) {
      throw input.error("Nesting too deep");
    }
    scanner.skipWhiteSpace();
  }

  /**
   * Reads the bracket that ends an array or object, after its last element or member.
   *
   * @param bracket
   *          the closing bracket
   */
  private void readClosingBracket(final char bracket) throws IOException {
    if (!scanner.readChar(bracket)) {
      throw input.expected("',' or '" + bracket + "'");
    }
    nestingLevel--;
  }

}
