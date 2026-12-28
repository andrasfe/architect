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
import java.util.Objects;


/**
 * Represents a JSON number. Keeps the number as it is written in JSON.
 */
class JsonNumber extends JsonValue {

  /** Identifies the serialized form. */
  private static final long serialVersionUID = 2463408858539047399L;

  /** The JSON representation. */
  private final String string;

  /**
   * Creates a number.
   *
   * @param number
   *          the JSON representation of the number, must not be <code>null</code>
   */
  JsonNumber(final String number) {
    string = Objects.requireNonNull(number, "string is null");
  }

  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeNumber(string);
  }

  /**
   * Returns <code>true</code>.
   */
  @Override
  public boolean isNumber() {
    return true;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int asInt() {
    return Integer.parseInt(string);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public long asLong() {
    return Long.parseLong(string);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public float asFloat() {
    return Float.parseFloat(string);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public double asDouble() {
    return Double.parseDouble(string);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return string.hashCode();
  }

  /**
   * Indicates whether the given object is a number with the same JSON representation. Numbers that
   * are written differently are not equal, even if they have the same numeric value.
   */
  @Override
  public boolean equals(final Object object) {
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    return string.equals(((JsonNumber)object).string);
  }

  /**
   * Returns the number as it is written in JSON.
   */
  @Override
  public String toString() {
    return string;
  }

}
