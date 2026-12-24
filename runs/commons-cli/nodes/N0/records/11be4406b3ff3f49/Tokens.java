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

/**
 * How the default parser reads a single token against the Options: telling an
 * option from an argument (a number such as -1 can be the value of a pending option), the longest
 * long name a token starts with, and whether a token names a Java-property option ("-Dk=v").
 */
final class Tokens {
    private Tokens() {
    }

    /** An argument is a token that is no option of the Options, or a number. */
    static boolean isArgument(final Options options, final String token) {
        return !isOption(options, token) || isNumber(token);
    }

    private static boolean isNumber(final String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (final NumberFormatException e) {
            return false;
        }
    }

    private static boolean isOption(final Options options, final String token) {
        if (!token.startsWith("-") || token.length() == 1) {
            return false;
        }
        // the token before any '=' (an '=' is never at index 0, since the token starts with "-")
        final int eq = token.indexOf('=');
        final String head = eq == -1 ? token : token.substring(0, eq);
        // a long name or a prefix of one
        if (!options.getMatchingOptions(head).isEmpty()) {
            return true;
        }
        if (!token.startsWith("--") && longPrefix(options, token) != null) {
            return true;
        }
        return isShortOption(options, head.substring(1));
    }

    /** A short name, or a short name followed by its value (<code>name</code> without the hyphen and any "=value"). */
    private static boolean isShortOption(final Options options, final String name) {
        return options.hasShortOption(name) || !name.isEmpty() && options.hasShortOption(name.substring(0, 1));
    }

    /**
     * The longest long name, at least two characters long, that the token (without leading
     * hyphens) starts with and that leaves at least two characters after it; null if none.
     */
    static String longPrefix(final Options options, final String token) {
        final String t = Util.stripLeadingHyphens(token);
        for (int i = t.length() - 2; i > 1; i--) {
            final String prefix = t.substring(0, i);
            if (options.hasLongOption(prefix)) {
                return prefix;
            }
        }
        return null;
    }

    /**
     * The token's first character names an option of the Options that takes two or more values
     * (a Java property such as "Dkey=value"). The token is not empty.
     */
    static boolean isJavaProperty(final Options options, final String token) {
        final Option option = options.getOption(token.substring(0, 1));
        return option != null && (option.getArgs() >= 2 || option.getArgs() == Option.UNLIMITED_VALUES);
    }
}
