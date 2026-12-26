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
 * Validates an Option string.
 *
 * @version $Id: OptionValidator.java 1544819 2013-11-23 15:34:31Z tn $
 * @since 1.1
 */
final class OptionValidator
{
    /** Static methods only. */
    private OptionValidator()
    {
    }

    /**
     * Validates whether <code>opt</code> is a permissible Option
     * shortOpt.  The rules that specify if the <code>opt</code>
     * is valid are:
     *
     * <ul>
     *  <li>a single character <code>opt</code> is '?', '@' or a character
     *  that may be part of a Java identifier</li>
     *  <li>a multi character <code>opt</code> only contains characters
     *  that may be part of a Java identifier.</li>
     * </ul>
     * <p>
     * In case {@code opt} is {@code null} no further validation is performed.
     *
     * @param opt The option string to validate, may be null
     * @throws IllegalArgumentException if the Option is not valid.
     */
    static void validateOption(final String opt)
    {
        if (opt == null || "?".equals(opt) || "@".equals(opt))
        {
            return;
        }

        for (final char ch : opt.toCharArray())
        {
            if (!Character.isJavaIdentifierPart(ch))
            {
                throw new IllegalArgumentException(opt.length() == 1
                        ? "Illegal option name '" + ch + "'"
                        : "The option '" + opt + "' contains an illegal character : '" + ch + "'");
            }
        }
    }
}
