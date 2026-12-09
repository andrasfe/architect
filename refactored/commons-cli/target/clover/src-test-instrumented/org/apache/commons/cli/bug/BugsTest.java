/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ *//*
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

package org.apache.commons.cli.bug;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Iterator;
import java.util.Properties;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.GnuParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.MissingArgumentException;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionBuilder;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.Parser;
import org.apache.commons.cli.PosixParser;
import org.junit.Test;

@SuppressWarnings({"deprecation","fallthrough"}) // tests some deprecated classes
public class BugsTest
{static class __CLR5_1_12q42q4mxfoy2ui{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,3716,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void test11457() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3532);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yvm9ez2q4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11457",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3532,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yvm9ez2q4() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3532);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3533);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3534);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3535);String[] args = new String[]{"--verbose"};

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3536);CommandLineParser parser = new PosixParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3537);CommandLine cmd = parser.parse(options, args);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3538);assertTrue(cmd.hasOption("verbose"));
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test11458() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3539);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wwhtro2qb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11458",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3539,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wwhtro2qb() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3539);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3540);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3541);options.addOption( OptionBuilder.withValueSeparator( '=' ).hasArgs().create( 'D' ) );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3542);options.addOption( OptionBuilder.withValueSeparator( ':' ).hasArgs().create( 'p' ) );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3543);String[] args = new String[] { "-DJAVA_HOME=/opt/java" , "-pfile1:file2:file3" };

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3544);CommandLineParser parser = new PosixParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3545);CommandLine cmd = parser.parse(options, args);

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3546);String[] values = cmd.getOptionValues('D');

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3547);assertEquals(values[0], "JAVA_HOME");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3548);assertEquals(values[1], "/opt/java");

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3549);values = cmd.getOptionValues('p');

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3550);assertEquals(values[0], "file1");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3551);assertEquals(values[1], "file2");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3552);assertEquals(values[2], "file3");

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3553);Iterator<Option> iter = cmd.iterator();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3554);while ((((iter.hasNext())&&(__CLR5_1_12q42q4mxfoy2ui.R.iget(3555)!=0|true))||(__CLR5_1_12q42q4mxfoy2ui.R.iget(3556)==0&false)))
        {{
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3557);Option opt = iter.next();
            boolean __CLB5_1_1_bool0=false;__CLR5_1_12q42q4mxfoy2ui.R.inc(3558);switch (opt.getId())
            {
                case 'D':if (!__CLB5_1_1_bool0) {__CLR5_1_12q42q4mxfoy2ui.R.inc(3559);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3560);assertEquals(opt.getValue(0), "JAVA_HOME");
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3561);assertEquals(opt.getValue(1), "/opt/java");
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3562);break;
                case 'p':if (!__CLB5_1_1_bool0) {__CLR5_1_12q42q4mxfoy2ui.R.inc(3563);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3564);assertEquals(opt.getValue(0), "file1");
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3565);assertEquals(opt.getValue(1), "file2");
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3566);assertEquals(opt.getValue(2), "file3");
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3567);break;
                default:if (!__CLB5_1_1_bool0) {__CLR5_1_12q42q4mxfoy2ui.R.inc(3568);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12q42q4mxfoy2ui.R.inc(3569);fail("-D option not found");
            }
        }
    }}finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test11680() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3570);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pzdrsz2r6();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11680",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3570,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pzdrsz2r6() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3570);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3571);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3572);options.addOption("f", true, "foobar");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3573);options.addOption("m", true, "missing");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3574);String[] args = new String[]{"-f", "foo"};

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3575);CommandLineParser parser = new PosixParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3576);CommandLine cmd = parser.parse(options, args);

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3577);cmd.getOptionValue("f", "default f");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3578);cmd.getOptionValue("m", "default m");
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test11456() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3579);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vmmami2rf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11456",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3579,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vmmami2rf() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3579);
        // Posix 
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3580);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3581);options.addOption( OptionBuilder.hasOptionalArg().create( 'a' ) );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3582);options.addOption( OptionBuilder.hasArg().create( 'b' ) );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3583);String[] args = new String[] { "-a", "-bvalue" };

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3584);CommandLineParser parser = new PosixParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3585);CommandLine cmd = parser.parse( options, args );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3586);assertEquals( cmd.getOptionValue( 'b' ), "value" );

        // GNU
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3587);options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3588);options.addOption( OptionBuilder.hasOptionalArg().create( 'a' ) );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3589);options.addOption( OptionBuilder.hasArg().create( 'b' ) );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3590);args = new String[] { "-a", "-b", "value" };

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3591);parser = new GnuParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3592);cmd = parser.parse( options, args );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3593);assertEquals( cmd.getOptionValue( 'b' ), "value" );
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test12210() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3594);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qlb1dn2ru();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test12210",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3594,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qlb1dn2ru() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3594);
        // create the main options object which will handle the first parameter
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3595);Options mainOptions = new Options();
        // There can be 2 main exclusive options:  -exec|-rep

        // Therefore, place them in an option group

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3596);String[] argv = new String[] { "-exec", "-exec_opt1", "-exec_opt2" };
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3597);OptionGroup grp = new OptionGroup();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3598);grp.addOption(new Option("exec",false,"description for this option"));

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3599);grp.addOption(new Option("rep",false,"description for this option"));

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3600);mainOptions.addOptionGroup(grp);

        // for the exec option, there are 2 options...
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3601);Options execOptions = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3602);execOptions.addOption("exec_opt1", false, " desc");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3603);execOptions.addOption("exec_opt2", false, " desc");

        // similarly, for rep there are 2 options...
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3604);Options repOptions = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3605);repOptions.addOption("repopto", false, "desc");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3606);repOptions.addOption("repoptt", false, "desc");

        // create the parser
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3607);GnuParser parser = new GnuParser();

        // finally, parse the arguments:

        // first parse the main options to see what the user has specified
        // We set stopAtNonOption to true so it does not touch the remaining
        // options
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3608);CommandLine cmd = parser.parse(mainOptions,argv,true);
        // get the remaining options...
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3609);argv = cmd.getArgs();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3610);if((((cmd.hasOption("exec"))&&(__CLR5_1_12q42q4mxfoy2ui.R.iget(3611)!=0|true))||(__CLR5_1_12q42q4mxfoy2ui.R.iget(3612)==0&false)))
        {{
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3613);cmd = parser.parse(execOptions,argv,false);
            // process the exec_op1 and exec_opt2...
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3614);assertTrue( cmd.hasOption("exec_opt1") );
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3615);assertTrue( cmd.hasOption("exec_opt2") );
        }
        }else {__CLR5_1_12q42q4mxfoy2ui.R.inc(3616);if((((cmd.hasOption("rep"))&&(__CLR5_1_12q42q4mxfoy2ui.R.iget(3617)!=0|true))||(__CLR5_1_12q42q4mxfoy2ui.R.iget(3618)==0&false)))
        {{
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3619);cmd = parser.parse(repOptions,argv,false);
            // process the rep_op1 and rep_opt2...
        }
        }else {{
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3620);fail( "exec option not found" );
        }
    }}}finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test13425() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3621);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jyiylm2sl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13425",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3621,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jyiylm2sl() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3621);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3622);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3623);Option oldpass = OptionBuilder.withLongOpt( "old-password" )
            .withDescription( "Use this option to specify the old password" )
            .hasArg()
            .create( 'o' );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3624);Option newpass = OptionBuilder.withLongOpt( "new-password" )
            .withDescription( "Use this option to specify the new password" )
            .hasArg()
            .create( 'n' );

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3625);String[] args = { 
            "-o", 
            "-n", 
            "newpassword" 
        };

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3626);options.addOption( oldpass );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3627);options.addOption( newpass );

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3628);Parser parser = new PosixParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3629);try {
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3630);parser.parse( options, args );
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3631);fail( "MissingArgumentException not caught." );
        } catch( MissingArgumentException expected ) {
        }
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test13666() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3632);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_148yy472sw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13666",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3632,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_148yy472sw() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3632);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3633);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3634);Option dir = OptionBuilder.withDescription( "dir" ).hasArg().create( 'd' );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3635);options.addOption( dir );
        
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3636);final PrintStream oldSystemOut = System.out;
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3637);try
        {
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3638);final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3639);final PrintStream print = new PrintStream(bytes);
            
            // capture this platform's eol symbol
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3640);print.println();
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3641);final String eol = bytes.toString();
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3642);bytes.reset();
            
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3643);System.setOut(new PrintStream(bytes));

            __CLR5_1_12q42q4mxfoy2ui.R.inc(3644);HelpFormatter formatter = new HelpFormatter();
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3645);formatter.printHelp( "dir", options );

            __CLR5_1_12q42q4mxfoy2ui.R.inc(3646);assertEquals("usage: dir"+eol+" -d <arg>   dir"+eol,bytes.toString());
        }
        finally
        {
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3647);System.setOut(oldSystemOut);
        }
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test13935() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3648);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1w0zn5e2tc();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13935",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3648,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1w0zn5e2tc() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3648);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3649);OptionGroup directions = new OptionGroup();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3650);Option left = new Option( "l", "left", false, "go left" );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3651);Option right = new Option( "r", "right", false, "go right" );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3652);Option straight = new Option( "s", "straight", false, "go straight" );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3653);Option forward = new Option( "f", "forward", false, "go forward" );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3654);forward.setRequired( true );

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3655);directions.addOption( left );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3656);directions.addOption( right );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3657);directions.setRequired( true );

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3658);Options opts = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3659);opts.addOptionGroup( directions );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3660);opts.addOption( straight );

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3661);CommandLineParser parser = new PosixParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3662);String[] args = new String[] {  };
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3663);try {
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3664);parser.parse(opts, args);
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3665);fail("Expected ParseException");
        }
        catch (ParseException expected) {
        }

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3666);args = new String[] { "-s" };
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3667);try {
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3668);parser.parse(opts, args);
            __CLR5_1_12q42q4mxfoy2ui.R.inc(3669);fail("Expected ParseException");
        }
        catch (ParseException expected) {
        }

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3670);args = new String[] { "-s", "-l" };
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3671);CommandLine line = parser.parse(opts, args);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3672);assertNotNull(line);

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3673);opts.addOption( forward );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3674);args = new String[] { "-s", "-l", "-f" };
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3675);line = parser.parse(opts, args);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3676);assertNotNull(line);
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test14786() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3677);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1d4j8nt2u5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test14786",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3677,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1d4j8nt2u5() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3677);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3678);Option o = OptionBuilder.isRequired().withDescription("test").create("test");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3679);Options opts = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3680);opts.addOption(o);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3681);opts.addOption(o);

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3682);CommandLineParser parser = new GnuParser();

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3683);String[] args = new String[] { "-test" };

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3684);CommandLine line = parser.parse( opts, args );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3685);assertTrue( line.hasOption( "test" ) );
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test15046() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3686);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tuwqdf2ue();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test15046",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3686,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tuwqdf2ue() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3686);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3687);CommandLineParser parser = new PosixParser();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3688);String[] CLI_ARGS = new String[] {"-z", "c"};

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3689);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3690);options.addOption(new Option("z", "timezone", true, "affected option"));

        __CLR5_1_12q42q4mxfoy2ui.R.inc(3691);parser.parse(options, CLI_ARGS);
        
        //now add conflicting option
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3692);options.addOption("c", "conflict", true, "conflict option");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3693);CommandLine line = parser.parse(options, CLI_ARGS);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3694);assertEquals( line.getOptionValue('z'), "c" );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3695);assertTrue( !line.hasOption("c") );
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

    @Test
    public void test15648() throws Exception
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3696);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1njsirv2uo();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test15648",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3696,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1njsirv2uo() throws Exception{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3696);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3697);CommandLineParser parser = new PosixParser();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3698);final String[] args = new String[] { "-m", "\"Two Words\"" };
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3699);Option m = OptionBuilder.hasArgs().create("m");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3700);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3701);options.addOption( m );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3702);CommandLine line = parser.parse( options, args );
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3703);assertEquals( "Two Words", line.getOptionValue( "m" ) );
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}
    
    @Test
    public void test31148() throws ParseException
    {__CLR5_1_12q42q4mxfoy2ui.R.globalSliceStart(getClass().getName(),3704);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vjb5bg2uw();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12q42q4mxfoy2ui.R.rethrow($CLV_t2$);}finally{__CLR5_1_12q42q4mxfoy2ui.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test31148",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3704,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vjb5bg2uw() throws ParseException{try{__CLR5_1_12q42q4mxfoy2ui.R.inc(3704);
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3705);Option multiArgOption = new Option("o","option with multiple args");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3706);multiArgOption.setArgs(1);
        
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3707);Options options = new Options();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3708);options.addOption(multiArgOption);
        
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3709);Parser parser = new PosixParser();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3710);String[] args = new String[]{};
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3711);Properties props = new Properties();
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3712);props.setProperty("o","ovalue");
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3713);CommandLine cl = parser.parse(options,args,props);
        
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3714);assertTrue(cl.hasOption('o'));
        __CLR5_1_12q42q4mxfoy2ui.R.inc(3715);assertEquals("ovalue",cl.getOptionValue('o'));
    }finally{__CLR5_1_12q42q4mxfoy2ui.R.flushNeeded();}}

}
