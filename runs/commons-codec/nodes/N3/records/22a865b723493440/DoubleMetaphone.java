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
 * Encodes a string into a double metaphone value.
 * This Implementation is based on the algorithm by <CITE>Lawrence Philips</CITE>.
 * <ul>
 * <li>Original Article: <a 
 * href="http://www.cuj.com/documents/s=8038/cuj0006philips/">
 * http://www.cuj.com/documents/s=8038/cuj0006philips/</a></li>
 * <li>Original Source Code: <a href="ftp://ftp.cuj.com/pub/2000/1806/philips.zip">
 * ftp://ftp.cuj.com/pub/2000/1806/philips.zip</a></li>
 * </ul>
 * 
 * @author Apache Software Foundation
 * @version $Id: DoubleMetaphone.java 800153 2009-08-02 22:45:30Z ggregory $
 */
public class DoubleMetaphone implements StringEncoder {

    /**
     * "Vowels" to test for
     */
    private static final String VOWELS = "AEIOUY";

    /**
     * Prefixes when present which are not pronounced
     */
    private static final String[] SILENT_START = 
    { "GN", "KN", "PN", "WR", "PS" };
    private static final String[] L_R_N_M_B_H_F_V_W_SPACE = 
    { "L", "R", "N", "M", "B", "H", "F", "V", "W", " " };
    private static final String[] ES_EP_EB_EL_EY_IB_IL_IN_IE_EI_ER = 
    { "ES", "EP", "EB", "EL", "EY", "IB", "IL", "IN", "IE", "EI", "ER" };
    private static final String[] L_T_K_S_N_M_B_Z = 
    { "L", "T", "K", "S", "N", "M", "B", "Z" };

    /**
     * Maximum length of an encoding, default is 4
     */
    protected int maxCodeLen = 4;

    /**
     * Creates an instance of this DoubleMetaphone encoder
     */
    public DoubleMetaphone() {
        super();
    }
    
    /**
     * Encode a value with Double Metaphone
     *
     * @param value String to encode
     * @return an encoded string
     */
    public String doubleMetaphone(String value) {
        return doubleMetaphone(value, false);
    }
    
    /**
     * Encode a value with Double Metaphone, optionally using the alternate
     * encoding.
     *
     * @param value String to encode
     * @param alternate use alternate encode
     * @return an encoded string
     */
    public String doubleMetaphone(String value, boolean alternate) {
        value = cleanInput(value);
        if (value == null) {
            return null;
        }
        boolean slavoGermanic = isSlavoGermanic(value);
        int index = isSilentStart(value) ? 1 : 0;
        DoubleMetaphoneResult result = new DoubleMetaphoneResult(this.getMaxCodeLen());
        while (!result.isComplete() && index <= value.length() - 1) {
            index = handleLetter(value, result, index, slavoGermanic);
        }
        return alternate ? result.getAlternate() : result.getPrimary();
    }

    /**
     * Encode the value as a Double Metaphone value, as per the encoder interface.
     * 
     * @param obj Object to encode
     * @return An object (or type java.lang.String) containing the double metaphone code which corresponds to the String
     *         supplied.
     * @throws EncoderException if the parameter supplied is not of type java.lang.String
     */
    public Object encode(Object obj) throws EncoderException {
        if (!(obj instanceof String)) {
            throw new EncoderException("DoubleMetaphone encode parameter is not of type String"); 
        } 
        return doubleMetaphone((String) obj);
    }

    /**
     * Encode the value using DoubleMetaphone.
     *
     * @param value String to encode
     * @return An encoded String
     */
    public String encode(String value) {
        return doubleMetaphone(value);   
    }

    /**
     * Check if the Double Metaphone values of two <code>String</code> values
     * are equal.
     * 
     * @param value1 The left-hand side of the encoded {@link String#equals(Object)}.
     * @param value2 The right-hand side of the encoded {@link String#equals(Object)}.
     * @return <code>true</code> if the encoded <code>String</code>s are equal;
     *          <code>false</code> otherwise.
     * @see #isDoubleMetaphoneEqual(String,String,boolean)
     */
    public boolean isDoubleMetaphoneEqual(String value1, String value2) {
        return isDoubleMetaphoneEqual(value1, value2, false);
    }
    
