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
import java.io.Writer;


/**
 * A lightweight writing buffer to reduce the amount of write operations to be performed on the
 * underlying writer. This implementation is not thread-safe. It deliberately deviates from the
 * contract of Writer. In particular, it does not flush or close the wrapped writer nor does it
 * ensure that the wrapped writer is open.
 */
class WritingBuffer extends Writer {

  /** The wrapped writer. */
  private final Writer writer;

  /** The characters that have not been written to the wrapped writer yet. */
  private final char[] buffer;

  /** The number of characters in the buffer. */
  private int fill;

  /**
   * Creates a new buffer for the given writer.
   *
   * @param wrapped
   *          the writer to write to
   * @param bufferSize
   *          the number of characters to collect before they are written to the wrapped writer
   */
  WritingBuffer(final Writer wrapped, final int bufferSize) {
    writer = wrapped;
    buffer = new char[bufferSize];
  }

  /**
   * Writes a single character to the buffer.
   *
   * @param character
   *          the character to write
   * @throws IOException
   *           if an I/O error occurs in the wrapped writer
   */
  @Override
  public void write(final int character) throws IOException {
    makeRoomFor(1);
    buffer[fill] = (char)character;
    fill++;
  }

  /**
   * Writes a range of an array to the buffer, or to the wrapped writer if it exceeds the buffer.
   *
   * @param characters
   *          the array to write from
   * @param offset
   *          the index of the first character to write
   * @param length
   *          the number of characters to write
   * @throws IOException
   *           if an I/O error occurs in the wrapped writer
   */
  @Override
  public void write(final char[] characters, final int offset, final int length)
      throws IOException {
    if (makeRoomFor(length)) {
      System.arraycopy(characters, offset, buffer, fill, length);
      fill += length;
    } else {
      writer.write(characters, offset, length);
    }
  }

  /**
   * Writes a range of a string to the buffer, or to the wrapped writer if it exceeds the buffer.
   *
   * @param string
   *          the string to write from
   * @param offset
   *          the index of the first character to write
   * @param length
   *          the number of characters to write
   * @throws IOException
   *           if an I/O error occurs in the wrapped writer
   */
  @Override
  public void write(final String string, final int offset, final int length) throws IOException {
    if (makeRoomFor(length)) {
      string.getChars(offset, offset + length, buffer, fill);
      fill += length;
    } else {
      writer.write(string, offset, length);
    }
  }

  /**
   * Flushes the buffer if it does not have enough free space.
   *
   * @param length
   *          the number of characters to be added
   * @return <code>false</code> if the given length even exceeds the size of the empty buffer
   */
  private boolean makeRoomFor(final int length) throws IOException {
    if (length > buffer.length - fill) {
      flush();
    }
    return length <= buffer.length;
  }

  /**
   * Flushes the internal buffer but does not flush the wrapped writer.
   *
   * @throws IOException
   *           if an I/O error occurs in the wrapped writer
   */
  @Override
  public void flush() throws IOException {
    writer.write(buffer, 0, fill);
    fill = 0;
  }

  /**
   * Does not close or flush the wrapped writer.
   */
  @Override
  public void close() {
    // the wrapped writer belongs to the caller
  }

}
