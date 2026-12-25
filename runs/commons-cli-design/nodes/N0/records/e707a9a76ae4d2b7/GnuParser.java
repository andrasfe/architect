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
    /** The argument after which no other is read as an option. */
    private static final String END_OF_OPTIONS = "--";

    /** The length of a hyphen and a short option's name. */
    private static final int SHORT_OPTION_LENGTH = 2;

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
            if (stopped || END_OF_OPTIONS.equals(argument))
            {
                stopped = true;
                tokens.add(argument);
            }
            else if (!argument.startsWith("-") || "-".equals(argument))
            {
                tokens.add(argument);
            }
            else
            {
                stopped = !addOption(tokens, options, argument) && stopAtNonOption;
            }
        }
        return tokens.toArray(new String[0]);
    }

    /**
     * Adds an argument that starts with a hyphen. If it holds an option and its value, they
     * become two tokens.
     *
     * @param tokens the tokens found so far
     * @param options the options that may be given
     * @param argument the argument
     * @return false if it names no option
     */
    private static boolean addOption(final List<String> tokens, final Options options, final String argument)
    {
        final String text = Util.stripLeadingHyphens(argument);
        final String shortOption = argument.substring(0, SHORT_OPTION_LENGTH);
        boolean known = true;
        if (options.hasOption(text))
        {
            tokens.add(argument);
        }
        else if (options.hasOption(text.split("=", 2)[0]))
        {
            // --foo=value, -foo=value
            tokens.addAll(Arrays.asList(argument.split("=", 2)));
        }
        else if (options.hasOption(shortOption))
        {
            // -Dproperty=value
            tokens.add(shortOption);
            tokens.add(argument.substring(SHORT_OPTION_LENGTH));
        }
        else
        {
            tokens.add(argument);
            known = false;
        }
        return known;
    }

}
