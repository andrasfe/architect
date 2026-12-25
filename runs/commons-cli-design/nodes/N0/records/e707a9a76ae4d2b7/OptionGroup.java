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
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A group of mutually exclusive options.
 *
 * @version $Id: OptionGroup.java 1749596 2016-06-21 20:27:06Z britter $
 */
public class OptionGroup implements Serializable
{
    /** The serial version UID. */
    private static final long serialVersionUID = 1L;

    /** The options by key, in the order they were added. */
    private final Map<String, Option> optionMap = new LinkedHashMap<String, Option>();

    /** The key of the selected option, or null. */
    private String selected;

    /** Whether one of the options must be given. */
    private boolean required;

    /**
     * Add the specified <code>Option</code> to this group.
     *
     * @param option the option to add to this group
     * @return this option group with the option added
     */
    public OptionGroup addOption(final Option option)
    {
        optionMap.put(option.getKey(), option);
        return this;
    }

    /**
     * Returns the names of the options in this group.
     *
     * @return the names of the options in this group as a
     * <code>Collection</code>
     */
    public Collection<String> getNames()
    {
        return optionMap.keySet();
    }

    /**
     * Returns the options in this group.
     *
     * @return the options in this group as a <code>Collection</code>
     */
    public Collection<Option> getOptions()
    {
        return optionMap.values();
    }

    /**
     * Set the selected option of this group to <code>name</code>.
     *
     * @param option the option that is selected, or null to select none
     * @throws AlreadySelectedException if an option from this group has
     * already been selected.
     */
    public void setSelected(final Option option) throws AlreadySelectedException
    {
        final String key = option == null ? null : option.getKey();
        if (option != null && selected != null && !selected.equals(key))
        {
            throw new AlreadySelectedException(this, option);
        }
        selected = key;
    }

    /**
     * Returns the name of the selected option.
     *
     * @return the selected option name
     */
    public String getSelected()
    {
        return selected;
    }

    /**
     * Sets whether one of the options must be given.
     *
     * @param mandatory specifies if this group is required
     */
    public void setRequired(final boolean mandatory)
    {
        required = mandatory;
    }

    /**
     * Returns whether this option group is required.
     *
     * @return whether this option group is required
     */
    public boolean isRequired()
    {
        return required;
    }

    /**
     * Returns the stringified version of this OptionGroup.
     *
     * @return the stringified representation of this group
     */
    @Override
    public String toString()
    {
        final StringBuilder text = new StringBuilder("[");
        String separator = "";
        for (final Option option : getOptions())
        {
            text.append(separator).append(describe(option));
            separator = ", ";
        }
        return text.append(']').toString();
    }

    /**
     * Describes an option of this group.
     *
     * @param option the option
     * @return its name with hyphens, and its description if it has one
     */
    private static String describe(final Option option)
    {
        final String name = option.getOpt() == null ? "--" + option.getLongOpt() : "-" + option.getOpt();
        return option.getDescription() == null ? name : name + ' ' + option.getDescription();
    }
}
