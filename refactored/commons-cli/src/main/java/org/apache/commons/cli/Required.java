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

import java.util.List;
import java.util.function.Supplier;

/**
 * What a parse still owes the Options: the required options and groups not yet seen, and the
 * selection of each group.
 */
final class Required {
    private Required() {
    }

    /**
     * Clears the selection of every group of the Options, as a parse starts.
     */
    static void clearSelections(final Options options) throws AlreadySelectedException {
        for (final OptionGroup group : options.getOptionGroups()) {
            group.setSelected(null);
        }
    }

    /**
     * Records that the option was given (on the command line or as a default). Its key (when
     * the option is required) and its group (when the group is required; found by
     * {@code equals}, which for {@link OptionGroup} is identity) are no longer expected, and
     * the option becomes its group's selection, which throws AlreadySelectedException when
     * another option of the group was selected. The suppliers are asked only where 1.4 asked
     * (possibly fewer times), so getters a subclass overrides are called where 1.4 called them.
     */
    static void update(final Supplier<Options> options, final Option option,
            final Supplier<List<Object>> expected) throws AlreadySelectedException {
        if (option.isRequired()) {
            expected.get().remove(option.getKey());
        }
        final OptionGroup group = options.get().getOptionGroup(option);
        if (group != null) {
            if (group.isRequired()) {
                expected.get().remove(group);
            }
            group.setSelected(option);
        }
    }

    /**
     * Throws MissingOptionException with the list when something is still expected.
     */
    static void check(final List<Object> expected) throws MissingOptionException {
        if (!expected.isEmpty()) {
            throw new MissingOptionException(expected);
        }
    }
}
