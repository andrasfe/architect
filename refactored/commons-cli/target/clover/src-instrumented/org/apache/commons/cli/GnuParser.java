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

import java.util.ArrayList;
import java.util.List;

/**
 * The class GnuParser provides an implementation of the
 * {@link Parser#flatten(Options, String[], boolean) flatten} method.
 *
 * @version $Id: GnuParser.java 1445352 2013-02-12 20:48:19Z tn $
 * @deprecated since 1.3, use the {@link DefaultParser} instead
 */
@Deprecated
public class GnuParser extends Parser
{public static class __CLR5_1_19l9lmxfs93vk{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,392,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /**
     * This flatten method does so using the following rules:
     * <ol>
     *   <li>If an {@link Option} exists for the first character of
     *   the <code>arguments</code> entry <b>AND</b> an {@link Option}
     *   does not exist for the whole <code>argument</code> then
     *   add the first character as an option to the processed tokens
     *   list e.g. "-D" and add the rest of the entry to the also.</li>
     *   <li>Otherwise just add the token to the processed tokens list.</li>
     * </ol>
     *
     * @param options         The Options to parse the arguments by.
     * @param arguments       The arguments that have to be flattened.
     * @param stopAtNonOption specifies whether to stop flattening when
     *                        a non option has been encountered
     * @return a String array of the flattened arguments
     */
    @Override
    protected String[] flatten(Options options, String[] arguments, boolean stopAtNonOption)
    {try{__CLR5_1_19l9lmxfs93vk.R.inc(345);
        __CLR5_1_19l9lmxfs93vk.R.inc(346);final List<String> tokens = new ArrayList<String>();
        __CLR5_1_19l9lmxfs93vk.R.inc(347);boolean rest = false;
        __CLR5_1_19l9lmxfs93vk.R.inc(348);for (int i = 0; (((i < arguments.length)&&(__CLR5_1_19l9lmxfs93vk.R.iget(349)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(350)==0&false)); i++)
        {{
            __CLR5_1_19l9lmxfs93vk.R.inc(351);final String arg = arguments[i];
            __CLR5_1_19l9lmxfs93vk.R.inc(352);if (((("--".equals(arg))&&(__CLR5_1_19l9lmxfs93vk.R.iget(353)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(354)==0&false)))
            {{
                __CLR5_1_19l9lmxfs93vk.R.inc(355);rest = true;
                __CLR5_1_19l9lmxfs93vk.R.inc(356);tokens.add("--");
            }
            }else {__CLR5_1_19l9lmxfs93vk.R.inc(357);if (((("-".equals(arg))&&(__CLR5_1_19l9lmxfs93vk.R.iget(358)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(359)==0&false)))
            {{
                __CLR5_1_19l9lmxfs93vk.R.inc(360);tokens.add("-");
            }
            }else {__CLR5_1_19l9lmxfs93vk.R.inc(361);if ((((arg.startsWith("-"))&&(__CLR5_1_19l9lmxfs93vk.R.iget(362)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(363)==0&false)))
            {{
                __CLR5_1_19l9lmxfs93vk.R.inc(364);final String opt = Util.stripLeadingHyphens(arg);
                __CLR5_1_19l9lmxfs93vk.R.inc(365);final int eq = opt.indexOf('=');
                __CLR5_1_19l9lmxfs93vk.R.inc(366);if ((((options.hasOption(opt))&&(__CLR5_1_19l9lmxfs93vk.R.iget(367)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(368)==0&false)))
                {{
                    __CLR5_1_19l9lmxfs93vk.R.inc(369);tokens.add(arg);
                }
                }else {__CLR5_1_19l9lmxfs93vk.R.inc(370);if ((((eq != -1 && options.hasOption(opt.substring(0, eq)))&&(__CLR5_1_19l9lmxfs93vk.R.iget(371)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(372)==0&false)))
                {{
                    // --foo=value, -foo=value: the name and the value
                    __CLR5_1_19l9lmxfs93vk.R.inc(373);final int at = arg.indexOf('=');
                    __CLR5_1_19l9lmxfs93vk.R.inc(374);tokens.add(arg.substring(0, at));
                    __CLR5_1_19l9lmxfs93vk.R.inc(375);tokens.add(arg.substring(at + 1));
                }
                }else {__CLR5_1_19l9lmxfs93vk.R.inc(376);if ((((options.hasOption(arg.substring(0, 2)))&&(__CLR5_1_19l9lmxfs93vk.R.iget(377)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(378)==0&false)))
                {{
                    // -Dproperty=value: the option and its value
                    __CLR5_1_19l9lmxfs93vk.R.inc(379);tokens.add(arg.substring(0, 2));
                    __CLR5_1_19l9lmxfs93vk.R.inc(380);tokens.add(arg.substring(2));
                }
                }else
                {{
                    __CLR5_1_19l9lmxfs93vk.R.inc(381);rest = stopAtNonOption;
                    __CLR5_1_19l9lmxfs93vk.R.inc(382);tokens.add(arg);
                }
            }}}}
            }else
            {{
                __CLR5_1_19l9lmxfs93vk.R.inc(383);tokens.add(arg);
            }
            }}}__CLR5_1_19l9lmxfs93vk.R.inc(384);if ((((rest)&&(__CLR5_1_19l9lmxfs93vk.R.iget(385)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(386)==0&false)))
            {{
                __CLR5_1_19l9lmxfs93vk.R.inc(387);for (i++; (((i < arguments.length)&&(__CLR5_1_19l9lmxfs93vk.R.iget(388)!=0|true))||(__CLR5_1_19l9lmxfs93vk.R.iget(389)==0&false)); i++)
                {{
                    __CLR5_1_19l9lmxfs93vk.R.inc(390);tokens.add(arguments[i]);
                }
            }}
        }}
        }__CLR5_1_19l9lmxfs93vk.R.inc(391);return tokens.toArray(new String[tokens.size()]);
    }finally{__CLR5_1_19l9lmxfs93vk.R.flushNeeded();}}
}
