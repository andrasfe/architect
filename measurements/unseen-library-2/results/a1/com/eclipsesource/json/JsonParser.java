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
import java.io.Reader;
import java.io.StringReader;
import java.util.Objects;


/**
 * A streaming parser for JSON text. The parser reports all events to a given handler.
 */
public class JsonParser {

  /** How deep arrays and objects may be nested. */
  private static final int MAX_NESTING_LEVEL = 1000;

  /** The smallest input buffer for a string. */
  private static final int MIN_BUFFER_SIZE = 10;

  /** The size of the input buffer unless a caller asks for another one. */
  private static final int DEFAULT_BUFFER_SIZE = 1024;

  /** Receives the parser events. */
  private final JsonHandler<Object, Object> handler;

  /** The text to parse. */
  private final JsonInput input;

  /** Reads the smallest parts of the text. */
  private final JsonScanner scanner;

  /**
   * The number of arrays and objects around the current character. Those that a failed parse leaves
   * open still count when this parser is used again. Kept for compatibility.
   */
  private int nestingLevel;

  /**
   * Creates a new JsonParser with the given handler. The parser will report all parser events to
   * this handler.
   *
   * @param eventHandler
   *          the handler to process parser events
   */
  @SuppressWarnings("unchecked") // a handler is only given objects that it created itself
  public JsonParser(final JsonHandler<?, ?> eventHandler) {
    this(new JsonInput(),
         (JsonHandler<Object, Object>)Objects.requireNonNull(eventHandler, "handler is null"));
  }

  private JsonParser(final JsonInput text, final JsonHandler<Object, Object> eventHandler) {
    input = text;
    scanner = new JsonScanner(text);
    handler = eventHandler;
    handler.observe(text);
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
    final int bufferSize = Math.max(MIN_BUFFER_SIZE,
                                    Math.min(DEFAULT_BUFFER_SIZE, string.length()));
    JsonInput.StringAction.perform(() -> parse(new StringReader(string), bufferSize));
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
    input.skipWhiteSpace();
    readValue();
    input.skipWhiteSpace();
    if (!input.isAtEnd()) {
      throw scanner.error("Unexpected character");
    }
  }

  private void readValue() throws IOException {
    switch (input.getCurrent()) {
      case 'n':
        handler.startNull();
        scanner.readLiteral("null");
        handler.endNull();
        break;
      case 't':
        handler.startBoolean();
        scanner.readLiteral("true");
        handler.endBoolean(true);
        break;
      case 'f':
        handler.startBoolean();
        scanner.readLiteral("false");
        handler.endBoolean(false);
        break;
      case '"':
        handler.startString();
        handler.endString(scanner.readString());
        break;
      case '[':
        readArray();
        break;
      case '{':
        readObject();
        break;
      default:
        readNumber();
        break;
    }
  }

  private void readNumber() throws IOException {
    if (!input.isAt('-') && !input.isAtDigit()) {
      throw scanner.expected("value");
    }
    handler.startNumber();
    handler.endNumber(scanner.readNumber());
  }

  private void readArray() throws IOException {
    final Object array = handler.startArray();
    beginNested();
    if (!scanner.accept(']')) {
      do {
        input.skipWhiteSpace();
        handler.startArrayValue(array);
        readValue();
        handler.endArrayValue(array);
        input.skipWhiteSpace();
      } while (scanner.accept(','));
      scanner.readRequired(']', "',' or ']'");
    }
    endNested();
    handler.endArray(array);
  }

  private void readObject() throws IOException {
    final Object object = handler.startObject();
    beginNested();
    if (!scanner.accept('}')) {
      do {
        input.skipWhiteSpace();
        readMember(object);
        input.skipWhiteSpace();
      } while (scanner.accept(','));
      scanner.readRequired('}', "',' or '}'");
    }
    endNested();
    handler.endObject(object);
  }

  private void readMember(final Object object) throws IOException {
    handler.startObjectName(object);
    if (!input.isAt('"')) {
      throw scanner.expected("name");
    }
    final String name = scanner.readString();
    handler.endObjectName(object, name);
    input.skipWhiteSpace();
    scanner.readRequired(':', "':'");
    input.skipWhiteSpace();
    handler.startObjectValue(object, name);
    readValue();
    handler.endObjectValue(object, name);
  }

  /**
   * Reads the opening bracket of an array or object, and the whitespace after it.
   */
  private void beginNested() throws IOException {
    input.read();
    nestingLevel++;
    if (nestingLevel > MAX_NESTING_LEVEL) {
      throw scanner.error("Nesting too deep");
    }
    input.skipWhiteSpace();
  }

  private void endNested() {
    nestingLevel--;
  }

}
