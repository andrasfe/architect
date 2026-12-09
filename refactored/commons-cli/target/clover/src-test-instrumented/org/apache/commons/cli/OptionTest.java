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

package org.apache.commons.cli;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OptionTest
{static class __CLR5_1_11rw1rwmxfoy2p0{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,2396,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private static class TestOption extends Option
    {
        private static final long serialVersionUID = 1L;

        public TestOption(String opt, boolean hasArg, String description) throws IllegalArgumentException
        {
            super(opt, hasArg, description);__CLR5_1_11rw1rwmxfoy2p0.R.inc(2301);try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2300);
        }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

        @Override
        public boolean addValue(String value)
        {try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2302);
            __CLR5_1_11rw1rwmxfoy2p0.R.inc(2303);addValueForProcessing(value);
            __CLR5_1_11rw1rwmxfoy2p0.R.inc(2304);return true;
        }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}
    }

    @Test
    public void testClear()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2305);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jlyl6q1s1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testClear",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2305,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jlyl6q1s1(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2305);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2306);TestOption option = new TestOption("x", true, "");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2307);assertEquals(0, option.getValuesList().size());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2308);option.addValue("a");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2309);assertEquals(1, option.getValuesList().size());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2310);option.clearValues();
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2311);assertEquals(0, option.getValuesList().size());
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

    // See http://issues.apache.org/jira/browse/CLI-21
    @Test
    public void testClone()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2312);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1csyejy1s8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testClone",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2312,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1csyejy1s8(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2312);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2313);TestOption a = new TestOption("a", true, "");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2314);TestOption b = (TestOption) a.clone();
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2315);assertEquals(a, b);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2316);assertNotSame(a, b);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2317);a.setDescription("a");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2318);assertEquals("", b.getDescription());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2319);b.setArgs(2);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2320);b.addValue("b1");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2321);b.addValue("b2");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2322);assertEquals(1, a.getArgs());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2323);assertEquals(0, a.getValuesList().size());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2324);assertEquals(2, b.getValues().length);
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

    private static class DefaultOption extends Option
    {
        private static final long serialVersionUID = 1L;

        private final String defaultValue;

        public DefaultOption(String opt, String description, String defaultValue) throws IllegalArgumentException
        {
            super(opt, true, description);__CLR5_1_11rw1rwmxfoy2p0.R.inc(2326);try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2325);
            __CLR5_1_11rw1rwmxfoy2p0.R.inc(2327);this.defaultValue = defaultValue;
        }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

        @Override
        public String getValue()
        {try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2328);
            __CLR5_1_11rw1rwmxfoy2p0.R.inc(2329);return (((super.getValue() != null )&&(__CLR5_1_11rw1rwmxfoy2p0.R.iget(2330)!=0|true))||(__CLR5_1_11rw1rwmxfoy2p0.R.iget(2331)==0&false))? super.getValue() : defaultValue;
        }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}
    }

    @Test
    public void testSubclass()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2332);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ydjpip1ss();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testSubclass",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2332,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ydjpip1ss(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2332);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2333);Option option = new DefaultOption("f", "file", "myfile.txt");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2334);Option clone = (Option) option.clone();
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2335);assertEquals("myfile.txt", clone.getValue());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2336);assertEquals(DefaultOption.class, clone.getClass());
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

    @Test
    public void testHasArgName()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2337);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1enptpc1sx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testHasArgName",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2337,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1enptpc1sx(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2337);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2338);Option option = new Option("f", null);

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2339);option.setArgName(null);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2340);assertFalse(option.hasArgName());

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2341);option.setArgName("");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2342);assertFalse(option.hasArgName());

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2343);option.setArgName("file");
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2344);assertTrue(option.hasArgName());
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

    @Test
    public void testHasArgs()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2345);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1om7b1w1t5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testHasArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2345,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1om7b1w1t5(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2345);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2346);Option option = new Option("f", null);

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2347);option.setArgs(0);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2348);assertFalse(option.hasArgs());

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2349);option.setArgs(1);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2350);assertFalse(option.hasArgs());

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2351);option.setArgs(10);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2352);assertTrue(option.hasArgs());

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2353);option.setArgs(Option.UNLIMITED_VALUES);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2354);assertTrue(option.hasArgs());

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2355);option.setArgs(Option.UNINITIALIZED);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2356);assertFalse(option.hasArgs());
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

    @Test
    public void testGetValue()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2357);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qcksmk1th();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testGetValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2357,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qcksmk1th(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2357);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2358);Option option = new Option("f", null);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2359);option.setArgs(Option.UNLIMITED_VALUES);

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2360);assertEquals("default", option.getValue("default"));
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2361);assertEquals(null, option.getValue(0));

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2362);option.addValueForProcessing("foo");
        
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2363);assertEquals("foo", option.getValue());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2364);assertEquals("foo", option.getValue(0));
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2365);assertEquals("foo", option.getValue("default"));
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}
    
    @Test
    public void testBuilderMethods()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2366);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bt2o0g1tq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderMethods",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2366,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bt2o0g1tq(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2366);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2367);char defaultSeparator = (char) 0;

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2368);checkOption(Option.builder("a").desc("desc").build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2369);checkOption(Option.builder("a").desc("desc").build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2370);checkOption(Option.builder("a").desc("desc").longOpt("aaa").build(),
            "a", "desc", "aaa", Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2371);checkOption(Option.builder("a").desc("desc").hasArg(true).build(),
            "a", "desc", null, 1, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2372);checkOption(Option.builder("a").desc("desc").hasArg(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2373);checkOption(Option.builder("a").desc("desc").hasArg(true).build(),
            "a", "desc", null, 1, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2374);checkOption(Option.builder("a").desc("desc").numberOfArgs(3).build(),
            "a", "desc", null, 3, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2375);checkOption(Option.builder("a").desc("desc").required(true).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, true, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2376);checkOption(Option.builder("a").desc("desc").required(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2377);checkOption(Option.builder("a").desc("desc").argName("arg1").build(),
            "a", "desc", null, Option.UNINITIALIZED, "arg1", false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2378);checkOption(Option.builder("a").desc("desc").optionalArg(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2379);checkOption(Option.builder("a").desc("desc").optionalArg(true).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, true, defaultSeparator, String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2380);checkOption(Option.builder("a").desc("desc").valueSeparator(':').build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, ':', String.class);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2381);checkOption(Option.builder("a").desc("desc").type(Integer.class).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, Integer.class);
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}
    
    @Test(expected=IllegalArgumentException.class)
    public void testBuilderInsufficientParams1()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2382);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jmv7yy1u6();$CLV_p$=0;$CLV_t$=new java.lang.RuntimeException(new String(new char[] {69,120,112,101,99,116,101,100,32,111,110,101,32,111,102,32,116,104,101,32,102,111,108,108,111,119,105,110,103,32,101,120,99,101,112,116,105,111,110,115,32,116,111,32,98,101,32,116,104,114,111,119,110,32,102,114,111,109,32,116,101,115,116,32,109,101,116,104,111,100,32,116,101,115,116,66,117,105,108,100,101,114,73,110,115,117,102,102,105,99,105,101,110,116,80,97,114,97,109,115,49,58,32,91,73,108,108,101,103,97,108,65,114,103,117,109,101,110,116,69,120,99,101,112,116,105,111,110,93,}));}catch(java.lang.Throwable $CLV_t2$){if($CLV_t2$ instanceof IllegalArgumentException){$CLV_p$=1;$CLV_t$=null;}else{$CLV_p$=0;$CLV_t$=$CLV_t2$;}if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderInsufficientParams1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2382,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jmv7yy1u6(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2382);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2383);Option.builder().desc("desc").build();
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

    @Test(expected=IllegalArgumentException.class)
    public void testBuilderInsufficientParams2()
    {__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceStart(getClass().getName(),2384);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1gdv96h1u8();$CLV_p$=0;$CLV_t$=new java.lang.RuntimeException(new String(new char[] {69,120,112,101,99,116,101,100,32,111,110,101,32,111,102,32,116,104,101,32,102,111,108,108,111,119,105,110,103,32,101,120,99,101,112,116,105,111,110,115,32,116,111,32,98,101,32,116,104,114,111,119,110,32,102,114,111,109,32,116,101,115,116,32,109,101,116,104,111,100,32,116,101,115,116,66,117,105,108,100,101,114,73,110,115,117,102,102,105,99,105,101,110,116,80,97,114,97,109,115,50,58,32,91,73,108,108,101,103,97,108,65,114,103,117,109,101,110,116,69,120,99,101,112,116,105,111,110,93,}));}catch(java.lang.Throwable $CLV_t2$){if($CLV_t2$ instanceof IllegalArgumentException){$CLV_p$=1;$CLV_t$=null;}else{$CLV_p$=0;$CLV_t$=$CLV_t2$;}if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rw1rwmxfoy2p0.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rw1rwmxfoy2p0.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderInsufficientParams2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2384,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1gdv96h1u8(){try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2384);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2385);Option.builder(null).desc("desc").build();
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}

    private static void checkOption(Option option, String opt, String description, String longOpt, int numArgs,
                                    String argName,  boolean required, boolean optionalArg,
                                    char valueSeparator, Class<?> cls)
    {try{__CLR5_1_11rw1rwmxfoy2p0.R.inc(2386);
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2387);assertEquals(opt, option.getOpt());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2388);assertEquals(description, option.getDescription());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2389);assertEquals(longOpt, option.getLongOpt());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2390);assertEquals(numArgs, option.getArgs());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2391);assertEquals(argName, option.getArgName());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2392);assertEquals(required, option.isRequired());

        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2393);assertEquals(optionalArg, option.hasOptionalArg());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2394);assertEquals(valueSeparator, option.getValueSeparator());
        __CLR5_1_11rw1rwmxfoy2p0.R.inc(2395);assertEquals(cls,  option.getType());
    }finally{__CLR5_1_11rw1rwmxfoy2p0.R.flushNeeded();}}
    
}
