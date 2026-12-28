/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.csv;

import static org.apache.commons.csv.Constants.CR;
import static org.apache.commons.csv.Constants.END_OF_STREAM;
import static org.apache.commons.csv.Constants.LF;
import static org.apache.commons.csv.Constants.UNDEFINED;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;

/**
 * A buffered reader that remembers the last character read, counts characters and lines, and can look one character
 * ahead.
 */
final class ExtendedBufferedReader extends BufferedReader {

    /** The last character read, or a stream mark. */
    private int lastChar = UNDEFINED;

    /** The number of line breaks (CR, LF or CRLF) read so far. */
    private long eolCounter;

    /** The number of characters read so far, without those of comment lines. */
    private long position;

    /** Whether this reader has been closed. */
    private boolean closed;

    /**
     * Creates a reader with the default buffer size.
     *
     * @param reader
     *            where to read from
     */
    ExtendedBufferedReader(final Reader reader) {
        super(reader);
    }

    @Override
    public int read() throws IOException {
        track(super.read());
        position++;
        return lastChar;
    }

    @Override
    public int read(final char[] buf, final int offset, final int length) throws IOException {
        final int count = super.read(buf, offset, length);
        if (count == END_OF_STREAM) {
            lastChar = END_OF_STREAM;
        } else {
            for (int i = offset; i < offset + count; i++) {
                track(buf[i]);
            }
            position += count;
        }
        return count;
    }

    /**
     * Reads a character, and any line break, also CRLF, as a single LF.
     *
     * @return the character, or {@link Constants#END_OF_STREAM}
     * @throws IOException
     *             if there is an error in reading
     */
    int readFoldingLineBreaks() throws IOException {
        final int ch = read();
        if (ch != CR) {
            return ch;
        }
        if (lookAhead() == LF) {
            read();
        }
        return LF;
    }

    /**
     * Counts a line break, once for CRLF, and remembers the character.
     *
     * @param ch
     *            the character just read, or {@link Constants#END_OF_STREAM}
     */
    private void track(final int ch) {
        if (ch == CR || ch == LF && lastChar != CR) {
            eolCounter++;
        }
        lastChar = ch;
    }

    /**
     * Reads the rest of the line and drops its line break. The last character is {@link Constants#LF} afterwards, or
     * {@link Constants#END_OF_STREAM} if there was nothing left to read. The position does not move: meant for
     * comments, which are not data.
     *
     * @return the rest of the line, or {@code null} at the end of the stream
     * @throws IOException
     *             if there is an error in reading
     */
    @Override
    public String readLine() throws IOException {
        final String line = super.readLine();
        if (line == null) {
            lastChar = END_OF_STREAM;
        } else {
            lastChar = LF;
            eolCounter++;
        }
        return line;
    }

    /**
     * Returns the next character without consuming it: the next call of {@link #read()} still returns it. Does not
     * affect the line number or the last character.
     *
     * @return the next character, or {@link Constants#END_OF_STREAM}
     * @throws IOException
     *             if there is an error in reading
     */
    int lookAhead() throws IOException {
        mark(1);
        final int next = super.read();
        reset();
        return next;
    }

    /**
     * Returns the last character read, by any of the read methods. Looking ahead does not count.
     *
     * @return the last character, {@link Constants#UNDEFINED} if nothing has been read yet, or
     *         {@link Constants#END_OF_STREAM} after the end of the stream
     */
    int getLastChar() {
        return lastChar;
    }

    /**
     * Tells whether the next character is the first one of a line.
     *
     * @return true if nothing has been read yet, or a line break last
     */
    boolean isAtStartOfLine() {
        return lastChar == UNDEFINED || LineBreaks.isLineBreak(lastChar);
    }

    /**
     * Returns the number of the line that is being read. Between two lines it is the number of lines read so far.
     *
     * @return the current line number
     */
    long getCurrentLineNumber() {
        switch (lastChar) {
        case CR:
        case LF:
        case UNDEFINED:
        case END_OF_STREAM:
            return eolCounter;
        default:
            return eolCounter + 1;
        }
    }

    /**
     * Returns the number of characters read so far.
     *
     * @return the position, in characters and not in bytes
     */
    long getPosition() {
        return position;
    }

    /**
     * Tells whether {@link #close()} has been called.
     *
     * @return true if this reader is closed
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Closes the stream. This reader counts as closed even if closing the stream fails.
     *
     * @throws IOException
     *             If an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        closed = true;
        lastChar = END_OF_STREAM;
        super.close();
    }
}
