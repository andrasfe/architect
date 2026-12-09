/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ *//**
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

/**
 * Validates an Option string.
 *
 * @version $Id: OptionValidator.java 1544819 2013-11-23 15:34:31Z tn $
 * @since 1.1
 */
final class OptionValidator
{public static class __CLR5_1_1u6u6mxfs93y2{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,1108,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /**
     * Validates whether <code>opt</code> is a permissible Option
     * shortOpt.  The rules that specify if the <code>opt</code>
     * is valid are:
     *
     * <ul>
     *  <li>a single character <code>opt</code> that is either
     *  ' '(special case), '?', '@' or a letter</li>
     *  <li>a multi character <code>opt</code> that only contains
     *  letters.</li>
     * </ul>
     * <p>
     * In case {@code opt} is {@code null} no further validation is performed.
     *
     * @param opt The option string to validate, may be null
     * @throws IllegalArgumentException if the Option is not valid.
     */
    static void validateOption(String opt) throws IllegalArgumentException
    {try{__CLR5_1_1u6u6mxfs93y2.R.inc(1086);
        // if opt is NULL do not check further
        __CLR5_1_1u6u6mxfs93y2.R.inc(1087);if ((((opt == null)&&(__CLR5_1_1u6u6mxfs93y2.R.iget(1088)!=0|true))||(__CLR5_1_1u6u6mxfs93y2.R.iget(1089)==0&false)))
        {{
            __CLR5_1_1u6u6mxfs93y2.R.inc(1090);return;
        }
        
        // handle the single character opt
        }__CLR5_1_1u6u6mxfs93y2.R.inc(1091);if ((((opt.length() == 1)&&(__CLR5_1_1u6u6mxfs93y2.R.iget(1092)!=0|true))||(__CLR5_1_1u6u6mxfs93y2.R.iget(1093)==0&false)))
        {{
            __CLR5_1_1u6u6mxfs93y2.R.inc(1094);char ch = opt.charAt(0);

            __CLR5_1_1u6u6mxfs93y2.R.inc(1095);if ((((!isValidOpt(ch))&&(__CLR5_1_1u6u6mxfs93y2.R.iget(1096)!=0|true))||(__CLR5_1_1u6u6mxfs93y2.R.iget(1097)==0&false)))
            {{
                __CLR5_1_1u6u6mxfs93y2.R.inc(1098);throw new IllegalArgumentException("Illegal option name '" + ch + "'");
            }
        }}

        // handle the multi character opt
        }else
        {{
            __CLR5_1_1u6u6mxfs93y2.R.inc(1099);for (char ch : opt.toCharArray())
            {{
                __CLR5_1_1u6u6mxfs93y2.R.inc(1100);if ((((!isValidChar(ch))&&(__CLR5_1_1u6u6mxfs93y2.R.iget(1101)!=0|true))||(__CLR5_1_1u6u6mxfs93y2.R.iget(1102)==0&false)))
                {{
                    __CLR5_1_1u6u6mxfs93y2.R.inc(1103);throw new IllegalArgumentException("The option '" + opt + "' contains an illegal "
                                                       + "character : '" + ch + "'");
                }
            }}
        }}
    }}finally{__CLR5_1_1u6u6mxfs93y2.R.flushNeeded();}}

    /**
     * Returns whether the specified character is a valid Option.
     *
     * @param c the option to validate
     * @return true if <code>c</code> is a letter, '?' or '@', otherwise false.
     */
    private static boolean isValidOpt(char c)
    {try{__CLR5_1_1u6u6mxfs93y2.R.inc(1104);
        __CLR5_1_1u6u6mxfs93y2.R.inc(1105);return isValidChar(c) || c == '?' || c == '@';
    }finally{__CLR5_1_1u6u6mxfs93y2.R.flushNeeded();}}

    /**
     * Returns whether the specified character is a valid character.
     *
     * @param c the character to validate
     * @return true if <code>c</code> is a letter.
     */
    private static boolean isValidChar(char c)
    {try{__CLR5_1_1u6u6mxfs93y2.R.inc(1106);
        __CLR5_1_1u6u6mxfs93y2.R.inc(1107);return Character.isJavaIdentifierPart(c);
    }finally{__CLR5_1_1u6u6mxfs93y2.R.flushNeeded();}}
}
