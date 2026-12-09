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
{static class __CLR5_1_11rf1rfmxfqco37{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,2379,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private static class TestOption extends Option
    {
        private static final long serialVersionUID = 1L;

        public TestOption(String opt, boolean hasArg, String description) throws IllegalArgumentException
        {
            super(opt, hasArg, description);__CLR5_1_11rf1rfmxfqco37.R.inc(2284);try{__CLR5_1_11rf1rfmxfqco37.R.inc(2283);
        }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

        @Override
        public boolean addValue(String value)
        {try{__CLR5_1_11rf1rfmxfqco37.R.inc(2285);
            __CLR5_1_11rf1rfmxfqco37.R.inc(2286);addValueForProcessing(value);
            __CLR5_1_11rf1rfmxfqco37.R.inc(2287);return true;
        }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}
    }

    @Test
    public void testClear()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2288);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jlyl6q1rk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testClear",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2288,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jlyl6q1rk(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2288);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2289);TestOption option = new TestOption("x", true, "");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2290);assertEquals(0, option.getValuesList().size());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2291);option.addValue("a");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2292);assertEquals(1, option.getValuesList().size());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2293);option.clearValues();
        __CLR5_1_11rf1rfmxfqco37.R.inc(2294);assertEquals(0, option.getValuesList().size());
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

    // See http://issues.apache.org/jira/browse/CLI-21
    @Test
    public void testClone()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2295);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1csyejy1rr();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testClone",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2295,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1csyejy1rr(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2295);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2296);TestOption a = new TestOption("a", true, "");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2297);TestOption b = (TestOption) a.clone();
        __CLR5_1_11rf1rfmxfqco37.R.inc(2298);assertEquals(a, b);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2299);assertNotSame(a, b);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2300);a.setDescription("a");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2301);assertEquals("", b.getDescription());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2302);b.setArgs(2);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2303);b.addValue("b1");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2304);b.addValue("b2");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2305);assertEquals(1, a.getArgs());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2306);assertEquals(0, a.getValuesList().size());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2307);assertEquals(2, b.getValues().length);
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

    private static class DefaultOption extends Option
    {
        private static final long serialVersionUID = 1L;

        private final String defaultValue;

        public DefaultOption(String opt, String description, String defaultValue) throws IllegalArgumentException
        {
            super(opt, true, description);__CLR5_1_11rf1rfmxfqco37.R.inc(2309);try{__CLR5_1_11rf1rfmxfqco37.R.inc(2308);
            __CLR5_1_11rf1rfmxfqco37.R.inc(2310);this.defaultValue = defaultValue;
        }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

        @Override
        public String getValue()
        {try{__CLR5_1_11rf1rfmxfqco37.R.inc(2311);
            __CLR5_1_11rf1rfmxfqco37.R.inc(2312);return (((super.getValue() != null )&&(__CLR5_1_11rf1rfmxfqco37.R.iget(2313)!=0|true))||(__CLR5_1_11rf1rfmxfqco37.R.iget(2314)==0&false))? super.getValue() : defaultValue;
        }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}
    }

    @Test
    public void testSubclass()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2315);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ydjpip1sb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testSubclass",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2315,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ydjpip1sb(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2315);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2316);Option option = new DefaultOption("f", "file", "myfile.txt");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2317);Option clone = (Option) option.clone();
        __CLR5_1_11rf1rfmxfqco37.R.inc(2318);assertEquals("myfile.txt", clone.getValue());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2319);assertEquals(DefaultOption.class, clone.getClass());
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

    @Test
    public void testHasArgName()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2320);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1enptpc1sg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testHasArgName",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2320,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1enptpc1sg(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2320);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2321);Option option = new Option("f", null);

        __CLR5_1_11rf1rfmxfqco37.R.inc(2322);option.setArgName(null);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2323);assertFalse(option.hasArgName());

        __CLR5_1_11rf1rfmxfqco37.R.inc(2324);option.setArgName("");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2325);assertFalse(option.hasArgName());

        __CLR5_1_11rf1rfmxfqco37.R.inc(2326);option.setArgName("file");
        __CLR5_1_11rf1rfmxfqco37.R.inc(2327);assertTrue(option.hasArgName());
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

    @Test
    public void testHasArgs()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2328);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1om7b1w1so();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testHasArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2328,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1om7b1w1so(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2328);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2329);Option option = new Option("f", null);

        __CLR5_1_11rf1rfmxfqco37.R.inc(2330);option.setArgs(0);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2331);assertFalse(option.hasArgs());

        __CLR5_1_11rf1rfmxfqco37.R.inc(2332);option.setArgs(1);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2333);assertFalse(option.hasArgs());

        __CLR5_1_11rf1rfmxfqco37.R.inc(2334);option.setArgs(10);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2335);assertTrue(option.hasArgs());

        __CLR5_1_11rf1rfmxfqco37.R.inc(2336);option.setArgs(Option.UNLIMITED_VALUES);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2337);assertTrue(option.hasArgs());

        __CLR5_1_11rf1rfmxfqco37.R.inc(2338);option.setArgs(Option.UNINITIALIZED);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2339);assertFalse(option.hasArgs());
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

    @Test
    public void testGetValue()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2340);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qcksmk1t0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testGetValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2340,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qcksmk1t0(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2340);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2341);Option option = new Option("f", null);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2342);option.setArgs(Option.UNLIMITED_VALUES);

        __CLR5_1_11rf1rfmxfqco37.R.inc(2343);assertEquals("default", option.getValue("default"));
        __CLR5_1_11rf1rfmxfqco37.R.inc(2344);assertEquals(null, option.getValue(0));

        __CLR5_1_11rf1rfmxfqco37.R.inc(2345);option.addValueForProcessing("foo");
        
        __CLR5_1_11rf1rfmxfqco37.R.inc(2346);assertEquals("foo", option.getValue());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2347);assertEquals("foo", option.getValue(0));
        __CLR5_1_11rf1rfmxfqco37.R.inc(2348);assertEquals("foo", option.getValue("default"));
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}
    
    @Test
    public void testBuilderMethods()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2349);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bt2o0g1t9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderMethods",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2349,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bt2o0g1t9(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2349);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2350);char defaultSeparator = (char) 0;

        __CLR5_1_11rf1rfmxfqco37.R.inc(2351);checkOption(Option.builder("a").desc("desc").build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2352);checkOption(Option.builder("a").desc("desc").build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2353);checkOption(Option.builder("a").desc("desc").longOpt("aaa").build(),
            "a", "desc", "aaa", Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2354);checkOption(Option.builder("a").desc("desc").hasArg(true).build(),
            "a", "desc", null, 1, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2355);checkOption(Option.builder("a").desc("desc").hasArg(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2356);checkOption(Option.builder("a").desc("desc").hasArg(true).build(),
            "a", "desc", null, 1, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2357);checkOption(Option.builder("a").desc("desc").numberOfArgs(3).build(),
            "a", "desc", null, 3, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2358);checkOption(Option.builder("a").desc("desc").required(true).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, true, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2359);checkOption(Option.builder("a").desc("desc").required(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);

        __CLR5_1_11rf1rfmxfqco37.R.inc(2360);checkOption(Option.builder("a").desc("desc").argName("arg1").build(),
            "a", "desc", null, Option.UNINITIALIZED, "arg1", false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2361);checkOption(Option.builder("a").desc("desc").optionalArg(false).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2362);checkOption(Option.builder("a").desc("desc").optionalArg(true).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, true, defaultSeparator, String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2363);checkOption(Option.builder("a").desc("desc").valueSeparator(':').build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, ':', String.class);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2364);checkOption(Option.builder("a").desc("desc").type(Integer.class).build(),
            "a", "desc", null, Option.UNINITIALIZED, null, false, false, defaultSeparator, Integer.class);
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}
    
    @Test(expected=IllegalArgumentException.class)
    public void testBuilderInsufficientParams1()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2365);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jmv7yy1tp();$CLV_p$=0;$CLV_t$=new java.lang.RuntimeException(new String(new char[] {69,120,112,101,99,116,101,100,32,111,110,101,32,111,102,32,116,104,101,32,102,111,108,108,111,119,105,110,103,32,101,120,99,101,112,116,105,111,110,115,32,116,111,32,98,101,32,116,104,114,111,119,110,32,102,114,111,109,32,116,101,115,116,32,109,101,116,104,111,100,32,116,101,115,116,66,117,105,108,100,101,114,73,110,115,117,102,102,105,99,105,101,110,116,80,97,114,97,109,115,49,58,32,91,73,108,108,101,103,97,108,65,114,103,117,109,101,110,116,69,120,99,101,112,116,105,111,110,93,}));}catch(java.lang.Throwable $CLV_t2$){if($CLV_t2$ instanceof IllegalArgumentException){$CLV_p$=1;$CLV_t$=null;}else{$CLV_p$=0;$CLV_t$=$CLV_t2$;}if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderInsufficientParams1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2365,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jmv7yy1tp(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2365);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2366);Option.builder().desc("desc").build();
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

    @Test(expected=IllegalArgumentException.class)
    public void testBuilderInsufficientParams2()
    {__CLR5_1_11rf1rfmxfqco37.R.globalSliceStart(getClass().getName(),2367);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1gdv96h1tr();$CLV_p$=0;$CLV_t$=new java.lang.RuntimeException(new String(new char[] {69,120,112,101,99,116,101,100,32,111,110,101,32,111,102,32,116,104,101,32,102,111,108,108,111,119,105,110,103,32,101,120,99,101,112,116,105,111,110,115,32,116,111,32,98,101,32,116,104,114,111,119,110,32,102,114,111,109,32,116,101,115,116,32,109,101,116,104,111,100,32,116,101,115,116,66,117,105,108,100,101,114,73,110,115,117,102,102,105,99,105,101,110,116,80,97,114,97,109,115,50,58,32,91,73,108,108,101,103,97,108,65,114,103,117,109,101,110,116,69,120,99,101,112,116,105,111,110,93,}));}catch(java.lang.Throwable $CLV_t2$){if($CLV_t2$ instanceof IllegalArgumentException){$CLV_p$=1;$CLV_t$=null;}else{$CLV_p$=0;$CLV_t$=$CLV_t2$;}if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11rf1rfmxfqco37.R.rethrow($CLV_t2$);}finally{__CLR5_1_11rf1rfmxfqco37.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionTest.testBuilderInsufficientParams2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2367,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1gdv96h1tr(){try{__CLR5_1_11rf1rfmxfqco37.R.inc(2367);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2368);Option.builder(null).desc("desc").build();
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}

    private static void checkOption(Option option, String opt, String description, String longOpt, int numArgs,
                                    String argName,  boolean required, boolean optionalArg,
                                    char valueSeparator, Class<?> cls)
    {try{__CLR5_1_11rf1rfmxfqco37.R.inc(2369);
        __CLR5_1_11rf1rfmxfqco37.R.inc(2370);assertEquals(opt, option.getOpt());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2371);assertEquals(description, option.getDescription());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2372);assertEquals(longOpt, option.getLongOpt());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2373);assertEquals(numArgs, option.getArgs());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2374);assertEquals(argName, option.getArgName());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2375);assertEquals(required, option.isRequired());

        __CLR5_1_11rf1rfmxfqco37.R.inc(2376);assertEquals(optionalArg, option.hasOptionalArg());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2377);assertEquals(valueSeparator, option.getValueSeparator());
        __CLR5_1_11rf1rfmxfqco37.R.inc(2378);assertEquals(cls,  option.getType());
    }finally{__CLR5_1_11rf1rfmxfqco37.R.flushNeeded();}}
    
}
