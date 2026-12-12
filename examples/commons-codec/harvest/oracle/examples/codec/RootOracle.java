package examples.codec;

import architect.harness.Oracle;

/**
 * The executable mirror of the harvest's root statement R1 (statements/R1.lean): Hex.encodeHex
 * and Hex.decodeHex, checked against an independent implementation. Everything the statement
 * pins is checked here; the rest (which exception a non-ASCII digit gives) is compared with the
 * original by the harness.
 */
public final class RootOracle implements Oracle {
    static final String ENC = "org.apache.commons.codec.binary.Hex.encodeHex([B)[C";
    static final String DEC = "org.apache.commons.codec.binary.Hex.decodeHex([C)[B";

    static int value(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'a' && c <= 'f') return c - 'a' + 10;
        if (c >= 'A' && c <= 'F') return c - 'A' + 10;
        return -1;
    }

    @Override
    public String check(String entry, Object[] args, Object result, Throwable thrown) {
        if (args[0] == null) return null;      // not stated: compared with the original
        if (entry.equals(ENC)) {
            byte[] in = (byte[]) args[0];
            if (thrown != null) return "threw " + thrown;
            char[] out = (char[]) result;
            if (out.length != 2 * in.length) return "length " + out.length + " for " + in.length + " bytes";
            for (int i = 0; i < in.length; i++) {
                int u = in[i] & 0xff;
                if (out[2 * i] != "0123456789abcdef".charAt(u >>> 4) || out[2 * i + 1] != "0123456789abcdef".charAt(u & 15)) {
                    return "byte " + i + " (" + u + ") as " + out[2 * i] + out[2 * i + 1];
                }
            }
            return null;
        }
        if (entry.equals(DEC)) {
            char[] in = (char[]) args[0];
            boolean asciiBad = false, allHex = true;
            for (char c : in) {
                if (value(c) < 0) {
                    allHex = false;
                    if (c < 128) asciiBad = true;
                }
            }
            if (in.length % 2 == 1 || asciiBad) {
                return thrown instanceof org.apache.commons.codec.DecoderException ? null
                        : "expected DecoderException, got " + what(result, thrown);
            }
            if (!allHex) return null;       // a non-ASCII character: compared with the original
            if (thrown != null) return "threw " + thrown;
            byte[] out = (byte[]) result;
            if (out.length != in.length / 2) return "length " + out.length + " for " + in.length + " digits";
            for (int i = 0; i < out.length; i++) {
                if (out[i] != (byte) (16 * value(in[2 * i]) + value(in[2 * i + 1]))) return "byte " + i + " is " + out[i];
            }
            return null;
        }
        return "unknown entry " + entry;
    }

    static String what(Object result, Throwable thrown) {
        return thrown != null ? thrown.toString() : "a return";
    }
}
