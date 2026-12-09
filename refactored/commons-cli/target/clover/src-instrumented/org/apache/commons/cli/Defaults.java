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

import java.util.Properties;

/**
 * The rule both parsers follow for a default given as a property: which option it names, and
 * whether it applies.
 */
final class Defaults {public static class __CLR5_1_19595mxfs93vd{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,345,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Defaults() {try{__CLR5_1_19595mxfs93vd.R.inc(329);
    }finally{__CLR5_1_19595mxfs93vd.R.flushNeeded();}}

    /**
     * The option the property names, when its default applies; null when the command line
     * already has it, another option of its group was chosen, or it takes no value and the
     * property's value is not yes, true or 1 (ignoring case).
     *
     * @throws UnrecognizedOptionException when no option has that name
     */
    static Option pick(final Options options, final CommandLine cmd, final Properties properties, final String name)
            throws UnrecognizedOptionException {try{__CLR5_1_19595mxfs93vd.R.inc(330);
        __CLR5_1_19595mxfs93vd.R.inc(331);final Option option = options.getOption(name);
        __CLR5_1_19595mxfs93vd.R.inc(332);if ((((option == null)&&(__CLR5_1_19595mxfs93vd.R.iget(333)!=0|true))||(__CLR5_1_19595mxfs93vd.R.iget(334)==0&false))) {{
            __CLR5_1_19595mxfs93vd.R.inc(335);throw new UnrecognizedOptionException("Default option wasn't defined", name);
        }
        }__CLR5_1_19595mxfs93vd.R.inc(336);final OptionGroup group = options.getOptionGroup(option);
        __CLR5_1_19595mxfs93vd.R.inc(337);if ((((cmd.hasOption(name) || group != null && group.getSelected() != null)&&(__CLR5_1_19595mxfs93vd.R.iget(338)!=0|true))||(__CLR5_1_19595mxfs93vd.R.iget(339)==0&false))) {{
            __CLR5_1_19595mxfs93vd.R.inc(340);return null;
        }
        }__CLR5_1_19595mxfs93vd.R.inc(341);final String value = properties.getProperty(name);
        __CLR5_1_19595mxfs93vd.R.inc(342);return (((option.hasArg() || "yes".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value)
                || "1".equalsIgnoreCase(value) )&&(__CLR5_1_19595mxfs93vd.R.iget(343)!=0|true))||(__CLR5_1_19595mxfs93vd.R.iget(344)==0&false))? option : null;
    }finally{__CLR5_1_19595mxfs93vd.R.flushNeeded();}}
}
