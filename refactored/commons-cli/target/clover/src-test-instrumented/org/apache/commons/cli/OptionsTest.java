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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Collection;

import org.junit.Test;

@SuppressWarnings("deprecation") // tests some deprecated classes
public class OptionsTest
{static class __CLR5_1_11vk1vkmxfoju6l{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,2520,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testSimple()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2432);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17uh9yj1vk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testSimple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2432,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17uh9yj1vk(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2432);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2433);Options opts = new Options();

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2434);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2435);opts.addOption("b", true, "toggle -b");

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2436);assertTrue(opts.hasOption("a"));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2437);assertTrue(opts.hasOption("b"));
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testDuplicateSimple()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2438);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ibqqvm1vq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testDuplicateSimple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2438,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ibqqvm1vq(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2438);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2439);Options opts = new Options();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2440);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2441);opts.addOption("a", true, "toggle -a*");

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2442);assertEquals("last one in wins", "toggle -a*", opts.getOption("a").getDescription());
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testLong()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2443);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xsq9mz1vv();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2443,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xsq9mz1vv(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2443);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2444);Options opts = new Options();

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2445);opts.addOption("a", "--a", false, "toggle -a");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2446);opts.addOption("b", "--b", true, "set -b");

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2447);assertTrue(opts.hasOption("a"));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2448);assertTrue(opts.hasOption("b"));
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testDuplicateLong()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2449);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1i3lt241w1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testDuplicateLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2449,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1i3lt241w1(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2449);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2450);Options opts = new Options();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2451);opts.addOption("a", "--a", false, "toggle -a");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2452);opts.addOption("a", "--a", false, "toggle -a*");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2453);assertEquals("last one in wins", "toggle -a*", opts.getOption("a").getDescription());
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testHelpOptions()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2454);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_14ik63y1w6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testHelpOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2454,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_14ik63y1w6(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2454);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2455);Option longOnly1 = OptionBuilder.withLongOpt("long-only1").create();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2456);Option longOnly2 = OptionBuilder.withLongOpt("long-only2").create();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2457);Option shortOnly1 = OptionBuilder.create("1");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2458);Option shortOnly2 = OptionBuilder.create("2");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2459);Option bothA = OptionBuilder.withLongOpt("bothA").create("a");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2460);Option bothB = OptionBuilder.withLongOpt("bothB").create("b");
        
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2461);Options options = new Options();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2462);options.addOption(longOnly1);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2463);options.addOption(longOnly2);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2464);options.addOption(shortOnly1);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2465);options.addOption(shortOnly2);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2466);options.addOption(bothA);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2467);options.addOption(bothB);
        
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2468);Collection<Option> allOptions = new ArrayList<Option>();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2469);allOptions.add(longOnly1);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2470);allOptions.add(longOnly2);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2471);allOptions.add(shortOnly1);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2472);allOptions.add(shortOnly2);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2473);allOptions.add(bothA);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2474);allOptions.add(bothB);
        
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2475);Collection<Option> helpOptions = options.helpOptions();
        
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2476);assertTrue("Everything in all should be in help", helpOptions.containsAll(allOptions));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2477);assertTrue("Everything in help should be in all", allOptions.containsAll(helpOptions));        
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testMissingOptionException() throws ParseException
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2478);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1gibgst1wu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testMissingOptionException",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2478,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1gibgst1wu() throws ParseException{try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2478);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2479);Options options = new Options();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2480);options.addOption(OptionBuilder.isRequired().create("f"));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2481);try
        {
            __CLR5_1_11vk1vkmxfoju6l.R.inc(2482);new PosixParser().parse(options, new String[0]);
            __CLR5_1_11vk1vkmxfoju6l.R.inc(2483);fail("Expected MissingOptionException to be thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11vk1vkmxfoju6l.R.inc(2484);assertEquals("Missing required option: f", e.getMessage());
        }
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testMissingOptionsException() throws ParseException
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2485);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pcdd2s1x1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testMissingOptionsException",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2485,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pcdd2s1x1() throws ParseException{try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2485);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2486);Options options = new Options();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2487);options.addOption(OptionBuilder.isRequired().create("f"));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2488);options.addOption(OptionBuilder.isRequired().create("x"));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2489);try
        {
            __CLR5_1_11vk1vkmxfoju6l.R.inc(2490);new PosixParser().parse(options, new String[0]);
            __CLR5_1_11vk1vkmxfoju6l.R.inc(2491);fail("Expected MissingOptionException to be thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11vk1vkmxfoju6l.R.inc(2492);assertEquals("Missing required options: f, x", e.getMessage());
        }
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testToString()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2493);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hrxdid1x9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testToString",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2493,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hrxdid1x9(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2493);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2494);Options options = new Options();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2495);options.addOption("f", "foo", true, "Foo");
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2496);options.addOption("b", "bar", false, "Bar");

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2497);String s = options.toString();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2498);assertNotNull("null string returned", s);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2499);assertTrue("foo option missing", s.toLowerCase().contains("foo"));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2500);assertTrue("bar option missing", s.toLowerCase().contains("bar"));
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}

    @Test
    public void testGetOptionsGroups()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2501);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kzfkph1xh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testGetOptionsGroups",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2501,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kzfkph1xh(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2501);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2502);Options options = new Options();

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2503);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2504);group1.addOption(OptionBuilder.create('a'));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2505);group1.addOption(OptionBuilder.create('b'));

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2506);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2507);group2.addOption(OptionBuilder.create('x'));
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2508);group2.addOption(OptionBuilder.create('y'));

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2509);options.addOptionGroup(group1);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2510);options.addOptionGroup(group2);

        __CLR5_1_11vk1vkmxfoju6l.R.inc(2511);assertNotNull(options.getOptionGroups());
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2512);assertEquals(2, options.getOptionGroups().size());
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}
    
    @Test
    public void testGetMatchingOpts()
    {__CLR5_1_11vk1vkmxfoju6l.R.globalSliceStart(getClass().getName(),2513);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17ld5eg1xt();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11vk1vkmxfoju6l.R.rethrow($CLV_t2$);}finally{__CLR5_1_11vk1vkmxfoju6l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testGetMatchingOpts",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2513,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17ld5eg1xt(){try{__CLR5_1_11vk1vkmxfoju6l.R.inc(2513);
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2514);Options options = new Options();
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2515);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2516);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2517);assertTrue(options.getMatchingOptions("foo").isEmpty());
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2518);assertEquals(1, options.getMatchingOptions("version").size());
        __CLR5_1_11vk1vkmxfoju6l.R.inc(2519);assertEquals(2, options.getMatchingOptions("ver").size());
    }finally{__CLR5_1_11vk1vkmxfoju6l.R.flushNeeded();}}
}
