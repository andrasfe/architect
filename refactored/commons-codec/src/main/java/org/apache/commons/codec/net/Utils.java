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

package org.apache.commons.codec.net;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.BitSet;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.EncoderException;

/**
 * What the codecs of this package share: the escape coding of the URL, quoted-printable and Q codecs (a safe byte
 * stands for itself, any other byte is an escape byte followed by its two upper-case hex digits), encoded bytes as an
 * ASCII string, and the answer to an object none of a codec's overloads takes.
 *
 * @since 1.4
 */
class Utils {

    /**
     * Escapes every byte that is not safe. A safe blank is written as <code>blank</code> (a blank itself, '+' for
     * URLs, '_' for Q encoding).
     *
     * @return the escaped bytes, or null for null
     */
    static byte[] encode(BitSet safe, byte[] bytes, int escape, int blank) {
        if (bytes == null) {
            return null;
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (int i = 0; i < bytes.length; i++) {
            int b = bytes[i] & 0xFF;
            if (!safe.get(b)) {
                buffer.write(escape);
                buffer.write(hexDigit(b >> 4));
                buffer.write(hexDigit(b));
            } else {
                buffer.write(b == ' ' ? blank : b);
            }
        }
        return buffer.toByteArray();
    }

    /**
     * Undoes {@link #encode}: <code>blank</code> stands for a blank, <code>escape</code> starts two hex digits.
     *
     * @param truncated
     *            the message when the input ends inside an escape
     * @return the decoded bytes, or null for null
     * @throws DecoderException
     *             if an escape is not followed by two hex digits
     */
    static byte[] decode(byte[] bytes, int escape, int blank, String truncated) throws DecoderException {
        if (bytes == null) {
            return null;
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (int i = 0; i < bytes.length; i++) {
            int b = bytes[i];
            if (b == blank) {
                buffer.write(' ');
            } else if (b == escape) {
                try {
                    int u = digit16(bytes[++i]);
                    int l = digit16(bytes[++i]);
                    buffer.write((u << 4) + l);
                } catch (ArrayIndexOutOfBoundsException e) {
                    throw new DecoderException(truncated, e);
                }
            } else {
                buffer.write(b);
            }
        }
        return buffer.toByteArray();
    }

    /** The upper-case hex digit of the low four bits of n. */
    private static int hexDigit(int n) {
        return Character.toUpperCase(Character.forDigit(n & 0xF, URLCodec.RADIX));
    }

    private static int digit16(byte b) throws DecoderException {
        int i = Character.digit((char) b, URLCodec.RADIX);
        if (i == -1) {
            throw new DecoderException("Invalid URL encoding: not a valid digit (radix " + URLCodec.RADIX + "): " + b);
        }
        return i;
    }

    /** Encoded bytes as a string of their ASCII characters; null for null. */
    static String ascii(byte[] bytes) {
        return bytes == null ? null : new String(bytes, StandardCharsets.US_ASCII);
    }

    /**
     * What encode(Object) gives for an object of a type it has no overload for: null stays null, anything else is
     * an error.
     *
     * @param how
     *            how the codec would have encoded it, as the message says it ("URL encoded")
     */
    static Object notEncodable(Object value, String how) throws EncoderException {
        if (value == null) {
            return null;
        }
        throw new EncoderException("Objects of type " + value.getClass().getName() + " cannot be " + how);
    }

    /** {@link #notEncodable}'s counterpart for decode(Object). */
    static Object notDecodable(Object value, String how) throws DecoderException {
        if (value == null) {
            return null;
        }
        throw new DecoderException("Objects of type " + value.getClass().getName() + " cannot be " + how);
    }
}
