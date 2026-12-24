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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.Test;

/** Reading a command line's options and typed values (true of 1.4 as well). */
@SuppressWarnings("deprecation")
public class CommandLineBehaviourTest {
    private CommandLine parse(final String... args) throws ParseException {
        final Options o = new Options()
                .addOption(Option.builder("n").hasArg().type(Number.class).build())
                .addOption(Option.builder("s").hasArg().build())
                .addOption(Option.builder("u").hasArg().type(java.net.URL.class).build())
                .addOption(Option.builder("i").hasArg().type(Integer.class).build())
                .addOption(Option.builder("e").type(Number.class).build());
        return new DefaultParser().parse(o, args);
    }

    @Test
    public void typedValues() throws ParseException {
        assertEquals(Long.valueOf(5), parse("-n", "5").getParsedOptionValue("n"));
        assertEquals("x", parse("-s", "x").getParsedOptionValue("s"));
        assertNull(parse("-s", "x").getParsedOptionValue("n"));
        assertNull(parse("-e").getParsedOptionValue("e"));
        assertNull(parse("-i", "5").getParsedOptionValue("i"));
        assertNull(parse().getParsedOptionValue("zz"));
        assertEquals("d", parse().getOptionValue('n', "d"));
        assertEquals("d", parse().getOptionValue("n", "d"));
        assertEquals("5", parse("-n", "5").getOptionValue("n", "d"));
    }

    @Test
    public void createValueOfObjectsAndFiles() throws ParseException {
        assertEquals(java.util.ArrayList.class,
                TypeHandler.createValue("java.util.ArrayList", PatternOptionBuilder.OBJECT_VALUE).getClass());
        try {
            TypeHandler.createValue("a", PatternOptionBuilder.FILES_VALUE);
            fail();
        } catch (final UnsupportedOperationException e) {
            assertEquals("Not yet implemented", e.getMessage());
        }
    }

    @Test
    public void quotesAreStrippedOnlyWhenTheyEncloseTheWholeValue() throws ParseException {
        final Options o = new Options().addOption("s", true, "");
        assertEquals("\"x", new DefaultParser().parse(o, new String[] {"-s", "\"x"}).getOptionValue("s"));
        assertEquals("x\"", new DefaultParser().parse(o, new String[] {"-s", "x\""}).getOptionValue("s"));
        assertEquals("\"", new DefaultParser().parse(o, new String[] {"-s", "\""}).getOptionValue("s"));
        assertEquals("x", new DefaultParser().parse(o, new String[] {"-s", "\"x\""}).getOptionValue("s"));
    }

    @Test
    public void createValueOfAnUnknownTypeIsNull() throws ParseException {
        assertNull(TypeHandler.createValue("5", Integer.class));
        assertEquals("5", TypeHandler.createValue("5", (Object) String.class));
    }

    @Test
    public void getOptionObjectReportsAFailedConversionOnStandardError() throws ParseException {
        final PrintStream old = System.err;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        System.setErr(new PrintStream(bytes));
        try {
            assertNull(parse("-u", "nope").getOptionObject('u'));
        } finally {
            System.setErr(old);
        }
        assertTrue(bytes.toString().startsWith("Exception found converting u to desired type: Unable to parse the URL: nope"));
    }
}
