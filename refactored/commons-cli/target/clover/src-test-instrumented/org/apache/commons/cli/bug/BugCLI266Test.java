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

import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class BugCLI266Test {static class __CLR5_1_12o52o5mxfoy2ta{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794320305L,8589935092L,3499,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;

    private List<String> insertedOrder  =   Arrays.asList("h", "d", "f", "x", "s", "p", "t", "w", "o");
    private List<String> sortOrder      =   Arrays.asList("d", "f", "h", "o", "p", "s", "t", "w", "x");

    @Test
    public void testOptionComparatorDefaultOrder() throws ParseException {__CLR5_1_12o52o5mxfoy2ta.R.globalSliceStart(getClass().getName(),3461);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1510zkh2o5();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12o52o5mxfoy2ta.R.rethrow($CLV_t2$);}finally{__CLR5_1_12o52o5mxfoy2ta.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI266Test.testOptionComparatorDefaultOrder",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3461,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1510zkh2o5() throws ParseException{try{__CLR5_1_12o52o5mxfoy2ta.R.inc(3461);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3462);HelpFormatter formatter = new HelpFormatter();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3463);List<Option> options = new ArrayList<Option>(getOptions().getOptions());
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3464);Collections.sort(options, formatter.getOptionComparator());
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3465);int i = 0;
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3466);for(Option o: options) {{
            __CLR5_1_12o52o5mxfoy2ta.R.inc(3467);Assert.assertEquals(o.getOpt(), sortOrder.get(i));
            __CLR5_1_12o52o5mxfoy2ta.R.inc(3468);i++;
        }
    }}finally{__CLR5_1_12o52o5mxfoy2ta.R.flushNeeded();}}

    @Test
    public void testOptionComparatorInsertedOrder() throws ParseException {__CLR5_1_12o52o5mxfoy2ta.R.globalSliceStart(getClass().getName(),3469);int $CLV_p$=0;java.lang.Throwable $CLV_t$=null;try{__CLR5_1_1it0u5c2od();$CLV_p$=1;}catch(java.lang.Throwable $CLV_t2$){if($CLV_p$==0&&$CLV_t$==null){$CLV_t$=$CLV_t2$;}__CLR5_1_12o52o5mxfoy2ta.R.rethrow($CLV_t2$);}finally{__CLR5_1_12o52o5mxfoy2ta.R.globalSliceEnd(getClass().getName(),"org.apache.commons.cli.bug.BugCLI266Test.testOptionComparatorInsertedOrder",__CLR5_1_1_TEST_NAME_SNIFFER.getTestName(),3469,$CLV_p$,$CLV_t$);}}private void  __CLR5_1_1it0u5c2od() throws ParseException{try{__CLR5_1_12o52o5mxfoy2ta.R.inc(3469);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3470);Collection<Option> options = getOptions().getOptions();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3471);int i = 0;
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3472);for(Option o: options) {{
            __CLR5_1_12o52o5mxfoy2ta.R.inc(3473);Assert.assertEquals(o.getOpt(), insertedOrder.get(i));
            __CLR5_1_12o52o5mxfoy2ta.R.inc(3474);i++;
        }
    }}finally{__CLR5_1_12o52o5mxfoy2ta.R.flushNeeded();}}

    private Options getOptions() {try{__CLR5_1_12o52o5mxfoy2ta.R.inc(3475);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3476);Options options = new Options();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3477);Option help = Option.builder("h")
                .longOpt("help")
                .desc("Prints this help message")
                .build();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3478);options.addOption(help);

        __CLR5_1_12o52o5mxfoy2ta.R.inc(3479);buildOptionsGroup(options);

        __CLR5_1_12o52o5mxfoy2ta.R.inc(3480);Option t = Option.builder("t")
                .required()
                .hasArg()
                .argName("file")
                .build();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3481);Option w = Option.builder("w")
                .required()
                .hasArg()
                .argName("word")
                .build();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3482);Option o = Option.builder("o")
                .hasArg()
                .argName("directory")
                .build();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3483);options.addOption(t);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3484);options.addOption(w);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3485);options.addOption(o);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3486);return options;
    }finally{__CLR5_1_12o52o5mxfoy2ta.R.flushNeeded();}}

    private void buildOptionsGroup(Options options) {try{__CLR5_1_12o52o5mxfoy2ta.R.inc(3487);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3488);OptionGroup firstGroup = new OptionGroup();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3489);OptionGroup secondGroup = new OptionGroup();
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3490);firstGroup.setRequired(true);
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3491);secondGroup.setRequired(true);

        __CLR5_1_12o52o5mxfoy2ta.R.inc(3492);firstGroup.addOption(Option.builder("d")
                .longOpt("db")
                .hasArg()
                .argName("table-name")
                .build());
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3493);firstGroup.addOption(Option.builder("f")
                .longOpt("flat-file")
                .hasArg()
                .argName("input.csv")
                .build());
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3494);options.addOptionGroup(firstGroup);

        __CLR5_1_12o52o5mxfoy2ta.R.inc(3495);secondGroup.addOption(Option.builder("x")
                .hasArg()
                .argName("arg1")
                .build());
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3496);secondGroup.addOption(Option.builder("s")
                .build());
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3497);secondGroup.addOption(Option.builder("p")
                .hasArg()
                .argName("arg1")
                .build());
        __CLR5_1_12o52o5mxfoy2ta.R.inc(3498);options.addOptionGroup(secondGroup);
    }finally{__CLR5_1_12o52o5mxfoy2ta.R.flushNeeded();}}
}
