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
import java.io.Closeable;
import java.io.IOException;
import java.io.Reader;

/**
 * Reads characters and keeps track of what has been read: the last character and the numbers of characters and
 * lines. It can also look at the next character without reading it.
 */
final class ExtendedBufferedReader implements Closeable {

    /** The source of the characters. */
    private final BufferedReader reader;

    /** The last char returned. */
    private int lastChar = UNDEFINED;

    /** The count of EOLs (CR/LF/CRLF) seen so far. */
    private long eolCounter;

    /** The position, which is number of characters read so far. */
    private long position;

    /** Whether this reader has been closed. */
    private boolean closed;

    /**
     * Creates a reader.
     *
     * @param source
     *            the reader to read from, which gets closed with this one
     */
    ExtendedBufferedReader(final Reader source) {
        reader = new BufferedReader(source);
    }

    /**
     * Reads a character.
     *
     * @return the character, or {@link Constants#END_OF_STREAM}
     * @throws IOException
     *             If an I/O error occurs
     */
    int read() throws IOException {
        final int current = reader.read();
        track(current);
        return current;
    }

    /**
     * Reads characters into a part of an array.
     *
     * @param buffer
     *            where to put the characters
     * @param offset
     *            the index of the first character in the array
     * @param length
     *            the maximum number of characters to read
     * @return the number of characters read, or {@link Constants#END_OF_STREAM}
     * @throws IOException
     *             If an I/O error occurs
     */
    int read(final char[] buffer, final int offset, final int length) throws IOException {
        final int count = reader.read(buffer, offset, length);
        if (count == END_OF_STREAM) {
            track(END_OF_STREAM);
        }
        for (int i = offset; i < offset + count; i++) {
            track(buffer[i]);
        }
        return count;
    }

    /**
     * Reads the rest of the line and drops the line terminator(s). This method should only be called when processing a
     * comment, otherwise information can be lost.
     * <p>
     * The line counts as ended by a line feed, even if it is ended by the end of the stream. The characters of the line
     * do not count for {@link #getPosition()}.
     * </p>
     *
     * @return the line that was read, or null if reached EOF.
     * @throws IOException
     *             If an I/O error occurs
     */
    String readLine() throws IOException {
        final String line = reader.readLine();
        if (line == null) {
            lastChar = END_OF_STREAM;
        } else {
            lastChar = LF; // needed for detecting start of line
            eolCounter++;
        }
        return line;
    }

    /**
     * Returns the next character without consuming it. So the next call to {@link #read()} will
     * still return this value. Does not affect line number or last character.
     *
     * @return the next character
     *
     * @throws IOException
     *             if there is an error in reading
     */
    int lookAhead() throws IOException {
        reader.mark(1);
        final int next = reader.read();
        reader.reset();
        return next;
    }

    /**
     * Returns the last character that was read as an integer (0 to 65535). This will be the last character returned by
     * any of the read methods. This will not include a character read using the {@link #lookAhead()} method. If no
     * character has been read then this will return {@link Constants#UNDEFINED}. If the end of the stream was reached
     * on the last read then this will return {@link Constants#END_OF_STREAM}.
     *
     * @return the last character that was read
     */
    int getLastChar() {
        return lastChar;
    }

    /**
     * Returns the current line number.
     *
     * @return the current line number
     */
    long getCurrentLineNumber() {
        final boolean insideLine = lastChar >= 0 && !ControlCharacters.isLineBreak(lastChar);
        // the counter is only incremented at the end of a line
        return insideLine ? eolCounter + 1 : eolCounter;
    }

    /**
     * Gets the character position in the reader.
     *
     * @return the current position in the reader (counting characters, not bytes since this is a Reader)
     */
    long getPosition() {
        return position;
    }

    /**
     * Tells whether this reader has been closed.
     *
     * @return {@code true} if {@link #close()} has been called
     */
    boolean isClosed() {
        return closed;
    }

    /**
     * Closes the stream.
     *
     * @throws IOException
     *             If an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        // Set the state before closing the source in case that throws an IOException.
        closed = true;
        lastChar = END_OF_STREAM;
        reader.close();
    }

    /**
     * Updates the last character, the position and the count of line ends; the LF of a CRLF does not end another line.
     *
     * @param current
     *            the character just read, or {@link Constants#END_OF_STREAM}
     */
    private void track(final int current) {
        if (current == CR || current == LF && lastChar != CR) {
            eolCounter++;
        }
        if (current != END_OF_STREAM) {
            position++;
        }
        lastChar = current;
    }
}
