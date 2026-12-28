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
 * Recognizes the characters that have a special meaning in the input because the format says so.
 */
final class SpecialCharacters {

    /**
     * Stands for a special character that the format does not define. This is the code point {@code FFFE}, which
     * Unicode defines never to be a character. Input that contains it nevertheless is misread, as if the format defined it.
     */
    private static final char DISABLED = '\ufffe';

    /** Separates the values of a record. */
    private final char delimiter;

    /** Starts an escape sequence. */
    private final char escape;

    /** Encloses a value. */
    private final char quote;

    /** Starts a comment at the start of a line. */
    private final char commentMarker;

    /**
     * Creates the special characters of a format.
     *
     * @param format
     *            the format that defines the characters
     */
    SpecialCharacters(final CSVFormat format) {
        delimiter = format.getDelimiter();
        escape = orDisabled(format.getEscapeCharacter());
        quote = orDisabled(format.getQuoteCharacter());
        commentMarker = orDisabled(format.getCommentMarker());
    }

    private static char orDisabled(final Character character) {
        return character == null ? DISABLED : character;
    }

    boolean isDelimiter(final int c) {
        return c == delimiter;
    }

    boolean isEscape(final int c) {
        return c == escape;
    }

    boolean isQuote(final int c) {
        return c == quote;
    }

    boolean isCommentMarker(final int c) {
        return c == commentMarker;
    }

    /**
     * Tells whether a character has any special meaning, so that it can be escaped.
     *
     * @param c
     *            the character to check
     * @return {@code true} if the character is one of the special characters
     */
    boolean contains(final int c) {
        return isDelimiter(c) || isEscape(c) || isQuote(c) || isCommentMarker(c);
    }
}
