/*******************************************************************************
 * Copyright (c) 2016 EclipseSource.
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

/**
 * An immutable object that represents a location in the parsed text.
 */
public class Location {

  /**
   * The absolute character index, starting at 0.
   */
  public final int offset;

  /**
   * The line number, starting at 1.
   */
  public final int line;

  /**
   * The column number, starting at 1.
   */
  public final int column;

  Location(final int absoluteOffset, final int lineNumber, final int columnNumber) {
    offset = absoluteOffset;
    line = lineNumber;
    column = columnNumber;
  }

  /**
   * Returns the line and the column of this location.
   *
   * @return line and column, separated by a colon
   */
  @Override
  public String toString() {
    return line + ":" + column;
  }

  /**
   * Returns a hash code that is consistent with {@link #equals(Object)}.
   *
   * @return a hash code for this location
   */
  @Override
  public int hashCode() {
    return offset;
  }

  /**
   * Indicates whether a given object represents the same location as this one.
   *
   * @param object
   *          the object to be compared with this location
   * @return {@code true} if the object is a location with the same offset, line, and column
   */
  @Override
  public boolean equals(final Object object) {
    if (this == object) {
      return true;
    }
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    Location other = (Location)object;
    return offset == other.offset && column == other.column && line == other.line;
  }

}
