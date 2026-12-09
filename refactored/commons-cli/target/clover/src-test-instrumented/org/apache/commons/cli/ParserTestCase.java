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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.junit.Before;
import org.junit.Test;

/**
 * Abstract test case testing common parser features.
 */
public abstract class ParserTestCase
{static class __CLR5_1_11wj1wjmxfqco4o{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,3015,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    protected CommandLineParser parser;

    protected Options options;

    @Before
    public void setUp()
    {try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2467);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2468);options = new Options()
            .addOption("a", "enable-a", false, "turn [a] on or off")
            .addOption("b", "bfile", true, "set the value of [b]")
            .addOption("c", "copt", false, "turn [c] on or off");
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testSimpleShort() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2469);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15gmla71wl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2469,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15gmla71wl() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2469);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2470);String[] args = new String[] { "-a",
                                       "-b", "toast",
                                       "foo", "bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2471);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2472);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2473);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2474);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2475);assertTrue("Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testSimpleLong() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2476);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_183qhtz1ws();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2476,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_183qhtz1ws() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2476);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2477);String[] args = new String[] { "--enable-a",
                                       "--bfile", "toast",
                                       "foo", "bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2478);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2479);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2480);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2481);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2482);assertTrue( "Confirm arg of --bfile", cl.getOptionValue( "bfile" ).equals( "toast" ) );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2483);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testMultiple() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2484);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pj8bhz1x0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultiple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2484,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pj8bhz1x0() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2484);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2485);String[] args = new String[] { "-c",
                                       "foobar",
                                       "-b", "toast" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2486);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2487);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2488);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2489);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2490);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2491);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2492);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2493);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2494);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testMultipleWithLong() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2495);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_135tfkb1xb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultipleWithLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2495,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_135tfkb1xb() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2495);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2496);String[] args = new String[] { "--copt",
                                       "foobar",
                                       "--bfile", "toast" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2497);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2498);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2499);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2500);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2501);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2502);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2503);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2504);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2505);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOption() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2506);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1grwzr71xm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2506,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1grwzr71xm() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2506);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2507);String[] args = new String[] { "-a", "-d", "-b", "toast", "foo", "bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2508);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2509);parser.parse(options, args);
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2510);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2511);assertEquals("-d", e.getOption());
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testMissingArg() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2512);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tcx6x51xs();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2512,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tcx6x51xs() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2512);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2513);String[] args = new String[] { "-b" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2514);boolean caught = false;

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2515);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2516);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2517);caught = true;
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2518);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2519);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testDoubleDash1() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2520);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yd81ur1y0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2520,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yd81ur1y0() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2520);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2521);String[] args = new String[] { "--copt",
                                       "--",
                                       "-b", "toast" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2522);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2523);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2524);assertTrue("Confirm -b is not set", !cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2525);assertTrue("Confirm 2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2526);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1y6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2526,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1y6() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2526);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2527);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2528);options.addOption(OptionBuilder.hasArg().create('n'));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2529);options.addOption(OptionBuilder.create('m'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2530);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2531);parser.parse(options, new String[]{"-n", "--", "-m"});
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2532);fail("MissingArgumentException not thrown for option -n");
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2533);assertNotNull("option null", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2534);assertEquals("n", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testSingleDash() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2535);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1idzcwd1yf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2535,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1idzcwd1yf() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2535);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2536);String[] args = new String[] { "--copt",
                                       "-b", "-",
                                       "-a",
                                       "-" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2537);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2538);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2539);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2540);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("-"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2541);assertTrue("Confirm 1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2542);assertTrue("Confirm value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("-"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testStopAtUnexpectedArg() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2543);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1w2sq2t1yn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtUnexpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2543,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1w2sq2t1yn() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2543);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2544);String[] args = new String[] { "-c",
                                       "foober",
                                       "-b",
                                       "toast" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2545);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2546);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2547);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testStopAtExpectedArg() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2548);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16fsujm1ys();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtExpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2548,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16fsujm1ys() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2548);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2549);String[] args = new String[]{"-b", "foo"};

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2550);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2551);assertTrue("Confirm -b is set", cl.hasOption('b'));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2552);assertEquals("Confirm -b is set", "foo", cl.getOptionValue('b'));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2553);assertTrue("Confirm no extra args: " + cl.getArgList().size(), cl.getArgList().size() == 0);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionShort() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2554);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11vvp4o1yy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2554,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11vvp4o1yy() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2554);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2555);String[] args = new String[]{"-z",
                                     "-a",
                                     "-btoast"};

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2556);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2557);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2558);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionLong() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2559);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11aqvj61z3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2559,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11aqvj61z3() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2559);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2560);String[] args = new String[]{"--zop==1",
                                     "-abtoast",
                                     "--b=bar"};

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2561);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2562);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2563);assertFalse("Confirm -b is not set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2564);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testNegativeArgument() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2565);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1k8jgqd1z9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2565,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1k8jgqd1z9() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2565);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2566);String[] args = new String[] { "-b", "-1"} ;

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2567);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2568);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testNegativeOption() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2569);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj1zd();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2569,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj1zd() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2569);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2570);String[] args = new String[] { "-b", "-1"} ;
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2571);options.addOption("1", false, null);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2572);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2573);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testArgumentStartingWithHyphen() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2574);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16jfa361zi();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testArgumentStartingWithHyphen",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2574,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16jfa361zi() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2574);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2575);String[] args = new String[]{"-b", "-foo"};

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2576);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2577);assertEquals("-foo", cl.getOptionValue("b"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testShortWithEqual() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2578);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh1zm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2578,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh1zm() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2578);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2579);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2580);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2581);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2582);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2583);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testShortWithoutEqual() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2584);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1se6war1zs();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithoutEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2584,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1se6war1zs() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2584);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2585);String[] args = new String[] { "-fbar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2586);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2587);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2588);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2589);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testLongWithEqualDoubleDash() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2590);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11degsq1zy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2590,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11degsq1zy() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2590);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2591);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2592);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2593);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2594);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2595);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2596);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr5204();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2596,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr5204() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2596);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2597);String[] args = new String[] { "-foo=bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2598);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2599);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2600);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2601);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2602);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl20a();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2602,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl20a() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2602);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2603);String[] args = new String[] { "-foobar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2604);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2605);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2606);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2607);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2608);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b20g();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2608,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b20g() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2608);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2609);String[] args = new String[] { "-b", "-foobar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2610);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2611);options.addOption(OptionBuilder.withLongOpt("foo").hasOptionalArg().create('f'));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2612);options.addOption(OptionBuilder.withLongOpt("bar").hasOptionalArg().create('b'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2613);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2614);assertTrue(cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2615);assertTrue(cl.hasOption("f"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2616);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualDoubleDash() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2617);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pyxxr020p();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2617,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pyxxr020p() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2617);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2618);String[] args = new String[] { "--foobar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2619);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2620);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2621);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2622);assertFalse(cl.hasOption("foo")); // foo isn't expected to be recognized with a double dash
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument1() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2623);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq20v();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2623,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq20v() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2623);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2624);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2625);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2626);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2627);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2628);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2629);assertEquals("--foo=bar", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2630);return;
        }

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2631);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument2() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2632);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c027o7214();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2632,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c027o7214() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2632);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2633);String[] args = new String[] { "-foobar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2634);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2635);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2636);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2637);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2638);assertEquals("-foobar", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2639);return;
        }

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2640);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testShortWithUnexpectedArgument() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2641);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bkns1x21d();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithUnexpectedArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2641,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bkns1x21d() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2641);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2642);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2643);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2644);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2645);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2646);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2647);assertEquals("-f=bar", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2648);return;
        }

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2649);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testPropertiesOption1() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2650);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1m4t5zy21m();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2650,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1m4t5zy21m() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2650);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2651);String[] args = new String[] { "-Jsource=1.5", "-J", "target", "1.5", "foo" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2652);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2653);options.addOption(OptionBuilder.withValueSeparator().hasArgs(2).create('J'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2654);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2655);List<String> values = Arrays.asList(cl.getOptionValues("J"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2656);assertNotNull("null values", values);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2657);assertEquals("number of values", 4, values.size());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2658);assertEquals("value 1", "source", values.get(0));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2659);assertEquals("value 2", "1.5", values.get(1));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2660);assertEquals("value 3", "target", values.get(2));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2661);assertEquals("value 4", "1.5", values.get(3));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2662);List<?> argsleft = cl.getArgList();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2663);assertEquals("Should be 1 arg left", 1, argsleft.size());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2664);assertEquals("Expecting foo", "foo", argsleft.get(0));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testPropertiesOption2() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2665);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pdt4sf221();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2665,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pdt4sf221() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2665);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2666);String[] args = new String[] { "-Dparam1", "-Dparam2=value2", "-D"};

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2667);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2668);options.addOption(OptionBuilder.withValueSeparator().hasOptionalArgs(2).create('D'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2669);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2670);Properties props = cl.getOptionProperties("D");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2671);assertNotNull("null properties", props);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2672);assertEquals("number of properties in " + props, 2, props.size());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2673);assertEquals("property 1", "true", props.getProperty("param1"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2674);assertEquals("property 2", "value2", props.getProperty("param2"));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2675);List<?> argsleft = cl.getArgList();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2676);assertEquals("Should be no arg left", 0, argsleft.size());
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2677);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj22d();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2677,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj22d() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2677);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2678);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2679);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2680);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2681);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2682);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2683);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2684);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm022k();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2684,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm022k() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2684);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2685);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2686);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2687);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2688);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2689);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2690);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2691);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn22r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2691,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn22r() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2691);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2692);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2693);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2694);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2695);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2696);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2697);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2698);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2699);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas622z();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2699,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas622z() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2699);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2700);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2701);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2702);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2703);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2704);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2705);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2706);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2707);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr4237();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2707,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr4237() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2707);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2708);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2709);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2710);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2711);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2712);boolean caught = false;
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2713);try 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2714);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2715);caught = true;
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2716);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2717);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2718);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2719);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2720);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl23k();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2720,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl23k() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2720);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2721);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2722);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2723);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2724);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2725);boolean caught = false;
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2726);try 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2727);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2728);caught = true;
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2729);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2730);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2731);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2732);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2733);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc223x();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2733,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc223x() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2733);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2734);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2735);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2736);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2737);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2738);boolean caught = false;
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2739);try 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2740);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2741);caught = true;
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2742);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2743);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2744);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2745);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2746);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j24a();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2746,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j24a() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2746);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2747);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2748);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2749);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2750);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2751);boolean caught = false;
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2752);try 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2753);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2754);caught = true;
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2755);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2756);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2757);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2758);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2759);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i924n();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2759,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i924n() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2759);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2760);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2761);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2762);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2763);options.addOption(OptionBuilder.hasArg().create('v'));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2764);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2765);assertTrue("Confirm --version is set", cl.hasOption("version"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2766);assertTrue("Confirm -v is not set", !cl.hasOption("v"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testWithRequiredOption() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2767);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19lagml24v();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testWithRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2767,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19lagml24v() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2767);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2768);String[] args = new String[] { "-b", "file" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2769);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2770);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2771);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2772);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2773);assertTrue("Confirm -a is NOT set", !cl.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2774);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2775);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2776);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testOptionAndRequiredOption() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2777);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_182kgvp255();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionAndRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2777,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_182kgvp255() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2777);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2778);String[] args = new String[] { "-a", "-b", "file" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2779);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2780);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2781);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2782);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2783);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2784);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2785);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2786);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOption()
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2787);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g6vokx25f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2787,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g6vokx25f(){try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2787);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2788);String[] args = new String[] { "-a" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2789);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2790);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2791);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2792);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2793);parser.parse(options,args);
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2794);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2795);assertEquals( "Incorrect exception message", "Missing required option: b", e.getMessage() );
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2796);assertTrue(e.getMissingOptions().contains("b"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2797);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOptions()
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2798);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ysjy2625q();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2798,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ysjy2625q(){try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2798);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2799);String[] args = new String[] { "-a" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2800);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2801);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2802);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2803);options.addOption(OptionBuilder.withLongOpt("cfile").hasArg().isRequired().create('c'));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2804);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2805);parser.parse(options,args);
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2806);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2807);assertEquals("Incorrect exception message", "Missing required options: b, c", e.getMessage());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2808);assertTrue(e.getMissingOptions().contains("b"));
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2809);assertTrue(e.getMissingOptions().contains("c"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2810);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testMissingRequiredGroup() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2811);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vnnbjh263();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2811,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vnnbjh263() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2811);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2812);OptionGroup group = new OptionGroup();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2813);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2814);group.addOption(OptionBuilder.create("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2815);group.setRequired(true);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2816);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2817);options.addOptionGroup(group);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2818);options.addOption(OptionBuilder.isRequired().create("c"));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2819);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2820);parser.parse(options, new String[] { "-c" });
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2821);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2822);assertEquals(1, e.getMissingOptions().size());
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2823);assertTrue(e.getMissingOptions().get(0) instanceof OptionGroup);
        }
        catch (ParseException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2824);fail("Expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testOptionGroup() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2825);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vi1s2n26h();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2825,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vi1s2n26h() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2825);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2826);OptionGroup group = new OptionGroup();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2827);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2828);group.addOption(OptionBuilder.create("b"));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2829);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2830);options.addOptionGroup(group);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2831);parser.parse(options, new String[] { "-b" });
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2832);assertEquals("selected option", "b", group.getSelected());
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testOptionGroupLong() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2833);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_12hxbi326p();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroupLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2833,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_12hxbi326p() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2833);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2834);OptionGroup group = new OptionGroup();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2835);group.addOption(OptionBuilder.withLongOpt("foo").create());
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2836);group.addOption(OptionBuilder.withLongOpt("bar").create());
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2837);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2838);options.addOptionGroup(group);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2839);CommandLine cl = parser.parse(options, new String[] { "--bar" });
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2840);assertTrue(cl.hasOption("bar"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2841);assertEquals("selected option", "bar", group.getSelected());
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
    
    @Test
    public void testReuseOptionsTwice() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2842);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kv5yb126y();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testReuseOptionsTwice",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2842,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kv5yb126y() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2842);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2843);Options opts = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2844);opts.addOption(OptionBuilder.isRequired().create('v'));

        // first parsing
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2845);parser.parse(opts, new String[] { "-v" });

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2846);try
        {
            // second parsing, with the same Options instance and an invalid command line
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2847);parser.parse(opts, new String[0]);
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2848);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            // expected
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testBursting() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2849);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl275();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2849,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl275() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2849);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2850);String[] args = new String[] { "-acbtoast", "foo", "bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2851);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2852);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2853);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2854);assertTrue( "Confirm -c is set", cl.hasOption("c") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2855);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2856);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2857);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u327d();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2857,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u327d() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2857);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2858);String[] args = new String[] { "-adbtoast", "foo", "bar" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2859);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2860);parser.parse(options, args);
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2861);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2862);assertEquals("-adbtoast", e.getOption());
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2863);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx27j();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2863,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx27j() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2863);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2864);String[] args = new String[] { "-acb" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2865);boolean caught = false;

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2866);try
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2867);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2868);caught = true;
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2869);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2870);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testStopBursting() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2871);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j27r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2871,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j27r() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2871);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2872);String[] args = new String[] { "-azc" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2873);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2874);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2875);assertFalse( "Confirm -c is not set", cl.hasOption("c") );

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2876);assertTrue( "Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2877);assertTrue(cl.getArgList().contains("zc"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testStopBursting2() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2878);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj27y();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2878,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj27y() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2878);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2879);String[] args = new String[] { "-c", "foobar", "-btoast" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2880);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2881);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2882);assertTrue("Confirm  2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2883);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2884);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2885);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2886);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2887);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2888);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testUnlimitedArgs() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2889);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15t7425289();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnlimitedArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2889,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15t7425289() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2889);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2890);String[] args = new String[]{"-e", "one", "two", "-f", "alpha"};

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2891);Options options = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2892);options.addOption(OptionBuilder.hasArgs().create("e"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2893);options.addOption(OptionBuilder.hasArgs().create("f"));

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2894);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2895);assertTrue("Confirm -e is set", cl.hasOption("e"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2896);assertEquals("number of arg for -e", 2, cl.getOptionValues("e").length);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2897);assertTrue("Confirm -f is set", cl.hasOption("f"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2898);assertEquals("number of arg for -f", 1, cl.getOptionValues("f").length);
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @SuppressWarnings("deprecation")
    private CommandLine parse(CommandLineParser parser, Options opts, String[] args, Properties properties) throws ParseException {try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2899);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2900);if ((((parser instanceof Parser)&&(__CLR5_1_11wj1wjmxfqco4o.R.iget(2901)!=0|true))||(__CLR5_1_11wj1wjmxfqco4o.R.iget(2902)==0&false))) {{
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2903);return ((Parser) parser).parse(opts, args, properties);
        } }else {__CLR5_1_11wj1wjmxfqco4o.R.inc(2904);if ((((parser instanceof DefaultParser)&&(__CLR5_1_11wj1wjmxfqco4o.R.iget(2905)!=0|true))||(__CLR5_1_11wj1wjmxfqco4o.R.iget(2906)==0&false))) {{
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2907);return ((DefaultParser) parser).parse(opts, args, properties);
        } }else {{
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2908);throw new UnsupportedOperationException("Default options not supported by this parser");
        }
    }}}finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testPropertyOptionSingularValue() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2909);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1l2hv3928t();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionSingularValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2909,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1l2hv3928t() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2909);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2910);Options opts = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2911);opts.addOption(OptionBuilder.hasOptionalArgs(2).withLongOpt("hide").create());        
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2912);Properties properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2913);properties.setProperty( "hide", "seek" );

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2914);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2915);assertTrue( cmd.hasOption("hide") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2916);assertEquals( "seek", cmd.getOptionValue("hide") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2917);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testPropertyOptionFlags() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2918);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vt3w1e292();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionFlags",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2918,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vt3w1e292() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2918);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2919);Options opts = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2920);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2921);opts.addOption("c", "c", false, "toggle -c");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2922);opts.addOption(OptionBuilder.hasOptionalArg().create('e'));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2923);Properties properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2924);properties.setProperty("a", "true");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2925);properties.setProperty("c", "yes");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2926);properties.setProperty("e", "1");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2927);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2928);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2929);assertTrue(cmd.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2930);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2931);properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2932);properties.setProperty("a", "false");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2933);properties.setProperty("c", "no");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2934);properties.setProperty("e", "0");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2935);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2936);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2937);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2938);assertTrue(cmd.hasOption("e")); // this option accepts an argument
        
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2939);properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2940);properties.setProperty("a", "TRUE");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2941);properties.setProperty("c", "nO");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2942);properties.setProperty("e", "TrUe");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2943);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2944);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2945);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2946);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2947);properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2948);properties.setProperty("a", "just a string");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2949);properties.setProperty("e", "");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2950);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2951);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2952);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2953);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2954);properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2955);properties.setProperty("a", "0");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2956);properties.setProperty("c", "1");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2957);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2958);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2959);assertTrue(cmd.hasOption("c"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}} 

    @Test
    public void testPropertyOptionMultipleValues() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2960);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17085at2a8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionMultipleValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2960,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17085at2a8() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2960);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2961);Options opts = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2962);opts.addOption(OptionBuilder.hasArgs().withValueSeparator(',').create('k'));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2963);Properties properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2964);properties.setProperty( "k", "one,two" );

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2965);String[] values = new String[] { "one", "two" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2966);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2967);assertTrue( cmd.hasOption("k") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2968);assertTrue( Arrays.equals( values, cmd.getOptionValues('k') ) );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testPropertyOverrideValues() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2969);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vhymsk2ah();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOverrideValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2969,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vhymsk2ah() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2969);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2970);Options opts = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2971);opts.addOption(OptionBuilder.hasOptionalArgs(2).create('i'));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2972);opts.addOption(OptionBuilder.hasOptionalArgs().create('j'));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2973);String[] args = new String[] { "-j", "found", "-i", "ink" };

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2974);Properties properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2975);properties.setProperty( "j", "seek" );

        __CLR5_1_11wj1wjmxfqco4o.R.inc(2976);CommandLine cmd = parse(parser, opts, args, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2977);assertTrue( cmd.hasOption("j") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2978);assertEquals( "found", cmd.getOptionValue("j") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2979);assertTrue( cmd.hasOption("i") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2980);assertEquals( "ink", cmd.getOptionValue("i") );
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2981);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testPropertyOptionRequired() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2982);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1urjv5u2au();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionRequired",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2982,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1urjv5u2au() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2982);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2983);Options opts = new Options();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2984);opts.addOption(OptionBuilder.isRequired().create("f"));
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2985);Properties properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2986);properties.setProperty("f", "true");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2987);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2988);assertTrue(cmd.hasOption("f"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testPropertyOptionUnexpected() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2989);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1os9uyc2b1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionUnexpected",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2989,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1os9uyc2b1() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2989);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2990);Options opts = new Options();
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2991);Properties properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2992);properties.setProperty("f", "true");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2993);try {
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2994);parse(parser, opts, null, properties);
            __CLR5_1_11wj1wjmxfqco4o.R.inc(2995);fail("UnrecognizedOptionException expected");
        } catch (UnrecognizedOptionException e) {
            // expected
        }
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}

    @Test
    public void testPropertyOptionGroup() throws Exception
    {__CLR5_1_11wj1wjmxfqco4o.R.globalSliceStart(getClass().getName(),2996);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jime3u2b8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11wj1wjmxfqco4o.R.rethrow($CLV_t2$);}finally{__CLR5_1_11wj1wjmxfqco4o.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2996,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jime3u2b8() throws Exception{try{__CLR5_1_11wj1wjmxfqco4o.R.inc(2996);
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2997);Options opts = new Options();
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2998);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(2999);group1.addOption(new Option("a", null));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3000);group1.addOption(new Option("b", null));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3001);opts.addOptionGroup(group1);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3002);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3003);group2.addOption(new Option("x", null));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3004);group2.addOption(new Option("y", null));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3005);opts.addOptionGroup(group2);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3006);String[] args = new String[] { "-a" };
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3007);Properties properties = new Properties();
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3008);properties.put("b", "true");
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3009);properties.put("x", "true");
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3010);CommandLine cmd = parse(parser, opts, args, properties);
        
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3011);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3012);assertFalse(cmd.hasOption("b"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3013);assertTrue(cmd.hasOption("x"));
        __CLR5_1_11wj1wjmxfqco4o.R.inc(3014);assertFalse(cmd.hasOption("y"));
    }finally{__CLR5_1_11wj1wjmxfqco4o.R.flushNeeded();}}
}
