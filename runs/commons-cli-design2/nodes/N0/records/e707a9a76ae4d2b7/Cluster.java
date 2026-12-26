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
import java.util.stream.Collectors;

/**
 * Several short options written as one token, like <code>-abc</code>. The first character after the
 * hyphen that names no option ends them, and so does an option that takes a value.
 */
final class Cluster
{
    /** The options, one for each character after the hyphen. */
    private final List<Option> options = new ArrayList<Option>();

    /** The token as it was given. */
    private final String text;

    /**
     * Reads a token.
     *
     * @param declared the options that may be given
     * @param token the token, which starts with a hyphen
     */
    Cluster(final Options declared, final String token)
    {
        text = token;
        for (int next = 1; next < token.length() && !isValueNext(); next++)
        {
            final Option option = declared.getOption(token.substring(next, next + 1));
            if (option == null)
            {
                break;
            }
            options.add(option);
        }
    }

    /**
     * Returns the options, without values.
     *
     * @return one match for each character after the hyphen, as far as they name options
     */
    List<Match> getMatches()
    {
        return options.stream().map(Match::new).collect(Collectors.toList());
    }

    /**
     * Returns the options as tokens of their own.
     *
     * @return <code>-a</code>, <code>-b</code> and so on
     */
    List<String> getTokens()
    {
        final String names = text.substring(1, 1 + options.size());
        return names.chars().mapToObj(name -> Util.HYPHEN + (char) name).collect(Collectors.toList());
    }

    /**
     * Returns whether what follows the options, in this token or the next, is a value.
     *
     * @return true if the last option takes one
     */
    boolean isValueNext()
    {
        return options.stream().anyMatch(Option::hasArg);
    }

    /**
     * Returns the characters left.
     *
     * @return what follows the options in the token, or an empty text
     */
    String getRest()
    {
        return text.substring(1 + options.size());
    }
}
