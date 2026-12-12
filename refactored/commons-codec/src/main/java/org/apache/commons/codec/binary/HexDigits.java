package org.apache.commons.codec.binary;

/** ASCII hex digits: their values and the lower-case digit of a nibble. */
final class HexDigits {
    private HexDigits() {
    }

    /** The value of an ASCII hex digit; -1 for another ASCII character; -2 outside ASCII. */
    static int value(int c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'a' && c <= 'f') {
            return c - 'a' + 10;
        }
        if (c >= 'A' && c <= 'F') {
            return c - 'A' + 10;
        }
        if (c >= 0 && c < 128) {
            return -1;
        }
        return -2;
    }

    /** The lower-case hex digit of a nibble (0 to 15). */
    static int lower(int nibble) {
        return nibble < 10 ? '0' + nibble : 'a' + nibble - 10;
    }
}
