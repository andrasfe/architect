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
{static class __CLR5_1_11f31f3mxfoju56{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,2131,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private static final String EOL = System.getProperty("line.separator");

    @Test
    public void testFindWrapPos() throws Exception
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1839);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1r35iai1f3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testFindWrapPos",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1839,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1r35iai1f3() throws Exception{try{__CLR5_1_11f31f3mxfoju56.R.inc(1839);
        __CLR5_1_11f31f3mxfoju56.R.inc(1840);HelpFormatter hf = new HelpFormatter();

        __CLR5_1_11f31f3mxfoju56.R.inc(1841);String text = "This is a test.";
        // text width should be max 8; the wrap position is 7
        __CLR5_1_11f31f3mxfoju56.R.inc(1842);assertEquals("wrap position", 7, hf.findWrapPos(text, 8, 0));
        
        // starting from 8 must give -1 - the wrap pos is after end
        __CLR5_1_11f31f3mxfoju56.R.inc(1843);assertEquals("wrap position 2", -1, hf.findWrapPos(text, 8, 8));
        
        // words longer than the width are cut
        __CLR5_1_11f31f3mxfoju56.R.inc(1844);text = "aaaa aa";
        __CLR5_1_11f31f3mxfoju56.R.inc(1845);assertEquals("wrap position 3", 3, hf.findWrapPos(text, 3, 0));
        
        // last word length is equal to the width
        __CLR5_1_11f31f3mxfoju56.R.inc(1846);text = "aaaaaa aaaaaa";
        __CLR5_1_11f31f3mxfoju56.R.inc(1847);assertEquals("wrap position 4", 6, hf.findWrapPos(text, 6, 0));
        __CLR5_1_11f31f3mxfoju56.R.inc(1848);assertEquals("wrap position 4", -1, hf.findWrapPos(text, 6, 7));
        
        __CLR5_1_11f31f3mxfoju56.R.inc(1849);text = "aaaaaa\n aaaaaa";
        __CLR5_1_11f31f3mxfoju56.R.inc(1850);assertEquals("wrap position 5", 7, hf.findWrapPos(text, 6, 0));
        
        __CLR5_1_11f31f3mxfoju56.R.inc(1851);text = "aaaaaa\t aaaaaa";
        __CLR5_1_11f31f3mxfoju56.R.inc(1852);assertEquals("wrap position 6", 7, hf.findWrapPos(text, 6, 0));
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextWordCut()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1853);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pox9pn1fh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextWordCut",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1853,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pox9pn1fh(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1853);
        __CLR5_1_11f31f3mxfoju56.R.inc(1854);int width = 7;
        __CLR5_1_11f31f3mxfoju56.R.inc(1855);int padding = 0;
        __CLR5_1_11f31f3mxfoju56.R.inc(1856);String text = "Thisisatest.";
        __CLR5_1_11f31f3mxfoju56.R.inc(1857);String expected = "Thisisa" + EOL + 
                          "test.";
        
        __CLR5_1_11f31f3mxfoju56.R.inc(1858);StringBuffer sb = new StringBuffer();
        __CLR5_1_11f31f3mxfoju56.R.inc(1859);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11f31f3mxfoju56.R.inc(1860);assertEquals("cut and wrap", expected, sb.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextSingleLine()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1861);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1cwuhar1fp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextSingleLine",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1861,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1cwuhar1fp(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1861);
        // single line text
        __CLR5_1_11f31f3mxfoju56.R.inc(1862);int width = 12;
        __CLR5_1_11f31f3mxfoju56.R.inc(1863);int padding = 0;
        __CLR5_1_11f31f3mxfoju56.R.inc(1864);String text = "This is a test.";
        __CLR5_1_11f31f3mxfoju56.R.inc(1865);String expected = "This is a" + EOL + 
                          "test.";
        
        __CLR5_1_11f31f3mxfoju56.R.inc(1866);StringBuffer sb = new StringBuffer();
        __CLR5_1_11f31f3mxfoju56.R.inc(1867);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11f31f3mxfoju56.R.inc(1868);assertEquals("single line text", expected, sb.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextSingleLinePadded()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1869);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1sk961v1fx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextSingleLinePadded",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1869,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1sk961v1fx(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1869);
        // single line padded text
        __CLR5_1_11f31f3mxfoju56.R.inc(1870);int width = 12;
        __CLR5_1_11f31f3mxfoju56.R.inc(1871);int padding = 4;
        __CLR5_1_11f31f3mxfoju56.R.inc(1872);String text = "This is a test.";
        __CLR5_1_11f31f3mxfoju56.R.inc(1873);String expected = "This is a" + EOL + 
                          "    test.";
        
        __CLR5_1_11f31f3mxfoju56.R.inc(1874);StringBuffer sb = new StringBuffer();
        __CLR5_1_11f31f3mxfoju56.R.inc(1875);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11f31f3mxfoju56.R.inc(1876);assertEquals("single line padded text", expected, sb.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextSingleLinePadded2()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1877);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19pwopv1g5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextSingleLinePadded2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1877,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19pwopv1g5(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1877);
        // single line padded text 2
        __CLR5_1_11f31f3mxfoju56.R.inc(1878);int width = 53;
        __CLR5_1_11f31f3mxfoju56.R.inc(1879);int padding = 24;
        __CLR5_1_11f31f3mxfoju56.R.inc(1880);String text = "  -p,--period <PERIOD>  PERIOD is time duration of form " +
                      "DATE[-DATE] where DATE has form YYYY[MM[DD]]";
        __CLR5_1_11f31f3mxfoju56.R.inc(1881);String expected = "  -p,--period <PERIOD>  PERIOD is time duration of" + EOL +
                          "                        form DATE[-DATE] where DATE" + EOL +
                          "                        has form YYYY[MM[DD]]";
        
        __CLR5_1_11f31f3mxfoju56.R.inc(1882);StringBuffer sb = new StringBuffer();
        __CLR5_1_11f31f3mxfoju56.R.inc(1883);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11f31f3mxfoju56.R.inc(1884);assertEquals("single line padded text 2", expected, sb.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextMultiLine()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1885);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1u5ktcm1gd();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextMultiLine",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1885,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1u5ktcm1gd(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1885);
        // multi line text
        __CLR5_1_11f31f3mxfoju56.R.inc(1886);int width = 16;
        __CLR5_1_11f31f3mxfoju56.R.inc(1887);int padding = 0;
        __CLR5_1_11f31f3mxfoju56.R.inc(1888);String expected = "aaaa aaaa aaaa" + EOL +
                      "aaaaaa" + EOL +
                      "aaaaa";

        __CLR5_1_11f31f3mxfoju56.R.inc(1889);StringBuffer sb = new StringBuffer();
        __CLR5_1_11f31f3mxfoju56.R.inc(1890);new HelpFormatter().renderWrappedText(sb, width, padding, expected);
        __CLR5_1_11f31f3mxfoju56.R.inc(1891);assertEquals("multi line text", expected, sb.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testRenderWrappedTextMultiLinePadded()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1892);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1npsjs61gk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRenderWrappedTextMultiLinePadded",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1892,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1npsjs61gk(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1892);
        // multi-line padded text
        __CLR5_1_11f31f3mxfoju56.R.inc(1893);int width = 16;
        __CLR5_1_11f31f3mxfoju56.R.inc(1894);int padding = 4;
        __CLR5_1_11f31f3mxfoju56.R.inc(1895);String text = "aaaa aaaa aaaa" + EOL +
                      "aaaaaa" + EOL +
                      "aaaaa";
        __CLR5_1_11f31f3mxfoju56.R.inc(1896);String expected = "aaaa aaaa aaaa" + EOL +
                          "    aaaaaa" + EOL +
                          "    aaaaa";
        
        __CLR5_1_11f31f3mxfoju56.R.inc(1897);StringBuffer sb = new StringBuffer();
        __CLR5_1_11f31f3mxfoju56.R.inc(1898);new HelpFormatter().renderWrappedText(sb, width, padding, text);
        __CLR5_1_11f31f3mxfoju56.R.inc(1899);assertEquals("multi-line padded text", expected, sb.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testPrintOptions() throws Exception
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1900);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11byq7q1gs();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1900,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11byq7q1gs() throws Exception{try{__CLR5_1_11f31f3mxfoju56.R.inc(1900);
        __CLR5_1_11f31f3mxfoju56.R.inc(1901);StringBuffer sb = new StringBuffer();
        __CLR5_1_11f31f3mxfoju56.R.inc(1902);HelpFormatter hf = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1903);final int leftPad = 1;
        __CLR5_1_11f31f3mxfoju56.R.inc(1904);final int descPad = 3;
        __CLR5_1_11f31f3mxfoju56.R.inc(1905);final String lpad = hf.createPadding(leftPad);
        __CLR5_1_11f31f3mxfoju56.R.inc(1906);final String dpad = hf.createPadding(descPad);
        __CLR5_1_11f31f3mxfoju56.R.inc(1907);Options options = null;
        __CLR5_1_11f31f3mxfoju56.R.inc(1908);String expected = null;

        __CLR5_1_11f31f3mxfoju56.R.inc(1909);options = new Options().addOption("a", false, "aaaa aaaa aaaa aaaa aaaa");
        __CLR5_1_11f31f3mxfoju56.R.inc(1910);expected = lpad + "-a" + dpad + "aaaa aaaa aaaa aaaa aaaa";
        __CLR5_1_11f31f3mxfoju56.R.inc(1911);hf.renderOptions(sb, 60, options, leftPad, descPad);
        __CLR5_1_11f31f3mxfoju56.R.inc(1912);assertEquals("simple non-wrapped option", expected, sb.toString());

        __CLR5_1_11f31f3mxfoju56.R.inc(1913);int nextLineTabStop = leftPad + descPad + "-a".length();
        __CLR5_1_11f31f3mxfoju56.R.inc(1914);expected = lpad + "-a" + dpad + "aaaa aaaa aaaa" + EOL +
                   hf.createPadding(nextLineTabStop) + "aaaa aaaa";
        __CLR5_1_11f31f3mxfoju56.R.inc(1915);sb.setLength(0);
        __CLR5_1_11f31f3mxfoju56.R.inc(1916);hf.renderOptions(sb, nextLineTabStop + 17, options, leftPad, descPad);
        __CLR5_1_11f31f3mxfoju56.R.inc(1917);assertEquals("simple wrapped option", expected, sb.toString());


        __CLR5_1_11f31f3mxfoju56.R.inc(1918);options = new Options().addOption("a", "aaa", false, "dddd dddd dddd dddd");
        __CLR5_1_11f31f3mxfoju56.R.inc(1919);expected = lpad + "-a,--aaa" + dpad + "dddd dddd dddd dddd";
        __CLR5_1_11f31f3mxfoju56.R.inc(1920);sb.setLength(0);
        __CLR5_1_11f31f3mxfoju56.R.inc(1921);hf.renderOptions(sb, 60, options, leftPad, descPad);
        __CLR5_1_11f31f3mxfoju56.R.inc(1922);assertEquals("long non-wrapped option", expected, sb.toString());

        __CLR5_1_11f31f3mxfoju56.R.inc(1923);nextLineTabStop = leftPad + descPad + "-a,--aaa".length();
        __CLR5_1_11f31f3mxfoju56.R.inc(1924);expected = lpad + "-a,--aaa" + dpad + "dddd dddd" + EOL +
                   hf.createPadding(nextLineTabStop) + "dddd dddd";
        __CLR5_1_11f31f3mxfoju56.R.inc(1925);sb.setLength(0);
        __CLR5_1_11f31f3mxfoju56.R.inc(1926);hf.renderOptions(sb, 25, options, leftPad, descPad);
        __CLR5_1_11f31f3mxfoju56.R.inc(1927);assertEquals("long wrapped option", expected, sb.toString());

        __CLR5_1_11f31f3mxfoju56.R.inc(1928);options = new Options().
                addOption("a", "aaa", false, "dddd dddd dddd dddd").
                addOption("b", false, "feeee eeee eeee eeee");
        __CLR5_1_11f31f3mxfoju56.R.inc(1929);expected = lpad + "-a,--aaa" + dpad + "dddd dddd" + EOL +
                   hf.createPadding(nextLineTabStop) + "dddd dddd" + EOL +
                   lpad + "-b      " + dpad + "feeee eeee" + EOL +
                   hf.createPadding(nextLineTabStop) + "eeee eeee";
        __CLR5_1_11f31f3mxfoju56.R.inc(1930);sb.setLength(0);
        __CLR5_1_11f31f3mxfoju56.R.inc(1931);hf.renderOptions(sb, 25, options, leftPad, descPad);
        __CLR5_1_11f31f3mxfoju56.R.inc(1932);assertEquals("multiple wrapped options", expected, sb.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testPrintHelpWithEmptySyntax()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1933);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16nb0az1hp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintHelpWithEmptySyntax",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1933,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16nb0az1hp(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1933);
        __CLR5_1_11f31f3mxfoju56.R.inc(1934);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1935);try
        {
            __CLR5_1_11f31f3mxfoju56.R.inc(1936);formatter.printHelp(null, new Options());
            __CLR5_1_11f31f3mxfoju56.R.inc(1937);fail("null command line syntax should be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }

        __CLR5_1_11f31f3mxfoju56.R.inc(1938);try
        {
            __CLR5_1_11f31f3mxfoju56.R.inc(1939);formatter.printHelp("", new Options());
            __CLR5_1_11f31f3mxfoju56.R.inc(1940);fail("empty command line syntax should be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testAutomaticUsage() throws Exception
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1941);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hizlbj1hx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testAutomaticUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1941,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hizlbj1hx() throws Exception{try{__CLR5_1_11f31f3mxfoju56.R.inc(1941);
        __CLR5_1_11f31f3mxfoju56.R.inc(1942);HelpFormatter hf = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1943);Options options = null;
        __CLR5_1_11f31f3mxfoju56.R.inc(1944);String expected = "usage: app [-a]";
        __CLR5_1_11f31f3mxfoju56.R.inc(1945);ByteArrayOutputStream out = new ByteArrayOutputStream();
        __CLR5_1_11f31f3mxfoju56.R.inc(1946);PrintWriter pw = new PrintWriter(out);

        __CLR5_1_11f31f3mxfoju56.R.inc(1947);options = new Options().addOption("a", false, "aaaa aaaa aaaa aaaa aaaa");
        __CLR5_1_11f31f3mxfoju56.R.inc(1948);hf.printUsage(pw, 60, "app", options);
        __CLR5_1_11f31f3mxfoju56.R.inc(1949);pw.flush();
        __CLR5_1_11f31f3mxfoju56.R.inc(1950);assertEquals("simple auto usage", expected, out.toString().trim());
        __CLR5_1_11f31f3mxfoju56.R.inc(1951);out.reset();

        __CLR5_1_11f31f3mxfoju56.R.inc(1952);expected = "usage: app [-a] [-b]";
        __CLR5_1_11f31f3mxfoju56.R.inc(1953);options = new Options().addOption("a", false, "aaaa aaaa aaaa aaaa aaaa")
                .addOption("b", false, "bbb");
        __CLR5_1_11f31f3mxfoju56.R.inc(1954);hf.printUsage(pw, 60, "app", options);
        __CLR5_1_11f31f3mxfoju56.R.inc(1955);pw.flush();
        __CLR5_1_11f31f3mxfoju56.R.inc(1956);assertEquals("simple auto usage", expected, out.toString().trim());
        __CLR5_1_11f31f3mxfoju56.R.inc(1957);out.reset();
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    // This test ensures the options are properly sorted
    // See https://issues.apache.org/jira/browse/CLI-131
    @Test
    public void testPrintUsage()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1958);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1oinql1ie();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1958,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1oinql1ie(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1958);
        __CLR5_1_11f31f3mxfoju56.R.inc(1959);Option optionA = new Option("a", "first");
        __CLR5_1_11f31f3mxfoju56.R.inc(1960);Option optionB = new Option("b", "second");
        __CLR5_1_11f31f3mxfoju56.R.inc(1961);Option optionC = new Option("c", "third");
        __CLR5_1_11f31f3mxfoju56.R.inc(1962);Options opts = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(1963);opts.addOption(optionA);
        __CLR5_1_11f31f3mxfoju56.R.inc(1964);opts.addOption(optionB);
        __CLR5_1_11f31f3mxfoju56.R.inc(1965);opts.addOption(optionC);
        __CLR5_1_11f31f3mxfoju56.R.inc(1966);HelpFormatter helpFormatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1967);ByteArrayOutputStream bytesOut = new ByteArrayOutputStream();
        __CLR5_1_11f31f3mxfoju56.R.inc(1968);PrintWriter printWriter = new PrintWriter(bytesOut);
        __CLR5_1_11f31f3mxfoju56.R.inc(1969);helpFormatter.printUsage(printWriter, 80, "app", opts);
        __CLR5_1_11f31f3mxfoju56.R.inc(1970);printWriter.close();
        __CLR5_1_11f31f3mxfoju56.R.inc(1971);assertEquals("usage: app [-a] [-b] [-c]" + EOL, bytesOut.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    // uses the test for CLI-131 to implement CLI-155
    @Test
    public void testPrintSortedUsage()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1972);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1rtrlm81is();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintSortedUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1972,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1rtrlm81is(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1972);
        __CLR5_1_11f31f3mxfoju56.R.inc(1973);Options opts = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(1974);opts.addOption(new Option("a", "first"));
        __CLR5_1_11f31f3mxfoju56.R.inc(1975);opts.addOption(new Option("b", "second"));
        __CLR5_1_11f31f3mxfoju56.R.inc(1976);opts.addOption(new Option("c", "third"));

        __CLR5_1_11f31f3mxfoju56.R.inc(1977);HelpFormatter helpFormatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1978);helpFormatter.setOptionComparator(new Comparator<Option>()
        {
            public int compare(Option opt1, Option opt2)
            {try{__CLR5_1_11f31f3mxfoju56.R.inc(1979);
                // reverses the functionality of the default comparator
                __CLR5_1_11f31f3mxfoju56.R.inc(1980);return opt2.getKey().compareToIgnoreCase(opt1.getKey());
            }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}
        });

        __CLR5_1_11f31f3mxfoju56.R.inc(1981);StringWriter out = new StringWriter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1982);helpFormatter.printUsage(new PrintWriter(out), 80, "app", opts);

        __CLR5_1_11f31f3mxfoju56.R.inc(1983);assertEquals("usage: app [-c] [-b] [-a]" + EOL, out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testPrintSortedUsageWithNullComparator()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1984);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1747jar1j4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintSortedUsageWithNullComparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1984,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1747jar1j4(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1984);
        __CLR5_1_11f31f3mxfoju56.R.inc(1985);Options opts = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(1986);opts.addOption(new Option("c", "first"));
        __CLR5_1_11f31f3mxfoju56.R.inc(1987);opts.addOption(new Option("b", "second"));
        __CLR5_1_11f31f3mxfoju56.R.inc(1988);opts.addOption(new Option("a", "third"));

        __CLR5_1_11f31f3mxfoju56.R.inc(1989);HelpFormatter helpFormatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1990);helpFormatter.setOptionComparator(null);

        __CLR5_1_11f31f3mxfoju56.R.inc(1991);StringWriter out = new StringWriter();
        __CLR5_1_11f31f3mxfoju56.R.inc(1992);helpFormatter.printUsage(new PrintWriter(out), 80, "app", opts);

        __CLR5_1_11f31f3mxfoju56.R.inc(1993);assertEquals("usage: app [-c] [-b] [-a]" + EOL, out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testPrintOptionGroupUsage()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),1994);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1fl1ul51je();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintOptionGroupUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1994,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1fl1ul51je(){try{__CLR5_1_11f31f3mxfoju56.R.inc(1994);
        __CLR5_1_11f31f3mxfoju56.R.inc(1995);OptionGroup group = new OptionGroup();
        __CLR5_1_11f31f3mxfoju56.R.inc(1996);group.addOption(Option.builder("a").build());
        __CLR5_1_11f31f3mxfoju56.R.inc(1997);group.addOption(Option.builder("b").build());
        __CLR5_1_11f31f3mxfoju56.R.inc(1998);group.addOption(Option.builder("c").build());

        __CLR5_1_11f31f3mxfoju56.R.inc(1999);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2000);options.addOptionGroup(group);

        __CLR5_1_11f31f3mxfoju56.R.inc(2001);StringWriter out = new StringWriter();

        __CLR5_1_11f31f3mxfoju56.R.inc(2002);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2003);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11f31f3mxfoju56.R.inc(2004);assertEquals("usage: app [-a | -b | -c]" + EOL, out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testPrintRequiredOptionGroupUsage()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2005);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1daqvw81jp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintRequiredOptionGroupUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2005,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1daqvw81jp(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2005);
        __CLR5_1_11f31f3mxfoju56.R.inc(2006);OptionGroup group = new OptionGroup();
        __CLR5_1_11f31f3mxfoju56.R.inc(2007);group.addOption(Option.builder("a").build());
        __CLR5_1_11f31f3mxfoju56.R.inc(2008);group.addOption(Option.builder("b").build());
        __CLR5_1_11f31f3mxfoju56.R.inc(2009);group.addOption(Option.builder("c").build());
        __CLR5_1_11f31f3mxfoju56.R.inc(2010);group.setRequired(true);

        __CLR5_1_11f31f3mxfoju56.R.inc(2011);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2012);options.addOptionGroup(group);

        __CLR5_1_11f31f3mxfoju56.R.inc(2013);StringWriter out = new StringWriter();

        __CLR5_1_11f31f3mxfoju56.R.inc(2014);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2015);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11f31f3mxfoju56.R.inc(2016);assertEquals("usage: app -a | -b | -c" + EOL, out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testPrintOptionWithEmptyArgNameUsage()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2017);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1v9m1cy1k1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testPrintOptionWithEmptyArgNameUsage",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2017,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1v9m1cy1k1(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2017);
        __CLR5_1_11f31f3mxfoju56.R.inc(2018);Option option = new Option("f", true, null);
        __CLR5_1_11f31f3mxfoju56.R.inc(2019);option.setArgName("");
        __CLR5_1_11f31f3mxfoju56.R.inc(2020);option.setRequired(true);

        __CLR5_1_11f31f3mxfoju56.R.inc(2021);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2022);options.addOption(option);

        __CLR5_1_11f31f3mxfoju56.R.inc(2023);StringWriter out = new StringWriter();

        __CLR5_1_11f31f3mxfoju56.R.inc(2024);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2025);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11f31f3mxfoju56.R.inc(2026);assertEquals("usage: app -f" + EOL, out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testDefaultArgName()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2027);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1otv6ih1kb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testDefaultArgName",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2027,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1otv6ih1kb(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2027);
        __CLR5_1_11f31f3mxfoju56.R.inc(2028);Option option = Option.builder("f").hasArg().required(true).build();
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2029);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2030);options.addOption(option);
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2031);StringWriter out = new StringWriter();

        __CLR5_1_11f31f3mxfoju56.R.inc(2032);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2033);formatter.setArgName("argument");
        __CLR5_1_11f31f3mxfoju56.R.inc(2034);formatter.printUsage(new PrintWriter(out), 80, "app", options);

        __CLR5_1_11f31f3mxfoju56.R.inc(2035);assertEquals("usage: app -f <argument>" + EOL, out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testRtrim()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2036);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1mfm1491kk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testRtrim",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2036,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1mfm1491kk(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2036);
        __CLR5_1_11f31f3mxfoju56.R.inc(2037);HelpFormatter formatter = new HelpFormatter();

        __CLR5_1_11f31f3mxfoju56.R.inc(2038);assertEquals(null, formatter.rtrim(null));
        __CLR5_1_11f31f3mxfoju56.R.inc(2039);assertEquals("", formatter.rtrim(""));
        __CLR5_1_11f31f3mxfoju56.R.inc(2040);assertEquals("  foo", formatter.rtrim("  foo  "));
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testAccessors()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2041);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hde3s11kp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testAccessors",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2041,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hde3s11kp(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2041);
        __CLR5_1_11f31f3mxfoju56.R.inc(2042);HelpFormatter formatter = new HelpFormatter();

        __CLR5_1_11f31f3mxfoju56.R.inc(2043);formatter.setArgName("argname");
        __CLR5_1_11f31f3mxfoju56.R.inc(2044);assertEquals("arg name", "argname", formatter.getArgName());

        __CLR5_1_11f31f3mxfoju56.R.inc(2045);formatter.setDescPadding(3);
        __CLR5_1_11f31f3mxfoju56.R.inc(2046);assertEquals("desc padding", 3, formatter.getDescPadding());

        __CLR5_1_11f31f3mxfoju56.R.inc(2047);formatter.setLeftPadding(7);
        __CLR5_1_11f31f3mxfoju56.R.inc(2048);assertEquals("left padding", 7, formatter.getLeftPadding());

        __CLR5_1_11f31f3mxfoju56.R.inc(2049);formatter.setLongOptPrefix("~~");
        __CLR5_1_11f31f3mxfoju56.R.inc(2050);assertEquals("long opt prefix", "~~", formatter.getLongOptPrefix());

        __CLR5_1_11f31f3mxfoju56.R.inc(2051);formatter.setNewLine("\n");
        __CLR5_1_11f31f3mxfoju56.R.inc(2052);assertEquals("new line", "\n", formatter.getNewLine());

        __CLR5_1_11f31f3mxfoju56.R.inc(2053);formatter.setOptPrefix("~");
        __CLR5_1_11f31f3mxfoju56.R.inc(2054);assertEquals("opt prefix", "~", formatter.getOptPrefix());

        __CLR5_1_11f31f3mxfoju56.R.inc(2055);formatter.setSyntaxPrefix("-> ");
        __CLR5_1_11f31f3mxfoju56.R.inc(2056);assertEquals("syntax prefix", "-> ", formatter.getSyntaxPrefix());

        __CLR5_1_11f31f3mxfoju56.R.inc(2057);formatter.setWidth(80);
        __CLR5_1_11f31f3mxfoju56.R.inc(2058);assertEquals("width", 80, formatter.getWidth());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}
    
    @Test
    public void testHeaderStartingWithLineSeparator()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2059);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1f7bs6l1l7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testHeaderStartingWithLineSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2059,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1f7bs6l1l7(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2059);
        // related to Bugzilla #21215
        __CLR5_1_11f31f3mxfoju56.R.inc(2060);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2061);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2062);String header = EOL + "Header";
        __CLR5_1_11f31f3mxfoju56.R.inc(2063);String footer = "Footer";
        __CLR5_1_11f31f3mxfoju56.R.inc(2064);StringWriter out = new StringWriter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2065);formatter.printHelp(new PrintWriter(out), 80, "foobar", header, options, 2, 2, footer, true);
        __CLR5_1_11f31f3mxfoju56.R.inc(2066);assertEquals(
                "usage: foobar" + EOL +
                "" + EOL +
                "Header" + EOL +
                "" + EOL +
                "Footer" + EOL
                , out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testIndentedHeaderAndFooter()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2067);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1q4djch1lf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testIndentedHeaderAndFooter",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2067,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1q4djch1lf(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2067);
        // related to CLI-207
        __CLR5_1_11f31f3mxfoju56.R.inc(2068);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2069);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2070);String header = "  Header1\n  Header2";
        __CLR5_1_11f31f3mxfoju56.R.inc(2071);String footer = "  Footer1\n  Footer2";
        __CLR5_1_11f31f3mxfoju56.R.inc(2072);StringWriter out = new StringWriter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2073);formatter.printHelp(new PrintWriter(out), 80, "foobar", header, options, 2, 2, footer, true);

        __CLR5_1_11f31f3mxfoju56.R.inc(2074);assertEquals(
                "usage: foobar" + EOL +
                "  Header1" + EOL +
                "  Header2" + EOL +
                "" + EOL +
                "  Footer1" + EOL +
                "  Footer2" + EOL
                , out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testOptionWithoutShortFormat()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2075);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11jr0w71ln();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testOptionWithoutShortFormat",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2075,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11jr0w71ln(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2075);
        // related to Bugzilla #19383 (CLI-67)
        __CLR5_1_11f31f3mxfoju56.R.inc(2076);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2077);options.addOption(new Option("a", "aaa", false, "aaaaaaa"));
        __CLR5_1_11f31f3mxfoju56.R.inc(2078);options.addOption(new Option(null, "bbb", false, "bbbbbbb"));
        __CLR5_1_11f31f3mxfoju56.R.inc(2079);options.addOption(new Option("c", null, false, "ccccccc"));

        __CLR5_1_11f31f3mxfoju56.R.inc(2080);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2081);StringWriter out = new StringWriter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2082);formatter.printHelp(new PrintWriter(out), 80, "foobar", "", options, 2, 2, "", true);
        __CLR5_1_11f31f3mxfoju56.R.inc(2083);assertEquals(
                "usage: foobar [-a] [--bbb] [-c]" + EOL +
                "  -a,--aaa  aaaaaaa" + EOL +
                "     --bbb  bbbbbbb" + EOL +
                "  -c        ccccccc" + EOL
                , out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}
    
    @Test
    public void testOptionWithoutShortFormat2()
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2084);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_157tj3t1lw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testOptionWithoutShortFormat2",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2084,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_157tj3t1lw(){try{__CLR5_1_11f31f3mxfoju56.R.inc(2084);
        // related to Bugzilla #27635 (CLI-26)
        __CLR5_1_11f31f3mxfoju56.R.inc(2085);Option help = new Option("h", "help", false, "print this message");
        __CLR5_1_11f31f3mxfoju56.R.inc(2086);Option version = new Option("v", "version", false, "print version information");
        __CLR5_1_11f31f3mxfoju56.R.inc(2087);Option newRun = new Option("n", "new", false, "Create NLT cache entries only for new items");
        __CLR5_1_11f31f3mxfoju56.R.inc(2088);Option trackerRun = new Option("t", "tracker", false, "Create NLT cache entries only for tracker items");
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2089);Option timeLimit = Option.builder("l")
                                 .longOpt("limit")
                                 .hasArg()
                                 .valueSeparator()
                                 .desc("Set time limit for execution, in mintues")
                                 .build();
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2090);Option age = Option.builder("a").longOpt("age")
                                        .hasArg()
                                        .valueSeparator()
                                        .desc("Age (in days) of cache item before being recomputed")
                                        .build();
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2091);Option server = Option.builder("s").longOpt("server")
                                           .hasArg()
                                           .valueSeparator()
                                           .desc("The NLT server address")
                                           .build();
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2092);Option numResults = Option.builder("r").longOpt("results")
                                               .hasArg()
                                               .valueSeparator()
                                               .desc("Number of results per item")
                                               .build();
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2093);Option configFile = Option.builder().longOpt("config")
                                            .hasArg()
                                            .valueSeparator()
                                            .desc("Use the specified configuration file")
                                            .build();
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2094);Options mOptions = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2095);mOptions.addOption(help);
        __CLR5_1_11f31f3mxfoju56.R.inc(2096);mOptions.addOption(version);
        __CLR5_1_11f31f3mxfoju56.R.inc(2097);mOptions.addOption(newRun);
        __CLR5_1_11f31f3mxfoju56.R.inc(2098);mOptions.addOption(trackerRun);
        __CLR5_1_11f31f3mxfoju56.R.inc(2099);mOptions.addOption(timeLimit);
        __CLR5_1_11f31f3mxfoju56.R.inc(2100);mOptions.addOption(age);
        __CLR5_1_11f31f3mxfoju56.R.inc(2101);mOptions.addOption(server);
        __CLR5_1_11f31f3mxfoju56.R.inc(2102);mOptions.addOption(numResults);
        __CLR5_1_11f31f3mxfoju56.R.inc(2103);mOptions.addOption(configFile);
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2104);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2105);final String EOL = System.getProperty("line.separator");
        __CLR5_1_11f31f3mxfoju56.R.inc(2106);StringWriter out = new StringWriter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2107);formatter.printHelp(new PrintWriter(out),80,"commandline","header",mOptions,2,2,"footer",true);
        __CLR5_1_11f31f3mxfoju56.R.inc(2108);assertEquals(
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
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}
    
    @Test
    public void testHelpWithLongOptSeparator() throws Exception
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2109);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1il4gsy1ml();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testHelpWithLongOptSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2109,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1il4gsy1ml() throws Exception{try{__CLR5_1_11f31f3mxfoju56.R.inc(2109);
        __CLR5_1_11f31f3mxfoju56.R.inc(2110);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2111);options.addOption( "f", true, "the file" );
        __CLR5_1_11f31f3mxfoju56.R.inc(2112);options.addOption(Option.builder("s").longOpt("size").desc("the size").hasArg().argName("SIZE").build());
        __CLR5_1_11f31f3mxfoju56.R.inc(2113);options.addOption(Option.builder().longOpt("age").desc("the age").hasArg().build());
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2114);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2115);assertEquals(HelpFormatter.DEFAULT_LONG_OPT_SEPARATOR, formatter.getLongOptSeparator());
        __CLR5_1_11f31f3mxfoju56.R.inc(2116);formatter.setLongOptSeparator("=");
        __CLR5_1_11f31f3mxfoju56.R.inc(2117);assertEquals("=", formatter.getLongOptSeparator());
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2118);StringWriter out = new StringWriter();

        __CLR5_1_11f31f3mxfoju56.R.inc(2119);formatter.printHelp(new PrintWriter(out), 80, "create", "header", options, 2, 2, "footer");

        __CLR5_1_11f31f3mxfoju56.R.inc(2120);assertEquals(
                "usage: create" + EOL +
                "header" + EOL +
                "     --age=<arg>    the age" + EOL +
                "  -f <arg>          the file" + EOL +
                "  -s,--size=<SIZE>  the size" + EOL +
                "footer" + EOL,
                out.toString());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}

    @Test
    public void testUsageWithLongOptSeparator() throws Exception
    {__CLR5_1_11f31f3mxfoju56.R.globalSliceStart(getClass().getName(),2121);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19v7vpy1mx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11f31f3mxfoju56.R.rethrow($CLV_t2$);}finally{__CLR5_1_11f31f3mxfoju56.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.HelpFormatterTest.testUsageWithLongOptSeparator",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2121,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19v7vpy1mx() throws Exception{try{__CLR5_1_11f31f3mxfoju56.R.inc(2121);
        __CLR5_1_11f31f3mxfoju56.R.inc(2122);Options options = new Options();
        __CLR5_1_11f31f3mxfoju56.R.inc(2123);options.addOption( "f", true, "the file" );
        __CLR5_1_11f31f3mxfoju56.R.inc(2124);options.addOption(Option.builder("s").longOpt("size").desc("the size").hasArg().argName("SIZE").build());
        __CLR5_1_11f31f3mxfoju56.R.inc(2125);options.addOption(Option.builder().longOpt("age").desc("the age").hasArg().build());
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2126);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_11f31f3mxfoju56.R.inc(2127);formatter.setLongOptSeparator("=");
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2128);StringWriter out = new StringWriter();
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2129);formatter.printUsage(new PrintWriter(out), 80, "create", options);
        
        __CLR5_1_11f31f3mxfoju56.R.inc(2130);assertEquals("usage: create [--age=<arg>] [-f <arg>] [-s <SIZE>]", out.toString().trim());
    }finally{__CLR5_1_11f31f3mxfoju56.R.flushNeeded();}}
}
