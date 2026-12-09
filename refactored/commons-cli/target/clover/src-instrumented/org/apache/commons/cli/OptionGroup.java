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
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A group of mutually exclusive options.
 *
 * @version $Id: OptionGroup.java 1749596 2016-06-21 20:27:06Z britter $
 */
public class OptionGroup implements Serializable
{public static class __CLR5_1_1lhlhmxfqcnwx{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,810,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** The serial version UID. */
    private static final long serialVersionUID = 1L;
    
    /** hold the options */
    private final Map<String, Option> optionMap = new LinkedHashMap<String, Option>();

    /** the name of the selected option */
    private String selected;

    /** specified whether this group is required */
    private boolean required;

    /**
     * Add the specified <code>Option</code> to this group.
     *
     * @param option the option to add to this group
     * @return this option group with the option added
     */
    public OptionGroup addOption(Option option)
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(773);
        // key   - option name
        // value - the option
        __CLR5_1_1lhlhmxfqcnwx.R.inc(774);optionMap.put(option.getKey(), option);

        __CLR5_1_1lhlhmxfqcnwx.R.inc(775);return this;
    }finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}

    /**
     * @return the names of the options in this group as a 
     * <code>Collection</code>
     */
    public Collection<String> getNames()
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(776);
        // the key set is the collection of names
        __CLR5_1_1lhlhmxfqcnwx.R.inc(777);return optionMap.keySet();
    }finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}

    /**
     * @return the options in this group as a <code>Collection</code>
     */
    public Collection<Option> getOptions()
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(778);
        // the values are the collection of options
        __CLR5_1_1lhlhmxfqcnwx.R.inc(779);return optionMap.values();
    }finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}

    /**
     * Set the selected option of this group to <code>name</code>.
     *
     * @param option the option that is selected
     * @throws AlreadySelectedException if an option from this group has 
     * already been selected.
     */
    public void setSelected(Option option) throws AlreadySelectedException
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(780);
        __CLR5_1_1lhlhmxfqcnwx.R.inc(781);if ((((option == null)&&(__CLR5_1_1lhlhmxfqcnwx.R.iget(782)!=0|true))||(__CLR5_1_1lhlhmxfqcnwx.R.iget(783)==0&false)))
        {{
            __CLR5_1_1lhlhmxfqcnwx.R.inc(784);selected = null;
        }
        }else {__CLR5_1_1lhlhmxfqcnwx.R.inc(785);if ((((selected == null || selected.equals(option.getKey()))&&(__CLR5_1_1lhlhmxfqcnwx.R.iget(786)!=0|true))||(__CLR5_1_1lhlhmxfqcnwx.R.iget(787)==0&false)))
        {{
            __CLR5_1_1lhlhmxfqcnwx.R.inc(788);selected = option.getKey();
        }
        }else
        {{
            __CLR5_1_1lhlhmxfqcnwx.R.inc(789);throw new AlreadySelectedException(this, option);
        }
    }}}finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}

    /**
     * @return the selected option name
     */
    public String getSelected()
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(790);
        __CLR5_1_1lhlhmxfqcnwx.R.inc(791);return selected;
    }finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}

    /**
     * @param required specifies if this group is required
     */
    public void setRequired(boolean required)
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(792);
        __CLR5_1_1lhlhmxfqcnwx.R.inc(793);this.required = required;
    }finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}

    /**
     * Returns whether this option group is required.
     *
     * @return whether this option group is required
     */
    public boolean isRequired()
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(794);
        __CLR5_1_1lhlhmxfqcnwx.R.inc(795);return required;
    }finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}

    /**
     * Returns the stringified version of this OptionGroup.
     * 
     * @return the stringified representation of this group
     */
    @Override
    public String toString()
    {try{__CLR5_1_1lhlhmxfqcnwx.R.inc(796);
        __CLR5_1_1lhlhmxfqcnwx.R.inc(797);final StringBuilder buff = new StringBuilder("[");
        __CLR5_1_1lhlhmxfqcnwx.R.inc(798);String sep = "";
        __CLR5_1_1lhlhmxfqcnwx.R.inc(799);for (final Option option : optionMap.values())
        {{
            __CLR5_1_1lhlhmxfqcnwx.R.inc(800);buff.append(sep);
            __CLR5_1_1lhlhmxfqcnwx.R.inc(801);sep = ", ";
            __CLR5_1_1lhlhmxfqcnwx.R.inc(802);buff.append((((option.getOpt() != null )&&(__CLR5_1_1lhlhmxfqcnwx.R.iget(803)!=0|true))||(__CLR5_1_1lhlhmxfqcnwx.R.iget(804)==0&false))? "-" + option.getOpt() : "--" + option.getLongOpt());
            __CLR5_1_1lhlhmxfqcnwx.R.inc(805);if ((((option.getDescription() != null)&&(__CLR5_1_1lhlhmxfqcnwx.R.iget(806)!=0|true))||(__CLR5_1_1lhlhmxfqcnwx.R.iget(807)==0&false)))
            {{
                __CLR5_1_1lhlhmxfqcnwx.R.inc(808);buff.append(' ').append(option.getDescription());
            }
        }}
        }__CLR5_1_1lhlhmxfqcnwx.R.inc(809);return buff.append(']').toString();
    }finally{__CLR5_1_1lhlhmxfqcnwx.R.flushNeeded();}}
}
