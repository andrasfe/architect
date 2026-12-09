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
{static class __CLR5_1_11lq1lqmxfqco2f{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,2149,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testCompleteOption( ) {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2078);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1le1bif1lq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testCompleteOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2078,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1le1bif1lq( ){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2078);
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2079);Option simple = OptionBuilder.withLongOpt( "simple option")
                                     .hasArg( )
                                     .isRequired( )
                                     .hasArgs( )
                                     .withType( Float.class )
                                     .withDescription( "this is a simple option" )
                                     .create( 's' );

        __CLR5_1_11lq1lqmxfqco2f.R.inc(2080);assertEquals( "s", simple.getOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2081);assertEquals( "simple option", simple.getLongOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2082);assertEquals( "this is a simple option", simple.getDescription() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2083);assertEquals( simple.getType(), Float.class );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2084);assertTrue( simple.hasArg() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2085);assertTrue( simple.isRequired() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2086);assertTrue( simple.hasArgs() );
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testTwoCompleteOptions( ) {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2087);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11zq7ce1lz();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testTwoCompleteOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2087,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11zq7ce1lz( ){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2087);
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2088);Option simple = OptionBuilder.withLongOpt( "simple option")
                                     .hasArg( )
                                     .isRequired( )
                                     .hasArgs( )
                                     .withType( Float.class )
                                     .withDescription( "this is a simple option" )
                                     .create( 's' );

        __CLR5_1_11lq1lqmxfqco2f.R.inc(2089);assertEquals( "s", simple.getOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2090);assertEquals( "simple option", simple.getLongOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2091);assertEquals( "this is a simple option", simple.getDescription() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2092);assertEquals( simple.getType(), Float.class );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2093);assertTrue( simple.hasArg() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2094);assertTrue( simple.isRequired() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2095);assertTrue( simple.hasArgs() );

        __CLR5_1_11lq1lqmxfqco2f.R.inc(2096);simple = OptionBuilder.withLongOpt( "dimple option")
                              .hasArg( )
                              .withDescription( "this is a dimple option" )
                              .create( 'd' );

        __CLR5_1_11lq1lqmxfqco2f.R.inc(2097);assertEquals( "d", simple.getOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2098);assertEquals( "dimple option", simple.getLongOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2099);assertEquals( "this is a dimple option", simple.getDescription() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2100);assertEquals( String.class, simple.getType() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2101);assertTrue( simple.hasArg() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2102);assertTrue( !simple.isRequired() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2103);assertTrue( !simple.hasArgs() );
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testBaseOptionCharOpt() {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2104);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qwo89g1mg();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBaseOptionCharOpt",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2104,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qwo89g1mg(){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2104);
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2105);Option base = OptionBuilder.withDescription( "option description")
                                   .create( 'o' );

        __CLR5_1_11lq1lqmxfqco2f.R.inc(2106);assertEquals( "o", base.getOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2107);assertEquals( "option description", base.getDescription() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2108);assertTrue( !base.hasArg() );
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testBaseOptionStringOpt() {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2109);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wbd5v51ml();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBaseOptionStringOpt",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2109,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wbd5v51ml(){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2109);
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2110);Option base = OptionBuilder.withDescription( "option description")
                                   .create( "o" );

        __CLR5_1_11lq1lqmxfqco2f.R.inc(2111);assertEquals( "o", base.getOpt() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2112);assertEquals( "option description", base.getDescription() );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2113);assertTrue( !base.hasArg() );
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testSpecialOptChars() throws Exception
    {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2114);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1z4tmuw1mq();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testSpecialOptChars",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2114,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1z4tmuw1mq() throws Exception{try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2114);
        // '?'
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2115);Option opt1 = OptionBuilder.withDescription("help options").create('?');
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2116);assertEquals("?", opt1.getOpt());

        // '@'
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2117);Option opt2 = OptionBuilder.withDescription("read from stdin").create('@');
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2118);assertEquals("@", opt2.getOpt());
        
        // ' '
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2119);try {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2120);OptionBuilder.create(' ');
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2121);fail( "IllegalArgumentException not caught" );
        } catch (IllegalArgumentException e) {
            // success
        }
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testOptionArgNumbers()
    {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2122);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yicvsy1my();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testOptionArgNumbers",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2122,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yicvsy1my(){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2122);
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2123);Option opt = OptionBuilder.withDescription( "option description" )
                                  .hasArgs( 2 )
                                  .create( 'o' );
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2124);assertEquals( 2, opt.getArgs() );
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testIllegalOptions() {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2125);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_170z79b1n1();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testIllegalOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2125,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_170z79b1n1(){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2125);
        // bad single character option
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2126);try {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2127);OptionBuilder.withDescription( "option description" ).create( '"' );
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2128);fail( "IllegalArgumentException not caught" );
        }
        catch( IllegalArgumentException exp ) {
            // success
        }

        // bad character in option string
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2129);try {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2130);OptionBuilder.create( "opt`" );
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2131);fail( "IllegalArgumentException not caught" );
        }
        catch( IllegalArgumentException exp ) {
            // success
        }

        // valid option 
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2132);try {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2133);OptionBuilder.create( "opt" );
            // success
        }
        catch( IllegalArgumentException exp ) {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2134);fail( "IllegalArgumentException caught" );
        }
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testCreateIncompleteOption() {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2135);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1ocx8fc1nb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testCreateIncompleteOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2135,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1ocx8fc1nb(){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2135);
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2136);try
        {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2137);OptionBuilder.hasArg().create();
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2138);fail("Incomplete option should be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
            
            // implicitly reset the builder
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2139);OptionBuilder.create( "opt" );
        }
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}

    @Test
    public void testBuilderIsResettedAlways() {__CLR5_1_11lq1lqmxfqco2f.R.globalSliceStart(getClass().getName(),2140);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1suwaqb1ng();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11lq1lqmxfqco2f.R.rethrow($CLV_t2$);}finally{__CLR5_1_11lq1lqmxfqco2f.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.OptionBuilderTest.testBuilderIsResettedAlways",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),2140,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1suwaqb1ng(){try{__CLR5_1_11lq1lqmxfqco2f.R.inc(2140);
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2141);try
        {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2142);OptionBuilder.withDescription("JUnit").create('"');
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2143);fail("IllegalArgumentException expected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2144);assertNull("we inherited a description", OptionBuilder.create('x').getDescription());

        __CLR5_1_11lq1lqmxfqco2f.R.inc(2145);try
        {
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2146);OptionBuilder.withDescription("JUnit").create();
            __CLR5_1_11lq1lqmxfqco2f.R.inc(2147);fail("IllegalArgumentException expected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        __CLR5_1_11lq1lqmxfqco2f.R.inc(2148);assertNull("we inherited a description", OptionBuilder.create('x').getDescription());
    }finally{__CLR5_1_11lq1lqmxfqco2f.R.flushNeeded();}}
}
