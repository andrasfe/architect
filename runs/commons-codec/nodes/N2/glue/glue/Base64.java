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

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.apache.commons.codec.BinaryDecoder;
import org.apache.commons.codec.BinaryEncoder;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.EncoderException;

/**
 * Provides Base64 encoding and decoding as defined by RFC 2045.
 *
 * <p>
 * This class implements section <cite>6.8. Base64 Content-Transfer-Encoding</cite> from RFC 2045 <cite>Multipurpose
 * Internet Mail Extensions (MIME) Part One: Format of Internet Message Bodies</cite> by Freed and Borenstein.
 * </p>
 * <p>
 * The class can be parameterized in the following manner with various constructors:
 * <ul>
 * <li>URL-safe mode: Default off.</li>
 * <li>Line length: Default 76. Line length that aren't multiples of 4 will still essentially end up being multiples of
 * 4 in the encoded data.
 * <li>Line separator: Default is CRLF ("\r\n")</li>
 * </ul>
 * </p>
 * <p>
 * One streaming core serves the one-shot methods and {@link Base64InputStream} / {@link Base64OutputStream}: input is
 * fed in pieces ({@link #encode(byte[], int, int)}, {@link #decode(byte[], int, int)}, a negative length marking its
 * end), output collects in a buffer that is read out with {@link #readResults(byte[], int, int)}. The digits
 * themselves are {@link Base64Digits}'s.
 * </p>
 * <p>
 * Since this class operates directly on byte streams, and not character streams, it is hard-coded to only encode/decode
 * character encodings which are compatible with the lower 127 ASCII chart (ISO-8859-1, Windows-1252, UTF-8, etc).
 * </p>
 *
 * @see <a href="http://www.ietf.org/rfc/rfc2045.txt">RFC 2045</a>
 * @author Apache Software Foundation
 * @since 1.0
 * @version $Id: Base64.java 801706 2009-08-06 16:27:06Z niallp $
 */
public class Base64 implements BinaryEncoder, BinaryDecoder {
    private static final int DEFAULT_BUFFER_SIZE = 8192;

    /**
     * Chunk size per RFC 2045 section 6.8.
     *
     * <p>
     * The {@value} character limit does not count the trailing CRLF, but counts all other characters, including any
     * equal signs.
     * </p>
     *
     * @see <a href="http://www.ietf.org/rfc/rfc2045.txt">RFC 2045 section 6.8</a>
     */
    static final int CHUNK_SIZE = 76;

    /**
     * Chunk separator per RFC 2045 section 2.1.
     *
     * <p>
     * N.B. The next major release may break compatibility and make this field private.
     * </p>
     *
     * @see <a href="http://www.ietf.org/rfc/rfc2045.txt">RFC 2045 section 2.1</a>
     */
    static final byte[] CHUNK_SEPARATOR = {'\r', '\n'};

    /** Byte used to pad output. */
    private static final byte PAD = '=';

    /** What a base64 text may hold besides digits: padding, and whitespace between them. */
    private static final String PAD_OR_WHITESPACE = "= \t\n\r";

    /** Encoding with '-' and '_' for the digits 62 and 63, and no padding. */
    private final boolean urlSafe;

    /** The digit of each 6-bit value in this codec's alphabet ({@link Base64Digits#encode(int, boolean)}). */
    private final byte[] encodeTable;

    /** Encoded lines are this long (a multiple of 4); 0: one line, no separator. */
    private final int lineLength;

    /**
     * Ends each encoded line; empty when the codec was not asked for lines. (1.4 sized its buffers by the separator
     * only then, so the room this codec makes for a group of output depends on it the same way.)
     */
    private final byte[] lineSeparator;

    /** Output not read yet, from readPos to pos; null when none is pending. */
    private byte[] buffer;

    private int pos;

    private int readPos;

    /** Characters encoded into the current line. */
    private int currentLinePos;

    /** Bytes (encoding) or digits (decoding) of the current group seen so far. */
    private int modulus;

    /** The input has ended (a negative length, or padding while decoding); nothing more is taken. */
    private boolean eof;

