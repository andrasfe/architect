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
{static class __CLR5_1_11p61p6mxfoju5x{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793656088L,8589935092L,2336,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Options _options = null;
    private final Parser parser = new PosixParser();

    @Before
    public void setUp()
    {try{__CLR5_1_11p61p6mxfoju5x.R.inc(2202);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2203);Option file = new Option( "f", "file", false, "file to process" );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2204);Option dir = new Option( "d", "directory", false, "directory to process" );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2205);OptionGroup group = new OptionGroup();
        __CLR5_1_11p61p6mxfoju5x.R.inc(2206);group.addOption( file );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2207);group.addOption( dir );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2208);_options = new Options().addOptionGroup( group );

        __CLR5_1_11p61p6mxfoju5x.R.inc(2209);Option section = new Option( "s", "section", false, "section to process" );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2210);Option chapter = new Option( "c", "chapter", false, "chapter to process" );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2211);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11p61p6mxfoju5x.R.inc(2212);group2.addOption( section );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2213);group2.addOption( chapter );

        __CLR5_1_11p61p6mxfoju5x.R.inc(2214);_options.addOptionGroup( group2 );

        __CLR5_1_11p61p6mxfoju5x.R.inc(2215);Option importOpt = new Option( null, "import", false, "section to process" );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2216);Option exportOpt = new Option( null, "export", false, "chapter to process" );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2217);OptionGroup group3 = new OptionGroup();
        __CLR5_1_11p61p6mxfoju5x.R.inc(2218);group3.addOption( importOpt );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2219);group3.addOption( exportOpt );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2220);_options.addOptionGroup( group3 );

        __CLR5_1_11p61p6mxfoju5x.R.inc(2221);_options.addOption( "r", "revision", false, "revision number" );
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testSingleOptionFromGroup() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2222);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vtsvgz1pq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testSingleOptionFromGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2222,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vtsvgz1pq() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2222);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2223);String[] args = new String[] { "-f" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2224);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11p61p6mxfoju5x.R.inc(2225);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2226);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2227);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2228);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2229);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2230);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testSingleOption() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2231);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kzm1vu1pz();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testSingleOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2231,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kzm1vu1pz() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2231);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2232);String[] args = new String[] { "-r" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2233);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11p61p6mxfoju5x.R.inc(2234);assertTrue( "Confirm -r is set", cl.hasOption("r") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2235);assertTrue( "Confirm -f is NOT set", !cl.hasOption("f") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2236);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2237);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2238);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2239);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testTwoValidOptions() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2240);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1clxkjn1q8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoValidOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2240,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1clxkjn1q8() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2240);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2241);String[] args = new String[] { "-r", "-f" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2242);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11p61p6mxfoju5x.R.inc(2243);assertTrue( "Confirm -r is set", cl.hasOption("r") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2244);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2245);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2246);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2247);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2248);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testSingleLongOption() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2249);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_146cezy1qh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testSingleLongOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2249,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_146cezy1qh() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2249);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2250);String[] args = new String[] { "--file" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2251);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11p61p6mxfoju5x.R.inc(2252);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2253);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2254);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2255);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2256);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2257);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testTwoValidLongOptions() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2258);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vtw4vb1qq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoValidLongOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2258,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vtw4vb1qq() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2258);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2259);String[] args = new String[] { "--revision", "--file" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2260);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11p61p6mxfoju5x.R.inc(2261);assertTrue( "Confirm -r is set", cl.hasOption("r") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2262);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2263);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2264);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2265);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2266);assertTrue( "Confirm no extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testNoOptionsExtraArgs() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2267);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_13uskdl1qz();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testNoOptionsExtraArgs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2267,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_13uskdl1qz() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2267);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2268);String[] args = new String[] { "arg1", "arg2" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2269);CommandLine cl = parser.parse( _options, args);

        __CLR5_1_11p61p6mxfoju5x.R.inc(2270);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2271);assertTrue( "Confirm -f is NOT set", !cl.hasOption("f") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2272);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2273);assertTrue( "Confirm -s is NOT set", !cl.hasOption("s") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2274);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2275);assertTrue( "Confirm TWO extra args", cl.getArgList().size() == 2);
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testTwoOptionsFromGroup() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2276);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1n65unc1r8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoOptionsFromGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2276,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1n65unc1r8() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2276);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2277);String[] args = new String[] { "-f", "-d" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2278);try
        {
            __CLR5_1_11p61p6mxfoju5x.R.inc(2279);parser.parse( _options, args);
            __CLR5_1_11p61p6mxfoju5x.R.inc(2280);fail( "two arguments from group not allowed" );
        }
        catch (AlreadySelectedException e)
        {
            __CLR5_1_11p61p6mxfoju5x.R.inc(2281);assertNotNull("null option group", e.getOptionGroup());
            __CLR5_1_11p61p6mxfoju5x.R.inc(2282);assertEquals("selected option", "f", e.getOptionGroup().getSelected());
            __CLR5_1_11p61p6mxfoju5x.R.inc(2283);assertEquals("option", "d", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testTwoLongOptionsFromGroup() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2284);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pvi6vg1rg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoLongOptionsFromGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2284,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pvi6vg1rg() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2284);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2285);String[] args = new String[] { "--file", "--directory" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2286);try
        {
            __CLR5_1_11p61p6mxfoju5x.R.inc(2287);parser.parse(_options, args);
            __CLR5_1_11p61p6mxfoju5x.R.inc(2288);fail( "two arguments from group not allowed" );
        }
        catch (AlreadySelectedException e)
        {
            __CLR5_1_11p61p6mxfoju5x.R.inc(2289);assertNotNull("null option group", e.getOptionGroup());
            __CLR5_1_11p61p6mxfoju5x.R.inc(2290);assertEquals("selected option", "f", e.getOptionGroup().getSelected());
            __CLR5_1_11p61p6mxfoju5x.R.inc(2291);assertEquals("option", "d", e.getOption().getOpt());
        }
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testTwoOptionsFromDifferentGroup() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2292);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pzdjqd1ro();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoOptionsFromDifferentGroup",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2292,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pzdjqd1ro() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2292);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2293);String[] args = new String[] { "-f", "-s" };

        __CLR5_1_11p61p6mxfoju5x.R.inc(2294);CommandLine cl = parser.parse( _options, args);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2295);assertTrue( "Confirm -r is NOT set", !cl.hasOption("r") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2296);assertTrue( "Confirm -f is set", cl.hasOption("f") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2297);assertTrue( "Confirm -d is NOT set", !cl.hasOption("d") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2298);assertTrue( "Confirm -s is set", cl.hasOption("s") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2299);assertTrue( "Confirm -c is NOT set", !cl.hasOption("c") );
        __CLR5_1_11p61p6mxfoju5x.R.inc(2300);assertTrue( "Confirm NO extra args", cl.getArgList().size() == 0);
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testTwoOptionsFromGroupWithProperties() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2301);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15fddan1rx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testTwoOptionsFromGroupWithProperties",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2301,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15fddan1rx() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2301);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2302);String[] args = new String[] { "-f" };
        
        __CLR5_1_11p61p6mxfoju5x.R.inc(2303);Properties properties = new Properties();
        __CLR5_1_11p61p6mxfoju5x.R.inc(2304);properties.put("d", "true");
        
        __CLR5_1_11p61p6mxfoju5x.R.inc(2305);CommandLine cl = parser.parse( _options, args, properties);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2306);assertTrue(cl.hasOption("f"));
        __CLR5_1_11p61p6mxfoju5x.R.inc(2307);assertTrue(!cl.hasOption("d"));
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testValidLongOnlyOptions() throws Exception
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2308);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_197e32r1s4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testValidLongOnlyOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2308,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_197e32r1s4() throws Exception{try{__CLR5_1_11p61p6mxfoju5x.R.inc(2308);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2309);CommandLine cl1 = parser.parse(_options, new String[]{"--export"});
        __CLR5_1_11p61p6mxfoju5x.R.inc(2310);assertTrue("Confirm --export is set", cl1.hasOption("export"));

        __CLR5_1_11p61p6mxfoju5x.R.inc(2311);CommandLine cl2 = parser.parse(_options, new String[]{"--import"});
        __CLR5_1_11p61p6mxfoju5x.R.inc(2312);assertTrue("Confirm --import is set", cl2.hasOption("import"));
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testToString()
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2313);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1hrxdid1s9();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testToString",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2313,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1hrxdid1s9(){try{__CLR5_1_11p61p6mxfoju5x.R.inc(2313);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2314);OptionGroup group1 = new OptionGroup();
        __CLR5_1_11p61p6mxfoju5x.R.inc(2315);group1.addOption(new Option(null, "foo", false, "Foo"));
        __CLR5_1_11p61p6mxfoju5x.R.inc(2316);group1.addOption(new Option(null, "bar", false, "Bar"));

        __CLR5_1_11p61p6mxfoju5x.R.inc(2317);if ((((!"[--bar Bar, --foo Foo]".equals(group1.toString()))&&(__CLR5_1_11p61p6mxfoju5x.R.iget(2318)!=0|true))||(__CLR5_1_11p61p6mxfoju5x.R.iget(2319)==0&false))) {{
            __CLR5_1_11p61p6mxfoju5x.R.inc(2320);assertEquals("[--foo Foo, --bar Bar]", group1.toString());
        }

        }__CLR5_1_11p61p6mxfoju5x.R.inc(2321);OptionGroup group2 = new OptionGroup();
        __CLR5_1_11p61p6mxfoju5x.R.inc(2322);group2.addOption(new Option("f", "foo", false, "Foo"));
        __CLR5_1_11p61p6mxfoju5x.R.inc(2323);group2.addOption(new Option("b", "bar", false, "Bar"));

        __CLR5_1_11p61p6mxfoju5x.R.inc(2324);if ((((!"[-b Bar, -f Foo]".equals(group2.toString()))&&(__CLR5_1_11p61p6mxfoju5x.R.iget(2325)!=0|true))||(__CLR5_1_11p61p6mxfoju5x.R.iget(2326)==0&false))) {{
            __CLR5_1_11p61p6mxfoju5x.R.inc(2327);assertEquals("[-f Foo, -b Bar]", group2.toString());
        }
    }}finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}

    @Test
    public void testGetNames()
    {__CLR5_1_11p61p6mxfoju5x.R.globalSliceStart(getClass().getName(),2328);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1s5d1it1so();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11p61p6mxfoju5x.R.rethrow($CLV_t2$);}finally{__CLR5_1_11p61p6mxfoju5x.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionGroupTest.testGetNames",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2328,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1s5d1it1so(){try{__CLR5_1_11p61p6mxfoju5x.R.inc(2328);
        __CLR5_1_11p61p6mxfoju5x.R.inc(2329);OptionGroup group = new OptionGroup();
        __CLR5_1_11p61p6mxfoju5x.R.inc(2330);group.addOption(OptionBuilder.create('a'));
        __CLR5_1_11p61p6mxfoju5x.R.inc(2331);group.addOption(OptionBuilder.create('b'));

        __CLR5_1_11p61p6mxfoju5x.R.inc(2332);assertNotNull("null names", group.getNames());
        __CLR5_1_11p61p6mxfoju5x.R.inc(2333);assertEquals(2, group.getNames().size());
        __CLR5_1_11p61p6mxfoju5x.R.inc(2334);assertTrue(group.getNames().contains("a"));
        __CLR5_1_11p61p6mxfoju5x.R.inc(2335);assertTrue(group.getNames().contains("b"));
    }finally{__CLR5_1_11p61p6mxfoju5x.R.flushNeeded();}}
}
