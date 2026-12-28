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

/**
 * Checks of arguments passed by callers. A failed check throws an {@link IllegalArgumentException}.
 */
final class Assertions {

    private Assertions() {
        // not meant to be instantiated
    }

    /**
     * Checks that an argument is given.
     *
     * @param parameter
     *            the argument to check
     * @param parameterName
     *            the name of the parameter, for the error message
     * @throws IllegalArgumentException
     *             if the argument is {@code null}
     */
    static void notNull(final Object parameter, final String parameterName) {
        if (parameter == null) {
            throw new IllegalArgumentException("Parameter '" + parameterName + "' must not be null!");
        }
    }
}
