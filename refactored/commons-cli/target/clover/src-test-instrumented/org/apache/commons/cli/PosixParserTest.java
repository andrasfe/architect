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
{static class __CLR5_1_12e22e2mxfqco5c{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,3110,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @SuppressWarnings("deprecation")
    @Before
    public void setUp()
    {try{__CLR5_1_12e22e2mxfqco5c.R.inc(3098);
        __CLR5_1_12e22e2mxfqco5c.R.inc(3099);super.setUp();
        __CLR5_1_12e22e2mxfqco5c.R.inc(3100);parser = new PosixParser();
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testDoubleDash2() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3101);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw2e5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3101,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw2e5() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3101);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the PosixParser")
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3102);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl2e6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3102,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl2e6() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3102);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3103);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b2e7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3103,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b2e7() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3103);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the PosixParser (CLI-184)")
    public void testNegativeOption() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3104);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj2e8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3104,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj2e8() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3104);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testLongWithUnexpectedArgument1() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3105);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq2e9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3105,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq2e9() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3105);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3106);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr52ea();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3106,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr52ea() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3106);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testShortWithEqual() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3107);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh2eb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3107,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh2eb() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3107);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3108);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas62ec();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3108,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas62ec() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3108);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the PosixParser")
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_12e22e2mxfqco5c.R.globalSliceStart(getClass().getName(),3109);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j2ed();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12e22e2mxfqco5c.R.rethrow($CLV_t2$);}finally{__CLR5_1_12e22e2mxfqco5c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PosixParserTest.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3109,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j2ed() throws Exception{try{__CLR5_1_12e22e2mxfqco5c.R.inc(3109);
    }finally{__CLR5_1_12e22e2mxfqco5c.R.flushNeeded();}}
}
