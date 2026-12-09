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

package org.apache.commons.cli.bug;

import static org.junit.Assert.assertEquals;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.OptionBuilder;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.PosixParser;
import org.junit.Before;
import org.junit.Test;

/**
 * http://issues.apache.org/jira/browse/CLI-148
 */
@SuppressWarnings("deprecation") // tests some deprecated classes
public class BugCLI148Test
{static class __CLR5_1_12jo2jomxfoy2s3{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,3314,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;    
    private Options options;

    @Before
    public void setUp() throws Exception
    {try{__CLR5_1_12jo2jomxfoy2s3.R.inc(3300);
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3301);options = new Options();
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3302);options.addOption(OptionBuilder.hasArg().create('t'));
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3303);options.addOption(OptionBuilder.hasArg().create('s'));
    }finally{__CLR5_1_12jo2jomxfoy2s3.R.flushNeeded();}}

    @Test
    public void testWorkaround1() throws Exception
    {__CLR5_1_12jo2jomxfoy2s3.R.globalSliceStart(getClass().getName(),3304);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1emqdx42js();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12jo2jomxfoy2s3.R.rethrow($CLV_t2$);}finally{__CLR5_1_12jo2jomxfoy2s3.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI148Test.testWorkaround1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3304,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1emqdx42js() throws Exception{try{__CLR5_1_12jo2jomxfoy2s3.R.inc(3304);
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3305);CommandLineParser parser = new PosixParser();
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3306);String[] args = new String[]{ "-t-something" };

        __CLR5_1_12jo2jomxfoy2s3.R.inc(3307);CommandLine commandLine = parser.parse(options, args);
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3308);assertEquals("-something", commandLine.getOptionValue('t'));
    }finally{__CLR5_1_12jo2jomxfoy2s3.R.flushNeeded();}}

    @Test
    public void testWorkaround2() throws Exception
    {__CLR5_1_12jo2jomxfoy2s3.R.globalSliceStart(getClass().getName(),3309);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bdqf4n2jx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12jo2jomxfoy2s3.R.rethrow($CLV_t2$);}finally{__CLR5_1_12jo2jomxfoy2s3.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI148Test.testWorkaround2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3309,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bdqf4n2jx() throws Exception{try{__CLR5_1_12jo2jomxfoy2s3.R.inc(3309);
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3310);CommandLineParser parser = new PosixParser();
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3311);String[] args = new String[]{ "-t", "\"-something\"" };

        __CLR5_1_12jo2jomxfoy2s3.R.inc(3312);CommandLine commandLine = parser.parse(options, args);
        __CLR5_1_12jo2jomxfoy2s3.R.inc(3313);assertEquals("-something", commandLine.getOptionValue('t'));
    }finally{__CLR5_1_12jo2jomxfoy2s3.R.flushNeeded();}}
}
