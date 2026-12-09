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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

@SuppressWarnings("deprecation") // tests some deprecated classes
public class ValueTest
{static class __CLR5_1_12ep2epmxfqco5n{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,3212,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private CommandLine _cl = null;
    private final Options opts = new Options();

    @Before
    public void setUp() throws Exception
    {try{__CLR5_1_12ep2epmxfqco5n.R.inc(3121);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3122);opts.addOption("a", false, "toggle -a");
        __CLR5_1_12ep2epmxfqco5n.R.inc(3123);opts.addOption("b", true, "set -b");
        __CLR5_1_12ep2epmxfqco5n.R.inc(3124);opts.addOption("c", "c", false, "toggle -c");
        __CLR5_1_12ep2epmxfqco5n.R.inc(3125);opts.addOption("d", "d", true, "set -d");

        __CLR5_1_12ep2epmxfqco5n.R.inc(3126);opts.addOption(OptionBuilder.hasOptionalArg().create('e'));
        __CLR5_1_12ep2epmxfqco5n.R.inc(3127);opts.addOption(OptionBuilder.hasOptionalArg().withLongOpt("fish").create());
        __CLR5_1_12ep2epmxfqco5n.R.inc(3128);opts.addOption(OptionBuilder.hasOptionalArgs().withLongOpt("gravy").create());
        __CLR5_1_12ep2epmxfqco5n.R.inc(3129);opts.addOption(OptionBuilder.hasOptionalArgs(2).withLongOpt("hide").create());
        __CLR5_1_12ep2epmxfqco5n.R.inc(3130);opts.addOption(OptionBuilder.hasOptionalArgs(2).create('i'));
        __CLR5_1_12ep2epmxfqco5n.R.inc(3131);opts.addOption(OptionBuilder.hasOptionalArgs().create('j'));

        __CLR5_1_12ep2epmxfqco5n.R.inc(3132);String[] args = new String[] { "-a",
            "-b", "foo",
            "--c",
            "--d", "bar" 
        };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3133);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3134);_cl = parser.parse(opts,args);
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testShortNoArg()
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3135);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1twwvyq2f3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortNoArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3135,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1twwvyq2f3(){try{__CLR5_1_12ep2epmxfqco5n.R.inc(3135);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3136);assertTrue( _cl.hasOption("a") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3137);assertNull( _cl.getOptionValue("a") );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testShortWithArg()
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3138);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bljupf2f6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortWithArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3138,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bljupf2f6(){try{__CLR5_1_12ep2epmxfqco5n.R.inc(3138);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3139);assertTrue( _cl.hasOption("b") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3140);assertNotNull( _cl.getOptionValue("b") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3141);assertEquals( _cl.getOptionValue("b"), "foo");
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testLongNoArg()
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3142);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c8vgpe2fa();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongNoArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3142,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c8vgpe2fa(){try{__CLR5_1_12ep2epmxfqco5n.R.inc(3142);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3143);assertTrue( _cl.hasOption("c") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3144);assertNull( _cl.getOptionValue("c") );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testLongWithArg()
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3145);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ujx9k92fd();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongWithArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3145,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ujx9k92fd(){try{__CLR5_1_12ep2epmxfqco5n.R.inc(3145);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3146);assertTrue( _cl.hasOption("d") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3147);assertNotNull( _cl.getOptionValue("d") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3148);assertEquals( _cl.getOptionValue("d"), "bar");
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testShortOptionalArgNoValue() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3149);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_137z0np2fh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalArgNoValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3149,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_137z0np2fh() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3149);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3150);String[] args = new String[] { "-e" };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3151);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3152);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3153);assertTrue( cmd.hasOption("e") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3154);assertNull( cmd.getOptionValue("e") );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testShortOptionalArgValue() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3155);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1k5ibjo2fn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalArgValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3155,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1k5ibjo2fn() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3155);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3156);String[] args = new String[] { "-e", "everything" };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3157);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3158);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3159);assertTrue( cmd.hasOption("e") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3160);assertEquals( "everything", cmd.getOptionValue("e") );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testLongOptionalNoValue() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3161);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sapvtj2ft();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalNoValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3161,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sapvtj2ft() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3161);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3162);String[] args = new String[] { "--fish" };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3163);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3164);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3165);assertTrue( cmd.hasOption("fish") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3166);assertNull( cmd.getOptionValue("fish") );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testLongOptionalArgValue() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3167);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pgkls2fz();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalArgValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3167,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pgkls2fz() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3167);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3168);String[] args = new String[] { "--fish", "face" };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3169);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3170);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3171);assertTrue( cmd.hasOption("fish") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3172);assertEquals( "face", cmd.getOptionValue("fish") );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testShortOptionalArgValues() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3173);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1fjtm172g5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3173,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1fjtm172g5() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3173);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3174);String[] args = new String[] { "-j", "ink", "idea" };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3175);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3176);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3177);assertTrue( cmd.hasOption("j") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3178);assertEquals( "ink", cmd.getOptionValue("j") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3179);assertEquals( "ink", cmd.getOptionValues("j")[0] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3180);assertEquals( "idea", cmd.getOptionValues("j")[1] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3181);assertEquals( cmd.getArgs().length, 0 );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testLongOptionalArgValues() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3182);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1j0s5ch2ge();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3182,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1j0s5ch2ge() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3182);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3183);String[] args = new String[] { "--gravy", "gold", "garden" };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3184);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3185);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3186);assertTrue( cmd.hasOption("gravy") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3187);assertEquals( "gold", cmd.getOptionValue("gravy") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3188);assertEquals( "gold", cmd.getOptionValues("gravy")[0] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3189);assertEquals( "garden", cmd.getOptionValues("gravy")[1] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3190);assertEquals( cmd.getArgs().length, 0 );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testShortOptionalNArgValues() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3191);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19trby32gn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalNArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3191,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19trby32gn() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3191);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3192);String[] args = new String[] { "-i", "ink", "idea", "isotope", "ice" };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3193);Parser parser = new PosixParser();
        __CLR5_1_12ep2epmxfqco5n.R.inc(3194);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3195);assertTrue( cmd.hasOption("i") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3196);assertEquals( "ink", cmd.getOptionValue("i") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3197);assertEquals( "ink", cmd.getOptionValues("i")[0] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3198);assertEquals( "idea", cmd.getOptionValues("i")[1] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3199);assertEquals( cmd.getArgs().length, 2 );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3200);assertEquals( "isotope", cmd.getArgs()[0] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3201);assertEquals( "ice", cmd.getArgs()[1] );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}

    @Test
    public void testLongOptionalNArgValues() throws Exception
    {__CLR5_1_12ep2epmxfqco5n.R.globalSliceStart(getClass().getName(),3202);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g3t3332gy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12ep2epmxfqco5n.R.rethrow($CLV_t2$);}finally{__CLR5_1_12ep2epmxfqco5n.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalNArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3202,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g3t3332gy() throws Exception{try{__CLR5_1_12ep2epmxfqco5n.R.inc(3202);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3203);String[] args = new String[] { 
            "--hide", "house", "hair", "head"
        };

        __CLR5_1_12ep2epmxfqco5n.R.inc(3204);Parser parser = new PosixParser();

        __CLR5_1_12ep2epmxfqco5n.R.inc(3205);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12ep2epmxfqco5n.R.inc(3206);assertTrue( cmd.hasOption("hide") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3207);assertEquals( "house", cmd.getOptionValue("hide") );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3208);assertEquals( "house", cmd.getOptionValues("hide")[0] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3209);assertEquals( "hair", cmd.getOptionValues("hide")[1] );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3210);assertEquals( cmd.getArgs().length, 1 );
        __CLR5_1_12ep2epmxfqco5n.R.inc(3211);assertEquals( "head", cmd.getArgs()[0] );
    }finally{__CLR5_1_12ep2epmxfqco5n.R.flushNeeded();}}
}