    /** The bits of the current group, the latest in the lowest bits. */
    private int x;

    /**
     * Creates a Base64 codec used for decoding (all modes) and encoding in URL-unsafe mode.
     * <p>
     * When encoding the line length is 76, the line separator is CRLF, and the encoding table is STANDARD_ENCODE_TABLE.
     * </p>
     *
     * <p>
     * When decoding all variants are supported.
     * </p>
     */
    public Base64() {
        this(false);
    }

    /**
     * Creates a Base64 codec used for decoding (all modes) and encoding in the given URL-safe mode.
     * <p>
     * When encoding the line length is 76, the line separator is CRLF, and the encoding table is STANDARD_ENCODE_TABLE.
     * </p>
     *
     * <p>
     * When decoding all variants are supported.
     * </p>
     *
     * @param urlSafe
     *            if <code>true</code>, URL-safe encoding is used. In most cases this should be set to
     *            <code>false</code>.
     * @since 1.4
     */
    public Base64(boolean urlSafe) {
        this(urlSafe, CHUNK_SIZE, CHUNK_SEPARATOR);
    }

    /**
     * Creates a Base64 codec used for decoding (all modes) and encoding in URL-unsafe mode.
     * <p>
     * When encoding the line length is given in the constructor, the line separator is CRLF, and the encoding table is
     * STANDARD_ENCODE_TABLE.
     * </p>
     * <p>
     * Line lengths that aren't multiples of 4 will still essentially end up being multiples of 4 in the encoded data.
     * </p>
     * <p>
     * When decoding all variants are supported.
     * </p>
     *
     * @param lineLength
     *            Each line of encoded data will be at most of the given length (rounded down to nearest multiple of 4).
     *            If lineLength <= 0, then the output will not be divided into lines (chunks). Ignored when decoding.
     * @since 1.4
     */
    public Base64(int lineLength) {
        this(false, lineLength, CHUNK_SEPARATOR);
    }

    /**
     * Creates a Base64 codec used for decoding (all modes) and encoding in URL-unsafe mode.
     * <p>
     * When encoding the line length and line separator are given in the constructor, and the encoding table is
     * STANDARD_ENCODE_TABLE.
     * </p>
     * <p>
     * Line lengths that aren't multiples of 4 will still essentially end up being multiples of 4 in the encoded data.
     * </p>
     * <p>
     * When decoding all variants are supported.
     * </p>
     *
     * @param lineLength
     *            Each line of encoded data will be at most of the given length (rounded down to nearest multiple of 4).
     *            If lineLength <= 0, then the output will not be divided into lines (chunks). Ignored when decoding.
     * @param lineSeparator
     *            Each line of encoded data will end with this sequence of bytes.
     * @throws IllegalArgumentException
     *             Thrown when the provided lineSeparator included some base64 characters.
     * @since 1.4
     */
    public Base64(int lineLength, byte[] lineSeparator) {
        this(lineLength, lineSeparator, false);
    }

    /**
     * Creates a Base64 codec used for decoding (all modes) and encoding in URL-unsafe mode.
     * <p>
     * When encoding the line length and line separator are given in the constructor, and the encoding table is
     * STANDARD_ENCODE_TABLE.
     * </p>
     * <p>
     * Line lengths that aren't multiples of 4 will still essentially end up being multiples of 4 in the encoded data.
     * </p>
     * <p>
     * When decoding all variants are supported.
     * </p>
     *
     * @param lineLength
     *            Each line of encoded data will be at most of the given length (rounded down to nearest multiple of 4).
     *            If lineLength <= 0, then the output will not be divided into lines (chunks). Ignored when decoding.
     * @param lineSeparator
     *            Each line of encoded data will end with this sequence of bytes. If null, the output is not divided
     *            into lines.
     * @param urlSafe
     *            Instead of emitting '+' and '/' we emit '-' and '_' respectively. urlSafe is only applied to encode
     *            operations. Decoding seamlessly handles both modes.
     * @throws IllegalArgumentException
     *             The provided lineSeparator included some base64 characters. That's not going to work!
     * @since 1.4
     */
    public Base64(int lineLength, byte[] lineSeparator, boolean urlSafe) {
        this(urlSafe, lineSeparator == null ? 0 : lineLength,
            lineSeparator == null ? CHUNK_SEPARATOR : checkSeparator(lineSeparator));
    }

