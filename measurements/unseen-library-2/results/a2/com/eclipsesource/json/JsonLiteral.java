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


/**
 * One of the JSON literals <code>null</code>, <code>true</code>, and <code>false</code>.
 */
@SuppressWarnings("serial") // use default serial UID
class JsonLiteral extends JsonValue {

  /** The literal as it appears in JSON text. */
  private final String value;

  /** Whether this is the literal <code>null</code>. */
  private final boolean isNull;

  /** Whether this is the literal <code>true</code>. */
  private final boolean isTrue;

  /** Whether this is the literal <code>false</code>. */
  private final boolean isFalse;

  /**
   * Creates a literal from its text.
   *
   * @param text
   *          one of <code>null</code>, <code>true</code>, and <code>false</code>
   */
  JsonLiteral(final String text) {
    value = text;
    isNull = "null".equals(text);
    isTrue = "true".equals(text);
    isFalse = "false".equals(text);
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
  public int hashCode() {
    return value.hashCode();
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
    return isNull ? super.asBoolean() : isTrue;
  }

  @Override
  public boolean equals(final Object object) {
    return object != null && getClass() == object.getClass()
        && value.equals(((JsonLiteral)object).value);
  }

}
