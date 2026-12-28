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

import static org.apache.commons.csv.ControlCharacters.isLineBreak;
import static org.apache.commons.csv.QuoteMode.NONE;

/**
 * The settings from which a {@link CSVFormat} is made. They can be changed one after the other, and checked at the end.
 */
final class FormatSettings {

    /** Separates values. */
    private char delimiter;

    /** Encloses values, {@code null} if quoting is disabled. */
    private Character quoteCharacter;

    /** Tells which values to quote, {@code null} for the default. */
    private QuoteMode quoteMode;

    /** Starts a comment, {@code null} if commenting is disabled. */
    private Character commentMarker;

    /** Starts an escape sequence, {@code null} if escaping is disabled. */
    private Character escapeCharacter;

    /** Whether to ignore spaces around values. */
    private boolean ignoreSurroundingSpaces;

    /** Whether to skip empty lines. */
    private boolean ignoreEmptyLines;

    /** Ends a record in the output, may be {@code null}. */
    private String recordSeparator;

    /** Stands for {@code null} values, {@code null} if there is no such string. */
    private String nullString;

    /** The comments to print before the data, {@code null} if there are none. */
    private String[] headerComments;

    /** The column names, {@code null} if there are none and empty if they are to be read from the input. */
    private String[] header;

    /** Whether to skip the header record. */
    private boolean skipHeaderRecord;

    /** Whether column names may be missing in the header record. */
    private boolean allowMissingColumnNames;

    /** Whether to ignore the case of column names. */
    private boolean ignoreHeaderCase;

    /** Whether to trim values. */
    private boolean trim;

    /** Whether to end records with a delimiter. */
    private boolean trailingDelimiter;

    /**
     * Creates settings in which everything but the delimiter is disabled.
     *
     * @param character
     *            the delimiter
     */
    FormatSettings(final char character) {
        delimiter = character;
    }

    /**
     * Checks that the settings go together.
     *
     * @throws IllegalArgumentException
     *             if they do not
     */
    void check() {
        requireNoLineBreak("delimiter", delimiter);
        requireNoLineBreak("quoteChar", quoteCharacter);
        requireNoLineBreak("escape character", escapeCharacter);
        requireNoLineBreak("comment start marker character", commentMarker);

        requireNotDelimiter("quoteChar character", quoteCharacter);
        requireNotDelimiter("escape character", escapeCharacter);
        requireNotDelimiter("comment start character", commentMarker);
        requireDifferent("comment start character", commentMarker, "quoteChar", quoteCharacter);
        requireDifferent("comment start", commentMarker, "escape character", escapeCharacter);

        if (escapeCharacter == null && quoteMode == NONE) {
            throw new IllegalArgumentException("No quotes mode set but no escape character is set");
        }
        if (header != null) {
            ColumnNames.requireUnique(header);
        }
    }

    private void requireNotDelimiter(final String name, final Character character) {
        requireDifferent(name, character, "delimiter", delimiter);
    }

    /**
     * Checks that a special character is not one that ends a line.
     *
     * @param name
     *            what the character is, for the error message
     * @param character
     *            the character, {@code null} if it is disabled
     * @throws IllegalArgumentException
     *             if the character is a line break
     */
    private static void requireNoLineBreak(final String name, final Character character) {
        if (character != null && isLineBreak(character)) {
            throw new IllegalArgumentException("The " + name + " cannot be a line break");
        }
    }

    /**
     * Checks that two special characters can be told apart.
     *
     * @param firstName
     *            what the first character is, for the error message
     * @param first
     *            the first character, {@code null} if it is disabled
     * @param secondName
     *            what the second character is, for the error message
     * @param second
     *            the second character, {@code null} if it is disabled
     * @throws IllegalArgumentException
     *             if the characters are the same
     */
    private static void requireDifferent(final String firstName, final Character first, final String secondName,
            final Character second) {
        if (first != null && first.equals(second)) {
            throw new IllegalArgumentException(
                    "The " + firstName + " and the " + secondName + " cannot be the same ('" + first + "')");
        }
    }

    char getDelimiter() {
        return delimiter;
    }

    void setDelimiter(final char character) {
        delimiter = character;
    }

    Character getQuoteCharacter() {
        return quoteCharacter;
    }

    void setQuoteCharacter(final Character character) {
        quoteCharacter = character;
    }

    QuoteMode getQuoteMode() {
        return quoteMode;
    }

    void setQuoteMode(final QuoteMode mode) {
        quoteMode = mode;
    }

    Character getCommentMarker() {
        return commentMarker;
    }

    void setCommentMarker(final Character character) {
        commentMarker = character;
    }

    Character getEscapeCharacter() {
        return escapeCharacter;
    }

    void setEscapeCharacter(final Character character) {
        escapeCharacter = character;
    }

    boolean getIgnoreSurroundingSpaces() {
        return ignoreSurroundingSpaces;
    }

    void setIgnoreSurroundingSpaces(final boolean enabled) {
        ignoreSurroundingSpaces = enabled;
    }

    boolean getIgnoreEmptyLines() {
        return ignoreEmptyLines;
    }

    void setIgnoreEmptyLines(final boolean enabled) {
        ignoreEmptyLines = enabled;
    }

    String getRecordSeparator() {
        return recordSeparator;
    }

    void setRecordSeparator(final String text) {
        recordSeparator = text;
    }

    String getNullString() {
        return nullString;
    }

    void setNullString(final String text) {
        nullString = text;
    }

    String[] getHeaderComments() {
        return HeaderArrays.copyOf(headerComments);
    }

    void setHeaderComments(final String... comments) {
        headerComments = HeaderArrays.copyOf(comments);
    }

    String[] getHeader() {
        return HeaderArrays.copyOf(header);
    }

    void setHeader(final String... names) {
        header = HeaderArrays.copyOf(names);
    }

    boolean getSkipHeaderRecord() {
        return skipHeaderRecord;
    }

    void setSkipHeaderRecord(final boolean enabled) {
        skipHeaderRecord = enabled;
    }

    boolean getAllowMissingColumnNames() {
        return allowMissingColumnNames;
    }

    void setAllowMissingColumnNames(final boolean enabled) {
        allowMissingColumnNames = enabled;
    }

    boolean getIgnoreHeaderCase() {
        return ignoreHeaderCase;
    }

    void setIgnoreHeaderCase(final boolean enabled) {
        ignoreHeaderCase = enabled;
    }

    boolean getTrim() {
        return trim;
    }

    void setTrim(final boolean enabled) {
        trim = enabled;
    }

    boolean getTrailingDelimiter() {
        return trailingDelimiter;
    }

    void setTrailingDelimiter(final boolean enabled) {
        trailingDelimiter = enabled;
    }
}
