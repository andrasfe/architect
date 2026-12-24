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

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.EncoderException;

/**
 * <p>
 * Implements methods common to all codecs defined in RFC 1522: the "encoded-word" <code>=?charset?encoding?text?=</code>
 * around the bytes a concrete codec encodes, and the string methods the B and Q codecs share.
 * </p>
 *
 * <p>
 * <a href="http://www.ietf.org/rfc/rfc1522.txt">RFC 1522</a> describes techniques to allow the encoding of non-ASCII
 * text in various portions of a RFC 822 [2] message header, in a manner which is unlikely to confuse existing message
 * handling software.
 * </p>
 *
 * @see <a href="http://www.ietf.org/rfc/rfc1522.txt"> MIME (Multipurpose Internet Mail Extensions) Part Two: Message
 *      Header Extensions for Non-ASCII Text</a>
 * @author Apache Software Foundation
 * @since 1.3
 */
abstract class RFC1522Codec {

    /**
     * Separator.
     */
    protected static final char SEP = '?';

    /**
     * Postfix
     */
    protected static final String POSTFIX = "?=";

    /**
     * Prefix
     */
    protected static final String PREFIX = "=?";

    /**
     * Applies an RFC 1522 compliant encoding scheme to the given string of text with the given charset: the
     * "encoded-word" around what {@link #doEncoding(byte[])} of a concrete class makes of the text's bytes.
     *
     * @param text
     *            a string to encode
     * @param charset
     *            a charset to be used
     * @return RFC 1522 compliant "encoded-word"
     * @throws EncoderException
     *             thrown if there is an error condition during the Encoding process.
     * @throws UnsupportedEncodingException
     *             thrown if charset is not supported
     */
    protected String encodeText(final String text, final String charset) throws EncoderException,
            UnsupportedEncodingException {
        if (text == null) {
            return null;
        }
        return PREFIX + charset + SEP + getEncoding() + SEP
                + Utils.ascii(doEncoding(text.getBytes(charset))) + POSTFIX;
    }

    /**
     * Applies an RFC 1522 compliant decoding scheme to the given string of text: checks the "encoded-word" and hands
     * its text's bytes to {@link #doDecoding(byte[])} of a concrete class.
     *
     * @param text
     *            a string to decode
     * @return the decoded string
     * @throws DecoderException
     *             thrown if there is an error condition during the Decoding process.
     * @throws UnsupportedEncodingException
     *             thrown if charset specified in the "encoded-word" header is not supported
     */
    protected String decodeText(final String text) throws DecoderException, UnsupportedEncodingException {
        if (text == null) {
            return null;
        }
        if (!text.startsWith(PREFIX) || !text.endsWith(POSTFIX)) {
            throw new DecoderException("RFC 1522 violation: malformed encoded content");
        }
        int to = token(text, PREFIX.length(), "charset");
        String charset = text.substring(PREFIX.length(), to);
        if (charset.isEmpty()) {
            throw new DecoderException("RFC 1522 violation: charset not specified");
        }
        int from = to + 1;
        to = token(text, from, "encoding");
        String encoding = text.substring(from, to);
        if (!getEncoding().equalsIgnoreCase(encoding)) {
            throw new DecoderException("This codec cannot decode " + encoding + " encoded content");
        }
        from = to + 1;
        byte[] data = text.substring(from, text.indexOf(SEP, from)).getBytes(StandardCharsets.US_ASCII);
        return new String(doDecoding(data), charset);
    }

    /**
     * The end of the header token that starts at <code>from</code>: the next separator, which may not be the one of
     * the postfix.
     */
    private static int token(String text, int from, String name) throws DecoderException {
        int to = text.indexOf(SEP, from);
        if (to == text.length() - POSTFIX.length()) {
            throw new DecoderException("RFC 1522 violation: " + name + " token not found");
        }
        return to;
    }

    /**
     * {@link #encodeText} for the public encoders: null stays null (the hook is not asked), and an unknown charset is
     * an EncoderException.
     */
    final String encodeWord(String text, String charset) throws EncoderException {
        if (text == null) {
            return null;
        }
        try {
            return encodeText(text, charset);
        } catch (UnsupportedEncodingException e) {
            throw new EncoderException(e.getMessage(), e);
        }
    }

    /**
     * {@link #decodeText} for the public decoders: null stays null (the hook is not asked), and an unknown charset is
     * a DecoderException.
     */
    final String decodeWord(String text) throws DecoderException {
        if (text == null) {
            return null;
        }
        try {
            return decodeText(text);
        } catch (UnsupportedEncodingException e) {
            throw new DecoderException(e.getMessage(), e);
        }
    }

    /**
     * Returns the codec name (referred to as encoding in the RFC 1522)
     *
     * @return name of the codec
     */
    protected abstract String getEncoding();

    /**
     * Encodes an array of bytes using the defined encoding scheme
     *
     * @param bytes
     *            Data to be encoded
     * @return A byte array containing the encoded data
     * @throws EncoderException
     *             thrown if the Encoder encounters a failure condition during the encoding process.
     */
    protected abstract byte[] doEncoding(byte[] bytes) throws EncoderException;

    /**
     * Decodes an array of bytes using the defined encoding scheme
     *
     * @param bytes
     *            Data to be decoded
     * @return a byte array that contains decoded data
     * @throws DecoderException
     *             A decoder exception is thrown if a Decoder encounters a failure condition during the decode process.
     */
    protected abstract byte[] doDecoding(byte[] bytes) throws DecoderException;
}
