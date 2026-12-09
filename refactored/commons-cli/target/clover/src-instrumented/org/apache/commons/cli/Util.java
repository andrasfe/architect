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
 * Contains useful helper methods for classes within this package.
 *
 * @version $Id: Util.java 1443102 2013-02-06 18:12:16Z tn $
 */
final class Util
{public static class __CLR5_1_115z15zmxfoy2jv{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,1532,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /**
     * Remove the hyphens from the beginning of <code>str</code> and
     * return the new String.
     *
     * @param str The string from which the hyphens should be removed.
     *
     * @return the new String.
     */
    static String stripLeadingHyphens(String str)
    {try{__CLR5_1_115z15zmxfoy2jv.R.inc(1511);
        __CLR5_1_115z15zmxfoy2jv.R.inc(1512);if ((((str == null)&&(__CLR5_1_115z15zmxfoy2jv.R.iget(1513)!=0|true))||(__CLR5_1_115z15zmxfoy2jv.R.iget(1514)==0&false)))
        {{
            __CLR5_1_115z15zmxfoy2jv.R.inc(1515);return null;
        }
        }__CLR5_1_115z15zmxfoy2jv.R.inc(1516);if ((((str.startsWith("--"))&&(__CLR5_1_115z15zmxfoy2jv.R.iget(1517)!=0|true))||(__CLR5_1_115z15zmxfoy2jv.R.iget(1518)==0&false)))
        {{
            __CLR5_1_115z15zmxfoy2jv.R.inc(1519);return str.substring(2, str.length());
        }
        }else {__CLR5_1_115z15zmxfoy2jv.R.inc(1520);if ((((str.startsWith("-"))&&(__CLR5_1_115z15zmxfoy2jv.R.iget(1521)!=0|true))||(__CLR5_1_115z15zmxfoy2jv.R.iget(1522)==0&false)))
        {{
            __CLR5_1_115z15zmxfoy2jv.R.inc(1523);return str.substring(1, str.length());
        }

        }}__CLR5_1_115z15zmxfoy2jv.R.inc(1524);return str;
    }finally{__CLR5_1_115z15zmxfoy2jv.R.flushNeeded();}}

    /**
     * Remove the leading and trailing quotes from <code>str</code>.
     * E.g. if str is '"one two"', then 'one two' is returned.
     *
     * @param str The string from which the leading and trailing quotes
     * should be removed.
     *
     * @return The string without the leading and trailing quotes.
     */
    static String stripLeadingAndTrailingQuotes(String str)
    {try{__CLR5_1_115z15zmxfoy2jv.R.inc(1525);
        __CLR5_1_115z15zmxfoy2jv.R.inc(1526);int length = str.length();
        __CLR5_1_115z15zmxfoy2jv.R.inc(1527);if ((((length > 1 && str.startsWith("\"") && str.endsWith("\"") && str.substring(1, length - 1).indexOf('"') == -1)&&(__CLR5_1_115z15zmxfoy2jv.R.iget(1528)!=0|true))||(__CLR5_1_115z15zmxfoy2jv.R.iget(1529)==0&false)))
        {{
            __CLR5_1_115z15zmxfoy2jv.R.inc(1530);str = str.substring(1, length - 1);
        }
        
        }__CLR5_1_115z15zmxfoy2jv.R.inc(1531);return str;
    }finally{__CLR5_1_115z15zmxfoy2jv.R.flushNeeded();}}
}
