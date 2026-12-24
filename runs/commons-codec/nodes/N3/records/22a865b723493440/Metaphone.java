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
 * Encodes a string into a metaphone value. 
 * <p>
 * Initial Java implementation by <CITE>William B. Brogden. December, 1997</CITE>. 
 * Permission given by <CITE>wbrogden</CITE> for code to be used anywhere.
 * </p>
 * <p>
 * <CITE>Hanging on the Metaphone</CITE> by <CITE>Lawrence Philips</CITE> in <CITE>Computer Language of Dec. 1990, p
 * 39.</CITE>
 * </p>
 * <p>
 * Note, that this does not match the algorithm that ships with PHP, or the algorithm 
 * found in the Perl <a href="http://search.cpan.org/~mschwern/Text-Metaphone-1.96/Metaphone.pm">Text:Metaphone-1.96</a>.
 * They have had undocumented changes from the originally published algorithm. 
 * For more information, see <a href="https://issues.apache.org/jira/browse/CODEC-57">CODEC-57</a>.
 * </p>
 * 
 * @author Apache Software Foundation
 * @version $Id: Metaphone.java 797690 2009-07-24 23:28:35Z ggregory $
 */
public class Metaphone implements StringEncoder {

    /**
     * Five values in the English language 
     */
    private static final String VOWELS = "AEIOU" ;

    /**
     * Variable used in Metaphone algorithm
     */
    private static final String FRONTV = "EIY"   ;

    /**
     * Variable used in Metaphone algorithm
     */
    private static final String VARSON = "CSPTG" ;

    /**
     * The max code length for metaphone is 4
     */
    private int maxCodeLen = 4 ;

    /**
     * Creates an instance of the Metaphone encoder
     */
    public Metaphone() {
        super();
    }

    /**
     * Find the metaphone value of a String. This is similar to the
     * soundex algorithm, but better at finding similar sounding words.
     * All input is converted to upper case.
     * Limitations: Input format is expected to be a single ASCII word
     * with only characters in the A - Z range, no punctuation or numbers.
     *
     * @param txt String to find the metaphone code for
     * @return A metaphone code corresponding to the String supplied
     */
    public String metaphone(String txt) {
        if ((txt == null) || (txt.length() == 0)) {
            return "" ;
        }
        // single character is itself
        if (txt.length() == 1) {
            return txt.toUpperCase(Locale.ENGLISH) ;
        }
        StringBuffer word = initials(txt.toUpperCase(Locale.ENGLISH).toCharArray());
        StringBuffer code = new StringBuffer(10);
        int n = 0;
        while (code.length() < this.getMaxCodeLen() && n < word.length()) {
            char symb = word.charAt(n);
            if (symb != 'C' && isPreviousChar(word, n, symb)) {
                n++;                    // a doubled letter other than C is coded once
            } else {
                n = encodeLetter(word, n, code);
            }
            if (code.length() > this.getMaxCodeLen()) {
                code.setLength(this.getMaxCodeLen());
            }
        }
        return code.toString();
    }

    /**
     * The upper-case word with its initial exceptions applied: the first letter of an initial KN, GN, PN, AE or WR
     * is silent, an initial WH becomes W and an initial X becomes S.
     */
    private static StringBuffer initials(char[] word) {
        StringBuffer local = new StringBuffer(40);
        if (isSilentInitial(word[0], word[1])) {
            local.append(word, 1, word.length - 1);
        } else {
            local.append(word);
            if (word[0] == 'W' && word[1] == 'H') {
                local.deleteCharAt(1);
            } else if (word[0] == 'X') {
                local.setCharAt(0, 'S');
            }
        }
        return local;
    }

    private static boolean isSilentInitial(char first, char second) {
        switch (first) {
        case 'K':
        case 'G':
        case 'P':
            return second == 'N';
        case 'A':
            return second == 'E';
        case 'W':
            return second == 'R';
        default:
            return false;
        }
    }

    /**
     * Appends the code of the letter at <code>n</code> (which is not a repeat of the letter before it, except for C)
     * and returns the position of the next letter to code.
     */
    private static int encodeLetter(StringBuffer word, int n, StringBuffer code) {
        char symb = word.charAt(n);
        switch (symb) {
        case 'A':
        case 'E':
        case 'I':
        case 'O':
        case 'U':
            if (n == 0) {
                code.append(symb);      // a vowel is coded only as the first letter
            }
            break;
        case 'B':
            if (!isPreviousChar(word, n, 'M') || !isLastChar(word, n)) {
                code.append(symb);      // silent in a final MB
            }
            break;
        case 'C':
            codeC(word, n, code);
            break;
        case 'D':
            return codeD(word, n, code);
        case 'G':
            codeG(word, n, code);
            break;
        case 'H':
            codeH(word, n, code);
            break;
        case 'K':
            if (!isPreviousChar(word, n, 'C')) {
                code.append(symb);      // silent after C
            }
            break;
        case 'P':
            code.append(isNextChar(word, n, 'H') ? 'F' : 'P');
            break;
        case 'S':
            boolean sh = regionMatch(word, n, "SH") || regionMatch(word, n, "SIO") || regionMatch(word, n, "SIA");
            code.append(sh ? 'X' : 'S');
            break;
        case 'T':
            codeT(word, n, code);
            break;
        case 'W':
        case 'Y':
            if (!isLastChar(word, n) && isVowel(word, n + 1)) {
                code.append(symb);      // silent if not followed by a vowel
            }
            break;
        case 'F':
        case 'J':
        case 'L':
        case 'M':
        case 'N':
        case 'R':
            code.append(symb);
            break;
        case 'Q':
            code.append('K');
            break;
        case 'V':
            code.append('F');
            break;
        case 'X':
            code.append("KS");
            break;
        case 'Z':
            code.append('S');
            break;
        default:
            break;
        }
        return n + 1;
    }

