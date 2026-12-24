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

package org.apache.commons.codec.digest;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.binary.StringUtils;

/**
 * Operations to simplify common {@link java.security.MessageDigest} tasks. This class is thread safe.
 *
 * <p>Every operation is one of three digests of its input under a named algorithm (bytes as given, a stream read
 * to its end, a string's UTF-8 bytes), optionally written as lower-case hex. The algorithm-specific methods only
 * name the algorithm.</p>
 */
public class DigestUtils {

    private static final int STREAM_BUFFER_LENGTH = 1024;
    private static final String MD5 = "MD5";
    private static final String SHA = "SHA";
    private static final String SHA256 = "SHA-256";
    private static final String SHA384 = "SHA-384";
    private static final String SHA512 = "SHA-512";

    /**
     * Returns a <code>MessageDigest</code> for the given <code>algorithm</code>.
     *
     * @param algorithm the name of the algorithm requested
     * @return a new digest
     * @throws RuntimeException (with the provider's message) when the algorithm is not available
     */
    static MessageDigest getDigest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /** The digest of <code>data</code> under <code>algorithm</code>. */
    private static byte[] digest(String algorithm, byte[] data) {
        return getDigest(algorithm).digest(data);
    }

    /** The digest of the UTF-8 bytes of <code>data</code> under <code>algorithm</code>. */
    private static byte[] digest(String algorithm, String data) {
        return digest(algorithm, StringUtils.getBytesUtf8(data));
    }

    /**
     * The digest under <code>algorithm</code> of everything <code>data</code> yields until it reports its end.
     *
     * @throws IOException on error reading from the stream
     */
    private static byte[] digest(String algorithm, InputStream data) throws IOException {
        MessageDigest digest = getDigest(algorithm);
        byte[] buffer = new byte[STREAM_BUFFER_LENGTH];
        int read;
        while ((read = data.read(buffer, 0, STREAM_BUFFER_LENGTH)) > -1) {
            digest.update(buffer, 0, read);
        }
        return digest.digest();
    }

    /** Calculates the MD5 digest of <code>data</code>. */
    public static byte[] md5(byte[] data) {
        return digest(MD5, data);
    }

    /** Calculates the MD5 digest of what <code>data</code> yields. @throws IOException on error reading from the stream */
    public static byte[] md5(InputStream data) throws IOException {
        return digest(MD5, data);
    }

    /** Calculates the MD5 digest of the UTF-8 bytes of <code>data</code>. */
    public static byte[] md5(String data) {
        return digest(MD5, data);
    }

    /** Calculates the MD5 digest of <code>data</code> as lower-case hex. */
    public static String md5Hex(byte[] data) {
        return Hex.encodeHexString(digest(MD5, data));
    }

    /** Calculates the MD5 digest of what <code>data</code> yields as lower-case hex. @throws IOException on error reading from the stream */
    public static String md5Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(digest(MD5, data));
    }

    /** Calculates the MD5 digest of the UTF-8 bytes of <code>data</code> as lower-case hex. */
    public static String md5Hex(String data) {
        return Hex.encodeHexString(digest(MD5, data));
    }

    /** Calculates the SHA digest of <code>data</code>. */
    public static byte[] sha(byte[] data) {
        return digest(SHA, data);
    }

    /** Calculates the SHA digest of what <code>data</code> yields. @throws IOException on error reading from the stream */
    public static byte[] sha(InputStream data) throws IOException {
        return digest(SHA, data);
    }

    /** Calculates the SHA digest of the UTF-8 bytes of <code>data</code>. */
    public static byte[] sha(String data) {
        return digest(SHA, data);
    }

    /** Calculates the SHA digest of <code>data</code> as lower-case hex. */
    public static String shaHex(byte[] data) {
        return Hex.encodeHexString(digest(SHA, data));
    }

    /** Calculates the SHA digest of what <code>data</code> yields as lower-case hex. @throws IOException on error reading from the stream */
    public static String shaHex(InputStream data) throws IOException {
        return Hex.encodeHexString(digest(SHA, data));
    }

    /** Calculates the SHA digest of the UTF-8 bytes of <code>data</code> as lower-case hex. */
    public static String shaHex(String data) {
        return Hex.encodeHexString(digest(SHA, data));
    }

    /** Calculates the SHA-256 digest of <code>data</code>. */
    public static byte[] sha256(byte[] data) {
        return digest(SHA256, data);
    }

    /** Calculates the SHA-256 digest of what <code>data</code> yields. @throws IOException on error reading from the stream */
    public static byte[] sha256(InputStream data) throws IOException {
        return digest(SHA256, data);
    }

    /** Calculates the SHA-256 digest of the UTF-8 bytes of <code>data</code>. */
    public static byte[] sha256(String data) {
        return digest(SHA256, data);
    }

    /** Calculates the SHA-256 digest of <code>data</code> as lower-case hex. */
    public static String sha256Hex(byte[] data) {
        return Hex.encodeHexString(digest(SHA256, data));
    }

    /** Calculates the SHA-256 digest of what <code>data</code> yields as lower-case hex. @throws IOException on error reading from the stream */
    public static String sha256Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(digest(SHA256, data));
    }

    /** Calculates the SHA-256 digest of the UTF-8 bytes of <code>data</code> as lower-case hex. */
    public static String sha256Hex(String data) {
        return Hex.encodeHexString(digest(SHA256, data));
    }

    /** Calculates the SHA-384 digest of <code>data</code>. */
    public static byte[] sha384(byte[] data) {
        return digest(SHA384, data);
    }

    /** Calculates the SHA-384 digest of what <code>data</code> yields. @throws IOException on error reading from the stream */
    public static byte[] sha384(InputStream data) throws IOException {
        return digest(SHA384, data);
    }

    /** Calculates the SHA-384 digest of the UTF-8 bytes of <code>data</code>. */
    public static byte[] sha384(String data) {
        return digest(SHA384, data);
    }

    /** Calculates the SHA-384 digest of <code>data</code> as lower-case hex. */
    public static String sha384Hex(byte[] data) {
        return Hex.encodeHexString(digest(SHA384, data));
    }

    /** Calculates the SHA-384 digest of what <code>data</code> yields as lower-case hex. @throws IOException on error reading from the stream */
    public static String sha384Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(digest(SHA384, data));
    }

    /** Calculates the SHA-384 digest of the UTF-8 bytes of <code>data</code> as lower-case hex. */
    public static String sha384Hex(String data) {
        return Hex.encodeHexString(digest(SHA384, data));
    }

    /** Calculates the SHA-512 digest of <code>data</code>. */
    public static byte[] sha512(byte[] data) {
        return digest(SHA512, data);
    }

    /** Calculates the SHA-512 digest of what <code>data</code> yields. @throws IOException on error reading from the stream */
    public static byte[] sha512(InputStream data) throws IOException {
        return digest(SHA512, data);
    }

    /** Calculates the SHA-512 digest of the UTF-8 bytes of <code>data</code>. */
    public static byte[] sha512(String data) {
        return digest(SHA512, data);
    }

    /** Calculates the SHA-512 digest of <code>data</code> as lower-case hex. */
    public static String sha512Hex(byte[] data) {
        return Hex.encodeHexString(digest(SHA512, data));
    }

    /** Calculates the SHA-512 digest of what <code>data</code> yields as lower-case hex. @throws IOException on error reading from the stream */
    public static String sha512Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(digest(SHA512, data));
    }

    /** Calculates the SHA-512 digest of the UTF-8 bytes of <code>data</code> as lower-case hex. */
    public static String sha512Hex(String data) {
        return Hex.encodeHexString(digest(SHA512, data));
    }
}
