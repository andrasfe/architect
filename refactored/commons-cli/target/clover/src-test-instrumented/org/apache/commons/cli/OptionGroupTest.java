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
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Properties;

import org.junit.Before;
import org.junit.Test;

@SuppressWarnings("deprecation") // tests some deprecated classes
public class OptionGroupTest
{static class __CLR5_1_11oc1ocmxfs943w{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,2306,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Options _options = null;
    private final Parser parser = new PosixParser();

    @Before
    public void setUp()
    {try{__CLR5_1_11oc1ocmxfs943w.R.inc(2172);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2173);Option file = new Option( "f", "file", false, "file to process" );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2174);Option dir = new Option( "d", "directory", false, "directory to process" );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2175);OptionGroup group = new OptionGroup();
        __CLR5_1_11oc1ocmxfs943w.R.inc(2176);group.addOption( file );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2177);group.addOption( dir );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2178);_options = new Options().addOptionGroup( group );

        __CLR5_1_11oc1ocmxfs943w.R.inc(2179);Option section = new Option( "s", "section", false, "section to process" );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2180);Option chapter = new Option( "c", "chapter", false, "chapter to process" );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2181);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11oc1ocmxfs943w.R.inc(2182);group2.addOption( section );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2183);group2.addOption( chapter );

        __CLR5_1_11oc1ocmxfs943w.R.inc(2184);_options.addOptionGroup( group2 );

        __CLR5_1_11oc1ocmxfs943w.R.inc(2185);Option importOpt = new Option( null, "import", false, "section to process" );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2186);Option exportOpt = new Option( null, "export", false, "chapter to process" );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2187);OptionGroup group3 = new OptionGroup();
        __CLR5_1_11oc1ocmxfs943w.R.inc(2188);group3.addOption( importOpt );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2189);group3.addOption( exportOpt );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2190);_options.addOptionGroup( group3 );

        __CLR5_1_11oc1ocmxfs943w.R.inc(2191);_options.addOption( "r", "revision", false, "revision number" );
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testSingleOptionFromGroup() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2192);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vtsvgz1ow();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testSingleOptionFromGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2192,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vtsvgz1ow() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2192);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2193);String[] args = new String[] { "-f" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2194);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11oc1ocmxfs943w.R.inc(2195);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2196);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2197);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2198);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2199);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2200);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testSingleOption() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2201);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kzm1vu1p5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testSingleOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2201,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kzm1vu1p5() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2201);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2202);String[] args = new String[] { "-r" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2203);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11oc1ocmxfs943w.R.inc(2204);assertTrue( "Confirm -r is set", cl.hasOption("r") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2205);assertTrue( "Confirm -f is NOT set", !cl.hasOption("f") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2206);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2207);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2208);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2209);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testTwoValidOptions() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2210);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1clxkjn1pe();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoValidOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2210,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1clxkjn1pe() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2210);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2211);String[] args = new String[] { "-r", "-f" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2212);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11oc1ocmxfs943w.R.inc(2213);assertTrue( "Confirm -r is set", cl.hasOption("r") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2214);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2215);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2216);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2217);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2218);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testSingleLongOption() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2219);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_146cezy1pn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testSingleLongOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2219,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_146cezy1pn() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2219);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2220);String[] args = new String[] { "--file" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2221);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11oc1ocmxfs943w.R.inc(2222);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2223);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2224);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2225);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2226);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2227);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testTwoValidLongOptions() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2228);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vtw4vb1pw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoValidLongOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2228,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vtw4vb1pw() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2228);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2229);String[] args = new String[] { "--revision", "--file" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2230);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11oc1ocmxfs943w.R.inc(2231);assertTrue( "Confirm -r is set", cl.hasOption("r") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2232);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2233);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2234);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2235);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2236);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testNoOptionsExtraArgs() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2237);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13uskdl1q5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testNoOptionsExtraArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2237,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13uskdl1q5() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2237);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2238);String[] args = new String[] { "arg1", "arg2" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2239);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11oc1ocmxfs943w.R.inc(2240);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2241);assertTrue( "Confirm -f is NOT set", !cl.hasOption("f") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2242);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2243);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2244);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2245);assertTrue( "Confirm TWO extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testTwoOptionsFromGroup() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2246);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1n65unc1qe();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoOptionsFromGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2246,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1n65unc1qe() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2246);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2247);String[] args = new String[] { "-f", "-d" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2248);try
        {
            __CLR5_1_11oc1ocmxfs943w.R.inc(2249);parser.parse( _options, args);
            __CLR5_1_11oc1ocmxfs943w.R.inc(2250);fail( "two arguments from group not allowed" );
        }
        catch (AlreadySelectedException e)
        {
            __CLR5_1_11oc1ocmxfs943w.R.inc(2251);assertNotNull("null option group", e.getOptionGroup());
            __CLR5_1_11oc1ocmxfs943w.R.inc(2252);assertEquals("selected option", "f", e.getOptionGroup().getSelected());
            __CLR5_1_11oc1ocmxfs943w.R.inc(2253);assertEquals("option", "d", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testTwoLongOptionsFromGroup() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2254);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pvi6vg1qm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoLongOptionsFromGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2254,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pvi6vg1qm() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2254);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2255);String[] args = new String[] { "--file", "--directory" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2256);try
        {
            __CLR5_1_11oc1ocmxfs943w.R.inc(2257);parser.parse(_options, args);
            __CLR5_1_11oc1ocmxfs943w.R.inc(2258);fail( "two arguments from group not allowed" );
        }
        catch (AlreadySelectedException e)
        {
            __CLR5_1_11oc1ocmxfs943w.R.inc(2259);assertNotNull("null option group", e.getOptionGroup());
            __CLR5_1_11oc1ocmxfs943w.R.inc(2260);assertEquals("selected option", "f", e.getOptionGroup().getSelected());
            __CLR5_1_11oc1ocmxfs943w.R.inc(2261);assertEquals("option", "d", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testTwoOptionsFromDifferentGroup() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2262);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pzdjqd1qu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoOptionsFromDifferentGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2262,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pzdjqd1qu() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2262);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2263);String[] args = new String[] { "-f", "-s" };

        __CLR5_1_11oc1ocmxfs943w.R.inc(2264);CommandLine cl = parser.parse( _options, args);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2265);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2266);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2267);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2268);assertTrue( "Confirm -s is set", cl.hasOption("s") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2269);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11oc1ocmxfs943w.R.inc(2270);assertTrue( "Confirm NO extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testTwoOptionsFromGroupWithProperties() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2271);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15fddan1r3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoOptionsFromGroupWithProperties",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2271,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15fddan1r3() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2271);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2272);String[] args = new String[] { "-f" };
        
        __CLR5_1_11oc1ocmxfs943w.R.inc(2273);Properties properties = new Properties();
        __CLR5_1_11oc1ocmxfs943w.R.inc(2274);properties.put("d", "true");
        
        __CLR5_1_11oc1ocmxfs943w.R.inc(2275);CommandLine cl = parser.parse( _options, args, properties);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2276);assertTrue(cl.hasOption("f"));
        __CLR5_1_11oc1ocmxfs943w.R.inc(2277);assertTrue(!cl.hasOption("d"));
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testValidLongOnlyOptions() throws Exception
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2278);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_197e32r1ra();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testValidLongOnlyOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2278,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_197e32r1ra() throws Exception{try{__CLR5_1_11oc1ocmxfs943w.R.inc(2278);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2279);CommandLine cl1 = parser.parse(_options, new String[]{"--export"});
        __CLR5_1_11oc1ocmxfs943w.R.inc(2280);assertTrue("Confirm --export is set", cl1.hasOption("export"));

        __CLR5_1_11oc1ocmxfs943w.R.inc(2281);CommandLine cl2 = parser.parse(_options, new String[]{"--import"});
        __CLR5_1_11oc1ocmxfs943w.R.inc(2282);assertTrue("Confirm --import is set", cl2.hasOption("import"));
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testToString()
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2283);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hrxdid1rf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testToString",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2283,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hrxdid1rf(){try{__CLR5_1_11oc1ocmxfs943w.R.inc(2283);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2284);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11oc1ocmxfs943w.R.inc(2285);group1.addOption(new Option(null, "foo", false, "Foo"));
        __CLR5_1_11oc1ocmxfs943w.R.inc(2286);group1.addOption(new Option(null, "bar", false, "Bar"));

        __CLR5_1_11oc1ocmxfs943w.R.inc(2287);if ((((!"[--bar Bar, --foo Foo]".equals(group1.toString()))&&(__CLR5_1_11oc1ocmxfs943w.R.iget(2288)!=0|true))||(__CLR5_1_11oc1ocmxfs943w.R.iget(2289)==0&false))) {{
            __CLR5_1_11oc1ocmxfs943w.R.inc(2290);assertEquals("[--foo Foo, --bar Bar]", group1.toString());
        }

        }__CLR5_1_11oc1ocmxfs943w.R.inc(2291);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11oc1ocmxfs943w.R.inc(2292);group2.addOption(new Option("f", "foo", false, "Foo"));
        __CLR5_1_11oc1ocmxfs943w.R.inc(2293);group2.addOption(new Option("b", "bar", false, "Bar"));

        __CLR5_1_11oc1ocmxfs943w.R.inc(2294);if ((((!"[-b Bar, -f Foo]".equals(group2.toString()))&&(__CLR5_1_11oc1ocmxfs943w.R.iget(2295)!=0|true))||(__CLR5_1_11oc1ocmxfs943w.R.iget(2296)==0&false))) {{
            __CLR5_1_11oc1ocmxfs943w.R.inc(2297);assertEquals("[-f Foo, -b Bar]", group2.toString());
        }
    }}finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}

    @Test
    public void testGetNames()
    {__CLR5_1_11oc1ocmxfs943w.R.globalSliceStart(getClass().getName(),2298);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1s5d1it1ru();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11oc1ocmxfs943w.R.rethrow($CLV_t2$);}finally{__CLR5_1_11oc1ocmxfs943w.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testGetNames",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2298,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1s5d1it1ru(){try{__CLR5_1_11oc1ocmxfs943w.R.inc(2298);
        __CLR5_1_11oc1ocmxfs943w.R.inc(2299);OptionGroup group = new OptionGroup();
        __CLR5_1_11oc1ocmxfs943w.R.inc(2300);group.addOption(OptionBuilder.create('a'));
        __CLR5_1_11oc1ocmxfs943w.R.inc(2301);group.addOption(OptionBuilder.create('b'));

        __CLR5_1_11oc1ocmxfs943w.R.inc(2302);assertNotNull("null names", group.getNames());
        __CLR5_1_11oc1ocmxfs943w.R.inc(2303);assertEquals(2, group.getNames().size());
        __CLR5_1_11oc1ocmxfs943w.R.inc(2304);assertTrue(group.getNames().contains("a"));
        __CLR5_1_11oc1ocmxfs943w.R.inc(2305);assertTrue(group.getNames().contains("b"));
    }finally{__CLR5_1_11oc1ocmxfs943w.R.flushNeeded();}}
}
