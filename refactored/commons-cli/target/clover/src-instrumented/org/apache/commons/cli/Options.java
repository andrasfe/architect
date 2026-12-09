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
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main entry-point into the library.
 * <p>
 * Options represents a collection of {@link Option} objects, which
 * describe the possible options for a command-line.
 * <p>
 * It may flexibly parse long and short options, with or without
 * values.  Additionally, it may parse only a portion of a commandline,
 * allowing for flexible multi-stage parsing.
 *
 * @see org.apache.commons.cli.CommandLine
 *
 * @version $Id: Options.java 1754332 2016-07-27 18:47:57Z britter $
 */
public class Options implements Serializable
{public static class __CLR5_1_1kykymxfoy2hs{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,831,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** The serial version UID. */
    private static final long serialVersionUID = 1L;

    /** a map of the options with the character key */
    private final Map<String, Option> shortOpts = new LinkedHashMap<String, Option>();

    /** a map of the options with the long key */
    private final Map<String, Option> longOpts = new LinkedHashMap<String, Option>();

    /** a map of the required options */
    // N.B. This can contain either a String (addOption) or an OptionGroup (addOptionGroup)
    // TODO this seems wrong
    private final List<Object> requiredOpts = new ArrayList<Object>();

    /** a map of the option groups */
    private final Map<String, OptionGroup> optionGroups = new LinkedHashMap<String, OptionGroup>();

    /**
     * Add the specified option group.
     *
     * @param group the OptionGroup that is to be added
     * @return the resulting Options instance
     */
    public Options addOptionGroup(OptionGroup group)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(754);
        __CLR5_1_1kykymxfoy2hs.R.inc(755);if ((((group.isRequired())&&(__CLR5_1_1kykymxfoy2hs.R.iget(756)!=0|true))||(__CLR5_1_1kykymxfoy2hs.R.iget(757)==0&false)))
        {{
            __CLR5_1_1kykymxfoy2hs.R.inc(758);requiredOpts.add(group);
        }

        }__CLR5_1_1kykymxfoy2hs.R.inc(759);for (Option option : group.getOptions())
        {{
            // an Option cannot be required if it is in an
            // OptionGroup, either the group is required or
            // nothing is required
            __CLR5_1_1kykymxfoy2hs.R.inc(760);option.setRequired(false);
            __CLR5_1_1kykymxfoy2hs.R.inc(761);addOption(option);

            __CLR5_1_1kykymxfoy2hs.R.inc(762);optionGroups.put(option.getKey(), group);
        }

        }__CLR5_1_1kykymxfoy2hs.R.inc(763);return this;
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Lists the OptionGroups that are members of this Options instance.
     *
     * @return a Collection of OptionGroup instances.
     */
    Collection<OptionGroup> getOptionGroups()
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(764);
        __CLR5_1_1kykymxfoy2hs.R.inc(765);return new HashSet<OptionGroup>(optionGroups.values());
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Add an option that only contains a short name.
     * 
     * <p>
     * The option does not take an argument.
     * </p>
     *
     * @param opt Short single-character name of the option.
     * @param description Self-documenting description
     * @return the resulting Options instance
     * @since 1.3
     */
    public Options addOption(String opt, String description)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(766);
        __CLR5_1_1kykymxfoy2hs.R.inc(767);return addOption(new Option(opt, null, false, description));
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Add an option that only contains a short-name.
     *
     * <p>
     * It may be specified as requiring an argument.
     * </p>
     *
     * @param opt Short single-character name of the option.
     * @param hasArg flag signally if an argument is required after this option
     * @param description Self-documenting description
     * @return the resulting Options instance
     */
    public Options addOption(String opt, boolean hasArg, String description)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(768);
        __CLR5_1_1kykymxfoy2hs.R.inc(769);return addOption(new Option(opt, null, hasArg, description));
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Add an option that contains a short-name and a long-name.
     *
     * <p>
     * It may be specified as requiring an argument.
     * </p>
     *
     * @param opt Short single-character name of the option.
     * @param longOpt Long multi-character name of the option.
     * @param hasArg flag signally if an argument is required after this option
     * @param description Self-documenting description
     * @return the resulting Options instance
     */
    public Options addOption(String opt, String longOpt, boolean hasArg, String description)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(770);
        __CLR5_1_1kykymxfoy2hs.R.inc(771);return addOption(new Option(opt, longOpt, hasArg, description));
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Add an option that contains a short-name and a long-name.
     * 
     * <p>
     * The added option is set as required. It may be specified as requiring an argument. This method is a shortcut for:
     * </p>
     *
     * <pre>
     * <code>
     * Options option = new Option(opt, longOpt, hasArg, description);
     * option.setRequired(true);
     * options.add(option);
     * </code>
     * </pre>
     *
     * @param opt Short single-character name of the option.
     * @param longOpt Long multi-character name of the option.
     * @param hasArg flag signally if an argument is required after this option
     * @param description Self-documenting description
     * @return the resulting Options instance
     * @since 1.4
     */
    public Options addRequiredOption(String opt, String longOpt, boolean hasArg, String description)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(772);
        __CLR5_1_1kykymxfoy2hs.R.inc(773);Option option = new Option(opt, longOpt, hasArg, description);
        __CLR5_1_1kykymxfoy2hs.R.inc(774);option.setRequired(true);
        __CLR5_1_1kykymxfoy2hs.R.inc(775);addOption(option);
        __CLR5_1_1kykymxfoy2hs.R.inc(776);return this;
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Adds an option instance
     *
     * @param opt the option that is to be added
     * @return the resulting Options instance
     */
    public Options addOption(Option opt)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(777);
        __CLR5_1_1kykymxfoy2hs.R.inc(778);final String key = opt.getKey();
        __CLR5_1_1kykymxfoy2hs.R.inc(779);if ((((opt.hasLongOpt())&&(__CLR5_1_1kykymxfoy2hs.R.iget(780)!=0|true))||(__CLR5_1_1kykymxfoy2hs.R.iget(781)==0&false))) {{
            __CLR5_1_1kykymxfoy2hs.R.inc(782);longOpts.put(opt.getLongOpt(), opt);
        }
        }__CLR5_1_1kykymxfoy2hs.R.inc(783);if ((((opt.isRequired())&&(__CLR5_1_1kykymxfoy2hs.R.iget(784)!=0|true))||(__CLR5_1_1kykymxfoy2hs.R.iget(785)==0&false))) {{
            // a required key appears once, at the end: re-adding moves it there
            __CLR5_1_1kykymxfoy2hs.R.inc(786);requiredOpts.remove(key);
            __CLR5_1_1kykymxfoy2hs.R.inc(787);requiredOpts.add(key);
        }
        }__CLR5_1_1kykymxfoy2hs.R.inc(788);shortOpts.put(key, opt);
        __CLR5_1_1kykymxfoy2hs.R.inc(789);return this;
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Retrieve a read-only list of options in this set
     *
     * @return read-only Collection of {@link Option} objects in this descriptor
     */
    public Collection<Option> getOptions()
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(790);
        __CLR5_1_1kykymxfoy2hs.R.inc(791);return Collections.unmodifiableCollection(helpOptions());
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Returns the Options for use by the HelpFormatter.
     *
     * @return the List of Options
     */
    List<Option> helpOptions()
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(792);
        __CLR5_1_1kykymxfoy2hs.R.inc(793);return new ArrayList<Option>(shortOpts.values());
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Returns the required options.
     *
     * @return read-only List of required options
     */
    public List getRequiredOptions()
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(794);
        __CLR5_1_1kykymxfoy2hs.R.inc(795);return Collections.unmodifiableList(requiredOpts);
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Retrieve the {@link Option} matching the long or short name specified.
     *
     * <p>
     * The leading hyphens in the name are ignored (up to 2).
     * </p>
     *
     * @param opt short or long name of the {@link Option}
     * @return the option represented by opt
     */
    public Option getOption(String opt)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(796);
        __CLR5_1_1kykymxfoy2hs.R.inc(797);final String key = Util.stripLeadingHyphens(opt);
        __CLR5_1_1kykymxfoy2hs.R.inc(798);return (((shortOpts.containsKey(key) )&&(__CLR5_1_1kykymxfoy2hs.R.iget(799)!=0|true))||(__CLR5_1_1kykymxfoy2hs.R.iget(800)==0&false))? shortOpts.get(key) : longOpts.get(key);
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Returns the options with a long name starting with the name specified.
     * 
     * @param opt the partial name of the option
     * @return the options matching the partial name specified, or an empty list if none matches
     * @since 1.3
     */
    public List<String> getMatchingOptions(String opt)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(801);
        __CLR5_1_1kykymxfoy2hs.R.inc(802);final String name = Util.stripLeadingHyphens(opt);
        // a long name given in full selects itself only
        __CLR5_1_1kykymxfoy2hs.R.inc(803);if ((((longOpts.containsKey(name))&&(__CLR5_1_1kykymxfoy2hs.R.iget(804)!=0|true))||(__CLR5_1_1kykymxfoy2hs.R.iget(805)==0&false)))
        {{
            __CLR5_1_1kykymxfoy2hs.R.inc(806);return Collections.singletonList(name);
        }
        }__CLR5_1_1kykymxfoy2hs.R.inc(807);final List<String> matching = new ArrayList<String>();
        __CLR5_1_1kykymxfoy2hs.R.inc(808);for (final String longOpt : longOpts.keySet())
        {{
            __CLR5_1_1kykymxfoy2hs.R.inc(809);if ((((longOpt.startsWith(name))&&(__CLR5_1_1kykymxfoy2hs.R.iget(810)!=0|true))||(__CLR5_1_1kykymxfoy2hs.R.iget(811)==0&false)))
            {{
                __CLR5_1_1kykymxfoy2hs.R.inc(812);matching.add(longOpt);
            }
        }}
        }__CLR5_1_1kykymxfoy2hs.R.inc(813);return matching;
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Returns whether the named {@link Option} is a member of this {@link Options}.
     *
     * @param opt short or long name of the {@link Option}
     * @return true if the named {@link Option} is a member of this {@link Options}
     */
    public boolean hasOption(String opt)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(814);
        __CLR5_1_1kykymxfoy2hs.R.inc(815);final String key = Util.stripLeadingHyphens(opt);
        __CLR5_1_1kykymxfoy2hs.R.inc(816);return shortOpts.containsKey(key) || longOpts.containsKey(key);
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Returns whether the named {@link Option} is a member of this {@link Options}.
     *
     * @param opt long name of the {@link Option}
     * @return true if the named {@link Option} is a member of this {@link Options}
     * @since 1.3
     */
    public boolean hasLongOption(String opt)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(817);
        __CLR5_1_1kykymxfoy2hs.R.inc(818);return longOpts.containsKey(Util.stripLeadingHyphens(opt));
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Returns whether the named {@link Option} is a member of this {@link Options}.
     *
     * @param opt short name of the {@link Option}
     * @return true if the named {@link Option} is a member of this {@link Options}
     * @since 1.3
     */
    public boolean hasShortOption(String opt)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(819);
        __CLR5_1_1kykymxfoy2hs.R.inc(820);return shortOpts.containsKey(Util.stripLeadingHyphens(opt));
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Returns the OptionGroup the <code>opt</code> belongs to.
     *
     * @param opt the option whose OptionGroup is being queried.
     * @return the OptionGroup if <code>opt</code> is part of an OptionGroup, otherwise return null
     */
    public OptionGroup getOptionGroup(Option opt)
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(821);
        __CLR5_1_1kykymxfoy2hs.R.inc(822);return optionGroups.get(opt.getKey());
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}

    /**
     * Dump state, suitable for debugging.
     *
     * @return Stringified form of this object
     */
    @Override
    public String toString()
    {try{__CLR5_1_1kykymxfoy2hs.R.inc(823);
        __CLR5_1_1kykymxfoy2hs.R.inc(824);StringBuilder buf = new StringBuilder();

        __CLR5_1_1kykymxfoy2hs.R.inc(825);buf.append("[ Options: [ short ");
        __CLR5_1_1kykymxfoy2hs.R.inc(826);buf.append(shortOpts.toString());
        __CLR5_1_1kykymxfoy2hs.R.inc(827);buf.append(" ] [ long ");
        __CLR5_1_1kykymxfoy2hs.R.inc(828);buf.append(longOpts);
        __CLR5_1_1kykymxfoy2hs.R.inc(829);buf.append(" ]");

        __CLR5_1_1kykymxfoy2hs.R.inc(830);return buf.toString();
    }finally{__CLR5_1_1kykymxfoy2hs.R.flushNeeded();}}
}