    /** C: silent in SCI, SCE, SCY; X in CIA and CH; S in CI, CE, CY; K in SCH, in CH before a consonant, and else. */
    private static void codeC(StringBuffer word, int n, StringBuffer code) {
        boolean frontVowelNext = isFrontVowelAt(word, n + 1);
        if (frontVowelNext && isPreviousChar(word, n, 'S')) {
            return;
        }
        if (regionMatch(word, n, "CIA")) {
            code.append('X');
        } else if (frontVowelNext) {
            code.append('S');
        } else if (isNextChar(word, n, 'H')) {
            boolean hard = isPreviousChar(word, n, 'S') || (n == 0 && word.length() >= 3 && isVowel(word, 2));
            code.append(hard ? 'K' : 'X');
        } else {
            code.append('K');
        }
    }

    /** D: J in DGE, DGI, DGY (which are then done), T otherwise. */
    private static int codeD(StringBuffer word, int n, StringBuffer code) {
        if (isNextChar(word, n, 'G') && isFrontVowelAt(word, n + 2)) {
            code.append('J');
            return n + 3;
        }
        code.append('T');
        return n + 1;
    }

    /** G: silent in GH at the end or before a consonant and in GN, GNED; J before E, I, Y; K otherwise. */
    private static void codeG(StringBuffer word, int n, StringBuffer code) {
        if (isNextChar(word, n, 'H') && (isLastChar(word, n + 1) || !isVowel(word, n + 2))) {
            return;
        }
        if (n > 0 && regionMatch(word, n, "GN")) {
            return;
        }
        code.append(isFrontVowelAt(word, n + 1) ? 'J' : 'K');
    }

    /** H: coded only before a vowel and not at the end or after C, S, P, T, G. */
    private static void codeH(StringBuffer word, int n, StringBuffer code) {
        if (isLastChar(word, n) || (n > 0 && VARSON.indexOf(word.charAt(n - 1)) >= 0)) {
            return;
        }
        if (isVowel(word, n + 1)) {
            code.append('H');
        }
    }

    /** T: X in TIA, TIO; 0 (theta) in TH; silent in TCH; T otherwise. */
    private static void codeT(StringBuffer word, int n, StringBuffer code) {
        if (regionMatch(word, n, "TIA") || regionMatch(word, n, "TIO")) {
            code.append('X');
        } else if (regionMatch(word, n, "TH")) {
            code.append('0');
        } else if (!regionMatch(word, n, "TCH")) {
            code.append('T');
        }
    }

    private static boolean isVowel(StringBuffer string, int index) {
        return VOWELS.indexOf(string.charAt(index)) >= 0;
    }

    /** Whether there is a letter at <code>index</code> and it is E, I or Y. */
    private static boolean isFrontVowelAt(StringBuffer string, int index) {
        return index < string.length() && FRONTV.indexOf(string.charAt(index)) >= 0;
    }

    private static boolean isPreviousChar(StringBuffer string, int index, char c) {
        return index > 0 && index < string.length() && string.charAt(index - 1) == c;
    }

    private static boolean isNextChar(StringBuffer string, int index, char c) {
        return index >= 0 && index < string.length() - 1 && string.charAt(index + 1) == c;
    }

    private static boolean regionMatch(StringBuffer string, int index, String test) {
        return index >= 0 && index + test.length() <= string.length()
            && string.substring(index, index + test.length()).equals(test);
    }

    private static boolean isLastChar(StringBuffer string, int n) {
        return n + 1 == string.length();
    }

    /**
     * Encodes an Object using the metaphone algorithm.  This method
     * is provided in order to satisfy the requirements of the
     * Encoder interface, and will throw an EncoderException if the
     * supplied object is not of type java.lang.String.
     *
     * @param pObject Object to encode
     * @return An object (or type java.lang.String) containing the 
     *         metaphone code which corresponds to the String supplied.
     * @throws EncoderException if the parameter supplied is not
     *                          of type java.lang.String
     */
    public Object encode(Object pObject) throws EncoderException {
        if (!(pObject instanceof String)) {
            throw new EncoderException("Parameter supplied to Metaphone encode is not of type java.lang.String"); 
        }
        return metaphone((String) pObject);
    }

    /**
     * Encodes a String using the Metaphone algorithm. 
     *
     * @param pString String object to encode
     * @return The metaphone code corresponding to the String supplied
     */
    public String encode(String pString) {
        return metaphone(pString);   
    }

    /**
     * Tests is the metaphones of two strings are identical.
     *
     * @param str1 First of two strings to compare
     * @param str2 Second of two strings to compare
     * @return <code>true</code> if the metaphones of these strings are identical, 
     *        <code>false</code> otherwise.
     */
    public boolean isMetaphoneEqual(String str1, String str2) {
        return metaphone(str1).equals(metaphone(str2));
    }

    /**
     * Returns the maxCodeLen.
     * @return int
     */
    public int getMaxCodeLen() { return this.maxCodeLen; }

    /**
     * Sets the maxCodeLen.
     * @param maxCodeLen The maxCodeLen to set
     */
    public void setMaxCodeLen(int maxCodeLen) { this.maxCodeLen = maxCodeLen; }

}
