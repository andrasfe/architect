package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The codes of PatternOptionBuilder's patterns. */
public class PatternsTest {
    @Test
    public void everyCodeStandsForItsType() {
        assertEquals(PatternOptionBuilder.OBJECT_VALUE, Patterns.valueClass('@'));
        assertEquals(PatternOptionBuilder.STRING_VALUE, Patterns.valueClass(':'));
        assertEquals(PatternOptionBuilder.NUMBER_VALUE, Patterns.valueClass('%'));
        assertEquals(PatternOptionBuilder.CLASS_VALUE, Patterns.valueClass('+'));
        assertEquals(PatternOptionBuilder.DATE_VALUE, Patterns.valueClass('#'));
        assertEquals(PatternOptionBuilder.EXISTING_FILE_VALUE, Patterns.valueClass('<'));
        assertEquals(PatternOptionBuilder.FILE_VALUE, Patterns.valueClass('>'));
        assertEquals(PatternOptionBuilder.FILES_VALUE, Patterns.valueClass('*'));
        assertEquals(PatternOptionBuilder.URL_VALUE, Patterns.valueClass('/'));
        assertNull(Patterns.valueClass('!'));
        assertNull(Patterns.valueClass('a'));
    }

    @Test
    public void theRequiredMarkIsACodeWithoutAType() {
        assertTrue(Patterns.isCode('!'));
        assertTrue(Patterns.isCode('@'));
        assertTrue(Patterns.isCode('/'));
        assertFalse(Patterns.isCode('a'));
        assertFalse(Patterns.isCode(' '));
    }

    @Test
    public void thePublicMethodsAgree() {
        assertEquals(PatternOptionBuilder.URL_VALUE, PatternOptionBuilder.getValueClass('/'));
        assertNull(PatternOptionBuilder.getValueClass('x'));
        assertTrue(PatternOptionBuilder.isValueCode('!'));
        assertTrue(PatternOptionBuilder.isValueCode('%'));
        assertFalse(PatternOptionBuilder.isValueCode('x'));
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
