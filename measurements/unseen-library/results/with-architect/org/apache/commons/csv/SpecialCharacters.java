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
 * The characters that have a meaning when input is read in a format.
 */
final class SpecialCharacters {

    /**
     * Stands for a special character the format does not have. U+FFFE is not a character of any text, but an input
     * that holds it nevertheless has it read as each special character that is missing.
     */
    private static final char DISABLED = '\ufffe';

    /** Ends a value. */
    private final char delimiter;

    /** Encloses a value. */
    private final char quote;

    /** Gives the character after it another meaning, or none. */
    private final char escape;

    /** Starts a comment line. */
    private final char commentStart;

    /**
     * Takes the special characters of a format.
     *
     * @param separator
     *            the delimiter
     * @param quoteChar
     *            the quote character, or {@code null}
     * @param escapeChar
     *            the escape character, or {@code null}
     * @param commentMarker
     *            the character that starts a comment, or {@code null}
     */
    SpecialCharacters(final char separator, final Character quoteChar, final Character escapeChar,
            final Character commentMarker) {
        this.delimiter = separator;
        this.quote = orDisabled(quoteChar);
        this.escape = orDisabled(escapeChar);
        this.commentStart = orDisabled(commentMarker);
    }

    private static char orDisabled(final Character character) {
        return character == null ? DISABLED : character;
    }

    /**
     * Tells whether a character ends a value.
     *
     * @param ch
     *            a character, or a stream mark
     * @return true for the delimiter
     */
    boolean isDelimiter(final int ch) {
        return ch == delimiter;
    }

    /**
     * Tells whether a character starts an escape sequence.
     *
     * @param ch
     *            a character, or a stream mark
     * @return true for the escape character
     */
    boolean isEscape(final int ch) {
        return ch == escape;
    }

    /**
     * Tells whether a character opens or closes a quoted value. If a format quotes and escapes with the same
     * character, that character escapes once a value has begun.
     *
     * @param ch
     *            a character, or a stream mark
     * @return true for the quote character
     */
    boolean isQuote(final int ch) {
        return ch == quote;
    }

    /**
     * Tells whether a character starts a comment, if it is the first one of a line.
     *
     * @param ch
     *            a character, or a stream mark
     * @return true for the comment marker
     */
    boolean isCommentStart(final int ch) {
        return ch == commentStart;
    }

    /**
     * Tells whether a character has any special meaning, which an escape character takes away.
     *
     * @param ch
     *            a character, or a stream mark
     * @return true for each of the special characters
     */
    boolean isSpecial(final int ch) {
        return isDelimiter(ch) || isEscape(ch) || isQuote(ch) || isCommentStart(ch);
    }
}
