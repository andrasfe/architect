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
 * Represents one of the JSON literals <code>null</code>, <code>true</code>, and <code>false</code>.
 */
final class JsonLiteral extends JsonValue {

  /** The JSON representation of null. */
  static final String NULL_TEXT = "null";

  /** The JSON representation of true. */
  static final String TRUE_TEXT = "true";

  /** The JSON representation of false. */
  static final String FALSE_TEXT = "false";

  /** Identifies the serialized form, which consists of all the fields below. */
  private static final long serialVersionUID = 3732578323511760287L;

  /** The JSON representation. */
  private final String value;

  /** Whether this is the literal null. */
  private final boolean isNull;

  /** Whether this is the literal true. */
  private final boolean isTrue;

  /** Whether this is the literal false. */
  private final boolean isFalse;

  /**
   * Creates a literal.
   *
   * @param text
   *          the JSON representation, one of the constants of this class
   */
  JsonLiteral(final String text) {
    value = text;
    isNull = NULL_TEXT.equals(text);
    isTrue = TRUE_TEXT.equals(text);
    isFalse = FALSE_TEXT.equals(text);
  }

  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeLiteral(value);
  }

  @Override
  public String toString() {
    return value;
  }

  @Override
  public boolean isNull() {
    return isNull;
  }

  @Override
  public boolean isTrue() {
    return isTrue;
  }

  @Override
  public boolean isFalse() {
    return isFalse;
  }

  @Override
  public boolean isBoolean() {
    return isTrue || isFalse;
  }

  @Override
  public boolean asBoolean() {
    return isBoolean() ? isTrue : super.asBoolean();
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public boolean equals(final Object object) {
    return object instanceof JsonLiteral && value.equals(((JsonLiteral)object).value);
  }

}
