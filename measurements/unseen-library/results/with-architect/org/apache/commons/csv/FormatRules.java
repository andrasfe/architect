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

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * The rules the settings of a format keep together, so that what is written can be read back.
 */
final class FormatRules {

    private FormatRules() {
        // only static methods
    }

    /**
     * Checks the settings of a format.
     *
     * @param delimiter
     *            the delimiter
     * @param quote
     *            the quote character, or {@code null}
     * @param escape
     *            the escape character, or {@code null}
     * @param comment
     *            the character that starts a comment, or {@code null}
     * @param quoteMode
     *            when to quote, or {@code null}
     * @param header
     *            the column names, or {@code null}
     * @throws IllegalArgumentException
     *             if special characters cannot be told apart, from each other or from a line break; if values are never
     *             quoted and there is no escape character either; or if a column name repeats
     */
    static void check(final char delimiter, final Character quote, final Character escape, final Character comment,
            final QuoteMode quoteMode, final String... header) {
        requireNoLineBreak(delimiter, "The delimiter");
        requireNoLineBreak(quote, "The quoteChar");
        requireNoLineBreak(escape, "The escape character");
        requireNoLineBreak(comment, "The comment start marker character");

        requireDifferent(quote, delimiter, "The quoteChar character and the delimiter");
        requireDifferent(escape, delimiter, "The escape character and the delimiter");
        requireDifferent(comment, delimiter, "The comment start character and the delimiter");
        requireDifferent(comment, quote, "The comment start character and the quoteChar");
        requireDifferent(comment, escape, "The comment start and the escape character");

        if (quoteMode == QuoteMode.NONE && escape == null) {
            throw new IllegalArgumentException("No quotes mode set but no escape character is set");
        }
        if (header != null) {
            requireDistinct(header);
        }
    }

    private static void requireNoLineBreak(final Character character, final String name) {
        if (character != null && LineBreaks.isLineBreak(character)) {
            throw new IllegalArgumentException(name + " cannot be a line break");
        }
    }

    private static void requireDifferent(final Character one, final Character other, final String names) {
        if (one != null && one.equals(other)) {
            throw new IllegalArgumentException(names + " cannot be the same ('" + one + "')");
        }
    }

    private static void requireDistinct(final String... names) {
        final Set<String> seen = new HashSet<>();
        for (final String name : names) {
            if (!seen.add(name)) {
                throw new IllegalArgumentException(
                        "The header contains a duplicate entry: '" + name + "' in " + Arrays.toString(names));
            }
        }
    }
}
