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

import java.util.Arrays;
import java.util.List;

/**
 * How a token of the command line is written: its hyphens, equals sign and quotes.
 *
 * @version $Id: Util.java 1443102 2013-02-06 18:12:16Z tn $
 */
final class Util
{
    /** One hyphen: it starts a short name, and alone it is an argument. */
    static final String HYPHEN = "-";

    /** Two hyphens: they start a long name, and alone they end the options. */
    static final String DOUBLE_HYPHEN = "--";

    /** The length of a hyphen and a short option's name. */
    static final int SHORT_OPTION_LENGTH = 2;

    /** Static members only. */
    private Util()
    {
    }

    /**
     * Remove the hyphens from the beginning of <code>str</code> and
     * return the new String.
     *
     * @param str The string from which the hyphens should be removed.
     *
     * @return the new String.
     */
    static String stripLeadingHyphens(final String str)
    {
        return str == null ? null : str.replaceFirst("\\A--?", "");
    }

    /**
     * Returns whether a token is written like an option: a hyphen and something after it.
     *
     * @param str the token
     * @return true if it is
     */
    static boolean isHyphenated(final String str)
    {
        return str.matches("(?s)-.+");
    }

    /**
     * Splits a token at its first equals sign.
     *
     * @param str the token
     * @return the parts before and after the sign, or the whole token if there is none
     */
    static List<String> splitAtEquals(final String str)
    {
        return Arrays.asList(str.split("=", 2));
    }

    /**
     * Remove the leading and trailing quotes from <code>str</code>.
     * E.g. if str is '"one two"', then 'one two' is returned.
     *
     * @param str The string from which the leading and trailing quotes
     * should be removed.
     *
     * @return The string without the leading and trailing quotes.
     */
    static String stripLeadingAndTrailingQuotes(final String str)
    {
        // the quotes at both ends are removed when they are the only two
        return str.replaceFirst("\\A\"([^\"]*)\"\\z", "$1");
    }
}
