package org.apache.commons.codec.binary;

/** One bit of a byte as an ASCII '0' or '1', and back: the digits of BinaryCodec's strings. */
final class AsciiBits {
    private AsciiBits() {
    }

    /** '1' if any bit of b under mask is set, else '0'. */
    static int digit(int b, int mask) {
        return (b & mask) == 0 ? '0' : '1';
    }

    /** mask if c is the digit '1', else 0: the bits an ASCII digit sets. */
    static int value(int c, int mask) {
        return c == '1' ? mask : 0;
    }
}
