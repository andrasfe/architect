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

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Exception thrown when an option can't be identified from a partial name.
 *
 * @version $Id: AmbiguousOptionException.java 1669814 2015-03-28 18:09:26Z britter $
 * @since 1.3
 */
public class AmbiguousOptionException extends UnrecognizedOptionException
{
    /** This exception {@code serialVersionUID}. */
    private static final long serialVersionUID = 5829816121277947229L;

    /** The list of options matching the partial name specified */
    private final Collection<String> matchingOptions;

    /**
     * Constructs a new AmbiguousOptionException.
     *
     * @param option          the partial option name
     * @param names           the options matching the name
     */
    public AmbiguousOptionException(final String option, final Collection<String> names)
    {
        super(createMessage(option, names), option);
        matchingOptions = names;
    }

    /**
     * Returns the options matching the partial name.
     * @return a collection of options matching the name
     */
    public Collection<String> getMatchingOptions()
    {
        return matchingOptions;
    }

    /**
     * Build the exception message from the specified list of options.
     *
     * @param option          the partial option name
     * @param matchingOptions the options matching the name
     * @return the message
     */
    private static String createMessage(final String option, final Collection<String> matchingOptions)
    {
        final String names = matchingOptions.stream().map(name -> "'" + name + "'").collect(Collectors.joining(", "));
        return "Ambiguous option: '" + option + "'  (could be: " + names + ")";
    }
}
