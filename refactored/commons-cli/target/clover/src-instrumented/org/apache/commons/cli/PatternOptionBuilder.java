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

import java.io.File;
import java.io.FileInputStream;
import java.net.URL;
import java.util.Date;

/**
 * <p>Allows Options to be created from a single String.
 * The pattern contains various single character flags and via
 * an optional punctuation character, their expected type.
 * </p>
 * 
 * <table border="1">
 *   <caption>Overview of PatternOptionBuilder patterns</caption>
 *   <tr><td>a</td><td>-a flag</td></tr>
 *   <tr><td>b@</td><td>-b [classname]</td></tr>
 *   <tr><td>c&gt;</td><td>-c [filename]</td></tr>
 *   <tr><td>d+</td><td>-d [classname] (creates object via empty constructor)</td></tr>
 *   <tr><td>e%</td><td>-e [number] (creates Double/Long instance depending on existing of a '.')</td></tr>
 *   <tr><td>f/</td><td>-f [url]</td></tr>
 *   <tr><td>g:</td><td>-g [string]</td></tr>
 * </table>
 * 
 * <p>
 * For example, the following allows command line flags of '-v -p string-value -f /dir/file'.
 * The exclamation mark precede a mandatory option.
 * </p>
 *
 * <pre>
 *     Options options = PatternOptionBuilder.parsePattern("vp:!f/");
 * </pre>
 *
 * <p>
 * TODO: These need to break out to OptionType and also to be pluggable.
 * </p>
 *
 * @version $Id: PatternOptionBuilder.java 1677406 2015-05-03 14:27:31Z britter $
 */
