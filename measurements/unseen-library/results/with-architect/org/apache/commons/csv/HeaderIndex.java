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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Finds the column of each name in a header.
 */
final class HeaderIndex {

    private HeaderIndex() {
        // only static methods
    }

    /**
     * Maps the names of a header to their columns.
     *
     * @param names
     *            the column names, in order
     * @param ignoreCase
     *            whether the case of a name does not matter
     * @param allowMissing
     *            whether several names may be missing
     * @return the 0-based column of each name
     * @throws IllegalArgumentException
     *             if a name repeats, or several are missing and that is not allowed
     */
    static Map<String, Integer> of(final String[] names, final boolean ignoreCase, final boolean allowMissing) {
        final Map<String, Integer> columns = ignoreCase
                ? new TreeMap<>(String.CASE_INSENSITIVE_ORDER)
                : new LinkedHashMap<>();
        for (int column = 0; column < names.length; column++) {
            final String name = names[column];
            if (columns.containsKey(name) && !(allowMissing && isMissing(name))) {
                throw new IllegalArgumentException(
                        "The header contains a duplicate name: \"" + name + "\" in " + Arrays.toString(names));
            }
            columns.put(name, column);
        }
        return columns;
    }

    private static boolean isMissing(final String name) {
        return name == null || "".equals(name.trim());
    }
}
