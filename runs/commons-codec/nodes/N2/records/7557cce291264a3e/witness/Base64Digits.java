package org.apache.commons.codec.binary;

/**
 * The digits of base64: the value of a digit of either alphabet (RFC 2045's '+' '/' and the URL-safe
 * '-' '_' of RFC 4648 section 5), and the digit of a 6-bit value in one of them.
 */
final class Base64Digits {
    private Base64Digits() {
    }

    /** The value (0 to 63) of the base64 digit b, of either alphabet, or -1 if b is no digit. */
    static int decode(int b) {
        if (b >= 'A' && b <= 'Z') return b - 'A';
        if (b >= 'a' && b <= 'z') return b - 'a' + 26;
        if (b >= '0' && b <= '9') return b - '0' + 52;
        if (b == '+' || b == '-') return 62;
        if (b == '/' || b == '_') return 63;
        return -1;
    }

    /** The digit of the 6-bit value v (0 to 63): A-Z, a-z, 0-9, then '+' '/' or, URL-safe, '-' '_'. */
    static int encode(int v, boolean urlSafe) {
        if (v < 26) return v + 'A';
        if (v < 52) return v + ('a' - 26);
        if (v < 62) return v + ('0' - 52);
        if (v == 62) return urlSafe ? '-' : '+';
        return urlSafe ? '_' : '/';
    }
}
