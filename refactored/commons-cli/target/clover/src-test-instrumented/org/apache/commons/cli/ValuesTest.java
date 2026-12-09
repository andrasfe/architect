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
{static class __CLR5_1_12h82h8mxfqco5u{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,3266,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private CommandLine cmd;

    @Before
    public void setUp() throws Exception
    {try{__CLR5_1_12h82h8mxfqco5u.R.inc(3212);
        __CLR5_1_12h82h8mxfqco5u.R.inc(3213);Options options = new Options();

        __CLR5_1_12h82h8mxfqco5u.R.inc(3214);options.addOption("a", false, "toggle -a");
        __CLR5_1_12h82h8mxfqco5u.R.inc(3215);options.addOption("b", true, "set -b");
        __CLR5_1_12h82h8mxfqco5u.R.inc(3216);options.addOption("c", "c", false, "toggle -c");
        __CLR5_1_12h82h8mxfqco5u.R.inc(3217);options.addOption("d", "d", true, "set -d");

        __CLR5_1_12h82h8mxfqco5u.R.inc(3218);options.addOption(OptionBuilder.withLongOpt("e").hasArgs().withDescription("set -e ").create('e'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3219);options.addOption("f", "f", false, "jk");
        __CLR5_1_12h82h8mxfqco5u.R.inc(3220);options.addOption(OptionBuilder.withLongOpt("g").hasArgs(2).withDescription("set -g").create('g'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3221);options.addOption(OptionBuilder.withLongOpt("h").hasArg().withDescription("set -h").create('h'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3222);options.addOption(OptionBuilder.withLongOpt("i").withDescription("set -i").create('i'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3223);options.addOption(OptionBuilder.withLongOpt("j").hasArgs().withDescription("set -j").withValueSeparator('=').create('j'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3224);options.addOption(OptionBuilder.withLongOpt("k").hasArgs().withDescription("set -k").withValueSeparator('=').create('k'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3225);options.addOption(OptionBuilder.withLongOpt("m").hasArgs().withDescription("set -m").withValueSeparator().create('m'));

        __CLR5_1_12h82h8mxfqco5u.R.inc(3226);String[] args = new String[] { "-a",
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

        __CLR5_1_12h82h8mxfqco5u.R.inc(3227);CommandLineParser parser = new PosixParser();

        __CLR5_1_12h82h8mxfqco5u.R.inc(3228);cmd = parser.parse(options,args);
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

    @Test
    public void testShortArgs()
    {__CLR5_1_12h82h8mxfqco5u.R.globalSliceStart(getClass().getName(),3229);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jty45u2hp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12h82h8mxfqco5u.R.rethrow($CLV_t2$);}finally{__CLR5_1_12h82h8mxfqco5u.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testShortArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3229,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jty45u2hp(){try{__CLR5_1_12h82h8mxfqco5u.R.inc(3229);
        __CLR5_1_12h82h8mxfqco5u.R.inc(3230);assertTrue("Option a is not set", cmd.hasOption("a"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3231);assertTrue("Option c is not set", cmd.hasOption("c"));

        __CLR5_1_12h82h8mxfqco5u.R.inc(3232);assertNull(cmd.getOptionValues("a"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3233);assertNull(cmd.getOptionValues("c"));
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

    @Test
    public void testShortArgsWithValue()
    {__CLR5_1_12h82h8mxfqco5u.R.globalSliceStart(getClass().getName(),3234);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sj2saz2hu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12h82h8mxfqco5u.R.rethrow($CLV_t2$);}finally{__CLR5_1_12h82h8mxfqco5u.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testShortArgsWithValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3234,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sj2saz2hu(){try{__CLR5_1_12h82h8mxfqco5u.R.inc(3234);
        __CLR5_1_12h82h8mxfqco5u.R.inc(3235);assertTrue("Option b is not set", cmd.hasOption("b"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3236);assertTrue(cmd.getOptionValue("b").equals("foo"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3237);assertEquals(1, cmd.getOptionValues("b").length);

        __CLR5_1_12h82h8mxfqco5u.R.inc(3238);assertTrue("Option d is not set", cmd.hasOption("d"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3239);assertTrue(cmd.getOptionValue("d").equals("bar"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3240);assertEquals(1, cmd.getOptionValues("d").length);
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

    @Test
    public void testMultipleArgValues()
    {__CLR5_1_12h82h8mxfqco5u.R.globalSliceStart(getClass().getName(),3241);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1eqlml2i1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12h82h8mxfqco5u.R.rethrow($CLV_t2$);}finally{__CLR5_1_12h82h8mxfqco5u.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testMultipleArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3241,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1eqlml2i1(){try{__CLR5_1_12h82h8mxfqco5u.R.inc(3241);
        __CLR5_1_12h82h8mxfqco5u.R.inc(3242);assertTrue("Option e is not set", cmd.hasOption("e"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3243);assertArrayEquals(new String[] { "one", "two" }, cmd.getOptionValues("e"));
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

    @Test
    public void testTwoArgValues()
    {__CLR5_1_12h82h8mxfqco5u.R.globalSliceStart(getClass().getName(),3244);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qmk4uz2i4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12h82h8mxfqco5u.R.rethrow($CLV_t2$);}finally{__CLR5_1_12h82h8mxfqco5u.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testTwoArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3244,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qmk4uz2i4(){try{__CLR5_1_12h82h8mxfqco5u.R.inc(3244);
        __CLR5_1_12h82h8mxfqco5u.R.inc(3245);assertTrue("Option g is not set", cmd.hasOption("g"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3246);assertArrayEquals(new String[] { "val1", "val2" }, cmd.getOptionValues("g"));
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

    @Test
    public void testComplexValues()
    {__CLR5_1_12h82h8mxfqco5u.R.globalSliceStart(getClass().getName(),3247);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g011af2i7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12h82h8mxfqco5u.R.rethrow($CLV_t2$);}finally{__CLR5_1_12h82h8mxfqco5u.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testComplexValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3247,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g011af2i7(){try{__CLR5_1_12h82h8mxfqco5u.R.inc(3247);
        __CLR5_1_12h82h8mxfqco5u.R.inc(3248);assertTrue("Option i is not set", cmd.hasOption("i"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3249);assertTrue("Option h is not set", cmd.hasOption("h"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3250);assertArrayEquals(new String[] { "val1", "val2" }, cmd.getOptionValues("h"));
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

    @Test
    public void testExtraArgs()
    {__CLR5_1_12h82h8mxfqco5u.R.globalSliceStart(getClass().getName(),3251);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1f4eohq2ib();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12h82h8mxfqco5u.R.rethrow($CLV_t2$);}finally{__CLR5_1_12h82h8mxfqco5u.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testExtraArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3251,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1f4eohq2ib(){try{__CLR5_1_12h82h8mxfqco5u.R.inc(3251);
        __CLR5_1_12h82h8mxfqco5u.R.inc(3252);assertArrayEquals("Extra args", new String[] { "arg1", "arg2", "arg3" }, cmd.getArgs());
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

    @Test
    public void testCharSeparator()
    {__CLR5_1_12h82h8mxfqco5u.R.globalSliceStart(getClass().getName(),3253);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qslhuk2id();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12h82h8mxfqco5u.R.rethrow($CLV_t2$);}finally{__CLR5_1_12h82h8mxfqco5u.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValuesTest.testCharSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3253,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qslhuk2id(){try{__CLR5_1_12h82h8mxfqco5u.R.inc(3253);
        // tests the char methods of CommandLine that delegate to the String methods
        __CLR5_1_12h82h8mxfqco5u.R.inc(3254);assertTrue("Option j is not set", cmd.hasOption("j"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3255);assertTrue("Option j is not set", cmd.hasOption('j'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3256);assertArrayEquals(new String[] { "key", "value", "key", "value" }, cmd.getOptionValues("j"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3257);assertArrayEquals(new String[] { "key", "value", "key", "value" }, cmd.getOptionValues('j'));

        __CLR5_1_12h82h8mxfqco5u.R.inc(3258);assertTrue("Option k is not set", cmd.hasOption("k"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3259);assertTrue("Option k is not set", cmd.hasOption('k'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3260);assertArrayEquals(new String[] { "key1", "value1", "key2", "value2" }, cmd.getOptionValues("k"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3261);assertArrayEquals(new String[] { "key1", "value1", "key2", "value2" }, cmd.getOptionValues('k'));

        __CLR5_1_12h82h8mxfqco5u.R.inc(3262);assertTrue("Option m is not set", cmd.hasOption("m"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3263);assertTrue("Option m is not set", cmd.hasOption('m'));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3264);assertArrayEquals(new String[] { "key", "value" }, cmd.getOptionValues("m"));
        __CLR5_1_12h82h8mxfqco5u.R.inc(3265);assertArrayEquals(new String[] { "key", "value" }, cmd.getOptionValues('m'));
    }finally{__CLR5_1_12h82h8mxfqco5u.R.flushNeeded();}}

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