    /**
     * Check if the Double Metaphone values of two <code>String</code> values
     * are equal, optionally using the alternate value.
     * 
     * @param value1 The left-hand side of the encoded {@link String#equals(Object)}.
     * @param value2 The right-hand side of the encoded {@link String#equals(Object)}.
     * @param alternate use the alternate value if <code>true</code>.
     * @return <code>true</code> if the encoded <code>String</code>s are equal;
     *          <code>false</code> otherwise.
     */
    public boolean isDoubleMetaphoneEqual(String value1, 
                                          String value2, 
                                          boolean alternate) {
        return doubleMetaphone(value1, alternate).equals(doubleMetaphone
                                                         (value2, alternate));
    }
    
    /**
     * Returns the maxCodeLen.
     * @return int
     */
    public int getMaxCodeLen() {
        return this.maxCodeLen;
    }

    /**
     * Sets the maxCodeLen.
     * @param maxCodeLen The maxCodeLen to set
     */
    public void setMaxCodeLen(int maxCodeLen) {
        this.maxCodeLen = maxCodeLen;
    }

    //-- BEGIN HANDLERS --//

    /**
     * Codes the letter at <code>index</code> and returns the position of the next letter to code.
     */
    private int handleLetter(String value, DoubleMetaphoneResult result, int index, boolean slavoGermanic) {
        switch (value.charAt(index)) {
        case 'A':
        case 'E':
        case 'I':
        case 'O':
        case 'U':
        case 'Y':
            if (index == 0) {
                result.append('A');     // a vowel is coded only at the start
            }
            return index + 1;
        case 'B':
            result.append('P');
            return skipDouble(value, index, 'B');
        case 'Ç':
            // A C with a Cedilla
            result.append('S');
            return index + 1;
        case 'C':
            return handleC(value, result, index);
        case 'D':
            return handleD(value, result, index);
        case 'F':
            result.append('F');
            return skipDouble(value, index, 'F');
        case 'G':
            return handleG(value, result, index, slavoGermanic);
        case 'H':
            return handleH(value, result, index);
        case 'J':
            return handleJ(value, result, index, slavoGermanic);
        case 'K':
            result.append('K');
            return skipDouble(value, index, 'K');
        case 'L':
            return handleL(value, result, index);
        case 'M':
            result.append('M');
            return conditionM0(value, index) ? index + 2 : index + 1;
        case 'N':
            result.append('N');
            return skipDouble(value, index, 'N');
        case 'Ñ':
            // N with a tilde (spanish ene)
            result.append('N');
            return index + 1;
        case 'P':
            return handleP(value, result, index);
        case 'Q':
            result.append('K');
            return skipDouble(value, index, 'Q');
        case 'R':
            return handleR(value, result, index, slavoGermanic);
        case 'S':
            return handleS(value, result, index, slavoGermanic);
        case 'T':
            return handleT(value, result, index);
        case 'V':
            result.append('F');
            return skipDouble(value, index, 'V');
        case 'W':
            return handleW(value, result, index);
        case 'X':
            return handleX(value, result, index);
        case 'Z':
            return handleZ(value, result, index, slavoGermanic);
        default:
            return index + 1;
        }
    }

    /**
     * Handles 'C' cases
     */
    private int handleC(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        if (conditionC0(value, index)) {  // very confusing, moved out
            result.append('K');
            return index + 2;
        } else if (index == 0 && contains(value, index, 6, "CAESAR")) {
            result.append('S');
            return index + 2;
        } else if (contains(value, index, 2, "CH")) {
            return handleCH(value, result, index);
        } else if (contains(value, index, 2, "CZ") && 
                   !contains(value, index - 2, 4, "WICZ")) {
            //-- "Czerny" --//
            result.append('S', 'X');
            return index + 2;
        } else if (contains(value, index + 1, 3, "CIA")) {
            //-- "focaccia" --//
            result.append('X');
            return index + 3;
        } else if (contains(value, index, 2, "CC") && 
                   !(index == 1 && charAt(value, 0) == 'M')) {
            //-- double "cc" but not "McClelland" --//
            return handleCC(value, result, index);
        } else if (contains(value, index, 2, "CK", "CG", "CQ")) {
            result.append('K');
            return index + 2;
        } else if (contains(value, index, 2, "CI", "CE", "CY")) {
            //-- Italian vs. English --//
            result.append('S', contains(value, index, 3, "CIO", "CIE", "CIA") ? 'X' : 'S');
            return index + 2;
        }
        result.append('K');
        if (contains(value, index + 1, 2, " C", " Q", " G")) { 
            //-- Mac Caffrey, Mac Gregor --//
            return index + 3;
        }
        boolean doubled = contains(value, index + 1, 1, "C", "K", "Q") && !contains(value, index + 1, 2, "CE", "CI");
        return doubled ? index + 2 : index + 1;
    }