public class PatternOptionBuilder
{public static class __CLR5_1_1100100mxfs93yv{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,1337,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** String class */
    public static final Class<String> STRING_VALUE = String.class;

    /** Object class */
    public static final Class<Object> OBJECT_VALUE = Object.class;

    /** Number class */
    public static final Class<Number> NUMBER_VALUE = Number.class;

    /** Date class */
    public static final Class<Date> DATE_VALUE = Date.class;

    /** Class class */
    public static final Class<?> CLASS_VALUE = Class.class;

    /// can we do this one??
    // is meant to check that the file exists, else it errors.
    // ie) it's for reading not writing.

    /** FileInputStream class */
    public static final Class<FileInputStream> EXISTING_FILE_VALUE = FileInputStream.class;

    /** File class */
    public static final Class<File> FILE_VALUE = File.class;

    /** File array class */
    public static final Class<File[]> FILES_VALUE = File[].class;

    /** URL class */
    public static final Class<URL> URL_VALUE = URL.class;

    /** The codes that stand for a type, in the order of {@link #TYPES}; '!' marks a required option. */
    private static final String CODES = "@:%+#<>*/";

    private static final Class<?>[] TYPES = {
        OBJECT_VALUE, STRING_VALUE, NUMBER_VALUE, CLASS_VALUE, DATE_VALUE,
        EXISTING_FILE_VALUE, FILE_VALUE, FILES_VALUE, URL_VALUE,
    };

    /**
     * Retrieve the class that <code>ch</code> represents.
     *
     * @param ch the specified character
     * @return The class that <code>ch</code> represents
     */
    public static Object getValueClass(char ch)
    {try{__CLR5_1_1100100mxfs93yv.R.inc(1296);
        __CLR5_1_1100100mxfs93yv.R.inc(1297);final int i = CODES.indexOf(ch);
        __CLR5_1_1100100mxfs93yv.R.inc(1298);return (((i < 0 )&&(__CLR5_1_1100100mxfs93yv.R.iget(1299)!=0|true))||(__CLR5_1_1100100mxfs93yv.R.iget(1300)==0&false))? null : TYPES[i];
    }finally{__CLR5_1_1100100mxfs93yv.R.flushNeeded();}}

    /**
     * Returns whether <code>ch</code> is a value code, i.e.
     * whether it represents a class in a pattern.
     *
     * @param ch the specified character
     * @return true if <code>ch</code> is a value code, otherwise false.
     */
    public static boolean isValueCode(char ch)
    {try{__CLR5_1_1100100mxfs93yv.R.inc(1301);
        __CLR5_1_1100100mxfs93yv.R.inc(1302);return ch == '!' || CODES.indexOf(ch) >= 0;
    }finally{__CLR5_1_1100100mxfs93yv.R.flushNeeded();}}

    /**
     * Returns the {@link Options} instance represented by <code>pattern</code>.
     *
     * @param pattern the pattern string
     * @return The {@link Options} instance
     */
    public static Options parsePattern(String pattern)
    {try{__CLR5_1_1100100mxfs93yv.R.inc(1303);
        __CLR5_1_1100100mxfs93yv.R.inc(1304);final Options options = new Options();
        __CLR5_1_1100100mxfs93yv.R.inc(1305);char opt = ' ';
        __CLR5_1_1100100mxfs93yv.R.inc(1306);boolean required = false;
        __CLR5_1_1100100mxfs93yv.R.inc(1307);Class<?> type = null;
        // a character that is not a code names the next option; the codes after it describe it
        __CLR5_1_1100100mxfs93yv.R.inc(1308);for (int i = 0; (((i < pattern.length())&&(__CLR5_1_1100100mxfs93yv.R.iget(1309)!=0|true))||(__CLR5_1_1100100mxfs93yv.R.iget(1310)==0&false)); i++)
        {{
            __CLR5_1_1100100mxfs93yv.R.inc(1311);final char ch = pattern.charAt(i);
            __CLR5_1_1100100mxfs93yv.R.inc(1312);if ((((!isValueCode(ch))&&(__CLR5_1_1100100mxfs93yv.R.iget(1313)!=0|true))||(__CLR5_1_1100100mxfs93yv.R.iget(1314)==0&false)))
            {{
                // codes before the first name describe that first option
                __CLR5_1_1100100mxfs93yv.R.inc(1315);if ((((opt != ' ')&&(__CLR5_1_1100100mxfs93yv.R.iget(1316)!=0|true))||(__CLR5_1_1100100mxfs93yv.R.iget(1317)==0&false)))
                {{
                    __CLR5_1_1100100mxfs93yv.R.inc(1318);options.addOption(option(opt, required, type));
                    __CLR5_1_1100100mxfs93yv.R.inc(1319);required = false;
                    __CLR5_1_1100100mxfs93yv.R.inc(1320);type = null;
                }
                }__CLR5_1_1100100mxfs93yv.R.inc(1321);opt = ch;
            }
            }else {__CLR5_1_1100100mxfs93yv.R.inc(1322);if ((((ch == '!')&&(__CLR5_1_1100100mxfs93yv.R.iget(1323)!=0|true))||(__CLR5_1_1100100mxfs93yv.R.iget(1324)==0&false)))
            {{
                __CLR5_1_1100100mxfs93yv.R.inc(1325);required = true;
            }
            }else
            {{
                __CLR5_1_1100100mxfs93yv.R.inc(1326);type = (Class<?>) getValueClass(ch);
            }
        }}}
        }__CLR5_1_1100100mxfs93yv.R.inc(1327);if ((((opt != ' ')&&(__CLR5_1_1100100mxfs93yv.R.iget(1328)!=0|true))||(__CLR5_1_1100100mxfs93yv.R.iget(1329)==0&false)))
        {{
            __CLR5_1_1100100mxfs93yv.R.inc(1330);options.addOption(option(opt, required, type));
        }
        }__CLR5_1_1100100mxfs93yv.R.inc(1331);return options;
    }finally{__CLR5_1_1100100mxfs93yv.R.flushNeeded();}}

    /** The option a pattern describes: a value when it has a type. */
    private static Option option(final char opt, final boolean required, final Class<?> type)
    {try{__CLR5_1_1100100mxfs93yv.R.inc(1332);
        __CLR5_1_1100100mxfs93yv.R.inc(1333);final Option option = new Option(String.valueOf(opt), null, type != null, null);
        __CLR5_1_1100100mxfs93yv.R.inc(1334);option.setRequired(required);
        __CLR5_1_1100100mxfs93yv.R.inc(1335);option.setType(type);
        __CLR5_1_1100100mxfs93yv.R.inc(1336);return option;
    }finally{__CLR5_1_1100100mxfs93yv.R.flushNeeded();}}
}
