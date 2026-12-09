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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.net.URL;
import java.util.Calendar;
import java.util.Date;
import java.util.Vector;

import org.junit.Test;

/** 
 * Test case for the PatternOptionBuilder class.
 */
@SuppressWarnings("deprecation") // tests some deprecated classes
public class PatternOptionBuilderTest
{static class __CLR5_1_12br2brmxfqco57{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,3098,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testSimplePattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3015);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_121nbxp2br();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testSimplePattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3015,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_121nbxp2br() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3015);
        __CLR5_1_12br2brmxfqco57.R.inc(3016);Options options = PatternOptionBuilder.parsePattern("a:b@cde>f+n%t/m*z#");
        __CLR5_1_12br2brmxfqco57.R.inc(3017);String[] args = new String[] {"-c", "-a", "foo", "-b", "java.util.Vector", "-e", "build.xml", "-f", "java.util.Calendar", "-n", "4.5", "-t", "http://commons.apache.org", "-z", "Thu Jun 06 17:48:57 EDT 2002", "-m", "test*"};

        __CLR5_1_12br2brmxfqco57.R.inc(3018);CommandLineParser parser = new PosixParser();
        __CLR5_1_12br2brmxfqco57.R.inc(3019);CommandLine line = parser.parse(options, args);

        __CLR5_1_12br2brmxfqco57.R.inc(3020);assertEquals("flag a", "foo", line.getOptionValue("a"));
        __CLR5_1_12br2brmxfqco57.R.inc(3021);assertEquals("string flag a", "foo", line.getOptionObject("a"));
        __CLR5_1_12br2brmxfqco57.R.inc(3022);assertEquals("object flag b", new Vector<Object>(), line.getOptionObject("b"));
        __CLR5_1_12br2brmxfqco57.R.inc(3023);assertTrue("boolean true flag c", line.hasOption("c"));
        __CLR5_1_12br2brmxfqco57.R.inc(3024);assertFalse("boolean false flag d", line.hasOption("d"));
        __CLR5_1_12br2brmxfqco57.R.inc(3025);assertEquals("file flag e", new File("build.xml"), line.getOptionObject("e"));
        __CLR5_1_12br2brmxfqco57.R.inc(3026);assertEquals("class flag f", Calendar.class, line.getOptionObject("f"));
        __CLR5_1_12br2brmxfqco57.R.inc(3027);assertEquals("number flag n", new Double(4.5), line.getOptionObject("n"));
        __CLR5_1_12br2brmxfqco57.R.inc(3028);assertEquals("url flag t", new URL("http://commons.apache.org"), line.getOptionObject("t"));

        // tests the char methods of CommandLine that delegate to the String methods
        __CLR5_1_12br2brmxfqco57.R.inc(3029);assertEquals("flag a", "foo", line.getOptionValue('a'));
        __CLR5_1_12br2brmxfqco57.R.inc(3030);assertEquals("string flag a", "foo", line.getOptionObject('a'));
        __CLR5_1_12br2brmxfqco57.R.inc(3031);assertEquals("object flag b", new Vector<Object>(), line.getOptionObject('b'));
        __CLR5_1_12br2brmxfqco57.R.inc(3032);assertTrue("boolean true flag c", line.hasOption('c'));
        __CLR5_1_12br2brmxfqco57.R.inc(3033);assertFalse("boolean false flag d", line.hasOption('d'));
        __CLR5_1_12br2brmxfqco57.R.inc(3034);assertEquals("file flag e", new File("build.xml"), line.getOptionObject('e'));
        __CLR5_1_12br2brmxfqco57.R.inc(3035);assertEquals("class flag f", Calendar.class, line.getOptionObject('f'));
        __CLR5_1_12br2brmxfqco57.R.inc(3036);assertEquals("number flag n", new Double(4.5), line.getOptionObject('n'));
        __CLR5_1_12br2brmxfqco57.R.inc(3037);assertEquals("url flag t", new URL("http://commons.apache.org"), line.getOptionObject('t'));

        // FILES NOT SUPPORTED YET
        __CLR5_1_12br2brmxfqco57.R.inc(3038);try {
            __CLR5_1_12br2brmxfqco57.R.inc(3039);assertEquals("files flag m", new File[0], line.getOptionObject('m'));
            __CLR5_1_12br2brmxfqco57.R.inc(3040);fail("Multiple files are not supported yet, should have failed");
        } catch(UnsupportedOperationException uoe) {
            // expected
        }

        // DATES NOT SUPPORTED YET
        __CLR5_1_12br2brmxfqco57.R.inc(3041);try {
            __CLR5_1_12br2brmxfqco57.R.inc(3042);assertEquals("date flag z", new Date(1023400137276L), line.getOptionObject('z'));
            __CLR5_1_12br2brmxfqco57.R.inc(3043);fail("Date is not supported yet, should have failed");
        } catch(UnsupportedOperationException uoe) {
            // expected
        }
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testEmptyPattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3044);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_18lkqu42ck();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testEmptyPattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3044,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_18lkqu42ck() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3044);
        __CLR5_1_12br2brmxfqco57.R.inc(3045);Options options = PatternOptionBuilder.parsePattern("");
        __CLR5_1_12br2brmxfqco57.R.inc(3046);assertTrue(options.getOptions().isEmpty());
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testUntypedPattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3047);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_11a6oco2cn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testUntypedPattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3047,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_11a6oco2cn() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3047);
        __CLR5_1_12br2brmxfqco57.R.inc(3048);Options options = PatternOptionBuilder.parsePattern("abc");
        __CLR5_1_12br2brmxfqco57.R.inc(3049);CommandLineParser parser = new PosixParser();
        __CLR5_1_12br2brmxfqco57.R.inc(3050);CommandLine line = parser.parse(options, new String[] { "-abc" });

        __CLR5_1_12br2brmxfqco57.R.inc(3051);assertTrue(line.hasOption('a'));
        __CLR5_1_12br2brmxfqco57.R.inc(3052);assertNull("value a", line.getOptionObject('a'));
        __CLR5_1_12br2brmxfqco57.R.inc(3053);assertTrue(line.hasOption('b'));
        __CLR5_1_12br2brmxfqco57.R.inc(3054);assertNull("value b", line.getOptionObject('b'));
        __CLR5_1_12br2brmxfqco57.R.inc(3055);assertTrue(line.hasOption('c'));
        __CLR5_1_12br2brmxfqco57.R.inc(3056);assertNull("value c", line.getOptionObject('c'));
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testNumberPattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3057);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1x35rd02cx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testNumberPattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3057,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1x35rd02cx() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3057);
        __CLR5_1_12br2brmxfqco57.R.inc(3058);Options options = PatternOptionBuilder.parsePattern("n%d%x%");
        __CLR5_1_12br2brmxfqco57.R.inc(3059);CommandLineParser parser = new PosixParser();
        __CLR5_1_12br2brmxfqco57.R.inc(3060);CommandLine line = parser.parse(options, new String[] { "-n", "1", "-d", "2.1", "-x", "3,5" });

        __CLR5_1_12br2brmxfqco57.R.inc(3061);assertEquals("n object class", Long.class, line.getOptionObject("n").getClass());
        __CLR5_1_12br2brmxfqco57.R.inc(3062);assertEquals("n value", new Long(1), line.getOptionObject("n"));

        __CLR5_1_12br2brmxfqco57.R.inc(3063);assertEquals("d object class", Double.class, line.getOptionObject("d").getClass());
        __CLR5_1_12br2brmxfqco57.R.inc(3064);assertEquals("d value", new Double(2.1), line.getOptionObject("d"));

        __CLR5_1_12br2brmxfqco57.R.inc(3065);assertNull("x object", line.getOptionObject("x"));
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testClassPattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3066);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1btz6fj2d6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testClassPattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3066,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1btz6fj2d6() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3066);
        __CLR5_1_12br2brmxfqco57.R.inc(3067);Options options = PatternOptionBuilder.parsePattern("c+d+");
        __CLR5_1_12br2brmxfqco57.R.inc(3068);CommandLineParser parser = new PosixParser();
        __CLR5_1_12br2brmxfqco57.R.inc(3069);CommandLine line = parser.parse(options, new String[] { "-c", "java.util.Calendar", "-d", "System.DateTime" });

        __CLR5_1_12br2brmxfqco57.R.inc(3070);assertEquals("c value", Calendar.class, line.getOptionObject("c"));
        __CLR5_1_12br2brmxfqco57.R.inc(3071);assertNull("d value", line.getOptionObject("d"));
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testObjectPattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3072);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1awh6iu2dc();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testObjectPattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3072,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1awh6iu2dc() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3072);
        __CLR5_1_12br2brmxfqco57.R.inc(3073);Options options = PatternOptionBuilder.parsePattern("o@i@n@");
        __CLR5_1_12br2brmxfqco57.R.inc(3074);CommandLineParser parser = new PosixParser();
        __CLR5_1_12br2brmxfqco57.R.inc(3075);CommandLine line = parser.parse(options, new String[] { "-o", "java.lang.String", "-i", "java.util.Calendar", "-n", "System.DateTime" });

        __CLR5_1_12br2brmxfqco57.R.inc(3076);assertEquals("o value", "", line.getOptionObject("o"));
        __CLR5_1_12br2brmxfqco57.R.inc(3077);assertNull("i value", line.getOptionObject("i"));
        __CLR5_1_12br2brmxfqco57.R.inc(3078);assertNull("n value", line.getOptionObject("n"));
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testURLPattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3079);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tj3lfe2dj();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testURLPattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3079,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tj3lfe2dj() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3079);
        __CLR5_1_12br2brmxfqco57.R.inc(3080);Options options = PatternOptionBuilder.parsePattern("u/v/");
        __CLR5_1_12br2brmxfqco57.R.inc(3081);CommandLineParser parser = new PosixParser();
        __CLR5_1_12br2brmxfqco57.R.inc(3082);CommandLine line = parser.parse(options, new String[] { "-u", "http://commons.apache.org", "-v", "foo://commons.apache.org" });

        __CLR5_1_12br2brmxfqco57.R.inc(3083);assertEquals("u value", new URL("http://commons.apache.org"), line.getOptionObject("u"));
        __CLR5_1_12br2brmxfqco57.R.inc(3084);assertNull("v value", line.getOptionObject("v"));
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testExistingFilePattern() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3085);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_16e64im2dp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testExistingFilePattern",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3085,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_16e64im2dp() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3085);
        __CLR5_1_12br2brmxfqco57.R.inc(3086);Options options = PatternOptionBuilder.parsePattern("f<");
        __CLR5_1_12br2brmxfqco57.R.inc(3087);CommandLineParser parser = new PosixParser();
        __CLR5_1_12br2brmxfqco57.R.inc(3088);CommandLine line = parser.parse(options, new String[] { "-f", "test.properties" });

        __CLR5_1_12br2brmxfqco57.R.inc(3089);assertEquals("f value", new File("test.properties"), line.getOptionObject("f"));

        // todo test if an error is returned if the file doesn't exists (when it's implemented)
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}

    @Test
    public void testRequiredOption() throws Exception
    {__CLR5_1_12br2brmxfqco57.R.globalSliceStart(getClass().getName(),3090);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1xuxo432du();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12br2brmxfqco57.R.rethrow($CLV_t2$);}finally{__CLR5_1_12br2brmxfqco57.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.PatternOptionBuilderTest.testRequiredOption",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3090,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1xuxo432du() throws Exception{try{__CLR5_1_12br2brmxfqco57.R.inc(3090);
        __CLR5_1_12br2brmxfqco57.R.inc(3091);Options options = PatternOptionBuilder.parsePattern("!n%m%");
        __CLR5_1_12br2brmxfqco57.R.inc(3092);CommandLineParser parser = new PosixParser();

        __CLR5_1_12br2brmxfqco57.R.inc(3093);try
        {
            __CLR5_1_12br2brmxfqco57.R.inc(3094);parser.parse(options, new String[]{""});
            __CLR5_1_12br2brmxfqco57.R.inc(3095);fail("MissingOptionException wasn't thrown");
        }
        catch (MissingOptionException e)
        {
            __CLR5_1_12br2brmxfqco57.R.inc(3096);assertEquals(1, e.getMissingOptions().size());
            __CLR5_1_12br2brmxfqco57.R.inc(3097);assertTrue(e.getMissingOptions().contains("n"));
        }
    }finally{__CLR5_1_12br2brmxfqco57.R.flushNeeded();}}
}
