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

import java.io.File;
import java.io.FileInputStream;
import java.net.URL;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>Allows Options to be created from a single String.
 * The pattern contains various single character flags and via
 * an optional punctuation character, their expected type.
 * </p>
 *
 * <table border="1">
 *   <caption>Overview of PatternOptionBuilder patterns</caption>
 *   <tr><td>a</td><td>-a flag</td></tr>
 *   <tr><td>b@</td><td>-b [classname] (creates object via empty constructor)</td></tr>
 *   <tr><td>c&gt;</td><td>-c [filename]</td></tr>
 *   <tr><td>d+</td><td>-d [classname]</td></tr>
 *   <tr><td>e%</td><td>-e [number] (creates Double/Long instance depending on existing of a '.')</td></tr>
 *   <tr><td>f/</td><td>-f [url]</td></tr>
 *   <tr><td>g:</td><td>-g [string]</td></tr>
 * </table>
 *
 * <p>
 * For example, the following allows command line flags of '-v -p string-value -f /dir/file'.
 * The exclamation mark precede a mandatory option.
 * </p>
 *
 * <pre>
 *     Options options = PatternOptionBuilder.parsePattern("vp:!f/");
 * </pre>
 *
 * @version $Id: PatternOptionBuilder.java 1677406 2015-05-03 14:27:31Z britter $
 */
public class PatternOptionBuilder
{
    /** String class. */
    public static final Class<String> STRING_VALUE = String.class;

    /** Object class. */
    public static final Class<Object> OBJECT_VALUE = Object.class;

    /** Number class. */
    public static final Class<Number> NUMBER_VALUE = Number.class;

    /** Date class. */
    public static final Class<Date> DATE_VALUE = Date.class;

    /** Class class. */
    public static final Class<?> CLASS_VALUE = Class.class;

    /** FileInputStream class, for a file that is read and so should exist. */
    public static final Class<FileInputStream> EXISTING_FILE_VALUE = FileInputStream.class;

    /** File class. */
    public static final Class<File> FILE_VALUE = File.class;

    /** File array class. */
    public static final Class<File[]> FILES_VALUE = File[].class;

    /** URL class. */
    public static final Class<URL> URL_VALUE = URL.class;

    /** The code that marks an option as required. */
    private static final char REQUIRED = '!';

    /** Stands for "no option named yet"; an option cannot have this name. */
    private static final char NO_NAME = ' ';

    /** The type each other code stands for. */
    private static final Map<Character, Class<?>> TYPES;

    static
    {
        final Map<Character, Class<?>> types = new ConcurrentHashMap<Character, Class<?>>();
        types.put('@', OBJECT_VALUE);
        types.put(':', STRING_VALUE);
        types.put('%', NUMBER_VALUE);
        types.put('+', CLASS_VALUE);
        types.put('#', DATE_VALUE);
        types.put('<', EXISTING_FILE_VALUE);
        types.put('>', FILE_VALUE);
        types.put('*', FILES_VALUE);
        types.put('/', URL_VALUE);
        TYPES = Collections.unmodifiableMap(types);
    }

    /**
     * Retrieve the class that <code>ch</code> represents.
     *
     * @param ch the specified character
     * @return The class that <code>ch</code> represents
     */
    public static Object getValueClass(final char ch)
    {
        return TYPES.get(ch);
    }

    /**
     * Returns whether <code>ch</code> is a value code, i.e.
     * whether it represents a class in a pattern.
     *
     * @param ch the specified character
     * @return true if <code>ch</code> is a value code, otherwise false.
     */
    public static boolean isValueCode(final char ch)
    {
        return ch == REQUIRED || TYPES.containsKey(ch);
    }

    /**
     * Returns the {@link Options} instance represented by <code>pattern</code>.
     *
     * @param pattern the pattern string
     * @return The {@link Options} instance
     */
    public static Options parsePattern(final String pattern)
    {
        final Options options = new Options();
        final StringBuilder codes = new StringBuilder();
        char name = NO_NAME;

        for (final char ch : pattern.toCharArray())
        {
            if (isValueCode(ch))
            {
                codes.append(ch);
            }
            else
            {
                // a character that is no code names an option and ends the one before it
                addNamed(options, name, codes);
                name = ch;
            }
        }
        addNamed(options, name, codes);
        return options;
    }

    /**
     * Adds the option whose name and codes were read, if a name was. Codes before the first name
     * are left for that option.
     *
     * @param options takes the option
     * @param name its name, or {@link #NO_NAME}
     * @param codes its codes, which are used up
     */
    private static void addNamed(final Options options, final char name, final StringBuilder codes)
    {
        if (name != NO_NAME)
        {
            options.addOption(createOption(name, codes.toString()));
            codes.setLength(0);
        }
    }

    /**
     * Creates an option of a pattern.
     *
     * @param name its name
     * @param codes its codes; the last one that stands for a type is the type of its value
     * @return the option, which takes a value if it has a type
     */
    private static Option createOption(final char name, final String codes)
    {
        final String types = codes.replace(String.valueOf(REQUIRED), "");
        final Class<?> type = types.isEmpty() ? null : TYPES.get(types.charAt(types.length() - 1));

        final Option option = new Option(String.valueOf(name), null, type != null, null);
        option.setRequired(codes.contains(String.valueOf(REQUIRED)));
        option.setType(type);
        return option;
    }
}