    /** A codec whose line separator holds no base64 character (CHUNK_SEPARATOR, or one checkSeparator passed). */
    private Base64(boolean urlSafe, int lineLength, byte[] lineSeparator) {
        this.lineLength = Math.max(lineLength, 0) / 4 * 4;
        this.lineSeparator = lineLength > 0 ? lineSeparator.clone() : new byte[0];
        this.urlSafe = urlSafe;
        this.encodeTable = new byte[64];
        for (int v = 0; v < encodeTable.length; v++) {
            encodeTable[v] = (byte) Base64Digits.encode(v, urlSafe);
        }
    }

    /**
     * The line separator, if it holds no base64 character (a digit of either alphabet, or padding).
     *
     * @throws IllegalArgumentException
     *             if it holds one
     */
    private static byte[] checkSeparator(byte[] lineSeparator) {
        for (byte b : lineSeparator) {
            if (isBase64(b)) {
                throw new IllegalArgumentException("lineSeperator must not contain base64 characters: ["
                    + utf8(lineSeparator) + "]");
            }
        }
        return lineSeparator;
    }

    /**
     * Returns our current encode mode. True if we're URL-SAFE, false otherwise.
     *
     * @return true if we're in URL-SAFE mode, false otherwise.
     * @since 1.4
     */
    public boolean isUrlSafe() {
        return urlSafe;
    }

    /**
     * Returns true if this Base64 object has buffered data for reading.
     *
     * @return true if there is Base64 object still available for reading.
     */
    boolean hasData() {
        return buffer != null;
    }

    /**
     * Returns the amount of buffered data available for reading.
     *
     * @return The amount of buffered data available for reading.
     */
    int avail() {
        return buffer != null ? pos - readPos : 0;
    }

    /**
     * Extracts buffered data into the provided byte[] array, starting at position bPos, up to a maximum of bAvail
     * bytes. Returns how many bytes were actually extracted.
     *
     * @param b
     *            byte[] array to extract the buffered data into.
     * @param bPos
     *            position in byte[] array to start extraction at.
     * @param bAvail
     *            amount of bytes we're allowed to extract. We may extract fewer (if fewer are available).
     * @return The number of bytes successfully extracted into the provided byte[] array: 0 while nothing is pending,
     *         -1 once nothing is pending and the input has ended.
     */
    int readResults(byte[] b, int bPos, int bAvail) {
        if (buffer == null) {
            return eof ? -1 : 0;
        }
        int len = Math.min(pos - readPos, bAvail);
        if (buffer == b) {
            buffer = null; // the output went straight into b (setInitialBuffer), all of it
            return len;
        }
        System.arraycopy(buffer, readPos, b, bPos, len);
        readPos += len;
        if (readPos >= pos) {
            buffer = null;
        }
        return len;
    }

    /**
     * Has the next output written straight into out, from outPos on, as long as it fits (else it is moved to a buffer
     * twice the size, as any buffer). The streams pass the reader's array when it is to be filled whole, the one-shot
     * encoder an array of the exact encoded length.
     */
    void setInitialBuffer(byte[] out, int outPos) {
        buffer = out;
        pos = outPos;
        readPos = outPos;
    }

    /**
     * The streams' check of a read or write's arguments: b is not null (b.length throws the NullPointerException), and
     * offset and len are not negative and lie within b (offset + len as an int, as 1.4 adds them).
     *
     * @throws IndexOutOfBoundsException
     *             if offset or len is out of range
     */
    static void checkBounds(byte[] b, int offset, int len) {
        if (offset > b.length || offset < 0 || len < 0 || offset + len > b.length) {
            throw new IndexOutOfBoundsException();
        }
    }

