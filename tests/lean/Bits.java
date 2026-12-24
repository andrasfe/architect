package ex;

public final class Bits {
    private Bits() {}

    /** The value of a base64 digit (RFC 2045 alphabet), or -1. */
    public static int decodeDigit(int b) {
        if (b >= 'A' && b <= 'Z') return b - 'A';
        if (b >= 'a' && b <= 'z') return b - 'a' + 26;
        if (b >= '0' && b <= '9') return b - '0' + 52;
        if (b == '+' || b == '-') return 62;
        if (b == '/' || b == '_') return 63;
        return -1;
    }

    public static int hexDigit(int nibble) {
        return nibble < 10 ? '0' + nibble : 'a' + nibble - 10;
    }
}
