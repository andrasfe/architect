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
    /** The flattening under way, which {@link #burstToken(String, boolean)} adds to. */
    private Flattening current = new Flattening(new Options(), false);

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
     *  we need to burst the entry to determine its constituents.  For more
     *  information on the bursting algorithm see
     *  {@link PosixParser#burstToken(String, boolean) burstToken}.</li>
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
     * @throws ParseException if a shortened long name matches several options
     */
    @Override
    protected String[] flatten(final Options options, final String[] arguments, final boolean stopAtNonOption)
            throws ParseException
    {
        current = new Flattening(options, stopAtNonOption);
        return current.flatten(arguments);
    }

    /**
     * Breaks <code>token</code> into its constituent parts
     * using the following algorithm.
     *
     * <ul>
     *  <li>ignore the first character ("<b>-</b>")</li>
     *  <li>for each remaining character check if an {@link Option}
     *  exists with that id.</li>
     *  <li>if an {@link Option} does exist then add that character
     *  prepended with "<b>-</b>" to the list of processed tokens.</li>
     *  <li>if the {@link Option} can have an argument value and there
     *  are remaining characters in the token then add the remaining
     *  characters as a token to the list of processed tokens.</li>
     *  <li>if an {@link Option} does <b>NOT</b> exist <b>AND</b>
     *  <code>stopAtNonOption</code> <b>IS</b> set then add the special token
     *  "<b>--</b>" followed by the remaining characters and also
     *  the remaining tokens directly to the processed tokens list.</li>
     *  <li>if an {@link Option} does <b>NOT</b> exist <b>AND</b>
     *  <code>stopAtNonOption</code> <b>IS NOT</b> set then add the
     *  whole token.</li>
     * </ul>
     *
     * @param token The current token to be <b>burst</b>
     * @param stopAtNonOption Specifies whether to stop processing
     * at the first non-Option encountered.
     */
    protected void burstToken(final String token, final boolean stopAtNonOption)
    {
        current.burst(token, stopAtNonOption);
    }

    /** One flattening: its options, and the tokens found so far. */
    private final class Flattening
    {
        /** The options that may be given. */
        private final Options options;

        /** Whether to stop at an argument that is no option. */
        private final boolean stopAtNonOption;

        /** The tokens found so far. */
        private final List<String> tokens = new ArrayList<String>();

        /** Whether the last option found takes a value. */
        private boolean valueExpected;

        /** Whether the arguments left are added as they are. */
        private boolean stopped;

        /**
         * Starts a flattening.
         *
         * @param declared the options that may be given
         * @param stop whether to stop at an argument that is no option
         */
        Flattening(final Options declared, final boolean stop)
        {
            options = declared;
            stopAtNonOption = stop;
        }

        /**
         * Flattens the arguments.
         *
         * @param arguments the arguments
         * @return their tokens
         * @throws ParseException if a shortened long name matches several options
         */
        String[] flatten(final String... arguments) throws ParseException
        {
            for (final String argument : arguments)
            {
                if (stopped || Util.HYPHEN.equals(argument) || Util.DOUBLE_HYPHEN.equals(argument))
                {
                    tokens.add(argument);
                }
                else if (argument.startsWith(Util.DOUBLE_HYPHEN))
                {
                    addLongName(argument);
                }
                else if (argument.startsWith(Util.HYPHEN))
                {
                    addSingleHyphen(argument);
                }
                else
                {
                    addNonOption(argument, stopAtNonOption);
                }
            }
            return tokens.toArray(new String[0]);
        }

        /**
         * Adds <code>--name</code> or <code>--name=value</code>, where the name may be shortened.
         *
         * @param argument the argument
         * @throws ParseException if the shortened name matches several options
         */
        private void addLongName(final String argument) throws ParseException
        {
            final List<String> parts = Util.splitAtEquals(argument);
            final Option option = new Token(options, parts.get(0)).longOption();
            if (option == null)
            {
                addNonOption(argument, stopAtNonOption);
            }
            else
            {
                addOptionOrStop(Util.DOUBLE_HYPHEN + option.getLongOpt());
                tokens.addAll(parts.subList(1, parts.size()));
            }
        }

        /**
         * Adds <code>-S</code>, <code>-name</code> (which may be shortened), or several short options
         * written as one argument.
         *
         * @param argument the argument
         * @throws ParseException if the shortened name matches several options
         */
        private void addSingleHyphen(final String argument) throws ParseException
        {
            if (argument.length() == Util.SHORT_OPTION_LENGTH || options.hasOption(argument))
            {
                addOptionOrStop(argument);
                return;
            }

            final Option option = new Token(options, argument).longOption();
            if (option == null)
            {
                burstToken(argument, stopAtNonOption);
            }
            else
            {
                addOptionOrStop(Util.HYPHEN + option.getLongOpt());
            }
        }

        /**
         * Adds a token with hyphens. If it names an option, a value may follow it if the option takes
         * one; if it names none, flattening stops there if it is to stop at such a token.
         *
         * @param token the token
         */
        private void addOptionOrStop(final String token)
        {
            if (options.hasOption(token))
            {
                valueExpected = options.getOption(token).hasArg();
            }
            else
            {
                stopped = stopAtNonOption;
            }
            tokens.add(token);
        }

        /**
         * Adds an argument that names no option. If flattening stops there, the special token
         * Util.DOUBLE_HYPHEN goes before it, unless it may be the value of the last option.
         *
         * @param argument the argument
         * @param stop whether to stop flattening
         */
        private void addNonOption(final String argument, final boolean stop)
        {
            if (stop && !valueExpected)
            {
                stopped = true;
                tokens.add(Util.DOUBLE_HYPHEN);
            }
            tokens.add(argument);
        }

        /**
         * Adds the short options written as one token, as {@link PosixParser#burstToken(String, boolean)}
         * describes.
         *
         * @param token the token
         * @param stop whether to stop at a character that is no option
         */
        void burst(final String token, final boolean stop)
        {
            final int end = 1 + new Token(options, token).cluster().size();
            for (final char name : token.substring(1, end).toCharArray())
            {
                addOptionOrStop(Util.HYPHEN + name);
            }

            final String rest = token.substring(end);
            if (rest.isEmpty())
            {
                return;
            }
            if (stop || end > 1 && valueExpected)
            {
                addNonOption(rest, stop);
            }
            else
            {
                // the parser reports the whole token
                tokens.add(token);
            }
        }
    }
}
