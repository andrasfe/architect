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
 * The class PosixParser provides an implementation of the
 * {@link Parser#flatten(Options,String[],boolean) flatten} method.
 *
 * @version $Id: PosixParser.java 1783175 2017-02-16 07:52:05Z britter $
 * @deprecated since 1.3, use the {@link DefaultParser} instead
 */
@Deprecated
public class PosixParser extends Parser
{
    /**
     * <p>An implementation of {@link Parser}'s abstract
     * {@link Parser#flatten(Options,String[],boolean) flatten} method.</p>
     *
     * <p>The following are the rules used by this flatten method.</p>
     * <ol>
     *  <li>if <code>stopAtNonOption</code> is <b>true</b> then do not
     *  burst anymore of <code>arguments</code> entries, just add each
     *  successive entry without further processing.  Otherwise, ignore
     *  <code>stopAtNonOption</code>.</li>
     *  <li>if the current <code>arguments</code> entry is "<b>--</b>"
     *  just add the entry to the list of processed tokens</li>
     *  <li>if the current <code>arguments</code> entry is "<b>-</b>"
     *  just add the entry to the list of processed tokens</li>
     *  <li>if the current <code>arguments</code> entry is two characters
     *  in length and the first character is "<b>-</b>" then check if this
     *  is a valid {@link Option} id.  If it is a valid id, then add the
     *  entry to the list of processed tokens and set the current {@link Option}
     *  member.  If it is not a valid id and <code>stopAtNonOption</code>
     *  is true, then the remaining entries are copied to the list of
     *  processed tokens.  Otherwise, the current entry is ignored.</li>
     *  <li>if the current <code>arguments</code> entry is more than two
     *  characters in length and the first character is "<b>-</b>" then
     *  we need to burst the entry to determine its constituents: each
     *  character that is an option becomes a token; the first one that takes
     *  an argument gets the rest of the entry as its value, and the first
     *  character that is no option ends the bursting.</li>
     *  <li>if the current <code>arguments</code> entry is not handled
     *  by any of the previous rules, then the entry is added to the list
     *  of processed tokens.</li>
     * </ol>
     *
     * @param options The command line {@link Options}
     * @param arguments The command line arguments to be parsed
     * @param stopAtNonOption Specifies whether to stop flattening
     * when an non option is found.
     * @return The flattened <code>arguments</code> String array.
     */
    @Override
    protected String[] flatten(Options options, String[] arguments, boolean stopAtNonOption) throws ParseException
    {
        return new Flattening(options, stopAtNonOption).run(arguments);
    }

    /** The state of one flattening, so that a parser keeps none between calls. */
    private static final class Flattening
    {
        private final Options options;
        private final boolean stop;
        private final List<String> tokens = new ArrayList<String>();
        private boolean rest;
        private Option current;

        Flattening(final Options options, final boolean stop)
        {
            this.options = options;
            this.stop = stop;
        }

        String[] run(final String[] arguments) throws ParseException
        {
            for (int i = 0; i < arguments.length; i++)
            {
                token(arguments[i]);
                if (rest)
                {
                    for (i++; i < arguments.length; i++)
                    {
                        tokens.add(arguments[i]);
                    }
                }
            }
            return tokens.toArray(new String[tokens.size()]);
        }

        private void token(final String token) throws ParseException
        {
            if ("-".equals(token) || "--".equals(token))
            {
                tokens.add(token);
            }
            else if (token.startsWith("--"))
            {
                final int eq = token.indexOf('=');
                final String opt = eq == -1 ? token : token.substring(0, eq);
                final List<String> matching = options.getMatchingOptions(opt);
                if (matching.isEmpty())
                {
                    nonOption(token);
                }
                else if (matching.size() > 1)
                {
                    throw new AmbiguousOptionException(opt, matching);
                }
                else
                {
                    current = options.getOption(matching.get(0));
                    tokens.add("--" + current.getLongOpt());
                    if (eq != -1)
                    {
                        tokens.add(token.substring(eq + 1));
                    }
                }
            }
            else if (token.startsWith("-"))
            {
                if (token.length() == 2 || options.hasOption(token))
                {
                    option(token);
                }
                else if (!options.getMatchingOptions(token).isEmpty())
                {
                    final List<String> matching = options.getMatchingOptions(token);
                    if (matching.size() > 1)
                    {
                        throw new AmbiguousOptionException(token, matching);
                    }
                    option("-" + options.getOption(matching.get(0)).getLongOpt());
                }
                else
                {
                    burst(token);
                }
            }
            else
            {
                nonOption(token);
            }
        }

        private void nonOption(final String value)
        {
            if (stop && (current == null || !current.hasArg()))
            {
                rest = true;
                tokens.add("--");
            }
            tokens.add(value);
        }

        private void option(final String token)
        {
            current = options.getOption(token);
            if (stop && current == null)
            {
                rest = true;
            }
            tokens.add(token);
        }

        private void burst(final String token)
        {
            for (int i = 1; i < token.length(); i++)
            {
                final String ch = String.valueOf(token.charAt(i));
                if (options.hasOption(ch))
                {
                    tokens.add("-" + ch);
                    current = options.getOption(ch);
                    if (current.hasArg() && token.length() != i + 1)
                    {
                        tokens.add(token.substring(i + 1));
                        return;
                    }
                }
                else if (stop)
                {
                    nonOption(token.substring(i));
                    return;
                }
                else
                {
                    tokens.add(token);
                    return;
                }
            }
        }
    }
}
