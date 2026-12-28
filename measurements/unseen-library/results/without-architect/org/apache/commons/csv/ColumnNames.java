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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Checks and indexes the names of columns.
 */
final class ColumnNames {

    private ColumnNames() {
        // not meant to be instantiated
    }

    /**
     * Checks that the column names given by a format are unique. Case matters, and only one name may be missing.
     *
     * @param names
     *            the names to check
     * @throws IllegalArgumentException
     *             if a name occurs twice
     */
    static void requireUnique(final String... names) {
        final Set<String> seen = new HashSet<>();
        for (final String name : names) {
            if (!seen.add(name)) {
                throw new IllegalArgumentException(
                        "The header contains a duplicate entry: '" + name + "' in " + Arrays.toString(names));
            }
        }
    }

    /**
     * Maps the column names used for an input to column indices.
     *
     * @param names
     *            the column names
     * @param ignoreCase
     *            whether names that differ only in case are the same
     * @param allowMissing
     *            whether more than one name may be missing
     * @return the indices by name; if several names are missing the last of these columns wins
     * @throws IllegalArgumentException
     *             if a name occurs twice
     */
    static Map<String, Integer> indicesOf(final String[] names, final boolean ignoreCase,
            final boolean allowMissing) {
        final Map<String, Integer> indices = ignoreCase
                ? new TreeMap<>(String.CASE_INSENSITIVE_ORDER)
                : new LinkedHashMap<>();
        for (int i = 0; i < names.length; i++) {
            final String name = names[i];
            final boolean mayOccurAgain = isMissing(name) && allowMissing;
            if (indices.put(name, i) != null && !mayOccurAgain) {
                throw new IllegalArgumentException(
                        "The header contains a duplicate name: \"" + name + "\" in " + Arrays.toString(names));
            }
        }
        return indices;
    }

    private static boolean isMissing(final String name) {
        return name == null || name.chars().allMatch(ControlCharacters::isBlank);
    }
}
