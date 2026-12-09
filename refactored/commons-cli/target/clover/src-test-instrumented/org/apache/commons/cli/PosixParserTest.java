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

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

/**
 * Test case for the PosixParser.
 */
public class PosixParserTest extends ParserTestCase
{static class __CLR5_1_12fj2fjmxfoju8i{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,3163,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @SuppressWarnings("deprecation")
    @Before
    public void setUp()
    {try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3151);
        __CLR5_1_12fj2fjmxfoju8i.R.inc(3152);super.setUp();
        __CLR5_1_12fj2fjmxfoju8i.R.inc(3153);parser = new PosixParser();
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testDoubleDash2() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3154);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw2fm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3154,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw2fm() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3154);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the PosixParser")
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3155);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl2fn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3155,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl2fn() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3155);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3156);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b2fo();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3156,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b2fo() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3156);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the PosixParser (CLI-184)")
    public void testNegativeOption() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3157);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj2fp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3157,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj2fp() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3157);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testLongWithUnexpectedArgument1() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3158);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq2fq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3158,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq2fq() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3158);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3159);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr52fr();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3159,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr52fr() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3159);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testShortWithEqual() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3160);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh2fs();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3160,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh2fs() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3160);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3161);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas62ft();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3161,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas62ft() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3161);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_12fj2fjmxfoju8i.R.globalSliceStart(getClass().getName(),3162);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j2fu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12fj2fjmxfoju8i.R.rethrow($CLV_t2$);}finally{__CLR5_1_12fj2fjmxfoju8i.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3162,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j2fu() throws Exception{try{__CLR5_1_12fj2fjmxfoju8i.R.inc(3162);
    }finally{__CLR5_1_12fj2fjmxfoju8i.R.flushNeeded();}}
}
