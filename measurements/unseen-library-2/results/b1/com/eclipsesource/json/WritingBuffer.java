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
import java.io.Writer;


/**
 * A lightweight writing buffer to reduce the amount of write operations to be performed on the
 * underlying writer. This implementation is not thread-safe. It deliberately deviates from the
 * contract of Writer. In particular, it does not flush or close the wrapped writer nor does it
 * ensure that the wrapped writer is open.
 */
final class WritingBuffer extends Writer {

  /** The wrapped writer. */
  private final Writer writer;

  /** Holds the characters that have not been passed on yet. */
  private final char[] buffer;

  /** The number of characters in the buffer. */
  private int fill;

  /**
   * Creates a buffer.
   *
   * @param wrapped
   *          the writer to pass the characters on to
   * @param bufferSize
   *          the number of characters to buffer
   */
  WritingBuffer(final Writer wrapped, final int bufferSize) {
    writer = wrapped;
    buffer = new char[bufferSize];
  }

  @Override
  public void write(final int character) throws IOException {
    flushUnlessFits(1);
    buffer[fill] = (char)character;
    fill++;
  }

  @Override
  public void write(final char[] characters, final int offset, final int length)
      throws IOException
  {
    flushUnlessFits(length);
    if (length > buffer.length) {
      writer.write(characters, offset, length);
    } else {
      System.arraycopy(characters, offset, buffer, fill, length);
      fill += length;
    }
  }

  @Override
  public void write(final String string, final int offset, final int length) throws IOException {
    flushUnlessFits(length);
    if (length > buffer.length) {
      writer.write(string, offset, length);
    } else {
      string.getChars(offset, offset + length, buffer, fill);
      fill += length;
    }
  }

  /**
   * Flushes the internal buffer but does not flush the wrapped writer.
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

  private void flushUnlessFits(final int length) throws IOException {
    if (length > buffer.length - fill) {
      flush();
    }
  }

}
