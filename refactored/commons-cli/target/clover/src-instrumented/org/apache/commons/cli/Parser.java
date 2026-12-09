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
{public static class __CLR5_1_1x2x2mxfs93yo{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,1296,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** commandline instance */
    protected CommandLine cmd;

    /** current Options */
    private Options options;

    /** list of required options strings */
    private List requiredOptions;

    protected void setOptions(Options options)
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1190);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1191);this.options = options;
        __CLR5_1_1x2x2mxfs93yo.R.inc(1192);this.requiredOptions = new ArrayList(options.getRequiredOptions());
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

    protected Options getOptions()
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1193);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1194);return options;
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

    protected List getRequiredOptions()
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1195);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1196);return requiredOptions;
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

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
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1197);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1198);return parse(options, arguments, null, false);
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

    /**
     * Parse the arguments according to the specified options and properties.
     *
     * @param options    the specified Options
     * @param arguments  the command line arguments
     * @param properties command line option name-value pairs
     * @return the parsed CommandLine
     * @throws ParseException if there are any problems encountered
     *                        while parsing the command line tokens.
     *
     * @since 1.1
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties) throws ParseException
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1199);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1200);return parse(options, arguments, properties, false);
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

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
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1201);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1202);return parse(options, arguments, null, stopAtNonOption);
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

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
     * @return the parsed CommandLine
     *
     * @throws ParseException if there are any problems encountered
     * while parsing the command line tokens.
     *
     * @since 1.1
     */
    public CommandLine parse(Options options, String[] arguments, Properties properties, boolean stopAtNonOption)
            throws ParseException
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1203);
        // clear out the data in options in case it's been used before (CLI-71)
        __CLR5_1_1x2x2mxfs93yo.R.inc(1204);for (Option opt : options.helpOptions())
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1205);opt.clearValues();
        }
        }__CLR5_1_1x2x2mxfs93yo.R.inc(1206);Required.clearSelections(options);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1207);setOptions(options);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1208);cmd = new CommandLine();
        __CLR5_1_1x2x2mxfs93yo.R.inc(1209);final String[] tokens = flatten(getOptions(), (((arguments == null )&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1210)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1211)==0&false))? new String[0] : arguments, stopAtNonOption);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1212);final ListIterator<String> iterator = Arrays.asList(tokens).listIterator();
        __CLR5_1_1x2x2mxfs93yo.R.inc(1213);while ((((iterator.hasNext())&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1214)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1215)==0&false)))
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1216);final String t = iterator.next();
            __CLR5_1_1x2x2mxfs93yo.R.inc(1217);if (((("--".equals(t) || stopAtNonOption && "-".equals(t))&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1218)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1219)==0&false)))
            {{
                __CLR5_1_1x2x2mxfs93yo.R.inc(1220);addRest(iterator);
            }
            }else {__CLR5_1_1x2x2mxfs93yo.R.inc(1221);if ((((t.startsWith("-") && !"-".equals(t) && (!stopAtNonOption || getOptions().hasOption(t)))&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1222)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1223)==0&false)))
            {{
                __CLR5_1_1x2x2mxfs93yo.R.inc(1224);processOption(t, iterator);
            }
            }else
            {{
                __CLR5_1_1x2x2mxfs93yo.R.inc(1225);cmd.addArg(t);
                __CLR5_1_1x2x2mxfs93yo.R.inc(1226);if ((((stopAtNonOption)&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1227)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1228)==0&false)))
                {{
                    __CLR5_1_1x2x2mxfs93yo.R.inc(1229);addRest(iterator);
                }
            }}
        }}}
        }__CLR5_1_1x2x2mxfs93yo.R.inc(1230);processProperties(properties);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1231);checkRequiredOptions();

        __CLR5_1_1x2x2mxfs93yo.R.inc(1232);return cmd;
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

    /** Every token left is an argument, but for any further "--". */
    private void addRest(final ListIterator<String> iterator)
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1233);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1234);while ((((iterator.hasNext())&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1235)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1236)==0&false)))
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1237);final String t = iterator.next();
            __CLR5_1_1x2x2mxfs93yo.R.inc(1238);if ((((!"--".equals(t))&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1239)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1240)==0&false)))
            {{
                __CLR5_1_1x2x2mxfs93yo.R.inc(1241);cmd.addArg(t);
            }
        }}
    }}finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

    /**
     * Sets the values of Options using the values in <code>properties</code>.
     *
     * @param properties The value properties to be processed.
     * @throws ParseException if there are any problems encountered
     *                        while processing the properties.
     */
    protected void processProperties(Properties properties) throws ParseException
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1242);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1243);if ((((properties == null)&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1244)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1245)==0&false)))
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1246);return;
        }
        }__CLR5_1_1x2x2mxfs93yo.R.inc(1247);for (Enumeration<?> e = properties.propertyNames(); (((e.hasMoreElements())&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1248)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1249)==0&false));)
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1250);final String name = e.nextElement().toString();
            __CLR5_1_1x2x2mxfs93yo.R.inc(1251);final Option opt = Defaults.pick(options, cmd, properties, name);
            __CLR5_1_1x2x2mxfs93yo.R.inc(1252);if ((((opt == null)&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1253)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1254)==0&false)))
            {{
                __CLR5_1_1x2x2mxfs93yo.R.inc(1255);continue;
            }
            }__CLR5_1_1x2x2mxfs93yo.R.inc(1256);if ((((opt.hasArg() && (opt.getValues() == null || opt.getValues().length == 0))&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1257)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1258)==0&false)))
            {{
                __CLR5_1_1x2x2mxfs93yo.R.inc(1259);try
                {
                    __CLR5_1_1x2x2mxfs93yo.R.inc(1260);opt.addValueForProcessing(properties.getProperty(name));
                }
                catch (RuntimeException exp) //NOPMD
                {
                    // a value the option cannot take is left out
                }
            }
            }__CLR5_1_1x2x2mxfs93yo.R.inc(1261);cmd.addOption(opt);
            __CLR5_1_1x2x2mxfs93yo.R.inc(1262);Required.update(getOptions(), opt, getRequiredOptions());
        }
    }}finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

    /**
     * Throws a {@link MissingOptionException} if all of the required options
     * are not present.
     *
     * @throws MissingOptionException if any of the required Options are not present.
     */
    protected void checkRequiredOptions() throws MissingOptionException
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1263);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1264);Required.check(getRequiredOptions());
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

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
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1265);
        // take values until a token is an option, or the option refuses a value
        __CLR5_1_1x2x2mxfs93yo.R.inc(1266);while ((((iter.hasNext())&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1267)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1268)==0&false)))
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1269);final String str = iter.next();
            __CLR5_1_1x2x2mxfs93yo.R.inc(1270);if ((((getOptions().hasOption(str) && str.startsWith("-"))&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1271)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1272)==0&false)))
            {{
                __CLR5_1_1x2x2mxfs93yo.R.inc(1273);iter.previous();
                __CLR5_1_1x2x2mxfs93yo.R.inc(1274);break;
            }
            }__CLR5_1_1x2x2mxfs93yo.R.inc(1275);try
            {
                __CLR5_1_1x2x2mxfs93yo.R.inc(1276);opt.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(str));
            }
            catch (RuntimeException exp)
            {
                // the option takes no (more) values: the token is not one of them
                __CLR5_1_1x2x2mxfs93yo.R.inc(1277);iter.previous();
                __CLR5_1_1x2x2mxfs93yo.R.inc(1278);break;
            }
        }

        }__CLR5_1_1x2x2mxfs93yo.R.inc(1279);if ((((opt.getValues() == null && !opt.hasOptionalArg())&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1280)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1281)==0&false)))
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1282);throw new MissingArgumentException(opt);
        }
    }}finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}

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
    {try{__CLR5_1_1x2x2mxfs93yo.R.inc(1283);
        __CLR5_1_1x2x2mxfs93yo.R.inc(1284);boolean hasOption = getOptions().hasOption(arg);

        // if there is no option throw an UnrecognizedOptionException
        __CLR5_1_1x2x2mxfs93yo.R.inc(1285);if ((((!hasOption)&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1286)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1287)==0&false)))
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1288);throw new UnrecognizedOptionException("Unrecognized option: " + arg, arg);
        }

        // get the option represented by arg
        }__CLR5_1_1x2x2mxfs93yo.R.inc(1289);Option opt = (Option) getOptions().getOption(arg).clone();
        
        __CLR5_1_1x2x2mxfs93yo.R.inc(1290);Required.update(getOptions(), opt, getRequiredOptions());
        
        // if the option takes an argument value
        __CLR5_1_1x2x2mxfs93yo.R.inc(1291);if ((((opt.hasArg())&&(__CLR5_1_1x2x2mxfs93yo.R.iget(1292)!=0|true))||(__CLR5_1_1x2x2mxfs93yo.R.iget(1293)==0&false)))
        {{
            __CLR5_1_1x2x2mxfs93yo.R.inc(1294);processArgs(opt, iter);
        }
        
        // set the option on the command line
        }__CLR5_1_1x2x2mxfs93yo.R.inc(1295);cmd.addOption(opt);
    }finally{__CLR5_1_1x2x2mxfs93yo.R.flushNeeded();}}
}
