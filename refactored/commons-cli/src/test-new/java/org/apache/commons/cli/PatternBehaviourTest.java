package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The codes of PatternOptionBuilder's patterns (true of 1.4 as well). */
public class PatternBehaviourTest {
    @Test
    public void everyCodeStandsForItsType() {
        assertEquals(PatternOptionBuilder.OBJECT_VALUE, PatternOptionBuilder.getValueClass('@'));
        assertEquals(PatternOptionBuilder.STRING_VALUE, PatternOptionBuilder.getValueClass(':'));
        assertEquals(PatternOptionBuilder.NUMBER_VALUE, PatternOptionBuilder.getValueClass('%'));
        assertEquals(PatternOptionBuilder.CLASS_VALUE, PatternOptionBuilder.getValueClass('+'));
        assertEquals(PatternOptionBuilder.DATE_VALUE, PatternOptionBuilder.getValueClass('#'));
        assertEquals(PatternOptionBuilder.EXISTING_FILE_VALUE, PatternOptionBuilder.getValueClass('<'));
        assertEquals(PatternOptionBuilder.FILE_VALUE, PatternOptionBuilder.getValueClass('>'));
        assertEquals(PatternOptionBuilder.FILES_VALUE, PatternOptionBuilder.getValueClass('*'));
        assertEquals(PatternOptionBuilder.URL_VALUE, PatternOptionBuilder.getValueClass('/'));
        assertNull(PatternOptionBuilder.getValueClass('!'));
        assertNull(PatternOptionBuilder.getValueClass('a'));
    }

    @Test
    public void theRequiredMarkIsACodeWithoutAType() {
        assertTrue(PatternOptionBuilder.isValueCode('!'));
        assertTrue(PatternOptionBuilder.isValueCode('@'));
        assertTrue(PatternOptionBuilder.isValueCode('/'));
        assertFalse(PatternOptionBuilder.isValueCode('a'));
        assertFalse(PatternOptionBuilder.isValueCode(' '));
    }

    @Test
    public void parsePatternReadsNamesTypesAndRequiredMarks() {
        final Options o = PatternOptionBuilder.parsePattern("a:!b%cd@");
        assertEquals(4, o.getOptions().size());
        assertTrue(o.getOption("a").hasArg());
        assertEquals(String.class, o.getOption("a").getType());
        assertTrue(o.getOption("a").isRequired());
        assertEquals(Number.class, o.getOption("b").getType());
        assertFalse(o.getOption("b").isRequired());
        assertFalse(o.getOption("c").hasArg());
        assertNull(o.getOption("c").getType());
        assertEquals(Object.class, o.getOption("d").getType());
        assertEquals(0, PatternOptionBuilder.parsePattern("").getOptions().size());
    }
}
