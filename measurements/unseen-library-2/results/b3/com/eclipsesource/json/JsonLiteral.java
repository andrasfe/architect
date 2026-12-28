/*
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
 */
package com.eclipsesource.json;

import java.io.IOException;


/**
 * Represents one of the JSON literals <code>null</code>, <code>true</code>, and
 * <code>false</code>.
 */
class JsonLiteral extends JsonValue {

  /** The text of the literal <code>null</code>. */
  static final String NULL_TEXT = "null";

  /** The text of the literal <code>true</code>. */
  static final String TRUE_TEXT = "true";

  /** The text of the literal <code>false</code>. */
  static final String FALSE_TEXT = "false";

  /** The version of the serialized form. */
  private static final long serialVersionUID = 3732578323511760287L;

  /** The text of this literal. */
  private final String value;

  /** Whether this is the literal <code>null</code>. A part of the serialized form. */
  private final boolean isNull;

  /** Whether this is the literal <code>true</code>. A part of the serialized form. */
  private final boolean isTrue;

  /** Whether this is the literal <code>false</code>. A part of the serialized form. */
  private final boolean isFalse;

  /**
   * Creates a new literal.
   *
   * @param text
   *          the text of the literal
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

  /**
   * Returns the text of this literal.
   *
   * @return the text of this literal
   */
  @Override
  public String toString() {
    return value;
  }

  /**
   * Returns a hash code that is based on the text.
   *
   * @return the hash code of this literal
   */
  @Override
  public int hashCode() {
    return value.hashCode();
  }

  /** {@inheritDoc} */
  @Override
  public boolean isNull() {
    return isNull;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isTrue() {
    return isTrue;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isFalse() {
    return isFalse;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isBoolean() {
    return isTrue || isFalse;
  }

  /** {@inheritDoc} */
  @Override
  public boolean asBoolean() {
    return isNull ? super.asBoolean() : isTrue;
  }

  /**
   * Indicates whether a given object is the same literal.
   *
   * @param object
   *          the object to be compared with this literal
   * @return <code>true</code> if the specified object is equal to this literal
   */
  @Override
  public boolean equals(final Object object) {
    return this == object
        || object != null
        && getClass() == object.getClass()
        && value.equals(((JsonLiteral)object).value);
  }

}
