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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

@SuppressWarnings("deprecation") // tests some deprecated classes
public class ValuesTest
{static class __CLR5_1_12hv2hvmxfs947e{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,3289,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private CommandLine cmd;

    @Before
    public void setUp() throws Exception
    {try{__CLR5_1_12hv2hvmxfs947e.R.inc(3235);
        __CLR5_1_12hv2hvmxfs947e.R.inc(3236);Options options = new Options();

        __CLR5_1_12hv2hvmxfs947e.R.inc(3237);options.addOption("a", false, "toggle -a");
        __CLR5_1_12hv2hvmxfs947e.R.inc(3238);options.addOption("b", true, "set -b");
        __CLR5_1_12hv2hvmxfs947e.R.inc(3239);options.addOption("c", "c", false, "toggle -c");
        __CLR5_1_12hv2hvmxfs947e.R.inc(3240);options.addOption("d", "d", true, "set -d");

        __CLR5_1_12hv2hvmxfs947e.R.inc(3241);options.addOption(OptionBuilder.withLongOpt("e").hasArgs().withDescription("set -e ").create('e'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3242);options.addOption("f", "f", false, "jk");
        __CLR5_1_12hv2hvmxfs947e.R.inc(3243);options.addOption(OptionBuilder.withLongOpt("g").hasArgs(2).withDescription("set -g").create('g'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3244);options.addOption(OptionBuilder.withLongOpt("h").hasArg().withDescription("set -h").create('h'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3245);options.addOption(OptionBuilder.withLongOpt("i").withDescription("set -i").create('i'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3246);options.addOption(OptionBuilder.withLongOpt("j").hasArgs().withDescription("set -j").withValueSeparator('=').create('j'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3247);options.addOption(OptionBuilder.withLongOpt("k").hasArgs().withDescription("set -k").withValueSeparator('=').create('k'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3248);options.addOption(OptionBuilder.withLongOpt("m").hasArgs().withDescription("set -m").withValueSeparator().create('m'));

        __CLR5_1_12hv2hvmxfs947e.R.inc(3249);String[] args = new String[] { "-a",
                                       "-b", "foo",
                                       "--c",
                                       "--d", "bar",
                                       "-e", "one", "two",
                                       "-f",
                                       "arg1", "arg2",
                                       "-g", "val1", "val2" , "arg3",
                                       "-h", "val1", "-i",
                                       "-h", "val2",
                                       "-jkey=value",
                                       "-j", "key=value",
                                       "-kkey1=value1", 
                                       "-kkey2=value2",
                                       "-mkey=value"};

        __CLR5_1_12hv2hvmxfs947e.R.inc(3250);CommandLineParser parser = new PosixParser();

        __CLR5_1_12hv2hvmxfs947e.R.inc(3251);cmd = parser.parse(options,args);
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    @Test
    public void testShortArgs()
    {__CLR5_1_12hv2hvmxfs947e.R.globalSliceStart(getClass().getName(),3252);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jty45u2ic();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12hv2hvmxfs947e.R.rethrow($CLV_t2$);}finally{__CLR5_1_12hv2hvmxfs947e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testShortArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3252,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jty45u2ic(){try{__CLR5_1_12hv2hvmxfs947e.R.inc(3252);
        __CLR5_1_12hv2hvmxfs947e.R.inc(3253);assertTrue("Option a is not set", cmd.hasOption("a"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3254);assertTrue("Option c is not set", cmd.hasOption("c"));

        __CLR5_1_12hv2hvmxfs947e.R.inc(3255);assertNull(cmd.getOptionValues("a"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3256);assertNull(cmd.getOptionValues("c"));
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    @Test
    public void testShortArgsWithValue()
    {__CLR5_1_12hv2hvmxfs947e.R.globalSliceStart(getClass().getName(),3257);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sj2saz2ih();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12hv2hvmxfs947e.R.rethrow($CLV_t2$);}finally{__CLR5_1_12hv2hvmxfs947e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testShortArgsWithValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3257,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sj2saz2ih(){try{__CLR5_1_12hv2hvmxfs947e.R.inc(3257);
        __CLR5_1_12hv2hvmxfs947e.R.inc(3258);assertTrue("Option b is not set", cmd.hasOption("b"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3259);assertTrue(cmd.getOptionValue("b").equals("foo"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3260);assertEquals(1, cmd.getOptionValues("b").length);

        __CLR5_1_12hv2hvmxfs947e.R.inc(3261);assertTrue("Option d is not set", cmd.hasOption("d"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3262);assertTrue(cmd.getOptionValue("d").equals("bar"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3263);assertEquals(1, cmd.getOptionValues("d").length);
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    @Test
    public void testMultipleArgValues()
    {__CLR5_1_12hv2hvmxfs947e.R.globalSliceStart(getClass().getName(),3264);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1eqlml2io();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12hv2hvmxfs947e.R.rethrow($CLV_t2$);}finally{__CLR5_1_12hv2hvmxfs947e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testMultipleArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3264,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1eqlml2io(){try{__CLR5_1_12hv2hvmxfs947e.R.inc(3264);
        __CLR5_1_12hv2hvmxfs947e.R.inc(3265);assertTrue("Option e is not set", cmd.hasOption("e"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3266);assertArrayEquals(new String[] { "one", "two" }, cmd.getOptionValues("e"));
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    @Test
    public void testTwoArgValues()
    {__CLR5_1_12hv2hvmxfs947e.R.globalSliceStart(getClass().getName(),3267);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qmk4uz2ir();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12hv2hvmxfs947e.R.rethrow($CLV_t2$);}finally{__CLR5_1_12hv2hvmxfs947e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testTwoArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3267,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qmk4uz2ir(){try{__CLR5_1_12hv2hvmxfs947e.R.inc(3267);
        __CLR5_1_12hv2hvmxfs947e.R.inc(3268);assertTrue("Option g is not set", cmd.hasOption("g"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3269);assertArrayEquals(new String[] { "val1", "val2" }, cmd.getOptionValues("g"));
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    @Test
    public void testComplexValues()
    {__CLR5_1_12hv2hvmxfs947e.R.globalSliceStart(getClass().getName(),3270);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g011af2iu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12hv2hvmxfs947e.R.rethrow($CLV_t2$);}finally{__CLR5_1_12hv2hvmxfs947e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testComplexValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3270,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g011af2iu(){try{__CLR5_1_12hv2hvmxfs947e.R.inc(3270);
        __CLR5_1_12hv2hvmxfs947e.R.inc(3271);assertTrue("Option i is not set", cmd.hasOption("i"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3272);assertTrue("Option h is not set", cmd.hasOption("h"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3273);assertArrayEquals(new String[] { "val1", "val2" }, cmd.getOptionValues("h"));
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    @Test
    public void testExtraArgs()
    {__CLR5_1_12hv2hvmxfs947e.R.globalSliceStart(getClass().getName(),3274);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1f4eohq2iy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12hv2hvmxfs947e.R.rethrow($CLV_t2$);}finally{__CLR5_1_12hv2hvmxfs947e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testExtraArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3274,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1f4eohq2iy(){try{__CLR5_1_12hv2hvmxfs947e.R.inc(3274);
        __CLR5_1_12hv2hvmxfs947e.R.inc(3275);assertArrayEquals("Extra args", new String[] { "arg1", "arg2", "arg3" }, cmd.getArgs());
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    @Test
    public void testCharSeparator()
    {__CLR5_1_12hv2hvmxfs947e.R.globalSliceStart(getClass().getName(),3276);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qslhuk2j0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12hv2hvmxfs947e.R.rethrow($CLV_t2$);}finally{__CLR5_1_12hv2hvmxfs947e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testCharSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3276,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qslhuk2j0(){try{__CLR5_1_12hv2hvmxfs947e.R.inc(3276);
        // tests the char methods of CommandLine that delegate to the String methods
        __CLR5_1_12hv2hvmxfs947e.R.inc(3277);assertTrue("Option j is not set", cmd.hasOption("j"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3278);assertTrue("Option j is not set", cmd.hasOption('j'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3279);assertArrayEquals(new String[] { "key", "value", "key", "value" }, cmd.getOptionValues("j"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3280);assertArrayEquals(new String[] { "key", "value", "key", "value" }, cmd.getOptionValues('j'));

        __CLR5_1_12hv2hvmxfs947e.R.inc(3281);assertTrue("Option k is not set", cmd.hasOption("k"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3282);assertTrue("Option k is not set", cmd.hasOption('k'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3283);assertArrayEquals(new String[] { "key1", "value1", "key2", "value2" }, cmd.getOptionValues("k"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3284);assertArrayEquals(new String[] { "key1", "value1", "key2", "value2" }, cmd.getOptionValues('k'));

        __CLR5_1_12hv2hvmxfs947e.R.inc(3285);assertTrue("Option m is not set", cmd.hasOption("m"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3286);assertTrue("Option m is not set", cmd.hasOption('m'));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3287);assertArrayEquals(new String[] { "key", "value" }, cmd.getOptionValues("m"));
        __CLR5_1_12hv2hvmxfs947e.R.inc(3288);assertArrayEquals(new String[] { "key", "value" }, cmd.getOptionValues('m'));
    }finally{__CLR5_1_12hv2hvmxfs947e.R.flushNeeded();}}

    /**
     * jkeyes - commented out this test as the new architecture
     * breaks this type of functionality.  I have left the test 
     * here in case I get a brainwave on how to resolve this.
     */
    /*
    public void testGetValue()
    {
        // the 'm' option
        assertTrue( _option.getValues().length == 2 );
        assertEquals( _option.getValue(), "key" );
        assertEquals( _option.getValue( 0 ), "key" );
        assertEquals( _option.getValue( 1 ), "value" );

        try {
            assertEquals( _option.getValue( 2 ), "key" );
            fail( "IndexOutOfBounds not caught" );
        }
        catch( IndexOutOfBoundsException exp ) {
            
        }

        try {
            assertEquals( _option.getValue( -1 ), "key" );
            fail( "IndexOutOfBounds not caught" );
        }
        catch( IndexOutOfBoundsException exp ) {

        }
    }
    */
}