    /**
     * Handles 'CC' cases
     */
    private int handleCC(String value, 
                         DoubleMetaphoneResult result, 
                         int index) {
        if (contains(value, index + 2, 1, "I", "E", "H") && 
            !contains(value, index + 2, 2, "HU")) {
            //-- "bellocchio" but not "bacchus" --//
            if ((index == 1 && charAt(value, index - 1) == 'A') || 
                contains(value, index - 1, 5, "UCCEE", "UCCES")) {
                //-- "accident", "accede", "succeed" --//
                result.append("KS");
            } else {
                //-- "bacci", "bertucci", other Italian --//
                result.append('X');
            }
            return index + 3;
        }
        // Pierce's rule
        result.append('K');
        return index + 2;
    }

    /**
     * Handles 'CH' cases
     */
    private int handleCH(String value, 
                         DoubleMetaphoneResult result, 
                         int index) {
        if (index > 0 && contains(value, index, 4, "CHAE")) {   // Michael
            result.append('K', 'X');
        } else if (conditionCH0(value, index) || conditionCH1(value, index)) {
            //-- Greek roots ("chemistry", "chorus", etc.), or Germanic, Greek, or otherwise 'ch' for 'kh' sound --//
            result.append('K');
        } else if (index == 0) {
            result.append('X');
        } else if (contains(value, 0, 2, "MC")) {
            result.append('K');
        } else {
            result.append('X', 'K');
        }
        return index + 2;
    }

    /**
     * Handles 'D' cases
     */
    private int handleD(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        if (contains(value, index, 2, "DG")) {
            if (contains(value, index + 2, 1, "I", "E", "Y")) {
                //-- "Edge" --//
                result.append('J');
                return index + 3;
            }
            //-- "Edgar" --//
            result.append("TK");
            return index + 2;
        }
        result.append('T');
        return contains(value, index, 2, "DT", "DD") ? index + 2 : index + 1;
    }

    /**
     * Handles 'G' cases
     */
    private int handleG(String value, 
                        DoubleMetaphoneResult result, 
                        int index, 
                        boolean slavoGermanic) {
        if (charAt(value, index + 1) == 'H') {
            return handleGH(value, result, index);
        } else if (charAt(value, index + 1) == 'N') {
            handleGN(value, result, index, slavoGermanic);
        } else if (contains(value, index + 1, 2, "LI") && !slavoGermanic) {
            result.append("KL", "L");
        } else if (index == 0 && (charAt(value, index + 1) == 'Y' || contains(value, index + 1, 2, ES_EP_EB_EL_EY_IB_IL_IN_IE_EI_ER))) {
            //-- -ges-, -gep-, -gel-, -gie- at beginning --//
            result.append('K', 'J');
        } else if ((contains(value, index + 1, 2, "ER") || 
                    charAt(value, index + 1) == 'Y') &&
                   !contains(value, 0, 6, "DANGER", "RANGER", "MANGER") &&
                   !contains(value, index - 1, 1, "E", "I") && 
                   !contains(value, index - 1, 3, "RGY", "OGY")) {
            //-- -ger-, -gy- --//
            result.append('K', 'J');
        } else if (contains(value, index + 1, 1, "E", "I", "Y") || 
                   contains(value, index - 1, 4, "AGGI", "OGGI")) {
            //-- Italian "biaggi" --//
            handleGSoft(value, result, index);
        } else {
            result.append('K');
            return skipDouble(value, index, 'G');
        }
        return index + 2;
    }

