/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.csv;

/**
 * The characters and stream marks this package gives a name to.
 */
final class Constants {

    /** The escape character of the formats that escape. */
    static final char BACKSLASH = '\\';

    /** Backspace. */
    static final char BACKSPACE = '\b';

    /** The usual delimiter. */
    static final char COMMA = ',';

    /** The usual start of a comment, which takes the rest of the line. */
    static final char COMMENT = '#';

    /** Carriage return. */
    static final char CR = '\r';

    /** The line break of RFC 4180. */
    static final String CRLF = "\r\n";

    /** The usual quote character. */
    static final char DOUBLE_QUOTE = '"';

    /** The empty string. */
    static final String EMPTY = "";

    /** What a reader returns at the end of the stream. */
    static final int END_OF_STREAM = -1;

    /** Form feed. */
    static final char FF = '\f';

    /** Line feed. */
    static final char LF = '\n';

    /** The line separator of Unicode. */
    static final String LINE_SEPARATOR = "\u2028";

    /** The control character next line. */
    static final String NEXT_LINE = "\u0085";

    /** The paragraph separator of Unicode. */
    static final String PARAGRAPH_SEPARATOR = "\u2029";

    /** The delimiter of Informix. */
    static final char PIPE = '|';

    /** The control character record separator. */
    static final char RS = 30;

    /** Space. */
    static final char SP = ' ';

    /** Tabulator. */
    static final char TAB = '\t';

    /** The control character unit separator. */
    static final char US = 31;

    /** Stands for the last character read while nothing has been read. */
    static final int UNDEFINED = -2;

    private Constants() {
        // only constants
    }
}
