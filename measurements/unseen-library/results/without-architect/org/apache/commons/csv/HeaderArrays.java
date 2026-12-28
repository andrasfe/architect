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

import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Creates the arrays of column names and header comments from the ways in which they can be given.
 */
final class HeaderArrays {

    private HeaderArrays() {
        // not meant to be instantiated
    }

    /**
     * Copies an array that may be missing.
     *
     * @param array
     *            the array to copy, may be {@code null}
     * @return a copy of the array, {@code null} if there is none
     */
    static String[] copyOf(final String... array) {
        return array == null ? null : array.clone();
    }

    /**
     * Gets the names of the constants of an enum.
     *
     * @param enumClass
     *            the enum
     * @return the names in the order of declaration
     */
    static String[] namesOf(final Class<? extends Enum<?>> enumClass) {
        return Stream.of(enumClass.getEnumConstants()).map(Enum::name).toArray(String[]::new);
    }

    /**
     * Gets the labels of the columns of a result set.
     *
     * @param metaData
     *            describes the result set
     * @return the labels in the order of the columns
     * @throws SQLException
     *             if a database access error occurs
     */
    static String[] labelsOf(final ResultSetMetaData metaData) throws SQLException {
        final String[] labels = new String[metaData.getColumnCount()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = metaData.getColumnLabel(i + 1); // JDBC counts columns from 1
        }
        return labels;
    }

    /**
     * Converts header comments to strings.
     *
     * @param comments
     *            the comments, any of which may be {@code null}
     * @return the strings, with {@code null} for {@code null}
     */
    static String[] textsOf(final Object... comments) {
        return Stream.of(comments).map(comment -> Objects.toString(comment, null)).toArray(String[]::new);
    }
}
