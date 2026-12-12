package org.apache.commons.codec.binary;

import architect.harness.Oracle;

/** Executable mirror of contracts/HexDigits.lean (N1), for checks on HotSpot. */
public final class HexChildOracle implements Oracle {
    static final String VALUE = "org.apache.commons.codec.binary.HexDigits.value(I)I";
    static final String LOWER = "org.apache.commons.codec.binary.HexDigits.lower(I)I";

    static int value(int c) {
        if (c >= 0 && c < 128) {
            return "0123456789abcdef".indexOf(Character.toLowerCase((char) c));
        }
        return -2;
    }

    @Override
    public Object object(String name) {
        return null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.equals(VALUE)) return true;
        if (entry.equals(LOWER)) {
            int n = (Integer) a[0];
            return n >= 0 && n <= 15;
        }
        return false;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (!admits(entry, a)) return PRE;
        if (thrown != null) return "threw " + thrown.getClass().getName();
        int x = (Integer) a[0];
        int want = entry.equals(VALUE) ? value(x) : "0123456789abcdef".charAt(x);
        return result.equals(want) ? null : "expected " + want;
    }
}
