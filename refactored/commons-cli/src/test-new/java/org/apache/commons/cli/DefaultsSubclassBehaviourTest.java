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

import java.util.Properties;

import org.junit.Test;

/**
 * A default given as a property reaches an option whose subclass reports an empty array of
 * values, in every parser (true of 1.4 as well).
 */
@SuppressWarnings("deprecation") // the legacy parsers are part of the API under test
public class DefaultsSubclassBehaviourTest {
    /** An option that never reports a value of its own. */
    private static final class Blank extends Option {
        private static final long serialVersionUID = 1L;

        Blank() {
            super("x", true, "");
        }

        @Override
        public String[] getValues() {
            return new String[0];
        }
    }

    private static Options options() {
        return new Options().addOption(new Blank());
    }

    private static Properties props() {
        final Properties props = new Properties();
        props.setProperty("x", "fromDefault");
        return props;
    }

    private static CommandLine parse(final DefaultParser parser) throws ParseException {
        return parser.parse(options(), new String[0], props());
    }

    private static CommandLine parse(final Parser parser) throws ParseException {
        return parser.parse(options(), new String[0], props());
    }

    @Test
    public void defaultParserGivesTheValue() throws ParseException {
        assertEquals("fromDefault", parse(new DefaultParser()).getOptionValue("x"));
    }

    @Test
    public void basicParserGivesTheValue() throws ParseException {
        assertEquals("fromDefault", parse(new BasicParser()).getOptionValue("x"));
    }

    @Test
    public void gnuParserGivesTheValue() throws ParseException {
        assertEquals("fromDefault", parse(new GnuParser()).getOptionValue("x"));
    }

    @Test
    public void posixParserGivesTheValue() throws ParseException {
        assertEquals("fromDefault", parse(new PosixParser()).getOptionValue("x"));
    }
}
