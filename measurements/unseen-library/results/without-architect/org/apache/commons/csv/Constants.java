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
 * Constants for this package.
 */
final class Constants {

    /** The usual escape character. */
    static final char BACKSLASH = '\\';

    /** The backspace character. */
    static final char BACKSPACE = '\b';

    /** The usual delimiter. */
    static final char COMMA = ',';

    /** The usual start of a comment, the remainder of the line is the comment. */
    static final char COMMENT = '#';

    /** The carriage return character. */
    static final char CR = '\r';

    /** RFC 4180 defines line breaks as CRLF. */
    static final String CRLF = "\r\n";

    /** The usual quote character. */
    static final char DOUBLE_QUOTE = '"';

    /** What {@link java.io.Reader#read()} returns at the end of the stream. */
    static final int END_OF_STREAM = -1;

    /** The form feed character. */
    static final char FF = '\f';

    /** The line feed character. */
    static final char LF = '\n';

    /** The delimiter of Informix. */
    static final char PIPE = '|';

    /** The space character. */
    static final char SP = ' ';

    /** The tab character. */
    static final char TAB = '\t';

    /** Stands for the last character read as long as nothing has been read. */
    static final int UNDEFINED = -2;

    private Constants() {
        // not meant to be instantiated
    }
}
