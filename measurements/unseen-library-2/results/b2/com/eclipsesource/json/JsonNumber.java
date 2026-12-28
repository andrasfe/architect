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
import java.util.Objects;


/**
 * Represents a JSON number. Keeps the text of the number, so that no precision is lost.
 */
class JsonNumber extends JsonValue {

  /** Keeps the serialized form compatible with earlier versions. */
  private static final long serialVersionUID = 2463408858539047399L;

  /** The JSON text of this number. */
  private final String string;

  JsonNumber(final String text) {
    string = Objects.requireNonNull(text, "string is null");
  }

  @Override
  public final String toString() {
    return string;
  }

  @Override
  final void write(final JsonWriter writer) throws IOException {
    writer.writeNumber(string);
  }

  @Override
  public final boolean isNumber() {
    return true;
  }

  @Override
  public final int asInt() {
    return Integer.parseInt(string);
  }

  @Override
  public final long asLong() {
    return Long.parseLong(string);
  }

  @Override
  public final float asFloat() {
    return Float.parseFloat(string);
  }

  @Override
  public final double asDouble() {
    return Double.parseDouble(string);
  }

  @Override
  public final boolean equals(final Object object) {
    return object != null && getClass() == object.getClass()
        && string.equals(((JsonNumber)object).string);
  }

  @Override
  public final int hashCode() {
    return string.hashCode();
  }

}
