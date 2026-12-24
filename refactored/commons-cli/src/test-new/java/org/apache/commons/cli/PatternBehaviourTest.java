/**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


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
        // codes before the first name describe the first option
        final Options leading = PatternOptionBuilder.parsePattern("!%ab");
        assertTrue(leading.getOption("a").isRequired());
        assertEquals(Number.class, leading.getOption("a").getType());
        assertFalse(leading.getOption("b").isRequired());
    }
}
