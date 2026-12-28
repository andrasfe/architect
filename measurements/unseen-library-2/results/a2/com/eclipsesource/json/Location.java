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

  /**
   * Creates a location.
   *
   * @param characterOffset
   *          the absolute character index, starting at 0
   * @param lineNumber
   *          the line number, starting at 1
   * @param columnNumber
   *          the column number, starting at 1
   */
  Location(final int characterOffset, final int lineNumber, final int columnNumber) {
    offset = characterOffset;
    line = lineNumber;
    column = columnNumber;
  }

  /**
   * Returns the line and the column, separated by a colon.
   *
   * @return this location in the form <code>line:column</code>
   */
  @Override
  public String toString() {
    return line + ":" + column;
  }

  /**
   * Returns the offset, which differs for any two locations in the same text.
   *
   * @return the hash code of this location
   */
  @Override
  public int hashCode() {
    return offset;
  }

  /**
   * Indicates whether a given object is a location with the same offset, line, and column.
   *
   * @param obj
   *          the object to be compared with this location
   * @return <code>true</code> if the locations are equal
   */
  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    final Location other = (Location)obj;
    return offset == other.offset && column == other.column && line == other.line;
  }

}