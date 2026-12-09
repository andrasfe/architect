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
{static class __CLR5_1_11b11b1mxfqco0y{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,1720,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Before
    public void setUp()
    {try{__CLR5_1_11b11b1mxfqco0y.R.inc(1693);
        __CLR5_1_11b11b1mxfqco0y.R.inc(1694);super.setUp();
        __CLR5_1_11b11b1mxfqco0y.R.inc(1695);parser = new BasicParser();
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testDoubleDash2() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1696);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xew1bw1b4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testDoubleDash2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1696,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xew1bw1b4() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1696);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1697);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1nnksl1b5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1697,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1nnksl1b5() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1697);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousLongWithoutEqualSingleDash() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1698);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18ppu6b1b6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousLongWithoutEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1698,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18ppu6b1b6() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1698);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the BasicParser (CLI-184)")
    public void testNegativeOption() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1699);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_17kw2kj1b7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testNegativeOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1699,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_17kw2kj1b7() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1699);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testPropertiesOption1() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1700);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1m4t5zy1b8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testPropertiesOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1700,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1m4t5zy1b8() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1700);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testPropertiesOption2() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1701);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pdt4sf1b9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testPropertiesOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1701,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pdt4sf1b9() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1701);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}    

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testShortWithEqual() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1702);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ohwzdh1ba();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testShortWithEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1702,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ohwzdh1ba() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1702);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testShortWithoutEqual() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1703);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1se6war1bb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testShortWithoutEqual",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1703,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1se6war1bb() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1703);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testLongWithEqualDoubleDash() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1704);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11degsq1bc();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testLongWithEqualDoubleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1704,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11degsq1bc() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1704);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testLongWithEqualSingleDash() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1705);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qootr51bd();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testLongWithEqualSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1705,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qootr51bd() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1705);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}
    
    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption1() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1706);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tpjutj1be();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1706,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tpjutj1be() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1706);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption2() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1707);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wyjtm01bf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1707,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wyjtm01bf() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1707);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption3() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1708);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytk9kn1bg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1708,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytk9kn1bg() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1708);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnambiguousPartialLongOption4() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1709);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkkas61bh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnambiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1709,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkkas61bh() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1709);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption1() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1710);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p2ixr41bi();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption1",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1710,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p2ixr41bi() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1710);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption2() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1711);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sbiwjl1bj();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1711,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sbiwjl1bj() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1711);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption3() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1712);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vkivc21bk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption3",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1712,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vkivc21bk() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1712);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testAmbiguousPartialLongOption4() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1713);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ytiu4j1bl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testAmbiguousPartialLongOption4",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1713,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ytiu4j1bl() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1713);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testPartialLongOptionSingleDash() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1714);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1bcd5i91bm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testPartialLongOptionSingleDash",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1714,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1bcd5i91bm() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1714);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testBursting() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1715);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1g4pqkl1bn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1715,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1g4pqkl1bn() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1715);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testUnrecognizedOptionWithBursting() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1716);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13fy8u31bo();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testUnrecognizedOptionWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1716,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13fy8u31bo() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1716);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testMissingArgWithBursting() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1717);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16h2akx1bp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testMissingArgWithBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1717,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16h2akx1bp() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1717);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testStopBursting() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1718);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1zby38j1bq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testStopBursting",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1718,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1zby38j1bq() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1718);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}

    @Override @Test @Ignore("not supported by the BasicParser")
    public void testStopBursting2() throws Exception
    {__CLR5_1_11b11b1mxfqco0y.R.globalSliceStart(getClass().getName(),1719);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cys9wj1br();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11b11b1mxfqco0y.R.rethrow($CLV_t2$);}finally{__CLR5_1_11b11b1mxfqco0y.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.BasicParserTest.testStopBursting2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1719,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cys9wj1br() throws Exception{try{__CLR5_1_11b11b1mxfqco0y.R.inc(1719);
    }finally{__CLR5_1_11b11b1mxfqco0y.R.flushNeeded();}}
}
