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

/** Settings of the deprecated OptionBuilder that 1.4's own suite does not use, and that each option clears them. */
@SuppressWarnings("deprecation")
public class OptionBuilderSettingsTest {
    @Test
    public void requiredCanBeSwitchedOffAgain() {
        OptionBuilder.isRequired(true);
        assertTrue(OptionBuilder.create('a').isRequired());
        OptionBuilder.isRequired(true);
        OptionBuilder.isRequired(false);
        assertFalse(OptionBuilder.create('a').isRequired());
    }

    @Test
    public void theTypeMayBeGivenAsAnObject() {
        final Object type = Integer.class;
        OptionBuilder.withType(type);
        assertEquals(Integer.class, OptionBuilder.create('a').getType());
        OptionBuilder.withType((Object) null);
        assertNull(OptionBuilder.create('a').getType());
    }

    @Test(expected = ClassCastException.class)
    public void aTypeThatIsNoClassIsRefused() {
        OptionBuilder.withType("text");
    }

    @Test
    public void settingsEndWithTheOptionEvenWhenItsNameIsRefused() {
        OptionBuilder.withDescription("d");
        try {
            OptionBuilder.create("not a name");
        } catch (final IllegalArgumentException e) {
            assertNull(OptionBuilder.create('a').getDescription());
            return;
        }
        throw new AssertionError("the name was accepted");
    }
}
