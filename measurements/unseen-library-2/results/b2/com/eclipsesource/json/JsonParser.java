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

  /** The number of arrays and objects that may be nested into each other. */
  private static final int MAX_NESTING_LEVEL = 1000;

  /** The size of the input buffer for very short strings. */
  private static final int MIN_BUFFER_SIZE = 10;

  /** The size of the input buffer, unless the caller or a shorter string determines it. */
  private static final int DEFAULT_BUFFER_SIZE = 1024;

  /** Receives the parser events. */
  private final JsonHandler<?, ?> handler;

  /** The text to parse. */
  private final JsonInput input;

  /** Reads the lexical elements of the text. */
  private final JsonScanner scanner;

  /**
   * The number of arrays and objects that have been opened, but not been closed yet. Those that are
   * still open when parsing fails continue to count for the next text.
   */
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
    input = new JsonInput();
    scanner = new JsonScanner(input);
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
    int bufferSize = Math.max(MIN_BUFFER_SIZE, Math.min(DEFAULT_BUFFER_SIZE, string.length()));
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
   * additional {@code BufferedReader} likely won't improve reading performance.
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
   * in an additional {@code BufferedReader} likely won't improve reading performance.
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
        readNull();
        break;
      case 't':
        readBoolean(true);
        break;
      case 'f':
        readBoolean(false);
        break;
      case '"':
        readString();
        break;
      case '[':
        readArray(handler);
        break;
      case '{':
        readObject(handler);
        break;
      default:
        if (!scanner.isAtNumber()) {
          throw input.expected("value");
        }
        readNumber();
        break;
    }
  }

  private void readNull() throws IOException {
    handler.startNull();
    scanner.skipLiteral("null");
    handler.endNull();
  }

  private void readBoolean(final boolean value) throws IOException {
    handler.startBoolean();
    scanner.skipLiteral(String.valueOf(value));
    handler.endBoolean(value);
  }

  private void readString() throws IOException {
    handler.startString();
    handler.endString(scanner.readString());
  }

  private void readNumber() throws IOException {
    handler.startNumber();
    handler.endNumber(scanner.readNumber());
  }

  private <A> void readArray(final JsonHandler<A, ?> arrayHandler) throws IOException {
    A array = arrayHandler.startArray();
    boolean hasNext = open(']');
    while (hasNext) {
      arrayHandler.startArrayValue(array);
      readValue();
      arrayHandler.endArrayValue(array);
      hasNext = continueOrClose(']');
    }
    arrayHandler.endArray(array);
  }

  private <O> void readObject(final JsonHandler<?, O> objectHandler) throws IOException {
    O object = objectHandler.startObject();
    boolean hasNext = open('}');
    while (hasNext) {
      readMember(objectHandler, object);
      hasNext = continueOrClose('}');
    }
    objectHandler.endObject(object);
  }

  private <O> void readMember(final JsonHandler<?, O> objectHandler, final O object)
      throws IOException
  {
    objectHandler.startObjectName(object);
    if (!input.isAt('"')) {
      throw input.expected("name");
    }
    String name = scanner.readString();
    objectHandler.endObjectName(object, name);
    scanner.skipWhiteSpace();
    scanner.skipRequired(':');
    scanner.skipWhiteSpace();
    objectHandler.startObjectValue(object, name);
    readValue();
    objectHandler.endObjectValue(object, name);
  }

  /**
   * Reads the opening bracket of an array or object.
   *
   * @param closingBracket
   *          the bracket that ends the array or object
   * @return {@code true} if the first element follows, {@code false} if the array or object is
   *         empty and has been closed already
   */
  private boolean open(final char closingBracket) throws IOException {
    input.advance();
    nestingLevel++;
    if (nestingLevel > MAX_NESTING_LEVEL) {
      throw input.error("Nesting too deep");
    }
    scanner.skipWhiteSpace();
    return !close(closingBracket);
  }

  /**
   * Reads what follows an element of an array or object.
   *
   * @param closingBracket
   *          the bracket that ends the array or object
   * @return {@code true} if another element follows, {@code false} if the array or object has been
   *         closed
   */
  private boolean continueOrClose(final char closingBracket) throws IOException {
    scanner.skipWhiteSpace();
    if (scanner.skip(',')) {
      scanner.skipWhiteSpace();
      return true;
    }
    if (!close(closingBracket)) {
      throw input.expected("',' or '" + closingBracket + "'");
    }
    return false;
  }

  private boolean close(final char closingBracket) throws IOException {
    boolean closed = scanner.skip(closingBracket);
    if (closed) {
      nestingLevel--;
    }
    return closed;
  }

}
