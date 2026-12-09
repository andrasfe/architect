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
{static class __CLR5_1_12qa2qamxfs949m{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,3722,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void test11457() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3538);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1yvm9ez2qa();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11457",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3538,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1yvm9ez2qa() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3538);
        __CLR5_1_12qa2qamxfs949m.R.inc(3539);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3540);options.addOption(OptionBuilder.withLongOpt("verbose").create());
        __CLR5_1_12qa2qamxfs949m.R.inc(3541);String[] args = new String[]{"--verbose"};

        __CLR5_1_12qa2qamxfs949m.R.inc(3542);CommandLineParser parser = new PosixParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3543);CommandLine cmd = parser.parse(options, args);
        __CLR5_1_12qa2qamxfs949m.R.inc(3544);assertTrue(cmd.hasOption("verbose"));
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test11458() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3545);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1wwhtro2qh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11458",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3545,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1wwhtro2qh() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3545);
        __CLR5_1_12qa2qamxfs949m.R.inc(3546);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3547);options.addOption( OptionBuilder.withValueSeparator( '=' ).hasArgs().create( 'D' ) );
        __CLR5_1_12qa2qamxfs949m.R.inc(3548);options.addOption( OptionBuilder.withValueSeparator( ':' ).hasArgs().create( 'p' ) );
        __CLR5_1_12qa2qamxfs949m.R.inc(3549);String[] args = new String[] { "-DJAVA_HOME=/opt/java" , "-pfile1:file2:file3" };

        __CLR5_1_12qa2qamxfs949m.R.inc(3550);CommandLineParser parser = new PosixParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3551);CommandLine cmd = parser.parse(options, args);

        __CLR5_1_12qa2qamxfs949m.R.inc(3552);String[] values = cmd.getOptionValues('D');

        __CLR5_1_12qa2qamxfs949m.R.inc(3553);assertEquals(values[0], "JAVA_HOME");
        __CLR5_1_12qa2qamxfs949m.R.inc(3554);assertEquals(values[1], "/opt/java");

        __CLR5_1_12qa2qamxfs949m.R.inc(3555);values = cmd.getOptionValues('p');

        __CLR5_1_12qa2qamxfs949m.R.inc(3556);assertEquals(values[0], "file1");
        __CLR5_1_12qa2qamxfs949m.R.inc(3557);assertEquals(values[1], "file2");
        __CLR5_1_12qa2qamxfs949m.R.inc(3558);assertEquals(values[2], "file3");

        __CLR5_1_12qa2qamxfs949m.R.inc(3559);Iterator<Option> iter = cmd.iterator();
        __CLR5_1_12qa2qamxfs949m.R.inc(3560);while ((((iter.hasNext())&&(__CLR5_1_12qa2qamxfs949m.R.iget(3561)!=0|true))||(__CLR5_1_12qa2qamxfs949m.R.iget(3562)==0&false)))
        {{
            __CLR5_1_12qa2qamxfs949m.R.inc(3563);Option opt = iter.next();
            boolean __CLB5_1_1_bool0=false;__CLR5_1_12qa2qamxfs949m.R.inc(3564);switch (opt.getId())
            {
                case 'D':if (!__CLB5_1_1_bool0) {__CLR5_1_12qa2qamxfs949m.R.inc(3565);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12qa2qamxfs949m.R.inc(3566);assertEquals(opt.getValue(0), "JAVA_HOME");
                    __CLR5_1_12qa2qamxfs949m.R.inc(3567);assertEquals(opt.getValue(1), "/opt/java");
                    __CLR5_1_12qa2qamxfs949m.R.inc(3568);break;
                case 'p':if (!__CLB5_1_1_bool0) {__CLR5_1_12qa2qamxfs949m.R.inc(3569);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12qa2qamxfs949m.R.inc(3570);assertEquals(opt.getValue(0), "file1");
                    __CLR5_1_12qa2qamxfs949m.R.inc(3571);assertEquals(opt.getValue(1), "file2");
                    __CLR5_1_12qa2qamxfs949m.R.inc(3572);assertEquals(opt.getValue(2), "file3");
                    __CLR5_1_12qa2qamxfs949m.R.inc(3573);break;
                default:if (!__CLB5_1_1_bool0) {__CLR5_1_12qa2qamxfs949m.R.inc(3574);__CLB5_1_1_bool0=true;}
                    __CLR5_1_12qa2qamxfs949m.R.inc(3575);fail("-D option not found");
            }
        }
    }}finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test11680() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3576);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1pzdrsz2rc();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11680",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3576,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1pzdrsz2rc() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3576);
        __CLR5_1_12qa2qamxfs949m.R.inc(3577);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3578);options.addOption("f", true, "foobar");
        __CLR5_1_12qa2qamxfs949m.R.inc(3579);options.addOption("m", true, "missing");
        __CLR5_1_12qa2qamxfs949m.R.inc(3580);String[] args = new String[]{"-f", "foo"};

        __CLR5_1_12qa2qamxfs949m.R.inc(3581);CommandLineParser parser = new PosixParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3582);CommandLine cmd = parser.parse(options, args);

        __CLR5_1_12qa2qamxfs949m.R.inc(3583);cmd.getOptionValue("f", "default f");
        __CLR5_1_12qa2qamxfs949m.R.inc(3584);cmd.getOptionValue("m", "default m");
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test11456() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3585);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vmmami2rl();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test11456",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3585,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vmmami2rl() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3585);
        // Posix 
        __CLR5_1_12qa2qamxfs949m.R.inc(3586);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3587);options.addOption( OptionBuilder.hasOptionalArg().create( 'a' ) );
        __CLR5_1_12qa2qamxfs949m.R.inc(3588);options.addOption( OptionBuilder.hasArg().create( 'b' ) );
        __CLR5_1_12qa2qamxfs949m.R.inc(3589);String[] args = new String[] { "-a", "-bvalue" };

        __CLR5_1_12qa2qamxfs949m.R.inc(3590);CommandLineParser parser = new PosixParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3591);CommandLine cmd = parser.parse( options, args );
        __CLR5_1_12qa2qamxfs949m.R.inc(3592);assertEquals( cmd.getOptionValue( 'b' ), "value" );

        // GNU
        __CLR5_1_12qa2qamxfs949m.R.inc(3593);options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3594);options.addOption( OptionBuilder.hasOptionalArg().create( 'a' ) );
        __CLR5_1_12qa2qamxfs949m.R.inc(3595);options.addOption( OptionBuilder.hasArg().create( 'b' ) );
        __CLR5_1_12qa2qamxfs949m.R.inc(3596);args = new String[] { "-a", "-b", "value" };

        __CLR5_1_12qa2qamxfs949m.R.inc(3597);parser = new GnuParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3598);cmd = parser.parse( options, args );
        __CLR5_1_12qa2qamxfs949m.R.inc(3599);assertEquals( cmd.getOptionValue( 'b' ), "value" );
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test12210() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3600);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1qlb1dn2s0();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test12210",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3600,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1qlb1dn2s0() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3600);
        // create the main options object which will handle the first parameter
        __CLR5_1_12qa2qamxfs949m.R.inc(3601);Options mainOptions = new Options();
        // There can be 2 main exclusive options:  -exec|-rep

        // Therefore, place them in an option group

        __CLR5_1_12qa2qamxfs949m.R.inc(3602);String[] argv = new String[] { "-exec", "-exec_opt1", "-exec_opt2" };
        __CLR5_1_12qa2qamxfs949m.R.inc(3603);OptionGroup grp = new OptionGroup();

        __CLR5_1_12qa2qamxfs949m.R.inc(3604);grp.addOption(new Option("exec",false,"description for this option"));

        __CLR5_1_12qa2qamxfs949m.R.inc(3605);grp.addOption(new Option("rep",false,"description for this option"));

        __CLR5_1_12qa2qamxfs949m.R.inc(3606);mainOptions.addOptionGroup(grp);

        // for the exec option, there are 2 options...
        __CLR5_1_12qa2qamxfs949m.R.inc(3607);Options execOptions = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3608);execOptions.addOption("exec_opt1", false, " desc");
        __CLR5_1_12qa2qamxfs949m.R.inc(3609);execOptions.addOption("exec_opt2", false, " desc");

        // similarly, for rep there are 2 options...
        __CLR5_1_12qa2qamxfs949m.R.inc(3610);Options repOptions = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3611);repOptions.addOption("repopto", false, "desc");
        __CLR5_1_12qa2qamxfs949m.R.inc(3612);repOptions.addOption("repoptt", false, "desc");

        // create the parser
        __CLR5_1_12qa2qamxfs949m.R.inc(3613);GnuParser parser = new GnuParser();

        // finally, parse the arguments:

        // first parse the main options to see what the user has specified
        // We set stopAtNonOption to true so it does not touch the remaining
        // options
        __CLR5_1_12qa2qamxfs949m.R.inc(3614);CommandLine cmd = parser.parse(mainOptions,argv,true);
        // get the remaining options...
        __CLR5_1_12qa2qamxfs949m.R.inc(3615);argv = cmd.getArgs();

        __CLR5_1_12qa2qamxfs949m.R.inc(3616);if((((cmd.hasOption("exec"))&&(__CLR5_1_12qa2qamxfs949m.R.iget(3617)!=0|true))||(__CLR5_1_12qa2qamxfs949m.R.iget(3618)==0&false)))
        {{
            __CLR5_1_12qa2qamxfs949m.R.inc(3619);cmd = parser.parse(execOptions,argv,false);
            // process the exec_op1 and exec_opt2...
            __CLR5_1_12qa2qamxfs949m.R.inc(3620);assertTrue( cmd.hasOption("exec_opt1") );
            __CLR5_1_12qa2qamxfs949m.R.inc(3621);assertTrue( cmd.hasOption("exec_opt2") );
        }
        }else {__CLR5_1_12qa2qamxfs949m.R.inc(3622);if((((cmd.hasOption("rep"))&&(__CLR5_1_12qa2qamxfs949m.R.iget(3623)!=0|true))||(__CLR5_1_12qa2qamxfs949m.R.iget(3624)==0&false)))
        {{
            __CLR5_1_12qa2qamxfs949m.R.inc(3625);cmd = parser.parse(repOptions,argv,false);
            // process the rep_op1 and rep_opt2...
        }
        }else {{
            __CLR5_1_12qa2qamxfs949m.R.inc(3626);fail( "exec option not found" );
        }
    }}}finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test13425() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3627);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1jyiylm2sr();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13425",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3627,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1jyiylm2sr() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3627);
        __CLR5_1_12qa2qamxfs949m.R.inc(3628);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3629);Option oldpass = OptionBuilder.withLongOpt( "old-password" )
            .withDescription( "Use this option to specify the old password" )
            .hasArg()
            .create( 'o' );
        __CLR5_1_12qa2qamxfs949m.R.inc(3630);Option newpass = OptionBuilder.withLongOpt( "new-password" )
            .withDescription( "Use this option to specify the new password" )
            .hasArg()
            .create( 'n' );

        __CLR5_1_12qa2qamxfs949m.R.inc(3631);String[] args = { 
            "-o", 
            "-n", 
            "newpassword" 
        };

        __CLR5_1_12qa2qamxfs949m.R.inc(3632);options.addOption( oldpass );
        __CLR5_1_12qa2qamxfs949m.R.inc(3633);options.addOption( newpass );

        __CLR5_1_12qa2qamxfs949m.R.inc(3634);Parser parser = new PosixParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3635);try {
            __CLR5_1_12qa2qamxfs949m.R.inc(3636);parser.parse( options, args );
            __CLR5_1_12qa2qamxfs949m.R.inc(3637);fail( "MissingArgumentException not caught." );
        } catch( MissingArgumentException expected ) {
        }
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test13666() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3638);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_148yy472t2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13666",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3638,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_148yy472t2() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3638);
        __CLR5_1_12qa2qamxfs949m.R.inc(3639);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3640);Option dir = OptionBuilder.withDescription( "dir" ).hasArg().create( 'd' );
        __CLR5_1_12qa2qamxfs949m.R.inc(3641);options.addOption( dir );
        
        __CLR5_1_12qa2qamxfs949m.R.inc(3642);final PrintStream oldSystemOut = System.out;
        __CLR5_1_12qa2qamxfs949m.R.inc(3643);try
        {
            __CLR5_1_12qa2qamxfs949m.R.inc(3644);final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            __CLR5_1_12qa2qamxfs949m.R.inc(3645);final PrintStream print = new PrintStream(bytes);
            
            // capture this platform's eol symbol
            __CLR5_1_12qa2qamxfs949m.R.inc(3646);print.println();
            __CLR5_1_12qa2qamxfs949m.R.inc(3647);final String eol = bytes.toString();
            __CLR5_1_12qa2qamxfs949m.R.inc(3648);bytes.reset();
            
            __CLR5_1_12qa2qamxfs949m.R.inc(3649);System.setOut(new PrintStream(bytes));

            __CLR5_1_12qa2qamxfs949m.R.inc(3650);HelpFormatter formatter = new HelpFormatter();
            __CLR5_1_12qa2qamxfs949m.R.inc(3651);formatter.printHelp( "dir", options );

            __CLR5_1_12qa2qamxfs949m.R.inc(3652);assertEquals("usage: dir"+eol+" -d <arg>   dir"+eol,bytes.toString());
        }
        finally
        {
            __CLR5_1_12qa2qamxfs949m.R.inc(3653);System.setOut(oldSystemOut);
        }
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test13935() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3654);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1w0zn5e2ti();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test13935",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3654,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1w0zn5e2ti() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3654);
        __CLR5_1_12qa2qamxfs949m.R.inc(3655);OptionGroup directions = new OptionGroup();

        __CLR5_1_12qa2qamxfs949m.R.inc(3656);Option left = new Option( "l", "left", false, "go left" );
        __CLR5_1_12qa2qamxfs949m.R.inc(3657);Option right = new Option( "r", "right", false, "go right" );
        __CLR5_1_12qa2qamxfs949m.R.inc(3658);Option straight = new Option( "s", "straight", false, "go straight" );
        __CLR5_1_12qa2qamxfs949m.R.inc(3659);Option forward = new Option( "f", "forward", false, "go forward" );
        __CLR5_1_12qa2qamxfs949m.R.inc(3660);forward.setRequired( true );

        __CLR5_1_12qa2qamxfs949m.R.inc(3661);directions.addOption( left );
        __CLR5_1_12qa2qamxfs949m.R.inc(3662);directions.addOption( right );
        __CLR5_1_12qa2qamxfs949m.R.inc(3663);directions.setRequired( true );

        __CLR5_1_12qa2qamxfs949m.R.inc(3664);Options opts = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3665);opts.addOptionGroup( directions );
        __CLR5_1_12qa2qamxfs949m.R.inc(3666);opts.addOption( straight );

        __CLR5_1_12qa2qamxfs949m.R.inc(3667);CommandLineParser parser = new PosixParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3668);String[] args = new String[] {  };
        __CLR5_1_12qa2qamxfs949m.R.inc(3669);try {
            __CLR5_1_12qa2qamxfs949m.R.inc(3670);parser.parse(opts, args);
            __CLR5_1_12qa2qamxfs949m.R.inc(3671);fail("Expected ParseException");
        }
        catch (ParseException expected) {
        }

        __CLR5_1_12qa2qamxfs949m.R.inc(3672);args = new String[] { "-s" };
        __CLR5_1_12qa2qamxfs949m.R.inc(3673);try {
            __CLR5_1_12qa2qamxfs949m.R.inc(3674);parser.parse(opts, args);
            __CLR5_1_12qa2qamxfs949m.R.inc(3675);fail("Expected ParseException");
        }
        catch (ParseException expected) {
        }

        __CLR5_1_12qa2qamxfs949m.R.inc(3676);args = new String[] { "-s", "-l" };
        __CLR5_1_12qa2qamxfs949m.R.inc(3677);CommandLine line = parser.parse(opts, args);
        __CLR5_1_12qa2qamxfs949m.R.inc(3678);assertNotNull(line);

        __CLR5_1_12qa2qamxfs949m.R.inc(3679);opts.addOption( forward );
        __CLR5_1_12qa2qamxfs949m.R.inc(3680);args = new String[] { "-s", "-l", "-f" };
        __CLR5_1_12qa2qamxfs949m.R.inc(3681);line = parser.parse(opts, args);
        __CLR5_1_12qa2qamxfs949m.R.inc(3682);assertNotNull(line);
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test14786() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3683);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1d4j8nt2ub();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test14786",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3683,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1d4j8nt2ub() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3683);
        __CLR5_1_12qa2qamxfs949m.R.inc(3684);Option o = OptionBuilder.isRequired().withDescription("test").create("test");
        __CLR5_1_12qa2qamxfs949m.R.inc(3685);Options opts = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3686);opts.addOption(o);
        __CLR5_1_12qa2qamxfs949m.R.inc(3687);opts.addOption(o);

        __CLR5_1_12qa2qamxfs949m.R.inc(3688);CommandLineParser parser = new GnuParser();

        __CLR5_1_12qa2qamxfs949m.R.inc(3689);String[] args = new String[] { "-test" };

        __CLR5_1_12qa2qamxfs949m.R.inc(3690);CommandLine line = parser.parse( opts, args );
        __CLR5_1_12qa2qamxfs949m.R.inc(3691);assertTrue( line.hasOption( "test" ) );
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test15046() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3692);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1tuwqdf2uk();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test15046",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3692,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1tuwqdf2uk() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3692);
        __CLR5_1_12qa2qamxfs949m.R.inc(3693);CommandLineParser parser = new PosixParser();
        __CLR5_1_12qa2qamxfs949m.R.inc(3694);String[] CLI_ARGS = new String[] {"-z", "c"};

        __CLR5_1_12qa2qamxfs949m.R.inc(3695);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3696);options.addOption(new Option("z", "timezone", true, "affected option"));

        __CLR5_1_12qa2qamxfs949m.R.inc(3697);parser.parse(options, CLI_ARGS);
        
        //now add conflicting option
        __CLR5_1_12qa2qamxfs949m.R.inc(3698);options.addOption("c", "conflict", true, "conflict option");
        __CLR5_1_12qa2qamxfs949m.R.inc(3699);CommandLine line = parser.parse(options, CLI_ARGS);
        __CLR5_1_12qa2qamxfs949m.R.inc(3700);assertEquals( line.getOptionValue('z'), "c" );
        __CLR5_1_12qa2qamxfs949m.R.inc(3701);assertTrue( !line.hasOption("c") );
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

    @Test
    public void test15648() throws Exception
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3702);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1njsirv2uu();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test15648",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3702,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1njsirv2uu() throws Exception{try{__CLR5_1_12qa2qamxfs949m.R.inc(3702);
        __CLR5_1_12qa2qamxfs949m.R.inc(3703);CommandLineParser parser = new PosixParser();
        __CLR5_1_12qa2qamxfs949m.R.inc(3704);final String[] args = new String[] { "-m", "\"Two Words\"" };
        __CLR5_1_12qa2qamxfs949m.R.inc(3705);Option m = OptionBuilder.hasArgs().create("m");
        __CLR5_1_12qa2qamxfs949m.R.inc(3706);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3707);options.addOption( m );
        __CLR5_1_12qa2qamxfs949m.R.inc(3708);CommandLine line = parser.parse( options, args );
        __CLR5_1_12qa2qamxfs949m.R.inc(3709);assertEquals( "Two Words", line.getOptionValue( "m" ) );
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}
    
    @Test
    public void test31148() throws ParseException
    {__CLR5_1_12qa2qamxfs949m.R.globalSliceStart(getClass().getName(),3710);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1vjb5bg2v2();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12qa2qamxfs949m.R.rethrow($CLV_t2$);}finally{__CLR5_1_12qa2qamxfs949m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugsTest.test31148",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3710,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1vjb5bg2v2() throws ParseException{try{__CLR5_1_12qa2qamxfs949m.R.inc(3710);
        __CLR5_1_12qa2qamxfs949m.R.inc(3711);Option multiArgOption = new Option("o","option with multiple args");
        __CLR5_1_12qa2qamxfs949m.R.inc(3712);multiArgOption.setArgs(1);
        
        __CLR5_1_12qa2qamxfs949m.R.inc(3713);Options options = new Options();
        __CLR5_1_12qa2qamxfs949m.R.inc(3714);options.addOption(multiArgOption);
        
        __CLR5_1_12qa2qamxfs949m.R.inc(3715);Parser parser = new PosixParser();
        __CLR5_1_12qa2qamxfs949m.R.inc(3716);String[] args = new String[]{};
        __CLR5_1_12qa2qamxfs949m.R.inc(3717);Properties props = new Properties();
        __CLR5_1_12qa2qamxfs949m.R.inc(3718);props.setProperty("o","ovalue");
        __CLR5_1_12qa2qamxfs949m.R.inc(3719);CommandLine cl = parser.parse(options,args,props);
        
        __CLR5_1_12qa2qamxfs949m.R.inc(3720);assertTrue(cl.hasOption('o'));
        __CLR5_1_12qa2qamxfs949m.R.inc(3721);assertEquals("ovalue",cl.getOptionValue('o'));
    }finally{__CLR5_1_12qa2qamxfs949m.R.flushNeeded();}}

}
