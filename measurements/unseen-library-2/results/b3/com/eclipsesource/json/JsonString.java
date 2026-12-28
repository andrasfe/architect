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
 * Represents a JSON string.
 */
class JsonString extends JsonValue {

  /** The version of the serialized form. */
  private static final long serialVersionUID = -3407974323193315063L;

  /** The content of the string, without quotes and escape sequences. */
  private final String string;

  /**
   * Creates a new JSON string.
   *
   * @param content
   *          the content of the string, must not be <code>null</code>
   */
  JsonString(final String content) {
    string = Objects.requireNonNull(content, "string is null");
  }

  @Override
  void write(final JsonWriter writer) throws IOException {
    writer.writeString(string);
  }

  /** {@inheritDoc} */
  @Override
  public boolean isString() {
    return true;
  }

  /** {@inheritDoc} */
  @Override
  public String asString() {
    return string;
  }

  /**
   * Indicates whether a given object is a JSON string with the same content.
   *
   * @param object
   *          the object to be compared with this string
   * @return <code>true</code> if the specified object is equal to this string
   */
  @Override
  public boolean equals(final Object object) {
    return this == object
        || object != null
        && getClass() == object.getClass()
        && string.equals(((JsonString)object).string);
  }

  /**
   * Returns a hash code that is based on the content.
   *
   * @return the hash code of this string
   */
  @Override
  public int hashCode() {
    return string.hashCode();
  }

}
