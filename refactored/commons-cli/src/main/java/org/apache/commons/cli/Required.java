/**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.List;

/**
 * What a parse still owes the Options: the required options and groups not yet seen, and the
 * selection of each group.
 */
final class Required {
    private Required() {
    }

    /** Clears every group's selection and returns a new list of what the Options require
     *  (keys and groups, in the Options' order). */
    static List<Object> start(final Options options) throws AlreadySelectedException {
        final List<Object> expected = new ArrayList<Object>(options.getRequiredOptions());
        for (final OptionGroup group : options.getOptionGroups()) {
            group.setSelected(null);
        }
        return expected;
    }

    /** Records that the option was seen: its key (when the option is required) and its group
     *  (by identity, when the group is required) are no longer expected, and the option becomes its group's selection, which throws
     *  AlreadySelectedException when another option of the group was selected. */
    static void update(final Options options, final Option option, final List<Object> expected)
            throws AlreadySelectedException {
        if (option.isRequired()) {
            expected.remove(option.getKey());
        }
        final OptionGroup group = options.getOptionGroup(option);
        if (group != null) {
            if (group.isRequired()) {
                expected.remove(group);
            }
            group.setSelected(option);
        }
    }

    /** Throws MissingOptionException with the list when something is still expected. */
    static void check(final List<Object> expected) throws MissingOptionException {
        if (!expected.isEmpty()) {
            throw new MissingOptionException(expected);
        }
    }
}
