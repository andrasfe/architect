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
import java.util.Objects;


/**
 * Represents a JSON number. Keeps the text of the number, to not lose any precision.
 */
class JsonNumber extends JsonValue {

  /** The version of the serialized form. */
  private static final long serialVersionUID = 2463408858539047399L;

  /** The end of a decimal number without a fractional part. */
  private static final String POINT_ZERO = ".0";

  /** The number in its JSON representation. */
  private final String string;

  /**
   * Creates a new number.
   *
   * @param number
   *          the number in its JSON representation, must not be <code>null</code>
   */
  JsonNumber(final String number) {
    string = Objects.requireNonNull(number, "string is null");
  }

  /**
   * Creates a number from a floating point value.
   *
   * @param value
   *          the value, must not be infinite or NaN
   * @param text
   *          the value as it is represented in Java, with the precision of its actual type
   * @return a number that represents the given value, without a fractional part of zero
   */
  static JsonNumber fromDecimal(final double value, final String text) {
    if (!Double.isFinite(value)) {
      throw new IllegalArgumentException("Infinite and NaN values not permitted in JSON");
    }
    if (text.endsWith(POINT_ZERO)) {
      return new JsonNumber(text.substring(0, text.length() - POINT_ZERO.length()));
    }
    return new JsonNumber(text);
  }

  /**
   * Returns the JSON representation of this number.
   *
   * @return the number as it has been given to the constructor
   */
  @Override
  public String toString() {
    return string;
  }

  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeNumber(string);
  }

  /** {@inheritDoc} */
  @Override
  public boolean isNumber() {
    return true;
  }

  /** {@inheritDoc} */
  @Override
  public int asInt() {
    return Integer.parseInt(string);
  }

  /** {@inheritDoc} */
  @Override
  public long asLong() {
    return Long.parseLong(string);
  }

  /** {@inheritDoc} */
  @Override
  public float asFloat() {
    return Float.parseFloat(string);
  }

  /** {@inheritDoc} */
  @Override
  public double asDouble() {
    return Double.parseDouble(string);
  }

  /**
   * Indicates whether a given object is a number with the same JSON representation. Different
   * representations of the same number are not equal.
   *
   * @param object
   *          the object to be compared with this number
   * @return <code>true</code> if the specified object is equal to this number
   */
  @Override
  public boolean equals(final Object object) {
    return this == object
        || object != null
        && getClass() == object.getClass()
        && string.equals(((JsonNumber)object).string);
  }

  /**
   * Returns a hash code that is based on the JSON representation.
   *
   * @return the hash code of this number
   */
  @Override
  public int hashCode() {
    return string.hashCode();
  }

}
