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
{static class __CLR5_1_11uk1ukmxfoy2pc{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,2484,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testSimple()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2396);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17uh9yj1uk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testSimple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2396,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17uh9yj1uk(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2396);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2397);Options opts = new Options();

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2398);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2399);opts.addOption("b", true, "toggle -b");

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2400);assertTrue(opts.hasOption("a"));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2401);assertTrue(opts.hasOption("b"));
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testDuplicateSimple()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2402);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ibqqvm1uq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testDuplicateSimple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2402,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ibqqvm1uq(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2402);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2403);Options opts = new Options();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2404);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2405);opts.addOption("a", true, "toggle -a*");

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2406);assertEquals("last one in wins", "toggle -a*", opts.getOption("a").getDescription());
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testLong()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2407);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xsq9mz1uv();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2407,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xsq9mz1uv(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2407);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2408);Options opts = new Options();

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2409);opts.addOption("a", "--a", false, "toggle -a");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2410);opts.addOption("b", "--b", true, "set -b");

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2411);assertTrue(opts.hasOption("a"));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2412);assertTrue(opts.hasOption("b"));
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testDuplicateLong()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2413);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1i3lt241v1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testDuplicateLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2413,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1i3lt241v1(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2413);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2414);Options opts = new Options();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2415);opts.addOption("a", "--a", false, "toggle -a");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2416);opts.addOption("a", "--a", false, "toggle -a*");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2417);assertEquals("last one in wins", "toggle -a*", opts.getOption("a").getDescription());
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testHelpOptions()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2418);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_14ik63y1v6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testHelpOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2418,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_14ik63y1v6(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2418);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2419);Option longOnly1 = OptionBuilder.withLongOpt("long-only1").create();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2420);Option longOnly2 = OptionBuilder.withLongOpt("long-only2").create();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2421);Option shortOnly1 = OptionBuilder.create("1");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2422);Option shortOnly2 = OptionBuilder.create("2");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2423);Option bothA = OptionBuilder.withLongOpt("bothA").create("a");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2424);Option bothB = OptionBuilder.withLongOpt("bothB").create("b");
        
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2425);Options options = new Options();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2426);options.addOption(longOnly1);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2427);options.addOption(longOnly2);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2428);options.addOption(shortOnly1);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2429);options.addOption(shortOnly2);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2430);options.addOption(bothA);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2431);options.addOption(bothB);
        
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2432);Collection<Option> allOptions = new ArrayList<Option>();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2433);allOptions.add(longOnly1);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2434);allOptions.add(longOnly2);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2435);allOptions.add(shortOnly1);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2436);allOptions.add(shortOnly2);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2437);allOptions.add(bothA);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2438);allOptions.add(bothB);
        
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2439);Collection<Option> helpOptions = options.helpOptions();
        
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2440);assertTrue("Everything in all should be in help", helpOptions.containsAll(allOptions));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2441);assertTrue("Everything in help should be in all", allOptions.containsAll(helpOptions));        
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testMissingOptionException() throws ParseException
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2442);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1gibgst1vu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testMissingOptionException",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2442,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1gibgst1vu() throws ParseException{try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2442);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2443);Options options = new Options();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2444);options.addOption(OptionBuilder.isRequired().create("f"));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2445);try
        {
            __CLR5_1_11uk1ukmxfoy2pc.R.inc(2446);new PosixParser().parse(options, new String[0]);
            __CLR5_1_11uk1ukmxfoy2pc.R.inc(2447);fail("Expected MissingOptionException to be thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11uk1ukmxfoy2pc.R.inc(2448);assertEquals("Missing required option: f", e.getMessage());
        }
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testMissingOptionsException() throws ParseException
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2449);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pcdd2s1w1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testMissingOptionsException",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2449,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pcdd2s1w1() throws ParseException{try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2449);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2450);Options options = new Options();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2451);options.addOption(OptionBuilder.isRequired().create("f"));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2452);options.addOption(OptionBuilder.isRequired().create("x"));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2453);try
        {
            __CLR5_1_11uk1ukmxfoy2pc.R.inc(2454);new PosixParser().parse(options, new String[0]);
            __CLR5_1_11uk1ukmxfoy2pc.R.inc(2455);fail("Expected MissingOptionException to be thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11uk1ukmxfoy2pc.R.inc(2456);assertEquals("Missing required options: f, x", e.getMessage());
        }
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testToString()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2457);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hrxdid1w9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testToString",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2457,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hrxdid1w9(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2457);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2458);Options options = new Options();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2459);options.addOption("f", "foo", true, "Foo");
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2460);options.addOption("b", "bar", false, "Bar");

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2461);String s = options.toString();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2462);assertNotNull("null string returned", s);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2463);assertTrue("foo option missing", s.toLowerCase().contains("foo"));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2464);assertTrue("bar option missing", s.toLowerCase().contains("bar"));
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}

    @Test
    public void testGetOptionsGroups()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2465);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kzfkph1wh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testGetOptionsGroups",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2465,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kzfkph1wh(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2465);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2466);Options options = new Options();

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2467);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2468);group1.addOption(OptionBuilder.create('a'));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2469);group1.addOption(OptionBuilder.create('b'));

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2470);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2471);group2.addOption(OptionBuilder.create('x'));
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2472);group2.addOption(OptionBuilder.create('y'));

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2473);options.addOptionGroup(group1);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2474);options.addOptionGroup(group2);

        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2475);assertNotNull(options.getOptionGroups());
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2476);assertEquals(2, options.getOptionGroups().size());
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}
    
    @Test
    public void testGetMatchingOpts()
    {__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceStart(getClass().getName(),2477);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17ld5eg1wt();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11uk1ukmxfoy2pc.R.rethrow($CLV_t2$);}finally{__CLR5_1_11uk1ukmxfoy2pc.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionsTest.testGetMatchingOpts",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2477,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17ld5eg1wt(){try{__CLR5_1_11uk1ukmxfoy2pc.R.inc(2477);
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2478);Options options = new Options();
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2479);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2480);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2481);assertTrue(options.getMatchingOptions("foo").isEmpty());
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2482);assertEquals(1, options.getMatchingOptions("version").size());
        __CLR5_1_11uk1ukmxfoy2pc.R.inc(2483);assertEquals(2, options.getMatchingOptions("ver").size());
    }finally{__CLR5_1_11uk1ukmxfoy2pc.R.flushNeeded();}}
}
