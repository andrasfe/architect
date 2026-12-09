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
{static class __CLR5_1_11sw1swmxfoju6b{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,2432,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private static class TestOption extends Option
    {
        private static final long serialVersionUID = 1L;

        public TestOption(String opt, boolean hasArg, String description) throws IllegalArgumentException
        {
            super(opt, hasArg, description);__CLR5_1_11sw1swmxfoju6b.R.inc(2337);try{__CLR5_1_11sw1swmxfoju6b.R.inc(2336);
        }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

        @Override
        public boolean addValue(String value)
        {try{__CLR5_1_11sw1swmxfoju6b.R.inc(2338);
            __CLR5_1_11sw1swmxfoju6b.R.inc(2339);addValueForProcessing(value);
            __CLR5_1_11sw1swmxfoju6b.R.inc(2340);return true;
        }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}
    }

    @Test
    public void testClear()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2341);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jlyl6q1t1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testClear",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2341,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jlyl6q1t1(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2341);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2342);TestOption option = new TestOption("x", true, "");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2343);assertEquals(0, option.getValuesList().size());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2344);option.addValue("a");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2345);assertEquals(1, option.getValuesList().size());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2346);option.clearValues();
        __CLR5_1_11sw1swmxfoju6b.R.inc(2347);assertEquals(0, option.getValuesList().size());
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

    // See http://issues.apache.org/jira/browse/CLI-21
    @Test
    public void testClone()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2348);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1csyejy1t8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testClone",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2348,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1csyejy1t8(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2348);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2349);TestOption a = new TestOption("a", true, "");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2350);TestOption b = (TestOption) a.clone();
        __CLR5_1_11sw1swmxfoju6b.R.inc(2351);assertEquals(a, b);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2352);assertNotSame(a, b);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2353);a.setDescription("a");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2354);assertEquals("", b.getDescription());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2355);b.setArgs(2);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2356);b.addValue("b1");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2357);b.addValue("b2");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2358);assertEquals(1, a.getArgs());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2359);assertEquals(0, a.getValuesList().size());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2360);assertEquals(2, b.getValues().length);
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

    private static class DefaultOption extends Option
    {
        private static final long serialVersionUID = 1L;

        private final String defaultValue;

        public DefaultOption(String opt, String description, String defaultValue) throws IllegalArgumentException
        {
            super(opt, true, description);__CLR5_1_11sw1swmxfoju6b.R.inc(2362);try{__CLR5_1_11sw1swmxfoju6b.R.inc(2361);
            __CLR5_1_11sw1swmxfoju6b.R.inc(2363);this.defaultValue = defaultValue;
        }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

        @Override
        public String getValue()
        {try{__CLR5_1_11sw1swmxfoju6b.R.inc(2364);
            __CLR5_1_11sw1swmxfoju6b.R.inc(2365);return (((super.getValue() != null )&&(__CLR5_1_11sw1swmxfoju6b.R.iget(2366)!=0|true))||(__CLR5_1_11sw1swmxfoju6b.R.iget(2367)==0&false))? super.getValue() : defaultValue;
        }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}
    }

    @Test
    public void testSubclass()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2368);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ydjpip1ts();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testSubclass",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2368,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ydjpip1ts(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2368);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2369);Option option = new DefaultOption("f", "file", "myfile.txt");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2370);Option clone = (Option) option.clone();
        __CLR5_1_11sw1swmxfoju6b.R.inc(2371);assertEquals("myfile.txt", clone.getValue());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2372);assertEquals(DefaultOption.class, clone.getClass());
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

    @Test
    public void testHasArgName()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2373);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1enptpc1tx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testHasArgName",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2373,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1enptpc1tx(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2373);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2374);Option option = new Option("f", null);

        __CLR5_1_11sw1swmxfoju6b.R.inc(2375);option.setArgName(null);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2376);assertFalse(option.hasArgName());

        __CLR5_1_11sw1swmxfoju6b.R.inc(2377);option.setArgName("");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2378);assertFalse(option.hasArgName());

        __CLR5_1_11sw1swmxfoju6b.R.inc(2379);option.setArgName("file");
        __CLR5_1_11sw1swmxfoju6b.R.inc(2380);assertTrue(option.hasArgName());
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

    @Test
    public void testHasArgs()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2381);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1om7b1w1u5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testHasArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2381,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1om7b1w1u5(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2381);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2382);Option option = new Option("f", null);

        __CLR5_1_11sw1swmxfoju6b.R.inc(2383);option.setArgs(0);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2384);assertFalse(option.hasArgs());

        __CLR5_1_11sw1swmxfoju6b.R.inc(2385);option.setArgs(1);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2386);assertFalse(option.hasArgs());

        __CLR5_1_11sw1swmxfoju6b.R.inc(2387);option.setArgs(10);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2388);assertTrue(option.hasArgs());

        __CLR5_1_11sw1swmxfoju6b.R.inc(2389);option.setArgs(Option.UNLIMITED_VALUES);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2390);assertTrue(option.hasArgs());

        __CLR5_1_11sw1swmxfoju6b.R.inc(2391);option.setArgs(Option.UNINITIALIZED);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2392);assertFalse(option.hasArgs());
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

    @Test
    public void testGetValue()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2393);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qcksmk1uh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testGetValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2393,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qcksmk1uh(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2393);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2394);Option option = new Option("f", null);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2395);option.setArgs(Option.UNLIMITED_VALUES);

        __CLR5_1_11sw1swmxfoju6b.R.inc(2396);assertEquals("default", option.getValue("default"));
        __CLR5_1_11sw1swmxfoju6b.R.inc(2397);assertEquals(null, option.getValue(0));

        __CLR5_1_11sw1swmxfoju6b.R.inc(2398);option.addValueForProcessing("foo");
        
        __CLR5_1_11sw1swmxfoju6b.R.inc(2399);assertEquals("foo", option.getValue());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2400);assertEquals("foo", option.getValue(0));
        __CLR5_1_11sw1swmxfoju6b.R.inc(2401);assertEquals("foo", option.getValue("default"));
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}
    
    @Test
    public void testBuilderMethods()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2402);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bt2o0g1uq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderMethods",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2402,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bt2o0g1uq(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2402);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2403);char defaultSeparator = (char) 0;

        __CLR5_1_11sw1swmxfoju6b.R.inc(2404);checkOption(Option.builder("a").desc("desc").build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2405);checkOption(Option.builder("a").desc("desc").build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2406);checkOption(Option.builder("a").desc("desc").longOpt("aaa").build(),
            "a", "desc", "aaa", Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2407);checkOption(Option.builder("a").desc("desc").hasArg(true).build(),
            "a", "desc", null, 1, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2408);checkOption(Option.builder("a").desc("desc").hasArg(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2409);checkOption(Option.builder("a").desc("desc").hasArg(true).build(),
            "a", "desc", null, 1, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2410);checkOption(Option.builder("a").desc("desc").numberOfArgs(3).build(),
            "a", "desc", null, 3, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2411);checkOption(Option.builder("a").desc("desc").required(true).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, true, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2412);checkOption(Option.builder("a").desc("desc").required(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);

        __CLR5_1_11sw1swmxfoju6b.R.inc(2413);checkOption(Option.builder("a").desc("desc").argName("arg1").build(),
            "a", "desc", null, Option.UNINITIALIZED, "arg1", false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2414);checkOption(Option.builder("a").desc("desc").optionalArg(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2415);checkOption(Option.builder("a").desc("desc").optionalArg(true).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, true, defaultSeparator, String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2416);checkOption(Option.builder("a").desc("desc").valueSeparator(':').build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, ':', String.class);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2417);checkOption(Option.builder("a").desc("desc").type(Integer.class).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, Integer.class);
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}
    
    @Test(expected=IllegalArgumentException.class)
    public void testBuilderInsufficientParams1()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2418);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jmv7yy1v6();$CLV_p$=0;$CLV_t$=new java.lang.RuntimeException(new String(new char[] {69,120,112,101,99,116,101,100,32,111,110,101,32,111,102,32,116,104,101,32,102,111,108,108,111,119,105,110,103,32,101,120,99,101,112,116,105,111,110,115,32,116,111,32,98,101,32,116,104,114,111,119,110,32,102,114,111,109,32,116,101,115,116,32,109,101,116,104,111,100,32,116,101,115,116,66,117,105,108,100,101,114,73,110,115,117,102,102,105,99,105,101,110,116,80,97,114,97,109,115,49,58,32,91,73,108,108,101,103,97,108,65,114,103,117,109,101,110,116,69,120,99,101,112,116,105,111,110,93,}));}catch(java.lang.Throwable $CLV_t2$){if($CLV_t2$ instanceof IllegalArgumentException){$CLV_p$=1;$CLV_t$=null;}else{$CLV_p$=0;$CLV_t$=$CLV_t2$;}if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderInsufficientParams1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2418,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jmv7yy1v6(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2418);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2419);Option.builder().desc("desc").build();
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

    @Test(expected=IllegalArgumentException.class)
    public void testBuilderInsufficientParams2()
    {__CLR5_1_11sw1swmxfoju6b.R.globalSliceStart(getClass().getName(),2420);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1gdv96h1v8();$CLV_p$=0;$CLV_t$=new java.lang.RuntimeException(new String(new char[] {69,120,112,101,99,116,101,100,32,111,110,101,32,111,102,32,116,104,101,32,102,111,108,108,111,119,105,110,103,32,101,120,99,101,112,116,105,111,110,115,32,116,111,32,98,101,32,116,104,114,111,119,110,32,102,114,111,109,32,116,101,115,116,32,109,101,116,104,111,100,32,116,101,115,116,66,117,105,108,100,101,114,73,110,115,117,102,102,105,99,105,101,110,116,80,97,114,97,109,115,50,58,32,91,73,108,108,101,103,97,108,65,114,103,117,109,101,110,116,69,120,99,101,112,116,105,111,110,93,}));}catch(java.lang.Throwable $CLV_t2$){if($CLV_t2$ instanceof IllegalArgumentException){$CLV_p$=1;$CLV_t$=null;}else{$CLV_p$=0;$CLV_t$=$CLV_t2$;}if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11sw1swmxfoju6b.R.rethrow($CLV_t2$);}finally{__CLR5_1_11sw1swmxfoju6b.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderInsufficientParams2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2420,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1gdv96h1v8(){try{__CLR5_1_11sw1swmxfoju6b.R.inc(2420);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2421);Option.builder(null).desc("desc").build();
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}

    private static void checkOption(Option option, String opt, String description, String longOpt, int numArgs,
                                    String argName,  boolean required, boolean optionalArg,
                                    char valueSeparator, Class<?> cls)
    {try{__CLR5_1_11sw1swmxfoju6b.R.inc(2422);
        __CLR5_1_11sw1swmxfoju6b.R.inc(2423);assertEquals(opt, option.getOpt());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2424);assertEquals(description, option.getDescription());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2425);assertEquals(longOpt, option.getLongOpt());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2426);assertEquals(numArgs, option.getArgs());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2427);assertEquals(argName, option.getArgName());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2428);assertEquals(required, option.isRequired());

        __CLR5_1_11sw1swmxfoju6b.R.inc(2429);assertEquals(optionalArg, option.hasOptionalArg());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2430);assertEquals(valueSeparator, option.getValueSeparator());
        __CLR5_1_11sw1swmxfoju6b.R.inc(2431);assertEquals(cls,  option.getType());
    }finally{__CLR5_1_11sw1swmxfoju6b.R.flushNeeded();}}
    
}
