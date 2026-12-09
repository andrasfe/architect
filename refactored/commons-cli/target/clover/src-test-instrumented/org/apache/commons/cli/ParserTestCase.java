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
{static class __CLR5_1_11x61x6mxfs945v{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,3038,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    protected CommandLineParser parser;

    protected Options options;

    @Before
    public void setUp()
    {try{__CLR5_1_11x61x6mxfs945v.R.inc(2490);
        __CLR5_1_11x61x6mxfs945v.R.inc(2491);options = new Options()
            .addOption("a", "enable-a", false, "turn [a] on or off")
            .addOption("b", "bfile", true, "set the value of [b]")
            .addOption("c", "copt", false, "turn [c] on or off");
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testSimpleShort() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2492);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15gmla71x8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2492,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15gmla71x8() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2492);
        __CLR5_1_11x61x6mxfs945v.R.inc(2493);String[] args = new String[] { "-a",
                                       "-b", "toast",
                                       "foo", "bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2494);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2495);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2496);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2497);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2498);assertTrue("Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testSimpleLong() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2499);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_183qhtz1xf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2499,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_183qhtz1xf() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2499);
        __CLR5_1_11x61x6mxfs945v.R.inc(2500);String[] args = new String[] { "--enable-a",
                                       "--bfile", "toast",
                                       "foo", "bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2501);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2502);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2503);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2504);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2505);assertTrue( "Confirm arg of --bfile", cl.getOptionValue( "bfile" ).equals( "toast" ) );
        __CLR5_1_11x61x6mxfs945v.R.inc(2506);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testMultiple() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2507);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pj8bhz1xn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultiple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2507,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pj8bhz1xn() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2507);
        __CLR5_1_11x61x6mxfs945v.R.inc(2508);String[] args = new String[] { "-c",
                                       "foobar",
                                       "-b", "toast" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2509);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x61x6mxfs945v.R.inc(2510);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2511);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11x61x6mxfs945v.R.inc(2512);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11x61x6mxfs945v.R.inc(2513);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2514);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2515);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2516);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x61x6mxfs945v.R.inc(2517);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testMultipleWithLong() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2518);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_135tfkb1xy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultipleWithLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2518,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_135tfkb1xy() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2518);
        __CLR5_1_11x61x6mxfs945v.R.inc(2519);String[] args = new String[] { "--copt",
                                       "foobar",
                                       "--bfile", "toast" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2520);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x61x6mxfs945v.R.inc(2521);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2522);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11x61x6mxfs945v.R.inc(2523);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11x61x6mxfs945v.R.inc(2524);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2525);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2526);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2527);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x61x6mxfs945v.R.inc(2528);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOption() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2529);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1grwzr71y9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2529,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1grwzr71y9() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2529);
        __CLR5_1_11x61x6mxfs945v.R.inc(2530);String[] args = new String[] { "-a", "-d", "-b", "toast", "foo", "bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2531);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2532);parser.parse(options, args);
            __CLR5_1_11x61x6mxfs945v.R.inc(2533);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2534);assertEquals("-d", e.getOption());
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testMissingArg() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2535);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tcx6x51yf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2535,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tcx6x51yf() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2535);
        __CLR5_1_11x61x6mxfs945v.R.inc(2536);String[] args = new String[] { "-b" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2537);boolean caught = false;

        __CLR5_1_11x61x6mxfs945v.R.inc(2538);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2539);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2540);caught = true;
            __CLR5_1_11x61x6mxfs945v.R.inc(2541);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11x61x6mxfs945v.R.inc(2542);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testDoubleDash1() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2543);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yd81ur1yn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2543,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yd81ur1yn() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2543);
        __CLR5_1_11x61x6mxfs945v.R.inc(2544);String[] args = new String[] { "--copt",
                                       "--",
                                       "-b", "toast" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2545);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2546);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2547);assertTrue("Confirm -b is not set", !cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2548);assertTrue("Confirm 2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2549);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1yt();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2549,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1yt() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2549);
        __CLR5_1_11x61x6mxfs945v.R.inc(2550);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2551);options.addOption(OptionBuilder.hasArg().create('n'));
        __CLR5_1_11x61x6mxfs945v.R.inc(2552);options.addOption(OptionBuilder.create('m'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2553);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2554);parser.parse(options, new String[]{"-n", "--", "-m"});
            __CLR5_1_11x61x6mxfs945v.R.inc(2555);fail("MissingArgumentException not thrown for option -n");
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2556);assertNotNull("option null", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2557);assertEquals("n", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testSingleDash() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2558);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1idzcwd1z2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2558,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1idzcwd1z2() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2558);
        __CLR5_1_11x61x6mxfs945v.R.inc(2559);String[] args = new String[] { "--copt",
                                       "-b", "-",
                                       "-a",
                                       "-" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2560);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2561);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2562);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2563);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("-"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2564);assertTrue("Confirm 1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x61x6mxfs945v.R.inc(2565);assertTrue("Confirm value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("-"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testStopAtUnexpectedArg() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2566);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1w2sq2t1za();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtUnexpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2566,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1w2sq2t1za() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2566);
        __CLR5_1_11x61x6mxfs945v.R.inc(2567);String[] args = new String[] { "-c",
                                       "foober",
                                       "-b",
                                       "toast" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2568);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x61x6mxfs945v.R.inc(2569);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2570);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testStopAtExpectedArg() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2571);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16fsujm1zf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtExpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2571,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16fsujm1zf() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2571);
        __CLR5_1_11x61x6mxfs945v.R.inc(2572);String[] args = new String[]{"-b", "foo"};

        __CLR5_1_11x61x6mxfs945v.R.inc(2573);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11x61x6mxfs945v.R.inc(2574);assertTrue("Confirm -b is set", cl.hasOption('b'));
        __CLR5_1_11x61x6mxfs945v.R.inc(2575);assertEquals("Confirm -b is set", "foo", cl.getOptionValue('b'));
        __CLR5_1_11x61x6mxfs945v.R.inc(2576);assertTrue("Confirm no extra args: " + cl.getArgList().size(), cl.getArgList().size() == 0);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionShort() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2577);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11vvp4o1zl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2577,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11vvp4o1zl() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2577);
        __CLR5_1_11x61x6mxfs945v.R.inc(2578);String[] args = new String[]{"-z",
                                     "-a",
                                     "-btoast"};

        __CLR5_1_11x61x6mxfs945v.R.inc(2579);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x61x6mxfs945v.R.inc(2580);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2581);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionLong() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2582);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11aqvj61zq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2582,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11aqvj61zq() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2582);
        __CLR5_1_11x61x6mxfs945v.R.inc(2583);String[] args = new String[]{"--zop==1",
                                     "-abtoast",
                                     "--b=bar"};

        __CLR5_1_11x61x6mxfs945v.R.inc(2584);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11x61x6mxfs945v.R.inc(2585);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2586);assertFalse("Confirm -b is not set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2587);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testNegativeArgument() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2588);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1k8jgqd1zw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2588,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1k8jgqd1zw() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2588);
        __CLR5_1_11x61x6mxfs945v.R.inc(2589);String[] args = new String[] { "-b", "-1"} ;

        __CLR5_1_11x61x6mxfs945v.R.inc(2590);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11x61x6mxfs945v.R.inc(2591);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testNegativeOption() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2592);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj200();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2592,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj200() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2592);
        __CLR5_1_11x61x6mxfs945v.R.inc(2593);String[] args = new String[] { "-b", "-1"} ;
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2594);options.addOption("1", false, null);

        __CLR5_1_11x61x6mxfs945v.R.inc(2595);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11x61x6mxfs945v.R.inc(2596);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testArgumentStartingWithHyphen() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2597);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16jfa36205();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testArgumentStartingWithHyphen",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2597,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16jfa36205() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2597);
        __CLR5_1_11x61x6mxfs945v.R.inc(2598);String[] args = new String[]{"-b", "-foo"};

        __CLR5_1_11x61x6mxfs945v.R.inc(2599);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11x61x6mxfs945v.R.inc(2600);assertEquals("-foo", cl.getOptionValue("b"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testShortWithEqual() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2601);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh209();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2601,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh209() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2601);
        __CLR5_1_11x61x6mxfs945v.R.inc(2602);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2603);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2604);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2605);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2606);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testShortWithoutEqual() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2607);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1se6war20f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithoutEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2607,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1se6war20f() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2607);
        __CLR5_1_11x61x6mxfs945v.R.inc(2608);String[] args = new String[] { "-fbar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2609);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2610);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2611);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2612);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testLongWithEqualDoubleDash() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2613);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11degsq20l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2613,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11degsq20l() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2613);
        __CLR5_1_11x61x6mxfs945v.R.inc(2614);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2615);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2616);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2617);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2618);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2619);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr520r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2619,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr520r() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2619);
        __CLR5_1_11x61x6mxfs945v.R.inc(2620);String[] args = new String[] { "-foo=bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2621);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2622);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2623);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2624);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2625);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl20x();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2625,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl20x() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2625);
        __CLR5_1_11x61x6mxfs945v.R.inc(2626);String[] args = new String[] { "-foobar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2627);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2628);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2629);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2630);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2631);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b213();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2631,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b213() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2631);
        __CLR5_1_11x61x6mxfs945v.R.inc(2632);String[] args = new String[] { "-b", "-foobar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2633);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2634);options.addOption(OptionBuilder.withLongOpt("foo").hasOptionalArg().create('f'));
        __CLR5_1_11x61x6mxfs945v.R.inc(2635);options.addOption(OptionBuilder.withLongOpt("bar").hasOptionalArg().create('b'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2636);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2637);assertTrue(cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2638);assertTrue(cl.hasOption("f"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2639);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualDoubleDash() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2640);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pyxxr021c();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2640,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pyxxr021c() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2640);
        __CLR5_1_11x61x6mxfs945v.R.inc(2641);String[] args = new String[] { "--foobar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2642);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2643);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2644);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11x61x6mxfs945v.R.inc(2645);assertFalse(cl.hasOption("foo")); // foo isn't expected to be recognized with a double dash
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument1() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2646);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq21i();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2646,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq21i() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2646);
        __CLR5_1_11x61x6mxfs945v.R.inc(2647);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2648);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2649);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2650);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2651);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2652);assertEquals("--foo=bar", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2653);return;
        }

        __CLR5_1_11x61x6mxfs945v.R.inc(2654);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument2() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2655);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c027o721r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2655,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c027o721r() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2655);
        __CLR5_1_11x61x6mxfs945v.R.inc(2656);String[] args = new String[] { "-foobar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2657);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2658);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2659);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2660);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2661);assertEquals("-foobar", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2662);return;
        }

        __CLR5_1_11x61x6mxfs945v.R.inc(2663);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testShortWithUnexpectedArgument() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2664);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bkns1x220();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithUnexpectedArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2664,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bkns1x220() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2664);
        __CLR5_1_11x61x6mxfs945v.R.inc(2665);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2666);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2667);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2668);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2669);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2670);assertEquals("-f=bar", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2671);return;
        }

        __CLR5_1_11x61x6mxfs945v.R.inc(2672);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testPropertiesOption1() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2673);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1m4t5zy229();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2673,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1m4t5zy229() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2673);
        __CLR5_1_11x61x6mxfs945v.R.inc(2674);String[] args = new String[] { "-Jsource=1.5", "-J", "target", "1.5", "foo" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2675);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2676);options.addOption(OptionBuilder.withValueSeparator().hasArgs(2).create('J'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2677);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2678);List<String> values = Arrays.asList(cl.getOptionValues("J"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2679);assertNotNull("null values", values);
        __CLR5_1_11x61x6mxfs945v.R.inc(2680);assertEquals("number of values", 4, values.size());
        __CLR5_1_11x61x6mxfs945v.R.inc(2681);assertEquals("value 1", "source", values.get(0));
        __CLR5_1_11x61x6mxfs945v.R.inc(2682);assertEquals("value 2", "1.5", values.get(1));
        __CLR5_1_11x61x6mxfs945v.R.inc(2683);assertEquals("value 3", "target", values.get(2));
        __CLR5_1_11x61x6mxfs945v.R.inc(2684);assertEquals("value 4", "1.5", values.get(3));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2685);List<?> argsleft = cl.getArgList();
        __CLR5_1_11x61x6mxfs945v.R.inc(2686);assertEquals("Should be 1 arg left", 1, argsleft.size());
        __CLR5_1_11x61x6mxfs945v.R.inc(2687);assertEquals("Expecting foo", "foo", argsleft.get(0));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testPropertiesOption2() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2688);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pdt4sf22o();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2688,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pdt4sf22o() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2688);
        __CLR5_1_11x61x6mxfs945v.R.inc(2689);String[] args = new String[] { "-Dparam1", "-Dparam2=value2", "-D"};

        __CLR5_1_11x61x6mxfs945v.R.inc(2690);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2691);options.addOption(OptionBuilder.withValueSeparator().hasOptionalArgs(2).create('D'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2692);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2693);Properties props = cl.getOptionProperties("D");
        __CLR5_1_11x61x6mxfs945v.R.inc(2694);assertNotNull("null properties", props);
        __CLR5_1_11x61x6mxfs945v.R.inc(2695);assertEquals("number of properties in " + props, 2, props.size());
        __CLR5_1_11x61x6mxfs945v.R.inc(2696);assertEquals("property 1", "true", props.getProperty("param1"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2697);assertEquals("property 2", "value2", props.getProperty("param2"));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2698);List<?> argsleft = cl.getArgList();
        __CLR5_1_11x61x6mxfs945v.R.inc(2699);assertEquals("Should be no arg left", 0, argsleft.size());
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2700);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj230();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2700,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj230() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2700);
        __CLR5_1_11x61x6mxfs945v.R.inc(2701);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2702);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2703);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2704);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2705);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2706);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2707);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm0237();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2707,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm0237() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2707);
        __CLR5_1_11x61x6mxfs945v.R.inc(2708);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2709);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2710);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2711);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2712);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2713);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2714);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn23e();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2714,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn23e() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2714);
        __CLR5_1_11x61x6mxfs945v.R.inc(2715);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2716);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2717);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2718);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2719);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2720);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2721);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2722);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas623m();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2722,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas623m() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2722);
        __CLR5_1_11x61x6mxfs945v.R.inc(2723);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2724);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2725);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2726);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2727);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2728);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2729);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2730);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr423u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2730,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr423u() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2730);
        __CLR5_1_11x61x6mxfs945v.R.inc(2731);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2732);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2733);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2734);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2735);boolean caught = false;
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2736);try 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2737);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2738);caught = true;
            __CLR5_1_11x61x6mxfs945v.R.inc(2739);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2740);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x61x6mxfs945v.R.inc(2741);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2742);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2743);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl247();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2743,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl247() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2743);
        __CLR5_1_11x61x6mxfs945v.R.inc(2744);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2745);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2746);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2747);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2748);boolean caught = false;
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2749);try 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2750);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2751);caught = true;
            __CLR5_1_11x61x6mxfs945v.R.inc(2752);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2753);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x61x6mxfs945v.R.inc(2754);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2755);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2756);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc224k();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2756,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc224k() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2756);
        __CLR5_1_11x61x6mxfs945v.R.inc(2757);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2758);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2759);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2760);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2761);boolean caught = false;
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2762);try 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2763);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2764);caught = true;
            __CLR5_1_11x61x6mxfs945v.R.inc(2765);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2766);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x61x6mxfs945v.R.inc(2767);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2768);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2769);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j24x();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2769,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j24x() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2769);
        __CLR5_1_11x61x6mxfs945v.R.inc(2770);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2771);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2772);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2773);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2774);boolean caught = false;
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2775);try 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2776);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2777);caught = true;
            __CLR5_1_11x61x6mxfs945v.R.inc(2778);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11x61x6mxfs945v.R.inc(2779);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11x61x6mxfs945v.R.inc(2780);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2781);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2782);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i925a();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2782,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i925a() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2782);
        __CLR5_1_11x61x6mxfs945v.R.inc(2783);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2784);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2785);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2786);options.addOption(OptionBuilder.hasArg().create('v'));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2787);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2788);assertTrue("Confirm --version is set", cl.hasOption("version"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2789);assertTrue("Confirm -v is not set", !cl.hasOption("v"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testWithRequiredOption() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2790);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19lagml25i();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testWithRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2790,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19lagml25i() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2790);
        __CLR5_1_11x61x6mxfs945v.R.inc(2791);String[] args = new String[] { "-b", "file" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2792);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2793);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x61x6mxfs945v.R.inc(2794);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2795);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2796);assertTrue("Confirm -a is NOT set", !cl.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2797);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2798);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2799);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testOptionAndRequiredOption() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2800);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_182kgvp25s();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionAndRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2800,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_182kgvp25s() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2800);
        __CLR5_1_11x61x6mxfs945v.R.inc(2801);String[] args = new String[] { "-a", "-b", "file" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2802);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2803);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x61x6mxfs945v.R.inc(2804);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2805);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2806);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2807);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2808);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2809);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOption()
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2810);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g6vokx262();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2810,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g6vokx262(){try{__CLR5_1_11x61x6mxfs945v.R.inc(2810);
        __CLR5_1_11x61x6mxfs945v.R.inc(2811);String[] args = new String[] { "-a" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2812);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2813);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x61x6mxfs945v.R.inc(2814);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2815);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2816);parser.parse(options,args);
            __CLR5_1_11x61x6mxfs945v.R.inc(2817);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2818);assertEquals( "Incorrect exception message", "Missing required option: b", e.getMessage() );
            __CLR5_1_11x61x6mxfs945v.R.inc(2819);assertTrue(e.getMissingOptions().contains("b"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2820);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOptions()
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2821);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ysjy2626d();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2821,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ysjy2626d(){try{__CLR5_1_11x61x6mxfs945v.R.inc(2821);
        __CLR5_1_11x61x6mxfs945v.R.inc(2822);String[] args = new String[] { "-a" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2823);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2824);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11x61x6mxfs945v.R.inc(2825);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));
        __CLR5_1_11x61x6mxfs945v.R.inc(2826);options.addOption(OptionBuilder.withLongOpt("cfile").hasArg().isRequired().create('c'));

        __CLR5_1_11x61x6mxfs945v.R.inc(2827);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2828);parser.parse(options,args);
            __CLR5_1_11x61x6mxfs945v.R.inc(2829);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2830);assertEquals("Incorrect exception message", "Missing required options: b, c", e.getMessage());
            __CLR5_1_11x61x6mxfs945v.R.inc(2831);assertTrue(e.getMissingOptions().contains("b"));
            __CLR5_1_11x61x6mxfs945v.R.inc(2832);assertTrue(e.getMissingOptions().contains("c"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2833);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testMissingRequiredGroup() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2834);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vnnbjh26q();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2834,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vnnbjh26q() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2834);
        __CLR5_1_11x61x6mxfs945v.R.inc(2835);OptionGroup group = new OptionGroup();
        __CLR5_1_11x61x6mxfs945v.R.inc(2836);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2837);group.addOption(OptionBuilder.create("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2838);group.setRequired(true);

        __CLR5_1_11x61x6mxfs945v.R.inc(2839);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2840);options.addOptionGroup(group);
        __CLR5_1_11x61x6mxfs945v.R.inc(2841);options.addOption(OptionBuilder.isRequired().create("c"));

        __CLR5_1_11x61x6mxfs945v.R.inc(2842);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2843);parser.parse(options, new String[] { "-c" });
            __CLR5_1_11x61x6mxfs945v.R.inc(2844);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2845);assertEquals(1, e.getMissingOptions().size());
            __CLR5_1_11x61x6mxfs945v.R.inc(2846);assertTrue(e.getMissingOptions().get(0) instanceof OptionGroup);
        }
        catch (ParseException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2847);fail("Expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testOptionGroup() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2848);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vi1s2n274();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2848,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vi1s2n274() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2848);
        __CLR5_1_11x61x6mxfs945v.R.inc(2849);OptionGroup group = new OptionGroup();
        __CLR5_1_11x61x6mxfs945v.R.inc(2850);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2851);group.addOption(OptionBuilder.create("b"));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2852);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2853);options.addOptionGroup(group);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2854);parser.parse(options, new String[] { "-b" });
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2855);assertEquals("selected option", "b", group.getSelected());
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testOptionGroupLong() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2856);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_12hxbi327c();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroupLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2856,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_12hxbi327c() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2856);
        __CLR5_1_11x61x6mxfs945v.R.inc(2857);OptionGroup group = new OptionGroup();
        __CLR5_1_11x61x6mxfs945v.R.inc(2858);group.addOption(OptionBuilder.withLongOpt("foo").create());
        __CLR5_1_11x61x6mxfs945v.R.inc(2859);group.addOption(OptionBuilder.withLongOpt("bar").create());
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2860);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2861);options.addOptionGroup(group);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2862);CommandLine cl = parser.parse(options, new String[] { "--bar" });
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2863);assertTrue(cl.hasOption("bar"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2864);assertEquals("selected option", "bar", group.getSelected());
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
    
    @Test
    public void testReuseOptionsTwice() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2865);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kv5yb127l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testReuseOptionsTwice",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2865,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kv5yb127l() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2865);
        __CLR5_1_11x61x6mxfs945v.R.inc(2866);Options opts = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2867);opts.addOption(OptionBuilder.isRequired().create('v'));

        // first parsing
        __CLR5_1_11x61x6mxfs945v.R.inc(2868);parser.parse(opts, new String[] { "-v" });

        __CLR5_1_11x61x6mxfs945v.R.inc(2869);try
        {
            // second parsing, with the same Options instance and an invalid command line
            __CLR5_1_11x61x6mxfs945v.R.inc(2870);parser.parse(opts, new String[0]);
            __CLR5_1_11x61x6mxfs945v.R.inc(2871);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            // expected
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testBursting() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2872);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl27s();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2872,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl27s() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2872);
        __CLR5_1_11x61x6mxfs945v.R.inc(2873);String[] args = new String[] { "-acbtoast", "foo", "bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2874);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2875);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2876);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2877);assertTrue( "Confirm -c is set", cl.hasOption("c") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2878);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2879);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2880);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u3280();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2880,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u3280() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2880);
        __CLR5_1_11x61x6mxfs945v.R.inc(2881);String[] args = new String[] { "-adbtoast", "foo", "bar" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2882);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2883);parser.parse(options, args);
            __CLR5_1_11x61x6mxfs945v.R.inc(2884);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2885);assertEquals("-adbtoast", e.getOption());
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2886);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx286();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2886,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx286() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2886);
        __CLR5_1_11x61x6mxfs945v.R.inc(2887);String[] args = new String[] { "-acb" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2888);boolean caught = false;

        __CLR5_1_11x61x6mxfs945v.R.inc(2889);try
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2890);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11x61x6mxfs945v.R.inc(2891);caught = true;
            __CLR5_1_11x61x6mxfs945v.R.inc(2892);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11x61x6mxfs945v.R.inc(2893);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testStopBursting() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2894);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j28e();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2894,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j28e() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2894);
        __CLR5_1_11x61x6mxfs945v.R.inc(2895);String[] args = new String[] { "-azc" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2896);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x61x6mxfs945v.R.inc(2897);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2898);assertFalse( "Confirm -c is not set", cl.hasOption("c") );

        __CLR5_1_11x61x6mxfs945v.R.inc(2899);assertTrue( "Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x61x6mxfs945v.R.inc(2900);assertTrue(cl.getArgList().contains("zc"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testStopBursting2() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2901);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj28l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2901,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj28l() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2901);
        __CLR5_1_11x61x6mxfs945v.R.inc(2902);String[] args = new String[] { "-c", "foobar", "-btoast" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2903);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11x61x6mxfs945v.R.inc(2904);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2905);assertTrue("Confirm  2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);

        __CLR5_1_11x61x6mxfs945v.R.inc(2906);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11x61x6mxfs945v.R.inc(2907);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2908);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2909);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2910);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11x61x6mxfs945v.R.inc(2911);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testUnlimitedArgs() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2912);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15t742528w();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnlimitedArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2912,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15t742528w() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2912);
        __CLR5_1_11x61x6mxfs945v.R.inc(2913);String[] args = new String[]{"-e", "one", "two", "-f", "alpha"};

        __CLR5_1_11x61x6mxfs945v.R.inc(2914);Options options = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2915);options.addOption(OptionBuilder.hasArgs().create("e"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2916);options.addOption(OptionBuilder.hasArgs().create("f"));

        __CLR5_1_11x61x6mxfs945v.R.inc(2917);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11x61x6mxfs945v.R.inc(2918);assertTrue("Confirm -e is set", cl.hasOption("e"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2919);assertEquals("number of arg for -e", 2, cl.getOptionValues("e").length);
        __CLR5_1_11x61x6mxfs945v.R.inc(2920);assertTrue("Confirm -f is set", cl.hasOption("f"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2921);assertEquals("number of arg for -f", 1, cl.getOptionValues("f").length);
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @SuppressWarnings("deprecation")
    private CommandLine parse(CommandLineParser parser, Options opts, String[] args, Properties properties) throws ParseException {try{__CLR5_1_11x61x6mxfs945v.R.inc(2922);
        __CLR5_1_11x61x6mxfs945v.R.inc(2923);if ((((parser instanceof Parser)&&(__CLR5_1_11x61x6mxfs945v.R.iget(2924)!=0|true))||(__CLR5_1_11x61x6mxfs945v.R.iget(2925)==0&false))) {{
            __CLR5_1_11x61x6mxfs945v.R.inc(2926);return ((Parser) parser).parse(opts, args, properties);
        } }else {__CLR5_1_11x61x6mxfs945v.R.inc(2927);if ((((parser instanceof DefaultParser)&&(__CLR5_1_11x61x6mxfs945v.R.iget(2928)!=0|true))||(__CLR5_1_11x61x6mxfs945v.R.iget(2929)==0&false))) {{
            __CLR5_1_11x61x6mxfs945v.R.inc(2930);return ((DefaultParser) parser).parse(opts, args, properties);
        } }else {{
            __CLR5_1_11x61x6mxfs945v.R.inc(2931);throw new UnsupportedOperationException("Default options not supported by this parser");
        }
    }}}finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionSingularValue() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2932);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1l2hv3929g();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionSingularValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2932,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1l2hv3929g() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2932);
        __CLR5_1_11x61x6mxfs945v.R.inc(2933);Options opts = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2934);opts.addOption(OptionBuilder.hasOptionalArgs(2).withLongOpt("hide").create());        
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2935);Properties properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2936);properties.setProperty( "hide", "seek" );

        __CLR5_1_11x61x6mxfs945v.R.inc(2937);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(2938);assertTrue( cmd.hasOption("hide") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2939);assertEquals( "seek", cmd.getOptionValue("hide") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2940);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionFlags() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2941);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vt3w1e29p();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionFlags",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2941,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vt3w1e29p() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2941);
        __CLR5_1_11x61x6mxfs945v.R.inc(2942);Options opts = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2943);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11x61x6mxfs945v.R.inc(2944);opts.addOption("c", "c", false, "toggle -c");
        __CLR5_1_11x61x6mxfs945v.R.inc(2945);opts.addOption(OptionBuilder.hasOptionalArg().create('e'));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2946);Properties properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2947);properties.setProperty("a", "true");
        __CLR5_1_11x61x6mxfs945v.R.inc(2948);properties.setProperty("c", "yes");
        __CLR5_1_11x61x6mxfs945v.R.inc(2949);properties.setProperty("e", "1");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2950);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(2951);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2952);assertTrue(cmd.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2953);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2954);properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2955);properties.setProperty("a", "false");
        __CLR5_1_11x61x6mxfs945v.R.inc(2956);properties.setProperty("c", "no");
        __CLR5_1_11x61x6mxfs945v.R.inc(2957);properties.setProperty("e", "0");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2958);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(2959);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2960);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2961);assertTrue(cmd.hasOption("e")); // this option accepts an argument
        
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2962);properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2963);properties.setProperty("a", "TRUE");
        __CLR5_1_11x61x6mxfs945v.R.inc(2964);properties.setProperty("c", "nO");
        __CLR5_1_11x61x6mxfs945v.R.inc(2965);properties.setProperty("e", "TrUe");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2966);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(2967);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2968);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2969);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2970);properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2971);properties.setProperty("a", "just a string");
        __CLR5_1_11x61x6mxfs945v.R.inc(2972);properties.setProperty("e", "");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2973);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(2974);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2975);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2976);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2977);properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2978);properties.setProperty("a", "0");
        __CLR5_1_11x61x6mxfs945v.R.inc(2979);properties.setProperty("c", "1");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2980);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(2981);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(2982);assertTrue(cmd.hasOption("c"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}} 

    @Test
    public void testPropertyOptionMultipleValues() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2983);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17085at2av();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionMultipleValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2983,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17085at2av() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2983);
        __CLR5_1_11x61x6mxfs945v.R.inc(2984);Options opts = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2985);opts.addOption(OptionBuilder.hasArgs().withValueSeparator(',').create('k'));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2986);Properties properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2987);properties.setProperty( "k", "one,two" );

        __CLR5_1_11x61x6mxfs945v.R.inc(2988);String[] values = new String[] { "one", "two" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2989);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(2990);assertTrue( cmd.hasOption("k") );
        __CLR5_1_11x61x6mxfs945v.R.inc(2991);assertTrue( Arrays.equals( values, cmd.getOptionValues('k') ) );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testPropertyOverrideValues() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),2992);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vhymsk2b4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOverrideValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2992,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vhymsk2b4() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(2992);
        __CLR5_1_11x61x6mxfs945v.R.inc(2993);Options opts = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(2994);opts.addOption(OptionBuilder.hasOptionalArgs(2).create('i'));
        __CLR5_1_11x61x6mxfs945v.R.inc(2995);opts.addOption(OptionBuilder.hasOptionalArgs().create('j'));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(2996);String[] args = new String[] { "-j", "found", "-i", "ink" };

        __CLR5_1_11x61x6mxfs945v.R.inc(2997);Properties properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(2998);properties.setProperty( "j", "seek" );

        __CLR5_1_11x61x6mxfs945v.R.inc(2999);CommandLine cmd = parse(parser, opts, args, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(3000);assertTrue( cmd.hasOption("j") );
        __CLR5_1_11x61x6mxfs945v.R.inc(3001);assertEquals( "found", cmd.getOptionValue("j") );
        __CLR5_1_11x61x6mxfs945v.R.inc(3002);assertTrue( cmd.hasOption("i") );
        __CLR5_1_11x61x6mxfs945v.R.inc(3003);assertEquals( "ink", cmd.getOptionValue("i") );
        __CLR5_1_11x61x6mxfs945v.R.inc(3004);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionRequired() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),3005);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1urjv5u2bh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionRequired",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3005,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1urjv5u2bh() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(3005);
        __CLR5_1_11x61x6mxfs945v.R.inc(3006);Options opts = new Options();
        __CLR5_1_11x61x6mxfs945v.R.inc(3007);opts.addOption(OptionBuilder.isRequired().create("f"));
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3008);Properties properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(3009);properties.setProperty("f", "true");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3010);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11x61x6mxfs945v.R.inc(3011);assertTrue(cmd.hasOption("f"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionUnexpected() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),3012);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1os9uyc2bo();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionUnexpected",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3012,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1os9uyc2bo() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(3012);
        __CLR5_1_11x61x6mxfs945v.R.inc(3013);Options opts = new Options();
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3014);Properties properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(3015);properties.setProperty("f", "true");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3016);try {
            __CLR5_1_11x61x6mxfs945v.R.inc(3017);parse(parser, opts, null, properties);
            __CLR5_1_11x61x6mxfs945v.R.inc(3018);fail("UnrecognizedOptionException expected");
        } catch (UnrecognizedOptionException e) {
            // expected
        }
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionGroup() throws Exception
    {__CLR5_1_11x61x6mxfs945v.R.globalSliceStart(getClass().getName(),3019);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jime3u2bv();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11x61x6mxfs945v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11x61x6mxfs945v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3019,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jime3u2bv() throws Exception{try{__CLR5_1_11x61x6mxfs945v.R.inc(3019);
        __CLR5_1_11x61x6mxfs945v.R.inc(3020);Options opts = new Options();
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3021);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11x61x6mxfs945v.R.inc(3022);group1.addOption(new Option("a", null));
        __CLR5_1_11x61x6mxfs945v.R.inc(3023);group1.addOption(new Option("b", null));
        __CLR5_1_11x61x6mxfs945v.R.inc(3024);opts.addOptionGroup(group1);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3025);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11x61x6mxfs945v.R.inc(3026);group2.addOption(new Option("x", null));
        __CLR5_1_11x61x6mxfs945v.R.inc(3027);group2.addOption(new Option("y", null));
        __CLR5_1_11x61x6mxfs945v.R.inc(3028);opts.addOptionGroup(group2);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3029);String[] args = new String[] { "-a" };
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3030);Properties properties = new Properties();
        __CLR5_1_11x61x6mxfs945v.R.inc(3031);properties.put("b", "true");
        __CLR5_1_11x61x6mxfs945v.R.inc(3032);properties.put("x", "true");
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3033);CommandLine cmd = parse(parser, opts, args, properties);
        
        __CLR5_1_11x61x6mxfs945v.R.inc(3034);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11x61x6mxfs945v.R.inc(3035);assertFalse(cmd.hasOption("b"));
        __CLR5_1_11x61x6mxfs945v.R.inc(3036);assertTrue(cmd.hasOption("x"));
        __CLR5_1_11x61x6mxfs945v.R.inc(3037);assertFalse(cmd.hasOption("y"));
    }finally{__CLR5_1_11x61x6mxfs945v.R.flushNeeded();}}
}
