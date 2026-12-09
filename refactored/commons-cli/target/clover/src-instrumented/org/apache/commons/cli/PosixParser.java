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
 * The class PosixParser provides an implementation of the
 * {@link Parser#flatten(Options,String[],boolean) flatten} method.
 *
 * @version $Id: PosixParser.java 1783175 2017-02-16 07:52:05Z britter $
 * @deprecated since 1.3, use the {@link DefaultParser} instead
 */
@Deprecated
public class PosixParser extends Parser
{public static class __CLR5_1_1t9t9mxfqcnxy{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,1152,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /**
     * <p>An implementation of {@link Parser}'s abstract
     * {@link Parser#flatten(Options,String[],boolean) flatten} method.</p>
     *
     * <p>The following are the rules used by this flatten method.</p>
     * <ol>
     *  <li>if <code>stopAtNonOption</code> is <b>true</b> then do not
     *  burst anymore of <code>arguments</code> entries, just add each
     *  successive entry without further processing.  Otherwise, ignore
     *  <code>stopAtNonOption</code>.</li>
     *  <li>if the current <code>arguments</code> entry is "<b>--</b>"
     *  just add the entry to the list of processed tokens</li>
     *  <li>if the current <code>arguments</code> entry is "<b>-</b>"
     *  just add the entry to the list of processed tokens</li>
     *  <li>if the current <code>arguments</code> entry is two characters
     *  in length and the first character is "<b>-</b>" then check if this
     *  is a valid {@link Option} id.  If it is a valid id, then add the
     *  entry to the list of processed tokens and set the current {@link Option}
     *  member.  If it is not a valid id and <code>stopAtNonOption</code>
     *  is true, then the remaining entries are copied to the list of
     *  processed tokens.  Otherwise, the current entry is ignored.</li>
     *  <li>if the current <code>arguments</code> entry is more than two
     *  characters in length and the first character is "<b>-</b>" then
     *  we need to burst the entry to determine its constituents: each
     *  character that is an option becomes a token; the first one that takes
     *  an argument gets the rest of the entry as its value, and the first
     *  character that is no option ends the bursting.</li>
     *  <li>if the current <code>arguments</code> entry is not handled
     *  by any of the previous rules, then the entry is added to the list
     *  of processed tokens.</li>
     * </ol>
     *
     * @param options The command line {@link Options}
     * @param arguments The command line arguments to be parsed
     * @param stopAtNonOption Specifies whether to stop flattening
     * when an non option is found.
     * @return The flattened <code>arguments</code> String array.
     */
    @Override
    protected String[] flatten(Options options, String[] arguments, boolean stopAtNonOption) throws ParseException
    {try{__CLR5_1_1t9t9mxfqcnxy.R.inc(1053);
        __CLR5_1_1t9t9mxfqcnxy.R.inc(1054);return new Flattening(options, stopAtNonOption).run(arguments);
    }finally{__CLR5_1_1t9t9mxfqcnxy.R.flushNeeded();}}

    /** The state of one flattening, so that a parser keeps none between calls. */
    private static final class Flattening
    {
        private final Options options;
        private final boolean stop;
        private final List<String> tokens = new ArrayList<String>();
        private boolean rest;
        private Option current;

        Flattening(final Options options, final boolean stop)
        {try{__CLR5_1_1t9t9mxfqcnxy.R.inc(1055);
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1056);this.options = options;
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1057);this.stop = stop;
        }finally{__CLR5_1_1t9t9mxfqcnxy.R.flushNeeded();}}

        String[] run(final String[] arguments) throws ParseException
        {try{__CLR5_1_1t9t9mxfqcnxy.R.inc(1058);
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1059);for (int i = 0; (((i < arguments.length)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1060)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1061)==0&false)); i++)
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1062);token(arguments[i]);
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1063);if ((((rest)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1064)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1065)==0&false)))
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1066);for (i++; (((i < arguments.length)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1067)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1068)==0&false)); i++)
                    {{
                        __CLR5_1_1t9t9mxfqcnxy.R.inc(1069);tokens.add(arguments[i]);
                    }
                }}
            }}
            }__CLR5_1_1t9t9mxfqcnxy.R.inc(1070);return tokens.toArray(new String[tokens.size()]);
        }finally{__CLR5_1_1t9t9mxfqcnxy.R.flushNeeded();}}

        private void token(final String token) throws ParseException
        {try{__CLR5_1_1t9t9mxfqcnxy.R.inc(1071);
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1072);if (((("-".equals(token) || "--".equals(token))&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1073)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1074)==0&false)))
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1075);tokens.add(token);
            }
            }else {__CLR5_1_1t9t9mxfqcnxy.R.inc(1076);if ((((token.startsWith("--"))&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1077)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1078)==0&false)))
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1079);final int eq = token.indexOf('=');
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1080);final String opt = (((eq == -1 )&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1081)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1082)==0&false))? token : token.substring(0, eq);
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1083);final List<String> matching = options.getMatchingOptions(opt);
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1084);if ((((matching.isEmpty())&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1085)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1086)==0&false)))
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1087);nonOption(token);
                }
                }else {__CLR5_1_1t9t9mxfqcnxy.R.inc(1088);if ((((matching.size() > 1)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1089)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1090)==0&false)))
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1091);throw new AmbiguousOptionException(opt, matching);
                }
                }else
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1092);current = options.getOption(matching.get(0));
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1093);tokens.add("--" + current.getLongOpt());
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1094);if ((((eq != -1)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1095)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1096)==0&false)))
                    {{
                        __CLR5_1_1t9t9mxfqcnxy.R.inc(1097);tokens.add(token.substring(eq + 1));
                    }
                }}
            }}}
            }else {__CLR5_1_1t9t9mxfqcnxy.R.inc(1098);if ((((token.startsWith("-"))&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1099)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1100)==0&false)))
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1101);if ((((token.length() == 2 || options.hasOption(token))&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1102)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1103)==0&false)))
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1104);option(token);
                }
                }else {__CLR5_1_1t9t9mxfqcnxy.R.inc(1105);if ((((!options.getMatchingOptions(token).isEmpty())&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1106)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1107)==0&false)))
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1108);final List<String> matching = options.getMatchingOptions(token);
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1109);if ((((matching.size() > 1)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1110)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1111)==0&false)))
                    {{
                        __CLR5_1_1t9t9mxfqcnxy.R.inc(1112);throw new AmbiguousOptionException(token, matching);
                    }
                    }__CLR5_1_1t9t9mxfqcnxy.R.inc(1113);option("-" + options.getOption(matching.get(0)).getLongOpt());
                }
                }else
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1114);burst(token);
                }
            }}}
            }else
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1115);nonOption(token);
            }
        }}}}finally{__CLR5_1_1t9t9mxfqcnxy.R.flushNeeded();}}

        private void nonOption(final String value)
        {try{__CLR5_1_1t9t9mxfqcnxy.R.inc(1116);
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1117);if ((((stop && (current == null || !current.hasArg()))&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1118)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1119)==0&false)))
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1120);rest = true;
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1121);tokens.add("--");
            }
            }__CLR5_1_1t9t9mxfqcnxy.R.inc(1122);tokens.add(value);
        }finally{__CLR5_1_1t9t9mxfqcnxy.R.flushNeeded();}}

        private void option(final String token)
        {try{__CLR5_1_1t9t9mxfqcnxy.R.inc(1123);
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1124);current = options.getOption(token);
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1125);if ((((stop && current == null)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1126)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1127)==0&false)))
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1128);rest = true;
            }
            }__CLR5_1_1t9t9mxfqcnxy.R.inc(1129);tokens.add(token);
        }finally{__CLR5_1_1t9t9mxfqcnxy.R.flushNeeded();}}

        private void burst(final String token)
        {try{__CLR5_1_1t9t9mxfqcnxy.R.inc(1130);
            __CLR5_1_1t9t9mxfqcnxy.R.inc(1131);for (int i = 1; (((i < token.length())&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1132)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1133)==0&false)); i++)
            {{
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1134);final String ch = String.valueOf(token.charAt(i));
                __CLR5_1_1t9t9mxfqcnxy.R.inc(1135);if ((((options.hasOption(ch))&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1136)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1137)==0&false)))
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1138);tokens.add("-" + ch);
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1139);current = options.getOption(ch);
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1140);if ((((current.hasArg() && token.length() != i + 1)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1141)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1142)==0&false)))
                    {{
                        __CLR5_1_1t9t9mxfqcnxy.R.inc(1143);tokens.add(token.substring(i + 1));
                        __CLR5_1_1t9t9mxfqcnxy.R.inc(1144);return;
                    }
                }}
                }else {__CLR5_1_1t9t9mxfqcnxy.R.inc(1145);if ((((stop)&&(__CLR5_1_1t9t9mxfqcnxy.R.iget(1146)!=0|true))||(__CLR5_1_1t9t9mxfqcnxy.R.iget(1147)==0&false)))
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1148);nonOption(token.substring(i));
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1149);return;
                }
                }else
                {{
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1150);tokens.add(token);
                    __CLR5_1_1t9t9mxfqcnxy.R.inc(1151);return;
                }
            }}}
        }}finally{__CLR5_1_1t9t9mxfqcnxy.R.flushNeeded();}}
    }
}
