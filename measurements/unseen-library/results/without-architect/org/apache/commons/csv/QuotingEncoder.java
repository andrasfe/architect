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

import static org.apache.commons.csv.Constants.COMMENT;
import static org.apache.commons.csv.QuoteMode.MINIMAL;

import java.io.IOException;

/**
 * Encloses values in quote characters where the {@link QuoteMode} asks for it, and doubles the quote characters inside.
 */
final class QuotingEncoder implements ValueEncoder {

    /** Separates the values of a record. */
    private final char delimiter;

    /** Encloses a value. */
    private final char quote;

    /** Tells which values to quote. */
    private final QuoteMode mode;

    /**
     * Creates an encoder.
     *
     * @param format
     *            the format to write, which has to define a quote character and a quote mode other than
     *            {@link QuoteMode#NONE}
     */
    QuotingEncoder(final CSVFormat format) {
        delimiter = format.getDelimiter();
        quote = format.getQuoteCharacter();
        mode = format.getQuoteMode() == null ? MINIMAL : format.getQuoteMode();
    }

    @Override
    public void encode(final Object value, final CharSequence text, final boolean newRecord, final Appendable out)
            throws IOException {
        if (needsQuotes(value, text, newRecord)) {
            writeQuoted(text, out);
        } else {
            out.append(text, 0, text.length());
        }
    }

    private boolean needsQuotes(final Object value, final CharSequence text, final boolean newRecord) {
        switch (mode) {
        case ALL:
            return true;
        case NON_NUMERIC:
            return !(value instanceof Number);
        case MINIMAL:
            return isAmbiguous(text, newRecord);
        default:
            throw new IllegalStateException("Unexpected Quote value: " + mode);
        }
    }

    /**
     * Tells whether a parser might not read an unquoted value as it is.
     *
     * @param text
     *            the text of the value
     * @param newRecord
     *            whether the value is the first one of its record
     * @return {@code true} if the value has to be quoted
     */
    private boolean isAmbiguous(final CharSequence text, final boolean newRecord) {
        if (text.length() == 0) {
            // a record that consists of a single empty value would be an empty line, which is no record
            return newRecord;
        }
        return isUnsafeStart(text.charAt(0), newRecord)
                || containsSpecialCharacter(text)
                || ControlCharacters.isBlank(text.charAt(text.length() - 1)); // which might get trimmed
    }

    /**
     * Tells whether a parser might take the first character of an unquoted value for something else. This is decided
     * conservatively: it covers the usual comment marker whether or not the format has one, and at the start of a
     * record everything but letters and digits.
     *
     * @param c
     *            the first character
     * @param newRecord
     *            whether the value is the first one of its record
     * @return {@code true} if the value should be quoted because of the character
     */
    private static boolean isUnsafeStart(final char c, final boolean newRecord) {
        return c <= COMMENT || newRecord && !isAsciiLetterOrDigit(c);
    }

    private static boolean isAsciiLetterOrDigit(final char c) {
        return c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z';
    }

    private boolean containsSpecialCharacter(final CharSequence text) {
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (c == quote || c == delimiter || ControlCharacters.isLineBreak(c)) {
                return true;
            }
        }
        return false;
    }

    private void writeQuoted(final CharSequence text, final Appendable out) throws IOException {
        out.append(quote);
        final int end = text.length();
        int start = 0; // of the characters not written yet
        for (int pos = 0; pos < end; pos++) {
            if (text.charAt(pos) == quote) {
                out.append(text, start, pos + 1);
                start = pos; // writes the quote character once more
            }
        }
        out.append(text, start, end);
        out.append(quote);
    }
}
