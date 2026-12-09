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

@SuppressWarnings("deprecation") // tests some deprecated classes
public class GnuParserTest extends ParserTestCase
{static class __CLR5_1_11cy1cymxfqco1c{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,1786,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Before
    public void setUp()
    {try{__CLR5_1_11cy1cymxfqco1c.R.inc(1762);
        __CLR5_1_11cy1cymxfqco1c.R.inc(1763);super.setUp();
        __CLR5_1_11cy1cymxfqco1c.R.inc(1764);parser = new GnuParser();
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1765);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1d1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1765,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1d1() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1765);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1766);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl1d2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1766,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl1d2() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1766);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1767);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b1d3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1767,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b1d3() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1767);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser (CLI-184)")
    public void testNegativeOption() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1768);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj1d4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1768,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj1d4() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1768);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithUnexpectedArgument1() throws Exception 
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1769);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq1d5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1769,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq1d5() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1769);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithUnexpectedArgument2() throws Exception 
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1770);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c027o71d6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithUnexpectedArgument2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1770,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c027o71d6() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1770);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testShortWithUnexpectedArgument() throws Exception 
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1771);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bkns1x1d7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testShortWithUnexpectedArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1771,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bkns1x1d7() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1771);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1772);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj1d8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1772,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj1d8() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1772);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1773);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm01d9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1773,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm01d9() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1773);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1774);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn1da();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1774,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn1da() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1774);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1775);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas61db();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1775,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas61db() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1775);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1776);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr41dc();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1776,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr41dc() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1776);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1777);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl1dd();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1777,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl1dd() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1777);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1778);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc21de();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1778,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc21de() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1778);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1779);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j1df();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1779,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j1df() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1779);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1780);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i91dg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1780,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i91dg() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1780);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testBursting() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1781);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl1dh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1781,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl1dh() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1781);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1782);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u31di();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1782,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u31di() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1782);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1783);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx1dj();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1783,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx1dj() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1783);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testStopBursting() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1784);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j1dk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1784,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j1dk() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1784);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testStopBursting2() throws Exception
    {__CLR5_1_11cy1cymxfqco1c.R.globalSliceStart(getClass().getName(),1785);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj1dl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11cy1cymxfqco1c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11cy1cymxfqco1c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1785,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj1dl() throws Exception{try{__CLR5_1_11cy1cymxfqco1c.R.inc(1785);
    }finally{__CLR5_1_11cy1cymxfqco1c.R.flushNeeded();}}
}
