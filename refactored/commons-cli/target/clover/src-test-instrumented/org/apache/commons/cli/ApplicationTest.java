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
import static org.junit.Assert.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.Test;

/**
 * This is a collection of tests that test real world applications command lines.
 *
 * <p>
 * The following applications are tested:
 * <ul>
 *   <li>ls</li>
 *   <li>Ant</li>
 *   <li>Groovy</li>
 *   <li>man</li>
 * </ul>
 * </p>
 */
@SuppressWarnings("deprecation") // tests some deprecated classes
public class ApplicationTest
{static class __CLR5_1_117u17umxfqco0m{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680841L,8589935092L,1670,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    @Test
    public void testLs() throws Exception {__CLR5_1_117u17umxfqco0m.R.globalSliceStart(getClass().getName(),1578);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1evwn4w17u();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_117u17umxfqco0m.R.rethrow($CLV_t2$);}finally{__CLR5_1_117u17umxfqco0m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ApplicationTest.testLs",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1578,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1evwn4w17u() throws Exception{try{__CLR5_1_117u17umxfqco0m.R.inc(1578);
        // create the command line parser
        __CLR5_1_117u17umxfqco0m.R.inc(1579);CommandLineParser parser = new PosixParser();
        __CLR5_1_117u17umxfqco0m.R.inc(1580);Options options = new Options();
        __CLR5_1_117u17umxfqco0m.R.inc(1581);options.addOption( "a", "all", false, "do not hide entries starting with ." );
        __CLR5_1_117u17umxfqco0m.R.inc(1582);options.addOption( "A", "almost-all", false, "do not list implied . and .." );
        __CLR5_1_117u17umxfqco0m.R.inc(1583);options.addOption( "b", "escape", false, "print octal escapes for nongraphic characters" );
        __CLR5_1_117u17umxfqco0m.R.inc(1584);options.addOption( OptionBuilder.withLongOpt( "block-size" )
                                        .withDescription( "use SIZE-byte blocks" )
                                        .hasArg()
                                        .withArgName("SIZE")
                                        .create() );
        __CLR5_1_117u17umxfqco0m.R.inc(1585);options.addOption( "B", "ignore-backups", false, "do not list implied entried ending with ~");
        __CLR5_1_117u17umxfqco0m.R.inc(1586);options.addOption( "c", false, "with -lt: sort by, and show, ctime (time of last modification of file status information) with -l:show ctime and sort by name otherwise: sort by ctime" );
        __CLR5_1_117u17umxfqco0m.R.inc(1587);options.addOption( "C", false, "list entries by columns" );

        __CLR5_1_117u17umxfqco0m.R.inc(1588);String[] args = new String[]{ "--block-size=10" };

        __CLR5_1_117u17umxfqco0m.R.inc(1589);CommandLine line = parser.parse( options, args );
        __CLR5_1_117u17umxfqco0m.R.inc(1590);assertTrue( line.hasOption( "block-size" ) );
        __CLR5_1_117u17umxfqco0m.R.inc(1591);assertEquals( line.getOptionValue( "block-size" ), "10" );
    }finally{__CLR5_1_117u17umxfqco0m.R.flushNeeded();}}

