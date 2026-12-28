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
 * Recognizes the structure of a JSON text and reports it to a handler.
 *
 * @param <A>
 *          The type of handlers used for JSON arrays
 * @param <O>
 *          The type of handlers used for JSON objects
 */
final class DocumentParser<A, O> {

  /** The maximum number of arrays and objects that may contain each other. */
  private static final int MAX_NESTING_LEVEL = 1000;

  /** The text to parse. */
  private final CharacterInput input;

  /** Recognizes the tokens in the input. */
  private final JsonScanner scanner;

  /** Receives the events. */
  private final JsonHandler<A, O> handler;

  /**
   * The number of arrays and objects around the current token. Not reset between documents: a failed
   * parse leaves its level here, which reduces the nesting allowed in the next one. Callers that
   * parse again with the same parser can observe this.
   */
  private int nestingLevel;

  /**
   * Creates a parser.
   *
   * @param text
   *          the text to parse
   * @param eventHandler
   *          receives the events
   */
  DocumentParser(final CharacterInput text, final JsonHandler<A, O> eventHandler) {
    input = text;
    scanner = new JsonScanner(text);
    handler = eventHandler;
  }

  /**
   * Reads a value that makes up the entire text, optionally padded with whitespace.
   *
   * @throws IOException
   *           if the input fails
   */
  void readDocument() throws IOException {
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
        readArray();
        break;
      case '{':
        readObject();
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
    scanner.readLiteral("null");
    handler.endNull();
  }

  private void readBoolean(final boolean value) throws IOException {
    handler.startBoolean();
    scanner.readLiteral(Boolean.toString(value));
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

  private void readArray() throws IOException {
    A array = handler.startArray();
    enterNested();
    if (!scanner.readChar(']')) {
      do {
        scanner.skipWhiteSpace();
        handler.startArrayValue(array);
        readValue();
        handler.endArrayValue(array);
        scanner.skipWhiteSpace();
      } while (scanner.readChar(','));
      if (!scanner.readChar(']')) {
        throw input.expected("',' or ']'");
      }
    }
    nestingLevel--;
    handler.endArray(array);
  }

  private void readObject() throws IOException {
    O object = handler.startObject();
    enterNested();
    if (!scanner.readChar('}')) {
      do {
        scanner.skipWhiteSpace();
        readMember(object);
        scanner.skipWhiteSpace();
      } while (scanner.readChar(','));
      if (!scanner.readChar('}')) {
        throw input.expected("',' or '}'");
      }
    }
    nestingLevel--;
    handler.endObject(object);
  }

  private void readMember(final O object) throws IOException {
    handler.startObjectName(object);
    if (!input.isAt('"')) {
      throw input.expected("name");
    }
    String name = scanner.readString();
    handler.endObjectName(object, name);
    scanner.skipWhiteSpace();
    if (!scanner.readChar(':')) {
      throw input.expected("':'");
    }
    scanner.skipWhiteSpace();
    handler.startObjectValue(object, name);
    readValue();
    handler.endObjectValue(object, name);
  }

  // Passes the opening bracket of an array or object.
  private void enterNested() throws IOException {
    input.advance();
    nestingLevel++;
    if (nestingLevel > MAX_NESTING_LEVEL) {
      throw input.error("Nesting too deep");
    }
    scanner.skipWhiteSpace();
  }

}
