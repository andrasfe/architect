package org.apache.commons.codec.digest;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import junit.framework.TestCase;

/** Written calls (architect §17.21): DigestUtils overloads the original's tests never call. */
public class DigestUtilsWrittenTest extends TestCase {
    private static final String[] TEXT = {"", "a", "abc", "message digest", "abcdefghijklmnopqrstuvwxyz",
        "The quick brown fox jumps over the lazy dog", "0", "12345678901234567890",
        "x y z", "  spaces  ", "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789", "\u00e9t\u00e9"};

    private static byte[] bytes(String s) {
        try {
            return s.getBytes("UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    public void testStrings() {
        for (int i = 0; i < TEXT.length; i++) {
            DigestUtils.md5(TEXT[i]);
            DigestUtils.sha(TEXT[i]);
            DigestUtils.sha256(TEXT[i]);
            DigestUtils.sha384(TEXT[i]);
            DigestUtils.sha512(TEXT[i]);
        }
    }

    public void testBytes() {
        for (int i = 0; i < TEXT.length; i++) {
            DigestUtils.sha(bytes(TEXT[i]));
            DigestUtils.sha256(bytes(TEXT[i]));
            DigestUtils.sha384(bytes(TEXT[i]));
            DigestUtils.sha512(bytes(TEXT[i]));
        }
    }

    public void testMd5Streams() throws IOException {
        for (int i = 0; i < TEXT.length; i++) {
            DigestUtils.md5(new ByteArrayInputStream(bytes(TEXT[i])));
            DigestUtils.md5Hex(new ByteArrayInputStream(bytes(TEXT[i])));
        }
    }

    public void testShaStreams() throws IOException {
        for (int i = 0; i < TEXT.length; i++) {
            DigestUtils.sha(new ByteArrayInputStream(bytes(TEXT[i])));
            DigestUtils.shaHex(new ByteArrayInputStream(bytes(TEXT[i])));
        }
    }

    public void testSha256Streams() throws IOException {
        for (int i = 0; i < TEXT.length; i++) {
            DigestUtils.sha256(new ByteArrayInputStream(bytes(TEXT[i])));
            DigestUtils.sha256Hex(new ByteArrayInputStream(bytes(TEXT[i])));
        }
    }

    public void testSha384Streams() throws IOException {
        for (int i = 0; i < TEXT.length; i++) {
            DigestUtils.sha384(new ByteArrayInputStream(bytes(TEXT[i])));
            DigestUtils.sha384Hex(new ByteArrayInputStream(bytes(TEXT[i])));
        }
    }

    public void testSha512Streams() throws IOException {
        for (int i = 0; i < TEXT.length; i++) {
            DigestUtils.sha512(new ByteArrayInputStream(bytes(TEXT[i])));
            DigestUtils.sha512Hex(new ByteArrayInputStream(bytes(TEXT[i])));
        }
    }
}
