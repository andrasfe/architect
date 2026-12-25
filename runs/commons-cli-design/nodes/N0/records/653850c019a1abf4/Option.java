/**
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
{
    /** constant that specifies the number of argument values has not been specified */
    public static final int UNINITIALIZED = -1;

    /** constant that specifies the number of argument values is infinite */
    public static final int UNLIMITED_VALUES = -2;

    /** The serial version UID. */
    private static final long serialVersionUID = 1L;

    /** The factor that sets the hash of the short name apart from that of the long name. */
    private static final int HASH_FACTOR = 31;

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
     * Creates an Option for the {@link Builder}, which has validated its name.
     *
     * @param shortName short representation of the option
     */
    Option(final String shortName)
    {
        opt = shortName;
    }

    /**
     * Creates an Option using the specified parameters.
     * The option does not take an argument.
     *
     * @param shortName short representation of the option
     * @param text describes the function of the option
     *
     * @throws IllegalArgumentException if there are any non valid
     * Option characters in <code>shortName</code>.
     */
    public Option(final String shortName, final String text)
    {
        this(shortName, null, false, text);
    }

    /**
     * Creates an Option using the specified parameters.
     *
     * @param shortName short representation of the option
     * @param hasArg specifies whether the Option takes an argument or not
     * @param text describes the function of the option
     *
     * @throws IllegalArgumentException if there are any non valid
     * Option characters in <code>shortName</code>.
     */
    public Option(final String shortName, final boolean hasArg, final String text)
    {
        this(shortName, null, hasArg, text);
    }

    /**
     * Creates an Option using the specified parameters.
     *
     * @param shortName short representation of the option
     * @param longName the long representation of the option
     * @param hasArg specifies whether the Option takes an argument or not
     * @param text describes the function of the option
     *
     * @throws IllegalArgumentException if there are any non valid
     * Option characters in <code>shortName</code>.
     */
    public Option(final String shortName, final String longName, final boolean hasArg, final String text)
          
    {
        OptionValidator.validateOption(shortName);

        opt = shortName;
        longOpt = longName;

        // if hasArg is set then the number of arguments is 1
        if (hasArg)
        {
            numberOfArgs = 1;
        }

        description = text;
    }

    /**
     * Returns the id of this Option.  This is only set when the
     * Option shortOpt is a single character.  This is used for switch
     * statements.
     *
     * @return the id of this Option
     */
    public int getId()
    {
        return getKey().charAt(0);
    }

    /**
     * Returns the 'unique' Option identifier.
     *
     * @return the 'unique' Option identifier
     */
    String getKey()
    {
        // if 'opt' is null, then it is a 'long' option
        return (opt == null) ? longOpt : opt;
    }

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
    {
        return opt;
    }

    /**
     * Retrieve the type of this Option.
     *
     * @return The type of this option
     */
    public Object getType()
    {
        return type;
    }

    /**
     * Sets the type of this Option.
     * <p>
     * <b>Note:</b> this method is kept for binary compatibility and the
     * input type is supposed to be a {@link Class} object.
     *
     * @param newType the type of this Option
     * @deprecated since 1.3, use {@link #setType(Class)} instead
     */
    @Deprecated
    public void setType(final Object newType)
    {
        setType((Class<?>) newType);
    }

    /**
     * Sets the type of this Option.
     *
     * @param newType the type of this Option
     * @since 1.3
     */
    public void setType(final Class<?> newType)
    {
        type = newType;
    }

    /**
     * Retrieve the long name of this Option.
     *
     * @return Long name of this option, or null, if there is no long name
     */
    public String getLongOpt()
    {
        return longOpt;
    }

    /**
     * Sets the long name of this Option.
     *
     * @param name the long name of this Option
     */
    public void setLongOpt(final String name)
    {
        longOpt = name;
    }

    /**
     * Sets whether this Option can have an optional argument.
     *
     * @param optional specifies whether the Option can have
     * an optional argument.
     */
    public void setOptionalArg(final boolean optional)
    {
        optionalArg = optional;
    }

    /**
     * Returns whether this Option can have an optional argument.
     *
     * @return whether this Option can have an optional argument
     */
    public boolean hasOptionalArg()
    {
        return optionalArg;
    }

    /**
     * Query to see if this Option has a long name
     *
     * @return boolean flag indicating existence of a long name
     */
    public boolean hasLongOpt()
    {
        return longOpt != null;
    }

    /**
     * Query to see if this Option requires an argument
     *
     * @return boolean flag indicating if an argument is required
     */
    public boolean hasArg()
    {
        return numberOfArgs > 0 || numberOfArgs == UNLIMITED_VALUES;
    }

    /**
     * Retrieve the self-documenting description of this Option
     *
     * @return The string description of this option
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * Sets the self-documenting description of this Option
     *
     * @param text The description of this option
     * @since 1.1
     */
    public void setDescription(final String text)
    {
        description = text;
    }

    /**
     * Query to see if this Option is mandatory
     *
     * @return boolean flag indicating whether this Option is mandatory
     */
    public boolean isRequired()
    {
        return required;
    }

    /**
     * Sets whether this Option is mandatory.
     *
     * @param mandatory specifies whether this Option is mandatory
     */
    public void setRequired(final boolean mandatory)
    {
        required = mandatory;
    }

    /**
     * Sets the display name for the argument value.
     *
     * @param name the display name for the argument value.
     */
    public void setArgName(final String name)
    {
        argName = name;
    }

    /**
     * Gets the display name for the argument value.
     *
     * @return the display name for the argument value.
     */
    public String getArgName()
    {
        return argName;
    }

    /**
     * Returns whether the display name for the argument value has been set.
     *
     * @return if the display name for the argument value has been set.
     */
    public boolean hasArgName()
    {
        return argName != null && !argName.isEmpty();
    }

    /**
     * Query to see if this Option can take many values.
     *
     * @return boolean flag indicating if multiple values are allowed
     */
    public boolean hasArgs()
    {
        return numberOfArgs > 1 || numberOfArgs == UNLIMITED_VALUES;
    }

    /**
     * Sets the number of argument values this Option can take.
     *
     * @param num the number of argument values
     */
    public void setArgs(final int num)
    {
        this.numberOfArgs = num;
    }

    /**
     * Sets the value separator.  For example if the argument value
     * was a Java property, the value separator would be '='.
     *
     * @param sep The value separator.
     */
    public void setValueSeparator(final char sep)
    {
        this.valuesep = sep;
    }

    /**
     * Returns the value separator character.
     *
     * @return the value separator character.
     */
    public char getValueSeparator()
    {
        return valuesep;
    }

    /**
     * Return whether this Option has specified a value separator.
     *
     * @return whether this Option has specified a value separator.
     * @since 1.1
     */
    public boolean hasValueSeparator()
    {
        return valuesep > 0;
    }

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
    {
        return numberOfArgs;
    }

    /**
     * Adds the specified value to this Option.
     *
     * @param value is a/the value of this Option
     */
    void addValueForProcessing(final String value)
    {
        if (numberOfArgs == UNINITIALIZED)
        {
            throw new IllegalStateException("NO_ARGS_ALLOWED");
        }
        if (!acceptsArg())
        {
            throw new RuntimeException("Cannot add value, list full.");
        }

        if (hasValueSeparator())
        {
            addSeparated(value);
        }
        else
        {
            values.add(value);
        }
    }

    /**
     * Adds a default value, if this Option takes a value and has none yet.
     *
     * @param value the default value
     */
    void addDefault(final String value)
    {
        if (hasArg() && getValuesList().isEmpty())
        {
            addValueForProcessing(value);
        }
    }

    /**
     * Tells if {@link #addValueForProcessing(String)} can add a value.
     *
     * @return true if this Option takes values, and one more than it has
     */
    boolean canTakeValue()
    {
        return numberOfArgs != UNINITIALIZED && acceptsArg();
    }

    /**
     * Adds the parts of a value between its separators. When only one more
     * value fits, the rest of the text is that value, separators included.
     *
     * @param text the parts and their separators
     */
    private void addSeparated(final String text)
    {
        int start = 0;
        int end = text.indexOf(getValueSeparator(), start);
        while (end != -1 && values.size() != numberOfArgs - 1)
        {
            values.add(text.substring(start, end));
            start = end + 1;
            end = text.indexOf(getValueSeparator(), start);
        }
        values.add(text.substring(start));
    }

    /**
     * Returns the specified value of this Option or
     * <code>null</code> if there is no value.
     *
     * @return the value/first value of this Option or
     * <code>null</code> if there is no value.
     */
    public String getValue()
    {
        return values.isEmpty() ? null : values.get(0);
    }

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
    public String getValue(final int index)
    {
        return values.isEmpty() ? null : values.get(index);
    }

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
    public String getValue(final String defaultValue)
    {
        return Objects.toString(getValue(), defaultValue);
    }

    /**
     * Return the values of this Option as a String array
     * or null if there are no values
     *
     * @return the values of this Option as a String array
     * or null if there are no values
     */
    public String[] getValues()
    {
        return values.isEmpty() ? null : values.toArray(new String[0]);
    }

    /**
     * Returns the values of this Option.
     *
     * @return the list this Option keeps its values in, empty if there are none
     */
    public List<String> getValuesList()
    {
        return values;
    }

    /**
     * Dump state, suitable for debugging.
     *
     * @return Stringified form of this object
     */
    @Override
    public String toString()
    {
        final String names = longOpt == null ? opt : opt + " " + longOpt;
        final String argument = hasArg() ? " [ARG]" : "";
        return "[ option: " + names + " " + (hasArgs() ? "[ARG...]" : argument) + " :: " + description
                + (type == null ? "" : " :: " + type) + " ]";
    }

    /**
     * Returns whether another object is an Option with the same names.
     *
     * @param o the other object
     * @return true if its class, short name and long name are the same
     */
    @Override
    public boolean equals(final Object o)
    {
        if (o == null || getClass() != o.getClass())
        {
            return false;
        }
        final Option other = (Option) o;
        return Objects.equals(opt, other.opt) && Objects.equals(longOpt, other.longOpt);
    }

    /**
     * Returns a hash code of both names.
     *
     * @return the hash code
     */
    @Override
    public int hashCode()
    {
        return HASH_FACTOR * Objects.hashCode(opt) + Objects.hashCode(longOpt);
    }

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
    {
        try
        {
            final Option option = (Option) super.clone();
            option.values = new ArrayList<String>(values);
            return option;
        }
        catch (final CloneNotSupportedException cnse)
        {
            throw new IllegalStateException("A CloneNotSupportedException was thrown: " + cnse.getMessage(), cnse);
        }
    }

    /**
     * Clear the Option values. After a parse is complete, these are left with
     * data in them and they need clearing if another parse is done.
     *
     * See: <a href="https://issues.apache.org/jira/browse/CLI-71">CLI-71</a>
     */
    void clearValues()
    {
        values.clear();
    }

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
    public boolean addValue(final String value)
    {
        throw new UnsupportedOperationException("The addValue method is not intended for client use. "
                + "Subclasses should use the addValueForProcessing method instead. ");
    }

    /**
     * Tells if the option can accept more arguments.
     *
     * @return false if the maximum number of arguments is reached
     * @since 1.3
     */
    boolean acceptsArg()
    {
        return (hasArg() || hasOptionalArg()) && (numberOfArgs <= 0 || values.size() < numberOfArgs);
    }

    /**
     * Finds the name in what is written for an option.
     *
     * @param written a name with one or two leading hyphens, or none; may be null
     * @return the name without them, or null
     */
    static String nameIn(final String written)
    {
        return written == null ? null : written.replaceFirst("\\A--?", "");
    }

    /**
     * Finds the value in a token of the command line.
     *
     * @param token the token
     * @return the text inside the quotes, or the whole token unless its only quotes are at both ends
     */
    static String valueIn(final String token)
    {
        return token.replaceFirst("\\A\"([^\"]*)\"\\z", "$1");
    }

    /**
     * Returns the option's name as a user writes it.
     *
     * @return the short name after a hyphen, or the long name after two if there is no short one
     */
    String getHyphenatedName()
    {
        return getOpt() == null ? "--" + getLongOpt() : "-" + getOpt();
    }

    /**
     * Tells if the option requires more arguments to be valid.
     *
     * @return false if the option doesn't require more arguments
     * @since 1.3
     */
    boolean requiresArg()
    {
        if (optionalArg)
        {
            return false;
        }
        if (numberOfArgs == UNLIMITED_VALUES)
        {
            return values.isEmpty();
        }
        return acceptsArg();
    }

    /**
     * Returns a {@link Builder} to create an {@link Option} using descriptive
     * methods.
     *
     * @return a new {@link Builder} instance
     * @since 1.3
     */
    public static Builder builder()
    {
        return builder(null);
    }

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
    {
        return new Builder(opt);
    }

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
        /** The short name of the option. */
        private final String shortName;

        /** The description of the option. */
        private String text;

        /** The long name of the option. */
        private String longName;

        /** The name of the option's argument. */
        private String argumentName;

        /** Whether the option must be given. */
        private boolean mandatory;

        /** Whether the option's argument may be left out. */
        private boolean argumentOptional;

        /** The number of values the option can have. */
        private int valueCount = UNINITIALIZED;

        /** The type of the option. */
        private Class<?> valueType = String.class;

        /** The character that separates values. */
        private char separator;

        /**
         * Constructs a new <code>Builder</code> with the minimum
         * required parameters for an <code>Option</code> instance.
         *
         * @param opt short representation of the option
         * @throws IllegalArgumentException if there are any non valid Option characters in {@code opt}
         */
        Builder(final String opt)
        {
            OptionValidator.validateOption(opt);
            shortName = opt;
        }

        /**
         * Sets the display name for the argument value.
         *
         * @param argName the display name for the argument value.
         * @return this builder, to allow method chaining
         */
        public Builder argName(final String argName)
        {
            argumentName = argName;
            return this;
        }

        /**
         * Sets the description for this option.
         *
         * @param description the description of the option.
         * @return this builder, to allow method chaining
         */
        public Builder desc(final String description)
        {
            text = description;
            return this;
        }

        /**
         * Sets the long name of the Option.
         *
         * @param longOpt the long name of the Option
         * @return this builder, to allow method chaining
         */
        public Builder longOpt(final String longOpt)
        {
            longName = longOpt;
            return this;
        }

        /**
         * Sets the number of argument values the Option can take.
         *
         * @param numberOfArgs the number of argument values
         * @return this builder, to allow method chaining
         */
        public Builder numberOfArgs(final int numberOfArgs)
        {
            valueCount = numberOfArgs;
            return this;
        }

        /**
         * Sets whether the Option can have an optional argument.
         *
         * @param isOptional specifies whether the Option can have
         * an optional argument.
         * @return this builder, to allow method chaining
         */
        public Builder optionalArg(final boolean isOptional)
        {
            argumentOptional = isOptional;
            return this;
        }

        /**
         * Marks this Option as required.
         *
         * @return this builder, to allow method chaining
         */
        public Builder required()
        {
            return required(true);
        }

        /**
         * Sets whether the Option is mandatory.
         *
         * @param required specifies whether the Option is mandatory
         * @return this builder, to allow method chaining
         */
        public Builder required(final boolean required)
        {
            mandatory = required;
            return this;
        }

        /**
         * Sets the type of the Option.
         *
         * @param type the type of the Option
         * @return this builder, to allow method chaining
         */
        public Builder type(final Class<?> type)
        {
            valueType = type;
            return this;
        }

        /**
         * The Option will use '=' as a means to separate argument value.
         *
         * @return this builder, to allow method chaining
         */
        public Builder valueSeparator()
        {
            return valueSeparator('=');
        }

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
        {
            separator = sep;
            return this;
        }

        /**
         * Indicates that the Option will require an argument.
         *
         * @return this builder, to allow method chaining
         */
        public Builder hasArg()
        {
            return hasArg(true);
        }

        /**
         * Indicates if the Option has an argument or not.
         *
         * @param hasArg specifies whether the Option takes an argument or not
         * @return this builder, to allow method chaining
         */
        public Builder hasArg(final boolean hasArg)
        {
            // set to UNINITIALIZED when no arg is specified to be compatible with OptionBuilder
            valueCount = hasArg ? 1 : UNINITIALIZED;
            return this;
        }

        /**
         * Indicates that the Option can have unlimited argument values.
         *
         * @return this builder, to allow method chaining
         */
        public Builder hasArgs()
        {
            valueCount = UNLIMITED_VALUES;
            return this;
        }

        /**
         * Constructs an Option with the values declared by this {@link Builder}.
         *
         * @return the new {@link Option}
         * @throws IllegalArgumentException if neither {@code opt} or {@code longOpt} has been set
         */
        public Option build()
        {
            if (shortName == null && longName == null)
            {
                throw new IllegalArgumentException("Either opt or longOpt must be specified");
            }
            return create(shortName);
        }

        /**
         * Constructs an Option with the values declared by this {@link Builder}, but another short
         * name, for the deprecated {@link OptionBuilder}, which is told the name last.
         *
         * @param opt short representation of the option, or null
         * @return the new {@link Option}
         * @throws IllegalArgumentException if there are any non valid Option characters in {@code opt}
         */
        Option buildNamed(final String opt)
        {
            OptionValidator.validateOption(opt);
            return create(opt);
        }

        /**
         * Creates the Option.
         *
         * @param opt its short name, which has been validated
         * @return the new Option
         */
        private Option create(final String opt)
        {
            final Option option = new Option(opt);
            option.setDescription(text);
            option.setLongOpt(longName);
            option.setArgName(argumentName);
            option.setRequired(mandatory);
            option.setOptionalArg(argumentOptional);
            option.setArgs(valueCount);
            option.setType(valueType);
            option.setValueSeparator(separator);
            return option;
        }
    }
}
