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
import static org.apache.commons.csv.ControlCharacters.isLineBreak;

import java.io.Closeable;
import java.io.IOException;

/**
 * Lexical analyzer.
 */
final class Lexer implements Closeable {

    /** The characters with a special meaning. */
    private final SpecialCharacters special;

    /** Whether whitespace around values is dropped. */
    private final boolean ignoreSurroundingSpaces;

    /** Whether empty lines are skipped. */
    private final boolean ignoreEmptyLines;

    /** The input. */
    private final ExtendedBufferedReader reader;

    /**
     * Creates a lexer.
     *
     * @param format
     *            the format of the input
     * @param input
     *            the input, which gets closed with this lexer
     */
    Lexer(final CSVFormat format, final ExtendedBufferedReader input) {
        reader = input;
        special = new SpecialCharacters(format);
        ignoreSurroundingSpaces = format.getIgnoreSurroundingSpaces();
        ignoreEmptyLines = format.getIgnoreEmptyLines();
    }

    /**
     * Reads the next token.
     * <p>
     * A token corresponds to a term, a record change or an end-of-file indicator.
     * </p>
     *
     * @param token
     *            an existing Token object to reuse, what it holds is lost
     * @return the given token, filled with the next token found
     * @throws IOException
     *             on stream access error
     */
    Token nextToken(final Token token) throws IOException {
        token.reset();

        int previous = reader.getLastChar();
        int c = readChar();
        if (ignoreEmptyLines) {
            while (isLineBreak(c) && isStartOfLine(previous)) {
                previous = c;
                c = readChar();
            }
        }

        if (isEndOfFile(previous) || isEndOfFile(c) && !special.isDelimiter(previous)) {
            token.complete(Token.Type.EOF);
        } else if (isStartOfLine(previous) && special.isCommentMarker(c)) {
            parseComment(token);
        } else {
            parseValue(token, c);
        }
        return token;
    }

    /**
     * Parses the rest of a line as a comment.
     *
     * @param token
     *            the token to fill
     * @throws IOException
     *             on stream access error
     */
    private void parseComment(final Token token) throws IOException {
        final String line = reader.readLine();
        if (line == null) {
            token.complete(Token.Type.EOF);
        } else {
            token.append(line.trim());
            token.complete(Token.Type.COMMENT);
        }
    }

    /**
     * Parses a value, which may be empty.
     *
     * @param token
     *            the token to fill
     * @param firstChar
     *            the first character after the end of the previous token
     * @throws IOException
     *             on stream access error or invalid input
     */
    private void parseValue(final Token token, final int firstChar) throws IOException {
        int c = firstChar;
        if (ignoreSurroundingSpaces) {
            while (isWhitespace(c) && !isLineBreak(c)) {
                c = readChar();
            }
        }
        if (completeAtEndOfValue(token, c)) {
            return; // the value is empty
        }
        if (special.isQuote(c)) {
            parseEncapsulatedToken(token);
        } else {
            parseSimpleToken(token, c);
        }
    }

    /**
     * Parses a simple token.
     * <p>
     * Simple tokens are tokens which are not surrounded by encapsulators. A simple token might contain escaped
     * delimiters (as \, or \;). It ends where {@link #completeAtEndOfValue(Token, int)} finds the end of a value.
     * </p>
     *
     * @param token
     *            the token to fill
     * @param firstChar
     *            the first character of the value, which does not end it
     * @throws IOException
     *             on stream access error or invalid input
     */
    private void parseSimpleToken(final Token token, final int firstChar) throws IOException {
        int c = firstChar;
        do {
            if (special.isEscape(c)) {
                parseEscapeSequence(token, (char) c);
            } else {
                token.append((char) c);
            }
            c = readChar();
        } while (!completeAtEndOfValue(token, c));
        if (ignoreSurroundingSpaces) {
            token.trimTrailingWhitespace();
        }
    }

