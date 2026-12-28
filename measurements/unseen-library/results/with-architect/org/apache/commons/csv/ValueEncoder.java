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

import static org.apache.commons.csv.Constants.SP;

import java.io.IOException;

/**
 * Writes the text of a value so that a parser of the same format reads it back: as it is, between quotes, or with
 * escape characters.
 */
final class ValueEncoder {

    /** The characters, besides white space and controls, that a text does not start with unless it is quoted. */
    private static final String SUSPECT_AT_START = "!\"#";

    /** The first character after those of ASCII. */
    private static final char END_OF_ASCII = '\u0080';

    /** Has the special characters. */
    private final CSVFormat format;

    /** Where to write. */
    private final Appendable out;

    /**
     * Creates an encoder.
     *
     * @param valueFormat
     *            the format to write in
     * @param output
     *            where to write
     */
    ValueEncoder(final CSVFormat valueFormat, final Appendable output) {
        this.format = valueFormat;
        this.out = output;
    }

    /**
     * Writes a value.
     *
     * @param value
     *            the value; its type can decide whether to quote
     * @param text
     *            the text to write for it
     * @param first
     *            whether the value starts a record
     * @throws IOException
     *             If an I/O error occurs
     */
    void write(final Object value, final CharSequence text, final boolean first) throws IOException {
        if (format.canQuote()) {
            if (format.needsQuotes(value, () -> isAmbiguous(text, first))) {
                writeQuoted(text);
            } else {
                out.append(text, 0, text.length());
            }
        } else if (format.isEscapeCharacterSet()) {
            writeEscaped(text);
        } else {
            out.append(text, 0, text.length());
        }
    }

    // Whether a parser could take the bare text for something else. This is cautious on purpose: it also covers what
    // only some parsers get wrong.
    private boolean isAmbiguous(final CharSequence text, final boolean first) {
        if (text.length() == 0) {
            return first; // a record of one empty value would be an empty line
        }
        final char start = text.charAt(0);
        return first && !isAsciiLetterOrDigit(start)
                || start <= SP
                || SUSPECT_AT_START.indexOf(start) >= 0
                || text.charAt(text.length() - 1) <= SP
                || containsSpecial(text);
    }

    private static boolean isAsciiLetterOrDigit(final char c) {
        return c < END_OF_ASCII && Character.isLetterOrDigit(c);
    }

    private boolean containsSpecial(final CharSequence text) {
        final char quote = format.getQuoteCharacter();
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (c == quote || c == format.getDelimiter() || LineBreaks.isLineBreak(c)) {
                return true;
            }
        }
        return false;
    }

    // Writes the text between quotes, with each quote in it doubled.
    private void writeQuoted(final CharSequence text) throws IOException {
        final char quote = format.getQuoteCharacter();
        out.append(quote);
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == quote) {
                out.append(text, start, i + 1);
                start = i; // so that the next piece begins with the same quote
            }
        }
        out.append(text, start, text.length());
        out.append(quote);
    }

    // Writes the text with an escape character before each special character.
    private void writeEscaped(final CharSequence text) throws IOException {
        final char escape = format.getEscapeCharacter();
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            final boolean lineBreak = LineBreaks.isLineBreak(c);
            if (lineBreak || c == format.getDelimiter() || c == escape) {
                if (i > start) {
                    out.append(text, start, i);
                }
                out.append(escape);
                out.append(lineBreak ? EscapeSequences.letterFor(c) : c);
                start = i + 1;
            }
        }
        if (start < text.length()) {
            out.append(text, start, text.length());
        }
    }
}
