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
import java.util.Objects;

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
{public static class __CLR5_1_1cncnmxfqcnwa{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,687,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(455);
        __CLR5_1_1cncnmxfqcnwa.R.inc(456);this.argName = builder.argName;
        __CLR5_1_1cncnmxfqcnwa.R.inc(457);this.description = builder.description;
        __CLR5_1_1cncnmxfqcnwa.R.inc(458);this.longOpt = builder.longOpt;
        __CLR5_1_1cncnmxfqcnwa.R.inc(459);this.numberOfArgs = builder.numberOfArgs;
        __CLR5_1_1cncnmxfqcnwa.R.inc(460);this.opt = builder.opt;
        __CLR5_1_1cncnmxfqcnwa.R.inc(461);this.optionalArg = builder.optionalArg;
        __CLR5_1_1cncnmxfqcnwa.R.inc(462);this.required = builder.required;
        __CLR5_1_1cncnmxfqcnwa.R.inc(463);this.type = builder.type;
        __CLR5_1_1cncnmxfqcnwa.R.inc(464);this.valuesep = builder.valuesep;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
    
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
        this(opt, null, false, description);__CLR5_1_1cncnmxfqcnwa.R.inc(466);try{__CLR5_1_1cncnmxfqcnwa.R.inc(465);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
        this(opt, null, hasArg, description);__CLR5_1_1cncnmxfqcnwa.R.inc(468);try{__CLR5_1_1cncnmxfqcnwa.R.inc(467);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(469);
        // ensure that the option is valid
        __CLR5_1_1cncnmxfqcnwa.R.inc(470);OptionValidator.validateOption(opt);

        __CLR5_1_1cncnmxfqcnwa.R.inc(471);this.opt = opt;
        __CLR5_1_1cncnmxfqcnwa.R.inc(472);this.longOpt = longOpt;

        // if hasArg is set then the number of arguments is 1
        __CLR5_1_1cncnmxfqcnwa.R.inc(473);if ((((hasArg)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(474)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(475)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(476);this.numberOfArgs = 1;
        }

        }__CLR5_1_1cncnmxfqcnwa.R.inc(477);this.description = description;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Returns the id of this Option.  This is only set when the
     * Option shortOpt is a single character.  This is used for switch
     * statements.
     *
     * @return the id of this Option
     */
    public int getId()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(478);
        __CLR5_1_1cncnmxfqcnwa.R.inc(479);return getKey().charAt(0);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Returns the 'unique' Option identifier.
     * 
     * @return the 'unique' Option identifier
     */
    String getKey()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(480);
        // if 'opt' is null, then it is a 'long' option
        __CLR5_1_1cncnmxfqcnwa.R.inc(481);return ((((opt == null) )&&(__CLR5_1_1cncnmxfqcnwa.R.iget(482)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(483)==0&false))? longOpt : opt;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(484);
        __CLR5_1_1cncnmxfqcnwa.R.inc(485);return opt;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Retrieve the type of this Option.
     * 
     * @return The type of this option
     */
    public Object getType()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(486);
        __CLR5_1_1cncnmxfqcnwa.R.inc(487);return type;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(488);
        __CLR5_1_1cncnmxfqcnwa.R.inc(489);setType((Class<?>) type);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Sets the type of this Option.
     *
     * @param type the type of this Option
     * @since 1.3
     */
    public void setType(Class<?> type)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(490);
        __CLR5_1_1cncnmxfqcnwa.R.inc(491);this.type = type;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Retrieve the long name of this Option.
     *
     * @return Long name of this option, or null, if there is no long name
     */
    public String getLongOpt()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(492);
        __CLR5_1_1cncnmxfqcnwa.R.inc(493);return longOpt;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Sets the long name of this Option.
     *
     * @param longOpt the long name of this Option
     */
    public void setLongOpt(String longOpt)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(494);
        __CLR5_1_1cncnmxfqcnwa.R.inc(495);this.longOpt = longOpt;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Sets whether this Option can have an optional argument.
     *
     * @param optionalArg specifies whether the Option can have
     * an optional argument.
     */
    public void setOptionalArg(boolean optionalArg)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(496);
        __CLR5_1_1cncnmxfqcnwa.R.inc(497);this.optionalArg = optionalArg;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * @return whether this Option can have an optional argument
     */
    public boolean hasOptionalArg()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(498);
        __CLR5_1_1cncnmxfqcnwa.R.inc(499);return optionalArg;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Query to see if this Option has a long name
     *
     * @return boolean flag indicating existence of a long name
     */
    public boolean hasLongOpt()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(500);
        __CLR5_1_1cncnmxfqcnwa.R.inc(501);return longOpt != null;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Query to see if this Option requires an argument
     *
     * @return boolean flag indicating if an argument is required
     */
    public boolean hasArg()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(502);
        __CLR5_1_1cncnmxfqcnwa.R.inc(503);return numberOfArgs > 0 || numberOfArgs == UNLIMITED_VALUES;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Retrieve the self-documenting description of this Option
     *
     * @return The string description of this option
     */
    public String getDescription()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(504);
        __CLR5_1_1cncnmxfqcnwa.R.inc(505);return description;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Sets the self-documenting description of this Option
     *
     * @param description The description of this option
     * @since 1.1
     */
    public void setDescription(String description)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(506);
        __CLR5_1_1cncnmxfqcnwa.R.inc(507);this.description = description;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Query to see if this Option is mandatory
     *
     * @return boolean flag indicating whether this Option is mandatory
     */
    public boolean isRequired()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(508);
        __CLR5_1_1cncnmxfqcnwa.R.inc(509);return required;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Sets whether this Option is mandatory.
     *
     * @param required specifies whether this Option is mandatory
     */
    public void setRequired(boolean required)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(510);
        __CLR5_1_1cncnmxfqcnwa.R.inc(511);this.required = required;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Sets the display name for the argument value.
     *
     * @param argName the display name for the argument value.
     */
    public void setArgName(String argName)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(512);
        __CLR5_1_1cncnmxfqcnwa.R.inc(513);this.argName = argName;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Gets the display name for the argument value.
     *
     * @return the display name for the argument value.
     */
    public String getArgName()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(514);
        __CLR5_1_1cncnmxfqcnwa.R.inc(515);return argName;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Returns whether the display name for the argument value has been set.
     *
     * @return if the display name for the argument value has been set.
     */
    public boolean hasArgName()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(516);
        __CLR5_1_1cncnmxfqcnwa.R.inc(517);return argName != null && !argName.isEmpty();
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Query to see if this Option can take many values.
     *
     * @return boolean flag indicating if multiple values are allowed
     */
    public boolean hasArgs()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(518);
        __CLR5_1_1cncnmxfqcnwa.R.inc(519);return numberOfArgs > 1 || numberOfArgs == UNLIMITED_VALUES;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Sets the number of argument values this Option can take.
     *
     * @param num the number of argument values
     */
    public void setArgs(int num)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(520);
        __CLR5_1_1cncnmxfqcnwa.R.inc(521);this.numberOfArgs = num;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Sets the value separator.  For example if the argument value
     * was a Java property, the value separator would be '='.
     *
     * @param sep The value separator.
     */
    public void setValueSeparator(char sep)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(522);
        __CLR5_1_1cncnmxfqcnwa.R.inc(523);this.valuesep = sep;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Returns the value separator character.
     *
     * @return the value separator character.
     */
    public char getValueSeparator()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(524);
        __CLR5_1_1cncnmxfqcnwa.R.inc(525);return valuesep;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Return whether this Option has specified a value separator.
     * 
     * @return whether this Option has specified a value separator.
     * @since 1.1
     */
    public boolean hasValueSeparator()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(526);
        __CLR5_1_1cncnmxfqcnwa.R.inc(527);return valuesep > 0;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(528);
        __CLR5_1_1cncnmxfqcnwa.R.inc(529);return numberOfArgs;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Adds the specified value to this Option.
     * 
     * @param value is a/the value of this Option
     */
    void addValueForProcessing(String value)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(530);
        __CLR5_1_1cncnmxfqcnwa.R.inc(531);if ((((numberOfArgs == UNINITIALIZED)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(532)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(533)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(534);throw new RuntimeException("NO_ARGS_ALLOWED");
        }
        }__CLR5_1_1cncnmxfqcnwa.R.inc(535);processValue(value);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(536);
        // this Option has a separator character
        __CLR5_1_1cncnmxfqcnwa.R.inc(537);if ((((hasValueSeparator())&&(__CLR5_1_1cncnmxfqcnwa.R.iget(538)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(539)==0&false)))
        {{
            // get the separator character
            __CLR5_1_1cncnmxfqcnwa.R.inc(540);char sep = getValueSeparator();

            // store the index for the value separator
            __CLR5_1_1cncnmxfqcnwa.R.inc(541);int index = value.indexOf(sep);

            // while there are more value separators
            __CLR5_1_1cncnmxfqcnwa.R.inc(542);while ((((index != -1)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(543)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(544)==0&false)))
            {{
                // next value to be added 
                __CLR5_1_1cncnmxfqcnwa.R.inc(545);if ((((values.size() == numberOfArgs - 1)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(546)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(547)==0&false)))
                {{
                    __CLR5_1_1cncnmxfqcnwa.R.inc(548);break;
                }

                // store
                }__CLR5_1_1cncnmxfqcnwa.R.inc(549);add(value.substring(0, index));

                // parse
                __CLR5_1_1cncnmxfqcnwa.R.inc(550);value = value.substring(index + 1);

                // get new index
                __CLR5_1_1cncnmxfqcnwa.R.inc(551);index = value.indexOf(sep);
            }
        }}

        // store the actual value or the last value that has been parsed
        }__CLR5_1_1cncnmxfqcnwa.R.inc(552);add(value);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(553);
        __CLR5_1_1cncnmxfqcnwa.R.inc(554);if ((((!acceptsArg())&&(__CLR5_1_1cncnmxfqcnwa.R.iget(555)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(556)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(557);throw new RuntimeException("Cannot add value, list full.");
        }

        // store value
        }__CLR5_1_1cncnmxfqcnwa.R.inc(558);values.add(value);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Returns the specified value of this Option or 
     * <code>null</code> if there is no value.
     *
     * @return the value/first value of this Option or 
     * <code>null</code> if there is no value.
     */
    public String getValue()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(559);
        __CLR5_1_1cncnmxfqcnwa.R.inc(560);return (((hasNoValues() )&&(__CLR5_1_1cncnmxfqcnwa.R.iget(561)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(562)==0&false))? null : values.get(0);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(563);
        __CLR5_1_1cncnmxfqcnwa.R.inc(564);return (((hasNoValues() )&&(__CLR5_1_1cncnmxfqcnwa.R.iget(565)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(566)==0&false))? null : values.get(index);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(567);
        __CLR5_1_1cncnmxfqcnwa.R.inc(568);String value = getValue();

        __CLR5_1_1cncnmxfqcnwa.R.inc(569);return ((((value != null) )&&(__CLR5_1_1cncnmxfqcnwa.R.iget(570)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(571)==0&false))? value : defaultValue;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Return the values of this Option as a String array 
     * or null if there are no values
     *
     * @return the values of this Option as a String array 
     * or null if there are no values
     */
    public String[] getValues()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(572);
        __CLR5_1_1cncnmxfqcnwa.R.inc(573);return (((hasNoValues() )&&(__CLR5_1_1cncnmxfqcnwa.R.iget(574)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(575)==0&false))? null : values.toArray(new String[values.size()]);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * @return the values of this Option as a List
     * or null if there are no values
     */
    public List<String> getValuesList()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(576);
        __CLR5_1_1cncnmxfqcnwa.R.inc(577);return values;
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /** 
     * Dump state, suitable for debugging.
     *
     * @return Stringified form of this object
     */
    @Override
    public String toString()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(578);
        __CLR5_1_1cncnmxfqcnwa.R.inc(579);final StringBuilder buf = new StringBuilder("[ option: ").append(opt);
        __CLR5_1_1cncnmxfqcnwa.R.inc(580);if ((((longOpt != null)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(581)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(582)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(583);buf.append(' ').append(longOpt);
        }
        }__CLR5_1_1cncnmxfqcnwa.R.inc(584);buf.append(' ');
        __CLR5_1_1cncnmxfqcnwa.R.inc(585);if ((((hasArgs())&&(__CLR5_1_1cncnmxfqcnwa.R.iget(586)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(587)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(588);buf.append("[ARG...]");
        }
        }else {__CLR5_1_1cncnmxfqcnwa.R.inc(589);if ((((hasArg())&&(__CLR5_1_1cncnmxfqcnwa.R.iget(590)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(591)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(592);buf.append(" [ARG]");
        }
        }}__CLR5_1_1cncnmxfqcnwa.R.inc(593);buf.append(" :: ").append(description);
        __CLR5_1_1cncnmxfqcnwa.R.inc(594);if ((((type != null)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(595)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(596)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(597);buf.append(" :: ").append(type);
        }
        }__CLR5_1_1cncnmxfqcnwa.R.inc(598);return buf.append(" ]").toString();
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Returns whether this Option has any values.
     *
     * @return whether this Option has any values.
     */
    private boolean hasNoValues()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(599);
        __CLR5_1_1cncnmxfqcnwa.R.inc(600);return values.isEmpty();
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    @Override
    public boolean equals(Object o)
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(601);
        __CLR5_1_1cncnmxfqcnwa.R.inc(602);if ((((this == o)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(603)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(604)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(605);return true;
        }
        }__CLR5_1_1cncnmxfqcnwa.R.inc(606);if ((((o == null || getClass() != o.getClass())&&(__CLR5_1_1cncnmxfqcnwa.R.iget(607)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(608)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(609);return false;
        }
        }__CLR5_1_1cncnmxfqcnwa.R.inc(610);final Option other = (Option) o;
        __CLR5_1_1cncnmxfqcnwa.R.inc(611);return Objects.equals(opt, other.opt) && Objects.equals(longOpt, other.longOpt);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    @Override
    public int hashCode()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(612);
        __CLR5_1_1cncnmxfqcnwa.R.inc(613);return Objects.hash(opt, longOpt);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(614);
        __CLR5_1_1cncnmxfqcnwa.R.inc(615);try
        {
            __CLR5_1_1cncnmxfqcnwa.R.inc(616);Option option = (Option) super.clone();
            __CLR5_1_1cncnmxfqcnwa.R.inc(617);option.values = new ArrayList<String>(values);
            __CLR5_1_1cncnmxfqcnwa.R.inc(618);return option;
        }
        catch (CloneNotSupportedException cnse)
        {
            __CLR5_1_1cncnmxfqcnwa.R.inc(619);throw new RuntimeException("A CloneNotSupportedException was thrown: " + cnse.getMessage());
        }
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Clear the Option values. After a parse is complete, these are left with
     * data in them and they need clearing if another parse is done.
     *
     * See: <a href="https://issues.apache.org/jira/browse/CLI-71">CLI-71</a>
     */
    void clearValues()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(620);
        __CLR5_1_1cncnmxfqcnwa.R.inc(621);values.clear();
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(622);
        __CLR5_1_1cncnmxfqcnwa.R.inc(623);throw new UnsupportedOperationException("The addValue method is not intended for client use. "
                + "Subclasses should use the addValueForProcessing method instead. ");
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Tells if the option can accept more arguments.
     * 
     * @return false if the maximum number of arguments is reached
     * @since 1.3
     */
    boolean acceptsArg()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(624);
        __CLR5_1_1cncnmxfqcnwa.R.inc(625);return (hasArg() || hasOptionalArg()) && (numberOfArgs <= 0 || values.size() < numberOfArgs);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

    /**
     * Tells if the option requires more arguments to be valid.
     * 
     * @return false if the option doesn't require more arguments
     * @since 1.3
     */
    boolean requiresArg()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(626);
        __CLR5_1_1cncnmxfqcnwa.R.inc(627);if ((((optionalArg)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(628)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(629)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(630);return false;
        }
        }__CLR5_1_1cncnmxfqcnwa.R.inc(631);if ((((numberOfArgs == UNLIMITED_VALUES)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(632)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(633)==0&false)))
        {{
            __CLR5_1_1cncnmxfqcnwa.R.inc(634);return values.isEmpty();
        }
        }__CLR5_1_1cncnmxfqcnwa.R.inc(635);return acceptsArg();
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
    
    /**
     * Returns a {@link Builder} to create an {@link Option} using descriptive
     * methods.  
     * 
     * @return a new {@link Builder} instance
     * @since 1.3
     */
    public static Builder builder()
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(636);
        __CLR5_1_1cncnmxfqcnwa.R.inc(637);return builder(null);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
    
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
    {try{__CLR5_1_1cncnmxfqcnwa.R.inc(638);
        __CLR5_1_1cncnmxfqcnwa.R.inc(639);return new Builder(opt);
    }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
    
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
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(640);
            __CLR5_1_1cncnmxfqcnwa.R.inc(641);OptionValidator.validateOption(opt);
            __CLR5_1_1cncnmxfqcnwa.R.inc(642);this.opt = opt;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
        
        /**
         * Sets the display name for the argument value.
         *
         * @param argName the display name for the argument value.
         * @return this builder, to allow method chaining
         */
        public Builder argName(final String argName)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(643);
            __CLR5_1_1cncnmxfqcnwa.R.inc(644);this.argName = argName;
            __CLR5_1_1cncnmxfqcnwa.R.inc(645);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

        /**
         * Sets the description for this option.
         *
         * @param description the description of the option.
         * @return this builder, to allow method chaining
         */
        public Builder desc(final String description)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(646);
            __CLR5_1_1cncnmxfqcnwa.R.inc(647);this.description = description;
            __CLR5_1_1cncnmxfqcnwa.R.inc(648);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

        /**
         * Sets the long name of the Option.
         *
         * @param longOpt the long name of the Option
         * @return this builder, to allow method chaining
         */        
        public Builder longOpt(final String longOpt)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(649);
            __CLR5_1_1cncnmxfqcnwa.R.inc(650);this.longOpt = longOpt;
            __CLR5_1_1cncnmxfqcnwa.R.inc(651);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
        
        /** 
         * Sets the number of argument values the Option can take.
         *
         * @param numberOfArgs the number of argument values
         * @return this builder, to allow method chaining
         */        
        public Builder numberOfArgs(final int numberOfArgs)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(652);
            __CLR5_1_1cncnmxfqcnwa.R.inc(653);this.numberOfArgs = numberOfArgs;
            __CLR5_1_1cncnmxfqcnwa.R.inc(654);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
        
        /**
         * Sets whether the Option can have an optional argument.
         *
         * @param isOptional specifies whether the Option can have
         * an optional argument.
         * @return this builder, to allow method chaining
         */
        public Builder optionalArg(final boolean isOptional)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(655);
            __CLR5_1_1cncnmxfqcnwa.R.inc(656);this.optionalArg = isOptional;
            __CLR5_1_1cncnmxfqcnwa.R.inc(657);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
        
        /**
         * Marks this Option as required.
         *
         * @return this builder, to allow method chaining
         */
        public Builder required()
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(658);
            __CLR5_1_1cncnmxfqcnwa.R.inc(659);return required(true);
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

        /**
         * Sets whether the Option is mandatory.
         *
         * @param required specifies whether the Option is mandatory
         * @return this builder, to allow method chaining
         */
        public Builder required(final boolean required)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(660);
            __CLR5_1_1cncnmxfqcnwa.R.inc(661);this.required = required;
            __CLR5_1_1cncnmxfqcnwa.R.inc(662);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
        
        /**
         * Sets the type of the Option.
         *
         * @param type the type of the Option
         * @return this builder, to allow method chaining
         */
        public Builder type(final Class<?> type)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(663);
            __CLR5_1_1cncnmxfqcnwa.R.inc(664);this.type = type;
            __CLR5_1_1cncnmxfqcnwa.R.inc(665);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

        /**
         * The Option will use '=' as a means to separate argument value.
         *
         * @return this builder, to allow method chaining
         */
        public Builder valueSeparator()
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(666);
            __CLR5_1_1cncnmxfqcnwa.R.inc(667);return valueSeparator('=');
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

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
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(668);
            __CLR5_1_1cncnmxfqcnwa.R.inc(669);valuesep = sep;
            __CLR5_1_1cncnmxfqcnwa.R.inc(670);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
        
        /**
         * Indicates that the Option will require an argument.
         * 
         * @return this builder, to allow method chaining
         */
        public Builder hasArg()
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(671);
            __CLR5_1_1cncnmxfqcnwa.R.inc(672);return hasArg(true);
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

        /**
         * Indicates if the Option has an argument or not.
         * 
         * @param hasArg specifies whether the Option takes an argument or not
         * @return this builder, to allow method chaining
         */
        public Builder hasArg(final boolean hasArg)
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(673);
            // set to UNINITIALIZED when no arg is specified to be compatible with OptionBuilder
            __CLR5_1_1cncnmxfqcnwa.R.inc(674);numberOfArgs = (((hasArg )&&(__CLR5_1_1cncnmxfqcnwa.R.iget(675)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(676)==0&false))? 1 : Option.UNINITIALIZED;
            __CLR5_1_1cncnmxfqcnwa.R.inc(677);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

        /**
         * Indicates that the Option can have unlimited argument values.
         * 
         * @return this builder, to allow method chaining
         */
        public Builder hasArgs()
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(678);
            __CLR5_1_1cncnmxfqcnwa.R.inc(679);numberOfArgs = Option.UNLIMITED_VALUES;
            __CLR5_1_1cncnmxfqcnwa.R.inc(680);return this;
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}

        /**
         * Constructs an Option with the values declared by this {@link Builder}.
         * 
         * @return the new {@link Option}
         * @throws IllegalArgumentException if neither {@code opt} or {@code longOpt} has been set
         */
        public Option build()
        {try{__CLR5_1_1cncnmxfqcnwa.R.inc(681);
            __CLR5_1_1cncnmxfqcnwa.R.inc(682);if ((((opt == null && longOpt == null)&&(__CLR5_1_1cncnmxfqcnwa.R.iget(683)!=0|true))||(__CLR5_1_1cncnmxfqcnwa.R.iget(684)==0&false)))
            {{
                __CLR5_1_1cncnmxfqcnwa.R.inc(685);throw new IllegalArgumentException("Either opt or longOpt must be specified");
            }
            }__CLR5_1_1cncnmxfqcnwa.R.inc(686);return new Option(this);
        }finally{__CLR5_1_1cncnmxfqcnwa.R.flushNeeded();}}
    }
}
