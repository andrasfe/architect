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

import java.util.Collection;
import java.util.Iterator;

/**
 * Exception thrown when an option can't be identified from a partial name.
 * 
 * @version $Id: AmbiguousOptionException.java 1669814 2015-03-28 18:09:26Z britter $
 * @since 1.3
 */
public class AmbiguousOptionException extends UnrecognizedOptionException
{public static class __CLR5_1_1aamxfoy2dx{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,32,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /**
     * This exception {@code serialVersionUID}.
     */
    private static final long serialVersionUID = 5829816121277947229L;

    /** The list of options matching the partial name specified */
    private final Collection<String> matchingOptions;

    /**
     * Constructs a new AmbiguousOptionException.
     *
     * @param option          the partial option name
     * @param matchingOptions the options matching the name
     */
    public AmbiguousOptionException(String option, Collection<String> matchingOptions)
    {
        super(createMessage(option, matchingOptions), option);__CLR5_1_1aamxfoy2dx.R.inc(11);try{__CLR5_1_1aamxfoy2dx.R.inc(10);
        __CLR5_1_1aamxfoy2dx.R.inc(12);this.matchingOptions = matchingOptions;
    }finally{__CLR5_1_1aamxfoy2dx.R.flushNeeded();}}

    /**
     * Returns the options matching the partial name.
     * @return a collection of options matching the name
     */
    public Collection<String> getMatchingOptions()
    {try{__CLR5_1_1aamxfoy2dx.R.inc(13);
        __CLR5_1_1aamxfoy2dx.R.inc(14);return matchingOptions;
    }finally{__CLR5_1_1aamxfoy2dx.R.flushNeeded();}}

    /**
     * Build the exception message from the specified list of options.
     * 
     * @param option
     * @param matchingOptions
     * @return
     */
    private static String createMessage(String option, Collection<String> matchingOptions)
    {try{__CLR5_1_1aamxfoy2dx.R.inc(15);
        __CLR5_1_1aamxfoy2dx.R.inc(16);StringBuilder buf = new StringBuilder("Ambiguous option: '");
        __CLR5_1_1aamxfoy2dx.R.inc(17);buf.append(option);
        __CLR5_1_1aamxfoy2dx.R.inc(18);buf.append("'  (could be: ");

        __CLR5_1_1aamxfoy2dx.R.inc(19);Iterator<String> it = matchingOptions.iterator();
        __CLR5_1_1aamxfoy2dx.R.inc(20);while ((((it.hasNext())&&(__CLR5_1_1aamxfoy2dx.R.iget(21)!=0|true))||(__CLR5_1_1aamxfoy2dx.R.iget(22)==0&false)))
        {{
            __CLR5_1_1aamxfoy2dx.R.inc(23);buf.append("'");
            __CLR5_1_1aamxfoy2dx.R.inc(24);buf.append(it.next());
            __CLR5_1_1aamxfoy2dx.R.inc(25);buf.append("'");
            __CLR5_1_1aamxfoy2dx.R.inc(26);if ((((it.hasNext())&&(__CLR5_1_1aamxfoy2dx.R.iget(27)!=0|true))||(__CLR5_1_1aamxfoy2dx.R.iget(28)==0&false)))
            {{
                __CLR5_1_1aamxfoy2dx.R.inc(29);buf.append(", ");
            }
        }}
        }__CLR5_1_1aamxfoy2dx.R.inc(30);buf.append(")");

        __CLR5_1_1aamxfoy2dx.R.inc(31);return buf.toString();
    }finally{__CLR5_1_1aamxfoy2dx.R.flushNeeded();}}
}
