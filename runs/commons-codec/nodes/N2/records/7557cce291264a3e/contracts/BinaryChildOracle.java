package org.apache.commons.codec.binary;

import architect.harness.Oracle;

/**
 * Executable mirror of N2's child contracts (contracts/Base64Digits.lean, contracts/AsciiBits.lean), for checks on
 * HotSpot. Base64Digits.encode promises only 6-bit values (0 to 63).
 */
public final class BinaryChildOracle implements Oracle {
    static final String DECODE = "org.apache.commons.codec.binary.Base64Digits.decode(I)I";
    static final String ENCODE = "org.apache.commons.codec.binary.Base64Digits.encode(IZ)I";
    static final String DIGIT = "org.apache.commons.codec.binary.AsciiBits.digit(II)I";
    static final String VALUE = "org.apache.commons.codec.binary.AsciiBits.value(II)I";

    @Override
    public Object object(String name) {
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.equals(ENCODE)) {
            int v = (Integer) a[0];
            return v >= 0 && v <= 63;
        }
        return entry.equals(DECODE) || entry.equals(DIGIT) || entry.equals(VALUE);
    }

    static int decode(int b) {
        if (b >= 65 && b <= 90) return b - 65;
        if (b >= 97 && b <= 122) return b - 97 + 26;
        if (b >= 48 && b <= 57) return b - 48 + 52;
        if (b == 43 || b == 45) return 62;
        if (b == 47 || b == 95) return 63;
        return -1;
    }

    static int encode(int v, boolean urlSafe) {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789" + (urlSafe ? "-_" : "+/");
        return alphabet.charAt(v);
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!admits(entry, a)) return PRE;
        if (thrown != null) return "threw " + thrown.getClass().getName();
        int want;
        if (entry.equals(DECODE)) {
            want = decode((Integer) a[0]);
        } else if (entry.equals(ENCODE)) {
            want = encode((Integer) a[0], (Boolean) a[1]);
        } else {
            int x = (Integer) a[0];
            int m = (Integer) a[1];
            want = entry.equals(DIGIT) ? ((x & m) == 0 ? '0' : '1') : (x == '1' ? m : 0);
        }
        return result.equals(want) ? null : "expected " + want;
    }
}
