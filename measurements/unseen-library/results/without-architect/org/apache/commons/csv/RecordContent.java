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

/**
 * Collects what the input contains for a record: its values and the comments in front of them.
 */
final class RecordContent {

    /** The values, any of which may be {@code null}. */
    private final List<String> values = new ArrayList<>();

    /** The comments. */
    private final List<String> comments = new ArrayList<>();

    void addValue(final String value) {
        values.add(value);
    }

    void addComment(final String comment) {
        comments.add(comment);
    }

    String[] getValues() {
        return values.toArray(new String[0]);
    }

    /**
     * Gets the comments as one text.
     *
     * @return the comments, each on a line of its own, or {@code null} if there are none
     */
    String getComment() {
        return comments.isEmpty() ? null : String.join("\n", comments);
    }

    /**
     * Tells whether there is no record.
     *
     * @return {@code true} if there are no values
     */
    boolean isEmpty() {
        return values.isEmpty();
    }
}
