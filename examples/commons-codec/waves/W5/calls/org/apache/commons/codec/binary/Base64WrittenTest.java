package org.apache.commons.codec.binary;

import java.math.BigInteger;
import junit.framework.TestCase;

/** Written calls (architect §17.21): Base64 members the original's tests never call. */
public class Base64WrittenTest extends TestCase {
    private static final byte[][] DATA = {
        {}, {0}, {1}, {(byte) 0xff}, {0, 0, 1}, {(byte) 0x80, 0, 0, 0}, {1, 2, 3, 4, 5, 6, 7, 8, 9, 10},
        "hello world, this is a longer line that needs more than seventy-six characters once encoded".getBytes(),
        {(byte) 0xfb, (byte) 0xff, (byte) 0xbf}, {127, -128, 64, -64, 32, -32}
    };

    public void testDecodeInteger() {
        for (int i = 0; i < DATA.length; i++) {
            BigInteger b = Base64.decodeInteger(Base64.encodeBase64(DATA[i]));
            assertNotNull(b);
            Base64.decodeInteger(DATA[i]);
        }
        Base64.decodeInteger("AQAB".getBytes());
        Base64.decodeInteger("////".getBytes());
    }

    public void testEncodeBase64ChunkedUrlSafe() {
        for (int i = 0; i < DATA.length; i++) {
            Base64.encodeBase64(DATA[i], false, false);
            Base64.encodeBase64(DATA[i], false, true);
            Base64.encodeBase64(DATA[i], true, false);
            Base64.encodeBase64(DATA[i], true, true);
        }
    }

    public void testIsBase64() {
        for (int b = -128; b < 128; b++) {
            Base64.isBase64((byte) b);
        }
    }
}
