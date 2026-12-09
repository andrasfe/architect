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
{static class __CLR5_1_11ef1efmxfoju4e{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,1839,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Before
    public void setUp()
    {try{__CLR5_1_11ef1efmxfoju4e.R.inc(1815);
        __CLR5_1_11ef1efmxfoju4e.R.inc(1816);super.setUp();
        __CLR5_1_11ef1efmxfoju4e.R.inc(1817);parser = new GnuParser();
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1818);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1ei();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1818,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1ei() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1818);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1819);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl1ej();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1819,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl1ej() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1819);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1820);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b1ek();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1820,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b1ek() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1820);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser (CLI-184)")
    public void testNegativeOption() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1821);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj1el();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1821,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj1el() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1821);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithUnexpectedArgument1() throws Exception 
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1822);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18r28vq1em();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithUnexpectedArgument1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1822,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18r28vq1em() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1822);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testLongWithUnexpectedArgument2() throws Exception 
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1823);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1c027o71en();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testLongWithUnexpectedArgument2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1823,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1c027o71en() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1823);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testShortWithUnexpectedArgument() throws Exception 
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1824);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bkns1x1eo();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testShortWithUnexpectedArgument",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1824,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bkns1x1eo() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1824);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1825);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj1ep();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1825,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj1ep() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1825);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1826);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm01eq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1826,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm01eq() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1826);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1827);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn1er();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1827,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn1er() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1827);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1828);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas61es();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1828,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas61es() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1828);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1829);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr41et();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1829,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr41et() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1829);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1830);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl1eu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1830,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl1eu() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1830);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1831);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc21ev();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1831,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc21ev() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1831);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1832);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j1ew();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1832,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j1ew() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1832);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1833);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i91ex();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1833,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i91ex() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1833);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testBursting() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1834);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl1ey();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1834,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl1ey() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1834);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1835);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u31ez();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1835,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u31ez() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1835);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1836);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx1f0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1836,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx1f0() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1836);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testStopBursting() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1837);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j1f1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1837,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j1f1() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1837);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the GnuParser")
    public void testStopBursting2() throws Exception
    {__CLR5_1_11ef1efmxfoju4e.R.globalSliceStart(getClass().getName(),1838);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj1f2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ef1efmxfoju4e.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ef1efmxfoju4e.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.GnuParserTest.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1838,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj1f2() throws Exception{try{__CLR5_1_11ef1efmxfoju4e.R.inc(1838);
    }finally{__CLR5_1_11ef1efmxfoju4e.R.flushNeeded();}}
}
