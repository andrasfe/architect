/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ *//*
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

package org.apache.commons.cli.bug;

import org.apache.commons.cli.AmbiguousOptionException;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.junit.Test;

public class BugCLI252Test {static class __CLR5_1_12nc2ncmxfs948i{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,3441,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;

    @Test
    public void testExactOptionNameMatch() throws ParseException {__CLR5_1_12nc2ncmxfs948i.R.globalSliceStart(getClass().getName(),3432);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nsmyo12nc();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12nc2ncmxfs948i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12nc2ncmxfs948i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI252Test.testExactOptionNameMatch",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3432,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nsmyo12nc() throws ParseException{try{__CLR5_1_12nc2ncmxfs948i.R.inc(3432);
        __CLR5_1_12nc2ncmxfs948i.R.inc(3433);new DefaultParser().parse(getOptions(), new String[]{"--prefix"});
    }finally{__CLR5_1_12nc2ncmxfs948i.R.flushNeeded();}}

    @Test(expected = AmbiguousOptionException.class)
    public void testAmbiquousOptionName() throws ParseException {__CLR5_1_12nc2ncmxfs948i.R.globalSliceStart(getClass().getName(),3434);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wxvcgl2ne();$CLV_p$=0;$CLV_t$=new java.lang.RuntimeException(new String(new char[] {69,120,112,101,99,116,101,100,32,111,110,101,32,111,102,32,116,104,101,32,102,111,108,108,111,119,105,110,103,32,101,120,99,101,112,116,105,111,110,115,32,116,111,32,98,101,32,116,104,114,111,119,110,32,102,114,111,109,32,116,101,115,116,32,109,101,116,104,111,100,32,116,101,115,116,65,109,98,105,113,117,111,117,115,79,112,116,105,111,110,78,97,109,101,58,32,91,65,109,98,105,103,117,111,117,115,79,112,116,105,111,110,69,120,99,101,112,116,105,111,110,93,}));}catch(java.lang.Throwable $CLV_t2$){if($CLV_t2$ instanceof AmbiguousOptionException){$CLV_p$=1;$CLV_t$=null;}else{$CLV_p$=0;$CLV_t$=$CLV_t2$;}if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12nc2ncmxfs948i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12nc2ncmxfs948i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI252Test.testAmbiquousOptionName",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3434,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wxvcgl2ne() throws ParseException{try{__CLR5_1_12nc2ncmxfs948i.R.inc(3434);
        __CLR5_1_12nc2ncmxfs948i.R.inc(3435);new DefaultParser().parse(getOptions(), new String[]{"--pref"});
    }finally{__CLR5_1_12nc2ncmxfs948i.R.flushNeeded();}}

    private Options getOptions() {try{__CLR5_1_12nc2ncmxfs948i.R.inc(3436);
        __CLR5_1_12nc2ncmxfs948i.R.inc(3437);Options options = new Options();
        __CLR5_1_12nc2ncmxfs948i.R.inc(3438);options.addOption(Option.builder().longOpt("prefix").build());
        __CLR5_1_12nc2ncmxfs948i.R.inc(3439);options.addOption(Option.builder().longOpt("prefixplusplus").build());
        __CLR5_1_12nc2ncmxfs948i.R.inc(3440);return options;
    }finally{__CLR5_1_12nc2ncmxfs948i.R.flushNeeded();}}

}
