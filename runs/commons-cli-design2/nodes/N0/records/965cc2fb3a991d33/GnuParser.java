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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The class GnuParser provides an implementation of the
 * {@link Parser#flatten(Options, String[], boolean) flatten} method.
 *
 * @version $Id: GnuParser.java 1445352 2013-02-12 20:48:19Z tn $
 * @deprecated since 1.3, use the {@link DefaultParser} instead
 */
@Deprecated
public class GnuParser extends Parser
{
    /**
     * This flatten method does so using the following rules:
     * <ol>
     *   <li>If an {@link Option} exists for the first character of
     *   the <code>arguments</code> entry <b>AND</b> an {@link Option}
     *   does not exist for the whole <code>argument</code> then
     *   add the first character as an option to the processed tokens
     *   list e.g. "-D" and add the rest of the entry to the also.</li>
     *   <li>Otherwise just add the token to the processed tokens list.</li>
     * </ol>
     *
     * @param options The Options to parse the arguments by.
     * @param arguments The arguments that have to be flattened.
     * @param stopAtNonOption specifies whether to stop flattening when
     * a non option has been encountered
     * @return a String array of the flattened arguments
     */
    @Override
    protected String[] flatten(final Options options, final String[] arguments, final boolean stopAtNonOption)
    {
        final List<String> tokens = new ArrayList<String>();
        boolean stopped = false;
        for (final String argument : arguments)
        {
            if (stopped || !Util.isHyphenated(argument))
            {
                tokens.add(argument);
                continue;
            }
            stopped = Util.DOUBLE_HYPHEN.equals(argument);
            final List<String> found = optionTokens(options, argument);
            if (found.isEmpty())
            {
                // no option: the parser takes it as an argument or reports it
                tokens.add(argument);
                stopped |= stopAtNonOption;
            }
            else
            {
                tokens.addAll(found);
            }
        }
        return tokens.toArray(new String[0]);
    }

    /**
     * Splits an argument into an option and its value, if it holds both.
     *
     * @param options the options that may be given
     * @param argument the argument, which starts with a hyphen
     * @return the option, with its value if there is one; empty if the argument names no option
     */
    private static List<String> optionTokens(final Options options, final String argument)
    {
        if (options.hasOption(Util.stripLeadingHyphens(argument)))
        {
            return Collections.singletonList(argument);
        }

        // --foo=value, -foo=value
        final List<String> parts = Util.splitAtEquals(argument);
        if (options.hasOption(Util.stripLeadingHyphens(parts.get(0))))
        {
            return parts;
        }

        // -Dproperty=value
        final String shortOption = argument.substring(0, Util.SHORT_OPTION_LENGTH);
        if (options.hasOption(shortOption))
        {
            return Arrays.asList(shortOption, argument.substring(Util.SHORT_OPTION_LENGTH));
        }
        return Collections.emptyList();
    }
}
