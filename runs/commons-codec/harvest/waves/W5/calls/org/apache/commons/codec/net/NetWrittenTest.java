package org.apache.commons.codec.net;

import junit.framework.TestCase;
import org.apache.commons.codec.DecoderException;

/** Written calls (architect §17.21): net members the original's tests never call. */
public class NetWrittenTest extends TestCase {
    private static final String[] CHARSETS = {"UTF-8", "ISO-8859-1", "US-ASCII", "UTF-16", "UTF-16BE", "UTF-16LE"};

    public void testCharsetsAndEncodings() {
        new BCodec().getDefaultCharset();
        new BCodec().getEncoding();
        new QCodec().getDefaultCharset();
        new QCodec().getEncoding();
        new QuotedPrintableCodec().getDefaultCharset();
        for (int i = 0; i < CHARSETS.length; i++) {
            new BCodec(CHARSETS[i]).getDefaultCharset();
            new BCodec(CHARSETS[i]).getEncoding();
            new QCodec(CHARSETS[i]).getEncoding();
            new QCodec(CHARSETS[i]).getDefaultCharset();
            new QuotedPrintableCodec(CHARSETS[i]).getDefaultCharset();
        }
    }

    public void testQuotedPrintableDecodeBytes() throws DecoderException {
        String[] in = {"", "abc", "=3D", "a=20b", "=C3=A9t=C3=A9", "plain text = x", "=0D=0A"};
        QuotedPrintableCodec qp = new QuotedPrintableCodec();
        for (int i = 0; i < in.length; i++) {
            try {
                qp.decode(in[i].getBytes("US-ASCII"));
            } catch (java.io.UnsupportedEncodingException e) {
                throw new IllegalStateException(e);
            } catch (DecoderException e) {
                // the original's outcome is recorded either way
            }
        }
    }
}
