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
{public static class __CLR5_1_1115115mxfs93z2{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,1438,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** holder for flattened tokens */
    private List<String> tokens;

    /** specifies if bursting should continue */
    private boolean eatTheRest;

    /** holder for the current option */
    private Option currentOption;

    /** the command line Options */
    private Options options;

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
    {try{__CLR5_1_1115115mxfs93z2.R.inc(1337);
        // a parse starts afresh: nothing of an earlier flattening carries over
        __CLR5_1_1115115mxfs93z2.R.inc(1338);tokens = new ArrayList<String>();
        __CLR5_1_1115115mxfs93z2.R.inc(1339);eatTheRest = false;
        __CLR5_1_1115115mxfs93z2.R.inc(1340);currentOption = null;
        __CLR5_1_1115115mxfs93z2.R.inc(1341);this.options = options;
        __CLR5_1_1115115mxfs93z2.R.inc(1342);for (int i = 0; (((i < arguments.length)&&(__CLR5_1_1115115mxfs93z2.R.iget(1343)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1344)==0&false)); i++)
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1345);processToken(arguments[i], stopAtNonOption);
            __CLR5_1_1115115mxfs93z2.R.inc(1346);if ((((eatTheRest)&&(__CLR5_1_1115115mxfs93z2.R.iget(1347)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1348)==0&false)))
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1349);for (i++; (((i < arguments.length)&&(__CLR5_1_1115115mxfs93z2.R.iget(1350)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1351)==0&false)); i++)
                {{
                    __CLR5_1_1115115mxfs93z2.R.inc(1352);tokens.add(arguments[i]);
                }
            }}
        }}
        }__CLR5_1_1115115mxfs93z2.R.inc(1353);return tokens.toArray(new String[tokens.size()]);
    }finally{__CLR5_1_1115115mxfs93z2.R.flushNeeded();}}

    private void processToken(final String token, final boolean stopAtNonOption) throws ParseException
    {try{__CLR5_1_1115115mxfs93z2.R.inc(1354);
        __CLR5_1_1115115mxfs93z2.R.inc(1355);if (((("-".equals(token) || "--".equals(token))&&(__CLR5_1_1115115mxfs93z2.R.iget(1356)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1357)==0&false)))
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1358);tokens.add(token);
        }
        }else {__CLR5_1_1115115mxfs93z2.R.inc(1359);if ((((token.startsWith("--"))&&(__CLR5_1_1115115mxfs93z2.R.iget(1360)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1361)==0&false)))
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1362);final int eq = token.indexOf('=');
            __CLR5_1_1115115mxfs93z2.R.inc(1363);final String opt = (((eq == -1 )&&(__CLR5_1_1115115mxfs93z2.R.iget(1364)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1365)==0&false))? token : token.substring(0, eq);
            __CLR5_1_1115115mxfs93z2.R.inc(1366);final List<String> matching = options.getMatchingOptions(opt);
            __CLR5_1_1115115mxfs93z2.R.inc(1367);if ((((matching.isEmpty())&&(__CLR5_1_1115115mxfs93z2.R.iget(1368)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1369)==0&false)))
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1370);processNonOptionToken(token, stopAtNonOption);
            }
            }else {__CLR5_1_1115115mxfs93z2.R.inc(1371);if ((((matching.size() > 1)&&(__CLR5_1_1115115mxfs93z2.R.iget(1372)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1373)==0&false)))
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1374);throw new AmbiguousOptionException(opt, matching);
            }
            }else
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1375);currentOption = options.getOption(matching.get(0));
                __CLR5_1_1115115mxfs93z2.R.inc(1376);tokens.add("--" + currentOption.getLongOpt());
                __CLR5_1_1115115mxfs93z2.R.inc(1377);if ((((eq != -1)&&(__CLR5_1_1115115mxfs93z2.R.iget(1378)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1379)==0&false)))
                {{
                    __CLR5_1_1115115mxfs93z2.R.inc(1380);tokens.add(token.substring(eq + 1));
                }
            }}
        }}}
        }else {__CLR5_1_1115115mxfs93z2.R.inc(1381);if ((((token.startsWith("-"))&&(__CLR5_1_1115115mxfs93z2.R.iget(1382)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1383)==0&false)))
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1384);if ((((token.length() == 2 || options.hasOption(token))&&(__CLR5_1_1115115mxfs93z2.R.iget(1385)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1386)==0&false)))
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1387);processOptionToken(token, stopAtNonOption);
            }
            }else {__CLR5_1_1115115mxfs93z2.R.inc(1388);if ((((!options.getMatchingOptions(token).isEmpty())&&(__CLR5_1_1115115mxfs93z2.R.iget(1389)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1390)==0&false)))
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1391);final List<String> matching = options.getMatchingOptions(token);
                __CLR5_1_1115115mxfs93z2.R.inc(1392);if ((((matching.size() > 1)&&(__CLR5_1_1115115mxfs93z2.R.iget(1393)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1394)==0&false)))
                {{
                    __CLR5_1_1115115mxfs93z2.R.inc(1395);throw new AmbiguousOptionException(token, matching);
                }
                }__CLR5_1_1115115mxfs93z2.R.inc(1396);processOptionToken("-" + options.getOption(matching.get(0)).getLongOpt(), stopAtNonOption);
            }
            }else
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1397);burstToken(token, stopAtNonOption);
            }
        }}}
        }else
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1398);processNonOptionToken(token, stopAtNonOption);
        }
    }}}}finally{__CLR5_1_1115115mxfs93z2.R.flushNeeded();}}

    /**
     * Adds the special token "<b>--</b>" and the current <code>value</code>
     * to the processed tokens list, then all the remaining arguments, when
     * stopping at the first non-option and no option before takes a value;
     * otherwise just the value.
     */
    private void processNonOptionToken(final String value, final boolean stopAtNonOption)
    {try{__CLR5_1_1115115mxfs93z2.R.inc(1399);
        __CLR5_1_1115115mxfs93z2.R.inc(1400);if ((((stopAtNonOption && (currentOption == null || !currentOption.hasArg()))&&(__CLR5_1_1115115mxfs93z2.R.iget(1401)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1402)==0&false)))
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1403);eatTheRest = true;
            __CLR5_1_1115115mxfs93z2.R.inc(1404);tokens.add("--");
        }
        }__CLR5_1_1115115mxfs93z2.R.inc(1405);tokens.add(value);
    }finally{__CLR5_1_1115115mxfs93z2.R.flushNeeded();}}

    /**
     * Adds the token to the processed tokens list. A known option becomes the
     * current option; an unknown one stops the flattening when stopping at the
     * first non-option.
     */
    private void processOptionToken(final String token, final boolean stopAtNonOption)
    {try{__CLR5_1_1115115mxfs93z2.R.inc(1406);
        __CLR5_1_1115115mxfs93z2.R.inc(1407);if ((((options.hasOption(token))&&(__CLR5_1_1115115mxfs93z2.R.iget(1408)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1409)==0&false)))
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1410);currentOption = options.getOption(token);
        }
        }else {__CLR5_1_1115115mxfs93z2.R.inc(1411);if ((((stopAtNonOption)&&(__CLR5_1_1115115mxfs93z2.R.iget(1412)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1413)==0&false)))
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1414);eatTheRest = true;
        }
        }}__CLR5_1_1115115mxfs93z2.R.inc(1415);tokens.add(token);
    }finally{__CLR5_1_1115115mxfs93z2.R.flushNeeded();}}

    /**
     * Breaks <code>token</code> into its constituent parts
     * using the following algorithm.
     *
     * <ul>
     *  <li>ignore the first character ("<b>-</b>")</li>
     *  <li>for each remaining character check if an {@link Option}
     *  exists with that id.</li>
     *  <li>if an {@link Option} does exist then add that character
     *  prepended with "<b>-</b>" to the list of processed tokens.</li>
     *  <li>if the {@link Option} can have an argument value and there
     *  are remaining characters in the token then add the remaining
     *  characters as a token to the list of processed tokens.</li>
     *  <li>if an {@link Option} does <b>NOT</b> exist <b>AND</b>
     *  <code>stopAtNonOption</code> <b>IS</b> set then add the special token
     *  "<b>--</b>" followed by the remaining characters and also
     *  the remaining tokens directly to the processed tokens list.</li>
     *  <li>if an {@link Option} does <b>NOT</b> exist <b>AND</b>
     *  <code>stopAtNonOption</code> <b>IS NOT</b> set then add the
     *  whole token as it is.</li>
     * </ul>
     *
     * @param token The current token to be <b>burst</b>
     * @param stopAtNonOption Specifies whether to stop processing
     * at the first non-Option encountered.
     */
    protected void burstToken(String token, boolean stopAtNonOption)
    {try{__CLR5_1_1115115mxfs93z2.R.inc(1416);
        __CLR5_1_1115115mxfs93z2.R.inc(1417);for (int i = 1; (((i < token.length())&&(__CLR5_1_1115115mxfs93z2.R.iget(1418)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1419)==0&false)); i++)
        {{
            __CLR5_1_1115115mxfs93z2.R.inc(1420);final String ch = String.valueOf(token.charAt(i));
            __CLR5_1_1115115mxfs93z2.R.inc(1421);if ((((options.hasOption(ch))&&(__CLR5_1_1115115mxfs93z2.R.iget(1422)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1423)==0&false)))
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1424);tokens.add("-" + ch);
                __CLR5_1_1115115mxfs93z2.R.inc(1425);currentOption = options.getOption(ch);
                __CLR5_1_1115115mxfs93z2.R.inc(1426);if ((((currentOption.hasArg() && token.length() != i + 1)&&(__CLR5_1_1115115mxfs93z2.R.iget(1427)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1428)==0&false)))
                {{
                    __CLR5_1_1115115mxfs93z2.R.inc(1429);tokens.add(token.substring(i + 1));
                    __CLR5_1_1115115mxfs93z2.R.inc(1430);return;
                }
            }}
            }else {__CLR5_1_1115115mxfs93z2.R.inc(1431);if ((((stopAtNonOption)&&(__CLR5_1_1115115mxfs93z2.R.iget(1432)!=0|true))||(__CLR5_1_1115115mxfs93z2.R.iget(1433)==0&false)))
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1434);processNonOptionToken(token.substring(i), true);
                __CLR5_1_1115115mxfs93z2.R.inc(1435);return;
            }
            }else
            {{
                __CLR5_1_1115115mxfs93z2.R.inc(1436);tokens.add(token);
                __CLR5_1_1115115mxfs93z2.R.inc(1437);return;
            }
        }}}
    }}finally{__CLR5_1_1115115mxfs93z2.R.flushNeeded();}}
}
