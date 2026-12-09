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
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;

/**
 * Default parser: a state machine with one dispatch per token. What a token is (an option, an
 * argument, a Java property) is decided by the package's token rules; the required options
 * and groups, and the defaults given as properties, follow the rules both parsers share.
 * 
 * @version $Id: DefaultParser.java 1783175 2017-02-16 07:52:05Z britter $
 * @since 1.3
 */
public class DefaultParser implements CommandLineParser
{public static class __CLR5_1_13o3omxfs93v5{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,329,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** The command-line instance. */
    protected CommandLine cmd;

    /** The current options. */
    protected Options options;

    /**
     * Flag indicating how unrecognized tokens are handled. <tt>true</tt> to stop
     * the parsing and add the remaining tokens to the args list.
     * <tt>false</tt> to throw an exception.
     */
    protected boolean stopAtNonOption;

    /** The token currently processed. */
    protected String currentToken;

    /** The last option parsed, while it may take further values. */
    protected Option currentOption;

    /** Flag indicating if tokens should no longer be analyzed and simply added as arguments of the command line. */
    protected boolean skipParsing;

    /** The required options and groups expected to be found when parsing the command line. */
    protected List expectedOpts;

    public CommandLine parse(Options options, String[] arguments) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(132);
        __CLR5_1_13o3omxfs93v5.R.inc(133);return parse(options, arguments, null);
    }finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /**
     * Parse the arguments according to the specified options and properties.
     *
     * @param options    the specified Options
     * @param arguments  the command line arguments
     * @param properties command line option name-value pairs
     * @return the parsed CommandLine
     *
     * @throws ParseException if there are any problems encountered
     * while parsing the command line tokens.
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(134);
        __CLR5_1_13o3omxfs93v5.R.inc(135);return parse(options, arguments, properties, false);
    }finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    public CommandLine parse(Options options, String[] arguments, boolean stopAtNonOption) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(136);
        __CLR5_1_13o3omxfs93v5.R.inc(137);return parse(options, arguments, null, stopAtNonOption);
    }finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /**
     * Parse the arguments according to the specified options and properties.
     *
     * @param options         the specified Options
     * @param arguments       the command line arguments
     * @param properties      command line option name-value pairs
     * @param stopAtNonOption if <tt>true</tt> an unrecognized argument stops
     *     the parsing and the remaining arguments are added to the 
     *     {@link CommandLine}s args list. If <tt>false</tt> an unrecognized
     *     argument triggers a ParseException.
     *
     * @return the parsed CommandLine
     * @throws ParseException if there are any problems encountered
     * while parsing the command line tokens.
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties, boolean stopAtNonOption)
            throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(138);
        __CLR5_1_13o3omxfs93v5.R.inc(139);this.options = options;
        __CLR5_1_13o3omxfs93v5.R.inc(140);this.stopAtNonOption = stopAtNonOption;
        __CLR5_1_13o3omxfs93v5.R.inc(141);skipParsing = false;
        __CLR5_1_13o3omxfs93v5.R.inc(142);currentOption = null;
        __CLR5_1_13o3omxfs93v5.R.inc(143);expectedOpts = new ArrayList(options.getRequiredOptions());
        __CLR5_1_13o3omxfs93v5.R.inc(144);Required.clearSelections(options);
        __CLR5_1_13o3omxfs93v5.R.inc(145);cmd = new CommandLine();
        __CLR5_1_13o3omxfs93v5.R.inc(146);if ((((arguments != null)&&(__CLR5_1_13o3omxfs93v5.R.iget(147)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(148)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(149);for (final String argument : arguments)
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(150);handleToken(argument);
            }
        }}
        }__CLR5_1_13o3omxfs93v5.R.inc(151);checkArgument();
        __CLR5_1_13o3omxfs93v5.R.inc(152);applyDefaults(properties);
        __CLR5_1_13o3omxfs93v5.R.inc(153);Required.check(expectedOpts);
        __CLR5_1_13o3omxfs93v5.R.inc(154);return cmd;
    }finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    private void handleToken(final String token) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(155);
        __CLR5_1_13o3omxfs93v5.R.inc(156);currentToken = token;
        __CLR5_1_13o3omxfs93v5.R.inc(157);if ((((skipParsing)&&(__CLR5_1_13o3omxfs93v5.R.iget(158)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(159)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(160);cmd.addArg(token);
        }
        }else {__CLR5_1_13o3omxfs93v5.R.inc(161);if (((("--".equals(token))&&(__CLR5_1_13o3omxfs93v5.R.iget(162)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(163)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(164);skipParsing = true;
        }
        }else {__CLR5_1_13o3omxfs93v5.R.inc(165);if ((((currentOption != null && currentOption.acceptsArg() && Tokens.isArgument(options, token))&&(__CLR5_1_13o3omxfs93v5.R.iget(166)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(167)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(168);currentOption.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(token));
        }
        }else {__CLR5_1_13o3omxfs93v5.R.inc(169);if ((((token.startsWith("--"))&&(__CLR5_1_13o3omxfs93v5.R.iget(170)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(171)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(172);if ((((token.indexOf('=') == -1)&&(__CLR5_1_13o3omxfs93v5.R.iget(173)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(174)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(175);handleLongName(token);
            }
            }else
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(176);handleLongNameWithValue(token);
            }
        }}
        }else {__CLR5_1_13o3omxfs93v5.R.inc(177);if ((((token.startsWith("-") && !"-".equals(token))&&(__CLR5_1_13o3omxfs93v5.R.iget(178)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(179)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(180);handleShortName(token);
        }
        }else
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(181);handleUnknown(token);
        }
        }}}}}__CLR5_1_13o3omxfs93v5.R.inc(182);if ((((currentOption != null && !currentOption.acceptsArg())&&(__CLR5_1_13o3omxfs93v5.R.iget(183)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(184)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(185);currentOption = null;
        }
    }}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /** A default property names an option not given on the command line. */
    private void applyDefaults(final Properties properties) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(186);
        __CLR5_1_13o3omxfs93v5.R.inc(187);if ((((properties == null)&&(__CLR5_1_13o3omxfs93v5.R.iget(188)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(189)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(190);return;
        }
        }__CLR5_1_13o3omxfs93v5.R.inc(191);for (final Enumeration<?> e = properties.propertyNames(); (((e.hasMoreElements())&&(__CLR5_1_13o3omxfs93v5.R.iget(192)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(193)==0&false));)
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(194);final String name = e.nextElement().toString();
            __CLR5_1_13o3omxfs93v5.R.inc(195);final Option option = Defaults.pick(options, cmd, properties, name);
            __CLR5_1_13o3omxfs93v5.R.inc(196);if ((((option == null)&&(__CLR5_1_13o3omxfs93v5.R.iget(197)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(198)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(199);continue;
            }
            // the Options' own option keeps a default value across parses; the command line gets a copy
            }__CLR5_1_13o3omxfs93v5.R.inc(200);if ((((option.hasArg() && option.getValues() == null)&&(__CLR5_1_13o3omxfs93v5.R.iget(201)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(202)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(203);option.addValueForProcessing(properties.getProperty(name));
            }
            }__CLR5_1_13o3omxfs93v5.R.inc(204);take(option);
            __CLR5_1_13o3omxfs93v5.R.inc(205);currentOption = null;
        }
    }}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    private void checkArgument() throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(206);
        __CLR5_1_13o3omxfs93v5.R.inc(207);if ((((currentOption != null && currentOption.requiresArg())&&(__CLR5_1_13o3omxfs93v5.R.iget(208)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(209)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(210);throw new MissingArgumentException(currentOption);
        }
    }}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /** The option is given: a copy goes into the command line and may take the next values. */
    private void take(final Option given) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(211);
        __CLR5_1_13o3omxfs93v5.R.inc(212);checkArgument();
        __CLR5_1_13o3omxfs93v5.R.inc(213);final Option option = (Option) given.clone();
        __CLR5_1_13o3omxfs93v5.R.inc(214);Required.update(options, option, expectedOpts);
        __CLR5_1_13o3omxfs93v5.R.inc(215);cmd.addOption(option);
        __CLR5_1_13o3omxfs93v5.R.inc(216);currentOption = (((option.hasArg() )&&(__CLR5_1_13o3omxfs93v5.R.iget(217)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(218)==0&false))? option : null;
    }finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /** The option is given with these values, and takes no more. */
    private void takeWith(final Option option, final String... values) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(219);
        __CLR5_1_13o3omxfs93v5.R.inc(220);take(option);
        __CLR5_1_13o3omxfs93v5.R.inc(221);for (final String value : values)
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(222);currentOption.addValueForProcessing(value);
        }
        }__CLR5_1_13o3omxfs93v5.R.inc(223);currentOption = null;
    }finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    private void handleUnknown(final String token) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(224);
        __CLR5_1_13o3omxfs93v5.R.inc(225);if ((((token.startsWith("-") && token.length() > 1 && !stopAtNonOption)&&(__CLR5_1_13o3omxfs93v5.R.iget(226)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(227)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(228);throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        }__CLR5_1_13o3omxfs93v5.R.inc(229);cmd.addArg(token);
        __CLR5_1_13o3omxfs93v5.R.inc(230);if ((((stopAtNonOption)&&(__CLR5_1_13o3omxfs93v5.R.iget(231)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(232)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(233);skipParsing = true;
        }
    }}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /** "--name" or "-name": a long name or the prefix of exactly one. */
    private void handleLongName(final String token) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(234);
        __CLR5_1_13o3omxfs93v5.R.inc(235);final List<String> matching = options.getMatchingOptions(token);
        __CLR5_1_13o3omxfs93v5.R.inc(236);if ((((matching.isEmpty())&&(__CLR5_1_13o3omxfs93v5.R.iget(237)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(238)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(239);handleUnknown(token);
        }
        }else {__CLR5_1_13o3omxfs93v5.R.inc(240);if ((((matching.size() > 1)&&(__CLR5_1_13o3omxfs93v5.R.iget(241)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(242)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(243);throw new AmbiguousOptionException(token, matching);
        }
        }else
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(244);take(options.getOption(matching.get(0)));
        }
    }}}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /** "--name=value" or "-name=value". */
    private void handleLongNameWithValue(final String token) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(245);
        __CLR5_1_13o3omxfs93v5.R.inc(246);final int eq = token.indexOf('=');
        __CLR5_1_13o3omxfs93v5.R.inc(247);final String name = token.substring(0, eq);
        __CLR5_1_13o3omxfs93v5.R.inc(248);final List<String> matching = options.getMatchingOptions(name);
        __CLR5_1_13o3omxfs93v5.R.inc(249);if ((((matching.isEmpty())&&(__CLR5_1_13o3omxfs93v5.R.iget(250)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(251)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(252);handleUnknown(token);
        }
        }else {__CLR5_1_13o3omxfs93v5.R.inc(253);if ((((matching.size() > 1)&&(__CLR5_1_13o3omxfs93v5.R.iget(254)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(255)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(256);throw new AmbiguousOptionException(name, matching);
        }
        }else
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(257);final Option option = options.getOption(matching.get(0));
            __CLR5_1_13o3omxfs93v5.R.inc(258);if ((((option.acceptsArg())&&(__CLR5_1_13o3omxfs93v5.R.iget(259)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(260)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(261);takeWith(option, token.substring(eq + 1));
            }
            }else
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(262);handleUnknown(token);
            }
        }}
    }}}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /** A token with one leading hyphen: a short name, a long name, a long name followed by
     *  its value, a Java property, or several short names together. */
    private void handleShortName(final String token) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(263);
        __CLR5_1_13o3omxfs93v5.R.inc(264);final String t = Util.stripLeadingHyphens(token);
        __CLR5_1_13o3omxfs93v5.R.inc(265);final int eq = t.indexOf('=');
        __CLR5_1_13o3omxfs93v5.R.inc(266);if ((((t.length() == 1)&&(__CLR5_1_13o3omxfs93v5.R.iget(267)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(268)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(269);if ((((options.hasShortOption(t))&&(__CLR5_1_13o3omxfs93v5.R.iget(270)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(271)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(272);take(options.getOption(t));
            }
            }else
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(273);handleUnknown(token);
            }
        }}
        }else {__CLR5_1_13o3omxfs93v5.R.inc(274);if ((((eq == -1)&&(__CLR5_1_13o3omxfs93v5.R.iget(275)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(276)==0&false)))
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(277);if ((((options.hasShortOption(t))&&(__CLR5_1_13o3omxfs93v5.R.iget(278)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(279)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(280);take(options.getOption(t));
            }
            }else {__CLR5_1_13o3omxfs93v5.R.inc(281);if ((((!options.getMatchingOptions(t).isEmpty())&&(__CLR5_1_13o3omxfs93v5.R.iget(282)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(283)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(284);handleLongName(token);
            }
            }else
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(285);final String prefix = Tokens.longPrefix(options, t);
                __CLR5_1_13o3omxfs93v5.R.inc(286);if ((((prefix != null && options.getOption(prefix).acceptsArg())&&(__CLR5_1_13o3omxfs93v5.R.iget(287)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(288)==0&false)))
                {{
                    __CLR5_1_13o3omxfs93v5.R.inc(289);takeWith(options.getOption(prefix), t.substring(prefix.length()));
                }
                }else {__CLR5_1_13o3omxfs93v5.R.inc(290);if ((((Tokens.isJavaProperty(options, t))&&(__CLR5_1_13o3omxfs93v5.R.iget(291)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(292)==0&false)))
                {{
                    __CLR5_1_13o3omxfs93v5.R.inc(293);takeWith(options.getOption(t.substring(0, 1)), t.substring(1));
                }
                }else
                {{
                    __CLR5_1_13o3omxfs93v5.R.inc(294);handleConcatenatedOptions(token);
                }
            }}}
        }}}
        }else
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(295);final String name = t.substring(0, eq);
            __CLR5_1_13o3omxfs93v5.R.inc(296);final String value = t.substring(eq + 1);
            __CLR5_1_13o3omxfs93v5.R.inc(297);if ((((name.length() <= 1)&&(__CLR5_1_13o3omxfs93v5.R.iget(298)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(299)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(300);final Option option = options.getOption(name);
                __CLR5_1_13o3omxfs93v5.R.inc(301);if ((((option != null && option.acceptsArg())&&(__CLR5_1_13o3omxfs93v5.R.iget(302)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(303)==0&false)))
                {{
                    __CLR5_1_13o3omxfs93v5.R.inc(304);takeWith(option, value);
                }
                }else
                {{
                    __CLR5_1_13o3omxfs93v5.R.inc(305);handleUnknown(token);
                }
            }}
            }else {__CLR5_1_13o3omxfs93v5.R.inc(306);if ((((Tokens.isJavaProperty(options, name))&&(__CLR5_1_13o3omxfs93v5.R.iget(307)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(308)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(309);takeWith(options.getOption(name.substring(0, 1)), name.substring(1), value);
            }
            }else
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(310);handleLongNameWithValue(token);
            }
        }}}
    }}}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}

    /**
     * Breaks <code>token</code> into its constituent parts
     * using the following algorithm.
     *
     * <ul>
     *  <li>ignore the first character ("<b>-</b>")</li>
     *  <li>for each remaining character check if an {@link Option}
     *  exists with that id.</li>
     *  <li>if an {@link Option} does exist then it is given; if it
     *  can have an argument value and there are remaining characters
     *  in the token, they are its value and the token is done.</li>
     *  <li>if an {@link Option} does <b>NOT</b> exist, the token is
     *  unrecognized: an exception, unless <code>stopAtNonOption</code>
     *  is set, in which case the rest of the token (from that character,
     *  or the whole token if it is the first) and every token after it
     *  are arguments.</li>
     * </ul>
     *
     * @param token The current token to be <b>burst</b>
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line token.
     */
    protected void handleConcatenatedOptions(final String token) throws ParseException
    {try{__CLR5_1_13o3omxfs93v5.R.inc(311);
        __CLR5_1_13o3omxfs93v5.R.inc(312);for (int i = 1; (((i < token.length())&&(__CLR5_1_13o3omxfs93v5.R.iget(313)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(314)==0&false)); i++)
        {{
            __CLR5_1_13o3omxfs93v5.R.inc(315);final String name = String.valueOf(token.charAt(i));
            __CLR5_1_13o3omxfs93v5.R.inc(316);if ((((!options.hasOption(name))&&(__CLR5_1_13o3omxfs93v5.R.iget(317)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(318)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(319);handleUnknown((((stopAtNonOption && i > 1 )&&(__CLR5_1_13o3omxfs93v5.R.iget(320)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(321)==0&false))? token.substring(i) : token);
                __CLR5_1_13o3omxfs93v5.R.inc(322);return;
            }
            }__CLR5_1_13o3omxfs93v5.R.inc(323);take(options.getOption(name));
            __CLR5_1_13o3omxfs93v5.R.inc(324);if ((((currentOption != null && token.length() != i + 1)&&(__CLR5_1_13o3omxfs93v5.R.iget(325)!=0|true))||(__CLR5_1_13o3omxfs93v5.R.iget(326)==0&false)))
            {{
                __CLR5_1_13o3omxfs93v5.R.inc(327);currentOption.addValueForProcessing(token.substring(i + 1));
                __CLR5_1_13o3omxfs93v5.R.inc(328);return;
            }
        }}
    }}finally{__CLR5_1_13o3omxfs93v5.R.flushNeeded();}}
}
