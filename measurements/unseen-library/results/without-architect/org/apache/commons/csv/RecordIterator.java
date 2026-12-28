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
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Iterates over the records that a parser has not read yet. There are no more records once the parser is closed.
 */
final class RecordIterator implements Iterator<CSVRecord> {

    /** Reads the records. */
    private final CSVParser parser;

    /** The record that has been read ahead, {@code null} if there is none. */
    private CSVRecord readAhead;

    /**
     * Creates an iterator that starts at the current position of a parser.
     *
     * @param source
     *            the parser to read from
     */
    RecordIterator(final CSVParser source) {
        parser = source;
    }

    @Override
    public boolean hasNext() {
        if (parser.isClosed()) {
            return false;
        }
        if (readAhead == null) {
            readAhead = readRecord();
        }
        return readAhead != null;
    }

    @Override
    public CSVRecord next() {
        if (!hasNext()) {
            throw new NoSuchElementException(
                    parser.isClosed() ? "CSVParser has been closed" : "No more CSV records available");
        }
        final CSVRecord next = readAhead;
        readAhead = null;
        return next;
    }

    private CSVRecord readRecord() {
        try {
            return parser.nextRecord();
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }
}