    /**
     * Parses an encapsulated token whose opening encapsulator has just been read.
     * <p>
     * Encapsulated tokens are surrounded by the given encapsulating-string. The encapsulator itself might be included
     * in the token using a doubling syntax (as "", '') or using escaping (as in \", \'). Whitespaces before and after
     * an encapsulated token are ignored.
     * </p>
     *
     * @param token
     *            the token to fill
     * @throws IOException
     *             on invalid state: EOF before closing encapsulator or invalid character before delimiter or EOL
     */
    private void parseEncapsulatedToken(final Token token) throws IOException {
        final long startLineNumber = getCurrentLineNumber();
        while (!token.isComplete()) {
            final int c = reader.read();
            if (isEndOfFile(c)) {
                throw new IOException("(startline " + startLineNumber
                        + ") EOF reached before encapsulated token finished");
            }
            if (special.isEscape(c)) {
                parseEscapeSequence(token, (char) c);
            } else if (!special.isQuote(c)) {
                token.append((char) c);
            } else if (special.isQuote(reader.lookAhead())) {
                token.append((char) reader.read());
            } else {
                skipToEndOfValue(token);
            }
        }
    }

    /**
     * Skips the whitespace between a closing encapsulator and the end of the value.
     *
     * @param token
     *            the token to complete
     * @throws IOException
     *             on stream access error or if there is something else than whitespace
     */
    private void skipToEndOfValue(final Token token) throws IOException {
        int c = readChar();
        while (!completeAtEndOfValue(token, c)) {
            if (!isWhitespace(c)) {
                throw new IOException("(line " + getCurrentLineNumber()
                        + ") invalid char between encapsulated token and delimiter");
            }
            c = readChar();
        }
    }

    /**
     * Completes a token if a character outside of encapsulators ends the value. This is the case for
     * <ul>
     * <li>a delimiter (TOKEN)</li>
     * <li>the end of a line (EORECORD)</li>
     * <li>the end of the stream (EOF)</li>
     * </ul>
     *
     * @param token
     *            the token to complete
     * @param c
     *            the character just read
     * @return whether the token is complete
     */
    private boolean completeAtEndOfValue(final Token token, final int c) {
        if (special.isDelimiter(c)) {
            token.complete(Token.Type.TOKEN);
        } else if (isLineBreak(c)) {
            token.complete(Token.Type.EORECORD);
        } else if (isEndOfFile(c)) {
            token.completeAtEndOfInput();
        }
        return token.isComplete();
    }

    /**
     * Parses an escape sequence whose escape character has just been read, and adds what it stands for to the token.
     * An escape character in front of a character that needs no escaping stands for itself.
     *
     * @param token
     *            the token to add to
     * @param escape
     *            the escape character
     * @throws IOException
     *             if there is a problem reading the stream or the end of stream is detected: the escape character is
     *             not allowed at the end of the stream
     */
    private void parseEscapeSequence(final Token token, final char escape) throws IOException {
        final int c = reader.read();
        if (isEndOfFile(c)) {
            throw new IOException("EOF whilst processing escape sequence");
        }
        final char unescaped = ControlCharacters.fromLetter((char) c);
        if (!ControlCharacters.hasLetter(unescaped) && !special.contains(c)) {
            token.append(escape);
        }
        token.append(unescaped);
    }

    /**
     * Reads the next character outside of encapsulators and escape sequences, where a CRLF counts as a single LF.
     *
     * @return the character, or {@link Constants#END_OF_STREAM}
     * @throws IOException
     *             on stream access error
     */
    private int readChar() throws IOException {
        final int c = reader.read();
        return c == CR && reader.lookAhead() == LF ? reader.read() : c;
    }

    /**
     * Returns the current line number.
     *
     * @return the current line number
     */
    long getCurrentLineNumber() {
        return reader.getCurrentLineNumber();
    }

    /**
     * Returns the current character position.
     *
     * @return the current character position
     */
    long getCharacterPosition() {
        return reader.getPosition();
    }

    /**
     * Tells whether the input has been closed.
     *
     * @return {@code true} if the input has been closed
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

    private boolean isWhitespace(final int c) {
        return !special.isDelimiter(c) && Character.isWhitespace((char) c);
    }

    /**
     * Tells whether the next character is the first one of a line.
     *
     * @param previous
     *            the character before
     * @return {@code true} at the start of the input and after a line break
     */
    private static boolean isStartOfLine(final int previous) {
        return isLineBreak(previous) || previous == UNDEFINED;
    }

    private static boolean isEndOfFile(final int c) {
        return c == END_OF_STREAM;
    }
}
