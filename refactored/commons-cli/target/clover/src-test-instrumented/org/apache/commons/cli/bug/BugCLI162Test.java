/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ *//*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.cli.bug;

import static org.junit.Assert.assertEquals;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.ParameterMetaData;
import java.sql.Types;

import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.junit.Before;
import org.junit.Test;

public class BugCLI162Test
{static class __CLR5_1_12k82k8mxfs9487{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799874221L,8589935092L,3424,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** Constant for the line separator.*/
    private static final String CR = System.getProperty("line.separator");
    
    private HelpFormatter formatter;
    private StringWriter sw;

    @Before
    public void setUp() throws Exception
    {try{__CLR5_1_12k82k8mxfs9487.R.inc(3320);
        __CLR5_1_12k82k8mxfs9487.R.inc(3321);formatter = new HelpFormatter();
        __CLR5_1_12k82k8mxfs9487.R.inc(3322);sw = new StringWriter();
    }finally{__CLR5_1_12k82k8mxfs9487.R.flushNeeded();}}

    @Test
    public void testInfiniteLoop() {__CLR5_1_12k82k8mxfs9487.R.globalSliceStart(getClass().getName(),3323);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1lq3tsh2kb();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12k82k8mxfs9487.R.rethrow($CLV_t2$);}finally{__CLR5_1_12k82k8mxfs9487.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI162Test.testInfiniteLoop",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3323,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1lq3tsh2kb(){try{__CLR5_1_12k82k8mxfs9487.R.inc(3323);
        __CLR5_1_12k82k8mxfs9487.R.inc(3324);Options options = new Options();
        __CLR5_1_12k82k8mxfs9487.R.inc(3325);options.addOption("h", "help", false, "This is a looooong description");
        // used to hang & crash
        __CLR5_1_12k82k8mxfs9487.R.inc(3326);formatter.printHelp(new PrintWriter(sw), 20, "app", null, options, HelpFormatter.DEFAULT_LEFT_PAD, HelpFormatter.DEFAULT_DESC_PAD, null);

        __CLR5_1_12k82k8mxfs9487.R.inc(3327);String expected = "usage: app" + CR +
                " -h,--help   This is" + CR +
                "             a" + CR +
                "             looooon" + CR +
                "             g" + CR +
                "             descrip" + CR +
                "             tion" + CR;
        __CLR5_1_12k82k8mxfs9487.R.inc(3328);assertEquals(expected, sw.toString());
    }finally{__CLR5_1_12k82k8mxfs9487.R.flushNeeded();}}