    /**
     * Handles 'GN' cases
     */
    private void handleGN(String value, DoubleMetaphoneResult result, int index, boolean slavoGermanic) {
        if (index == 1 && isVowel(charAt(value, 0)) && !slavoGermanic) {
            result.append("KN", "N");
        } else if (!contains(value, index + 2, 2, "EY") && !slavoGermanic) {
            result.append("N", "KN");
        } else {
            result.append("KN");
        }
    }

    /**
     * Handles G before E, I, Y and in AGGI, OGGI
     */
    private void handleGSoft(String value, DoubleMetaphoneResult result, int index) {
        if (isGermanic(value) || contains(value, index + 1, 2, "ET")) {
            //-- obvious germanic --//
            result.append('K');
        } else if (contains(value, index + 1, 3, "IER")) {
            result.append('J');
        } else {
            result.append('J', 'K');
        }
    }

    /**
     * Handles 'GH' cases
     */
    private int handleGH(String value, 
                         DoubleMetaphoneResult result, 
                         int index) {
        if (index > 0 && !isVowel(charAt(value, index - 1))) {
            result.append('K');
        } else if (index == 0) {
            result.append(charAt(value, index + 2) == 'I' ? 'J' : 'K');
        } else if (!isSilentGH(value, index)) {
            if (index > 2 && charAt(value, index - 1) == 'U' && 
                contains(value, index - 3, 1, "C", "G", "L", "R", "T")) {
                //-- "laugh", "McLaughlin", "cough", "gough", "rough", "tough"
                result.append('F');
            } else if (charAt(value, index - 1) != 'I') {
                result.append('K');
            }
        }
        return index + 2;
    }

    /**
     * Parker's rule (with some further refinements) - "hugh": GH after a vowel is silent with B, H or D two or three
     * letters before it, or B or H four letters before it.
     */
    private static boolean isSilentGH(String value, int index) {
        return contains(value, index - 2, 1, "B", "H", "D") ||
               contains(value, index - 3, 1, "B", "H", "D") ||
               contains(value, index - 4, 1, "B", "H");
    }

    /**
     * Handles 'H' cases
     */
    private int handleH(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        //-- only keep if first & before vowel or between 2 vowels --//
        if ((index == 0 || isVowel(charAt(value, index - 1))) && 
            isVowel(charAt(value, index + 1))) {
            result.append('H');
            return index + 2;
            //-- also takes car of "HH" --//
        }
        return index + 1;
    }

    /**
     * Handles 'J' cases
     */
    private int handleJ(String value, DoubleMetaphoneResult result, int index, 
                        boolean slavoGermanic) {
        if (contains(value, index, 4, "JOSE") || contains(value, 0, 4, "SAN ")) {
            //-- obvious Spanish, "Jose", "San Jacinto" --//
            if (((index == 0 && charAt(value, index + 4) == ' ') || value.length() == 4) || 
                contains(value, 0, 4, "SAN ")) {
                result.append('H');
            } else {
                result.append('J', 'H');
            }
            return index + 1;
        }
        if (index == 0) {
            result.append('J', 'A');
        } else if (isVowel(charAt(value, index - 1)) && !slavoGermanic && 
                   (charAt(value, index + 1) == 'A' || charAt(value, index + 1) == 'O')) {
            result.append('J', 'H');
        } else if (index == value.length() - 1) {
            result.append('J', ' ');
        } else if (!contains(value, index + 1, 1, L_T_K_S_N_M_B_Z) && !contains(value, index - 1, 1, "S", "K", "L")) {
            result.append('J');
        }
        return skipDouble(value, index, 'J');
    }

    /**
     * Handles 'L' cases
     */
    private int handleL(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        if (charAt(value, index + 1) == 'L') {
            if (conditionL0(value, index)) {
                result.appendPrimary('L');
            } else {
                result.append('L');
            }
            return index + 2;
        }
        result.append('L');
        return index + 1;
    }

    /**
     * Handles 'P' cases
     */
    private int handleP(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        if (charAt(value, index + 1) == 'H') {
            result.append('F');
            return index + 2;
        }
        result.append('P');
        return skipNext(value, index, "P", "B");
    }

