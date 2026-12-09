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

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Test for CLI-265.
 * <p>
 * The issue is that a short option with an optional value will use whatever comes next as value.
 */
public class BugCLI265Test {static class __CLR5_1_12nl2nlmxfs948n{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,3467,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;

    private DefaultParser parser;
    private Options options;

    @Before
    public void setUp() throws Exception {try{__CLR5_1_12nl2nlmxfs948n.R.inc(3441);
        __CLR5_1_12nl2nlmxfs948n.R.inc(3442);parser = new DefaultParser();

        __CLR5_1_12nl2nlmxfs948n.R.inc(3443);Option optionT1 = Option.builder("t1").hasArg().numberOfArgs(1).optionalArg(true).argName("t1_path").build();
        __CLR5_1_12nl2nlmxfs948n.R.inc(3444);Option optionA = Option.builder("a").hasArg(false).build();
        __CLR5_1_12nl2nlmxfs948n.R.inc(3445);Option optionB = Option.builder("b").hasArg(false).build();
        __CLR5_1_12nl2nlmxfs948n.R.inc(3446);Option optionLast = Option.builder("last").hasArg(false).build();

        __CLR5_1_12nl2nlmxfs948n.R.inc(3447);options = new Options().addOption(optionT1).addOption(optionA).addOption(optionB).addOption(optionLast);
    }finally{__CLR5_1_12nl2nlmxfs948n.R.flushNeeded();}}

    @Test
    public void shouldParseShortOptionWithValue() throws Exception {__CLR5_1_12nl2nlmxfs948n.R.globalSliceStart(getClass().getName(),3448);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ucb4td2ns();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12nl2nlmxfs948n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12nl2nlmxfs948n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI265Test.shouldParseShortOptionWithValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3448,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ucb4td2ns() throws Exception{try{__CLR5_1_12nl2nlmxfs948n.R.inc(3448);
        __CLR5_1_12nl2nlmxfs948n.R.inc(3449);String[] shortOptionWithValue = new String[]{"-t1", "path/to/my/db"};

        __CLR5_1_12nl2nlmxfs948n.R.inc(3450);final CommandLine commandLine = parser.parse(options, shortOptionWithValue);

        __CLR5_1_12nl2nlmxfs948n.R.inc(3451);assertEquals("path/to/my/db", commandLine.getOptionValue("t1"));
        __CLR5_1_12nl2nlmxfs948n.R.inc(3452);assertFalse(commandLine.hasOption("last"));
    }finally{__CLR5_1_12nl2nlmxfs948n.R.flushNeeded();}}

    @Test
    public void shouldParseShortOptionWithoutValue() throws Exception {__CLR5_1_12nl2nlmxfs948n.R.globalSliceStart(getClass().getName(),3453);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1j2ul412nx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12nl2nlmxfs948n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12nl2nlmxfs948n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI265Test.shouldParseShortOptionWithoutValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3453,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1j2ul412nx() throws Exception{try{__CLR5_1_12nl2nlmxfs948n.R.inc(3453);
        __CLR5_1_12nl2nlmxfs948n.R.inc(3454);String[] twoShortOptions = new String[]{"-t1", "-last"};

        __CLR5_1_12nl2nlmxfs948n.R.inc(3455);final CommandLine commandLine = parser.parse(options, twoShortOptions);

        __CLR5_1_12nl2nlmxfs948n.R.inc(3456);assertTrue(commandLine.hasOption("t1"));
        __CLR5_1_12nl2nlmxfs948n.R.inc(3457);assertNotEquals("Second option has been used as value for first option", "-last", commandLine.getOptionValue("t1"));
        __CLR5_1_12nl2nlmxfs948n.R.inc(3458);assertTrue("Second option has not been detected", commandLine.hasOption("last"));
    }finally{__CLR5_1_12nl2nlmxfs948n.R.flushNeeded();}}

    @Test
    public void shouldParseConcatenatedShortOptions() throws Exception {__CLR5_1_12nl2nlmxfs948n.R.globalSliceStart(getClass().getName(),3459);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1lbmxs82o3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12nl2nlmxfs948n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12nl2nlmxfs948n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI265Test.shouldParseConcatenatedShortOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3459,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1lbmxs82o3() throws Exception{try{__CLR5_1_12nl2nlmxfs948n.R.inc(3459);
        __CLR5_1_12nl2nlmxfs948n.R.inc(3460);String[] concatenatedShortOptions = new String[] { "-t1", "-ab" };

        __CLR5_1_12nl2nlmxfs948n.R.inc(3461);final CommandLine commandLine = parser.parse(options, concatenatedShortOptions);

        __CLR5_1_12nl2nlmxfs948n.R.inc(3462);assertTrue(commandLine.hasOption("t1"));
        __CLR5_1_12nl2nlmxfs948n.R.inc(3463);assertNull(commandLine.getOptionValue("t1"));
        __CLR5_1_12nl2nlmxfs948n.R.inc(3464);assertTrue(commandLine.hasOption("a"));
        __CLR5_1_12nl2nlmxfs948n.R.inc(3465);assertTrue(commandLine.hasOption("b"));
        __CLR5_1_12nl2nlmxfs948n.R.inc(3466);assertFalse(commandLine.hasOption("last"));
    }finally{__CLR5_1_12nl2nlmxfs948n.R.flushNeeded();}}
}