    /**
     * <p>
     * Encodes all of the provided data, starting at inPos, for inAvail bytes. Must be called at least twice: once with
     * the data to encode, and once with inAvail set to "-1" to alert encoder that EOF has been reached, so flush last
     * remaining bytes (if not multiple of 3).
     * </p>
     * <p>
     * At the end the last one or two bytes become two or three digits (and padding, unless URL-safe), and a line that
     * is still in the buffer gets its separator; a line the streams have handed out already gets none, as in 1.4.
     * </p>
     *
     * @param in
     *            byte[] array of binary data to base64 encode.
     * @param inPos
     *            Position to start reading data from.
     * @param inAvail
     *            Amount of bytes available from input for encoding.
     */
    void encode(byte[] in, int inPos, int inAvail) {
        if (eof) {
            return;
        }
        if (inAvail < 0) {
            eof = true;
            reserve(4 + lineSeparator.length);
            if (modulus != 0) {
                putDigits(x << 6 - 2 * modulus, modulus + 1);
                if (!urlSafe) {
                    Arrays.fill(buffer, pos, pos + 3 - modulus, PAD);
                    pos += 3 - modulus;
                }
            }
            if (currentLinePos > 0 && pos > 0) {
                endLine();
            }
            return;
        }
        for (int i = 0; i < inAvail; i++) {
            reserve(4 + lineSeparator.length);
            x = x << 8 | in[inPos + i] & 0xff;
            modulus = (modulus + 1) % 3;
            if (modulus == 0) {
                putDigits(x, 4);
            }
        }
    }

    /**
     * Writes the digits of the count lowest 6-bit groups of bits, highest first. In lines, counts them and ends a full
     * line.
     */
    private void putDigits(int bits, int count) {
        for (int shift = 6 * count - 6; shift >= 0; shift -= 6) {
            buffer[pos++] = encodeTable[bits >> shift & 0x3f];
        }
        if (lineLength > 0) {
            currentLinePos += count;
            if (currentLinePos >= lineLength) {
                endLine();
            }
        }
    }

    private void endLine() {
        System.arraycopy(lineSeparator, 0, buffer, pos, lineSeparator.length);
        pos += lineSeparator.length;
        currentLinePos = 0;
    }

    /**
     * <p>
     * Decodes all of the provided data, starting at inPos, for inAvail bytes. Should be called at least twice: once
     * with the data to decode, and once with inAvail set to "-1" to alert decoder that EOF has been reached. The "-1"
     * call is not necessary when decoding, but it doesn't hurt, either.
     * </p>
     * <p>
     * Ignores all non-base64 characters. This is how chunked (e.g. 76 character) data is handled, since CR and LF are
     * silently ignored, but has implications for other bytes, too. This method subscribes to the garbage-in,
     * garbage-out philosophy: it will not check the provided data for validity. The first '=' ends the input.
     * </p>
     *
     * @param in
     *            byte[] array of ascii data to base64 decode.
     * @param inPos
     *            Position to start reading data from.
     * @param inAvail
     *            Amount of bytes available from input for encoding.
     */
    void decode(byte[] in, int inPos, int inAvail) {
        if (eof) {
            return;
        }
        if (inAvail < 0) {
            eof = true;
        }
        for (int i = 0; i < inAvail; i++) {
            reserve(3 + lineSeparator.length);
            byte b = in[inPos + i];
            if (b == PAD) {
                eof = true;
                break;
            }
            int digit = Base64Digits.decode(b);
            if (digit >= 0) {
                x = x << 6 | digit;
                modulus = (modulus + 1) % 4;
                if (modulus == 0) {
                    putBytes(x, 3);
                }
            }
        }
        if (eof && modulus != 0) {
            // the last 2 or 3 digits hold 1 or 2 bytes. Like 1.4, this writes them to the pending buffer without
            // making one: a stream whose output was all handed out fails here (NullPointerException)
            putBytes(x << 6 * (4 - modulus), modulus - 1);
        }
    }

    /** Writes the count highest of the three bytes in the low 24 bits of bits. */
    private void putBytes(int bits, int count) {
        for (int shift = 16; shift > 16 - 8 * count; shift -= 8) {
            buffer[pos++] = (byte) (bits >> shift);
        }
    }

