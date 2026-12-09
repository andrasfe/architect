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
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.ListIterator;
import java.util.Properties;

/**
 * <code>Parser</code> creates {@link CommandLine}s.
 *
 * @version $Id: Parser.java 1744812 2016-05-20 23:36:20Z ggregory $
 * @deprecated since 1.3, the two-pass parsing with the flatten method is not enough flexible to handle complex cases
 */
@Deprecated
public abstract class Parser implements CommandLineParser
{public static class __CLR5_1_1n5n5mxfoy2i6{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,940,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** commandline instance */
    protected CommandLine cmd;

    /** current Options */
    private Options options;

    /** list of required options strings */
    private List requiredOptions;

    protected void setOptions(Options options)
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(833);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(834);this.options = options;
        __CLR5_1_1n5n5mxfoy2i6.R.inc(835);this.requiredOptions = new ArrayList(options.getRequiredOptions());
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    protected Options getOptions()
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(836);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(837);return options;
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    protected List getRequiredOptions()
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(838);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(839);return requiredOptions;
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Subclasses must implement this method to reduce
     * the <code>arguments</code> that have been passed to the parse method.
     *
     * @param opts The Options to parse the arguments by.
     * @param arguments The arguments that have to be flattened.
     * @param stopAtNonOption specifies whether to stop
     * flattening when a non option has been encountered
     * @return a String array of the flattened arguments
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line tokens.
     */
    protected abstract String[] flatten(Options opts, String[] arguments, boolean stopAtNonOption)
            throws ParseException;

    /**
     * Parses the specified <code>arguments</code> based
     * on the specified {@link Options}.
     *
     * @param options the <code>Options</code>
     * @param arguments the <code>arguments</code>
     * @return the <code>CommandLine</code>
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line tokens.
     */
    public CommandLine parse(Options options, String[] arguments) throws ParseException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(840);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(841);return parse(options, arguments, null, false);
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Parse the arguments according to the specified options and properties.
     *
     * @param options    the specified Options
     * @param arguments  the command line arguments
     * @param properties command line option name-value pairs
     * @return the list of atomic option and value tokens
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line tokens.
     *
     * @since 1.1
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties) throws ParseException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(842);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(843);return parse(options, arguments, properties, false);
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Parses the specified <code>arguments</code>
     * based on the specified {@link Options}.
     *
     * @param options         the <code>Options</code>
     * @param arguments       the <code>arguments</code>
     * @param stopAtNonOption if <tt>true</tt> an unrecognized argument stops
     *     the parsing and the remaining arguments are added to the 
     *     {@link CommandLine}s args list. If <tt>false</tt> an unrecognized
     *     argument triggers a ParseException.
     * @return the <code>CommandLine</code>
     * @throws ParseException if an error occurs when parsing the arguments.
     */
    public CommandLine parse(Options options, String[] arguments, boolean stopAtNonOption) throws ParseException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(844);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(845);return parse(options, arguments, null, stopAtNonOption);
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Parse the arguments according to the specified options and
     * properties.
     *
     * @param options the specified Options
     * @param arguments the command line arguments
     * @param properties command line option name-value pairs
     * @param stopAtNonOption if <tt>true</tt> an unrecognized argument stops
     *     the parsing and the remaining arguments are added to the 
     *     {@link CommandLine}s args list. If <tt>false</tt> an unrecognized
     *     argument triggers a ParseException.
     *
     * @return the list of atomic option and value tokens
     *
     * @throws ParseException if there are any problems encountered
     * while parsing the command line tokens.
     *
     * @since 1.1
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties, boolean stopAtNonOption)
            throws ParseException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(846);
        // clear out the data in options in case it's been used before (CLI-71)
        __CLR5_1_1n5n5mxfoy2i6.R.inc(847);for (Option opt : options.helpOptions())
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(848);opt.clearValues();
        }
        }__CLR5_1_1n5n5mxfoy2i6.R.inc(849);for (OptionGroup group : options.getOptionGroups())
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(850);group.setSelected(null);
        }
        }__CLR5_1_1n5n5mxfoy2i6.R.inc(851);setOptions(options);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(852);cmd = new CommandLine();
        __CLR5_1_1n5n5mxfoy2i6.R.inc(853);final String[] tokens = flatten(getOptions(), (((arguments == null )&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(854)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(855)==0&false))? new String[0] : arguments, stopAtNonOption);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(856);final ListIterator<String> iterator = Arrays.asList(tokens).listIterator();
        __CLR5_1_1n5n5mxfoy2i6.R.inc(857);while ((((iterator.hasNext())&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(858)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(859)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(860);final String t = iterator.next();
            __CLR5_1_1n5n5mxfoy2i6.R.inc(861);if (((("--".equals(t) || stopAtNonOption && "-".equals(t))&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(862)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(863)==0&false)))
            {{
                __CLR5_1_1n5n5mxfoy2i6.R.inc(864);addRest(iterator);
            }
            }else {__CLR5_1_1n5n5mxfoy2i6.R.inc(865);if ((((t.startsWith("-") && !"-".equals(t) && (!stopAtNonOption || getOptions().hasOption(t)))&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(866)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(867)==0&false)))
            {{
                __CLR5_1_1n5n5mxfoy2i6.R.inc(868);processOption(t, iterator);
            }
            }else
            {{
                __CLR5_1_1n5n5mxfoy2i6.R.inc(869);cmd.addArg(t);
                __CLR5_1_1n5n5mxfoy2i6.R.inc(870);if ((((stopAtNonOption)&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(871)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(872)==0&false)))
                {{
                    __CLR5_1_1n5n5mxfoy2i6.R.inc(873);addRest(iterator);
                }
            }}
        }}}
        }__CLR5_1_1n5n5mxfoy2i6.R.inc(874);processProperties(properties);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(875);checkRequiredOptions();

        __CLR5_1_1n5n5mxfoy2i6.R.inc(876);return cmd;
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /** Every token left is an argument, but for any further "--". */
    private void addRest(final ListIterator<String> iterator)
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(877);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(878);while ((((iterator.hasNext())&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(879)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(880)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(881);final String t = iterator.next();
            __CLR5_1_1n5n5mxfoy2i6.R.inc(882);if ((((!"--".equals(t))&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(883)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(884)==0&false)))
            {{
                __CLR5_1_1n5n5mxfoy2i6.R.inc(885);cmd.addArg(t);
            }
        }}
    }}finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Sets the values of Options using the values in <code>properties</code>.
     *
     * @param properties The value properties to be processed.
     * @throws ParseException if there are any problems encountered
     *                        while processing the properties.
     */
    protected void processProperties(Properties properties) throws ParseException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(886);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(887);if ((((properties == null)&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(888)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(889)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(890);return;
        }
        }__CLR5_1_1n5n5mxfoy2i6.R.inc(891);for (Enumeration<?> e = properties.propertyNames(); (((e.hasMoreElements())&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(892)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(893)==0&false));)
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(894);final String name = e.nextElement().toString();
            __CLR5_1_1n5n5mxfoy2i6.R.inc(895);final Option opt = Defaults.pick(options, cmd, properties, name);
            __CLR5_1_1n5n5mxfoy2i6.R.inc(896);if ((((opt == null)&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(897)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(898)==0&false)))
            {{
                __CLR5_1_1n5n5mxfoy2i6.R.inc(899);continue;
            }
            }__CLR5_1_1n5n5mxfoy2i6.R.inc(900);final String value = properties.getProperty(name);
            // a value that is not a String reads as null, which a value separator cannot split
            __CLR5_1_1n5n5mxfoy2i6.R.inc(901);if ((((opt.hasArg() && (value != null || !opt.hasValueSeparator()))&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(902)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(903)==0&false)))
            {{
                __CLR5_1_1n5n5mxfoy2i6.R.inc(904);opt.addValueForProcessing(value);
            }
            }__CLR5_1_1n5n5mxfoy2i6.R.inc(905);cmd.addOption(opt);
            __CLR5_1_1n5n5mxfoy2i6.R.inc(906);Required.update(options, opt, getRequiredOptions());
        }
    }}finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Throws a {@link MissingOptionException} if all of the required options
     * are not present.
     *
     * @throws MissingOptionException if any of the required Options are not present.
     */
    protected void checkRequiredOptions() throws MissingOptionException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(907);
        // if there are required options that have not been processed
        __CLR5_1_1n5n5mxfoy2i6.R.inc(908);if ((((!getRequiredOptions().isEmpty())&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(909)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(910)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(911);throw new MissingOptionException(getRequiredOptions());
        }
    }}finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Process the argument values for the specified Option
     * <code>opt</code> using the values retrieved from the
     * specified iterator <code>iter</code>.
     *
     * @param opt The current Option
     * @param iter The iterator over the flattened command line Options.
     *
     * @throws ParseException if an argument value is required
     * and it is has not been found.
     */
    public void processArgs(Option opt, ListIterator<String> iter) throws ParseException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(912);
        // take values until a token is an option, or the option takes no more
        __CLR5_1_1n5n5mxfoy2i6.R.inc(913);while ((((iter.hasNext())&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(914)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(915)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(916);final String str = iter.next();
            __CLR5_1_1n5n5mxfoy2i6.R.inc(917);if ((((str == null || !opt.acceptsArg() || str.startsWith("-") && getOptions().hasOption(str))&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(918)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(919)==0&false)))
            {{
                __CLR5_1_1n5n5mxfoy2i6.R.inc(920);iter.previous();
                __CLR5_1_1n5n5mxfoy2i6.R.inc(921);break;
            }
            }__CLR5_1_1n5n5mxfoy2i6.R.inc(922);opt.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(str));
        }

        }__CLR5_1_1n5n5mxfoy2i6.R.inc(923);if ((((opt.getValues() == null && !opt.hasOptionalArg())&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(924)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(925)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(926);throw new MissingArgumentException(opt);
        }
    }}finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}

    /**
     * Process the Option specified by <code>arg</code> using the values
     * retrieved from the specified iterator <code>iter</code>.
     *
     * @param arg The String value representing an Option
     * @param iter The iterator over the flattened command line arguments.
     *
     * @throws ParseException if <code>arg</code> does not represent an Option
     */
    protected void processOption(String arg, ListIterator<String> iter) throws ParseException
    {try{__CLR5_1_1n5n5mxfoy2i6.R.inc(927);
        __CLR5_1_1n5n5mxfoy2i6.R.inc(928);boolean hasOption = getOptions().hasOption(arg);

        // if there is no option throw an UnrecognizedOptionException
        __CLR5_1_1n5n5mxfoy2i6.R.inc(929);if ((((!hasOption)&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(930)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(931)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(932);throw new UnrecognizedOptionException("Unrecognized option: " + arg, arg);
        }

        // get the option represented by arg
        }__CLR5_1_1n5n5mxfoy2i6.R.inc(933);Option opt = (Option) getOptions().getOption(arg).clone();
        
        __CLR5_1_1n5n5mxfoy2i6.R.inc(934);Required.update(getOptions(), opt, getRequiredOptions());
        
        // if the option takes an argument value
        __CLR5_1_1n5n5mxfoy2i6.R.inc(935);if ((((opt.hasArg())&&(__CLR5_1_1n5n5mxfoy2i6.R.iget(936)!=0|true))||(__CLR5_1_1n5n5mxfoy2i6.R.iget(937)==0&false)))
        {{
            __CLR5_1_1n5n5mxfoy2i6.R.inc(938);processArgs(opt, iter);
        }
        
        // set the option on the command line
        }__CLR5_1_1n5n5mxfoy2i6.R.inc(939);cmd.addOption(opt);
    }finally{__CLR5_1_1n5n5mxfoy2i6.R.flushNeeded();}}
}
