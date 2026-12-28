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

/**
 * What the lexer hands to the parser: a piece of the input and what kind of piece it is. The parser reuses one token
 * for the whole input.
 */
final class Token {

    /** The initial capacity of the content. */
    private static final int INITIAL_TOKEN_LENGTH = 50;

    /** The kind of a token. */
    enum Type {
        /** Nothing has been read into the token yet. */
        INVALID,

        /** A value that another value follows. */
        TOKEN,

        /** The end of the input, with a last value if the token is ready. */
        EOF,

        /** The last value of a record. */
        EORECORD,

        /** A comment line. */
        COMMENT
    }

    /** The kind of this token. */
    Type type = Type.INVALID;

    /** The text of the value or comment. */
    final StringBuilder content = new StringBuilder(INITIAL_TOKEN_LENGTH);

    /** Whether a token of type {@link Type#EOF} holds a value. */
    boolean isReady;

    /**
     * Empties this token, for the next piece of the input.
     */
    void reset() {
        content.setLength(0);
        type = Type.INVALID;
        isReady = false;
    }

    /**
     * Adds text at the end.
     *
     * @param text
     *            more of the value, or a comment
     */
    void append(final String text) {
        content.append(text);
    }

    /**
     * Adds a character at the end.
     *
     * @param ch
     *            the next character of the value
     */
    void append(final char ch) {
        content.append(ch);
    }

    /**
     * Removes whitespace from the end.
     */
    void removeTrailingWhitespace() {
        int length = content.length();
        while (length > 0 && Character.isWhitespace(content.charAt(length - 1))) {
            length--;
        }
        content.setLength(length);
    }

    /**
     * Completes this token.
     *
     * @param kind
     *            what has been read into it
     */
    void complete(final Type kind) {
        type = kind;
    }

    /**
     * Completes this token as the last value of the input.
     */
    void completeLastValue() {
        type = Type.EOF;
        isReady = true;
    }

    /**
     * Returns the kind of this token.
     *
     * @return the type
     */
    Type kind() {
        return type;
    }

    /**
     * Tells whether this token, at the end of the input, holds a last value.
     *
     * @return true if there is a value, which can be empty
     */
    boolean holdsLastValue() {
        return isReady;
    }

    /**
     * Returns the text of the value or comment.
     *
     * @return the content
     */
    String text() {
        return content.toString();
    }

    /**
     * Shows the type and the content, for debugging.
     *
     * @return a string helpful for debugging.
     */
    @Override
    public String toString() {
        return type.name() + " [" + content + "]";
    }
}
