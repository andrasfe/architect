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
{static class __CLR5_1_11dl1dlmxfs942c{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,1809,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Before
    public void setUp()
    {try{__CLR5_1_11dl1dlmxfs942c.R.inc(1785);
        __CLR5_1_11dl1dlmxfs942c.R.inc(1786);super.setUp();
        __CLR5_1_11dl1dlmxfs942c.R.inc(1787);parser = new GnuParser();
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1788);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1do();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1788,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1do() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1788);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1789);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl1dp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1789,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl1dp() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1789);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1790);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b1dq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1790,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b1dq() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1790);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser (CLI-184)")
    public void testNegativeOption() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1791);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj1dr();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1791,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj1dr() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1791);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithUnexpectedArgument1() throws Exception 
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1792);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq1ds();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1792,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq1ds() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1792);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithUnexpectedArgument2() throws Exception 
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1793);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c027o71dt();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithUnexpectedArgument2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1793,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c027o71dt() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1793);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testShortWithUnexpectedArgument() throws Exception 
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1794);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bkns1x1du();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testShortWithUnexpectedArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1794,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bkns1x1du() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1794);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1795);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj1dv();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1795,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj1dv() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1795);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1796);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm01dw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1796,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm01dw() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1796);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1797);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn1dx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1797,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn1dx() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1797);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1798);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas61dy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1798,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas61dy() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1798);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1799);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr41dz();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1799,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr41dz() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1799);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1800);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl1e0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1800,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl1e0() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1800);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1801);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc21e1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1801,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc21e1() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1801);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1802);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j1e2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1802,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j1e2() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1802);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1803);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i91e3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1803,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i91e3() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1803);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testBursting() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1804);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl1e4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1804,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl1e4() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1804);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1805);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u31e5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1805,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u31e5() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1805);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1806);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx1e6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1806,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx1e6() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1806);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testStopBursting() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1807);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j1e7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1807,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j1e7() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1807);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testStopBursting2() throws Exception
    {__CLR5_1_11dl1dlmxfs942c.R.globalSliceStart(getClass().getName(),1808);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj1e8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dl1dlmxfs942c.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dl1dlmxfs942c.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1808,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj1e8() throws Exception{try{__CLR5_1_11dl1dlmxfs942c.R.inc(1808);
    }finally{__CLR5_1_11dl1dlmxfs942c.R.flushNeeded();}}
}
