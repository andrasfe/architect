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

/**
 * OptionBuilder allows the user to create Options using descriptive methods.
 * <p>
 * Details on the Builder pattern can be found at
 * <a href="http://c2.com/cgi-bin/wiki?BuilderPattern">http://c2.com/cgi-bin/wiki?BuilderPattern</a>.
 * <p>
 * This class is NOT thread safe. See <a href="https://issues.apache.org/jira/browse/CLI-209">CLI-209</a>
 * 
 * @version $Id: OptionBuilder.java 1677400 2015-05-03 13:46:08Z britter $
 * @since 1.0
 * @deprecated since 1.3, use {@link Option#builder(String)} instead
 */
@Deprecated
public final class OptionBuilder
{public static class __CLR5_1_1j3j3mxfqcnwr{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,773,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** long option */
    private static String longopt;

    /** option description */
    private static String description;

    /** argument name */
    private static String argName;

    /** is required? */
    private static boolean required;

    /** the number of arguments */
    private static int numberOfArgs = Option.UNINITIALIZED;

    /** option type */
    private static Class<?> type;

    /** option can have an optional argument value */
    private static boolean optionalArg;

    /** value separator for argument value */
    private static char valuesep;

    /** option builder instance */
    private static final OptionBuilder INSTANCE = new OptionBuilder();

    static
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(687);
        // ensure the consistency of the initial values
        __CLR5_1_1j3j3mxfqcnwr.R.inc(688);reset();
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * private constructor to prevent instances being created
     */
    private OptionBuilder()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(689);
        // hide the constructor
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * Resets the member variables to their default values.
     */
    private static void reset()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(690);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(691);description = null;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(692);argName = null;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(693);longopt = null;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(694);type = String.class;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(695);required = false;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(696);numberOfArgs = Option.UNINITIALIZED;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(697);optionalArg = false;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(698);valuesep = (char) 0;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will have the following long option value.
     *
     * @param newLongopt the long option value
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withLongOpt(String newLongopt)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(699);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(700);OptionBuilder.longopt = newLongopt;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(701);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will require an argument value.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArg()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(702);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(703);OptionBuilder.numberOfArgs = 1;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(704);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will require an argument value if
     * <code>hasArg</code> is true.
     *
     * @param hasArg if true then the Option has an argument value
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArg(boolean hasArg)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(705);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(706);OptionBuilder.numberOfArgs = (((hasArg )&&(__CLR5_1_1j3j3mxfqcnwr.R.iget(707)!=0|true))||(__CLR5_1_1j3j3mxfqcnwr.R.iget(708)==0&false))? 1 : Option.UNINITIALIZED;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(709);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will have the specified argument value name.
     *
     * @param name the name for the argument value
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withArgName(String name)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(710);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(711);OptionBuilder.argName = name;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(712);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will be required.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder isRequired()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(713);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(714);OptionBuilder.required = true;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(715);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created uses <code>sep</code> as a means to
     * separate argument values.
     * <p>
     * <b>Example:</b>
     * <pre>
     * Option opt = OptionBuilder.withValueSeparator('=')
     *                           .create('D');
     *
     * String args = "-Dkey=value";
     * CommandLine line = parser.parse(args);
     * String propertyName = opt.getValue(0);  // will be "key"
     * String propertyValue = opt.getValue(1); // will be "value"
     * </pre>
     *
     * @param sep The value separator to be used for the argument values.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withValueSeparator(char sep)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(716);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(717);OptionBuilder.valuesep = sep;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(718);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created uses '<code>=</code>' as a means to
     * separate argument values.
     *
     * <b>Example:</b>
     * <pre>
     * Option opt = OptionBuilder.withValueSeparator()
     *                           .create('D');
     *
     * CommandLine line = parser.parse(args);
     * String propertyName = opt.getValue(0);
     * String propertyValue = opt.getValue(1);
     * </pre>
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withValueSeparator()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(719);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(720);OptionBuilder.valuesep = '=';

        __CLR5_1_1j3j3mxfqcnwr.R.inc(721);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will be required if <code>required</code>
     * is true.
     *
     * @param newRequired if true then the Option is required
     * @return the OptionBuilder instance
     */
    public static OptionBuilder isRequired(boolean newRequired)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(722);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(723);OptionBuilder.required = newRequired;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(724);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created can have unlimited argument values.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArgs()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(725);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(726);OptionBuilder.numberOfArgs = Option.UNLIMITED_VALUES;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(727);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created can have <code>num</code> argument values.
     *
     * @param num the number of args that the option can have
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArgs(int num)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(728);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(729);OptionBuilder.numberOfArgs = num;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(730);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option can have an optional argument.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasOptionalArg()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(731);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(732);OptionBuilder.numberOfArgs = 1;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(733);OptionBuilder.optionalArg = true;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(734);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option can have an unlimited number of optional arguments.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasOptionalArgs()
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(735);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(736);OptionBuilder.numberOfArgs = Option.UNLIMITED_VALUES;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(737);OptionBuilder.optionalArg = true;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(738);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option can have the specified number of optional arguments.
     *
     * @param numArgs - the maximum number of optional arguments
     * the next Option created can have.
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasOptionalArgs(int numArgs)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(739);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(740);OptionBuilder.numberOfArgs = numArgs;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(741);OptionBuilder.optionalArg = true;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(742);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will have a value that will be an instance
     * of <code>type</code>.
     * <p>
     * <b>Note:</b> this method is kept for binary compatibility and the
     * input type is supposed to be a {@link Class} object. 
     *
     * @param newType the type of the Options argument value
     * @return the OptionBuilder instance
     * @deprecated since 1.3, use {@link #withType(Class)} instead
     */
    @Deprecated
    public static OptionBuilder withType(Object newType)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(743);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(744);return withType((Class<?>) newType);
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will have a value that will be an instance
     * of <code>type</code>.
     *
     * @param newType the type of the Options argument value
     * @return the OptionBuilder instance
     * @since 1.3
     */
    public static OptionBuilder withType(Class<?> newType)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(745);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(746);OptionBuilder.type = newType;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(747);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * The next Option created will have the specified description
     *
     * @param newDescription a description of the Option's purpose
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withDescription(String newDescription)
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(748);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(749);OptionBuilder.description = newDescription;

        __CLR5_1_1j3j3mxfqcnwr.R.inc(750);return INSTANCE;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * Create an Option using the current settings and with
     * the specified Option <code>char</code>.
     *
     * @param opt the character representation of the Option
     * @return the Option instance
     * @throws IllegalArgumentException if <code>opt</code> is not
     * a valid character.  See Option.
     */
    public static Option create(char opt) throws IllegalArgumentException
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(751);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(752);return create(String.valueOf(opt));
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * Create an Option using the current settings
     *
     * @return the Option instance
     * @throws IllegalArgumentException if <code>longOpt</code> has not been set.
     */
    public static Option create() throws IllegalArgumentException
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(753);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(754);if ((((longopt == null)&&(__CLR5_1_1j3j3mxfqcnwr.R.iget(755)!=0|true))||(__CLR5_1_1j3j3mxfqcnwr.R.iget(756)==0&false)))
        {{
            __CLR5_1_1j3j3mxfqcnwr.R.inc(757);OptionBuilder.reset();
            __CLR5_1_1j3j3mxfqcnwr.R.inc(758);throw new IllegalArgumentException("must specify longopt");
        }

        }__CLR5_1_1j3j3mxfqcnwr.R.inc(759);return create(null);
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}

    /**
     * Create an Option using the current settings and with
     * the specified Option <code>char</code>.
     *
     * @param opt the <code>java.lang.String</code> representation
     * of the Option
     * @return the Option instance
     * @throws IllegalArgumentException if <code>opt</code> is not
     * a valid character.  See Option.
     */
    public static Option create(String opt) throws IllegalArgumentException
    {try{__CLR5_1_1j3j3mxfqcnwr.R.inc(760);
        __CLR5_1_1j3j3mxfqcnwr.R.inc(761);Option option = null;
        __CLR5_1_1j3j3mxfqcnwr.R.inc(762);try
        {
            // create the option
            __CLR5_1_1j3j3mxfqcnwr.R.inc(763);option = new Option(opt, description);

            // set the option properties
            __CLR5_1_1j3j3mxfqcnwr.R.inc(764);option.setLongOpt(longopt);
            __CLR5_1_1j3j3mxfqcnwr.R.inc(765);option.setRequired(required);
            __CLR5_1_1j3j3mxfqcnwr.R.inc(766);option.setOptionalArg(optionalArg);
            __CLR5_1_1j3j3mxfqcnwr.R.inc(767);option.setArgs(numberOfArgs);
            __CLR5_1_1j3j3mxfqcnwr.R.inc(768);option.setType(type);
            __CLR5_1_1j3j3mxfqcnwr.R.inc(769);option.setValueSeparator(valuesep);
            __CLR5_1_1j3j3mxfqcnwr.R.inc(770);option.setArgName(argName);
        }
        finally
        {
            // reset the OptionBuilder properties
            __CLR5_1_1j3j3mxfqcnwr.R.inc(771);OptionBuilder.reset();
        }

        // return the Option instance
        __CLR5_1_1j3j3mxfqcnwr.R.inc(772);return option;
    }finally{__CLR5_1_1j3j3mxfqcnwr.R.flushNeeded();}}
}
