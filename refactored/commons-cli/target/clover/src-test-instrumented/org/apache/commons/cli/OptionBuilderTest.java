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
{static class __CLR5_1_11m71m7mxfoy2o7{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,2166,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testCompleteOption( ) {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2095);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1le1bif1m7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testCompleteOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2095,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1le1bif1m7( ){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2095);
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2096);Option simple = OptionBuilder.withLongOpt( "simple option")
                                     .hasArg( )
                                     .isRequired( )
                                     .hasArgs( )
                                     .withType( Float.class )
                                     .withDescription( "this is a simple option" )
                                     .create( 's' );

        __CLR5_1_11m71m7mxfoy2o7.R.inc(2097);assertEquals( "s", simple.getOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2098);assertEquals( "simple option", simple.getLongOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2099);assertEquals( "this is a simple option", simple.getDescription() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2100);assertEquals( simple.getType(), Float.class );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2101);assertTrue( simple.hasArg() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2102);assertTrue( simple.isRequired() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2103);assertTrue( simple.hasArgs() );
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testTwoCompleteOptions( ) {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2104);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11zq7ce1mg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testTwoCompleteOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2104,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11zq7ce1mg( ){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2104);
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2105);Option simple = OptionBuilder.withLongOpt( "simple option")
                                     .hasArg( )
                                     .isRequired( )
                                     .hasArgs( )
                                     .withType( Float.class )
                                     .withDescription( "this is a simple option" )
                                     .create( 's' );

        __CLR5_1_11m71m7mxfoy2o7.R.inc(2106);assertEquals( "s", simple.getOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2107);assertEquals( "simple option", simple.getLongOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2108);assertEquals( "this is a simple option", simple.getDescription() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2109);assertEquals( simple.getType(), Float.class );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2110);assertTrue( simple.hasArg() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2111);assertTrue( simple.isRequired() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2112);assertTrue( simple.hasArgs() );

        __CLR5_1_11m71m7mxfoy2o7.R.inc(2113);simple = OptionBuilder.withLongOpt( "dimple option")
                              .hasArg( )
                              .withDescription( "this is a dimple option" )
                              .create( 'd' );

        __CLR5_1_11m71m7mxfoy2o7.R.inc(2114);assertEquals( "d", simple.getOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2115);assertEquals( "dimple option", simple.getLongOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2116);assertEquals( "this is a dimple option", simple.getDescription() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2117);assertEquals( String.class, simple.getType() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2118);assertTrue( simple.hasArg() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2119);assertTrue( !simple.isRequired() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2120);assertTrue( !simple.hasArgs() );
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testBaseOptionCharOpt() {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2121);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qwo89g1mx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBaseOptionCharOpt",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2121,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qwo89g1mx(){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2121);
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2122);Option base = OptionBuilder.withDescription( "option description")
                                   .create( 'o' );

        __CLR5_1_11m71m7mxfoy2o7.R.inc(2123);assertEquals( "o", base.getOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2124);assertEquals( "option description", base.getDescription() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2125);assertTrue( !base.hasArg() );
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testBaseOptionStringOpt() {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2126);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wbd5v51n2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBaseOptionStringOpt",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2126,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wbd5v51n2(){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2126);
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2127);Option base = OptionBuilder.withDescription( "option description")
                                   .create( "o" );

        __CLR5_1_11m71m7mxfoy2o7.R.inc(2128);assertEquals( "o", base.getOpt() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2129);assertEquals( "option description", base.getDescription() );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2130);assertTrue( !base.hasArg() );
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testSpecialOptChars() throws Exception
    {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2131);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1z4tmuw1n7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testSpecialOptChars",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2131,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1z4tmuw1n7() throws Exception{try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2131);
        // '?'
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2132);Option opt1 = OptionBuilder.withDescription("help options").create('?');
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2133);assertEquals("?", opt1.getOpt());

        // '@'
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2134);Option opt2 = OptionBuilder.withDescription("read from stdin").create('@');
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2135);assertEquals("@", opt2.getOpt());
        
        // ' '
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2136);try {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2137);OptionBuilder.create(' ');
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2138);fail( "IllegalArgumentException not caught" );
        } catch (IllegalArgumentException e) {
            // success
        }
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testOptionArgNumbers()
    {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2139);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yicvsy1nf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testOptionArgNumbers",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2139,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yicvsy1nf(){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2139);
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2140);Option opt = OptionBuilder.withDescription( "option description" )
                                  .hasArgs( 2 )
                                  .create( 'o' );
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2141);assertEquals( 2, opt.getArgs() );
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testIllegalOptions() {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2142);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_170z79b1ni();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testIllegalOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2142,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_170z79b1ni(){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2142);
        // bad single character option
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2143);try {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2144);OptionBuilder.withDescription( "option description" ).create( '"' );
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2145);fail( "IllegalArgumentException not caught" );
        }
        catch( IllegalArgumentException exp ) {
            // success
        }

        // bad character in option string
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2146);try {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2147);OptionBuilder.create( "opt`" );
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2148);fail( "IllegalArgumentException not caught" );
        }
        catch( IllegalArgumentException exp ) {
            // success
        }

        // valid option 
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2149);try {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2150);OptionBuilder.create( "opt" );
            // success
        }
        catch( IllegalArgumentException exp ) {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2151);fail( "IllegalArgumentException caught" );
        }
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testCreateIncompleteOption() {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2152);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ocx8fc1ns();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testCreateIncompleteOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2152,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ocx8fc1ns(){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2152);
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2153);try
        {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2154);OptionBuilder.hasArg().create();
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2155);fail("Incomplete option should be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
            
            // implicitly reset the builder
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2156);OptionBuilder.create( "opt" );
        }
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}

    @Test
    public void testBuilderIsResettedAlways() {__CLR5_1_11m71m7mxfoy2o7.R.globalSliceStart(getClass().getName(),2157);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1suwaqb1nx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11m71m7mxfoy2o7.R.rethrow($CLV_t2$);}finally{__CLR5_1_11m71m7mxfoy2o7.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBuilderIsResettedAlways",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2157,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1suwaqb1nx(){try{__CLR5_1_11m71m7mxfoy2o7.R.inc(2157);
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2158);try
        {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2159);OptionBuilder.withDescription("JUnit").create('"');
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2160);fail("IllegalArgumentException expected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2161);assertNull("we inherited a description", OptionBuilder.create('x').getDescription());

        __CLR5_1_11m71m7mxfoy2o7.R.inc(2162);try
        {
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2163);OptionBuilder.withDescription("JUnit").create();
            __CLR5_1_11m71m7mxfoy2o7.R.inc(2164);fail("IllegalArgumentException expected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        __CLR5_1_11m71m7mxfoy2o7.R.inc(2165);assertNull("we inherited a description", OptionBuilder.create('x').getDescription());
    }finally{__CLR5_1_11m71m7mxfoy2o7.R.flushNeeded();}}
}
