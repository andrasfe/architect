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
 * Writes values in the way in which a format treats the characters that would otherwise end or split a value.
 */
@FunctionalInterface
interface ValueEncoder {

    /**
     * Writes a value.
     *
     * @param value
     *            the value
     * @param text
     *            the text of the value, which is what gets written
     * @param newRecord
     *            whether the value is the first one of its record
     * @param out
     *            where to write
     * @throws IOException
     *             If an I/O error occurs
     */
    void encode(Object value, CharSequence text, boolean newRecord, Appendable out) throws IOException;
}
