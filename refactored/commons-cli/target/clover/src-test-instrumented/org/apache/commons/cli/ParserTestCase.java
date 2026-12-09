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
{static class __CLR5_1_11x01x0mxfoy2qn{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,3032,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    protected CommandLineParser parser;

    protected Options options;

    @Before
    public void setUp()
    {try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2484);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2485);options = new Options()
            .addOption("a", "enable-a", false, "turn [a] on or off")
            .addOption("b", "bfile", true, "set the value of [b]")
            .addOption("c", "copt", false, "turn [c] on or off");
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testSimpleShort() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2486);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15gmla71x2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2486,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15gmla71x2() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2486);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2487);String[] args = new String[] { "-a",
                                       "-b", "toast",
                                       "foo", "bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2488);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2489);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2490);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2491);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2492);assertTrue("Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testSimpleLong() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2493);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_183qhtz1x9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2493,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_183qhtz1x9() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2493);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2494);String[] args = new String[] { "--enable-a",
                                       "--bfile", "toast",
                                       "foo", "bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2495);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2496);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2497);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2498);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2499);assertTrue( "Confirm arg of --bfile", cl.getOptionValue( "bfile" ).equals( "toast" ) );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2500);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testMultiple() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2501);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pj8bhz1xh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultiple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2501,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pj8bhz1xh() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2501);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2502);String[] args = new String[] { "-c",
                                       "foobar",
                                       "-b", "toast" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2503);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2504);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2505);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2506);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2507);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2508);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2509);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2510);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2511);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testMultipleWithLong() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2512);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_135tfkb1xs();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultipleWithLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2512,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_135tfkb1xs() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2512);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2513);String[] args = new String[] { "--copt",
                                       "foobar",
                                       "--bfile", "toast" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2514);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2515);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2516);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2517);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2518);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2519);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2520);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2521);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2522);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOption() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2523);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1grwzr71y3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2523,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1grwzr71y3() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2523);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2524);String[] args = new String[] { "-a", "-d", "-b", "toast", "foo", "bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2525);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2526);parser.parse(options, args);
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2527);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2528);assertEquals("-d", e.getOption());
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testMissingArg() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2529);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tcx6x51y9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2529,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tcx6x51y9() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2529);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2530);String[] args = new String[] { "-b" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2531);boolean caught = false;

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2532);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2533);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2534);caught = true;
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2535);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2536);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testDoubleDash1() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2537);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yd81ur1yh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2537,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yd81ur1yh() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2537);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2538);String[] args = new String[] { "--copt",
                                       "--",
                                       "-b", "toast" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2539);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2540);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2541);assertTrue("Confirm -b is not set", !cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2542);assertTrue("Confirm 2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2543);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1yn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2543,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1yn() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2543);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2544);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2545);options.addOption(OptionBuilder.hasArg().create('n'));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2546);options.addOption(OptionBuilder.create('m'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2547);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2548);parser.parse(options, new String[]{"-n", "--", "-m"});
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2549);fail("MissingArgumentException not thrown for option -n");
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2550);assertNotNull("option null", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2551);assertEquals("n", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testSingleDash() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2552);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1idzcwd1yw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2552,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1idzcwd1yw() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2552);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2553);String[] args = new String[] { "--copt",
                                       "-b", "-",
                                       "-a",
                                       "-" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2554);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2555);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2556);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2557);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("-"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2558);assertTrue("Confirm 1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2559);assertTrue("Confirm value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("-"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testStopAtUnexpectedArg() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2560);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1w2sq2t1z4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtUnexpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2560,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1w2sq2t1z4() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2560);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2561);String[] args = new String[] { "-c",
                                       "foober",
                                       "-b",
                                       "toast" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2562);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2563);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2564);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testStopAtExpectedArg() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2565);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16fsujm1z9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtExpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2565,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16fsujm1z9() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2565);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2566);String[] args = new String[]{"-b", "foo"};

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2567);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2568);assertTrue("Confirm -b is set", cl.hasOption('b'));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2569);assertEquals("Confirm -b is set", "foo", cl.getOptionValue('b'));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2570);assertTrue("Confirm no extra args: " + cl.getArgList().size(), cl.getArgList().size() == 0);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionShort() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2571);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11vvp4o1zf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2571,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11vvp4o1zf() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2571);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2572);String[] args = new String[]{"-z",
                                     "-a",
                                     "-btoast"};

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2573);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2574);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2575);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionLong() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2576);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11aqvj61zk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2576,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11aqvj61zk() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2576);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2577);String[] args = new String[]{"--zop==1",
                                     "-abtoast",
                                     "--b=bar"};

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2578);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2579);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2580);assertFalse("Confirm -b is not set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2581);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testNegativeArgument() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2582);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1k8jgqd1zq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2582,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1k8jgqd1zq() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2582);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2583);String[] args = new String[] { "-b", "-1"} ;

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2584);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2585);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testNegativeOption() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2586);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj1zu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2586,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj1zu() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2586);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2587);String[] args = new String[] { "-b", "-1"} ;
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2588);options.addOption("1", false, null);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2589);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2590);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testArgumentStartingWithHyphen() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2591);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16jfa361zz();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testArgumentStartingWithHyphen",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2591,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16jfa361zz() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2591);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2592);String[] args = new String[]{"-b", "-foo"};

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2593);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2594);assertEquals("-foo", cl.getOptionValue("b"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testShortWithEqual() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2595);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh203();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2595,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh203() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2595);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2596);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2597);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2598);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2599);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2600);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testShortWithoutEqual() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2601);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1se6war209();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithoutEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2601,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1se6war209() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2601);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2602);String[] args = new String[] { "-fbar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2603);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2604);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2605);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2606);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testLongWithEqualDoubleDash() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2607);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11degsq20f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2607,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11degsq20f() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2607);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2608);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2609);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2610);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2611);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2612);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2613);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr520l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2613,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr520l() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2613);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2614);String[] args = new String[] { "-foo=bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2615);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2616);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2617);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2618);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2619);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl20r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2619,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl20r() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2619);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2620);String[] args = new String[] { "-foobar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2621);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2622);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2623);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2624);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2625);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b20x();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2625,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b20x() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2625);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2626);String[] args = new String[] { "-b", "-foobar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2627);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2628);options.addOption(OptionBuilder.withLongOpt("foo").hasOptionalArg().create('f'));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2629);options.addOption(OptionBuilder.withLongOpt("bar").hasOptionalArg().create('b'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2630);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2631);assertTrue(cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2632);assertTrue(cl.hasOption("f"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2633);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualDoubleDash() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2634);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pyxxr0216();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2634,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pyxxr0216() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2634);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2635);String[] args = new String[] { "--foobar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2636);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2637);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2638);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2639);assertFalse(cl.hasOption("foo")); // foo isn't expected to be recognized with a double dash
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument1() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2640);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq21c();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2640,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq21c() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2640);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2641);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2642);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2643);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2644);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2645);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2646);assertEquals("--foo=bar", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2647);return;
        }

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2648);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument2() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2649);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c027o721l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2649,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c027o721l() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2649);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2650);String[] args = new String[] { "-foobar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2651);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2652);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2653);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2654);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2655);assertEquals("-foobar", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2656);return;
        }

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2657);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testShortWithUnexpectedArgument() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2658);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bkns1x21u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithUnexpectedArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2658,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bkns1x21u() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2658);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2659);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2660);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2661);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2662);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2663);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2664);assertEquals("-f=bar", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2665);return;
        }

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2666);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testPropertiesOption1() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2667);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1m4t5zy223();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2667,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1m4t5zy223() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2667);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2668);String[] args = new String[] { "-Jsource=1.5", "-J", "target", "1.5", "foo" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2669);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2670);options.addOption(OptionBuilder.withValueSeparator().hasArgs(2).create('J'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2671);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2672);List<String> values = Arrays.asList(cl.getOptionValues("J"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2673);assertNotNull("null values", values);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2674);assertEquals("number of values", 4, values.size());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2675);assertEquals("value 1", "source", values.get(0));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2676);assertEquals("value 2", "1.5", values.get(1));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2677);assertEquals("value 3", "target", values.get(2));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2678);assertEquals("value 4", "1.5", values.get(3));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2679);List<?> argsleft = cl.getArgList();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2680);assertEquals("Should be 1 arg left", 1, argsleft.size());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2681);assertEquals("Expecting foo", "foo", argsleft.get(0));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testPropertiesOption2() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2682);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pdt4sf22i();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2682,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pdt4sf22i() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2682);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2683);String[] args = new String[] { "-Dparam1", "-Dparam2=value2", "-D"};

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2684);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2685);options.addOption(OptionBuilder.withValueSeparator().hasOptionalArgs(2).create('D'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2686);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2687);Properties props = cl.getOptionProperties("D");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2688);assertNotNull("null properties", props);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2689);assertEquals("number of properties in " + props, 2, props.size());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2690);assertEquals("property 1", "true", props.getProperty("param1"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2691);assertEquals("property 2", "value2", props.getProperty("param2"));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2692);List<?> argsleft = cl.getArgList();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2693);assertEquals("Should be no arg left", 0, argsleft.size());
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2694);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj22u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2694,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj22u() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2694);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2695);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2696);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2697);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2698);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2699);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2700);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2701);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm0231();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2701,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm0231() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2701);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2702);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2703);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2704);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2705);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2706);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2707);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2708);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn238();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2708,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn238() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2708);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2709);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2710);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2711);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2712);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2713);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2714);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2715);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2716);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas623g();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2716,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas623g() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2716);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2717);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2718);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2719);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2720);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2721);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2722);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2723);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2724);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr423o();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2724,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr423o() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2724);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2725);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2726);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2727);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2728);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2729);boolean caught = false;
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2730);try 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2731);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2732);caught = true;
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2733);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2734);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2735);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2736);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2737);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl241();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2737,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl241() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2737);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2738);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2739);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2740);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2741);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2742);boolean caught = false;
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2743);try 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2744);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2745);caught = true;
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2746);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2747);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2748);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2749);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2750);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc224e();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2750,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc224e() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2750);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2751);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2752);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2753);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2754);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2755);boolean caught = false;
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2756);try 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2757);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2758);caught = true;
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2759);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2760);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2761);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2762);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2763);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j24r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2763,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j24r() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2763);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2764);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2765);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2766);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2767);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2768);boolean caught = false;
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2769);try 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2770);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2771);caught = true;
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2772);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2773);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2774);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2775);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2776);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i9254();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2776,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i9254() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2776);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2777);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2778);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2779);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2780);options.addOption(OptionBuilder.hasArg().create('v'));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2781);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2782);assertTrue("Confirm --version is set", cl.hasOption("version"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2783);assertTrue("Confirm -v is not set", !cl.hasOption("v"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testWithRequiredOption() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2784);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19lagml25c();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testWithRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2784,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19lagml25c() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2784);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2785);String[] args = new String[] { "-b", "file" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2786);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2787);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2788);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2789);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2790);assertTrue("Confirm -a is NOT set", !cl.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2791);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2792);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2793);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testOptionAndRequiredOption() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2794);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_182kgvp25m();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionAndRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2794,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_182kgvp25m() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2794);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2795);String[] args = new String[] { "-a", "-b", "file" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2796);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2797);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2798);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2799);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2800);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2801);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2802);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2803);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOption()
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2804);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g6vokx25w();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2804,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g6vokx25w(){try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2804);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2805);String[] args = new String[] { "-a" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2806);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2807);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2808);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2809);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2810);parser.parse(options,args);
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2811);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2812);assertEquals( "Incorrect exception message", "Missing required option: b", e.getMessage() );
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2813);assertTrue(e.getMissingOptions().contains("b"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2814);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOptions()
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2815);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ysjy26267();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2815,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ysjy26267(){try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2815);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2816);String[] args = new String[] { "-a" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2817);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2818);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2819);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2820);options.addOption(OptionBuilder.withLongOpt("cfile").hasArg().isRequired().create('c'));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2821);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2822);parser.parse(options,args);
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2823);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2824);assertEquals("Incorrect exception message", "Missing required options: b, c", e.getMessage());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2825);assertTrue(e.getMissingOptions().contains("b"));
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2826);assertTrue(e.getMissingOptions().contains("c"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2827);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testMissingRequiredGroup() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2828);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vnnbjh26k();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2828,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vnnbjh26k() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2828);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2829);OptionGroup group = new OptionGroup();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2830);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2831);group.addOption(OptionBuilder.create("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2832);group.setRequired(true);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2833);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2834);options.addOptionGroup(group);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2835);options.addOption(OptionBuilder.isRequired().create("c"));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2836);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2837);parser.parse(options, new String[] { "-c" });
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2838);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2839);assertEquals(1, e.getMissingOptions().size());
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2840);assertTrue(e.getMissingOptions().get(0) instanceof OptionGroup);
        }
        catch (ParseException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2841);fail("Expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testOptionGroup() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2842);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vi1s2n26y();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2842,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vi1s2n26y() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2842);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2843);OptionGroup group = new OptionGroup();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2844);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2845);group.addOption(OptionBuilder.create("b"));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2846);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2847);options.addOptionGroup(group);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2848);parser.parse(options, new String[] { "-b" });
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2849);assertEquals("selected option", "b", group.getSelected());
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testOptionGroupLong() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2850);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_12hxbi3276();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroupLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2850,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_12hxbi3276() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2850);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2851);OptionGroup group = new OptionGroup();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2852);group.addOption(OptionBuilder.withLongOpt("foo").create());
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2853);group.addOption(OptionBuilder.withLongOpt("bar").create());
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2854);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2855);options.addOptionGroup(group);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2856);CommandLine cl = parser.parse(options, new String[] { "--bar" });
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2857);assertTrue(cl.hasOption("bar"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2858);assertEquals("selected option", "bar", group.getSelected());
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
    
    @Test
    public void testReuseOptionsTwice() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2859);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kv5yb127f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testReuseOptionsTwice",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2859,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kv5yb127f() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2859);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2860);Options opts = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2861);opts.addOption(OptionBuilder.isRequired().create('v'));

        // first parsing
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2862);parser.parse(opts, new String[] { "-v" });

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2863);try
        {
            // second parsing, with the same Options instance and an invalid command line
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2864);parser.parse(opts, new String[0]);
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2865);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            // expected
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testBursting() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2866);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl27m();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2866,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl27m() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2866);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2867);String[] args = new String[] { "-acbtoast", "foo", "bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2868);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2869);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2870);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2871);assertTrue( "Confirm -c is set", cl.hasOption("c") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2872);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2873);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2874);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u327u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2874,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u327u() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2874);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2875);String[] args = new String[] { "-adbtoast", "foo", "bar" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2876);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2877);parser.parse(options, args);
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2878);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2879);assertEquals("-adbtoast", e.getOption());
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2880);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx280();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2880,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx280() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2880);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2881);String[] args = new String[] { "-acb" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2882);boolean caught = false;

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2883);try
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2884);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2885);caught = true;
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2886);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2887);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testStopBursting() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2888);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j288();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2888,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j288() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2888);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2889);String[] args = new String[] { "-azc" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2890);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2891);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2892);assertFalse( "Confirm -c is not set", cl.hasOption("c") );

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2893);assertTrue( "Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2894);assertTrue(cl.getArgList().contains("zc"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testStopBursting2() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2895);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj28f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2895,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj28f() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2895);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2896);String[] args = new String[] { "-c", "foobar", "-btoast" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2897);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2898);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2899);assertTrue("Confirm  2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2900);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2901);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2902);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2903);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2904);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2905);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testUnlimitedArgs() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2906);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15t742528q();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnlimitedArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2906,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15t742528q() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2906);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2907);String[] args = new String[]{"-e", "one", "two", "-f", "alpha"};

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2908);Options options = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2909);options.addOption(OptionBuilder.hasArgs().create("e"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2910);options.addOption(OptionBuilder.hasArgs().create("f"));

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2911);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2912);assertTrue("Confirm -e is set", cl.hasOption("e"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2913);assertEquals("number of arg for -e", 2, cl.getOptionValues("e").length);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2914);assertTrue("Confirm -f is set", cl.hasOption("f"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2915);assertEquals("number of arg for -f", 1, cl.getOptionValues("f").length);
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @SuppressWarnings("deprecation")
    private CommandLine parse(CommandLineParser parser, Options opts, String[] args, Properties properties) throws ParseException {try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2916);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2917);if ((((parser instanceof Parser)&&(__CLR5_1_11x01x0mxfoy2qn.R.iget(2918)!=0|true))||(__CLR5_1_11x01x0mxfoy2qn.R.iget(2919)==0&false))) {{
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2920);return ((Parser) parser).parse(opts, args, properties);
        } }else {__CLR5_1_11x01x0mxfoy2qn.R.inc(2921);if ((((parser instanceof DefaultParser)&&(__CLR5_1_11x01x0mxfoy2qn.R.iget(2922)!=0|true))||(__CLR5_1_11x01x0mxfoy2qn.R.iget(2923)==0&false))) {{
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2924);return ((DefaultParser) parser).parse(opts, args, properties);
        } }else {{
            __CLR5_1_11x01x0mxfoy2qn.R.inc(2925);throw new UnsupportedOperationException("Default options not supported by this parser");
        }
    }}}finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testPropertyOptionSingularValue() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2926);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1l2hv3929a();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionSingularValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2926,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1l2hv3929a() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2926);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2927);Options opts = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2928);opts.addOption(OptionBuilder.hasOptionalArgs(2).withLongOpt("hide").create());        
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2929);Properties properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2930);properties.setProperty( "hide", "seek" );

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2931);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2932);assertTrue( cmd.hasOption("hide") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2933);assertEquals( "seek", cmd.getOptionValue("hide") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2934);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testPropertyOptionFlags() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2935);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vt3w1e29j();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionFlags",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2935,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vt3w1e29j() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2935);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2936);Options opts = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2937);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2938);opts.addOption("c", "c", false, "toggle -c");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2939);opts.addOption(OptionBuilder.hasOptionalArg().create('e'));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2940);Properties properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2941);properties.setProperty("a", "true");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2942);properties.setProperty("c", "yes");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2943);properties.setProperty("e", "1");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2944);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2945);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2946);assertTrue(cmd.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2947);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2948);properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2949);properties.setProperty("a", "false");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2950);properties.setProperty("c", "no");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2951);properties.setProperty("e", "0");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2952);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2953);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2954);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2955);assertTrue(cmd.hasOption("e")); // this option accepts an argument
        
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2956);properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2957);properties.setProperty("a", "TRUE");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2958);properties.setProperty("c", "nO");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2959);properties.setProperty("e", "TrUe");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2960);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2961);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2962);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2963);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2964);properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2965);properties.setProperty("a", "just a string");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2966);properties.setProperty("e", "");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2967);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2968);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2969);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2970);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2971);properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2972);properties.setProperty("a", "0");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2973);properties.setProperty("c", "1");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2974);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2975);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2976);assertTrue(cmd.hasOption("c"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}} 

    @Test
    public void testPropertyOptionMultipleValues() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2977);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17085at2ap();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionMultipleValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2977,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17085at2ap() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2977);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2978);Options opts = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2979);opts.addOption(OptionBuilder.hasArgs().withValueSeparator(',').create('k'));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2980);Properties properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2981);properties.setProperty( "k", "one,two" );

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2982);String[] values = new String[] { "one", "two" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2983);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2984);assertTrue( cmd.hasOption("k") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2985);assertTrue( Arrays.equals( values, cmd.getOptionValues('k') ) );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testPropertyOverrideValues() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2986);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vhymsk2ay();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOverrideValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2986,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vhymsk2ay() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2986);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2987);Options opts = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2988);opts.addOption(OptionBuilder.hasOptionalArgs(2).create('i'));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2989);opts.addOption(OptionBuilder.hasOptionalArgs().create('j'));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2990);String[] args = new String[] { "-j", "found", "-i", "ink" };

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2991);Properties properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2992);properties.setProperty( "j", "seek" );

        __CLR5_1_11x01x0mxfoy2qn.R.inc(2993);CommandLine cmd = parse(parser, opts, args, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2994);assertTrue( cmd.hasOption("j") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2995);assertEquals( "found", cmd.getOptionValue("j") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2996);assertTrue( cmd.hasOption("i") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2997);assertEquals( "ink", cmd.getOptionValue("i") );
        __CLR5_1_11x01x0mxfoy2qn.R.inc(2998);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testPropertyOptionRequired() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),2999);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1urjv5u2bb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionRequired",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2999,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1urjv5u2bb() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(2999);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3000);Options opts = new Options();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3001);opts.addOption(OptionBuilder.isRequired().create("f"));
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3002);Properties properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3003);properties.setProperty("f", "true");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3004);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3005);assertTrue(cmd.hasOption("f"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testPropertyOptionUnexpected() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),3006);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1os9uyc2bi();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionUnexpected",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3006,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1os9uyc2bi() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(3006);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3007);Options opts = new Options();
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3008);Properties properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3009);properties.setProperty("f", "true");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3010);try {
            __CLR5_1_11x01x0mxfoy2qn.R.inc(3011);parse(parser, opts, null, properties);
            __CLR5_1_11x01x0mxfoy2qn.R.inc(3012);fail("UnrecognizedOptionException expected");
        } catch (UnrecognizedOptionException e) {
            // expected
        }
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}

    @Test
    public void testPropertyOptionGroup() throws Exception
    {__CLR5_1_11x01x0mxfoy2qn.R.globalSliceStart(getClass().getName(),3013);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jime3u2bp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x01x0mxfoy2qn.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x01x0mxfoy2qn.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3013,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jime3u2bp() throws Exception{try{__CLR5_1_11x01x0mxfoy2qn.R.inc(3013);
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3014);Options opts = new Options();
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3015);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3016);group1.addOption(new Option("a", null));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3017);group1.addOption(new Option("b", null));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3018);opts.addOptionGroup(group1);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3019);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3020);group2.addOption(new Option("x", null));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3021);group2.addOption(new Option("y", null));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3022);opts.addOptionGroup(group2);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3023);String[] args = new String[] { "-a" };
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3024);Properties properties = new Properties();
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3025);properties.put("b", "true");
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3026);properties.put("x", "true");
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3027);CommandLine cmd = parse(parser, opts, args, properties);
        
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3028);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3029);assertFalse(cmd.hasOption("b"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3030);assertTrue(cmd.hasOption("x"));
        __CLR5_1_11x01x0mxfoy2qn.R.inc(3031);assertFalse(cmd.hasOption("y"));
    }finally{__CLR5_1_11x01x0mxfoy2qn.R.flushNeeded();}}
}