    /**
     * Ant test
     */
    @Test
    public void testAnt() throws Exception {__CLR5_1_117u17umxfqco0m.R.globalSliceStart(getClass().getName(),1592);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1puxg9o188();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_117u17umxfqco0m.R.rethrow($CLV_t2$);}finally{__CLR5_1_117u17umxfqco0m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ApplicationTest.testAnt",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1592,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1puxg9o188() throws Exception{try{__CLR5_1_117u17umxfqco0m.R.inc(1592);
        // use the GNU parser
        __CLR5_1_117u17umxfqco0m.R.inc(1593);CommandLineParser parser = new GnuParser( );
        __CLR5_1_117u17umxfqco0m.R.inc(1594);Options options = new Options();
        __CLR5_1_117u17umxfqco0m.R.inc(1595);options.addOption( "help", false, "print this message" );
        __CLR5_1_117u17umxfqco0m.R.inc(1596);options.addOption( "projecthelp", false, "print project help information" );
        __CLR5_1_117u17umxfqco0m.R.inc(1597);options.addOption( "version", false, "print the version information and exit" );
        __CLR5_1_117u17umxfqco0m.R.inc(1598);options.addOption( "quiet", false, "be extra quiet" );
        __CLR5_1_117u17umxfqco0m.R.inc(1599);options.addOption( "verbose", false, "be extra verbose" );
        __CLR5_1_117u17umxfqco0m.R.inc(1600);options.addOption( "debug", false, "print debug information" );
        __CLR5_1_117u17umxfqco0m.R.inc(1601);options.addOption( "logfile", true, "use given file for log" );
        __CLR5_1_117u17umxfqco0m.R.inc(1602);options.addOption( "logger", true, "the class which is to perform the logging" );
        __CLR5_1_117u17umxfqco0m.R.inc(1603);options.addOption( "listener", true, "add an instance of a class as a project listener" );
        __CLR5_1_117u17umxfqco0m.R.inc(1604);options.addOption( "buildfile", true, "use given buildfile" );
        __CLR5_1_117u17umxfqco0m.R.inc(1605);options.addOption( OptionBuilder.withDescription( "use value for given property" )
                                        .hasArgs()
                                        .withValueSeparator()
                                        .create( 'D' ) );
                           //, null, true, , false, true );
        __CLR5_1_117u17umxfqco0m.R.inc(1606);options.addOption( "find", true, "search for buildfile towards the root of the filesystem and use it" );

        __CLR5_1_117u17umxfqco0m.R.inc(1607);String[] args = new String[]{ "-buildfile", "mybuild.xml",
            "-Dproperty=value", "-Dproperty1=value1",
            "-projecthelp" };

        __CLR5_1_117u17umxfqco0m.R.inc(1608);CommandLine line = parser.parse( options, args );

        // check multiple values
        __CLR5_1_117u17umxfqco0m.R.inc(1609);String[] opts = line.getOptionValues( "D" );
        __CLR5_1_117u17umxfqco0m.R.inc(1610);assertEquals( "property", opts[0] );
        __CLR5_1_117u17umxfqco0m.R.inc(1611);assertEquals( "value", opts[1] );
        __CLR5_1_117u17umxfqco0m.R.inc(1612);assertEquals( "property1", opts[2] );
        __CLR5_1_117u17umxfqco0m.R.inc(1613);assertEquals( "value1", opts[3] );

        // check single value
        __CLR5_1_117u17umxfqco0m.R.inc(1614);assertEquals( line.getOptionValue( "buildfile"), "mybuild.xml" );

        // check option
        __CLR5_1_117u17umxfqco0m.R.inc(1615);assertTrue( line.hasOption( "projecthelp") );
    }finally{__CLR5_1_117u17umxfqco0m.R.flushNeeded();}}

    @Test
    public void testGroovy() throws Exception {__CLR5_1_117u17umxfqco0m.R.globalSliceStart(getClass().getName(),1616);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1p1baex18w();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_117u17umxfqco0m.R.rethrow($CLV_t2$);}finally{__CLR5_1_117u17umxfqco0m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ApplicationTest.testGroovy",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1616,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1p1baex18w() throws Exception{try{__CLR5_1_117u17umxfqco0m.R.inc(1616);
        __CLR5_1_117u17umxfqco0m.R.inc(1617);Options options = new Options();

        __CLR5_1_117u17umxfqco0m.R.inc(1618);options.addOption(
            OptionBuilder.withLongOpt("define").
                withDescription("define a system property").
                hasArg(true).
                withArgName("name=value").
                create('D'));
        __CLR5_1_117u17umxfqco0m.R.inc(1619);options.addOption(
            OptionBuilder.hasArg(false)
            .withDescription("usage information")
            .withLongOpt("help")
            .create('h'));
        __CLR5_1_117u17umxfqco0m.R.inc(1620);options.addOption(
            OptionBuilder.hasArg(false)
            .withDescription("debug mode will print out full stack traces")
            .withLongOpt("debug")
            .create('d'));
        __CLR5_1_117u17umxfqco0m.R.inc(1621);options.addOption(
            OptionBuilder.hasArg(false)
            .withDescription("display the Groovy and JVM versions")
            .withLongOpt("version")
            .create('v'));
        __CLR5_1_117u17umxfqco0m.R.inc(1622);options.addOption(
            OptionBuilder.withArgName("charset")
            .hasArg()
            .withDescription("specify the encoding of the files")
            .withLongOpt("encoding")
            .create('c'));
        __CLR5_1_117u17umxfqco0m.R.inc(1623);options.addOption(
            OptionBuilder.withArgName("script")
            .hasArg()
            .withDescription("specify a command line script")
            .create('e'));
        __CLR5_1_117u17umxfqco0m.R.inc(1624);options.addOption(
            OptionBuilder.withArgName("extension")
            .hasOptionalArg()
            .withDescription("modify files in place; create backup if extension is given (e.g. \'.bak\')")
            .create('i'));
        __CLR5_1_117u17umxfqco0m.R.inc(1625);options.addOption(
            OptionBuilder.hasArg(false)
            .withDescription("process files line by line using implicit 'line' variable")
            .create('n'));
        __CLR5_1_117u17umxfqco0m.R.inc(1626);options.addOption(
            OptionBuilder.hasArg(false)
            .withDescription("process files line by line and print result (see also -n)")
            .create('p'));
        __CLR5_1_117u17umxfqco0m.R.inc(1627);options.addOption(
            OptionBuilder.withArgName("port")
            .hasOptionalArg()
            .withDescription("listen on a port and process inbound lines")
            .create('l'));
        __CLR5_1_117u17umxfqco0m.R.inc(1628);options.addOption(
            OptionBuilder.withArgName("splitPattern")
            .hasOptionalArg()
            .withDescription("split lines using splitPattern (default '\\s') using implicit 'split' variable")
            .withLongOpt("autosplit")
            .create('a'));

        __CLR5_1_117u17umxfqco0m.R.inc(1629);Parser parser = new PosixParser();
        __CLR5_1_117u17umxfqco0m.R.inc(1630);CommandLine line = parser.parse(options, new String[] { "-e", "println 'hello'" }, true);

        __CLR5_1_117u17umxfqco0m.R.inc(1631);assertTrue(line.hasOption('e'));
        __CLR5_1_117u17umxfqco0m.R.inc(1632);assertEquals("println 'hello'", line.getOptionValue('e'));
    }finally{__CLR5_1_117u17umxfqco0m.R.flushNeeded();}}

    /**
     * author Slawek Zachcial
     */
    @Test
    public void testMan()
    {__CLR5_1_117u17umxfqco0m.R.globalSliceStart(getClass().getName(),1633);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1kl7xyn19d();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_117u17umxfqco0m.R.rethrow($CLV_t2$);}finally{__CLR5_1_117u17umxfqco0m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ApplicationTest.testMan",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1633,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1kl7xyn19d(){try{__CLR5_1_117u17umxfqco0m.R.inc(1633);
        __CLR5_1_117u17umxfqco0m.R.inc(1634);String cmdLine =
                "man [-c|-f|-k|-w|-tZT device] [-adlhu7V] [-Mpath] [-Ppager] [-Slist] " +
                        "[-msystem] [-pstring] [-Llocale] [-eextension] [section] page ...";
        __CLR5_1_117u17umxfqco0m.R.inc(1635);Options options = new Options().
                addOption("a", "all", false, "find all matching manual pages.").
                addOption("d", "debug", false, "emit debugging messages.").
                addOption("e", "extension", false, "limit search to extension type 'extension'.").
                addOption("f", "whatis", false, "equivalent to whatis.").
                addOption("k", "apropos", false, "equivalent to apropos.").
                addOption("w", "location", false, "print physical location of man page(s).").
                addOption("l", "local-file", false, "interpret 'page' argument(s) as local filename(s)").
                addOption("u", "update", false, "force a cache consistency check.").
                //FIXME - should generate -r,--prompt string
                addOption("r", "prompt", true, "provide 'less' pager with prompt.").
                addOption("c", "catman", false, "used by catman to reformat out of date cat pages.").
                addOption("7", "ascii", false, "display ASCII translation or certain latin1 chars.").
                addOption("t", "troff", false, "use troff format pages.").
                //FIXME - should generate -T,--troff-device device
                addOption("T", "troff-device", true, "use groff with selected device.").
                addOption("Z", "ditroff", false, "use groff with selected device.").
                addOption("D", "default", false, "reset all options to their default values.").
                //FIXME - should generate -M,--manpath path
                addOption("M", "manpath", true, "set search path for manual pages to 'path'.").
                //FIXME - should generate -P,--pager pager
                addOption("P", "pager", true, "use program 'pager' to display output.").
                //FIXME - should generate -S,--sections list
                addOption("S", "sections", true, "use colon separated section list.").
                //FIXME - should generate -m,--systems system
                addOption("m", "systems", true, "search for man pages from other unix system(s).").
                //FIXME - should generate -L,--locale locale
                addOption("L", "locale", true, "define the locale for this particular man search.").
                //FIXME - should generate -p,--preprocessor string
                addOption("p", "preprocessor", true, "string indicates which preprocessor to run.\n" +
                         " e - [n]eqn  p - pic     t - tbl\n" +
                         " g - grap    r - refer   v - vgrind").
                addOption("V", "version", false, "show version.").
                addOption("h", "help", false, "show this usage message.");

        __CLR5_1_117u17umxfqco0m.R.inc(1636);HelpFormatter hf = new HelpFormatter();
        __CLR5_1_117u17umxfqco0m.R.inc(1637);final String EOL = System.getProperty("line.separator");
        __CLR5_1_117u17umxfqco0m.R.inc(1638);StringWriter out = new StringWriter();
        __CLR5_1_117u17umxfqco0m.R.inc(1639);hf.printHelp(new PrintWriter(out), 60, cmdLine, null, options, HelpFormatter.DEFAULT_LEFT_PAD, HelpFormatter.DEFAULT_DESC_PAD, null, false);
        __CLR5_1_117u17umxfqco0m.R.inc(1640);assertEquals("usage: man [-c|-f|-k|-w|-tZT device] [-adlhu7V] [-Mpath]" + EOL +
                        "           [-Ppager] [-Slist] [-msystem] [-pstring]" + EOL +
                        "           [-Llocale] [-eextension] [section] page ..." + EOL +
                        " -7,--ascii                display ASCII translation or" + EOL +
                        "                           certain latin1 chars." + EOL +
                        " -a,--all                  find all matching manual pages." + EOL +
                        " -c,--catman               used by catman to reformat out of" + EOL +
                        "                           date cat pages." + EOL +
                        " -d,--debug                emit debugging messages." + EOL +
                        " -D,--default              reset all options to their" + EOL +
                        "                           default values." + EOL +
                        " -e,--extension            limit search to extension type" + EOL +
                        "                           'extension'." + EOL +
                        " -f,--whatis               equivalent to whatis." + EOL +
                        " -h,--help                 show this usage message." + EOL +
                        " -k,--apropos              equivalent to apropos." + EOL +
                        " -l,--local-file           interpret 'page' argument(s) as" + EOL +
                        "                           local filename(s)" + EOL +
                        " -L,--locale <arg>         define the locale for this" + EOL +
                        "                           particular man search." + EOL +
                        " -M,--manpath <arg>        set search path for manual pages" + EOL +
                        "                           to 'path'." + EOL +
                        " -m,--systems <arg>        search for man pages from other" + EOL +
                        "                           unix system(s)." + EOL +
                        " -P,--pager <arg>          use program 'pager' to display" + EOL +
                        "                           output." + EOL +
                        " -p,--preprocessor <arg>   string indicates which" + EOL +
                        "                           preprocessor to run." + EOL +
                        "                           e - [n]eqn  p - pic     t - tbl" + EOL +
                        "                           g - grap    r - refer   v -" + EOL +
                        "                           vgrind" + EOL +
                        " -r,--prompt <arg>         provide 'less' pager with prompt." + EOL +
                        " -S,--sections <arg>       use colon separated section list." + EOL +
                        " -t,--troff                use troff format pages." + EOL +
                        " -T,--troff-device <arg>   use groff with selected device." + EOL +
                        " -u,--update               force a cache consistency check." + EOL +
                        " -V,--version              show version." + EOL +
                        " -w,--location             print physical location of man" + EOL +
                        "                           page(s)." + EOL +
                        " -Z,--ditroff              use groff with selected device." + EOL,
                out.toString());
    }finally{__CLR5_1_117u17umxfqco0m.R.flushNeeded();}}


    /**
     * Real world test with long and short options.
     */
    @Test
    public void testNLT() throws Exception {__CLR5_1_117u17umxfqco0m.R.globalSliceStart(getClass().getName(),1641);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1k6howb19l();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_117u17umxfqco0m.R.rethrow($CLV_t2$);}finally{__CLR5_1_117u17umxfqco0m.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.ApplicationTest.testNLT",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),1641,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1k6howb19l() throws Exception{try{__CLR5_1_117u17umxfqco0m.R.inc(1641);
        __CLR5_1_117u17umxfqco0m.R.inc(1642);Option help = new Option("h", "help", false, "print this message");
        __CLR5_1_117u17umxfqco0m.R.inc(1643);Option version = new Option("v", "version", false, "print version information");
        __CLR5_1_117u17umxfqco0m.R.inc(1644);Option newRun = new Option("n", "new", false, "Create NLT cache entries only for new items");
        __CLR5_1_117u17umxfqco0m.R.inc(1645);Option trackerRun = new Option("t", "tracker", false, "Create NLT cache entries only for tracker items");

        __CLR5_1_117u17umxfqco0m.R.inc(1646);Option timeLimit = OptionBuilder.withLongOpt("limit").hasArg()
                                        .withValueSeparator()
                                        .withDescription("Set time limit for execution, in minutes")
                                        .create("l");

        __CLR5_1_117u17umxfqco0m.R.inc(1647);Option age = OptionBuilder.withLongOpt("age").hasArg()
                                  .withValueSeparator()
                                  .withDescription("Age (in days) of cache item before being recomputed")
                                  .create("a");

        __CLR5_1_117u17umxfqco0m.R.inc(1648);Option server = OptionBuilder.withLongOpt("server").hasArg()
                                     .withValueSeparator()
                                     .withDescription("The NLT server address")
                                     .create("s");

        __CLR5_1_117u17umxfqco0m.R.inc(1649);Option numResults = OptionBuilder.withLongOpt("results").hasArg()
                                         .withValueSeparator()
                                         .withDescription("Number of results per item")
                                         .create("r");

        __CLR5_1_117u17umxfqco0m.R.inc(1650);Option configFile = OptionBuilder.withLongOpt("file").hasArg()
                                         .withValueSeparator()
                                         .withDescription("Use the specified configuration file")
                                         .create();

        __CLR5_1_117u17umxfqco0m.R.inc(1651);Options options = new Options();
        __CLR5_1_117u17umxfqco0m.R.inc(1652);options.addOption(help);
        __CLR5_1_117u17umxfqco0m.R.inc(1653);options.addOption(version);
        __CLR5_1_117u17umxfqco0m.R.inc(1654);options.addOption(newRun);
        __CLR5_1_117u17umxfqco0m.R.inc(1655);options.addOption(trackerRun);
        __CLR5_1_117u17umxfqco0m.R.inc(1656);options.addOption(timeLimit);
        __CLR5_1_117u17umxfqco0m.R.inc(1657);options.addOption(age);
        __CLR5_1_117u17umxfqco0m.R.inc(1658);options.addOption(server);
        __CLR5_1_117u17umxfqco0m.R.inc(1659);options.addOption(numResults);
        __CLR5_1_117u17umxfqco0m.R.inc(1660);options.addOption(configFile);

        // create the command line parser
        __CLR5_1_117u17umxfqco0m.R.inc(1661);CommandLineParser parser = new PosixParser();

        __CLR5_1_117u17umxfqco0m.R.inc(1662);String[] args = new String[] {
                "-v",
                "-l",
                "10",
                "-age",
                "5",
                "-file",
                "filename"
            };

        __CLR5_1_117u17umxfqco0m.R.inc(1663);CommandLine line = parser.parse(options, args);
        __CLR5_1_117u17umxfqco0m.R.inc(1664);assertTrue(line.hasOption("v"));
        __CLR5_1_117u17umxfqco0m.R.inc(1665);assertEquals(line.getOptionValue("l"), "10");
        __CLR5_1_117u17umxfqco0m.R.inc(1666);assertEquals(line.getOptionValue("limit"), "10");
        __CLR5_1_117u17umxfqco0m.R.inc(1667);assertEquals(line.getOptionValue("a"), "5");
        __CLR5_1_117u17umxfqco0m.R.inc(1668);assertEquals(line.getOptionValue("age"), "5");
        __CLR5_1_117u17umxfqco0m.R.inc(1669);assertEquals(line.getOptionValue("file"), "filename");
    }finally{__CLR5_1_117u17umxfqco0m.R.flushNeeded();}}
}
