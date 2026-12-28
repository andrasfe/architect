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
 * Represents a JSON string.
 */
class JsonString extends JsonValue {

  /** Identifies the serialized form. */
  private static final long serialVersionUID = -3407974323193315063L;

  /** The string, without quotes and escape sequences. */
  private final String string;

  /**
   * Creates a string.
   *
   * @param value
   *          the string to represent, must not be <code>null</code>
   */
  JsonString(final String value) {
    string = Objects.requireNonNull(value, "string is null");
  }

  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeString(string);
  }

  /**
   * Returns <code>true</code>.
   */
  @Override
  public boolean isString() {
    return true;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String asString() {
    return string;
  }

  /**
   * Indicates whether the given object represents the same string.
   */
  @Override
  public boolean equals(final Object object) {
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    return string.equals(((JsonString)object).string);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return string.hashCode();
  }

}
