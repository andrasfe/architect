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

import static org.apache.commons.csv.Constants.CRLF;
import static org.apache.commons.csv.Constants.SP;
import static org.apache.commons.csv.ControlCharacters.isBlank;
import static org.apache.commons.csv.ControlCharacters.isLineBreak;
import static org.apache.commons.csv.QuoteMode.NONE;

import java.io.IOException;
import java.util.Objects;

/**
 * Writes the parts of records in a CSV format.
 */
final class RecordWriter {

    /** The format to write. */
    private final CSVFormat format;

    /** Where to write. */
    private final Appendable out;

    /** Quotes or escapes the values. */
    private final ValueEncoder encoder;

    /**
     * Creates a writer.
     *
     * @param outputFormat
     *            the format to write
     * @param target
     *            where to write
     */
    RecordWriter(final CSVFormat outputFormat, final Appendable target) {
        format = outputFormat;
        out = target;
        encoder = selectEncoder(outputFormat);
    }

    private static ValueEncoder selectEncoder(final CSVFormat format) {
        if (format.isQuoteCharacterSet() && format.getQuoteMode() != NONE) {
            return new QuotingEncoder(format);
        }
        if (format.isEscapeCharacterSet()) {
            return new EscapingEncoder(format);
        }
        return (value, text, newRecord, out) -> out.append(text, 0, text.length());
    }

    /**
     * Writes what the format puts in front of the data: the header comments and the header.
     *
     * @throws IOException
     *             If an I/O error occurs
     */
    void writeHeader() throws IOException {
        final String[] comments = format.getHeaderComments();
        if (comments != null) {
            for (final String comment : comments) {
                if (comment != null) {
                    writeComment(comment);
                }
            }
        }
        final String[] header = format.getHeader();
        if (header != null && !format.getSkipHeaderRecord()) {
            writeRecord((Object[]) header);
        }
    }

    /**
     * Tells whether the format supports comments.
     *
     * @return {@code false} if {@link #writeComment(String)} does nothing
     */
    boolean canWriteComments() {
        return format.isCommentMarkerSet();
    }

    /**
     * Writes a comment, each line of which starts with the comment marker and a space. If the format has no comment
     * marker this method does nothing.
     *
     * @param comment
     *            the comment, which may have several lines
     * @throws IOException
     *             If an I/O error occurs
     */
    void writeComment(final String comment) throws IOException {
        if (!canWriteComments()) {
            return;
        }
        startCommentLine();
        for (int i = 0; i < comment.length(); i++) {
            final char c = comment.charAt(i);
            if (!isLineBreak(c)) {
                out.append(c);
            } else if (!comment.startsWith(CRLF, i)) { // a CRLF breaks the line at its LF only
                endRecord();
                startCommentLine();
            }
        }
        endRecord();
    }

    private void startCommentLine() throws IOException {
        out.append(format.getCommentMarker());
        out.append(SP);
    }

    /**
     * Writes a value and, unless it is the first one of its record, the delimiter in front of it.
     *
     * @param value
     *            the value, {@code null} is written as the null string of the format without quoting or escaping it
     * @param newRecord
     *            whether the value is the first one of its record
     * @throws IOException
     *             If an I/O error occurs
     */
    void writeValue(final Object value, final boolean newRecord) throws IOException {
        final CharSequence text = format.getTrim() ? trim(toText(value)) : toText(value);
        if (!newRecord) {
            out.append(format.getDelimiter());
        }
        if (value == null) {
            out.append(text);
        } else {
            encoder.encode(value, text, newRecord, out);
        }
    }

    /**
     * Writes what ends a record.
     *
     * @throws IOException
     *             If an I/O error occurs
     */
    void endRecord() throws IOException {
        if (format.getTrailingDelimiter()) {
            out.append(format.getDelimiter());
        }
        if (format.getRecordSeparator() != null) {
            out.append(format.getRecordSeparator());
        }
    }

    /**
     * Writes a complete record.
     *
     * @param values
     *            the values of the record
     * @throws IOException
     *             If an I/O error occurs
     */
    void writeRecord(final Object... values) throws IOException {
        boolean newRecord = true;
        for (final Object value : values) {
            writeValue(value, newRecord);
            newRecord = false;
        }
        endRecord();
    }

    private CharSequence toText(final Object value) {
        if (value == null) {
            return format.isNullStringSet() ? format.getNullString() : "";
        }
        if (value instanceof CharSequence) {
            return (CharSequence) value; // spares the garbage of a conversion to a String
        }
        return Objects.requireNonNull(value.toString(), "text of the value");
    }

    /**
     * Does the same as {@link String#trim()} without converting the text to a String.
     *
     * @param text
     *            the text to trim
     * @return the text without the blanks around it
     */
    private static CharSequence trim(final CharSequence text) {
        int start = 0;
        int end = text.length();
        while (start < end && isBlank(text.charAt(start))) {
            start++;
        }
        while (start < end && isBlank(text.charAt(end - 1))) {
            end--;
        }
        return start > 0 || end < text.length() ? text.subSequence(start, end) : text;
    }
}
