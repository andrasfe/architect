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

import java.util.Collections;
import java.util.List;

/** The option a token means, and the values that are part of the token. */
final class Match
{
    /** The option as the Options declare it. */
    private final Option option;

    /** The values in the token. */
    private final List<String> values;

    /**
     * Creates a match.
     *
     * @param matched the option
     * @param attached the values in the token
     */
    Match(final Option matched, final List<String> attached)
    {
        option = matched;
        values = attached;
    }

    /**
     * Creates the match of an option without values.
     *
     * @param matched the option
     */
    Match(final Option matched)
    {
        this(matched, Collections.<String>emptyList());
    }

    /**
     * Returns the option.
     *
     * @return the option as the Options declare it
     */
    Option getOption()
    {
        return option;
    }

    /**
     * Adds the values that are part of the token to the option on the command line.
     *
     * @param given the copy of the option for this command line
     */
    void addValuesTo(final Option given)
    {
        for (final String value : values)
        {
            given.addValueForProcessing(value);
        }
    }

    /**
     * Returns whether the tokens to come may be values of the option.
     *
     * @return true if it takes values and none is part of the token
     */
    boolean isValueSeparate()
    {
        return option.hasArg() && values.isEmpty();
    }
}
