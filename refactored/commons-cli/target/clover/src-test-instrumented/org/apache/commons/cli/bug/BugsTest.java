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
{static class __CLR5_1_12pn2pnmxfqco7l{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,3699,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void test11457() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3515);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yvm9ez2pn();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11457",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3515,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yvm9ez2pn() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3515);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3516);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3517);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3518);String[] args = new String[]{"--verbose"};

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3519);CommandLineParser parser = new PosixParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3520);CommandLine cmd = parser.parse(options, args);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3521);assertTrue(cmd.hasOption("verbose"));
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test11458() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3522);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wwhtro2pu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11458",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3522,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wwhtro2pu() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3522);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3523);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3524);options.addOption( OptionBuilder.withValueSeparator( '=' ).hasArgs().create( 'D' ) );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3525);options.addOption( OptionBuilder.withValueSeparator( ':' ).hasArgs().create( 'p' ) );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3526);String[] args = new String[] { "-DJAVA_HOME=/opt/java" , "-pfile1:file2:file3" };

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3527);CommandLineParser parser = new PosixParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3528);CommandLine cmd = parser.parse(options, args);

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3529);String[] values = cmd.getOptionValues('D');

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3530);assertEquals(values[0], "JAVA_HOME");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3531);assertEquals(values[1], "/opt/java");

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3532);values = cmd.getOptionValues('p');

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3533);assertEquals(values[0], "file1");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3534);assertEquals(values[1], "file2");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3535);assertEquals(values[2], "file3");

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3536);Iterator<Option> iter = cmd.iterator();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3537);while ((((iter.hasNext())&&(__CLR5_1_12pn2pnmxfqco7l.R.iget(3538)!=0|true))||(__CLR5_1_12pn2pnmxfqco7l.R.iget(3539)==0&false)))
        {{
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3540);Option opt = iter.next();
            boolean __CLB5_1_1_bool0=false;__CLR5_1_12pn2pnmxfqco7l.R.inc(3541);switch (opt.getId())
            {
                case 'D':if (!__CLB5_1_1_bool0) {__CLR5_1_12pn2pnmxfqco7l.R.inc(3542);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3543);assertEquals(opt.getValue(0), "JAVA_HOME");
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3544);assertEquals(opt.getValue(1), "/opt/java");
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3545);break;
                case 'p':if (!__CLB5_1_1_bool0) {__CLR5_1_12pn2pnmxfqco7l.R.inc(3546);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3547);assertEquals(opt.getValue(0), "file1");
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3548);assertEquals(opt.getValue(1), "file2");
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3549);assertEquals(opt.getValue(2), "file3");
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3550);break;
                default:if (!__CLB5_1_1_bool0) {__CLR5_1_12pn2pnmxfqco7l.R.inc(3551);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12pn2pnmxfqco7l.R.inc(3552);fail("-D option not found");
            }
        }
    }}finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test11680() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3553);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pzdrsz2qp();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11680",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3553,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pzdrsz2qp() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3553);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3554);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3555);options.addOption("f", true, "foobar");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3556);options.addOption("m", true, "missing");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3557);String[] args = new String[]{"-f", "foo"};

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3558);CommandLineParser parser = new PosixParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3559);CommandLine cmd = parser.parse(options, args);

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3560);cmd.getOptionValue("f", "default f");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3561);cmd.getOptionValue("m", "default m");
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test11456() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3562);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vmmami2qy();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11456",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3562,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vmmami2qy() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3562);
        // Posix 
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3563);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3564);options.addOption( OptionBuilder.hasOptionalArg().create( 'a' ) );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3565);options.addOption( OptionBuilder.hasArg().create( 'b' ) );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3566);String[] args = new String[] { "-a", "-bvalue" };

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3567);CommandLineParser parser = new PosixParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3568);CommandLine cmd = parser.parse( options, args );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3569);assertEquals( cmd.getOptionValue( 'b' ), "value" );

        // GNU
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3570);options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3571);options.addOption( OptionBuilder.hasOptionalArg().create( 'a' ) );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3572);options.addOption( OptionBuilder.hasArg().create( 'b' ) );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3573);args = new String[] { "-a", "-b", "value" };

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3574);parser = new GnuParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3575);cmd = parser.parse( options, args );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3576);assertEquals( cmd.getOptionValue( 'b' ), "value" );
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test12210() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3577);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qlb1dn2rd();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test12210",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3577,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qlb1dn2rd() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3577);
        // create the main options object which will handle the first parameter
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3578);Options mainOptions = new Options();
        // There can be 2 main exclusive options:  -exec|-rep

        // Therefore, place them in an option group

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3579);String[] argv = new String[] { "-exec", "-exec_opt1", "-exec_opt2" };
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3580);OptionGroup grp = new OptionGroup();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3581);grp.addOption(new Option("exec",false,"description for this option"));

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3582);grp.addOption(new Option("rep",false,"description for this option"));

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3583);mainOptions.addOptionGroup(grp);

        // for the exec option, there are 2 options...
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3584);Options execOptions = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3585);execOptions.addOption("exec_opt1", false, " desc");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3586);execOptions.addOption("exec_opt2", false, " desc");

        // similarly, for rep there are 2 options...
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3587);Options repOptions = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3588);repOptions.addOption("repopto", false, "desc");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3589);repOptions.addOption("repoptt", false, "desc");

        // create the parser
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3590);GnuParser parser = new GnuParser();

        // finally, parse the arguments:

        // first parse the main options to see what the user has specified
        // We set stopAtNonOption to true so it does not touch the remaining
        // options
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3591);CommandLine cmd = parser.parse(mainOptions,argv,true);
        // get the remaining options...
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3592);argv = cmd.getArgs();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3593);if((((cmd.hasOption("exec"))&&(__CLR5_1_12pn2pnmxfqco7l.R.iget(3594)!=0|true))||(__CLR5_1_12pn2pnmxfqco7l.R.iget(3595)==0&false)))
        {{
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3596);cmd = parser.parse(execOptions,argv,false);
            // process the exec_op1 and exec_opt2...
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3597);assertTrue( cmd.hasOption("exec_opt1") );
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3598);assertTrue( cmd.hasOption("exec_opt2") );
        }
        }else {__CLR5_1_12pn2pnmxfqco7l.R.inc(3599);if((((cmd.hasOption("rep"))&&(__CLR5_1_12pn2pnmxfqco7l.R.iget(3600)!=0|true))||(__CLR5_1_12pn2pnmxfqco7l.R.iget(3601)==0&false)))
        {{
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3602);cmd = parser.parse(repOptions,argv,false);
            // process the rep_op1 and rep_opt2...
        }
        }else {{
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3603);fail( "exec option not found" );
        }
    }}}finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test13425() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3604);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jyiylm2s4();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13425",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3604,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jyiylm2s4() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3604);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3605);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3606);Option oldpass = OptionBuilder.withLongOpt( "old-password" )
            .withDescription( "Use this option to specify the old password" )
            .hasArg()
            .create( 'o' );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3607);Option newpass = OptionBuilder.withLongOpt( "new-password" )
            .withDescription( "Use this option to specify the new password" )
            .hasArg()
            .create( 'n' );

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3608);String[] args = { 
            "-o", 
            "-n", 
            "newpassword" 
        };

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3609);options.addOption( oldpass );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3610);options.addOption( newpass );

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3611);Parser parser = new PosixParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3612);try {
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3613);parser.parse( options, args );
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3614);fail( "MissingArgumentException not caught." );
        } catch( MissingArgumentException expected ) {
        }
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test13666() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3615);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_148yy472sf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13666",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3615,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_148yy472sf() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3615);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3616);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3617);Option dir = OptionBuilder.withDescription( "dir" ).hasArg().create( 'd' );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3618);options.addOption( dir );
        
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3619);final PrintStream oldSystemOut = System.out;
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3620);try
        {
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3621);final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3622);final PrintStream print = new PrintStream(bytes);
            
            // capture this platform's eol symbol
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3623);print.println();
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3624);final String eol = bytes.toString();
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3625);bytes.reset();
            
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3626);System.setOut(new PrintStream(bytes));

            __CLR5_1_12pn2pnmxfqco7l.R.inc(3627);HelpFormatter formatter = new HelpFormatter();
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3628);formatter.printHelp( "dir", options );

            __CLR5_1_12pn2pnmxfqco7l.R.inc(3629);assertEquals("usage: dir"+eol+" -d <arg>   dir"+eol,bytes.toString());
        }
        finally
        {
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3630);System.setOut(oldSystemOut);
        }
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test13935() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3631);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1w0zn5e2sv();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13935",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3631,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1w0zn5e2sv() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3631);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3632);OptionGroup directions = new OptionGroup();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3633);Option left = new Option( "l", "left", false, "go left" );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3634);Option right = new Option( "r", "right", false, "go right" );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3635);Option straight = new Option( "s", "straight", false, "go straight" );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3636);Option forward = new Option( "f", "forward", false, "go forward" );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3637);forward.setRequired( true );

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3638);directions.addOption( left );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3639);directions.addOption( right );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3640);directions.setRequired( true );

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3641);Options opts = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3642);opts.addOptionGroup( directions );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3643);opts.addOption( straight );

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3644);CommandLineParser parser = new PosixParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3645);String[] args = new String[] {  };
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3646);try {
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3647);parser.parse(opts, args);
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3648);fail("Expected ParseException");
        }
        catch (ParseException expected) {
        }

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3649);args = new String[] { "-s" };
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3650);try {
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3651);parser.parse(opts, args);
            __CLR5_1_12pn2pnmxfqco7l.R.inc(3652);fail("Expected ParseException");
        }
        catch (ParseException expected) {
        }

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3653);args = new String[] { "-s", "-l" };
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3654);CommandLine line = parser.parse(opts, args);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3655);assertNotNull(line);

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3656);opts.addOption( forward );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3657);args = new String[] { "-s", "-l", "-f" };
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3658);line = parser.parse(opts, args);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3659);assertNotNull(line);
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test14786() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3660);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1d4j8nt2to();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test14786",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3660,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1d4j8nt2to() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3660);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3661);Option o = OptionBuilder.isRequired().withDescription("test").create("test");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3662);Options opts = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3663);opts.addOption(o);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3664);opts.addOption(o);

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3665);CommandLineParser parser = new GnuParser();

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3666);String[] args = new String[] { "-test" };

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3667);CommandLine line = parser.parse( opts, args );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3668);assertTrue( line.hasOption( "test" ) );
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test15046() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3669);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tuwqdf2tx();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test15046",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3669,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tuwqdf2tx() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3669);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3670);CommandLineParser parser = new PosixParser();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3671);String[] CLI_ARGS = new String[] {"-z", "c"};

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3672);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3673);options.addOption(new Option("z", "timezone", true, "affected option"));

        __CLR5_1_12pn2pnmxfqco7l.R.inc(3674);parser.parse(options, CLI_ARGS);
        
        //now add conflicting option
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3675);options.addOption("c", "conflict", true, "conflict option");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3676);CommandLine line = parser.parse(options, CLI_ARGS);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3677);assertEquals( line.getOptionValue('z'), "c" );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3678);assertTrue( !line.hasOption("c") );
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

    @Test
    public void test15648() throws Exception
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3679);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1njsirv2u7();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test15648",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3679,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1njsirv2u7() throws Exception{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3679);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3680);CommandLineParser parser = new PosixParser();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3681);final String[] args = new String[] { "-m", "\"Two Words\"" };
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3682);Option m = OptionBuilder.hasArgs().create("m");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3683);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3684);options.addOption( m );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3685);CommandLine line = parser.parse( options, args );
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3686);assertEquals( "Two Words", line.getOptionValue( "m" ) );
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}
    
    @Test
    public void test31148() throws ParseException
    {__CLR5_1_12pn2pnmxfqco7l.R.globalSliceStart(getClass().getName(),3687);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vjb5bg2uf();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12pn2pnmxfqco7l.R.rethrow($CLV_t2$);}finally{__CLR5_1_12pn2pnmxfqco7l.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test31148",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3687,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vjb5bg2uf() throws ParseException{try{__CLR5_1_12pn2pnmxfqco7l.R.inc(3687);
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3688);Option multiArgOption = new Option("o","option with multiple args");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3689);multiArgOption.setArgs(1);
        
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3690);Options options = new Options();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3691);options.addOption(multiArgOption);
        
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3692);Parser parser = new PosixParser();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3693);String[] args = new String[]{};
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3694);Properties props = new Properties();
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3695);props.setProperty("o","ovalue");
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3696);CommandLine cl = parser.parse(options,args,props);
        
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3697);assertTrue(cl.hasOption('o'));
        __CLR5_1_12pn2pnmxfqco7l.R.inc(3698);assertEquals("ovalue",cl.getOptionValue('o'));
    }finally{__CLR5_1_12pn2pnmxfqco7l.R.flushNeeded();}}

}