    /**
     * Makes room for room more bytes of output as 1.4 did: a new buffer of 8192 bytes if none is pending, else the
     * buffer doubled once.
     */
    private void reserve(int room) {
        if (buffer == null) {
            buffer = new byte[DEFAULT_BUFFER_SIZE];
            pos = 0;
            readPos = 0;
        } else if (buffer.length - pos < room) {
            buffer = Arrays.copyOf(buffer, buffer.length * 2);
        }
    }

    /**
     * Returns whether or not the <code>octet</code> is in the base 64 alphabet.
     *
     * @param octet
     *            The value to test
     * @return <code>true</code> if the value is defined in the the base 64 alphabet, <code>false</code> otherwise.
     * @since 1.4
     */
    public static boolean isBase64(byte octet) {
        return octet == PAD || Base64Digits.decode(octet) >= 0;
    }

    /**
     * Tests a given byte array to see if it contains only valid characters within the Base64 alphabet. Currently the
     * method treats whitespace as valid.
     *
     * @param arrayOctet
     *            byte array to test
     * @return <code>true</code> if all bytes are valid characters in the Base64 alphabet or if the byte array is empty;
     *         false, otherwise
     */
    public static boolean isArrayByteBase64(byte[] arrayOctet) {
        for (byte b : arrayOctet) {
            if (Base64Digits.decode(b) < 0 && PAD_OR_WHITESPACE.indexOf(b) < 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Encodes binary data using the base64 algorithm but does not chunk the output.
     *
     * @param binaryData
     *            binary data to encode
     * @return byte[] containing Base64 characters in their UTF-8 representation.
     */
    public static byte[] encodeBase64(byte[] binaryData) {
        return encodeBase64(binaryData, false, false, Integer.MAX_VALUE);
    }

    /**
     * Encodes binary data using the base64 algorithm into 76 character blocks separated by CRLF.
     *
     * @param binaryData
     *            binary data to encode
     * @return String containing Base64 characters.
     * @since 1.4
     */
    public static String encodeBase64String(byte[] binaryData) {
        return utf8(encodeBase64(binaryData, true, false, Integer.MAX_VALUE));
    }

    /**
     * Encodes binary data using a URL-safe variation of the base64 algorithm but does not chunk the output. The
     * url-safe variation emits - and _ instead of + and / characters.
     *
     * @param binaryData
     *            binary data to encode
     * @return byte[] containing Base64 characters in their UTF-8 representation.
     * @since 1.4
     */
    public static byte[] encodeBase64URLSafe(byte[] binaryData) {
        return encodeBase64(binaryData, false, true, Integer.MAX_VALUE);
    }

    /**
     * Encodes binary data using a URL-safe variation of the base64 algorithm but does not chunk the output. The
     * url-safe variation emits - and _ instead of + and / characters.
     *
     * @param binaryData
     *            binary data to encode
     * @return String containing Base64 characters
     * @since 1.4
     */
    public static String encodeBase64URLSafeString(byte[] binaryData) {
        return utf8(encodeBase64(binaryData, false, true, Integer.MAX_VALUE));
    }

    /**
     * Encodes binary data using the base64 algorithm and chunks the encoded output into 76 character blocks
     *
     * @param binaryData
     *            binary data to encode
     * @return Base64 characters chunked in 76 character blocks
     */
    public static byte[] encodeBase64Chunked(byte[] binaryData) {
        return encodeBase64(binaryData, true, false, Integer.MAX_VALUE);
    }

    /**
     * Decodes an Object using the base64 algorithm. This method is provided in order to satisfy the requirements of
     * the Decoder interface, and will throw a DecoderException if the supplied object is not of type byte[] or String.
     *
     * @param pObject
     *            Object to decode
     * @return An object (of type byte[]) containing the binary data which corresponds to the byte[] or String supplied.
     * @throws DecoderException
     *             if the parameter supplied is not of type byte[]
     */
    public Object decode(Object pObject) throws DecoderException {
        if (pObject instanceof byte[]) {
            return decode((byte[]) pObject);
        }
        if (pObject instanceof String) {
            return decode((String) pObject);
        }
        throw new DecoderException("Parameter supplied to Base64 decode is not a byte[] or a String");
    }

    /**
     * Decodes a String containing containing characters in the Base64 alphabet.
     *
     * @param pArray
     *            A String containing Base64 character data
     * @return a byte array containing binary data
     * @since 1.4
     */
    public byte[] decode(String pArray) {
        return decode(pArray == null ? null : pArray.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Decodes a byte[] containing containing characters in the Base64 alphabet.
     *
     * @param pArray
     *            A byte array containing Base64 character data
     * @return a byte array containing binary data
     */
    public byte[] decode(byte[] pArray) {
        reset();
        if (pArray == null || pArray.length == 0) {
            return pArray;
        }
        decode(pArray, 0, pArray.length);
        decode(pArray, 0, -1); // Notify decoder of EOF.
        return Arrays.copyOf(buffer, pos);
    }

    /**
     * Encodes binary data using the base64 algorithm, optionally chunking the output into 76 character blocks.
     *
     * @param binaryData
     *            Array containing binary data to encode.
     * @param isChunked
     *            if <code>true</code> this encoder will chunk the base64 output into 76 character blocks
     * @return Base64-encoded data.
     * @throws IllegalArgumentException
     *             Thrown when the input array needs an output array bigger than {@link Integer#MAX_VALUE}
     */
    public static byte[] encodeBase64(byte[] binaryData, boolean isChunked) {
        return encodeBase64(binaryData, isChunked, false, Integer.MAX_VALUE);
    }

    /**
     * Encodes binary data using the base64 algorithm, optionally chunking the output into 76 character blocks.
     *
     * @param binaryData
     *            Array containing binary data to encode.
     * @param isChunked
     *            if <code>true</code> this encoder will chunk the base64 output into 76 character blocks
     * @param urlSafe
     *            if <code>true</code> this encoder will emit - and _ instead of the usual + and / characters.
     * @return Base64-encoded data.
     * @throws IllegalArgumentException
     *             Thrown when the input array needs an output array bigger than {@link Integer#MAX_VALUE}
     * @since 1.4
     */
    public static byte[] encodeBase64(byte[] binaryData, boolean isChunked, boolean urlSafe) {
        return encodeBase64(binaryData, isChunked, urlSafe, Integer.MAX_VALUE);
    }

    /**
     * Encodes binary data using the base64 algorithm, optionally chunking the output into 76 character blocks.
     *
     * @param binaryData
     *            Array containing binary data to encode.
     * @param isChunked
     *            if <code>true</code> this encoder will chunk the base64 output into 76 character blocks
     * @param urlSafe
     *            if <code>true</code> this encoder will emit - and _ instead of the usual + and / characters.
     * @param maxResultSize
     *            The maximum result size to accept; it is compared with the length of the chunked and padded
     *            encoding, whether or not the result is chunked.
     * @return Base64-encoded data.
     * @throws IllegalArgumentException
     *             Thrown when the input array needs an output array bigger than maxResultSize
     * @since 1.4
     */
    public static byte[] encodeBase64(byte[] binaryData, boolean isChunked, boolean urlSafe, int maxResultSize) {
        if (binaryData == null || binaryData.length == 0) {
            return binaryData;
        }
        long len = encodedLength(binaryData.length, CHUNK_SIZE, CHUNK_SEPARATOR.length);
        if (len > maxResultSize) {
            throw new IllegalArgumentException("Input array too big, the output array would be bigger (" +
                len +
                ") than the specified maxium size of " +
                maxResultSize);
        }
        return new Base64(urlSafe, isChunked ? CHUNK_SIZE : 0, CHUNK_SEPARATOR).encode(binaryData);
    }

    /**
     * Decodes a Base64 String into octets
     *
     * @param base64String
     *            String containing Base64 data
     * @return Array containing decoded data.
     * @since 1.4
     */
    public static byte[] decodeBase64(String base64String) {
        return new Base64().decode(base64String);
    }

    /**
     * Decodes Base64 data into octets
     *
     * @param base64Data
     *            Byte array containing Base64 data
     * @return Array containing decoded data.
     */
    public static byte[] decodeBase64(byte[] base64Data) {
        return new Base64().decode(base64Data);
    }

    // Implementation of the Encoder Interface

    /**
     * Encodes an Object using the base64 algorithm. This method is provided in order to satisfy the requirements of
     * the Encoder interface, and will throw an EncoderException if the supplied object is not of type byte[].
     *
     * @param pObject
     *            Object to encode
     * @return An object (of type byte[]) containing the base64 encoded data which corresponds to the byte[] supplied.
     * @throws EncoderException
     *             if the parameter supplied is not of type byte[]
     */
    public Object encode(Object pObject) throws EncoderException {
        if (!(pObject instanceof byte[])) {
            throw new EncoderException("Parameter supplied to Base64 encode is not a byte[]");
        }
        return encode((byte[]) pObject);
    }

    /**
     * Encodes a byte[] containing binary data, into a String containing characters in the Base64 alphabet.
     *
     * @param pArray
     *            a byte array containing binary data
     * @return A String containing only Base64 character data
     * @since 1.4
     */
    public String encodeToString(byte[] pArray) {
        return utf8(encode(pArray));
    }

    /**
     * Encodes a byte[] containing binary data, into a byte[] containing characters in the Base64 alphabet.
     *
     * @param pArray
     *            a byte array containing binary data
     * @return A byte array containing only Base64 character data
     */
    public byte[] encode(byte[] pArray) {
        reset();
        if (pArray == null || pArray.length == 0) {
            return pArray;
        }
        byte[] buf = new byte[(int) encodedLength(pArray.length, lineLength, lineSeparator.length)];
        setInitialBuffer(buf, 0);
        encode(pArray, 0, pArray.length);
        encode(pArray, 0, -1); // Notify encoder of EOF.
        if (buffer != buf) {
            readResults(buf, 0, buf.length); // the encoder moved on to a bigger buffer
        }
        // URL-safe output has no padding, so it may be shorter (isUrlSafe() decides, as in 1.4)
        return isUrlSafe() && pos < buf.length ? Arrays.copyOf(buf, pos) : buf;
    }

    /**
     * The length of n bytes encoded with padding, in lines of lineLength (when positive) each ended by a separator of
     * sepLength bytes, the last line included.
     */
    private static long encodedLength(int n, int lineLength, int sepLength) {
        long len = (n + 2L) / 3 * 4;
        return lineLength > 0 ? len + (len + lineLength - 1) / lineLength * sepLength : len;
    }

    // Implementation of integer encoding used for crypto
    /**
     * Decodes a byte64-encoded integer according to crypto standards such as W3C's XML-Signature
     *
     * @param pArray
     *            a byte array containing base64 character data
     * @return A BigInteger
     * @since 1.4
     */
    public static BigInteger decodeInteger(byte[] pArray) {
        return new BigInteger(1, decodeBase64(pArray));
    }

    /**
     * Encodes to a byte64-encoded integer according to crypto standards such as W3C's XML-Signature: the magnitude's
     * bytes, without the sign byte that {@link BigInteger#toByteArray()} adds when the bit length is a multiple of 8.
     *
     * @param bigInt
     *            a BigInteger
     * @return A byte array containing base64 character data
     * @throws NullPointerException
     *             if null is passed in
     * @since 1.4
     */
    public static byte[] encodeInteger(BigInteger bigInt) {
        if (bigInt == null) {
            throw new NullPointerException("encodeInteger called with null parameter");
        }
        byte[] bytes = bigInt.toByteArray();
        if (bigInt.bitLength() % 8 == 0) {
            bytes = Arrays.copyOfRange(bytes, 1, bytes.length);
        }
        return encodeBase64(bytes, false, false, Integer.MAX_VALUE);
    }

    /** A string of the bytes in UTF-8, or null. */
    private static String utf8(byte[] bytes) {
        return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Resets this Base64 object to its initial newly constructed state.
     */
    private void reset() {
        buffer = null;
        pos = 0;
        readPos = 0;
        currentLinePos = 0;
        modulus = 0;
        eof = false;
    }
}
