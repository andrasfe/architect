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

import java.io.IOException;
import java.util.Objects;

/**
 * Writes records and comments in a format.
 */
final class RecordWriter {

    /** The format to write in. */
    private final CSVFormat format;

    /** Where to write. */
    private final Appendable out;

    /** Writes the values themselves. */
    private final ValueEncoder encoder;

    /**
     * Creates a writer.
     *
     * @param recordFormat
     *            the format to write in
     * @param output
     *            where to write
     */
    RecordWriter(final CSVFormat recordFormat, final Appendable output) {
        this.format = recordFormat;
        this.out = output;
        this.encoder = new ValueEncoder(recordFormat, output);
    }

    /**
     * Writes a record.
     *
     * @param values
     *            its values
     * @throws IOException
     *             If an I/O error occurs
     */
    void writeRecord(final Object... values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            writeValue(values[i], i == 0);
        }
        endRecord();
    }

    /**
     * Writes a value, and the delimiter before it unless it is the first one of its record.
     *
     * @param value
     *            the value, may be {@code null}
     * @param first
     *            whether the value starts a record
     * @throws IOException
     *             If an I/O error occurs
     */
    void writeValue(final Object value, final boolean first) throws IOException {
        final CharSequence text = textOf(value);
        if (!first) {
            out.append(format.getDelimiter());
        }
        if (value == null) {
            out.append(text);
        } else {
            encoder.write(value, text, first);
        }
    }

    /**
     * Ends a record.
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
     * Writes a comment, each line of it on a line of its own. The format must have a comment marker.
     *
     * @param comment
     *            the comment
     * @throws IOException
     *             If an I/O error occurs
     */
    void writeComment(final String comment) throws IOException {
        startCommentLine();
        for (int i = 0; i < comment.length(); i++) {
            final char c = comment.charAt(i);
            if (!LineBreaks.isLineBreak(c)) {
                out.append(c);
            } else if (!endsCrLf(comment, i)) {
                endRecord();
                startCommentLine();
            }
        }
        endRecord();
    }

    private void startCommentLine() throws IOException {
        out.append(format.getCommentMarker());
        out.append(Constants.SP);
    }

    // Whether the character at the index is the second one of a CRLF, which is a single line break.
    private static boolean endsCrLf(final String text, final int index) {
        return index > 0 && text.charAt(index) == Constants.LF && text.charAt(index - 1) == Constants.CR;
    }

    private CharSequence textOf(final Object value) {
        final CharSequence text;
        if (value == null) {
            text = format.isNullStringSet() ? format.getNullString() : "";
        } else if (value instanceof CharSequence) {
            text = (CharSequence) value; // no toString(): it may be costly
        } else {
            text = Objects.requireNonNull(value.toString(), "The text of a value must not be null");
        }
        return format.getTrim() ? trim(text) : text;
    }

    private static CharSequence trim(final CharSequence text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) <= Constants.SP) {
            start++;
        }
        while (start < end && text.charAt(end - 1) <= Constants.SP) {
            end--;
        }
        return end - start < text.length() ? text.subSequence(start, end) : text;
    }
}
