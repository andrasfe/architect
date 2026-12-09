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
