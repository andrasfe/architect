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

/**
 * Puts an escape character in front of each character with a special meaning.
 */
final class EscapingEncoder implements ValueEncoder {

    /** Separates the values of a record. */
    private final char delimiter;

    /** Starts an escape sequence. */
    private final char escape;

    /**
     * Creates an encoder.
     *
     * @param format
     *            the format to write, which has to define an escape character
     */
    EscapingEncoder(final CSVFormat format) {
        delimiter = format.getDelimiter();
        escape = format.getEscapeCharacter();
    }

    @Override
    public void encode(final Object value, final CharSequence text, final boolean newRecord, final Appendable out)
            throws IOException {
        final int end = text.length();
        int start = 0; // of the characters not written yet
        for (int pos = 0; pos < end; pos++) {
            final char c = text.charAt(pos);
            final boolean lineBreak = ControlCharacters.isLineBreak(c);
            if (lineBreak || c == delimiter || c == escape) {
                if (pos > start) {
                    out.append(text, start, pos);
                }
                out.append(escape);
                out.append(lineBreak ? ControlCharacters.toLetter(c) : c);
                start = pos + 1;
            }
        }
        if (end > start) {
            out.append(text, start, end);
        }
    }
}
