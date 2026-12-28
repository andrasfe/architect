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

import static org.apache.commons.csv.Constants.CR;
import static org.apache.commons.csv.Constants.LF;

/**
 * Knows the characters that break a line.
 */
final class LineBreaks {

    private LineBreaks() {
        // only static methods
    }

    /**
     * Tells whether a character breaks a line.
     *
     * @param ch
     *            a character, or a stream mark
     * @return true for a carriage return or a line feed
     */
    static boolean isLineBreak(final int ch) {
        return ch == CR || ch == LF;
    }
}