    @Test
    public void testPrintHelpLongLines() {__CLR5_1_12k82k8mxfs9487.R.globalSliceStart(getClass().getName(),3329);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1np4ioe2kh();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12k82k8mxfs9487.R.rethrow($CLV_t2$);}finally{__CLR5_1_12k82k8mxfs9487.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI162Test.testPrintHelpLongLines",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3329,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1np4ioe2kh(){try{__CLR5_1_12k82k8mxfs9487.R.inc(3329);
        // Constants used for options
        __CLR5_1_12k82k8mxfs9487.R.inc(3330);final String OPT = "-";

        __CLR5_1_12k82k8mxfs9487.R.inc(3331);final String OPT_COLUMN_NAMES = "l";

        __CLR5_1_12k82k8mxfs9487.R.inc(3332);final String OPT_CONNECTION = "c";

        __CLR5_1_12k82k8mxfs9487.R.inc(3333);final String OPT_DESCRIPTION = "e";

        __CLR5_1_12k82k8mxfs9487.R.inc(3334);final String OPT_DRIVER = "d";

        __CLR5_1_12k82k8mxfs9487.R.inc(3335);final String OPT_DRIVER_INFO = "n";

        __CLR5_1_12k82k8mxfs9487.R.inc(3336);final String OPT_FILE_BINDING = "b";

        __CLR5_1_12k82k8mxfs9487.R.inc(3337);final String OPT_FILE_JDBC = "j";

        __CLR5_1_12k82k8mxfs9487.R.inc(3338);final String OPT_FILE_SFMD = "f";

        __CLR5_1_12k82k8mxfs9487.R.inc(3339);final String OPT_HELP = "h";

        __CLR5_1_12k82k8mxfs9487.R.inc(3340);final String OPT_HELP_ = "help";

        __CLR5_1_12k82k8mxfs9487.R.inc(3341);final String OPT_INTERACTIVE = "i";

        __CLR5_1_12k82k8mxfs9487.R.inc(3342);final String OPT_JDBC_TO_SFMD = "2";

        __CLR5_1_12k82k8mxfs9487.R.inc(3343);final String OPT_JDBC_TO_SFMD_L = "jdbc2sfmd";

        __CLR5_1_12k82k8mxfs9487.R.inc(3344);final String OPT_METADATA = "m";

        __CLR5_1_12k82k8mxfs9487.R.inc(3345);final String OPT_PARAM_MODES_INT = "o";

        __CLR5_1_12k82k8mxfs9487.R.inc(3346);final String OPT_PARAM_MODES_NAME = "O";

        __CLR5_1_12k82k8mxfs9487.R.inc(3347);final String OPT_PARAM_NAMES = "a";

        __CLR5_1_12k82k8mxfs9487.R.inc(3348);final String OPT_PARAM_TYPES_INT = "y";

        __CLR5_1_12k82k8mxfs9487.R.inc(3349);final String OPT_PARAM_TYPES_NAME = "Y";

        __CLR5_1_12k82k8mxfs9487.R.inc(3350);final String OPT_PASSWORD = "p";

        __CLR5_1_12k82k8mxfs9487.R.inc(3351);final String OPT_PASSWORD_L = "password";

        __CLR5_1_12k82k8mxfs9487.R.inc(3352);final String OPT_SQL = "s";

        __CLR5_1_12k82k8mxfs9487.R.inc(3353);final String OPT_SQL_L = "sql";

        __CLR5_1_12k82k8mxfs9487.R.inc(3354);final String OPT_SQL_SPLIT_DEFAULT = "###";

        __CLR5_1_12k82k8mxfs9487.R.inc(3355);final String OPT_SQL_SPLIT_L = "splitSql";

        __CLR5_1_12k82k8mxfs9487.R.inc(3356);final String OPT_STACK_TRACE = "t";

        __CLR5_1_12k82k8mxfs9487.R.inc(3357);final String OPT_TIMING = "g";

        __CLR5_1_12k82k8mxfs9487.R.inc(3358);final String OPT_TRIM_L = "trim";

        __CLR5_1_12k82k8mxfs9487.R.inc(3359);final String OPT_USER = "u";

        __CLR5_1_12k82k8mxfs9487.R.inc(3360);final String OPT_WRITE_TO_FILE = "w";

        __CLR5_1_12k82k8mxfs9487.R.inc(3361);final String _PMODE_IN = "IN";

        __CLR5_1_12k82k8mxfs9487.R.inc(3362);final String _PMODE_INOUT = "INOUT";

        __CLR5_1_12k82k8mxfs9487.R.inc(3363);final String _PMODE_OUT = "OUT";

        __CLR5_1_12k82k8mxfs9487.R.inc(3364);final String _PMODE_UNK = "Unknown";

        __CLR5_1_12k82k8mxfs9487.R.inc(3365);final String PMODES = _PMODE_IN + ", " + _PMODE_INOUT + ", " + _PMODE_OUT + ", " + _PMODE_UNK;

        // Options build
        __CLR5_1_12k82k8mxfs9487.R.inc(3366);Options commandLineOptions;
        __CLR5_1_12k82k8mxfs9487.R.inc(3367);commandLineOptions = new Options();
        __CLR5_1_12k82k8mxfs9487.R.inc(3368);commandLineOptions.addOption(OPT_HELP, OPT_HELP_, false, "Prints help and quits");
        __CLR5_1_12k82k8mxfs9487.R.inc(3369);commandLineOptions.addOption(OPT_DRIVER, "driver", true, "JDBC driver class name");
        __CLR5_1_12k82k8mxfs9487.R.inc(3370);commandLineOptions.addOption(OPT_DRIVER_INFO, "info", false, "Prints driver information and properties. If "
            + OPT
            + OPT_CONNECTION
            + " is not specified, all drivers on the classpath are displayed.");
        __CLR5_1_12k82k8mxfs9487.R.inc(3371);commandLineOptions.addOption(OPT_CONNECTION, "url", true, "Connection URL");
        __CLR5_1_12k82k8mxfs9487.R.inc(3372);commandLineOptions.addOption(OPT_USER, "user", true, "A database user name");
        __CLR5_1_12k82k8mxfs9487.R.inc(3373);commandLineOptions
                .addOption(
                        OPT_PASSWORD,
                        OPT_PASSWORD_L,
                        true,
                        "The database password for the user specified with the "
                            + OPT
                            + OPT_USER
                            + " option. You can obfuscate the password with org.mortbay.jetty.security.Password, see http://docs.codehaus.org/display/JETTY/Securing+Passwords");
        __CLR5_1_12k82k8mxfs9487.R.inc(3374);commandLineOptions.addOption(OPT_SQL, OPT_SQL_L, true, "Runs SQL or {call stored_procedure(?, ?)} or {?=call function(?, ?)}");
        __CLR5_1_12k82k8mxfs9487.R.inc(3375);commandLineOptions.addOption(OPT_FILE_SFMD, "sfmd", true, "Writes a SFMD file for the given SQL");
        __CLR5_1_12k82k8mxfs9487.R.inc(3376);commandLineOptions.addOption(OPT_FILE_BINDING, "jdbc", true, "Writes a JDBC binding node file for the given SQL");
        __CLR5_1_12k82k8mxfs9487.R.inc(3377);commandLineOptions.addOption(OPT_FILE_JDBC, "node", true, "Writes a JDBC node file for the given SQL (internal debugging)");
        __CLR5_1_12k82k8mxfs9487.R.inc(3378);commandLineOptions.addOption(OPT_WRITE_TO_FILE, "outfile", true, "Writes the SQL output to the given file");
        __CLR5_1_12k82k8mxfs9487.R.inc(3379);commandLineOptions.addOption(OPT_DESCRIPTION, "description", true,
                "SFMD description. A default description is used if omited. Example: " + OPT + OPT_DESCRIPTION + " \"Runs such and such\"");
        __CLR5_1_12k82k8mxfs9487.R.inc(3380);commandLineOptions.addOption(OPT_INTERACTIVE, "interactive", false,
                "Runs in interactive mode, reading and writing from the console, 'go' or '/' sends a statement");
        __CLR5_1_12k82k8mxfs9487.R.inc(3381);commandLineOptions.addOption(OPT_TIMING, "printTiming", false, "Prints timing information");
        __CLR5_1_12k82k8mxfs9487.R.inc(3382);commandLineOptions.addOption(OPT_METADATA, "printMetaData", false, "Prints metadata information");
        __CLR5_1_12k82k8mxfs9487.R.inc(3383);commandLineOptions.addOption(OPT_STACK_TRACE, "printStack", false, "Prints stack traces on errors");
        __CLR5_1_12k82k8mxfs9487.R.inc(3384);Option option = new Option(OPT_COLUMN_NAMES, "columnNames", true, "Column XML names; default names column labels. Example: "
            + OPT
            + OPT_COLUMN_NAMES
            + " \"cname1 cname2\"");
        __CLR5_1_12k82k8mxfs9487.R.inc(3385);commandLineOptions.addOption(option);
        __CLR5_1_12k82k8mxfs9487.R.inc(3386);option = new Option(OPT_PARAM_NAMES, "paramNames", true, "Parameter XML names; default names are param1, param2, etc. Example: "
            + OPT
            + OPT_PARAM_NAMES
            + " \"pname1 pname2\"");
        __CLR5_1_12k82k8mxfs9487.R.inc(3387);commandLineOptions.addOption(option);
        //
        __CLR5_1_12k82k8mxfs9487.R.inc(3388);OptionGroup pOutTypesOptionGroup = new OptionGroup();
        __CLR5_1_12k82k8mxfs9487.R.inc(3389);String pOutTypesOptionGroupDoc = OPT + OPT_PARAM_TYPES_INT + " and " + OPT + OPT_PARAM_TYPES_NAME + " are mutually exclusive.";
        __CLR5_1_12k82k8mxfs9487.R.inc(3390);final String typesClassName = Types.class.getName();
        __CLR5_1_12k82k8mxfs9487.R.inc(3391);option = new Option(OPT_PARAM_TYPES_INT, "paramTypes", true, "Parameter types from "
            + typesClassName
            + ". "
            + pOutTypesOptionGroupDoc
            + " Example: "
            + OPT
            + OPT_PARAM_TYPES_INT
            + " \"-10 12\"");
        __CLR5_1_12k82k8mxfs9487.R.inc(3392);commandLineOptions.addOption(option);
        __CLR5_1_12k82k8mxfs9487.R.inc(3393);option = new Option(OPT_PARAM_TYPES_NAME, "paramTypeNames", true, "Parameter "
            + typesClassName
            + " names. "
            + pOutTypesOptionGroupDoc
            + " Example: "
            + OPT
            + OPT_PARAM_TYPES_NAME
            + " \"CURSOR VARCHAR\"");
        __CLR5_1_12k82k8mxfs9487.R.inc(3394);commandLineOptions.addOption(option);
        __CLR5_1_12k82k8mxfs9487.R.inc(3395);commandLineOptions.addOptionGroup(pOutTypesOptionGroup);
        //
        __CLR5_1_12k82k8mxfs9487.R.inc(3396);OptionGroup modesOptionGroup = new OptionGroup();
        __CLR5_1_12k82k8mxfs9487.R.inc(3397);String modesOptionGroupDoc = OPT + OPT_PARAM_MODES_INT + " and " + OPT + OPT_PARAM_MODES_NAME + " are mutually exclusive.";
        __CLR5_1_12k82k8mxfs9487.R.inc(3398);option = new Option(OPT_PARAM_MODES_INT, "paramModes", true, "Parameters modes ("
            + ParameterMetaData.parameterModeIn
            + "=IN, "
            + ParameterMetaData.parameterModeInOut
            + "=INOUT, "
            + ParameterMetaData.parameterModeOut
            + "=OUT, "
            + ParameterMetaData.parameterModeUnknown
            + "=Unknown"
            + "). "
            + modesOptionGroupDoc
            + " Example for 2 parameters, OUT and IN: "
            + OPT
            + OPT_PARAM_MODES_INT
            + " \""
            + ParameterMetaData.parameterModeOut
            + " "
            + ParameterMetaData.parameterModeIn
            + "\"");
        __CLR5_1_12k82k8mxfs9487.R.inc(3399);modesOptionGroup.addOption(option);
        __CLR5_1_12k82k8mxfs9487.R.inc(3400);option = new Option(OPT_PARAM_MODES_NAME, "paramModeNames", true, "Parameters mode names ("
            + PMODES
            + "). "
            + modesOptionGroupDoc
            + " Example for 2 parameters, OUT and IN: "
            + OPT
            + OPT_PARAM_MODES_NAME
            + " \""
            + _PMODE_OUT
            + " "
            + _PMODE_IN
            + "\"");
        __CLR5_1_12k82k8mxfs9487.R.inc(3401);modesOptionGroup.addOption(option);
        __CLR5_1_12k82k8mxfs9487.R.inc(3402);commandLineOptions.addOptionGroup(modesOptionGroup);
        __CLR5_1_12k82k8mxfs9487.R.inc(3403);option = new Option(null, OPT_TRIM_L, true,
                "Trims leading and trailing spaces from all column values. Column XML names can be optionally specified to set which columns to trim.");
        __CLR5_1_12k82k8mxfs9487.R.inc(3404);option.setOptionalArg(true);
        __CLR5_1_12k82k8mxfs9487.R.inc(3405);commandLineOptions.addOption(option);
        __CLR5_1_12k82k8mxfs9487.R.inc(3406);option = new Option(OPT_JDBC_TO_SFMD, OPT_JDBC_TO_SFMD_L, true,
                "Converts the JDBC file in the first argument to an SMFD file specified in the second argument.");
        __CLR5_1_12k82k8mxfs9487.R.inc(3407);option.setArgs(2);
        __CLR5_1_12k82k8mxfs9487.R.inc(3408);commandLineOptions.addOption(option);

        __CLR5_1_12k82k8mxfs9487.R.inc(3409);formatter.printHelp(new PrintWriter(sw), HelpFormatter.DEFAULT_WIDTH, this.getClass().getName(), null, commandLineOptions, HelpFormatter.DEFAULT_LEFT_PAD, HelpFormatter.DEFAULT_DESC_PAD, null);
        __CLR5_1_12k82k8mxfs9487.R.inc(3410);String expected = "usage: org.apache.commons.cli.bug.BugCLI162Test" + CR +
                " -2,--jdbc2sfmd <arg>        Converts the JDBC file in the first argument" + CR +
                "                             to an SMFD file specified in the second" + CR +
                "                             argument." + CR +
                " -a,--paramNames <arg>       Parameter XML names; default names are" + CR +
                "                             param1, param2, etc. Example: -a \"pname1" + CR +
                "                             pname2\"" + CR +
                " -b,--jdbc <arg>             Writes a JDBC binding node file for the given" + CR +
                "                             SQL" + CR +
                " -c,--url <arg>              Connection URL" + CR +
                " -d,--driver <arg>           JDBC driver class name" + CR +
                " -e,--description <arg>      SFMD description. A default description is" + CR +
                "                             used if omited. Example: -e \"Runs such and" + CR +
                "                             such\"" + CR +
                " -f,--sfmd <arg>             Writes a SFMD file for the given SQL" + CR +
                " -g,--printTiming            Prints timing information" + CR +
                " -h,--help                   Prints help and quits" + CR +
                " -i,--interactive            Runs in interactive mode, reading and writing" + CR +
                "                             from the console, 'go' or '/' sends a" + CR +
                "                             statement" + CR +
                " -j,--node <arg>             Writes a JDBC node file for the given SQL" + CR +
                "                             (internal debugging)" + CR +
                " -l,--columnNames <arg>      Column XML names; default names column" + CR +
                "                             labels. Example: -l \"cname1 cname2\"" + CR +
                " -m,--printMetaData          Prints metadata information" + CR +
                " -n,--info                   Prints driver information and properties. If" + CR +
                "                             -c is not specified, all drivers on the" + CR +
                "                             classpath are displayed." + CR +
                " -o,--paramModes <arg>       Parameters modes (1=IN, 2=INOUT, 4=OUT," + CR +
                "                             0=Unknown). -o and -O are mutually exclusive." + CR +
                "                             Example for 2 parameters, OUT and IN: -o \"4" + CR +
                "                             1\"" + CR +
                " -O,--paramModeNames <arg>   Parameters mode names (IN, INOUT, OUT," + CR +
                "                             Unknown). -o and -O are mutually exclusive." + CR +
                "                             Example for 2 parameters, OUT and IN: -O \"OUT" + CR +
                "                             IN\"" + CR +
                " -p,--password <arg>         The database password for the user specified" + CR +
                "                             with the -u option. You can obfuscate the" + CR +
                "                             password with" + CR +
                "                             org.mortbay.jetty.security.Password, see" + CR +
                "                             http://docs.codehaus.org/display/JETTY/Securi" + CR +
                "                             ng+Passwords" + CR +
                " -s,--sql <arg>              Runs SQL or {call stored_procedure(?, ?)} or" + CR +
                "                             {?=call function(?, ?)}" + CR +
                " -t,--printStack             Prints stack traces on errors" + CR +
                "    --trim <arg>             Trims leading and trailing spaces from all" + CR +
                "                             column values. Column XML names can be" + CR +
                "                             optionally specified to set which columns to" + CR +
                "                             trim." + CR +
                " -u,--user <arg>             A database user name" + CR +
                " -w,--outfile <arg>          Writes the SQL output to the given file" + CR +
                " -y,--paramTypes <arg>       Parameter types from java.sql.Types. -y and" + CR +
                "                             -Y are mutually exclusive. Example: -y \"-10" + CR +
                "                             12\"" + CR +
                " -Y,--paramTypeNames <arg>   Parameter java.sql.Types names. -y and -Y are" + CR +
                "                             mutually exclusive. Example: -Y \"CURSOR" + CR +
                "                             VARCHAR\"" + CR;
        __CLR5_1_12k82k8mxfs9487.R.inc(3411);assertEquals(expected, sw.toString());
    }finally{__CLR5_1_12k82k8mxfs9487.R.flushNeeded();}}

    @Test
    public void testLongLineChunking() {__CLR5_1_12k82k8mxfs9487.R.globalSliceStart(getClass().getName(),3412);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1knvw822ms();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12k82k8mxfs9487.R.rethrow($CLV_t2$);}finally{__CLR5_1_12k82k8mxfs9487.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI162Test.testLongLineChunking",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3412,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1knvw822ms(){try{__CLR5_1_12k82k8mxfs9487.R.inc(3412);
        __CLR5_1_12k82k8mxfs9487.R.inc(3413);Options options = new Options();
        __CLR5_1_12k82k8mxfs9487.R.inc(3414);options.addOption("x", "extralongarg", false,
                                     "This description has ReallyLongValuesThatAreLongerThanTheWidthOfTheColumns " +
                                     "and also other ReallyLongValuesThatAreHugerAndBiggerThanTheWidthOfTheColumnsBob, " +
                                     "yes. ");
        
        __CLR5_1_12k82k8mxfs9487.R.inc(3415);formatter.printHelp(new PrintWriter(sw), 35, this.getClass().getName(), "Header", options, 0, 5, "Footer");
        __CLR5_1_12k82k8mxfs9487.R.inc(3416);String expected = "usage:" + CR +
                          "       org.apache.commons.cli.bug.B" + CR +
                          "       ugCLI162Test" + CR +
                          "Header" + CR +
                          "-x,--extralongarg     This" + CR +
                          "                      description" + CR +
                          "                      has" + CR +
                          "                      ReallyLongVal" + CR +
                          "                      uesThatAreLon" + CR +
                          "                      gerThanTheWid" + CR +
                          "                      thOfTheColumn" + CR +
                          "                      s and also" + CR +
                          "                      other" + CR +
                          "                      ReallyLongVal" + CR +
                          "                      uesThatAreHug" + CR +
                          "                      erAndBiggerTh" + CR +
                          "                      anTheWidthOfT" + CR +
                          "                      heColumnsBob," + CR +
                          "                      yes." + CR +
                          "Footer" + CR;
        __CLR5_1_12k82k8mxfs9487.R.inc(3417);assertEquals( "Long arguments did not split as expected", expected, sw.toString() );
    }finally{__CLR5_1_12k82k8mxfs9487.R.flushNeeded();}}

    @Test
    public void testLongLineChunkingIndentIgnored() {__CLR5_1_12k82k8mxfs9487.R.globalSliceStart(getClass().getName(),3418);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1abbwqe2my();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12k82k8mxfs9487.R.rethrow($CLV_t2$);}finally{__CLR5_1_12k82k8mxfs9487.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI162Test.testLongLineChunkingIndentIgnored",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3418,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1abbwqe2my(){try{__CLR5_1_12k82k8mxfs9487.R.inc(3418);
        __CLR5_1_12k82k8mxfs9487.R.inc(3419);Options options = new Options();
        __CLR5_1_12k82k8mxfs9487.R.inc(3420);options.addOption("x", "extralongarg", false, "This description is Long." );

        __CLR5_1_12k82k8mxfs9487.R.inc(3421);formatter.printHelp(new PrintWriter(sw), 22, this.getClass().getName(), "Header", options, 0, 5, "Footer");
        __CLR5_1_12k82k8mxfs9487.R.inc(3422);String expected = "usage:" + CR +
                          "       org.apache.comm" + CR +
                          "       ons.cli.bug.Bug" + CR +
                          "       CLI162Test" + CR +
                          "Header" + CR +
                          "-x,--extralongarg" + CR +
                          " This description is" + CR +
                          " Long." + CR +
                          "Footer" + CR;
        __CLR5_1_12k82k8mxfs9487.R.inc(3423);assertEquals( "Long arguments did not split as expected", expected, sw.toString() );
    }finally{__CLR5_1_12k82k8mxfs9487.R.flushNeeded();}}

}
