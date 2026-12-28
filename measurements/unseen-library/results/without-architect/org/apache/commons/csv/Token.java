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

import static org.apache.commons.csv.Token.Type.EOF;
import static org.apache.commons.csv.Token.Type.EORECORD;
import static org.apache.commons.csv.Token.Type.INVALID;

/**
 * Internal token representation.
 * <p>
 * It is used as contract between the lexer, which fills it, and the parser, which reads it. A token can be reused.
 * </p>
 */
final class Token {

    /** Length of the initial token (content-)buffer. */
    private static final int INITIAL_TOKEN_LENGTH = 50;

    /** The content buffer. */
    final StringBuilder content = new StringBuilder(INITIAL_TOKEN_LENGTH);

    /** Token type. */
    Type type = INVALID;

    /** Distinguishes an {@link Type#EOF} token that ends a value from one that merely marks the end of the input. */
    boolean isReady;

    /** Forgets what the token holds. */
    void reset() {
        content.setLength(0);
        type = INVALID;
        isReady = false;
    }

    /**
     * Adds a character to the content.
     *
     * @param ch
     *            the character to add
     */
    void append(final char ch) {
        content.append(ch);
    }

    /**
     * Adds a text to the content.
     *
     * @param text
     *            the text to add
     */
    void append(final String text) {
        content.append(text);
    }

    /** Removes the whitespace at the end of the content. */
    void trimTrailingWhitespace() {
        int length = content.length();
        while (length > 0 && Character.isWhitespace(content.charAt(length - 1))) {
            length--;
        }
        content.setLength(length);
    }

    /**
     * Completes the token.
     *
     * @param finalType
     *            the type of the token
     */
    void complete(final Type finalType) {
        type = finalType;
    }

    /** Completes a token whose value is ended by the end of the input. */
    void completeAtEndOfInput() {
        type = EOF;
        isReady = true;
    }

    /**
     * Tells whether the token has been completed.
     *
     * @return {@code false} if the token still waits for content
     */
    boolean isComplete() {
        return type != INVALID;
    }

    /**
     * Tells whether the token is a comment.
     *
     * @return {@code true} if the content is that of a comment, not a value
     */
    boolean isComment() {
        return type == Type.COMMENT;
    }

    /**
     * Tells whether the token is the last one of a record.
     *
     * @return {@code true} if the record ends with this token
     */
    boolean endsRecord() {
        return type == EORECORD || type == EOF;
    }

    /**
     * Tells whether the token holds a value, which may be empty.
     *
     * @return {@code false} if the token is a comment or merely marks the end of the input
     */
    boolean hasValue() {
        return type == Type.TOKEN || type == EORECORD || isReady;
    }

    /**
     * Gets the content.
     *
     * @return the content collected so far
     */
    String getContent() {
        return content.toString();
    }

    /**
     * Eases IDE debugging.
     *
     * @return a string helpful for debugging.
     */
    @Override
    public String toString() {
        return type.name() + " [" + content + "]";
    }

    /** What a token stands for. */
    enum Type {
        /** Token has no valid content, i.e. is in its initialized state. */
        INVALID,

        /** Token with content, at beginning or in the middle of a line. */
        TOKEN,

        /** Token (which can have content) when the end of file is reached. */
        EOF,

        /** Token with content when the end of a line is reached. */
        EORECORD,

        /** Token is a comment line. */
        COMMENT
    }
}
