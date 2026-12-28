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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Collects the values and comments of one record. This is where the text of a value becomes the value a caller sees.
 */
final class RecordBuilder {

    /** Whether to trim values. */
    private final boolean trim;

    /** Whether an empty value at the end only shows that the record ends with a delimiter. */
    private final boolean trailingDelimiter;

    /** The text that stands for {@code null}, or {@code null}. */
    private final String nullString;

    /** The values so far. */
    private final List<String> values = new ArrayList<>();

    /** The comment lines before the record. */
    private final List<String> comments = new ArrayList<>();

    /**
     * Starts a record.
     *
     * @param trimmed
     *            whether to trim values
     * @param trailing
     *            whether a record ends with a delimiter
     * @param nullText
     *            the text that stands for {@code null}, or {@code null}
     */
    RecordBuilder(final boolean trimmed, final boolean trailing, final String nullText) {
        this.trim = trimmed;
        this.trailingDelimiter = trailing;
        this.nullString = nullText;
    }

    /**
     * Adds a comment line.
     *
     * @param text
     *            the text after the comment marker
     */
    void addComment(final String text) {
        comments.add(text);
    }

    /**
     * Adds a value that another value follows.
     *
     * @param text
     *            the text read
     */
    void addValue(final String text) {
        final String value = clean(text);
        values.add(value.equals(nullString) ? null : value);
    }

    /**
     * Adds the last value, unless it is empty only because the record ends with a delimiter.
     *
     * @param text
     *            the text read
     */
    void addLastValue(final String text) {
        if (!trailingDelimiter || !clean(text).isEmpty()) {
            addValue(text);
        }
    }

    private String clean(final String text) {
        return trim ? text.trim() : text;
    }

    /**
     * Tells whether there is no record, because no value has been added.
     *
     * @return true if there are no values
     */
    boolean isEmpty() {
        return values.isEmpty();
    }

    /**
     * Makes the record.
     *
     * @param columns
     *            the column of each name, or {@code null} without a header
     * @param recordNumber
     *            the number of the record
     * @param characterPosition
     *            where the record starts
     * @return the record
     */
    CSVRecord build(final Map<String, Integer> columns, final long recordNumber, final long characterPosition) {
        final String comment = comments.isEmpty() ? null : String.join("\n", comments);
        return new CSVRecord(values.toArray(new String[0]), columns, comment, recordNumber, characterPosition);
    }
}
