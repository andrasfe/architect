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
{static class __CLR5_1_12f62f6mxfoy2rl{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,3229,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private CommandLine _cl = null;
    private final Options opts = new Options();

    @Before
    public void setUp() throws Exception
    {try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3138);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3139);opts.addOption("a", false, "toggle -a");
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3140);opts.addOption("b", true, "set -b");
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3141);opts.addOption("c", "c", false, "toggle -c");
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3142);opts.addOption("d", "d", true, "set -d");

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3143);opts.addOption(OptionBuilder.hasOptionalArg().create('e'));
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3144);opts.addOption(OptionBuilder.hasOptionalArg().withLongOpt("fish").create());
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3145);opts.addOption(OptionBuilder.hasOptionalArgs().withLongOpt("gravy").create());
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3146);opts.addOption(OptionBuilder.hasOptionalArgs(2).withLongOpt("hide").create());
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3147);opts.addOption(OptionBuilder.hasOptionalArgs(2).create('i'));
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3148);opts.addOption(OptionBuilder.hasOptionalArgs().create('j'));

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3149);String[] args = new String[] { "-a",
            "-b", "foo",
            "--c",
            "--d", "bar" 
        };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3150);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3151);_cl = parser.parse(opts,args);
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testShortNoArg()
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3152);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1twwvyq2fk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortNoArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3152,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1twwvyq2fk(){try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3152);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3153);assertTrue( _cl.hasOption("a") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3154);assertNull( _cl.getOptionValue("a") );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testShortWithArg()
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3155);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bljupf2fn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortWithArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3155,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bljupf2fn(){try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3155);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3156);assertTrue( _cl.hasOption("b") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3157);assertNotNull( _cl.getOptionValue("b") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3158);assertEquals( _cl.getOptionValue("b"), "foo");
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testLongNoArg()
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3159);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c8vgpe2fr();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongNoArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3159,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c8vgpe2fr(){try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3159);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3160);assertTrue( _cl.hasOption("c") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3161);assertNull( _cl.getOptionValue("c") );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testLongWithArg()
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3162);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ujx9k92fu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongWithArg",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3162,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ujx9k92fu(){try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3162);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3163);assertTrue( _cl.hasOption("d") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3164);assertNotNull( _cl.getOptionValue("d") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3165);assertEquals( _cl.getOptionValue("d"), "bar");
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testShortOptionalArgNoValue() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3166);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_137z0np2fy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalArgNoValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3166,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_137z0np2fy() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3166);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3167);String[] args = new String[] { "-e" };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3168);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3169);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3170);assertTrue( cmd.hasOption("e") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3171);assertNull( cmd.getOptionValue("e") );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testShortOptionalArgValue() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3172);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1k5ibjo2g4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalArgValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3172,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1k5ibjo2g4() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3172);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3173);String[] args = new String[] { "-e", "everything" };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3174);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3175);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3176);assertTrue( cmd.hasOption("e") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3177);assertEquals( "everything", cmd.getOptionValue("e") );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testLongOptionalNoValue() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3178);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sapvtj2ga();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalNoValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3178,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sapvtj2ga() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3178);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3179);String[] args = new String[] { "--fish" };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3180);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3181);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3182);assertTrue( cmd.hasOption("fish") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3183);assertNull( cmd.getOptionValue("fish") );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testLongOptionalArgValue() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3184);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pgkls2gg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalArgValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3184,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pgkls2gg() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3184);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3185);String[] args = new String[] { "--fish", "face" };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3186);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3187);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3188);assertTrue( cmd.hasOption("fish") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3189);assertEquals( "face", cmd.getOptionValue("fish") );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testShortOptionalArgValues() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3190);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1fjtm172gm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3190,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1fjtm172gm() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3190);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3191);String[] args = new String[] { "-j", "ink", "idea" };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3192);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3193);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3194);assertTrue( cmd.hasOption("j") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3195);assertEquals( "ink", cmd.getOptionValue("j") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3196);assertEquals( "ink", cmd.getOptionValues("j")[0] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3197);assertEquals( "idea", cmd.getOptionValues("j")[1] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3198);assertEquals( cmd.getArgs().length, 0 );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testLongOptionalArgValues() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3199);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1j0s5ch2gv();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3199,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1j0s5ch2gv() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3199);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3200);String[] args = new String[] { "--gravy", "gold", "garden" };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3201);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3202);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3203);assertTrue( cmd.hasOption("gravy") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3204);assertEquals( "gold", cmd.getOptionValue("gravy") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3205);assertEquals( "gold", cmd.getOptionValues("gravy")[0] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3206);assertEquals( "garden", cmd.getOptionValues("gravy")[1] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3207);assertEquals( cmd.getArgs().length, 0 );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testShortOptionalNArgValues() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3208);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19trby32h4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testShortOptionalNArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3208,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19trby32h4() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3208);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3209);String[] args = new String[] { "-i", "ink", "idea", "isotope", "ice" };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3210);Parser parser = new PosixParser();
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3211);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3212);assertTrue( cmd.hasOption("i") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3213);assertEquals( "ink", cmd.getOptionValue("i") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3214);assertEquals( "ink", cmd.getOptionValues("i")[0] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3215);assertEquals( "idea", cmd.getOptionValues("i")[1] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3216);assertEquals( cmd.getArgs().length, 2 );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3217);assertEquals( "isotope", cmd.getArgs()[0] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3218);assertEquals( "ice", cmd.getArgs()[1] );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}

    @Test
    public void testLongOptionalNArgValues() throws Exception
    {__CLR5_1_12f62f6mxfoy2rl.R.globalSliceStart(getClass().getName(),3219);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g3t3332hf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12f62f6mxfoy2rl.R.rethrow($CLV_t2$);}finally{__CLR5_1_12f62f6mxfoy2rl.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ValueTest.testLongOptionalNArgValues",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3219,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g3t3332hf() throws Exception{try{__CLR5_1_12f62f6mxfoy2rl.R.inc(3219);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3220);String[] args = new String[] { 
            "--hide", "house", "hair", "head"
        };

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3221);Parser parser = new PosixParser();

        __CLR5_1_12f62f6mxfoy2rl.R.inc(3222);CommandLine cmd = parser.parse(opts,args);
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3223);assertTrue( cmd.hasOption("hide") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3224);assertEquals( "house", cmd.getOptionValue("hide") );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3225);assertEquals( "house", cmd.getOptionValues("hide")[0] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3226);assertEquals( "hair", cmd.getOptionValues("hide")[1] );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3227);assertEquals( cmd.getArgs().length, 1 );
        __CLR5_1_12f62f6mxfoy2rl.R.inc(3228);assertEquals( "head", cmd.getArgs()[0] );
    }finally{__CLR5_1_12f62f6mxfoy2rl.R.flushNeeded();}}
}
