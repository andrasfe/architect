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

import java.io.IOException;

/**
 * Reads one value, plain or quoted, up to and including the character that ends it: a delimiter, a line break or the
 * end of the input.
 */
final class ValueReader {

    /** The input. */
    private final ExtendedBufferedReader reader;

    /** The special characters of the format. */
    private final SpecialCharacters characters;

    /** Whether to drop whitespace around values that are not quoted. */
    private final boolean ignoreSurroundingSpaces;

    /**
     * Creates a reader of values.
     *
     * @param input
     *            the input
     * @param special
     *            the special characters of the format
     * @param ignoreSpaces
     *            whether to drop whitespace around values that are not quoted
     */
    ValueReader(final ExtendedBufferedReader input, final SpecialCharacters special, final boolean ignoreSpaces) {
        this.reader = input;
        this.characters = special;
        this.ignoreSurroundingSpaces = ignoreSpaces;
    }

    /**
     * Reads a value.
     *
     * @param token
     *            the token to fill
     * @param first
     *            the first character of the value, already read
     * @throws IOException
     *             if the input cannot be read or a quoted value is malformed
     */
    void read(final Token token, final int first) throws IOException {
        final int start = ignoreSurroundingSpaces ? skipWhitespace(first) : first;
        if (endsValue(token, start)) {
            return;
        }
        if (characters.isQuote(start)) {
            readQuoted(token);
        } else {
            readPlain(token, start);
        }
    }

    private int skipWhitespace(final int first) throws IOException {
        int ch = first;
        while (ch != LF && isWhitespace(ch)) {
            ch = reader.readFoldingLineBreaks();
        }
        return ch;
    }

    private boolean isWhitespace(final int ch) {
        return !characters.isDelimiter(ch) && Character.isWhitespace((char) ch);
    }

    // Completes the token if the character ends its value, and says whether it does.
    private boolean endsValue(final Token token, final int ch) {
        if (characters.isDelimiter(ch)) {
            token.complete(Token.Type.TOKEN);
        } else if (ch == LF) {
            token.complete(Token.Type.EORECORD);
        } else if (ch == END_OF_STREAM) {
            token.completeLastValue();
        } else {
            return false;
        }
        return true;
    }

    private void readPlain(final Token token, final int first) throws IOException {
        int ch = first;
        while (!endsValue(token, ch)) {
            appendTo(token, ch);
            ch = reader.readFoldingLineBreaks();
        }
        if (ignoreSurroundingSpaces) {
            token.removeTrailingWhitespace();
        }
    }

    // Reads on from behind the opening quote. Behind the closing quote only whitespace may come before the end.
    private void readQuoted(final Token token) throws IOException {
        final long startLine = reader.getCurrentLineNumber();
        int ch = reader.read();
        while (!isClosingQuote(ch)) {
            if (ch == END_OF_STREAM) {
                throw new IOException("(startline " + startLine + ") EOF reached before encapsulated token finished");
            }
            if (isUnescapedQuote(ch)) {
                reader.read(); // the second of two quotes, which stand for one
            }
            appendTo(token, ch);
            ch = reader.read();
        }

        ch = reader.readFoldingLineBreaks();
        while (!endsValue(token, ch)) {
            if (!isWhitespace(ch)) {
                throw new IOException("(line " + reader.getCurrentLineNumber()
                        + ") invalid char between encapsulated token and delimiter");
            }
            ch = reader.readFoldingLineBreaks();
        }
    }

    // A quote closes the value unless another one follows it.
    private boolean isClosingQuote(final int ch) throws IOException {
        return isUnescapedQuote(ch) && !characters.isQuote(reader.lookAhead());
    }

    // If quotes are escaped with quotes, the escape sequence comes first.
    private boolean isUnescapedQuote(final int ch) {
        return characters.isQuote(ch) && !characters.isEscape(ch);
    }

    private void appendTo(final Token token, final int ch) throws IOException {
        if (characters.isEscape(ch)) {
            appendEscapedTo(token, (char) ch);
        } else {
            token.append((char) ch);
        }
    }

    // Reads the character after an escape character and appends what the two stand for. If they have no meaning
    // together, both are part of the value.
    private void appendEscapedTo(final Token token, final char escape) throws IOException {
        final int ch = reader.read();
        if (ch == END_OF_STREAM) {
            throw new IOException("EOF whilst processing escape sequence");
        }
        if (EscapeSequences.isLetter(ch)) {
            token.append(EscapeSequences.controlFor(ch));
            return;
        }
        if (!EscapeSequences.isControl(ch) && !characters.isSpecial(ch)) {
            token.append(escape);
        }
        token.append((char) ch);
    }
}
