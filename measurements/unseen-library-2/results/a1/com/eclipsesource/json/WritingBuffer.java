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

  /** The characters that are not passed on yet. */
  private final char[] buffer;

  /** The number of characters in the buffer. */
  private int fill;

  /**
   * Creates a buffer in front of a writer.
   *
   * @param wrappedWriter
   *          the writer to pass the characters on to
   * @param bufferSize
   *          the number of characters to pass on at once
   */
  WritingBuffer(final Writer wrappedWriter, final int bufferSize) {
    super();
    writer = wrappedWriter;
    buffer = new char[bufferSize];
  }

  @Override
  public void write(final int c) throws IOException {
    flushUnlessFree(1);
    buffer[fill] = (char)c;
    fill++;
  }

  @Override
  public void write(final char[] cbuf, final int off, final int len) throws IOException {
    flushUnlessFree(len);
    if (len > buffer.length) {
      writer.write(cbuf, off, len);
    } else {
      System.arraycopy(cbuf, off, buffer, fill, len);
      fill += len;
    }
  }

  @Override
  public void write(final String str, final int off, final int len) throws IOException {
    flushUnlessFree(len);
    if (len > buffer.length) {
      writer.write(str, off, len);
    } else {
      str.getChars(off, off + len, buffer, fill);
      fill += len;
    }
  }

  private void flushUnlessFree(final int length) throws IOException {
    if (fill > buffer.length - length) {
      flush();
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
  public void close() throws IOException {
    // the wrapped writer belongs to the caller
  }

}
