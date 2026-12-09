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
import static org.junit.Assert.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Comparator;

import org.junit.Test;

/** 
 * Test case for the HelpFormatter class.
 */
public class HelpFormatterTest
{static class __CLR5_1_11dm1dmmxfqco23{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,2078,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private static final String EOL = System.getProperty("line.separator");

    @Test
    public void testFindWrapPos() throws Exception
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1786);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1r35iai1dm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testFindWrapPos",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1786,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1r35iai1dm() throws Exception{try{__CLR5_1_11dm1dmmxfqco23.R.inc(1786);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1787);HelpFormatter hf = new HelpFormatter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1788);String text = "This is a test.";
        // text width should be max 8; the wrap position is 7
        __CLR5_1_11dm1dmmxfqco23.R.inc(1789);assertEquals("wrap position", 7, hf.findWrapPos(text, 8, 0));
        
        // starting from 8 must give -1 - the wrap pos is after end
        __CLR5_1_11dm1dmmxfqco23.R.inc(1790);assertEquals("wrap position 2", -1, hf.findWrapPos(text, 8, 8));
        
        // words longer than the width are cut
        __CLR5_1_11dm1dmmxfqco23.R.inc(1791);text = "aaaa aa";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1792);assertEquals("wrap position 3", 3, hf.findWrapPos(text, 3, 0));
        
        // last word length is equal to the width
        __CLR5_1_11dm1dmmxfqco23.R.inc(1793);text = "aaaaaa aaaaaa";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1794);assertEquals("wrap position 4", 6, hf.findWrapPos(text, 6, 0));
        __CLR5_1_11dm1dmmxfqco23.R.inc(1795);assertEquals("wrap position 4", -1, hf.findWrapPos(text, 6, 7));
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1796);text = "aaaaaa\n aaaaaa";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1797);assertEquals("wrap position 5", 7, hf.findWrapPos(text, 6, 0));
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1798);text = "aaaaaa\t aaaaaa";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1799);assertEquals("wrap position 6", 7, hf.findWrapPos(text, 6, 0));
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextWordCut()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1800);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pox9pn1e0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextWordCut",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1800,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pox9pn1e0(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1800);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1801);int width = 7;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1802);int padding = 0;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1803);String text = "Thisisatest.";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1804);String expected = "Thisisa" + EOL + 
                          "test.";
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1805);StringBuffer sb = new StringBuffer();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1806);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1807);assertEquals("cut and wrap", expected, sb.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextSingleLine()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1808);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cwuhar1e8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextSingleLine",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1808,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cwuhar1e8(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1808);
        // single line text
        __CLR5_1_11dm1dmmxfqco23.R.inc(1809);int width = 12;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1810);int padding = 0;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1811);String text = "This is a test.";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1812);String expected = "This is a" + EOL + 
                          "test.";
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1813);StringBuffer sb = new StringBuffer();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1814);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1815);assertEquals("single line text", expected, sb.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextSingleLinePadded()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1816);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sk961v1eg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextSingleLinePadded",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1816,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sk961v1eg(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1816);
        // single line padded text
        __CLR5_1_11dm1dmmxfqco23.R.inc(1817);int width = 12;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1818);int padding = 4;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1819);String text = "This is a test.";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1820);String expected = "This is a" + EOL + 
                          "    test.";
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1821);StringBuffer sb = new StringBuffer();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1822);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1823);assertEquals("single line padded text", expected, sb.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextSingleLinePadded2()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1824);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19pwopv1eo();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextSingleLinePadded2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1824,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19pwopv1eo(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1824);
        // single line padded text 2
        __CLR5_1_11dm1dmmxfqco23.R.inc(1825);int width = 53;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1826);int padding = 24;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1827);String text = "  -p,--period <PERIOD>  PERIOD is time duration of form " +
                      "DATE[-DATE] where DATE has form YYYY[MM[DD]]";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1828);String expected = "  -p,--period <PERIOD>  PERIOD is time duration of" + EOL +
                          "                        form DATE[-DATE] where DATE" + EOL +
                          "                        has form YYYY[MM[DD]]";
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1829);StringBuffer sb = new StringBuffer();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1830);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1831);assertEquals("single line padded text 2", expected, sb.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextMultiLine()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1832);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1u5ktcm1ew();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextMultiLine",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1832,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1u5ktcm1ew(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1832);
        // multi line text
        __CLR5_1_11dm1dmmxfqco23.R.inc(1833);int width = 16;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1834);int padding = 0;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1835);String expected = "aaaa aaaa aaaa" + EOL +
                      "aaaaaa" + EOL +
                      "aaaaa";

        __CLR5_1_11dm1dmmxfqco23.R.inc(1836);StringBuffer sb = new StringBuffer();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1837);new HelpFormatter().renderWrappedText(sb, width, padding, expected);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1838);assertEquals("multi line text", expected, sb.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextMultiLinePadded()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1839);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1npsjs61f3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextMultiLinePadded",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1839,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1npsjs61f3(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1839);
        // multi-line padded text
        __CLR5_1_11dm1dmmxfqco23.R.inc(1840);int width = 16;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1841);int padding = 4;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1842);String text = "aaaa aaaa aaaa" + EOL +
                      "aaaaaa" + EOL +
                      "aaaaa";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1843);String expected = "aaaa aaaa aaaa" + EOL +
                          "    aaaaaa" + EOL +
                          "    aaaaa";
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1844);StringBuffer sb = new StringBuffer();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1845);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1846);assertEquals("multi-line padded text", expected, sb.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testPrintOptions() throws Exception
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1847);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11byq7q1fb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1847,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11byq7q1fb() throws Exception{try{__CLR5_1_11dm1dmmxfqco23.R.inc(1847);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1848);StringBuffer sb = new StringBuffer();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1849);HelpFormatter hf = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1850);final int leftPad = 1;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1851);final int descPad = 3;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1852);final String lpad = hf.createPadding(leftPad);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1853);final String dpad = hf.createPadding(descPad);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1854);Options options = null;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1855);String expected = null;

        __CLR5_1_11dm1dmmxfqco23.R.inc(1856);options = new Options().addOption("a", false, "aaaa aaaa aaaa aaaa aaaa");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1857);expected = lpad + "-a" + dpad + "aaaa aaaa aaaa aaaa aaaa";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1858);hf.renderOptions(sb, 60, options, leftPad, descPad);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1859);assertEquals("simple non-wrapped option", expected, sb.toString());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1860);int nextLineTabStop = leftPad + descPad + "-a".length();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1861);expected = lpad + "-a" + dpad + "aaaa aaaa aaaa" + EOL +
                   hf.createPadding(nextLineTabStop) + "aaaa aaaa";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1862);sb.setLength(0);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1863);hf.renderOptions(sb, nextLineTabStop + 17, options, leftPad, descPad);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1864);assertEquals("simple wrapped option", expected, sb.toString());


        __CLR5_1_11dm1dmmxfqco23.R.inc(1865);options = new Options().addOption("a", "aaa", false, "dddd dddd dddd dddd");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1866);expected = lpad + "-a,--aaa" + dpad + "dddd dddd dddd dddd";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1867);sb.setLength(0);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1868);hf.renderOptions(sb, 60, options, leftPad, descPad);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1869);assertEquals("long non-wrapped option", expected, sb.toString());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1870);nextLineTabStop = leftPad + descPad + "-a,--aaa".length();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1871);expected = lpad + "-a,--aaa" + dpad + "dddd dddd" + EOL +
                   hf.createPadding(nextLineTabStop) + "dddd dddd";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1872);sb.setLength(0);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1873);hf.renderOptions(sb, 25, options, leftPad, descPad);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1874);assertEquals("long wrapped option", expected, sb.toString());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1875);options = new Options().
                addOption("a", "aaa", false, "dddd dddd dddd dddd").
                addOption("b", false, "feeee eeee eeee eeee");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1876);expected = lpad + "-a,--aaa" + dpad + "dddd dddd" + EOL +
                   hf.createPadding(nextLineTabStop) + "dddd dddd" + EOL +
                   lpad + "-b      " + dpad + "feeee eeee" + EOL +
                   hf.createPadding(nextLineTabStop) + "eeee eeee";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1877);sb.setLength(0);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1878);hf.renderOptions(sb, 25, options, leftPad, descPad);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1879);assertEquals("multiple wrapped options", expected, sb.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testPrintHelpWithEmptySyntax()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1880);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16nb0az1g8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintHelpWithEmptySyntax",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1880,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16nb0az1g8(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1880);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1881);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1882);try
        {
            __CLR5_1_11dm1dmmxfqco23.R.inc(1883);formatter.printHelp(null, new Options());
            __CLR5_1_11dm1dmmxfqco23.R.inc(1884);fail("null command line syntax should be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }

        __CLR5_1_11dm1dmmxfqco23.R.inc(1885);try
        {
            __CLR5_1_11dm1dmmxfqco23.R.inc(1886);formatter.printHelp("", new Options());
            __CLR5_1_11dm1dmmxfqco23.R.inc(1887);fail("empty command line syntax should be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testAutomaticUsage() throws Exception
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1888);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hizlbj1gg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testAutomaticUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1888,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hizlbj1gg() throws Exception{try{__CLR5_1_11dm1dmmxfqco23.R.inc(1888);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1889);HelpFormatter hf = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1890);Options options = null;
        __CLR5_1_11dm1dmmxfqco23.R.inc(1891);String expected = "usage: app [-a]";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1892);ByteArrayOutputStream out = new ByteArrayOutputStream();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1893);PrintWriter pw = new PrintWriter(out);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1894);options = new Options().addOption("a", false, "aaaa aaaa aaaa aaaa aaaa");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1895);hf.printUsage(pw, 60, "app", options);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1896);pw.flush();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1897);assertEquals("simple auto usage", expected, out.toString().trim());
        __CLR5_1_11dm1dmmxfqco23.R.inc(1898);out.reset();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1899);expected = "usage: app [-a] [-b]";
        __CLR5_1_11dm1dmmxfqco23.R.inc(1900);options = new Options().addOption("a", false, "aaaa aaaa aaaa aaaa aaaa")
                .addOption("b", false, "bbb");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1901);hf.printUsage(pw, 60, "app", options);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1902);pw.flush();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1903);assertEquals("simple auto usage", expected, out.toString().trim());
        __CLR5_1_11dm1dmmxfqco23.R.inc(1904);out.reset();
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    // This test ensures the options are properly sorted
    // See https://issues.apache.org/jira/browse/CLI-131
    @Test
    public void testPrintUsage()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1905);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1oinql1gx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1905,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1oinql1gx(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1905);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1906);Option optionA = new Option("a", "first");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1907);Option optionB = new Option("b", "second");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1908);Option optionC = new Option("c", "third");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1909);Options opts = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1910);opts.addOption(optionA);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1911);opts.addOption(optionB);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1912);opts.addOption(optionC);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1913);HelpFormatter helpFormatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1914);ByteArrayOutputStream bytesOut = new ByteArrayOutputStream();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1915);PrintWriter printWriter = new PrintWriter(bytesOut);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1916);helpFormatter.printUsage(printWriter, 80, "app", opts);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1917);printWriter.close();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1918);assertEquals("usage: app [-a] [-b] [-c]" + EOL, bytesOut.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    // uses the test for CLI-131 to implement CLI-155
    @Test
    public void testPrintSortedUsage()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1919);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1rtrlm81hb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintSortedUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1919,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1rtrlm81hb(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1919);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1920);Options opts = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1921);opts.addOption(new Option("a", "first"));
        __CLR5_1_11dm1dmmxfqco23.R.inc(1922);opts.addOption(new Option("b", "second"));
        __CLR5_1_11dm1dmmxfqco23.R.inc(1923);opts.addOption(new Option("c", "third"));

        __CLR5_1_11dm1dmmxfqco23.R.inc(1924);HelpFormatter helpFormatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1925);helpFormatter.setOptionComparator(new Comparator<Option>()
        {
            public int compare(Option opt1, Option opt2)
            {try{__CLR5_1_11dm1dmmxfqco23.R.inc(1926);
                // reverses the functionality of the default comparator
                __CLR5_1_11dm1dmmxfqco23.R.inc(1927);return opt2.getKey().compareToIgnoreCase(opt1.getKey());
            }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}
        });

        __CLR5_1_11dm1dmmxfqco23.R.inc(1928);StringWriter out = new StringWriter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1929);helpFormatter.printUsage(new PrintWriter(out), 80, "app", opts);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1930);assertEquals("usage: app [-c] [-b] [-a]" + EOL, out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testPrintSortedUsageWithNullComparator()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1931);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1747jar1hn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintSortedUsageWithNullComparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1931,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1747jar1hn(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1931);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1932);Options opts = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1933);opts.addOption(new Option("c", "first"));
        __CLR5_1_11dm1dmmxfqco23.R.inc(1934);opts.addOption(new Option("b", "second"));
        __CLR5_1_11dm1dmmxfqco23.R.inc(1935);opts.addOption(new Option("a", "third"));

        __CLR5_1_11dm1dmmxfqco23.R.inc(1936);HelpFormatter helpFormatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1937);helpFormatter.setOptionComparator(null);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1938);StringWriter out = new StringWriter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1939);helpFormatter.printUsage(new PrintWriter(out), 80, "app", opts);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1940);assertEquals("usage: app [-c] [-b] [-a]" + EOL, out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testPrintOptionGroupUsage()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1941);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1fl1ul51hx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintOptionGroupUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1941,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1fl1ul51hx(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1941);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1942);OptionGroup group = new OptionGroup();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1943);group.addOption(Option.builder("a").build());
        __CLR5_1_11dm1dmmxfqco23.R.inc(1944);group.addOption(Option.builder("b").build());
        __CLR5_1_11dm1dmmxfqco23.R.inc(1945);group.addOption(Option.builder("c").build());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1946);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1947);options.addOptionGroup(group);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1948);StringWriter out = new StringWriter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1949);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1950);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1951);assertEquals("usage: app [-a | -b | -c]" + EOL, out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testPrintRequiredOptionGroupUsage()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1952);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1daqvw81i8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintRequiredOptionGroupUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1952,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1daqvw81i8(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1952);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1953);OptionGroup group = new OptionGroup();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1954);group.addOption(Option.builder("a").build());
        __CLR5_1_11dm1dmmxfqco23.R.inc(1955);group.addOption(Option.builder("b").build());
        __CLR5_1_11dm1dmmxfqco23.R.inc(1956);group.addOption(Option.builder("c").build());
        __CLR5_1_11dm1dmmxfqco23.R.inc(1957);group.setRequired(true);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1958);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1959);options.addOptionGroup(group);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1960);StringWriter out = new StringWriter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1961);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1962);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1963);assertEquals("usage: app -a | -b | -c" + EOL, out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testPrintOptionWithEmptyArgNameUsage()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1964);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1v9m1cy1ik();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintOptionWithEmptyArgNameUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1964,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1v9m1cy1ik(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1964);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1965);Option option = new Option("f", true, null);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1966);option.setArgName("");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1967);option.setRequired(true);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1968);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1969);options.addOption(option);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1970);StringWriter out = new StringWriter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1971);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1972);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1973);assertEquals("usage: app -f" + EOL, out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testDefaultArgName()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1974);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1otv6ih1iu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testDefaultArgName",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1974,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1otv6ih1iu(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1974);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1975);Option option = Option.builder("f").hasArg().required(true).build();
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1976);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1977);options.addOption(option);
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(1978);StringWriter out = new StringWriter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1979);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(1980);formatter.setArgName("argument");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1981);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11dm1dmmxfqco23.R.inc(1982);assertEquals("usage: app -f <argument>" + EOL, out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testRtrim()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1983);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1mfm1491j3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRtrim",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1983,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1mfm1491j3(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1983);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1984);HelpFormatter formatter = new HelpFormatter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1985);assertEquals(null, formatter.rtrim(null));
        __CLR5_1_11dm1dmmxfqco23.R.inc(1986);assertEquals("", formatter.rtrim(""));
        __CLR5_1_11dm1dmmxfqco23.R.inc(1987);assertEquals("  foo", formatter.rtrim("  foo  "));
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testAccessors()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),1988);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hde3s11j8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testAccessors",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1988,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hde3s11j8(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(1988);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1989);HelpFormatter formatter = new HelpFormatter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(1990);formatter.setArgName("argname");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1991);assertEquals("arg name", "argname", formatter.getArgName());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1992);formatter.setDescPadding(3);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1993);assertEquals("desc padding", 3, formatter.getDescPadding());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1994);formatter.setLeftPadding(7);
        __CLR5_1_11dm1dmmxfqco23.R.inc(1995);assertEquals("left padding", 7, formatter.getLeftPadding());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1996);formatter.setLongOptPrefix("~~");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1997);assertEquals("long opt prefix", "~~", formatter.getLongOptPrefix());

        __CLR5_1_11dm1dmmxfqco23.R.inc(1998);formatter.setNewLine("\n");
        __CLR5_1_11dm1dmmxfqco23.R.inc(1999);assertEquals("new line", "\n", formatter.getNewLine());

        __CLR5_1_11dm1dmmxfqco23.R.inc(2000);formatter.setOptPrefix("~");
        __CLR5_1_11dm1dmmxfqco23.R.inc(2001);assertEquals("opt prefix", "~", formatter.getOptPrefix());

        __CLR5_1_11dm1dmmxfqco23.R.inc(2002);formatter.setSyntaxPrefix("-> ");
        __CLR5_1_11dm1dmmxfqco23.R.inc(2003);assertEquals("syntax prefix", "-> ", formatter.getSyntaxPrefix());

        __CLR5_1_11dm1dmmxfqco23.R.inc(2004);formatter.setWidth(80);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2005);assertEquals("width", 80, formatter.getWidth());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}
    
    @Test
    public void testHeaderStartingWithLineSeparator()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),2006);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1f7bs6l1jq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testHeaderStartingWithLineSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2006,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1f7bs6l1jq(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(2006);
        // related to Bugzilla #21215
        __CLR5_1_11dm1dmmxfqco23.R.inc(2007);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2008);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2009);String header = EOL + "Header";
        __CLR5_1_11dm1dmmxfqco23.R.inc(2010);String footer = "Footer";
        __CLR5_1_11dm1dmmxfqco23.R.inc(2011);StringWriter out = new StringWriter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2012);formatter.printHelp(new PrintWriter(out), 80, "foobar", header, options, 2, 2, footer, true);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2013);assertEquals(
                "usage: foobar" + EOL +
                "" + EOL +
                "Header" + EOL +
                "" + EOL +
                "Footer" + EOL
                , out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testIndentedHeaderAndFooter()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),2014);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1q4djch1jy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testIndentedHeaderAndFooter",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2014,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1q4djch1jy(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(2014);
        // related to CLI-207
        __CLR5_1_11dm1dmmxfqco23.R.inc(2015);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2016);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2017);String header = "  Header1\n  Header2";
        __CLR5_1_11dm1dmmxfqco23.R.inc(2018);String footer = "  Footer1\n  Footer2";
        __CLR5_1_11dm1dmmxfqco23.R.inc(2019);StringWriter out = new StringWriter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2020);formatter.printHelp(new PrintWriter(out), 80, "foobar", header, options, 2, 2, footer, true);

        __CLR5_1_11dm1dmmxfqco23.R.inc(2021);assertEquals(
                "usage: foobar" + EOL +
                "  Header1" + EOL +
                "  Header2" + EOL +
                "" + EOL +
                "  Footer1" + EOL +
                "  Footer2" + EOL
                , out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testOptionWithoutShortFormat()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),2022);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11jr0w71k6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testOptionWithoutShortFormat",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2022,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11jr0w71k6(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(2022);
        // related to Bugzilla #19383 (CLI-67)
        __CLR5_1_11dm1dmmxfqco23.R.inc(2023);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2024);options.addOption(new Option("a", "aaa", false, "aaaaaaa"));
        __CLR5_1_11dm1dmmxfqco23.R.inc(2025);options.addOption(new Option(null, "bbb", false, "bbbbbbb"));
        __CLR5_1_11dm1dmmxfqco23.R.inc(2026);options.addOption(new Option("c", null, false, "ccccccc"));

        __CLR5_1_11dm1dmmxfqco23.R.inc(2027);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2028);StringWriter out = new StringWriter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2029);formatter.printHelp(new PrintWriter(out), 80, "foobar", "", options, 2, 2, "", true);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2030);assertEquals(
                "usage: foobar [-a] [--bbb] [-c]" + EOL +
                "  -a,--aaa  aaaaaaa" + EOL +
                "     --bbb  bbbbbbb" + EOL +
                "  -c        ccccccc" + EOL
                , out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}
    
    @Test
    public void testOptionWithoutShortFormat2()
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),2031);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_157tj3t1kf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testOptionWithoutShortFormat2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2031,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_157tj3t1kf(){try{__CLR5_1_11dm1dmmxfqco23.R.inc(2031);
        // related to Bugzilla #27635 (CLI-26)
        __CLR5_1_11dm1dmmxfqco23.R.inc(2032);Option help = new Option("h", "help", false, "print this message");
        __CLR5_1_11dm1dmmxfqco23.R.inc(2033);Option version = new Option("v", "version", false, "print version information");
        __CLR5_1_11dm1dmmxfqco23.R.inc(2034);Option newRun = new Option("n", "new", false, "Create NLT cache entries only for new items");
        __CLR5_1_11dm1dmmxfqco23.R.inc(2035);Option trackerRun = new Option("t", "tracker", false, "Create NLT cache entries only for tracker items");
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2036);Option timeLimit = Option.builder("l")
                                 .longOpt("limit")
                                 .hasArg()
                                 .valueSeparator()
                                 .desc("Set time limit for execution, in mintues")
                                 .build();
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2037);Option age = Option.builder("a").longOpt("age")
                                        .hasArg()
                                        .valueSeparator()
                                        .desc("Age (in days) of cache item before being recomputed")
                                        .build();
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2038);Option server = Option.builder("s").longOpt("server")
                                           .hasArg()
                                           .valueSeparator()
                                           .desc("The NLT server address")
                                           .build();
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2039);Option numResults = Option.builder("r").longOpt("results")
                                               .hasArg()
                                               .valueSeparator()
                                               .desc("Number of results per item")
                                               .build();
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2040);Option configFile = Option.builder().longOpt("config")
                                            .hasArg()
                                            .valueSeparator()
                                            .desc("Use the specified configuration file")
                                            .build();
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2041);Options mOptions = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2042);mOptions.addOption(help);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2043);mOptions.addOption(version);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2044);mOptions.addOption(newRun);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2045);mOptions.addOption(trackerRun);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2046);mOptions.addOption(timeLimit);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2047);mOptions.addOption(age);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2048);mOptions.addOption(server);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2049);mOptions.addOption(numResults);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2050);mOptions.addOption(configFile);
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2051);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2052);final String EOL = System.getProperty("line.separator");
        __CLR5_1_11dm1dmmxfqco23.R.inc(2053);StringWriter out = new StringWriter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2054);formatter.printHelp(new PrintWriter(out),80,"commandline","header",mOptions,2,2,"footer",true);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2055);assertEquals(
                "usage: commandline [-a <arg>] [--config <arg>] [-h] [-l <arg>] [-n] [-r <arg>]" + EOL +
                "       [-s <arg>] [-t] [-v]" + EOL +
                "header"+EOL+
                "  -a,--age <arg>      Age (in days) of cache item before being recomputed"+EOL+
                "     --config <arg>   Use the specified configuration file"+EOL+
                "  -h,--help           print this message"+EOL+
                "  -l,--limit <arg>    Set time limit for execution, in mintues"+EOL+
                "  -n,--new            Create NLT cache entries only for new items"+EOL+
                "  -r,--results <arg>  Number of results per item"+EOL+
                "  -s,--server <arg>   The NLT server address"+EOL+
                "  -t,--tracker        Create NLT cache entries only for tracker items"+EOL+
                "  -v,--version        print version information"+EOL+
                "footer"+EOL
                ,out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}
    
    @Test
    public void testHelpWithLongOptSeparator() throws Exception
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),2056);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1il4gsy1l4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testHelpWithLongOptSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2056,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1il4gsy1l4() throws Exception{try{__CLR5_1_11dm1dmmxfqco23.R.inc(2056);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2057);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2058);options.addOption( "f", true, "the file" );
        __CLR5_1_11dm1dmmxfqco23.R.inc(2059);options.addOption(Option.builder("s").longOpt("size").desc("the size").hasArg().argName("SIZE").build());
        __CLR5_1_11dm1dmmxfqco23.R.inc(2060);options.addOption(Option.builder().longOpt("age").desc("the age").hasArg().build());
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2061);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2062);assertEquals(HelpFormatter.DEFAULT_LONG_OPT_SEPARATOR, formatter.getLongOptSeparator());
        __CLR5_1_11dm1dmmxfqco23.R.inc(2063);formatter.setLongOptSeparator("=");
        __CLR5_1_11dm1dmmxfqco23.R.inc(2064);assertEquals("=", formatter.getLongOptSeparator());
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2065);StringWriter out = new StringWriter();

        __CLR5_1_11dm1dmmxfqco23.R.inc(2066);formatter.printHelp(new PrintWriter(out), 80, "create", "header", options, 2, 2, "footer");

        __CLR5_1_11dm1dmmxfqco23.R.inc(2067);assertEquals(
                "usage: create" + EOL +
                "header" + EOL +
                "     --age=<arg>    the age" + EOL +
                "  -f <arg>          the file" + EOL +
                "  -s,--size=<SIZE>  the size" + EOL +
                "footer" + EOL,
                out.toString());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}

    @Test
    public void testUsageWithLongOptSeparator() throws Exception
    {__CLR5_1_11dm1dmmxfqco23.R.globalSliceStart(getClass().getName(),2068);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19v7vpy1lg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11dm1dmmxfqco23.R.rethrow($CLV_t2$);}finally{__CLR5_1_11dm1dmmxfqco23.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testUsageWithLongOptSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2068,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19v7vpy1lg() throws Exception{try{__CLR5_1_11dm1dmmxfqco23.R.inc(2068);
        __CLR5_1_11dm1dmmxfqco23.R.inc(2069);Options options = new Options();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2070);options.addOption( "f", true, "the file" );
        __CLR5_1_11dm1dmmxfqco23.R.inc(2071);options.addOption(Option.builder("s").longOpt("size").desc("the size").hasArg().argName("SIZE").build());
        __CLR5_1_11dm1dmmxfqco23.R.inc(2072);options.addOption(Option.builder().longOpt("age").desc("the age").hasArg().build());
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2073);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11dm1dmmxfqco23.R.inc(2074);formatter.setLongOptSeparator("=");
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2075);StringWriter out = new StringWriter();
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2076);formatter.printUsage(new PrintWriter(out), 80, "create", options);
        
        __CLR5_1_11dm1dmmxfqco23.R.inc(2077);assertEquals("usage: create [--age=<arg>] [-f <arg>] [-s <SIZE>]", out.toString().trim());
    }finally{__CLR5_1_11dm1dmmxfqco23.R.flushNeeded();}}
}
