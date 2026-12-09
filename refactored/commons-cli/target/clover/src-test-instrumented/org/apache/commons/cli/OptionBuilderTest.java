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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

@SuppressWarnings("deprecation") // OptionBuilder is marked deprecated
public class OptionBuilderTest
{static class __CLR5_1_11md1mdmxfs943h{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,2172,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testCompleteOption( ) {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2101);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1le1bif1md();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testCompleteOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2101,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1le1bif1md( ){try{__CLR5_1_11md1mdmxfs943h.R.inc(2101);
        __CLR5_1_11md1mdmxfs943h.R.inc(2102);Option simple = OptionBuilder.withLongOpt( "simple option")
                                     .hasArg( )
                                     .isRequired( )
                                     .hasArgs( )
                                     .withType( Float.class )
                                     .withDescription( "this is a simple option" )
                                     .create( 's' );

        __CLR5_1_11md1mdmxfs943h.R.inc(2103);assertEquals( "s", simple.getOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2104);assertEquals( "simple option", simple.getLongOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2105);assertEquals( "this is a simple option", simple.getDescription() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2106);assertEquals( simple.getType(), Float.class );
        __CLR5_1_11md1mdmxfs943h.R.inc(2107);assertTrue( simple.hasArg() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2108);assertTrue( simple.isRequired() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2109);assertTrue( simple.hasArgs() );
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testTwoCompleteOptions( ) {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2110);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11zq7ce1mm();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testTwoCompleteOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2110,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11zq7ce1mm( ){try{__CLR5_1_11md1mdmxfs943h.R.inc(2110);
        __CLR5_1_11md1mdmxfs943h.R.inc(2111);Option simple = OptionBuilder.withLongOpt( "simple option")
                                     .hasArg( )
                                     .isRequired( )
                                     .hasArgs( )
                                     .withType( Float.class )
                                     .withDescription( "this is a simple option" )
                                     .create( 's' );

        __CLR5_1_11md1mdmxfs943h.R.inc(2112);assertEquals( "s", simple.getOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2113);assertEquals( "simple option", simple.getLongOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2114);assertEquals( "this is a simple option", simple.getDescription() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2115);assertEquals( simple.getType(), Float.class );
        __CLR5_1_11md1mdmxfs943h.R.inc(2116);assertTrue( simple.hasArg() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2117);assertTrue( simple.isRequired() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2118);assertTrue( simple.hasArgs() );

        __CLR5_1_11md1mdmxfs943h.R.inc(2119);simple = OptionBuilder.withLongOpt( "dimple option")
                              .hasArg( )
                              .withDescription( "this is a dimple option" )
                              .create( 'd' );

        __CLR5_1_11md1mdmxfs943h.R.inc(2120);assertEquals( "d", simple.getOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2121);assertEquals( "dimple option", simple.getLongOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2122);assertEquals( "this is a dimple option", simple.getDescription() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2123);assertEquals( String.class, simple.getType() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2124);assertTrue( simple.hasArg() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2125);assertTrue( !simple.isRequired() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2126);assertTrue( !simple.hasArgs() );
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testBaseOptionCharOpt() {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2127);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qwo89g1n3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBaseOptionCharOpt",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2127,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qwo89g1n3(){try{__CLR5_1_11md1mdmxfs943h.R.inc(2127);
        __CLR5_1_11md1mdmxfs943h.R.inc(2128);Option base = OptionBuilder.withDescription( "option description")
                                   .create( 'o' );

        __CLR5_1_11md1mdmxfs943h.R.inc(2129);assertEquals( "o", base.getOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2130);assertEquals( "option description", base.getDescription() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2131);assertTrue( !base.hasArg() );
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testBaseOptionStringOpt() {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2132);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wbd5v51n8();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBaseOptionStringOpt",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2132,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wbd5v51n8(){try{__CLR5_1_11md1mdmxfs943h.R.inc(2132);
        __CLR5_1_11md1mdmxfs943h.R.inc(2133);Option base = OptionBuilder.withDescription( "option description")
                                   .create( "o" );

        __CLR5_1_11md1mdmxfs943h.R.inc(2134);assertEquals( "o", base.getOpt() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2135);assertEquals( "option description", base.getDescription() );
        __CLR5_1_11md1mdmxfs943h.R.inc(2136);assertTrue( !base.hasArg() );
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testSpecialOptChars() throws Exception
    {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2137);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1z4tmuw1nd();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testSpecialOptChars",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2137,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1z4tmuw1nd() throws Exception{try{__CLR5_1_11md1mdmxfs943h.R.inc(2137);
        // '?'
        __CLR5_1_11md1mdmxfs943h.R.inc(2138);Option opt1 = OptionBuilder.withDescription("help options").create('?');
        __CLR5_1_11md1mdmxfs943h.R.inc(2139);assertEquals("?", opt1.getOpt());

        // '@'
        __CLR5_1_11md1mdmxfs943h.R.inc(2140);Option opt2 = OptionBuilder.withDescription("read from stdin").create('@');
        __CLR5_1_11md1mdmxfs943h.R.inc(2141);assertEquals("@", opt2.getOpt());
        
        // ' '
        __CLR5_1_11md1mdmxfs943h.R.inc(2142);try {
            __CLR5_1_11md1mdmxfs943h.R.inc(2143);OptionBuilder.create(' ');
            __CLR5_1_11md1mdmxfs943h.R.inc(2144);fail( "IllegalArgumentException not caught" );
        } catch (IllegalArgumentException e) {
            // success
        }
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testOptionArgNumbers()
    {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2145);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yicvsy1nl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testOptionArgNumbers",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2145,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yicvsy1nl(){try{__CLR5_1_11md1mdmxfs943h.R.inc(2145);
        __CLR5_1_11md1mdmxfs943h.R.inc(2146);Option opt = OptionBuilder.withDescription( "option description" )
                                  .hasArgs( 2 )
                                  .create( 'o' );
        __CLR5_1_11md1mdmxfs943h.R.inc(2147);assertEquals( 2, opt.getArgs() );
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testIllegalOptions() {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2148);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_170z79b1no();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testIllegalOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2148,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_170z79b1no(){try{__CLR5_1_11md1mdmxfs943h.R.inc(2148);
        // bad single character option
        __CLR5_1_11md1mdmxfs943h.R.inc(2149);try {
            __CLR5_1_11md1mdmxfs943h.R.inc(2150);OptionBuilder.withDescription( "option description" ).create( '"' );
            __CLR5_1_11md1mdmxfs943h.R.inc(2151);fail( "IllegalArgumentException not caught" );
        }
        catch( IllegalArgumentException exp ) {
            // success
        }

        // bad character in option string
        __CLR5_1_11md1mdmxfs943h.R.inc(2152);try {
            __CLR5_1_11md1mdmxfs943h.R.inc(2153);OptionBuilder.create( "opt`" );
            __CLR5_1_11md1mdmxfs943h.R.inc(2154);fail( "IllegalArgumentException not caught" );
        }
        catch( IllegalArgumentException exp ) {
            // success
        }

        // valid option 
        __CLR5_1_11md1mdmxfs943h.R.inc(2155);try {
            __CLR5_1_11md1mdmxfs943h.R.inc(2156);OptionBuilder.create( "opt" );
            // success
        }
        catch( IllegalArgumentException exp ) {
            __CLR5_1_11md1mdmxfs943h.R.inc(2157);fail( "IllegalArgumentException caught" );
        }
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testCreateIncompleteOption() {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2158);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ocx8fc1ny();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testCreateIncompleteOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2158,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ocx8fc1ny(){try{__CLR5_1_11md1mdmxfs943h.R.inc(2158);
        __CLR5_1_11md1mdmxfs943h.R.inc(2159);try
        {
            __CLR5_1_11md1mdmxfs943h.R.inc(2160);OptionBuilder.hasArg().create();
            __CLR5_1_11md1mdmxfs943h.R.inc(2161);fail("Incomplete option should be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
            
            // implicitly reset the builder
            __CLR5_1_11md1mdmxfs943h.R.inc(2162);OptionBuilder.create( "opt" );
        }
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}

    @Test
    public void testBuilderIsResettedAlways() {__CLR5_1_11md1mdmxfs943h.R.globalSliceStart(getClass().getName(),2163);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1suwaqb1o3();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11md1mdmxfs943h.R.rethrow($CLV_t2$);}finally{__CLR5_1_11md1mdmxfs943h.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBuilderIsResettedAlways",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2163,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1suwaqb1o3(){try{__CLR5_1_11md1mdmxfs943h.R.inc(2163);
        __CLR5_1_11md1mdmxfs943h.R.inc(2164);try
        {
            __CLR5_1_11md1mdmxfs943h.R.inc(2165);OptionBuilder.withDescription("JUnit").create('"');
            __CLR5_1_11md1mdmxfs943h.R.inc(2166);fail("IllegalArgumentException expected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        __CLR5_1_11md1mdmxfs943h.R.inc(2167);assertNull("we inherited a description", OptionBuilder.create('x').getDescription());

        __CLR5_1_11md1mdmxfs943h.R.inc(2168);try
        {
            __CLR5_1_11md1mdmxfs943h.R.inc(2169);OptionBuilder.withDescription("JUnit").create();
            __CLR5_1_11md1mdmxfs943h.R.inc(2170);fail("IllegalArgumentException expected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        __CLR5_1_11md1mdmxfs943h.R.inc(2171);assertNull("we inherited a description", OptionBuilder.create('x').getDescription());
    }finally{__CLR5_1_11md1mdmxfs943h.R.flushNeeded();}}
}
