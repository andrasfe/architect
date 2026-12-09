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
{public static class __CLR5_1_1qrqrmxfs93xr{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,1049,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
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
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(963);
        // ensure the consistency of the initial values
        __CLR5_1_1qrqrmxfs93xr.R.inc(964);reset();
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * private constructor to prevent instances being created
     */
    private OptionBuilder()
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(965);
        // hide the constructor
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * Resets the member variables to their default values.
     */
    private static void reset()
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(966);
        __CLR5_1_1qrqrmxfs93xr.R.inc(967);description = null;
        __CLR5_1_1qrqrmxfs93xr.R.inc(968);argName = null;
        __CLR5_1_1qrqrmxfs93xr.R.inc(969);longopt = null;
        __CLR5_1_1qrqrmxfs93xr.R.inc(970);type = String.class;
        __CLR5_1_1qrqrmxfs93xr.R.inc(971);required = false;
        __CLR5_1_1qrqrmxfs93xr.R.inc(972);numberOfArgs = Option.UNINITIALIZED;
        __CLR5_1_1qrqrmxfs93xr.R.inc(973);optionalArg = false;
        __CLR5_1_1qrqrmxfs93xr.R.inc(974);valuesep = (char) 0;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will have the following long option value.
     *
     * @param newLongopt the long option value
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withLongOpt(String newLongopt)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(975);
        __CLR5_1_1qrqrmxfs93xr.R.inc(976);OptionBuilder.longopt = newLongopt;

        __CLR5_1_1qrqrmxfs93xr.R.inc(977);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will require an argument value.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArg()
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(978);
        __CLR5_1_1qrqrmxfs93xr.R.inc(979);OptionBuilder.numberOfArgs = 1;

        __CLR5_1_1qrqrmxfs93xr.R.inc(980);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will require an argument value if
     * <code>hasArg</code> is true.
     *
     * @param hasArg if true then the Option has an argument value
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArg(boolean hasArg)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(981);
        __CLR5_1_1qrqrmxfs93xr.R.inc(982);OptionBuilder.numberOfArgs = (((hasArg )&&(__CLR5_1_1qrqrmxfs93xr.R.iget(983)!=0|true))||(__CLR5_1_1qrqrmxfs93xr.R.iget(984)==0&false))? 1 : Option.UNINITIALIZED;

        __CLR5_1_1qrqrmxfs93xr.R.inc(985);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will have the specified argument value name.
     *
     * @param name the name for the argument value
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withArgName(String name)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(986);
        __CLR5_1_1qrqrmxfs93xr.R.inc(987);OptionBuilder.argName = name;

        __CLR5_1_1qrqrmxfs93xr.R.inc(988);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will be required.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder isRequired()
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(989);
        __CLR5_1_1qrqrmxfs93xr.R.inc(990);OptionBuilder.required = true;

        __CLR5_1_1qrqrmxfs93xr.R.inc(991);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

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
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(992);
        __CLR5_1_1qrqrmxfs93xr.R.inc(993);OptionBuilder.valuesep = sep;

        __CLR5_1_1qrqrmxfs93xr.R.inc(994);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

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
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(995);
        __CLR5_1_1qrqrmxfs93xr.R.inc(996);OptionBuilder.valuesep = '=';

        __CLR5_1_1qrqrmxfs93xr.R.inc(997);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will be required if <code>required</code>
     * is true.
     *
     * @param newRequired if true then the Option is required
     * @return the OptionBuilder instance
     */
    public static OptionBuilder isRequired(boolean newRequired)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(998);
        __CLR5_1_1qrqrmxfs93xr.R.inc(999);OptionBuilder.required = newRequired;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1000);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created can have unlimited argument values.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArgs()
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1001);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1002);OptionBuilder.numberOfArgs = Option.UNLIMITED_VALUES;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1003);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created can have <code>num</code> argument values.
     *
     * @param num the number of args that the option can have
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasArgs(int num)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1004);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1005);OptionBuilder.numberOfArgs = num;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1006);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option can have an optional argument.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasOptionalArg()
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1007);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1008);OptionBuilder.numberOfArgs = 1;
        __CLR5_1_1qrqrmxfs93xr.R.inc(1009);OptionBuilder.optionalArg = true;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1010);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option can have an unlimited number of optional arguments.
     *
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasOptionalArgs()
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1011);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1012);OptionBuilder.numberOfArgs = Option.UNLIMITED_VALUES;
        __CLR5_1_1qrqrmxfs93xr.R.inc(1013);OptionBuilder.optionalArg = true;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1014);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option can have the specified number of optional arguments.
     *
     * @param numArgs - the maximum number of optional arguments
     * the next Option created can have.
     * @return the OptionBuilder instance
     */
    public static OptionBuilder hasOptionalArgs(int numArgs)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1015);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1016);OptionBuilder.numberOfArgs = numArgs;
        __CLR5_1_1qrqrmxfs93xr.R.inc(1017);OptionBuilder.optionalArg = true;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1018);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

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
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1019);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1020);return withType((Class<?>) newType);
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will have a value that will be an instance
     * of <code>type</code>.
     *
     * @param newType the type of the Options argument value
     * @return the OptionBuilder instance
     * @since 1.3
     */
    public static OptionBuilder withType(Class<?> newType)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1021);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1022);OptionBuilder.type = newType;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1023);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * The next Option created will have the specified description
     *
     * @param newDescription a description of the Option's purpose
     * @return the OptionBuilder instance
     */
    public static OptionBuilder withDescription(String newDescription)
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1024);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1025);OptionBuilder.description = newDescription;

        __CLR5_1_1qrqrmxfs93xr.R.inc(1026);return INSTANCE;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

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
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1027);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1028);return create(String.valueOf(opt));
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

    /**
     * Create an Option using the current settings
     *
     * @return the Option instance
     * @throws IllegalArgumentException if <code>longOpt</code> has not been set.
     */
    public static Option create() throws IllegalArgumentException
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1029);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1030);if ((((longopt == null)&&(__CLR5_1_1qrqrmxfs93xr.R.iget(1031)!=0|true))||(__CLR5_1_1qrqrmxfs93xr.R.iget(1032)==0&false)))
        {{
            __CLR5_1_1qrqrmxfs93xr.R.inc(1033);OptionBuilder.reset();
            __CLR5_1_1qrqrmxfs93xr.R.inc(1034);throw new IllegalArgumentException("must specify longopt");
        }

        }__CLR5_1_1qrqrmxfs93xr.R.inc(1035);return create(null);
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}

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
    {try{__CLR5_1_1qrqrmxfs93xr.R.inc(1036);
        __CLR5_1_1qrqrmxfs93xr.R.inc(1037);Option option = null;
        __CLR5_1_1qrqrmxfs93xr.R.inc(1038);try
        {
            // create the option
            __CLR5_1_1qrqrmxfs93xr.R.inc(1039);option = new Option(opt, description);

            // set the option properties
            __CLR5_1_1qrqrmxfs93xr.R.inc(1040);option.setLongOpt(longopt);
            __CLR5_1_1qrqrmxfs93xr.R.inc(1041);option.setRequired(required);
            __CLR5_1_1qrqrmxfs93xr.R.inc(1042);option.setOptionalArg(optionalArg);
            __CLR5_1_1qrqrmxfs93xr.R.inc(1043);option.setArgs(numberOfArgs);
            __CLR5_1_1qrqrmxfs93xr.R.inc(1044);option.setType(type);
            __CLR5_1_1qrqrmxfs93xr.R.inc(1045);option.setValueSeparator(valuesep);
            __CLR5_1_1qrqrmxfs93xr.R.inc(1046);option.setArgName(argName);
        }
        finally
        {
            // reset the OptionBuilder properties
            __CLR5_1_1qrqrmxfs93xr.R.inc(1047);OptionBuilder.reset();
        }

        // return the Option instance
        __CLR5_1_1qrqrmxfs93xr.R.inc(1048);return option;
    }finally{__CLR5_1_1qrqrmxfs93xr.R.flushNeeded();}}
}