    /**
     * Handles 'R' cases
     */
    private int handleR(String value, 
                        DoubleMetaphoneResult result, 
                        int index, 
                        boolean slavoGermanic) {
        if (index == value.length() - 1 && !slavoGermanic && 
            contains(value, index - 2, 2, "IE") && 
            !contains(value, index - 4, 2, "ME", "MA")) {
            result.appendAlternate('R');
        } else {
            result.append('R');
        }
        return skipDouble(value, index, 'R');
    }

    /**
     * Handles 'S' cases
     */
    private int handleS(String value, 
                        DoubleMetaphoneResult result, 
                        int index, 
                        boolean slavoGermanic) {
        if (contains(value, index - 1, 3, "ISL", "YSL")) {
            //-- special cases "island", "isle", "carlisle", "carlysle" --//
            return index + 1;
        } else if (index == 0 && contains(value, index, 5, "SUGAR")) {
            //-- special case "sugar-" --//
            result.append('X', 'S');
            return index + 1;
        } else if (contains(value, index, 2, "SH")) {
            //-- germanic --//
            result.append(contains(value, index + 1, 4, "HEIM", "HOEK", "HOLM", "HOLZ") ? 'S' : 'X');
            return index + 2;
        } else if (contains(value, index, 3, "SIO", "SIA")) {
            //-- Italian and Armenian --//
            result.append('S', slavoGermanic ? 'S' : 'X');
            return index + 3;
        } else if ((index == 0 && contains(value, index + 1, 1, "M", "N", "L", "W")) || contains(value, index + 1, 1, "Z")) {
            //-- german & anglicisations, e.g. "smith" match "schmidt" //
            // "snider" match "schneider" --//
            //-- also, -sz- in slavic language altho in hungarian it //
            //   is pronounced "s" --//
            result.append('S', 'X');
            return skipNext(value, index, "Z");
        } else if (contains(value, index, 2, "SC")) {
            return handleSC(value, result, index);
        }
        if (index == value.length() - 1 && contains(value, index - 2, 2, "AI", "OI")) {
            //-- french e.g. "resnais", "artois" --//
            result.appendAlternate('S');
        } else {
            result.append('S');
        }
        return skipNext(value, index, "S", "Z");
    }

    /**
     * Handles 'SC' cases
     */
    private int handleSC(String value, 
                         DoubleMetaphoneResult result, 
                         int index) {
        if (charAt(value, index + 2) == 'H') {
            //-- Schlesinger's rule --//
            if (contains(value, index + 3, 2, "OO", "ER", "EN", "UY", "ED", "EM")) {
                //-- Dutch origin, e.g. "school", "schooner" --//
                if (contains(value, index + 3, 2, "ER", "EN")) {
                    //-- "schermerhorn", "schenker" --//
                    result.append("X", "SK");
                } else {
                    result.append("SK");
                }
            } else if (index == 0 && !isVowel(charAt(value, 3)) && charAt(value, 3) != 'W') {
                result.append('X', 'S');
            } else {
                result.append('X');
            }
        } else if (contains(value, index + 2, 1, "I", "E", "Y")) {
            result.append('S');
        } else {
            result.append("SK");
        }
        return index + 3;
    }

    /**
     * Handles 'T' cases
     */
    private int handleT(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        if (contains(value, index, 4, "TION") || contains(value, index, 3, "TIA", "TCH")) {
            result.append('X');
            return index + 3;
        } else if (contains(value, index, 2, "TH") || contains(value, index, 3, "TTH")) {
            if (contains(value, index + 2, 2, "OM", "AM") || isGermanic(value)) {
                //-- special case "thomas", "thames" or germanic --//
                result.append('T');
            } else {
                result.append('0', 'T');
            }
            return index + 2;
        }
        result.append('T');
        return skipNext(value, index, "T", "D");
    }

    /**
     * Handles 'W' cases
     */
    private int handleW(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        if (contains(value, index, 2, "WR")) {
            //-- can also be in middle of word --//
            result.append('R');
            return index + 2;
        }
        if (index == 0 && isVowel(charAt(value, index + 1))) {
            //-- Wasserman should match Vasserman --//
            result.append('A', 'F');
        } else if (index == 0 && contains(value, index, 2, "WH")) {
            //-- need Uomo to match Womo --//
            result.append('A');
        } else if ((index == value.length() - 1 && isVowel(charAt(value, index - 1))) ||
                   contains(value, index - 1, 5, "EWSKI", "EWSKY", "OWSKI", "OWSKY") ||
                   contains(value, 0, 3, "SCH")) {
            //-- Arnow should match Arnoff --//
            result.appendAlternate('F');
        } else if (contains(value, index, 4, "WICZ", "WITZ")) {
            //-- Polish e.g. "filipowicz" --//
            result.append("TS", "FX");
            return index + 4;
        }
        return index + 1;
    }

