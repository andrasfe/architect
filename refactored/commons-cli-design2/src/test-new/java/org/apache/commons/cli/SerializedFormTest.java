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

import java.io.ObjectStreamClass;
import java.io.ObjectStreamField;
import java.util.Arrays;
import java.util.TreeSet;

import org.junit.Test;

/** The fields 1.4 writes when an object is serialized: with other names, objects it saved could not be read. */
public class SerializedFormTest {
    private static void assertFields(final Class<?> type, final String... names) {
        final TreeSet<String> actual = new TreeSet<String>();
        for (final ObjectStreamField field : ObjectStreamClass.lookup(type).getFields()) {
            actual.add(field.getName());
        }
        assertEquals(new TreeSet<String>(Arrays.asList(names)), actual);
    }

    @Test
    public void options() {
        assertFields(Options.class, "longOpts", "optionGroups", "requiredOpts", "shortOpts");
    }

    @Test
    public void option() {
        assertFields(Option.class, "numberOfArgs", "optionalArg", "required", "valuesep", "argName", "description", "longOpt", "opt", "type", "values");
    }

    @Test
    public void optionGroup() {
        assertFields(OptionGroup.class, "required", "optionMap", "selected");
    }

    @Test
    public void commandLine() {
        assertFields(CommandLine.class, "args", "options");
    }
}
