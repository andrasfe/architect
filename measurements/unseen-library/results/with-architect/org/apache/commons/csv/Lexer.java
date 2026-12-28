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

import static org.apache.commons.csv.Constants.END_OF_STREAM;
import static org.apache.commons.csv.Constants.LF;

import java.io.Closeable;
import java.io.IOException;

/**
 * Splits the input into tokens: values, comments and the end of the input.
 */
final class Lexer implements Closeable {

    /** The input. */
    private final ExtendedBufferedReader reader;

    /** The special characters of the format. */
    private final SpecialCharacters characters;

    /** Reads the values. */
    private final ValueReader valueReader;

    /** Whether to skip lines without any character. */
    private final boolean ignoreEmptyLines;

    /**
     * Creates a lexer.
     *
     * @param format
     *            says how to read the input
     * @param input
     *            the input
     */
    Lexer(final CSVFormat format, final ExtendedBufferedReader input) {
        this.reader = input;
        this.characters = new SpecialCharacters(format.getDelimiter(), format.getQuoteCharacter(),
                format.getEscapeCharacter(), format.getCommentMarker());
        this.valueReader = new ValueReader(input, characters, format.getIgnoreSurroundingSpaces());
        this.ignoreEmptyLines = format.getIgnoreEmptyLines();
    }

    /**
     * Reads the next token.
     *
     * @param token
     *            the token to fill; what it held is lost
     * @return the same token
     * @throws IOException
     *             if the input cannot be read or a quoted value is malformed
     */
    Token nextToken(final Token token) throws IOException {
        token.reset();
        final boolean startOfLine = reader.isAtStartOfLine();
        final int previous = reader.getLastChar();
        int ch = reader.readFoldingLineBreaks();
        while (startOfLine && ignoreEmptyLines && ch == LF) {
            ch = reader.readFoldingLineBreaks();
        }

        if (isEndOfInput(previous, ch)) {
            token.complete(Token.Type.EOF);
        } else if (startOfLine && characters.isCommentStart(ch)) {
            readComment(token);
        } else {
            valueReader.read(token, ch);
        }
        return token;
    }

    // Behind a delimiter there is always a value, even if the input ends there.
    private boolean isEndOfInput(final int previous, final int ch) {
        return previous == END_OF_STREAM || ch == END_OF_STREAM && !characters.isDelimiter(previous);
    }

    private void readComment(final Token token) throws IOException {
        final String line = reader.readLine();
        if (line == null) {
            token.complete(Token.Type.EOF);
        } else {
            token.append(line.trim());
            token.complete(Token.Type.COMMENT);
        }
    }

    /**
     * Returns the number of the line that is being read.
     *
     * @return the current line number
     */
    long getCurrentLineNumber() {
        return reader.getCurrentLineNumber();
    }

    /**
     * Returns the number of characters read so far.
     *
     * @return the current position in the input
     */
    long getCharacterPosition() {
        return reader.getPosition();
    }

    /**
     * Tells whether the input has been closed.
     *
     * @return true if this lexer is closed
     */
    boolean isClosed() {
        return reader.isClosed();
    }

    /**
     * Closes the input.
     *
     * @throws IOException
     *             If an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        reader.close();
    }
}
