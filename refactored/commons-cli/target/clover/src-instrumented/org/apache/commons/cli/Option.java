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
import java.util.List;

/**
 * Describes a single command-line option.  It maintains
 * information regarding the short-name of the option, the long-name,
 * if any exists, a flag indicating if an argument is required for
 * this option, and a self-documenting description of the option.
 * <p>
 * An Option is not created independently, but is created through
 * an instance of {@link Options}. An Option is required to have
 * at least a short or a long-name.
 * <p>
 * <b>Note:</b> once an {@link Option} has been added to an instance
 * of {@link Options}, it's required flag may not be changed anymore.
 *
 * @see org.apache.commons.cli.Options
 * @see org.apache.commons.cli.CommandLine
 *
 * @version $Id: Option.java 1756753 2016-08-18 10:18:43Z britter $
 */
public class Option implements Cloneable, Serializable
{public static class __CLR5_1_1aeaemxfoy2gm{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,609,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** constant that specifies the number of argument values has not been specified */
    public static final int UNINITIALIZED = -1;

    /** constant that specifies the number of argument values is infinite */
    public static final int UNLIMITED_VALUES = -2;

    /** The serial version UID. */
    private static final long serialVersionUID = 1L;

    /** the name of the option */
    private final String opt;

    /** the long representation of the option */
    private String longOpt;

    /** the name of the argument for this option */
    private String argName;

    /** description of the option */
    private String description;

    /** specifies whether this option is required to be present */
    private boolean required;

    /** specifies whether the argument value of this Option is optional */
    private boolean optionalArg;

    /** the number of argument values this option can have */
    private int numberOfArgs = UNINITIALIZED;

    /** the type of this Option */
    private Class<?> type = String.class;

    /** the list of argument values **/
    private List<String> values = new ArrayList<String>();

    /** the character that is the value separator */
    private char valuesep;

    /**
     * Private constructor used by the nested Builder class.
     * 
     * @param builder builder used to create this option
     */
    private Option(final Builder builder)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(374);
        __CLR5_1_1aeaemxfoy2gm.R.inc(375);this.argName = builder.argName;
        __CLR5_1_1aeaemxfoy2gm.R.inc(376);this.description = builder.description;
        __CLR5_1_1aeaemxfoy2gm.R.inc(377);this.longOpt = builder.longOpt;
        __CLR5_1_1aeaemxfoy2gm.R.inc(378);this.numberOfArgs = builder.numberOfArgs;
        __CLR5_1_1aeaemxfoy2gm.R.inc(379);this.opt = builder.opt;
        __CLR5_1_1aeaemxfoy2gm.R.inc(380);this.optionalArg = builder.optionalArg;
        __CLR5_1_1aeaemxfoy2gm.R.inc(381);this.required = builder.required;
        __CLR5_1_1aeaemxfoy2gm.R.inc(382);this.type = builder.type;
        __CLR5_1_1aeaemxfoy2gm.R.inc(383);this.valuesep = builder.valuesep;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
    
    /**
     * Creates an Option using the specified parameters.
     * The option does not take an argument.
     *
     * @param opt short representation of the option
     * @param description describes the function of the option
     *
     * @throws IllegalArgumentException if there are any non valid
     * Option characters in <code>opt</code>.
     */
    public Option(String opt, String description) throws IllegalArgumentException
    {
        this(opt, null, false, description);__CLR5_1_1aeaemxfoy2gm.R.inc(385);try{__CLR5_1_1aeaemxfoy2gm.R.inc(384);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Creates an Option using the specified parameters.
     *
     * @param opt short representation of the option
     * @param hasArg specifies whether the Option takes an argument or not
     * @param description describes the function of the option
     *
     * @throws IllegalArgumentException if there are any non valid
     * Option characters in <code>opt</code>.
     */
    public Option(String opt, boolean hasArg, String description) throws IllegalArgumentException
    {
        this(opt, null, hasArg, description);__CLR5_1_1aeaemxfoy2gm.R.inc(387);try{__CLR5_1_1aeaemxfoy2gm.R.inc(386);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Creates an Option using the specified parameters.
     *
     * @param opt short representation of the option
     * @param longOpt the long representation of the option
     * @param hasArg specifies whether the Option takes an argument or not
     * @param description describes the function of the option
     *
     * @throws IllegalArgumentException if there are any non valid
     * Option characters in <code>opt</code>.
     */
    public Option(String opt, String longOpt, boolean hasArg, String description)
           throws IllegalArgumentException
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(388);
        // ensure that the option is valid
        __CLR5_1_1aeaemxfoy2gm.R.inc(389);OptionValidator.validateOption(opt);

        __CLR5_1_1aeaemxfoy2gm.R.inc(390);this.opt = opt;
        __CLR5_1_1aeaemxfoy2gm.R.inc(391);this.longOpt = longOpt;

        // if hasArg is set then the number of arguments is 1
        __CLR5_1_1aeaemxfoy2gm.R.inc(392);if ((((hasArg)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(393)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(394)==0&false)))
        {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(395);this.numberOfArgs = 1;
        }

        }__CLR5_1_1aeaemxfoy2gm.R.inc(396);this.description = description;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns the id of this Option.  This is only set when the
     * Option shortOpt is a single character.  This is used for switch
     * statements.
     *
     * @return the id of this Option
     */
    public int getId()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(397);
        __CLR5_1_1aeaemxfoy2gm.R.inc(398);final String key = (((opt == null )&&(__CLR5_1_1aeaemxfoy2gm.R.iget(399)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(400)==0&false))? longOpt : opt;
        __CLR5_1_1aeaemxfoy2gm.R.inc(401);return key.charAt(0);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns the 'unique' Option identifier.
     * 
     * @return the 'unique' Option identifier
     */
    String getKey()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(402);
        // if 'opt' is null, then it is a 'long' option
        __CLR5_1_1aeaemxfoy2gm.R.inc(403);return ((((opt == null) )&&(__CLR5_1_1aeaemxfoy2gm.R.iget(404)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(405)==0&false))? longOpt : opt;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Retrieve the name of this Option.
     *
     * It is this String which can be used with
     * {@link CommandLine#hasOption(String opt)} and
     * {@link CommandLine#getOptionValue(String opt)} to check
     * for existence and argument.
     *
     * @return The name of this option
     */
    public String getOpt()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(406);
        __CLR5_1_1aeaemxfoy2gm.R.inc(407);return opt;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Retrieve the type of this Option.
     * 
     * @return The type of this option
     */
    public Object getType()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(408);
        __CLR5_1_1aeaemxfoy2gm.R.inc(409);return type;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets the type of this Option.
     * <p>
     * <b>Note:</b> this method is kept for binary compatibility and the
     * input type is supposed to be a {@link Class} object. 
     *
     * @param type the type of this Option
     * @deprecated since 1.3, use {@link #setType(Class)} instead
     */
    @Deprecated
    public void setType(Object type)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(410);
        __CLR5_1_1aeaemxfoy2gm.R.inc(411);setType((Class<?>) type);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets the type of this Option.
     *
     * @param type the type of this Option
     * @since 1.3
     */
    public void setType(Class<?> type)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(412);
        __CLR5_1_1aeaemxfoy2gm.R.inc(413);this.type = type;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Retrieve the long name of this Option.
     *
     * @return Long name of this option, or null, if there is no long name
     */
    public String getLongOpt()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(414);
        __CLR5_1_1aeaemxfoy2gm.R.inc(415);return longOpt;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets the long name of this Option.
     *
     * @param longOpt the long name of this Option
     */
    public void setLongOpt(String longOpt)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(416);
        __CLR5_1_1aeaemxfoy2gm.R.inc(417);this.longOpt = longOpt;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets whether this Option can have an optional argument.
     *
     * @param optionalArg specifies whether the Option can have
     * an optional argument.
     */
    public void setOptionalArg(boolean optionalArg)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(418);
        __CLR5_1_1aeaemxfoy2gm.R.inc(419);this.optionalArg = optionalArg;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * @return whether this Option can have an optional argument
     */
    public boolean hasOptionalArg()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(420);
        __CLR5_1_1aeaemxfoy2gm.R.inc(421);return optionalArg;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Query to see if this Option has a long name
     *
     * @return boolean flag indicating existence of a long name
     */
    public boolean hasLongOpt()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(422);
        __CLR5_1_1aeaemxfoy2gm.R.inc(423);return longOpt != null;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Query to see if this Option requires an argument
     *
     * @return boolean flag indicating if an argument is required
     */
    public boolean hasArg()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(424);
        __CLR5_1_1aeaemxfoy2gm.R.inc(425);return numberOfArgs > 0 || numberOfArgs == UNLIMITED_VALUES;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Retrieve the self-documenting description of this Option
     *
     * @return The string description of this option
     */
    public String getDescription()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(426);
        __CLR5_1_1aeaemxfoy2gm.R.inc(427);return description;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets the self-documenting description of this Option
     *
     * @param description The description of this option
     * @since 1.1
     */
    public void setDescription(String description)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(428);
        __CLR5_1_1aeaemxfoy2gm.R.inc(429);this.description = description;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Query to see if this Option is mandatory
     *
     * @return boolean flag indicating whether this Option is mandatory
     */
    public boolean isRequired()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(430);
        __CLR5_1_1aeaemxfoy2gm.R.inc(431);return required;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets whether this Option is mandatory.
     *
     * @param required specifies whether this Option is mandatory
     */
    public void setRequired(boolean required)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(432);
        __CLR5_1_1aeaemxfoy2gm.R.inc(433);this.required = required;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets the display name for the argument value.
     *
     * @param argName the display name for the argument value.
     */
    public void setArgName(String argName)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(434);
        __CLR5_1_1aeaemxfoy2gm.R.inc(435);this.argName = argName;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Gets the display name for the argument value.
     *
     * @return the display name for the argument value.
     */
    public String getArgName()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(436);
        __CLR5_1_1aeaemxfoy2gm.R.inc(437);return argName;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns whether the display name for the argument value has been set.
     *
     * @return if the display name for the argument value has been set.
     */
    public boolean hasArgName()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(438);
        __CLR5_1_1aeaemxfoy2gm.R.inc(439);return argName != null && !argName.isEmpty();
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Query to see if this Option can take many values.
     *
     * @return boolean flag indicating if multiple values are allowed
     */
    public boolean hasArgs()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(440);
        __CLR5_1_1aeaemxfoy2gm.R.inc(441);return numberOfArgs > 1 || numberOfArgs == UNLIMITED_VALUES;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Sets the number of argument values this Option can take.
     *
     * @param num the number of argument values
     */
    public void setArgs(int num)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(442);
        __CLR5_1_1aeaemxfoy2gm.R.inc(443);this.numberOfArgs = num;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Sets the value separator.  For example if the argument value
     * was a Java property, the value separator would be '='.
     *
     * @param sep The value separator.
     */
    public void setValueSeparator(char sep)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(444);
        __CLR5_1_1aeaemxfoy2gm.R.inc(445);this.valuesep = sep;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns the value separator character.
     *
     * @return the value separator character.
     */
    public char getValueSeparator()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(446);
        __CLR5_1_1aeaemxfoy2gm.R.inc(447);return valuesep;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Return whether this Option has specified a value separator.
     * 
     * @return whether this Option has specified a value separator.
     * @since 1.1
     */
    public boolean hasValueSeparator()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(448);
        __CLR5_1_1aeaemxfoy2gm.R.inc(449);return valuesep > 0;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Returns the number of argument values this Option can take.
     * 
     * <p>
     * A value equal to the constant {@link #UNINITIALIZED} (= -1) indicates
     * the number of arguments has not been specified.
     * A value equal to the constant {@link #UNLIMITED_VALUES} (= -2) indicates
     * that this options takes an unlimited amount of values.
     * </p>
     *
     * @return num the number of argument values
     * @see #UNINITIALIZED
     * @see #UNLIMITED_VALUES
     */
    public int getArgs()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(450);
        __CLR5_1_1aeaemxfoy2gm.R.inc(451);return numberOfArgs;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Adds the specified value to this Option.
     * 
     * @param value is a/the value of this Option
     */
    void addValueForProcessing(String value)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(452);
        __CLR5_1_1aeaemxfoy2gm.R.inc(453);if ((((numberOfArgs == UNINITIALIZED)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(454)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(455)==0&false)))
        {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(456);throw new RuntimeException("NO_ARGS_ALLOWED");
        }
        }__CLR5_1_1aeaemxfoy2gm.R.inc(457);processValue(value);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Processes the value.  If this Option has a value separator
     * the value will have to be parsed into individual tokens.  When
     * n-1 tokens have been processed and there are more value separators
     * in the value, parsing is ceased and the remaining characters are
     * added as a single token.
     *
     * @param value The String to be processed.
     *
     * @since 1.0.1
     */
    private void processValue(String value)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(458);
        // this Option has a separator character
        __CLR5_1_1aeaemxfoy2gm.R.inc(459);if ((((hasValueSeparator())&&(__CLR5_1_1aeaemxfoy2gm.R.iget(460)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(461)==0&false)))
        {{
            // get the separator character
            __CLR5_1_1aeaemxfoy2gm.R.inc(462);char sep = getValueSeparator();

            // store the index for the value separator
            __CLR5_1_1aeaemxfoy2gm.R.inc(463);int index = value.indexOf(sep);

            // while there are more value separators
            __CLR5_1_1aeaemxfoy2gm.R.inc(464);while ((((index != -1)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(465)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(466)==0&false)))
            {{
                // next value to be added 
                __CLR5_1_1aeaemxfoy2gm.R.inc(467);if ((((values.size() == numberOfArgs - 1)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(468)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(469)==0&false)))
                {{
                    __CLR5_1_1aeaemxfoy2gm.R.inc(470);break;
                }

                // store
                }__CLR5_1_1aeaemxfoy2gm.R.inc(471);add(value.substring(0, index));

                // parse
                __CLR5_1_1aeaemxfoy2gm.R.inc(472);value = value.substring(index + 1);

                // get new index
                __CLR5_1_1aeaemxfoy2gm.R.inc(473);index = value.indexOf(sep);
            }
        }}

        // store the actual value or the last value that has been parsed
        }__CLR5_1_1aeaemxfoy2gm.R.inc(474);add(value);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Add the value to this Option.  If the number of arguments
     * is greater than zero and there is enough space in the list then
     * add the value.  Otherwise, throw a runtime exception.
     *
     * @param value The value to be added to this Option
     *
     * @since 1.0.1
     */
    private void add(String value)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(475);
        __CLR5_1_1aeaemxfoy2gm.R.inc(476);if ((((!acceptsArg())&&(__CLR5_1_1aeaemxfoy2gm.R.iget(477)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(478)==0&false)))
        {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(479);throw new RuntimeException("Cannot add value, list full.");
        }

        // store value
        }__CLR5_1_1aeaemxfoy2gm.R.inc(480);values.add(value);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns the specified value of this Option or 
     * <code>null</code> if there is no value.
     *
     * @return the value/first value of this Option or 
     * <code>null</code> if there is no value.
     */
    public String getValue()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(481);
        __CLR5_1_1aeaemxfoy2gm.R.inc(482);return (((hasNoValues() )&&(__CLR5_1_1aeaemxfoy2gm.R.iget(483)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(484)==0&false))? null : values.get(0);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns the specified value of this Option or 
     * <code>null</code> if there is no value.
     *
     * @param index The index of the value to be returned.
     *
     * @return the specified value of this Option or 
     * <code>null</code> if there is no value.
     *
     * @throws IndexOutOfBoundsException if index is less than 1
     * or greater than the number of the values for this Option.
     */
    public String getValue(int index) throws IndexOutOfBoundsException
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(485);
        __CLR5_1_1aeaemxfoy2gm.R.inc(486);return (((hasNoValues() )&&(__CLR5_1_1aeaemxfoy2gm.R.iget(487)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(488)==0&false))? null : values.get(index);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns the value/first value of this Option or the 
     * <code>defaultValue</code> if there is no value.
     *
     * @param defaultValue The value to be returned if there
     * is no value.
     *
     * @return the value/first value of this Option or the 
     * <code>defaultValue</code> if there are no values.
     */
    public String getValue(String defaultValue)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(489);
        __CLR5_1_1aeaemxfoy2gm.R.inc(490);String value = getValue();

        __CLR5_1_1aeaemxfoy2gm.R.inc(491);return ((((value != null) )&&(__CLR5_1_1aeaemxfoy2gm.R.iget(492)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(493)==0&false))? value : defaultValue;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Return the values of this Option as a String array 
     * or null if there are no values
     *
     * @return the values of this Option as a String array 
     * or null if there are no values
     */
    public String[] getValues()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(494);
        __CLR5_1_1aeaemxfoy2gm.R.inc(495);return (((hasNoValues() )&&(__CLR5_1_1aeaemxfoy2gm.R.iget(496)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(497)==0&false))? null : values.toArray(new String[values.size()]);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * @return the values of this Option as a List
     * or null if there are no values
     */
    public List<String> getValuesList()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(498);
        __CLR5_1_1aeaemxfoy2gm.R.inc(499);return values;
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /** 
     * Dump state, suitable for debugging.
     *
     * @return Stringified form of this object
     */
    @Override
    public String toString()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(500);
        __CLR5_1_1aeaemxfoy2gm.R.inc(501);final StringBuilder buf = new StringBuilder("[ option: ").append(opt);
        __CLR5_1_1aeaemxfoy2gm.R.inc(502);if ((((longOpt != null)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(503)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(504)==0&false))) {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(505);buf.append(' ').append(longOpt);
        }
        }__CLR5_1_1aeaemxfoy2gm.R.inc(506);buf.append(' ');
        __CLR5_1_1aeaemxfoy2gm.R.inc(507);if ((((hasArgs())&&(__CLR5_1_1aeaemxfoy2gm.R.iget(508)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(509)==0&false))) {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(510);buf.append("[ARG...]");
        } }else {__CLR5_1_1aeaemxfoy2gm.R.inc(511);if ((((hasArg())&&(__CLR5_1_1aeaemxfoy2gm.R.iget(512)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(513)==0&false))) {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(514);buf.append(" [ARG]");
        }
        }}__CLR5_1_1aeaemxfoy2gm.R.inc(515);buf.append(" :: ").append(description);
        __CLR5_1_1aeaemxfoy2gm.R.inc(516);if ((((type != null)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(517)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(518)==0&false))) {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(519);buf.append(" :: ").append(type);
        }
        }__CLR5_1_1aeaemxfoy2gm.R.inc(520);return buf.append(" ]").toString();
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Returns whether this Option has any values.
     *
     * @return whether this Option has any values.
     */
    private boolean hasNoValues()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(521);
        __CLR5_1_1aeaemxfoy2gm.R.inc(522);return values.isEmpty();
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    @Override
    public boolean equals(Object o)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(523);
        __CLR5_1_1aeaemxfoy2gm.R.inc(524);if ((((this == o)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(525)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(526)==0&false))) {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(527);return true;
        }
        }__CLR5_1_1aeaemxfoy2gm.R.inc(528);if ((((o == null || getClass() != o.getClass())&&(__CLR5_1_1aeaemxfoy2gm.R.iget(529)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(530)==0&false))) {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(531);return false;
        }
        }__CLR5_1_1aeaemxfoy2gm.R.inc(532);final Option other = (Option) o;
        __CLR5_1_1aeaemxfoy2gm.R.inc(533);return java.util.Objects.equals(opt, other.opt) && java.util.Objects.equals(longOpt, other.longOpt);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    @Override
    public int hashCode()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(534);
        __CLR5_1_1aeaemxfoy2gm.R.inc(535);return java.util.Objects.hash(opt, longOpt);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * A rather odd clone method - due to incorrect code in 1.0 it is public 
     * and in 1.1 rather than throwing a CloneNotSupportedException it throws 
     * a RuntimeException so as to maintain backwards compat at the API level. 
     *
     * After calling this method, it is very likely you will want to call 
     * clearValues(). 
     *
     * @return a clone of this Option instance
     * @throws RuntimeException if a {@link CloneNotSupportedException} has been thrown
     * by {@code super.clone()}
     */
    @Override
    public Object clone()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(536);
        __CLR5_1_1aeaemxfoy2gm.R.inc(537);try
        {
            __CLR5_1_1aeaemxfoy2gm.R.inc(538);Option option = (Option) super.clone();
            __CLR5_1_1aeaemxfoy2gm.R.inc(539);option.values = new ArrayList<String>(values);
            __CLR5_1_1aeaemxfoy2gm.R.inc(540);return option;
        }
        catch (CloneNotSupportedException cnse)
        {
            __CLR5_1_1aeaemxfoy2gm.R.inc(541);throw new RuntimeException("A CloneNotSupportedException was thrown: " + cnse.getMessage());
        }
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Clear the Option values. After a parse is complete, these are left with
     * data in them and they need clearing if another parse is done.
     *
     * See: <a href="https://issues.apache.org/jira/browse/CLI-71">CLI-71</a>
     */
    void clearValues()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(542);
        __CLR5_1_1aeaemxfoy2gm.R.inc(543);values.clear();
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * This method is not intended to be used. It was a piece of internal 
     * API that was made public in 1.0. It currently throws an UnsupportedOperationException.
     *
     * @param value the value to add
     * @return always throws an {@link UnsupportedOperationException}
     * @throws UnsupportedOperationException always
     * @deprecated
     */
    @Deprecated
    public boolean addValue(String value)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(544);
        __CLR5_1_1aeaemxfoy2gm.R.inc(545);throw new UnsupportedOperationException("The addValue method is not intended for client use. "
                + "Subclasses should use the addValueForProcessing method instead. ");
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Tells if the option can accept more arguments.
     * 
     * @return false if the maximum number of arguments is reached
     * @since 1.3
     */
    boolean acceptsArg()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(546);
        __CLR5_1_1aeaemxfoy2gm.R.inc(547);return (hasArg() || hasOptionalArg()) && (numberOfArgs <= 0 || values.size() < numberOfArgs);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

    /**
     * Tells if the option requires more arguments to be valid.
     * 
     * @return false if the option doesn't require more arguments
     * @since 1.3
     */
    boolean requiresArg()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(548);
        __CLR5_1_1aeaemxfoy2gm.R.inc(549);if ((((optionalArg)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(550)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(551)==0&false)))
        {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(552);return false;
        }
        }__CLR5_1_1aeaemxfoy2gm.R.inc(553);if ((((numberOfArgs == UNLIMITED_VALUES)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(554)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(555)==0&false)))
        {{
            __CLR5_1_1aeaemxfoy2gm.R.inc(556);return values.isEmpty();
        }
        }__CLR5_1_1aeaemxfoy2gm.R.inc(557);return acceptsArg();
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
    
    /**
     * Returns a {@link Builder} to create an {@link Option} using descriptive
     * methods.  
     * 
     * @return a new {@link Builder} instance
     * @since 1.3
     */
    public static Builder builder()
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(558);
        __CLR5_1_1aeaemxfoy2gm.R.inc(559);return builder(null);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
    
    /**
     * Returns a {@link Builder} to create an {@link Option} using descriptive
     * methods.  
     *
     * @param opt short representation of the option
     * @return a new {@link Builder} instance
     * @throws IllegalArgumentException if there are any non valid Option characters in {@code opt}
     * @since 1.3
     */
    public static Builder builder(final String opt)
    {try{__CLR5_1_1aeaemxfoy2gm.R.inc(560);
        __CLR5_1_1aeaemxfoy2gm.R.inc(561);return new Builder(opt);
    }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
    
    /**
     * A nested builder class to create <code>Option</code> instances
     * using descriptive methods.
     * <p>
     * Example usage:
     * <pre>
     * Option option = Option.builder("a")
     *     .required(true)
     *     .longOpt("arg-name")
     *     .build();
     * </pre>
     * 
     * @since 1.3
     */
    public static final class Builder 
    {
        /** the name of the option */
        private final String opt;

        /** description of the option */
        private String description;

        /** the long representation of the option */
        private String longOpt;

        /** the name of the argument for this option */
        private String argName;

        /** specifies whether this option is required to be present */
        private boolean required;

        /** specifies whether the argument value of this Option is optional */
        private boolean optionalArg;

        /** the number of argument values this option can have */
        private int numberOfArgs = UNINITIALIZED;

        /** the type of this Option */
        private Class<?> type = String.class;

        /** the character that is the value separator */
        private char valuesep;

        /**
         * Constructs a new <code>Builder</code> with the minimum
         * required parameters for an <code>Option</code> instance.
         * 
         * @param opt short representation of the option
         * @throws IllegalArgumentException if there are any non valid Option characters in {@code opt}
         */
        private Builder(final String opt) throws IllegalArgumentException
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(562);
            __CLR5_1_1aeaemxfoy2gm.R.inc(563);OptionValidator.validateOption(opt);
            __CLR5_1_1aeaemxfoy2gm.R.inc(564);this.opt = opt;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
        
        /**
         * Sets the display name for the argument value.
         *
         * @param argName the display name for the argument value.
         * @return this builder, to allow method chaining
         */
        public Builder argName(final String argName)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(565);
            __CLR5_1_1aeaemxfoy2gm.R.inc(566);this.argName = argName;
            __CLR5_1_1aeaemxfoy2gm.R.inc(567);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * Sets the description for this option.
         *
         * @param description the description of the option.
         * @return this builder, to allow method chaining
         */
        public Builder desc(final String description)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(568);
            __CLR5_1_1aeaemxfoy2gm.R.inc(569);this.description = description;
            __CLR5_1_1aeaemxfoy2gm.R.inc(570);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * Sets the long name of the Option.
         *
         * @param longOpt the long name of the Option
         * @return this builder, to allow method chaining
         */        
        public Builder longOpt(final String longOpt)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(571);
            __CLR5_1_1aeaemxfoy2gm.R.inc(572);this.longOpt = longOpt;
            __CLR5_1_1aeaemxfoy2gm.R.inc(573);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
        
        /** 
         * Sets the number of argument values the Option can take.
         *
         * @param numberOfArgs the number of argument values
         * @return this builder, to allow method chaining
         */        
        public Builder numberOfArgs(final int numberOfArgs)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(574);
            __CLR5_1_1aeaemxfoy2gm.R.inc(575);this.numberOfArgs = numberOfArgs;
            __CLR5_1_1aeaemxfoy2gm.R.inc(576);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
        
        /**
         * Sets whether the Option can have an optional argument.
         *
         * @param isOptional specifies whether the Option can have
         * an optional argument.
         * @return this builder, to allow method chaining
         */
        public Builder optionalArg(final boolean isOptional)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(577);
            __CLR5_1_1aeaemxfoy2gm.R.inc(578);this.optionalArg = isOptional;
            __CLR5_1_1aeaemxfoy2gm.R.inc(579);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
        
        /**
         * Marks this Option as required.
         *
         * @return this builder, to allow method chaining
         */
        public Builder required()
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(580);
            __CLR5_1_1aeaemxfoy2gm.R.inc(581);return required(true);
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * Sets whether the Option is mandatory.
         *
         * @param required specifies whether the Option is mandatory
         * @return this builder, to allow method chaining
         */
        public Builder required(final boolean required)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(582);
            __CLR5_1_1aeaemxfoy2gm.R.inc(583);this.required = required;
            __CLR5_1_1aeaemxfoy2gm.R.inc(584);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
        
        /**
         * Sets the type of the Option.
         *
         * @param type the type of the Option
         * @return this builder, to allow method chaining
         */
        public Builder type(final Class<?> type)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(585);
            __CLR5_1_1aeaemxfoy2gm.R.inc(586);this.type = type;
            __CLR5_1_1aeaemxfoy2gm.R.inc(587);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * The Option will use '=' as a means to separate argument value.
         *
         * @return this builder, to allow method chaining
         */
        public Builder valueSeparator()
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(588);
            __CLR5_1_1aeaemxfoy2gm.R.inc(589);return valueSeparator('=');
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * The Option will use <code>sep</code> as a means to
         * separate argument values.
         * <p>
         * <b>Example:</b>
         * <pre>
         * Option opt = Option.builder("D").hasArgs()
         *                                 .valueSeparator('=')
         *                                 .build();
         * Options options = new Options();
         * options.addOption(opt);
         * String[] args = {"-Dkey=value"};
         * CommandLineParser parser = new DefaultParser();
         * CommandLine line = parser.parse(options, args);
         * String propertyName = line.getOptionValues("D")[0];  // will be "key"
         * String propertyValue = line.getOptionValues("D")[1]; // will be "value"
         * </pre>
         *
         * @param sep The value separator.
         * @return this builder, to allow method chaining
         */
        public Builder valueSeparator(final char sep)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(590);
            __CLR5_1_1aeaemxfoy2gm.R.inc(591);valuesep = sep;
            __CLR5_1_1aeaemxfoy2gm.R.inc(592);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
        
        /**
         * Indicates that the Option will require an argument.
         * 
         * @return this builder, to allow method chaining
         */
        public Builder hasArg()
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(593);
            __CLR5_1_1aeaemxfoy2gm.R.inc(594);return hasArg(true);
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * Indicates if the Option has an argument or not.
         * 
         * @param hasArg specifies whether the Option takes an argument or not
         * @return this builder, to allow method chaining
         */
        public Builder hasArg(final boolean hasArg)
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(595);
            // set to UNINITIALIZED when no arg is specified to be compatible with OptionBuilder
            __CLR5_1_1aeaemxfoy2gm.R.inc(596);numberOfArgs = (((hasArg )&&(__CLR5_1_1aeaemxfoy2gm.R.iget(597)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(598)==0&false))? 1 : Option.UNINITIALIZED;
            __CLR5_1_1aeaemxfoy2gm.R.inc(599);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * Indicates that the Option can have unlimited argument values.
         * 
         * @return this builder, to allow method chaining
         */
        public Builder hasArgs()
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(600);
            __CLR5_1_1aeaemxfoy2gm.R.inc(601);numberOfArgs = Option.UNLIMITED_VALUES;
            __CLR5_1_1aeaemxfoy2gm.R.inc(602);return this;
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}

        /**
         * Constructs an Option with the values declared by this {@link Builder}.
         * 
         * @return the new {@link Option}
         * @throws IllegalArgumentException if neither {@code opt} or {@code longOpt} has been set
         */
        public Option build()
        {try{__CLR5_1_1aeaemxfoy2gm.R.inc(603);
            __CLR5_1_1aeaemxfoy2gm.R.inc(604);if ((((opt == null && longOpt == null)&&(__CLR5_1_1aeaemxfoy2gm.R.iget(605)!=0|true))||(__CLR5_1_1aeaemxfoy2gm.R.iget(606)==0&false)))
            {{
                __CLR5_1_1aeaemxfoy2gm.R.inc(607);throw new IllegalArgumentException("Either opt or longOpt must be specified");
            }
            }__CLR5_1_1aeaemxfoy2gm.R.inc(608);return new Option(this);
        }finally{__CLR5_1_1aeaemxfoy2gm.R.flushNeeded();}}
    }
}
