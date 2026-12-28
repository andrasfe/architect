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

/**
 * Takes the column names of a header from where a program already has them.
 */
final class HeaderNames {

    private HeaderNames() {
        // only static methods
    }

    /**
     * Returns the names of the constants of an enum.
     *
     * @param headerEnum
     *            the enum
     * @return the names, in order
     */
    static String[] of(final Class<? extends Enum<?>> headerEnum) {
        final Enum<?>[] constants = headerEnum.getEnumConstants();
        final String[] names = new String[constants.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = constants[i].name();
        }
        return names;
    }

    /**
     * Returns the labels of the columns of a result set.
     *
     * @param metaData
     *            describes the result set
     * @return the labels, in order
     * @throws SQLException
     *             if a database access error occurs
     */
    static String[] of(final ResultSetMetaData metaData) throws SQLException {
        final String[] names = new String[metaData.getColumnCount()];
        for (int i = 0; i < names.length; i++) {
            names[i] = metaData.getColumnLabel(i + 1);
        }
        return names;
    }
}