    /**
     * Handles 'X' cases
     */
    private int handleX(String value, 
                        DoubleMetaphoneResult result, 
                        int index) {
        if (index == 0) {
            result.append('S');
            return index + 1;
        }
        boolean frenchEnding = index == value.length() - 1 && 
            (contains(value, index - 3, 3, "IAU", "EAU") || contains(value, index - 2, 2, "AU", "OU"));
        if (!frenchEnding) {
            //-- French e.g. breaux --//
            result.append("KS");
        }
        return skipNext(value, index, "C", "X");
    }

    /**
     * Handles 'Z' cases
     */
    private int handleZ(String value, DoubleMetaphoneResult result, int index, 
                        boolean slavoGermanic) {
        if (charAt(value, index + 1) == 'H') {
            //-- Chinese pinyin e.g. "zhao" or Angelina "Zhang" --//
            result.append('J');
            return index + 2;
        }
        if (contains(value, index + 1, 2, "ZO", "ZI", "ZA") || (slavoGermanic && (index > 0 && charAt(value, index - 1) != 'T'))) {
            result.append("S", "TS");
        } else {
            result.append('S');
        }
        return skipDouble(value, index, 'Z');
    }

    //-- BEGIN CONDITIONS --//

    /**
     * Complex condition 0 for 'C'
     */
    private boolean conditionC0(String value, int index) {
        if (contains(value, index, 4, "CHIA")) {
            return true;
        }
        if (index <= 1 || isVowel(charAt(value, index - 2)) || !contains(value, index - 1, 3, "ACH")) {
            return false;
        }
        char c = charAt(value, index + 2);
        return (c != 'I' && c != 'E') || contains(value, index - 2, 6, "BACHER", "MACHER");
    }
    
    /**
     * Complex condition 0 for 'CH'
     */
    private static boolean conditionCH0(String value, int index) {
        return index == 0 &&
            (contains(value, index + 1, 5, "HARAC", "HARIS") || contains(value, index + 1, 3, "HOR", "HYM", "HIA", "HEM")) &&
            !contains(value, 0, 5, "CHORE");
    }
    
    /**
     * Complex condition 1 for 'CH'
     */
    private static boolean conditionCH1(String value, int index) {
        return isGermanic(value) ||
                contains(value, index - 2, 6, "ORCHES", "ARCHIT", "ORCHID") ||
                contains(value, index + 2, 1, "T", "S") ||
                ((contains(value, index - 1, 1, "A", "O", "U", "E") || index == 0) &&
                 (contains(value, index + 2, 1, L_R_N_M_B_H_F_V_W_SPACE) || index + 1 == value.length() - 1));
    }
    
    /**
     * Complex condition 0 for 'L'
     */
    private static boolean conditionL0(String value, int index) {
        if (index == value.length() - 3 && 
            contains(value, index - 1, 4, "ILLO", "ILLA", "ALLE")) {
            return true;
        }
        return (contains(value, value.length() - 2, 2, "AS", "OS") || 
                contains(value, value.length() - 1, 1, "A", "O")) &&
               contains(value, index - 1, 4, "ALLE");
    }
    
    /**
     * Complex condition 0 for 'M'
     */
    private boolean conditionM0(String value, int index) {
        if (charAt(value, index + 1) == 'M') {
            return true;
        }
        return contains(value, index - 1, 3, "UMB") &&
                ((index + 1) == value.length() - 1 || contains(value,
                        index + 2, 2, "ER"));
    }
    
    //-- BEGIN HELPER FUNCTIONS --//

    /**
     * The position after the letter at <code>index</code>, and after the next one too when it is the same letter.
     */
    private int skipDouble(String value, int index, char letter) {
        return charAt(value, index + 1) == letter ? index + 2 : index + 1;
    }

