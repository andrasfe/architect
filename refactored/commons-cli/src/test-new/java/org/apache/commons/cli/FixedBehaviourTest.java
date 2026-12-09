package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

/**
 * Behaviour that differs from 1.4 on purpose, where the 1.4 behaviour was a defect the root
 * statements leave open (README.md, "Behaviour"). These tests fail on 1.4.
 */
public class FixedBehaviourTest {
    @Test
    @SuppressWarnings("deprecation")
    public void aPosixParserKeepsNoStateBetweenParses() throws ParseException {
        // 1.4 keeps the last option of the previous parse, and so bursts "-ab" here
        final Options o = new Options().addOption("f", true, "").addOption("a", false, "").addOption("b", false, "");
        final PosixParser p = new PosixParser();
        p.parse(o, new String[] {"-f", "v"});
        assertEquals(java.util.Arrays.asList("foo", "-ab"), p.parse(o, new String[] {"foo", "-ab"}, true).getArgList());
    }

    @Test
    public void aTokenWithAnEmptyNameIsUnrecognized() throws ParseException {
        // 1.4 throws StringIndexOutOfBoundsException
        try {
            new DefaultParser().parse(new Options().addOption("a", false, ""), new String[] {"-=x"});
            fail();
        } catch (final UnrecognizedOptionException e) {
            assertEquals("-=x", e.getOption());
        }
    }
}
