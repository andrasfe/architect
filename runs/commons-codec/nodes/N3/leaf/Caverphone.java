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

package org.apache.commons.codec.language;

import java.util.Locale;

import org.apache.commons.codec.EncoderException;
import org.apache.commons.codec.StringEncoder;

/**
 * Encodes a string into a Caverphone value.
 * 
 * This is an algorithm created the Caversham Project at the University of Otago. It implements the Caverphone 2.0
 * algorithm:
 * 
 * @author Apache Software Foundation
 * @version $Id: Caverphone.java 797690 2009-07-24 23:28:35Z ggregory $
 * @see <a href="http://en.wikipedia.org/wiki/Caverphone">Wikipedia - Caverphone</a>
 * @see <a href="http://caversham.otago.ac.nz/files/working/ctp150804.pdf">Caverphone 2.0 specification</a>
 * @since 1.4
 */
public class Caverphone implements StringEncoder {

    /** The code of an empty word, and the padding of every code. */
    private static final String ONES = "1111111111";

    /** The length of a Caverphone 2.0 code. */
    private static final int CODE_LENGTH = 10;

    /**
     * Creates an instance of the Caverphone encoder
     */
    public Caverphone() {
        super();
    }

    /**
     * Find the caverphone value of a String: its lower-case letters a to z, rewritten by the rules of Caverphone 2.0
     * in the specification's order, padded with 1s and cut to ten characters. Upper-case letters in a replacement are
     * final; "2" marks a letter to remove and "3" a vowel.
     * 
     * @param txt
     *            String to find the caverphone code for
     * @return A caverphone code corresponding to the String supplied
     */
    public String caverphone(String txt) {
        if (txt == null || txt.length() == 0) {
            return ONES;
        }
        // 1. Convert to lowercase
        String code = txt.toLowerCase(Locale.ENGLISH);
        // 2. Remove anything not A-Z
        code = code.replaceAll("[^a-z]", "");
        // 2.5. Remove final e
        code = code.replaceAll("e$", "");
        // 3. Handle various start options
        code = code.replaceAll("^cough", "cou2f");
        code = code.replaceAll("^rough", "rou2f");
        code = code.replaceAll("^tough", "tou2f");
        code = code.replaceAll("^enough", "enou2f");
        code = code.replaceAll("^trough", "trou2f");
        code = code.replaceAll("^gn", "2n");
        code = code.replaceAll("^mb", "m2");
        // 4. Handle replacements
        code = code.replaceAll("cq", "2q");
        code = code.replaceAll("ci", "si");
        code = code.replaceAll("ce", "se");
        code = code.replaceAll("cy", "sy");
        code = code.replaceAll("tch", "2ch");
        code = code.replaceAll("c", "k");
        code = code.replaceAll("q", "k");
        code = code.replaceAll("x", "k");
        code = code.replaceAll("v", "f");
        code = code.replaceAll("dg", "2g");
        code = code.replaceAll("tio", "sio");
        code = code.replaceAll("tia", "sia");
        code = code.replaceAll("d", "t");
        code = code.replaceAll("ph", "fh");
        code = code.replaceAll("b", "p");
        code = code.replaceAll("sh", "s2");
        code = code.replaceAll("z", "s");
        code = code.replaceAll("^[aeiou]", "A");
        code = code.replaceAll("[aeiou]", "3");
        code = code.replaceAll("j", "y");
        code = code.replaceAll("^y3", "Y3");
        code = code.replaceAll("^y", "A");
        code = code.replaceAll("y", "3");
        code = code.replaceAll("3gh3", "3kh3");
        code = code.replaceAll("gh", "22");
        code = code.replaceAll("g", "k");
        code = code.replaceAll("s+", "S");
        code = code.replaceAll("t+", "T");
        code = code.replaceAll("p+", "P");
        code = code.replaceAll("k+", "K");
        code = code.replaceAll("f+", "F");
        code = code.replaceAll("m+", "M");
        code = code.replaceAll("n+", "N");
        code = code.replaceAll("w3", "W3");
        code = code.replaceAll("wh3", "Wh3");
        code = code.replaceAll("w$", "3");
        code = code.replaceAll("w", "2");
        code = code.replaceAll("^h", "A");
        code = code.replaceAll("h", "2");
        code = code.replaceAll("r3", "R3");
        code = code.replaceAll("r$", "3");
        code = code.replaceAll("r", "2");
        code = code.replaceAll("l3", "L3");
        code = code.replaceAll("l$", "3");
        code = code.replaceAll("l", "2");
        // 5. Handle removals
        code = code.replaceAll("2", "");
        code = code.replaceAll("3$", "A");
        code = code.replaceAll("3", "");
        // 6. put ten 1s on the end, 7. take the first ten characters as the code
        return (code + ONES).substring(0, CODE_LENGTH);
    }

    /**
     * Encodes an Object using the caverphone algorithm. This method is provided in order to satisfy the requirements of
     * the Encoder interface, and will throw an EncoderException if the supplied object is not of type java.lang.String.
     * 
     * @param pObject
     *            Object to encode
     * @return An object (or type java.lang.String) containing the caverphone code which corresponds to the String
     *         supplied.
     * @throws EncoderException
     *             if the parameter supplied is not of type java.lang.String
     */
    public Object encode(Object pObject) throws EncoderException {
        if (!(pObject instanceof String)) {
            throw new EncoderException("Parameter supplied to Caverphone encode is not of type java.lang.String");
        }
        return caverphone((String) pObject);
    }

    /**
     * Encodes a String using the Caverphone algorithm.
     * 
     * @param pString
     *            String object to encode
     * @return The caverphone code corresponding to the String supplied
     */
    public String encode(String pString) {
        return caverphone(pString);
    }

    /**
     * Tests if the caverphones of two strings are identical.
     * 
     * @param str1
     *            First of two strings to compare
     * @param str2
     *            Second of two strings to compare
     * @return <code>true</code> if the caverphones of these strings are identical, <code>false</code> otherwise.
     */
    public boolean isCaverphoneEqual(String str1, String str2) {
        return caverphone(str1).equals(caverphone(str2));
    }
}