    /**
     * The position after the letter at <code>index</code>, and after the next one too when it is one of
     * <code>letters</code>.
     */
    private static int skipNext(String value, int index, String... letters) {
        return contains(value, index + 1, 1, letters) ? index + 2 : index + 1;
    }

    /**
     * Whether the value starts as a Germanic name: "VAN ", "VON " or "SCH".
     */
    private static boolean isGermanic(String value) {
        return contains(value, 0, 4, "VAN ", "VON ") || contains(value, 0, 3, "SCH");
    }

    /**
     * Determines whether or not a value is of slavo-germanic orgin. A value is
     * of slavo-germanic origin if it contians any of 'W', 'K', 'CZ', or 'WITZ'.
     */
    private boolean isSlavoGermanic(String value) {
        return value.indexOf('W') > -1 || value.indexOf('K') > -1 || 
            value.indexOf("CZ") > -1 || value.indexOf("WITZ") > -1;
    }

    /**
     * Determines whether or not a character is a vowel or not
     */
    private boolean isVowel(char ch) {
        return VOWELS.indexOf(ch) != -1;
    }

    /**
     * Determines whether or not the value starts with a silent letter.  It will
     * return <code>true</code> if the value starts with any of 'GN', 'KN',
     * 'PN', 'WR' or 'PS'.
     */    
    private boolean isSilentStart(String value) {
        return contains(value, 0, 2, SILENT_START);
    }

    /**
     * Cleans the input
     */    
    private String cleanInput(String input) {
        if (input == null) {
            return null;
        }
        input = input.trim();
        if (input.length() == 0) {
            return null;
        }
        return input.toUpperCase(Locale.ENGLISH);
    }

    /**
     * Gets the character at index <code>index</code> if available, otherwise
     * it returns <code>Character.MIN_VALUE</code> so that there is some sort
     * of a default
     */    
    protected char charAt(String value, int index) {
        if (index < 0 || index >= value.length()) {
            return Character.MIN_VALUE;
        } 
        return value.charAt(index);
    }

    /**
     * Determines whether <code>value</code> contains any of the criteria starting
     * at index <code>start</code> and matching up to length <code>length</code>
     */
    protected static boolean contains(String value, int start, int length, 
                                      String... criteria) {
        if (start < 0 || start + length > value.length()) {
            return false;
        }
        String target = value.substring(start, start + length);
        for (String criterion : criteria) {
            if (target.equals(criterion)) {
                return true;
            }
        }
        return false;
    }

    //-- BEGIN INNER CLASSES --//
    
    /**
     * Inner class for storing results, since there is the optional alternate
     * encoding.
     */
    public class DoubleMetaphoneResult {

        private StringBuffer primary = new StringBuffer(getMaxCodeLen());
        private StringBuffer alternate = new StringBuffer(getMaxCodeLen());
        private int maxLength;

        public DoubleMetaphoneResult(int maxLength) {
            this.maxLength = maxLength;
        }

        public void append(char value) {
            appendPrimary(value);
            appendAlternate(value);
        }

        public void append(char primary, char alternate) {
            appendPrimary(primary);
            appendAlternate(alternate);
        }

        public void appendPrimary(char value) {
            if (this.primary.length() < this.maxLength) {
                this.primary.append(value);
            }
        }

        public void appendAlternate(char value) {
            if (this.alternate.length() < this.maxLength) {
                this.alternate.append(value);
            }
        }

        public void append(String value) {
            appendPrimary(value);
            appendAlternate(value);
        }

        public void append(String primary, String alternate) {
            appendPrimary(primary);
            appendAlternate(alternate);
        }

        public void appendPrimary(String value) {
            appendCut(this.primary, value);
        }

        public void appendAlternate(String value) {
            appendCut(this.alternate, value);
        }

        /** Appends as much of the value as fits in the maximum length. */
        private void appendCut(StringBuffer code, String value) {
            int addChars = this.maxLength - code.length();
            code.append(value.length() <= addChars ? value : value.substring(0, addChars));
        }

        public String getPrimary() {
            return this.primary.toString();
        }

        public String getAlternate() {
            return this.alternate.toString();
        }

        public boolean isComplete() {
            return this.primary.length() >= this.maxLength && 
                this.alternate.length() >= this.maxLength;
        }
    }
}
