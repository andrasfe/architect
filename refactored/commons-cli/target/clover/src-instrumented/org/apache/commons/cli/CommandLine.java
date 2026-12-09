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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Properties;

/**
 * Represents list of arguments parsed against a {@link Options} descriptor.
 * <p>
 * It allows querying of a boolean {@link #hasOption(String opt)},
 * in addition to retrieving the {@link #getOptionValue(String opt)}
 * for options requiring arguments.
 * <p>
 * Additionally, any left-over or unrecognized arguments,
 * are available for further processing.
 *
 * @version $Id: CommandLine.java 1786144 2017-03-09 11:34:57Z britter $
 */
public class CommandLine implements Serializable
{public static class __CLR5_1_1yymxfoy2ek{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,132,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** The serial version UID. */
    private static final long serialVersionUID = 1L;

    /** the unrecognized options/arguments */
    private final List<String> args = new LinkedList<String>();

    /** the processed options */
    private final List<Option> options = new ArrayList<Option>();

    /**
     * Creates a command line.
     */
    protected CommandLine()
    {try{__CLR5_1_1yymxfoy2ek.R.inc(34);
        // nothing to do
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Query to see if an option has been set.
     *
     * @param opt Short name of the option
     * @return true if set, false if not
     */
    public boolean hasOption(String opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(35);
        __CLR5_1_1yymxfoy2ek.R.inc(36);return options.contains(resolveOption(opt));
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Query to see if an option has been set.
     *
     * @param opt character name of the option
     * @return true if set, false if not
     */
    public boolean hasOption(char opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(37);
        __CLR5_1_1yymxfoy2ek.R.inc(38);return hasOption(String.valueOf(opt));
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Return the <code>Object</code> type of this <code>Option</code>.
     *
     * @param opt the name of the option
     * @return the type of this <code>Option</code>
     * @deprecated due to System.err message. Instead use getParsedOptionValue(String)
     */
    @Deprecated
    public Object getOptionObject(String opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(39);
        __CLR5_1_1yymxfoy2ek.R.inc(40);try
        {
            __CLR5_1_1yymxfoy2ek.R.inc(41);return getParsedOptionValue(opt);
        }
        catch (ParseException pe)
        {
            __CLR5_1_1yymxfoy2ek.R.inc(42);System.err.println("Exception found converting " + opt + " to desired type: " + pe.getMessage());
            __CLR5_1_1yymxfoy2ek.R.inc(43);return null;
        }
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Return a version of this <code>Option</code> converted to a particular type. 
     *
     * @param opt the name of the option
     * @return the value parsed into a particular object
     * @throws ParseException if there are problems turning the option value into the desired type
     * @see PatternOptionBuilder
     * @since 1.2
     */
    public Object getParsedOptionValue(String opt) throws ParseException
    {try{__CLR5_1_1yymxfoy2ek.R.inc(44);
        __CLR5_1_1yymxfoy2ek.R.inc(45);String res = getOptionValue(opt);
        __CLR5_1_1yymxfoy2ek.R.inc(46);Option option = resolveOption(opt);
        
        __CLR5_1_1yymxfoy2ek.R.inc(47);if ((((option == null || res == null)&&(__CLR5_1_1yymxfoy2ek.R.iget(48)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(49)==0&false)))
        {{
            __CLR5_1_1yymxfoy2ek.R.inc(50);return null;
        }
        
        }__CLR5_1_1yymxfoy2ek.R.inc(51);return TypeHandler.createValue(res, option.getType());
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Return the <code>Object</code> type of this <code>Option</code>.
     *
     * @param opt the name of the option
     * @return the type of opt
     */
    public Object getOptionObject(char opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(52);
        __CLR5_1_1yymxfoy2ek.R.inc(53);return getOptionObject(String.valueOf(opt));
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieve the first argument, if any, of this option.
     *
     * @param opt the name of the option
     * @return Value of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String getOptionValue(String opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(54);
        __CLR5_1_1yymxfoy2ek.R.inc(55);String[] values = getOptionValues(opt);

        __CLR5_1_1yymxfoy2ek.R.inc(56);return ((((values == null) )&&(__CLR5_1_1yymxfoy2ek.R.iget(57)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(58)==0&false))? null : values[0];
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieve the first argument, if any, of this option.
     *
     * @param opt the character name of the option
     * @return Value of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String getOptionValue(char opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(59);
        __CLR5_1_1yymxfoy2ek.R.inc(60);return getOptionValue(String.valueOf(opt));
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieves the array of values, if any, of an option.
     *
     * @param opt string name of the option
     * @return Values of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String[] getOptionValues(String opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(61);
        __CLR5_1_1yymxfoy2ek.R.inc(62);List<String> values = new ArrayList<String>();

        __CLR5_1_1yymxfoy2ek.R.inc(63);for (Option option : options)
        {{
            __CLR5_1_1yymxfoy2ek.R.inc(64);if ((((opt.equals(option.getOpt()) || opt.equals(option.getLongOpt()))&&(__CLR5_1_1yymxfoy2ek.R.iget(65)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(66)==0&false)))
            {{
                __CLR5_1_1yymxfoy2ek.R.inc(67);values.addAll(option.getValuesList());
            }
        }}

        }__CLR5_1_1yymxfoy2ek.R.inc(68);return (((values.isEmpty() )&&(__CLR5_1_1yymxfoy2ek.R.iget(69)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(70)==0&false))? null : values.toArray(new String[values.size()]);
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Retrieves the option object given the long or short option as a String
     * 
     * @param opt short or long name of the option
     * @return Canonicalized option
     */
    private Option resolveOption(String opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(71);
        __CLR5_1_1yymxfoy2ek.R.inc(72);opt = Util.stripLeadingHyphens(opt);
        __CLR5_1_1yymxfoy2ek.R.inc(73);for (Option option : options)
        {{
            __CLR5_1_1yymxfoy2ek.R.inc(74);if ((((opt.equals(option.getOpt()))&&(__CLR5_1_1yymxfoy2ek.R.iget(75)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(76)==0&false)))
            {{
                __CLR5_1_1yymxfoy2ek.R.inc(77);return option;
            }

            }__CLR5_1_1yymxfoy2ek.R.inc(78);if ((((opt.equals(option.getLongOpt()))&&(__CLR5_1_1yymxfoy2ek.R.iget(79)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(80)==0&false)))
            {{
                __CLR5_1_1yymxfoy2ek.R.inc(81);return option;
            }

        }}
        }__CLR5_1_1yymxfoy2ek.R.inc(82);return null;
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieves the array of values, if any, of an option.
     *
     * @param opt character name of the option
     * @return Values of the argument if option is set, and has an argument,
     * otherwise null.
     */
    public String[] getOptionValues(char opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(83);
        __CLR5_1_1yymxfoy2ek.R.inc(84);return getOptionValues(String.valueOf(opt));
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieve the first argument, if any, of an option.
     *
     * @param opt name of the option
     * @param defaultValue is the default value to be returned if the option
     * is not specified
     * @return Value of the argument if option is set, and has an argument,
     * otherwise <code>defaultValue</code>.
     */
    public String getOptionValue(String opt, String defaultValue)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(85);
        __CLR5_1_1yymxfoy2ek.R.inc(86);String answer = getOptionValue(opt);

        __CLR5_1_1yymxfoy2ek.R.inc(87);return ((((answer != null) )&&(__CLR5_1_1yymxfoy2ek.R.iget(88)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(89)==0&false))? answer : defaultValue;
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieve the argument, if any, of an option.
     *
     * @param opt character name of the option
     * @param defaultValue is the default value to be returned if the option
     * is not specified
     * @return Value of the argument if option is set, and has an argument,
     * otherwise <code>defaultValue</code>.
     */
    public String getOptionValue(char opt, String defaultValue)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(90);
        __CLR5_1_1yymxfoy2ek.R.inc(91);return getOptionValue(String.valueOf(opt), defaultValue);
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Retrieve the map of values associated to the option. This is convenient
     * for options specifying Java properties like <tt>-Dparam1=value1
     * -Dparam2=value2</tt>. The first argument of the option is the key, and
     * the 2nd argument is the value. If the option has only one argument
     * (<tt>-Dfoo</tt>) it is considered as a boolean flag and the value is
     * <tt>"true"</tt>.
     *
     * @param opt name of the option
     * @return The Properties mapped by the option, never <tt>null</tt>
     *         even if the option doesn't exists
     * @since 1.2
     */
    public Properties getOptionProperties(String opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(92);
        __CLR5_1_1yymxfoy2ek.R.inc(93);Properties props = new Properties();

        __CLR5_1_1yymxfoy2ek.R.inc(94);for (Option option : options)
        {{
            __CLR5_1_1yymxfoy2ek.R.inc(95);if ((((opt.equals(option.getOpt()) || opt.equals(option.getLongOpt()))&&(__CLR5_1_1yymxfoy2ek.R.iget(96)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(97)==0&false)))
            {{
                __CLR5_1_1yymxfoy2ek.R.inc(98);List<String> values = option.getValuesList();
                __CLR5_1_1yymxfoy2ek.R.inc(99);if ((((values.size() >= 2)&&(__CLR5_1_1yymxfoy2ek.R.iget(100)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(101)==0&false)))
                {{
                    // use the first 2 arguments as the key/value pair
                    __CLR5_1_1yymxfoy2ek.R.inc(102);props.put(values.get(0), values.get(1));
                }
                }else {__CLR5_1_1yymxfoy2ek.R.inc(103);if ((((values.size() == 1)&&(__CLR5_1_1yymxfoy2ek.R.iget(104)!=0|true))||(__CLR5_1_1yymxfoy2ek.R.iget(105)==0&false)))
                {{
                    // no explicit value, handle it as a boolean
                    __CLR5_1_1yymxfoy2ek.R.inc(106);props.put(values.get(0), "true");
                }
            }}}
        }}

        }__CLR5_1_1yymxfoy2ek.R.inc(107);return props;
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieve any left-over non-recognized options and arguments
     *
     * @return remaining items passed in but not parsed as an array
     */
    public String[] getArgs()
    {try{__CLR5_1_1yymxfoy2ek.R.inc(108);
        __CLR5_1_1yymxfoy2ek.R.inc(109);String[] answer = new String[args.size()];

        __CLR5_1_1yymxfoy2ek.R.inc(110);args.toArray(answer);

        __CLR5_1_1yymxfoy2ek.R.inc(111);return answer;
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * Retrieve any left-over non-recognized options and arguments
     *
     * @return remaining items passed in but not parsed as a <code>List</code>.
     */
    public List<String> getArgList()
    {try{__CLR5_1_1yymxfoy2ek.R.inc(112);
        __CLR5_1_1yymxfoy2ek.R.inc(113);return args;
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /** 
     * jkeyes
     * - commented out until it is implemented properly
     * <p>Dump state, suitable for debugging.</p>
     *
     * @return Stringified form of this object
     */

    /*
    public String toString() {
        StringBuilder buf = new StringBuilder();
            
        buf.append("[ CommandLine: [ options: ");
        buf.append(options.toString());
        buf.append(" ] [ args: ");
        buf.append(args.toString());
        buf.append(" ] ]");
            
        return buf.toString();
    }
    */

    /**
     * Add left-over unrecognized option/argument.
     *
     * @param arg the unrecognized option/argument.
     */
    protected void addArg(String arg)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(114);
        __CLR5_1_1yymxfoy2ek.R.inc(115);args.add(arg);
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Add an option to the command line.  The values of the option are stored.
     *
     * @param opt the processed option
     */
    protected void addOption(Option opt)
    {try{__CLR5_1_1yymxfoy2ek.R.inc(116);
        __CLR5_1_1yymxfoy2ek.R.inc(117);options.add(opt);
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Returns an iterator over the Option members of CommandLine.
     *
     * @return an <code>Iterator</code> over the processed {@link Option}
     * members of this {@link CommandLine}
     */
    public Iterator<Option> iterator()
    {try{__CLR5_1_1yymxfoy2ek.R.inc(118);
        __CLR5_1_1yymxfoy2ek.R.inc(119);return options.iterator();
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * Returns an array of the processed {@link Option}s.
     *
     * @return an array of the processed {@link Option}s.
     */
    public Option[] getOptions()
    {try{__CLR5_1_1yymxfoy2ek.R.inc(120);
        __CLR5_1_1yymxfoy2ek.R.inc(121);Collection<Option> processed = options;

        // reinitialise array
        __CLR5_1_1yymxfoy2ek.R.inc(122);Option[] optionsArray = new Option[processed.size()];

        // return the array
        __CLR5_1_1yymxfoy2ek.R.inc(123);return processed.toArray(optionsArray);
    }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

    /**
     * A nested builder class to create <code>CommandLine</code> instance
     * using descriptive methods.
     * 
     * @since 1.4
     */
    public static final class Builder
    {
        /**
         * CommandLine that is being build by this Builder.
         */
        private final CommandLine commandLine = new CommandLine();

        /**
         * Add an option to the command line. The values of the option are stored.
         *
         * @param opt the processed option
         *
         * @return this Builder instance for method chaining.
         */
        public Builder addOption(Option opt)
        {try{__CLR5_1_1yymxfoy2ek.R.inc(124);
            __CLR5_1_1yymxfoy2ek.R.inc(125);commandLine.addOption(opt);
            __CLR5_1_1yymxfoy2ek.R.inc(126);return this;
        }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

        /**
         * Add left-over unrecognized option/argument.
         *
         * @param arg the unrecognized option/argument.
         *
         * @return this Builder instance for method chaining.
         */
        public Builder addArg(String arg)
        {try{__CLR5_1_1yymxfoy2ek.R.inc(127);
            __CLR5_1_1yymxfoy2ek.R.inc(128);commandLine.addArg(arg);
            __CLR5_1_1yymxfoy2ek.R.inc(129);return this;
        }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}

        public CommandLine build()
        {try{__CLR5_1_1yymxfoy2ek.R.inc(130);
            __CLR5_1_1yymxfoy2ek.R.inc(131);return commandLine;
        }finally{__CLR5_1_1yymxfoy2ek.R.flushNeeded();}}
    }
}
