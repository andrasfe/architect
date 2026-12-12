package org.apache.commons.codec.language;

import junit.framework.TestCase;

/** Written calls (architect §17.21): DoubleMetaphone members the original's tests never call. */
public class DoubleMetaphoneWrittenTest extends TestCase {
    private static final String[] WORDS = {"", "A", "Smith", "Schmidt", "Thompson", "caesar", "chianti", "Xavier"};

    public void testResult() {
        DoubleMetaphone dm = new DoubleMetaphone();
        int[] lengths = {0, 1, 2, 4, 6};
        for (int i = 0; i < lengths.length; i++) {
            DoubleMetaphone.DoubleMetaphoneResult r = dm.new DoubleMetaphoneResult(lengths[i]);
            r.isComplete();
            r.append('K');
            r.isComplete();
            r.append('S', 'X');
            r.append("TH");
            r.append("P", "F");
            r.appendPrimary('A');
            r.appendPrimary("MN");
            r.appendAlternate('O');
            r.appendAlternate("RST");
            r.getPrimary();
            r.getAlternate();
            r.isComplete();
        }
    }

    public void testCharAtAndContains() {
        DoubleMetaphone dm = new DoubleMetaphone();
        for (int i = 0; i < WORDS.length; i++) {
            for (int j = -1; j <= WORDS[i].length(); j++) {
                dm.charAt(WORDS[i], j);
            }
            DoubleMetaphone.contains(WORDS[i], 0, 2, new String[] {"SC", "SM", "TH"});
            DoubleMetaphone.contains(WORDS[i], 1, 3, new String[] {"hia", "mit", "ave"});
            DoubleMetaphone.contains(WORDS[i], 3, 5, new String[] {"x"});
        }
    }

    public void testMetaphoneMaxCodeLen() {
        Metaphone m = new Metaphone();
        m.getMaxCodeLen();
        for (int n = 0; n < 8; n++) {
            m.setMaxCodeLen(n);
            m.getMaxCodeLen();
        }
    }
}
