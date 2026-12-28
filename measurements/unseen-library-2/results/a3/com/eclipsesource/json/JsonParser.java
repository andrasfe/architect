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
import java.io.Reader;
import java.io.StringReader;
import java.util.Objects;

/**
 * A streaming parser for JSON text. The parser reports all events to a given handler.
 */
public class JsonParser {

  /**
   * How deep arrays and objects may be nested.
   */
  private static final int MAX_NESTING_LEVEL = 1000;

  /**
   * The size of the smallest buffer used to parse a string.
   */
  private static final int MIN_BUFFER_SIZE = 10;

  /**
   * The buffer size for texts whose length is unknown or larger than this.
   */
  private static final int DEFAULT_BUFFER_SIZE = 1024;

  /**
   * Receives the events. It gets back only the array and object handlers it returned itself.
   */
  private final JsonHandler<Object, Object> handler;

  /**
   * The text that is being parsed.
   */
  private final JsonInput input;

  /**
   * Reads the parts of that text that contain no other values.
   */
  private final TokenReader tokens;

  /**
   * How many arrays and objects are open.
   * <p>
   * An error leaves the count as it is, so the arrays and objects that were open then still count
   * when the parser is used again.
   * </p>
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
    this(Objects.requireNonNull(eventHandler, "handler is null"), new JsonInput());
  }

  @SuppressWarnings("unchecked")
  private JsonParser(final JsonHandler<?, ?> eventHandler, final JsonInput text) {
    handler = (JsonHandler<Object, Object>) eventHandler;
    input = text;
    tokens = new TokenReader(text);
    handler.setParser(this);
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
      // StringReader does not throw IOException, but an overridden parse() may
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
    tokens.skipWhiteSpace();
    readValue();
    tokens.skipWhiteSpace();
    if (!input.isAtEnd()) {
      throw new ParseException("Unexpected character", getLocation());
    }
  }

  /**
   * Returns the location of the character that is read next.
   *
   * @return the current location
   */
  Location getLocation() {
    return input.getLocation();
  }

  private void readValue() throws IOException {
    switch (input.current()) {
      case 'n':
        handler.startNull();
        tokens.readLiteral("null");
        handler.endNull();
        break;
      case 't':
        readBoolean(true);
        break;
      case 'f':
        readBoolean(false);
        break;
      case '"':
        handler.startString();
        handler.endString(tokens.readString());
        break;
      case '[':
        readArray();
        break;
      case '{':
        readObject();
        break;
      default:
        if (!tokens.isAtNumber()) {
          throw input.unexpected("value");
        }
        handler.startNumber();
        handler.endNumber(tokens.readNumber());
        break;
    }
  }

  private void readBoolean(final boolean value) throws IOException {
    handler.startBoolean();
    tokens.readLiteral(Boolean.toString(value));
    handler.endBoolean(value);
  }

  private void readArray() throws IOException {
    final Object array = handler.startArray();
    startNesting();
    if (!endNesting(']')) {
      do {
        tokens.skipWhiteSpace();
        handler.startArrayValue(array);
        readValue();
        handler.endArrayValue(array);
        tokens.skipWhiteSpace();
      } while (input.skipIf(','));
      if (!endNesting(']')) {
        throw input.unexpected("',' or ']'");
      }
    }
    handler.endArray(array);
  }

  private void readObject() throws IOException {
    final Object object = handler.startObject();
    startNesting();
    if (!endNesting('}')) {
      do {
        tokens.skipWhiteSpace();
        readMember(object);
        tokens.skipWhiteSpace();
      } while (input.skipIf(','));
      if (!endNesting('}')) {
        throw input.unexpected("',' or '}'");
      }
    }
    handler.endObject(object);
  }

  private void readMember(final Object object) throws IOException {
    handler.startObjectName(object);
    if (!tokens.isAtString()) {
      throw input.unexpected("name");
    }
    final String name = tokens.readString();
    handler.endObjectName(object, name);
    tokens.skipWhiteSpace();
    if (!input.skipIf(':')) {
      throw input.unexpected("':'");
    }
    tokens.skipWhiteSpace();
    handler.startObjectValue(object, name);
    readValue();
    handler.endObjectValue(object, name);
  }

  /**
   * Reads the opening bracket of an array or object and the whitespace after it.
   */
  private void startNesting() throws IOException {
    input.read();
    nestingLevel++;
    if (nestingLevel > MAX_NESTING_LEVEL) {
      throw new ParseException("Nesting too deep", getLocation());
    }
    tokens.skipWhiteSpace();
  }

  /**
   * Reads the closing bracket of an array or object if it is the current character.
   *
   * @param bracket
   *          the closing bracket
   * @return whether it was there
   */
  private boolean endNesting(final char bracket) throws IOException {
    final boolean closed = input.skipIf(bracket);
    if (closed) {
      nestingLevel--;
    }
    return closed;
  }

}
