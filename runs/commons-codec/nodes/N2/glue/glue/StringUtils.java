/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.codec.binary;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Converts String to and from bytes using the encodings required by the Java specification. These encodings are
 * specified in <a href="http://java.sun.com/j2se/1.4.2/docs/api/java/nio/charset/Charset.html">Standard charsets</a>.
 * The six standard charsets are java.nio's {@link StandardCharsets}: no lookup by name, and no
 * {@link UnsupportedEncodingException} that cannot happen. A null passes through as null.
 *
 * @see org.apache.commons.codec.CharEncoding
 * @author <a href="mailto:ggregory@seagullsw.com">Gary Gregory</a>
 * @version $Id: StringUtils.java 801391 2009-08-05 19:55:54Z ggregory $
 * @since 1.4
 */
public class StringUtils {

    /** The bytes of a string in ISO-8859-1. */
    public static byte[] getBytesIso8859_1(String string) {
        return getBytes(string, StandardCharsets.ISO_8859_1);
    }

    /** The bytes of a string in US-ASCII. */
    public static byte[] getBytesUsAscii(String string) {
        return getBytes(string, StandardCharsets.US_ASCII);
    }

    /** The bytes of a string in UTF-16 (big-endian, with a byte-order mark). */
    public static byte[] getBytesUtf16(String string) {
        return getBytes(string, StandardCharsets.UTF_16);
    }

    /** The bytes of a string in UTF-16BE. */
    public static byte[] getBytesUtf16Be(String string) {
        return getBytes(string, StandardCharsets.UTF_16BE);
    }

    /** The bytes of a string in UTF-16LE. */
    public static byte[] getBytesUtf16Le(String string) {
        return getBytes(string, StandardCharsets.UTF_16LE);
    }

    /** The bytes of a string in UTF-8. */
    public static byte[] getBytesUtf8(String string) {
        return getBytes(string, StandardCharsets.UTF_8);
    }

    /**
     * The bytes of a string in the named charset.
     *
     * @throws IllegalStateException
     *             if the charset is not supported (a checked exception turned unchecked)
     */
    public static byte[] getBytesUnchecked(String string, String charsetName) {
        if (string == null) {
            return null;
        }
        try {
            return string.getBytes(charsetName);
        } catch (UnsupportedEncodingException e) {
            throw unsupported(charsetName, e);
        }
    }

    /**
     * A string of the bytes in the named charset.
     *
     * @throws IllegalStateException
     *             if the charset is not supported (a checked exception turned unchecked)
     */
    public static String newString(byte[] bytes, String charsetName) {
        if (bytes == null) {
            return null;
        }
        try {
            return new String(bytes, charsetName);
        } catch (UnsupportedEncodingException e) {
            throw unsupported(charsetName, e);
        }
    }

    /** A string of bytes in ISO-8859-1. */
    public static String newStringIso8859_1(byte[] bytes) {
        return newString(bytes, StandardCharsets.ISO_8859_1);
    }

    /** A string of bytes in US-ASCII. */
    public static String newStringUsAscii(byte[] bytes) {
        return newString(bytes, StandardCharsets.US_ASCII);
    }

    /** A string of bytes in UTF-16 (big-endian unless a byte-order mark says otherwise). */
    public static String newStringUtf16(byte[] bytes) {
        return newString(bytes, StandardCharsets.UTF_16);
    }

    /** A string of bytes in UTF-16BE. */
    public static String newStringUtf16Be(byte[] bytes) {
        return newString(bytes, StandardCharsets.UTF_16BE);
    }

    /** A string of bytes in UTF-16LE. */
    public static String newStringUtf16Le(byte[] bytes) {
        return newString(bytes, StandardCharsets.UTF_16LE);
    }

    /** A string of bytes in UTF-8. */
    public static String newStringUtf8(byte[] bytes) {
        return newString(bytes, StandardCharsets.UTF_8);
    }

    private static byte[] getBytes(String string, Charset charset) {
        return string == null ? null : string.getBytes(charset);
    }

    private static String newString(byte[] bytes, Charset charset) {
        return bytes == null ? null : new String(bytes, charset);
    }

    private static IllegalStateException unsupported(String charsetName, UnsupportedEncodingException e) {
        return new IllegalStateException(charsetName + ": " + e);
    }
}
