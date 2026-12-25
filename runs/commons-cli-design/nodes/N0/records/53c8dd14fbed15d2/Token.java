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
 * One token of the command line, read against the options there are. Reading it changes nothing.
 */
final class Token
{
    /** The shortest long name that may run on into its value, as in <code>-Xmx512m</code>. */
    private static final int SHORTEST_RUN_ON = 2;

    /** The shortest value that such a name may run on into. */
    private static final int SHORTEST_VALUE = 2;

    /** The options that may be given. */
    private final Options options;

    /** The token as it was given. */
    private final String text;

    /** The part before an equals sign, with its hyphens. */
    private final String name;

    /** The part after an equals sign, or empty if there is no such sign. */
    private final List<String> values;

    /**
     * Creates a token.
     *
     * @param declared the options that may be given
     * @param given the token as it was given
     */
    Token(final Options declared, final String given)
    {
        final List<String> parts = Util.splitAtEquals(given);
        options = declared;
        text = given;
        name = parts.get(0);
        values = parts.subList(1, parts.size());
    }

    /**
     * Returns the option that this whole token names.
     *
     * @return the option
     * @throws ParseException if there is none
     */
    Option requireOption() throws ParseException
    {
        if (!options.hasOption(text))
        {
            throw unrecognized(text);
        }
        return options.getOption(text);
    }

    /**
     * Creates the exception for a token that should name an option and does not.
     *
     * @param token the token as it was given
     * @return the exception, an UnrecognizedOptionException
     */
    static ParseException unrecognized(final String token)
    {
        return new UnrecognizedOptionException("Unrecognized option: " + token, token);
    }

    /**
     * Returns whether this token may be the value of the option before it: it is a number, or does
     * not start like an option. More tokens start like one than {@link #match()} accepts, such as
     * <code>--flag=value</code> or a shortened name of several options. They are mistakes to
     * report, not values.
     *
     * @return true if the token can be read as an argument
     */
    boolean isArgument()
    {
        return isNumber() || !isOptionLike();
    }

    /**
     * Finds the option this token means and the values that are part of it.
     * <pre>
     * --L  --L=V  -L  -L=V  -LV  -S  -S=V  -SV1=V2
     * </pre>
     * L is a long name, whole or shortened, S a short one.
     *
     * @return the option and values, or null if no option matches the whole token
     * @throws ParseException if it is a shortened long name of several options
     */
    Match match() throws ParseException
    {
        // "-=value" names no option, even when an option is named ""
        if (!Util.isHyphenated(text) || Util.HYPHEN.equals(name))
        {
            return null;
        }
        if (text.startsWith(Util.DOUBLE_HYPHEN))
        {
            return matchName(options.getOptionByLongName(name));
        }
        if (name.length() == Util.SHORT_OPTION_LENGTH)
        {
            return matchName(options.getOption(name));
        }

        final String bare = name.substring(1);
        if (values.isEmpty())
        {
            return matchWithoutEquals(bare);
        }
        final Match property = matchProperty(bare);
        return property == null ? matchName(options.getOptionByLongName(name)) : property;
    }

    /**
     * Returns whether this token can be several short options written as one, like <code>-abc</code>,
     * if no option matches the whole token.
     *
     * @return true if it has one hyphen, two characters or more after it, and no equals sign
     */
    boolean isClusterLike()
    {
        return text.matches("-[^-=][^=]+");
    }

    /**
     * Reads the short options written as one token. The first character after the hyphen that names
     * no option ends them, and so does an option that takes a value, which is the rest of the token.
     *
     * @return the options, one for each character after the hyphen
     */
    List<Option> cluster()
    {
        final List<Option> cluster = new ArrayList<Option>();
        for (int i = 1; i < text.length(); i++)
        {
            final Option option = options.getOption(text.substring(i, i + 1));
            if (option == null)
            {
                break;
            }
            cluster.add(option);
            if (option.hasArg())
            {
                break;
            }
        }
        return cluster;
    }

    /**
     * Returns what {@link #cluster()} leaves of the token.
     *
     * @return the characters after those that name its options, or an empty text
     */
    String clusterRest()
    {
        return text.substring(1 + cluster().size());
    }

    /**
     * Matches an option by its name, with the value after an equals sign if there is one.
     *
     * @param option the option of the name, or null if there is none
     * @return the option and value, or null if there is no option or it does not take the value
     */
    private Match matchName(final Option option)
    {
        if (option == null || !values.isEmpty() && !option.acceptsArg())
        {
            return null;
        }
        return new Match(option, values);
    }

    /**
     * Matches one hyphen and a name of several characters, without an equals sign.
     *
     * @param bare the name without its hyphen
     * @return the option, with a value if the name runs on into one, or null
     * @throws ParseException if it is a shortened long name of several options
     */
    private Match matchWithoutEquals(final String bare) throws ParseException
    {
        final Option named = options.hasShortOption(bare) ? options.getOption(bare) : options.getOptionByLongName(name);
        if (named != null)
        {
            return new Match(named, values);
        }

        // a name that runs on into its value: -Xmx512m, -Dproperty
        final String runOn = longNameAtStart();
        if (runOn != null && options.getOption(runOn).acceptsArg())
        {
            return new Match(options.getOption(runOn), Arrays.asList(bare.substring(runOn.length())));
        }
        return matchProperty(bare);
    }

    /**
     * Matches a property, <code>-Dkey</code> or <code>-Dkey=value</code>.
     *
     * @param bare the name without its hyphen
     * @return the option named by the first character, with the key and the value if there is one, or
     * null if that names no option that takes several values
     */
    private Match matchProperty(final String bare)
    {
        final Option named = options.getOption(bare.substring(0, 1));
        if (named == null || !named.acceptsProperty())
        {
            return null;
        }
        final List<String> property = new ArrayList<String>(values);
        property.add(0, bare.substring(1));
        return new Match(named, property);
    }

    /**
     * Finds the long name this token runs on from (<code>-Xmx512m</code> from <code>Xmx</code>).
     *
     * @return the longest such name that leaves two characters or more for the value, or null
     */
    private String longNameAtStart()
    {
        final String run = text.substring(1);
        for (int end = run.length() - SHORTEST_VALUE; end >= SHORTEST_RUN_ON; end--)
        {
            if (options.hasLongOption(run.substring(0, end)))
            {
                return run.substring(0, end);
            }
        }
        return null;
    }

    /**
     * Returns whether this token starts like one of the options.
     *
     * @return true if it has a hyphen and after it the beginning of a long name, or an option's name
     */
    private boolean isOptionLike()
    {
        return Util.isHyphenated(text)
                && (!options.getMatchingOptions(name).isEmpty()
                    || !text.startsWith(Util.DOUBLE_HYPHEN) && longNameAtStart() != null
                    || isShortOptionLike(name.substring(1)));
    }

    /**
     * Returns whether a name is a short option, or starts with one.
     *
     * @param bare a name without its first hyphen
     * @return true if it is or does
     */
    private boolean isShortOptionLike(final String bare)
    {
        return options.hasShortOption(bare) || !bare.isEmpty() && options.hasShortOption(bare.substring(0, 1));
    }

    /**
     * Returns whether this token is a number.
     *
     * @return true if it is
     */
    private boolean isNumber()
    {
        try
        {
            Double.parseDouble(text);
            return true;
        }
        catch (final NumberFormatException e)
        {
            return false;
        }
    }
}
