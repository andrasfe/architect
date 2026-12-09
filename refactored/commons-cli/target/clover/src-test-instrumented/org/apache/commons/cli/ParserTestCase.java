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
{static class __CLR5_1_11y01y0mxfoju7v{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,3068,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    protected CommandLineParser parser;

    protected Options options;

    @Before
    public void setUp()
    {try{__CLR5_1_11y01y0mxfoju7v.R.inc(2520);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2521);options = new Options()
            .addOption("a", "enable-a", false, "turn [a] on or off")
            .addOption("b", "bfile", true, "set the value of [b]")
            .addOption("c", "copt", false, "turn [c] on or off");
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testSimpleShort() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2522);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15gmla71y2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2522,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15gmla71y2() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2522);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2523);String[] args = new String[] { "-a",
                                       "-b", "toast",
                                       "foo", "bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2524);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2525);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2526);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2527);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2528);assertTrue("Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testSimpleLong() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2529);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_183qhtz1y9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSimpleLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2529,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_183qhtz1y9() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2529);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2530);String[] args = new String[] { "--enable-a",
                                       "--bfile", "toast",
                                       "foo", "bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2531);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2532);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2533);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2534);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2535);assertTrue( "Confirm arg of --bfile", cl.getOptionValue( "bfile" ).equals( "toast" ) );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2536);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testMultiple() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2537);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pj8bhz1yh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultiple",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2537,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pj8bhz1yh() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2537);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2538);String[] args = new String[] { "-c",
                                       "foobar",
                                       "-b", "toast" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2539);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2540);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2541);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2542);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11y01y0mxfoju7v.R.inc(2543);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2544);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2545);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2546);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2547);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testMultipleWithLong() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2548);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_135tfkb1ys();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMultipleWithLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2548,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_135tfkb1ys() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2548);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2549);String[] args = new String[] { "--copt",
                                       "foobar",
                                       "--bfile", "toast" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2550);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2551);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2552);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2553);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11y01y0mxfoju7v.R.inc(2554);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2555);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2556);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2557);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2558);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOption() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2559);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1grwzr71z3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2559,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1grwzr71z3() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2559);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2560);String[] args = new String[] { "-a", "-d", "-b", "toast", "foo", "bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2561);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2562);parser.parse(options, args);
            __CLR5_1_11y01y0mxfoju7v.R.inc(2563);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2564);assertEquals("-d", e.getOption());
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testMissingArg() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2565);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tcx6x51z9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2565,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tcx6x51z9() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2565);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2566);String[] args = new String[] { "-b" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2567);boolean caught = false;

        __CLR5_1_11y01y0mxfoju7v.R.inc(2568);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2569);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2570);caught = true;
            __CLR5_1_11y01y0mxfoju7v.R.inc(2571);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11y01y0mxfoju7v.R.inc(2572);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testDoubleDash1() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2573);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yd81ur1zh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2573,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yd81ur1zh() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2573);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2574);String[] args = new String[] { "--copt",
                                       "--",
                                       "-b", "toast" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2575);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2576);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2577);assertTrue("Confirm -b is not set", !cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2578);assertTrue("Confirm 2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2579);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1zn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2579,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1zn() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2579);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2580);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2581);options.addOption(OptionBuilder.hasArg().create('n'));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2582);options.addOption(OptionBuilder.create('m'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2583);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2584);parser.parse(options, new String[]{"-n", "--", "-m"});
            __CLR5_1_11y01y0mxfoju7v.R.inc(2585);fail("MissingArgumentException not thrown for option -n");
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2586);assertNotNull("option null", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2587);assertEquals("n", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testSingleDash() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2588);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1idzcwd1zw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2588,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1idzcwd1zw() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2588);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2589);String[] args = new String[] { "--copt",
                                       "-b", "-",
                                       "-a",
                                       "-" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2590);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2591);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2592);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2593);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("-"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2594);assertTrue("Confirm 1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2595);assertTrue("Confirm value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("-"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testStopAtUnexpectedArg() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2596);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1w2sq2t204();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtUnexpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2596,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1w2sq2t204() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2596);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2597);String[] args = new String[] { "-c",
                                       "foober",
                                       "-b",
                                       "toast" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2598);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2599);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2600);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testStopAtExpectedArg() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2601);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16fsujm209();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtExpectedArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2601,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16fsujm209() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2601);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2602);String[] args = new String[]{"-b", "foo"};

        __CLR5_1_11y01y0mxfoju7v.R.inc(2603);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2604);assertTrue("Confirm -b is set", cl.hasOption('b'));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2605);assertEquals("Confirm -b is set", "foo", cl.getOptionValue('b'));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2606);assertTrue("Confirm no extra args: " + cl.getArgList().size(), cl.getArgList().size() == 0);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionShort() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2607);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11vvp4o20f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionShort",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2607,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11vvp4o20f() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2607);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2608);String[] args = new String[]{"-z",
                                     "-a",
                                     "-btoast"};

        __CLR5_1_11y01y0mxfoju7v.R.inc(2609);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2610);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2611);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testStopAtNonOptionLong() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2612);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11aqvj620k();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopAtNonOptionLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2612,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11aqvj620k() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2612);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2613);String[] args = new String[]{"--zop==1",
                                     "-abtoast",
                                     "--b=bar"};

        __CLR5_1_11y01y0mxfoju7v.R.inc(2614);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2615);assertFalse("Confirm -a is not set", cl.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2616);assertFalse("Confirm -b is not set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2617);assertTrue("Confirm  3 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 3);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testNegativeArgument() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2618);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1k8jgqd20q();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2618,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1k8jgqd20q() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2618);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2619);String[] args = new String[] { "-b", "-1"} ;

        __CLR5_1_11y01y0mxfoju7v.R.inc(2620);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2621);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testNegativeOption() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2622);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj20u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2622,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj20u() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2622);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2623);String[] args = new String[] { "-b", "-1"} ;
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2624);options.addOption("1", false, null);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2625);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2626);assertEquals("-1", cl.getOptionValue("b"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testArgumentStartingWithHyphen() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2627);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16jfa3620z();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testArgumentStartingWithHyphen",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2627,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16jfa3620z() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2627);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2628);String[] args = new String[]{"-b", "-foo"};

        __CLR5_1_11y01y0mxfoju7v.R.inc(2629);CommandLine cl = parser.parse(options, args);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2630);assertEquals("-foo", cl.getOptionValue("b"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testShortWithEqual() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2631);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh213();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2631,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh213() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2631);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2632);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2633);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2634);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2635);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2636);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testShortWithoutEqual() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2637);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1se6war219();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithoutEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2637,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1se6war219() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2637);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2638);String[] args = new String[] { "-fbar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2639);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2640);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2641);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2642);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testLongWithEqualDoubleDash() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2643);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11degsq21f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2643,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11degsq21f() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2643);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2644);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2645);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2646);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2647);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2648);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2649);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr521l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2649,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr521l() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2649);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2650);String[] args = new String[] { "-foo=bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2651);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2652);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2653);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2654);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2655);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl21r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2655,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl21r() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2655);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2656);String[] args = new String[] { "-foobar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2657);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2658);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2659);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2660);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2661);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b21x();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2661,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b21x() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2661);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2662);String[] args = new String[] { "-b", "-foobar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2663);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2664);options.addOption(OptionBuilder.withLongOpt("foo").hasOptionalArg().create('f'));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2665);options.addOption(OptionBuilder.withLongOpt("bar").hasOptionalArg().create('b'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2666);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2667);assertTrue(cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2668);assertTrue(cl.hasOption("f"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2669);assertEquals("bar", cl.getOptionValue("foo"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testLongWithoutEqualDoubleDash() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2670);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pyxxr0226();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithoutEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2670,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pyxxr0226() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2670);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2671);String[] args = new String[] { "--foobar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2672);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2673);options.addOption(OptionBuilder.withLongOpt("foo").hasArg().create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2674);CommandLine cl = parser.parse(options, args, true);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2675);assertFalse(cl.hasOption("foo")); // foo isn't expected to be recognized with a double dash
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument1() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2676);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq22c();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2676,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq22c() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2676);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2677);String[] args = new String[] { "--foo=bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2678);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2679);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2680);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2681);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2682);assertEquals("--foo=bar", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2683);return;
        }

        __CLR5_1_11y01y0mxfoju7v.R.inc(2684);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testLongWithUnexpectedArgument2() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2685);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c027o722l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testLongWithUnexpectedArgument2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2685,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c027o722l() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2685);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2686);String[] args = new String[] { "-foobar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2687);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2688);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2689);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2690);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2691);assertEquals("-foobar", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2692);return;
        }

        __CLR5_1_11y01y0mxfoju7v.R.inc(2693);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testShortWithUnexpectedArgument() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2694);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bkns1x22u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testShortWithUnexpectedArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2694,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bkns1x22u() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2694);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2695);String[] args = new String[] { "-f=bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2696);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2697);options.addOption(OptionBuilder.withLongOpt("foo").create('f'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2698);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2699);parser.parse(options, args);
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2700);assertEquals("-f=bar", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2701);return;
        }

        __CLR5_1_11y01y0mxfoju7v.R.inc(2702);fail("UnrecognizedOptionException not thrown");
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testPropertiesOption1() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2703);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1m4t5zy233();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2703,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1m4t5zy233() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2703);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2704);String[] args = new String[] { "-Jsource=1.5", "-J", "target", "1.5", "foo" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2705);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2706);options.addOption(OptionBuilder.withValueSeparator().hasArgs(2).create('J'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2707);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2708);List<String> values = Arrays.asList(cl.getOptionValues("J"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2709);assertNotNull("null values", values);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2710);assertEquals("number of values", 4, values.size());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2711);assertEquals("value 1", "source", values.get(0));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2712);assertEquals("value 2", "1.5", values.get(1));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2713);assertEquals("value 3", "target", values.get(2));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2714);assertEquals("value 4", "1.5", values.get(3));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2715);List<?> argsleft = cl.getArgList();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2716);assertEquals("Should be 1 arg left", 1, argsleft.size());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2717);assertEquals("Expecting foo", "foo", argsleft.get(0));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testPropertiesOption2() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2718);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pdt4sf23i();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertiesOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2718,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pdt4sf23i() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2718);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2719);String[] args = new String[] { "-Dparam1", "-Dparam2=value2", "-D"};

        __CLR5_1_11y01y0mxfoju7v.R.inc(2720);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2721);options.addOption(OptionBuilder.withValueSeparator().hasOptionalArgs(2).create('D'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2722);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2723);Properties props = cl.getOptionProperties("D");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2724);assertNotNull("null properties", props);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2725);assertEquals("number of properties in " + props, 2, props.size());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2726);assertEquals("property 1", "true", props.getProperty("param1"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2727);assertEquals("property 2", "value2", props.getProperty("param2"));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2728);List<?> argsleft = cl.getArgList();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2729);assertEquals("Should be no arg left", 0, argsleft.size());
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2730);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj23u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2730,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj23u() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2730);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2731);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2732);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2733);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2734);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2735);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2736);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2737);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm0241();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2737,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm0241() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2737);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2738);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2739);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2740);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2741);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2742);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2743);assertTrue("Confirm --version is set", cl.hasOption("version"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2744);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn248();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2744,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn248() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2744);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2745);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2746);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2747);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2748);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2749);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2750);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2751);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2752);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas624g();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2752,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas624g() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2752);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2753);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2754);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2755);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2756);options.addOption(OptionBuilder.withLongOpt("help").create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2757);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2758);assertTrue("Confirm --verbose is set", cl.hasOption("verbose"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2759);assertEquals("1", cl.getOptionValue("verbose"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2760);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr424o();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2760,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr424o() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2760);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2761);String[] args = new String[] { "--ver" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2762);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2763);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2764);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2765);boolean caught = false;
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2766);try 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2767);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2768);caught = true;
            __CLR5_1_11y01y0mxfoju7v.R.inc(2769);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2770);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2771);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2772);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2773);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl251();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2773,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl251() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2773);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2774);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2775);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2776);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2777);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2778);boolean caught = false;
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2779);try 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2780);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2781);caught = true;
            __CLR5_1_11y01y0mxfoju7v.R.inc(2782);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2783);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2784);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2785);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2786);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc225e();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2786,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc225e() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2786);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2787);String[] args = new String[] { "--ver=1" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2788);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2789);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2790);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2791);boolean caught = false;
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2792);try 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2793);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2794);caught = true;
            __CLR5_1_11y01y0mxfoju7v.R.inc(2795);assertEquals("Partial option", "--ver", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2796);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2797);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2798);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2799);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j25r();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2799,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j25r() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2799);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2800);String[] args = new String[] { "-ver=1" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2801);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2802);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2803);options.addOption(OptionBuilder.withLongOpt("verbose").hasOptionalArg().create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2804);boolean caught = false;
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2805);try 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2806);parser.parse(options, args);
        }
        catch (AmbiguousOptionException e) 
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2807);caught = true;
            __CLR5_1_11y01y0mxfoju7v.R.inc(2808);assertEquals("Partial option", "-ver", e.getOption());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2809);assertNotNull("Matching options null", e.getMatchingOptions());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2810);assertEquals("Matching options size", 2, e.getMatchingOptions().size());
        }
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2811);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2812);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i9264();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2812,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i9264() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2812);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2813);String[] args = new String[] { "-ver" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2814);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2815);options.addOption(OptionBuilder.withLongOpt("version").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2816);options.addOption(OptionBuilder.hasArg().create('v'));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2817);CommandLine cl = parser.parse(options, args);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2818);assertTrue("Confirm --version is set", cl.hasOption("version"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2819);assertTrue("Confirm -v is not set", !cl.hasOption("v"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testWithRequiredOption() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2820);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19lagml26c();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testWithRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2820,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19lagml26c() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2820);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2821);String[] args = new String[] { "-b", "file" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2822);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2823);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2824);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2825);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2826);assertTrue("Confirm -a is NOT set", !cl.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2827);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2828);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2829);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testOptionAndRequiredOption() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2830);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_182kgvp26m();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionAndRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2830,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_182kgvp26m() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2830);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2831);String[] args = new String[] { "-a", "-b", "file" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2832);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2833);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2834);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2835);CommandLine cl = parser.parse(options,args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2836);assertTrue("Confirm -a is set", cl.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2837);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2838);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("file"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2839);assertTrue("Confirm NO of extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOption()
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2840);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g6vokx26w();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2840,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g6vokx26w(){try{__CLR5_1_11y01y0mxfoju7v.R.inc(2840);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2841);String[] args = new String[] { "-a" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2842);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2843);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2844);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2845);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2846);parser.parse(options,args);
            __CLR5_1_11y01y0mxfoju7v.R.inc(2847);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2848);assertEquals( "Incorrect exception message", "Missing required option: b", e.getMessage() );
            __CLR5_1_11y01y0mxfoju7v.R.inc(2849);assertTrue(e.getMissingOptions().contains("b"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2850);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testMissingRequiredOptions()
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2851);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ysjy26277();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2851,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ysjy26277(){try{__CLR5_1_11y01y0mxfoju7v.R.inc(2851);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2852);String[] args = new String[] { "-a" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2853);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2854);options.addOption("a", "enable-a", false, null);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2855);options.addOption(OptionBuilder.withLongOpt("bfile").hasArg().isRequired().create('b'));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2856);options.addOption(OptionBuilder.withLongOpt("cfile").hasArg().isRequired().create('c'));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2857);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2858);parser.parse(options,args);
            __CLR5_1_11y01y0mxfoju7v.R.inc(2859);fail("exception should have been thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2860);assertEquals("Incorrect exception message", "Missing required options: b, c", e.getMessage());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2861);assertTrue(e.getMissingOptions().contains("b"));
            __CLR5_1_11y01y0mxfoju7v.R.inc(2862);assertTrue(e.getMissingOptions().contains("c"));
        }
        catch (ParseException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2863);fail("expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testMissingRequiredGroup() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2864);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vnnbjh27k();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingRequiredGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2864,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vnnbjh27k() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2864);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2865);OptionGroup group = new OptionGroup();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2866);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2867);group.addOption(OptionBuilder.create("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2868);group.setRequired(true);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2869);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2870);options.addOptionGroup(group);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2871);options.addOption(OptionBuilder.isRequired().create("c"));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2872);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2873);parser.parse(options, new String[] { "-c" });
            __CLR5_1_11y01y0mxfoju7v.R.inc(2874);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2875);assertEquals(1, e.getMissingOptions().size());
            __CLR5_1_11y01y0mxfoju7v.R.inc(2876);assertTrue(e.getMissingOptions().get(0) instanceof OptionGroup);
        }
        catch (ParseException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2877);fail("Expected to catch MissingOptionException");
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testOptionGroup() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2878);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vi1s2n27y();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2878,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vi1s2n27y() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2878);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2879);OptionGroup group = new OptionGroup();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2880);group.addOption(OptionBuilder.create("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2881);group.addOption(OptionBuilder.create("b"));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2882);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2883);options.addOptionGroup(group);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2884);parser.parse(options, new String[] { "-b" });
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2885);assertEquals("selected option", "b", group.getSelected());
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testOptionGroupLong() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2886);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_12hxbi3286();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testOptionGroupLong",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2886,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_12hxbi3286() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2886);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2887);OptionGroup group = new OptionGroup();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2888);group.addOption(OptionBuilder.withLongOpt("foo").create());
        __CLR5_1_11y01y0mxfoju7v.R.inc(2889);group.addOption(OptionBuilder.withLongOpt("bar").create());
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2890);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2891);options.addOptionGroup(group);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2892);CommandLine cl = parser.parse(options, new String[] { "--bar" });
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2893);assertTrue(cl.hasOption("bar"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2894);assertEquals("selected option", "bar", group.getSelected());
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
    
    @Test
    public void testReuseOptionsTwice() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2895);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kv5yb128f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testReuseOptionsTwice",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2895,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kv5yb128f() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2895);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2896);Options opts = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2897);opts.addOption(OptionBuilder.isRequired().create('v'));

        // first parsing
        __CLR5_1_11y01y0mxfoju7v.R.inc(2898);parser.parse(opts, new String[] { "-v" });

        __CLR5_1_11y01y0mxfoju7v.R.inc(2899);try
        {
            // second parsing, with the same Options instance and an invalid command line
            __CLR5_1_11y01y0mxfoju7v.R.inc(2900);parser.parse(opts, new String[0]);
            __CLR5_1_11y01y0mxfoju7v.R.inc(2901);fail("MissingOptionException not thrown");
        }
        catch (MissingOptionException e)
        {
            // expected
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testBursting() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2902);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl28m();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2902,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl28m() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2902);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2903);String[] args = new String[] { "-acbtoast", "foo", "bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2904);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2905);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2906);assertTrue( "Confirm -b is set", cl.hasOption("b") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2907);assertTrue( "Confirm -c is set", cl.hasOption("c") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2908);assertTrue( "Confirm arg of -b", cl.getOptionValue("b").equals("toast") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2909);assertTrue( "Confirm size of extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2910);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u328u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2910,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u328u() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2910);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2911);String[] args = new String[] { "-adbtoast", "foo", "bar" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2912);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2913);parser.parse(options, args);
            __CLR5_1_11y01y0mxfoju7v.R.inc(2914);fail("UnrecognizedOptionException wasn't thrown");
        }
        catch (UnrecognizedOptionException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2915);assertEquals("-adbtoast", e.getOption());
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2916);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx290();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2916,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx290() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2916);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2917);String[] args = new String[] { "-acb" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2918);boolean caught = false;

        __CLR5_1_11y01y0mxfoju7v.R.inc(2919);try
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2920);parser.parse(options, args);
        }
        catch (MissingArgumentException e)
        {
            __CLR5_1_11y01y0mxfoju7v.R.inc(2921);caught = true;
            __CLR5_1_11y01y0mxfoju7v.R.inc(2922);assertEquals("option missing an argument", "b", e.getOption().getOpt());
        }

        __CLR5_1_11y01y0mxfoju7v.R.inc(2923);assertTrue( "Confirm MissingArgumentException caught", caught );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testStopBursting() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2924);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j298();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2924,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j298() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2924);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2925);String[] args = new String[] { "-azc" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2926);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2927);assertTrue( "Confirm -a is set", cl.hasOption("a") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2928);assertFalse( "Confirm -c is not set", cl.hasOption("c") );

        __CLR5_1_11y01y0mxfoju7v.R.inc(2929);assertTrue( "Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2930);assertTrue(cl.getArgList().contains("zc"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testStopBursting2() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2931);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj29f();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2931,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj29f() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2931);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2932);String[] args = new String[] { "-c", "foobar", "-btoast" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(2933);CommandLine cl = parser.parse(options, args, true);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2934);assertTrue("Confirm -c is set", cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2935);assertTrue("Confirm  2 extra args: " + cl.getArgList().size(), cl.getArgList().size() == 2);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2936);cl = parser.parse(options, cl.getArgs());

        __CLR5_1_11y01y0mxfoju7v.R.inc(2937);assertTrue("Confirm -c is not set", !cl.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2938);assertTrue("Confirm -b is set", cl.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2939);assertTrue("Confirm arg of -b", cl.getOptionValue("b").equals("toast"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2940);assertTrue("Confirm  1 extra arg: " + cl.getArgList().size(), cl.getArgList().size() == 1);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2941);assertTrue("Confirm  value of extra arg: " + cl.getArgList().get(0), cl.getArgList().get(0).equals("foobar"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testUnlimitedArgs() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2942);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15t742529q();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testUnlimitedArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2942,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15t742529q() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2942);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2943);String[] args = new String[]{"-e", "one", "two", "-f", "alpha"};

        __CLR5_1_11y01y0mxfoju7v.R.inc(2944);Options options = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2945);options.addOption(OptionBuilder.hasArgs().create("e"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2946);options.addOption(OptionBuilder.hasArgs().create("f"));

        __CLR5_1_11y01y0mxfoju7v.R.inc(2947);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11y01y0mxfoju7v.R.inc(2948);assertTrue("Confirm -e is set", cl.hasOption("e"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2949);assertEquals("number of arg for -e", 2, cl.getOptionValues("e").length);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2950);assertTrue("Confirm -f is set", cl.hasOption("f"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2951);assertEquals("number of arg for -f", 1, cl.getOptionValues("f").length);
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @SuppressWarnings("deprecation")
    private CommandLine parse(CommandLineParser parser, Options opts, String[] args, Properties properties) throws ParseException {try{__CLR5_1_11y01y0mxfoju7v.R.inc(2952);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2953);if ((((parser instanceof Parser)&&(__CLR5_1_11y01y0mxfoju7v.R.iget(2954)!=0|true))||(__CLR5_1_11y01y0mxfoju7v.R.iget(2955)==0&false))) {{
            __CLR5_1_11y01y0mxfoju7v.R.inc(2956);return ((Parser) parser).parse(opts, args, properties);
        } }else {__CLR5_1_11y01y0mxfoju7v.R.inc(2957);if ((((parser instanceof DefaultParser)&&(__CLR5_1_11y01y0mxfoju7v.R.iget(2958)!=0|true))||(__CLR5_1_11y01y0mxfoju7v.R.iget(2959)==0&false))) {{
            __CLR5_1_11y01y0mxfoju7v.R.inc(2960);return ((DefaultParser) parser).parse(opts, args, properties);
        } }else {{
            __CLR5_1_11y01y0mxfoju7v.R.inc(2961);throw new UnsupportedOperationException("Default options not supported by this parser");
        }
    }}}finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionSingularValue() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2962);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1l2hv392aa();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionSingularValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2962,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1l2hv392aa() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2962);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2963);Options opts = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2964);opts.addOption(OptionBuilder.hasOptionalArgs(2).withLongOpt("hide").create());        
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2965);Properties properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2966);properties.setProperty( "hide", "seek" );

        __CLR5_1_11y01y0mxfoju7v.R.inc(2967);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2968);assertTrue( cmd.hasOption("hide") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2969);assertEquals( "seek", cmd.getOptionValue("hide") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(2970);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionFlags() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),2971);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vt3w1e2aj();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionFlags",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2971,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vt3w1e2aj() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(2971);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2972);Options opts = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2973);opts.addOption("a", false, "toggle -a");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2974);opts.addOption("c", "c", false, "toggle -c");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2975);opts.addOption(OptionBuilder.hasOptionalArg().create('e'));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2976);Properties properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2977);properties.setProperty("a", "true");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2978);properties.setProperty("c", "yes");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2979);properties.setProperty("e", "1");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2980);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2981);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2982);assertTrue(cmd.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2983);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2984);properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2985);properties.setProperty("a", "false");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2986);properties.setProperty("c", "no");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2987);properties.setProperty("e", "0");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2988);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2989);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2990);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2991);assertTrue(cmd.hasOption("e")); // this option accepts an argument
        
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2992);properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(2993);properties.setProperty("a", "TRUE");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2994);properties.setProperty("c", "nO");
        __CLR5_1_11y01y0mxfoju7v.R.inc(2995);properties.setProperty("e", "TrUe");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(2996);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(2997);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2998);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(2999);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3000);properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3001);properties.setProperty("a", "just a string");
        __CLR5_1_11y01y0mxfoju7v.R.inc(3002);properties.setProperty("e", "");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3003);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3004);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3005);assertTrue(!cmd.hasOption("c"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3006);assertTrue(cmd.hasOption("e"));
        
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3007);properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3008);properties.setProperty("a", "0");
        __CLR5_1_11y01y0mxfoju7v.R.inc(3009);properties.setProperty("c", "1");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3010);cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3011);assertTrue(!cmd.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3012);assertTrue(cmd.hasOption("c"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}} 

    @Test
    public void testPropertyOptionMultipleValues() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),3013);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17085at2bp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionMultipleValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3013,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17085at2bp() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(3013);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3014);Options opts = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3015);opts.addOption(OptionBuilder.hasArgs().withValueSeparator(',').create('k'));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3016);Properties properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3017);properties.setProperty( "k", "one,two" );

        __CLR5_1_11y01y0mxfoju7v.R.inc(3018);String[] values = new String[] { "one", "two" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(3019);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3020);assertTrue( cmd.hasOption("k") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(3021);assertTrue( Arrays.equals( values, cmd.getOptionValues('k') ) );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testPropertyOverrideValues() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),3022);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vhymsk2by();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOverrideValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3022,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vhymsk2by() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(3022);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3023);Options opts = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3024);opts.addOption(OptionBuilder.hasOptionalArgs(2).create('i'));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3025);opts.addOption(OptionBuilder.hasOptionalArgs().create('j'));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3026);String[] args = new String[] { "-j", "found", "-i", "ink" };

        __CLR5_1_11y01y0mxfoju7v.R.inc(3027);Properties properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3028);properties.setProperty( "j", "seek" );

        __CLR5_1_11y01y0mxfoju7v.R.inc(3029);CommandLine cmd = parse(parser, opts, args, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3030);assertTrue( cmd.hasOption("j") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(3031);assertEquals( "found", cmd.getOptionValue("j") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(3032);assertTrue( cmd.hasOption("i") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(3033);assertEquals( "ink", cmd.getOptionValue("i") );
        __CLR5_1_11y01y0mxfoju7v.R.inc(3034);assertTrue( !cmd.hasOption("fake") );
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionRequired() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),3035);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1urjv5u2cb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionRequired",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3035,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1urjv5u2cb() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(3035);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3036);Options opts = new Options();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3037);opts.addOption(OptionBuilder.isRequired().create("f"));
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3038);Properties properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3039);properties.setProperty("f", "true");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3040);CommandLine cmd = parse(parser, opts, null, properties);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3041);assertTrue(cmd.hasOption("f"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionUnexpected() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),3042);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1os9uyc2ci();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionUnexpected",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3042,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1os9uyc2ci() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(3042);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3043);Options opts = new Options();
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3044);Properties properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3045);properties.setProperty("f", "true");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3046);try {
            __CLR5_1_11y01y0mxfoju7v.R.inc(3047);parse(parser, opts, null, properties);
            __CLR5_1_11y01y0mxfoju7v.R.inc(3048);fail("UnrecognizedOptionException expected");
        } catch (UnrecognizedOptionException e) {
            // expected
        }
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}

    @Test
    public void testPropertyOptionGroup() throws Exception
    {__CLR5_1_11y01y0mxfoju7v.R.globalSliceStart(getClass().getName(),3049);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jime3u2cp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11y01y0mxfoju7v.R.rethrow($CLV_t2$);}finally{__CLR5_1_11y01y0mxfoju7v.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ParserTestCase.testPropertyOptionGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3049,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jime3u2cp() throws Exception{try{__CLR5_1_11y01y0mxfoju7v.R.inc(3049);
        __CLR5_1_11y01y0mxfoju7v.R.inc(3050);Options opts = new Options();
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3051);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3052);group1.addOption(new Option("a", null));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3053);group1.addOption(new Option("b", null));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3054);opts.addOptionGroup(group1);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3055);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3056);group2.addOption(new Option("x", null));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3057);group2.addOption(new Option("y", null));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3058);opts.addOptionGroup(group2);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3059);String[] args = new String[] { "-a" };
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3060);Properties properties = new Properties();
        __CLR5_1_11y01y0mxfoju7v.R.inc(3061);properties.put("b", "true");
        __CLR5_1_11y01y0mxfoju7v.R.inc(3062);properties.put("x", "true");
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3063);CommandLine cmd = parse(parser, opts, args, properties);
        
        __CLR5_1_11y01y0mxfoju7v.R.inc(3064);assertTrue(cmd.hasOption("a"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3065);assertFalse(cmd.hasOption("b"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3066);assertTrue(cmd.hasOption("x"));
        __CLR5_1_11y01y0mxfoju7v.R.inc(3067);assertFalse(cmd.hasOption("y"));
    }finally{__CLR5_1_11y01y0mxfoju7v.R.flushNeeded();}}
}
