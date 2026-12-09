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
public class BasicParserTest extends ParserTestCase
{static class __CLR5_1_11ci1cimxfoju41{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,1773,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Before
    public void setUp()
    {try{__CLR5_1_11ci1cimxfoju41.R.inc(1746);
        __CLR5_1_11ci1cimxfoju41.R.inc(1747);super.setUp();
        __CLR5_1_11ci1cimxfoju41.R.inc(1748);parser = new BasicParser();
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1749);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1cl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1749,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1cl() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1749);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1750);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl1cm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1750,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl1cm() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1750);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1751);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b1cn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1751,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b1cn() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1751);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the BasicParser (CLI-184)")
    public void testNegativeOption() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1752);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj1co();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1752,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj1co() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1752);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testPropertiesOption1() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1753);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1m4t5zy1cp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testPropertiesOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1753,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1m4t5zy1cp() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1753);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testPropertiesOption2() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1754);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pdt4sf1cq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testPropertiesOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1754,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pdt4sf1cq() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1754);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}    

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testShortWithEqual() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1755);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh1cr();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1755,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh1cr() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1755);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testShortWithoutEqual() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1756);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1se6war1cs();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testShortWithoutEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1756,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1se6war1cs() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1756);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testLongWithEqualDoubleDash() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1757);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11degsq1ct();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testLongWithEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1757,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11degsq1ct() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1757);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1758);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr51cu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1758,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr51cu() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1758);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1759);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj1cv();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1759,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj1cv() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1759);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1760);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm01cw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1760,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm01cw() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1760);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1761);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn1cx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1761,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn1cx() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1761);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1762);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas61cy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1762,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas61cy() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1762);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1763);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr41cz();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1763,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr41cz() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1763);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1764);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl1d0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1764,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl1d0() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1764);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1765);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc21d1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1765,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc21d1() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1765);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1766);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j1d2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1766,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j1d2() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1766);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1767);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i91d3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1767,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i91d3() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1767);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testBursting() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1768);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl1d4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1768,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl1d4() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1768);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1769);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u31d5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1769,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u31d5() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1769);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1770);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx1d6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1770,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx1d6() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1770);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testStopBursting() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1771);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j1d7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1771,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j1d7() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1771);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testStopBursting2() throws Exception
    {__CLR5_1_11ci1cimxfoju41.R.globalSliceStart(getClass().getName(),1772);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj1d8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11ci1cimxfoju41.R.rethrow($CLV_t2$);}finally{__CLR5_1_11ci1cimxfoju41.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1772,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj1d8() throws Exception{try{__CLR5_1_11ci1cimxfoju41.R.inc(1772);
    }finally{__CLR5_1_11ci1cimxfoju41.R.flushNeeded();}}
}
