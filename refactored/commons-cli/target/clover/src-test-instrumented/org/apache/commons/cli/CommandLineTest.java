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

import java.util.Properties;

import org.junit.Test;

@SuppressWarnings("deprecation") // tests some deprecated classes
public class CommandLineTest
{static class __CLR5_1_11bs1bsmxfqco16{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,1759,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testGetOptionProperties() throws Exception
    {__CLR5_1_11bs1bsmxfqco16.R.globalSliceStart(getClass().getName(),1720);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_15g05yl1bs();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11bs1bsmxfqco16.R.rethrow($CLV_t2$);}finally{__CLR5_1_11bs1bsmxfqco16.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.CommandLineTest.testGetOptionProperties",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1720,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_15g05yl1bs() throws Exception{try{__CLR5_1_11bs1bsmxfqco16.R.inc(1720);
        __CLR5_1_11bs1bsmxfqco16.R.inc(1721);String[] args = new String[] { "-Dparam1=value1", "-Dparam2=value2", "-Dparam3", "-Dparam4=value4", "-D", "--property", "foo=bar" };

        __CLR5_1_11bs1bsmxfqco16.R.inc(1722);Options options = new Options();
        __CLR5_1_11bs1bsmxfqco16.R.inc(1723);options.addOption(OptionBuilder.withValueSeparator().hasOptionalArgs(2).create('D'));
        __CLR5_1_11bs1bsmxfqco16.R.inc(1724);options.addOption(OptionBuilder.withValueSeparator().hasArgs(2).withLongOpt("property").create());

        __CLR5_1_11bs1bsmxfqco16.R.inc(1725);Parser parser = new GnuParser();
        __CLR5_1_11bs1bsmxfqco16.R.inc(1726);CommandLine cl = parser.parse(options, args);

        __CLR5_1_11bs1bsmxfqco16.R.inc(1727);Properties props = cl.getOptionProperties("D");
        __CLR5_1_11bs1bsmxfqco16.R.inc(1728);assertNotNull("null properties", props);
        __CLR5_1_11bs1bsmxfqco16.R.inc(1729);assertEquals("number of properties in " + props, 4, props.size());
        __CLR5_1_11bs1bsmxfqco16.R.inc(1730);assertEquals("property 1", "value1", props.getProperty("param1"));
        __CLR5_1_11bs1bsmxfqco16.R.inc(1731);assertEquals("property 2", "value2", props.getProperty("param2"));
        __CLR5_1_11bs1bsmxfqco16.R.inc(1732);assertEquals("property 3", "true", props.getProperty("param3"));
        __CLR5_1_11bs1bsmxfqco16.R.inc(1733);assertEquals("property 4", "value4", props.getProperty("param4"));

        __CLR5_1_11bs1bsmxfqco16.R.inc(1734);assertEquals("property with long format", "bar", cl.getOptionProperties("property").getProperty("foo"));
    }finally{__CLR5_1_11bs1bsmxfqco16.R.flushNeeded();}}

    @Test
    public void testGetOptions()
    {__CLR5_1_11bs1bsmxfqco16.R.globalSliceStart(getClass().getName(),1735);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1t5lg7z1c7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11bs1bsmxfqco16.R.rethrow($CLV_t2$);}finally{__CLR5_1_11bs1bsmxfqco16.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.CommandLineTest.testGetOptions",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1735,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1t5lg7z1c7(){try{__CLR5_1_11bs1bsmxfqco16.R.inc(1735);
        __CLR5_1_11bs1bsmxfqco16.R.inc(1736);CommandLine cmd = new CommandLine();
        __CLR5_1_11bs1bsmxfqco16.R.inc(1737);assertNotNull(cmd.getOptions());
        __CLR5_1_11bs1bsmxfqco16.R.inc(1738);assertEquals(0, cmd.getOptions().length);
        
        __CLR5_1_11bs1bsmxfqco16.R.inc(1739);cmd.addOption(new Option("a", null));
        __CLR5_1_11bs1bsmxfqco16.R.inc(1740);cmd.addOption(new Option("b", null));
        __CLR5_1_11bs1bsmxfqco16.R.inc(1741);cmd.addOption(new Option("c", null));
        
        __CLR5_1_11bs1bsmxfqco16.R.inc(1742);assertEquals(3, cmd.getOptions().length);
    }finally{__CLR5_1_11bs1bsmxfqco16.R.flushNeeded();}}

    @Test
    public void testGetParsedOptionValue() throws Exception {__CLR5_1_11bs1bsmxfqco16.R.globalSliceStart(getClass().getName(),1743);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_19kc68e1cf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11bs1bsmxfqco16.R.rethrow($CLV_t2$);}finally{__CLR5_1_11bs1bsmxfqco16.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.CommandLineTest.testGetParsedOptionValue",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1743,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_19kc68e1cf() throws Exception{try{__CLR5_1_11bs1bsmxfqco16.R.inc(1743);
        __CLR5_1_11bs1bsmxfqco16.R.inc(1744);Options options = new Options();
        __CLR5_1_11bs1bsmxfqco16.R.inc(1745);options.addOption(OptionBuilder.hasArg().withType(Number.class).create("i"));
        __CLR5_1_11bs1bsmxfqco16.R.inc(1746);options.addOption(OptionBuilder.hasArg().create("f"));
        
        __CLR5_1_11bs1bsmxfqco16.R.inc(1747);CommandLineParser parser = new DefaultParser();
        __CLR5_1_11bs1bsmxfqco16.R.inc(1748);CommandLine cmd = parser.parse(options, new String[] { "-i", "123", "-f", "foo" });
        
        __CLR5_1_11bs1bsmxfqco16.R.inc(1749);assertEquals(123, ((Number) cmd.getParsedOptionValue("i")).intValue());
        __CLR5_1_11bs1bsmxfqco16.R.inc(1750);assertEquals("foo", cmd.getParsedOptionValue("f"));
    }finally{__CLR5_1_11bs1bsmxfqco16.R.flushNeeded();}}

    @Test
    public void testBuilder()
        throws Exception
    {__CLR5_1_11bs1bsmxfqco16.R.globalSliceStart(getClass().getName(),1751);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1fjdh3k1cn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_11bs1bsmxfqco16.R.rethrow($CLV_t2$);}finally{__CLR5_1_11bs1bsmxfqco16.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.CommandLineTest.testBuilder",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1751,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1fjdh3k1cn() throws Exception{try{__CLR5_1_11bs1bsmxfqco16.R.inc(1751);
        __CLR5_1_11bs1bsmxfqco16.R.inc(1752);CommandLine.Builder builder = new CommandLine.Builder();
        __CLR5_1_11bs1bsmxfqco16.R.inc(1753);builder.addArg( "foo" ).addArg( "bar" );
        __CLR5_1_11bs1bsmxfqco16.R.inc(1754);builder.addOption( Option.builder( "T" ).build() );
        __CLR5_1_11bs1bsmxfqco16.R.inc(1755);CommandLine cmd = builder.build();

        __CLR5_1_11bs1bsmxfqco16.R.inc(1756);assertEquals( "foo", cmd.getArgs()[0] );
        __CLR5_1_11bs1bsmxfqco16.R.inc(1757);assertEquals( "bar", cmd.getArgList().get( 1 ) );
        __CLR5_1_11bs1bsmxfqco16.R.inc(1758);assertEquals( "T", cmd.getOptions()[0].getOpt() );
    }finally{__CLR5_1_11bs1bsmxfqco16.R.flushNeeded();}}
}
