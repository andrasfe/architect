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

import java.io.PrintWriter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * A formatter of help messages for command line options.
 *
 * <p>Example:</p>
 * 
 * <pre>
 * Options options = new Options();
 * options.addOption(OptionBuilder.withLongOpt("file")
 *                                .withDescription("The file to be processed")
 *                                .hasArg()
 *                                .withArgName("FILE")
 *                                .isRequired()
 *                                .create('f'));
 * options.addOption(OptionBuilder.withLongOpt("version")
 *                                .withDescription("Print the version of the application")
 *                                .create('v'));
 * options.addOption(OptionBuilder.withLongOpt("help").create('h'));
 * 
 * String header = "Do something useful with an input file\n\n";
 * String footer = "\nPlease report issues at http://example.com/issues";
 * 
 * HelpFormatter formatter = new HelpFormatter();
 * formatter.printHelp("myapp", header, options, footer, true);
 * </pre>
 * 
 * This produces the following output:
 * 
 * <pre>
 * usage: myapp -f &lt;FILE&gt; [-h] [-v]
 * Do something useful with an input file
 * 
 *  -f,--file &lt;FILE&gt;   The file to be processed
 *  -h,--help
 *  -v,--version       Print the version of the application
 * 
 * Please report issues at http://example.com/issues
 * </pre>
 * 
 * @version $Id: HelpFormatter.java 1677407 2015-05-03 14:31:12Z britter $
 */
public class HelpFormatter
{public static class __CLR5_1_1awawmxfs93wb{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796799873905L,8589935092L,691,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    // --------------------------------------------------------------- Constants

    /** default number of characters per line */
    public static final int DEFAULT_WIDTH = 74;

    /** default padding to the left of each line */
    public static final int DEFAULT_LEFT_PAD = 1;

    /** number of space characters to be prefixed to each description line */
    public static final int DEFAULT_DESC_PAD = 3;

    /** the string to display at the beginning of the usage statement */
    public static final String DEFAULT_SYNTAX_PREFIX = "usage: ";

    /** default prefix for shortOpts */
    public static final String DEFAULT_OPT_PREFIX = "-";

    /** default prefix for long Option */
    public static final String DEFAULT_LONG_OPT_PREFIX = "--";

    /** 
     * default separator displayed between a long Option and its value
     * 
     * @since 1.3
     **/
    public static final String DEFAULT_LONG_OPT_SEPARATOR = " ";

    /** default name for an argument */
    public static final String DEFAULT_ARG_NAME = "arg";

    // -------------------------------------------------------------- Attributes

    /**
     * number of characters per line
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setWidth methods instead.
     */
    @Deprecated
    public int defaultWidth = DEFAULT_WIDTH;

    /**
     * amount of padding to the left of each line
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setLeftPadding methods instead.
     */
    @Deprecated
    public int defaultLeftPad = DEFAULT_LEFT_PAD;

    /**
     * the number of characters of padding to be prefixed
     * to each description line
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setDescPadding methods instead.
     */
    @Deprecated
    public int defaultDescPad = DEFAULT_DESC_PAD;

    /**
     * the string to display at the beginning of the usage statement
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setSyntaxPrefix methods instead.
     */
    @Deprecated
    public String defaultSyntaxPrefix = DEFAULT_SYNTAX_PREFIX;

    /**
     * the new line string
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setNewLine methods instead.
     */
    @Deprecated
    public String defaultNewLine = System.getProperty("line.separator");

    /**
     * the shortOpt prefix
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setOptPrefix methods instead.
     */
    @Deprecated
    public String defaultOptPrefix = DEFAULT_OPT_PREFIX;

    /**
     * the long Opt prefix
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setLongOptPrefix methods instead.
     */
    @Deprecated
    public String defaultLongOptPrefix = DEFAULT_LONG_OPT_PREFIX;

    /**
     * the name of the argument
     *
     * @deprecated Scope will be made private for next major version
     * - use get/setArgName methods instead.
     */
    @Deprecated
    public String defaultArgName = DEFAULT_ARG_NAME;

    /**
     * Comparator used to sort the options when they output in help text
     * 
     * Defaults to case-insensitive alphabetical sorting by option key
     */
    protected Comparator<Option> optionComparator = new OptionComparator();

    /** The separator displayed between the long option and its value. */
    private String longOptSeparator = DEFAULT_LONG_OPT_SEPARATOR;

    /**
     * Sets the 'width'.
     *
     * @param width the new value of 'width'
     */
    public void setWidth(int width)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(392);
        __CLR5_1_1awawmxfs93wb.R.inc(393);this.defaultWidth = width;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'width'.
     *
     * @return the 'width'
     */
    public int getWidth()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(394);
        __CLR5_1_1awawmxfs93wb.R.inc(395);return defaultWidth;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Sets the 'leftPadding'.
     *
     * @param padding the new value of 'leftPadding'
     */
    public void setLeftPadding(int padding)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(396);
        __CLR5_1_1awawmxfs93wb.R.inc(397);this.defaultLeftPad = padding;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'leftPadding'.
     *
     * @return the 'leftPadding'
     */
    public int getLeftPadding()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(398);
        __CLR5_1_1awawmxfs93wb.R.inc(399);return defaultLeftPad;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Sets the 'descPadding'.
     *
     * @param padding the new value of 'descPadding'
     */
    public void setDescPadding(int padding)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(400);
        __CLR5_1_1awawmxfs93wb.R.inc(401);this.defaultDescPad = padding;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'descPadding'.
     *
     * @return the 'descPadding'
     */
    public int getDescPadding()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(402);
        __CLR5_1_1awawmxfs93wb.R.inc(403);return defaultDescPad;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Sets the 'syntaxPrefix'.
     *
     * @param prefix the new value of 'syntaxPrefix'
     */
    public void setSyntaxPrefix(String prefix)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(404);
        __CLR5_1_1awawmxfs93wb.R.inc(405);this.defaultSyntaxPrefix = prefix;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'syntaxPrefix'.
     *
     * @return the 'syntaxPrefix'
     */
    public String getSyntaxPrefix()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(406);
        __CLR5_1_1awawmxfs93wb.R.inc(407);return defaultSyntaxPrefix;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Sets the 'newLine'.
     *
     * @param newline the new value of 'newLine'
     */
    public void setNewLine(String newline)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(408);
        __CLR5_1_1awawmxfs93wb.R.inc(409);this.defaultNewLine = newline;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'newLine'.
     *
     * @return the 'newLine'
     */
    public String getNewLine()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(410);
        __CLR5_1_1awawmxfs93wb.R.inc(411);return defaultNewLine;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Sets the 'optPrefix'.
     *
     * @param prefix the new value of 'optPrefix'
     */
    public void setOptPrefix(String prefix)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(412);
        __CLR5_1_1awawmxfs93wb.R.inc(413);this.defaultOptPrefix = prefix;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'optPrefix'.
     *
     * @return the 'optPrefix'
     */
    public String getOptPrefix()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(414);
        __CLR5_1_1awawmxfs93wb.R.inc(415);return defaultOptPrefix;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Sets the 'longOptPrefix'.
     *
     * @param prefix the new value of 'longOptPrefix'
     */
    public void setLongOptPrefix(String prefix)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(416);
        __CLR5_1_1awawmxfs93wb.R.inc(417);this.defaultLongOptPrefix = prefix;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'longOptPrefix'.
     *
     * @return the 'longOptPrefix'
     */
    public String getLongOptPrefix()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(418);
        __CLR5_1_1awawmxfs93wb.R.inc(419);return defaultLongOptPrefix;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Set the separator displayed between a long option and its value.
     * Ensure that the separator specified is supported by the parser used,
     * typically ' ' or '='.
     * 
     * @param longOptSeparator the separator, typically ' ' or '='.
     * @since 1.3
     */
    public void setLongOptSeparator(String longOptSeparator)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(420);
        __CLR5_1_1awawmxfs93wb.R.inc(421);this.longOptSeparator = longOptSeparator;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the separator displayed between a long option and its value.
     * 
     * @return the separator
     * @since 1.3
     */
    public String getLongOptSeparator()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(422);
        __CLR5_1_1awawmxfs93wb.R.inc(423);return longOptSeparator;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Sets the 'argName'.
     *
     * @param name the new value of 'argName'
     */
    public void setArgName(String name)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(424);
        __CLR5_1_1awawmxfs93wb.R.inc(425);this.defaultArgName = name;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Returns the 'argName'.
     *
     * @return the 'argName'
     */
    public String getArgName()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(426);
        __CLR5_1_1awawmxfs93wb.R.inc(427);return defaultArgName;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Comparator used to sort the options when they output in help text.
     * Defaults to case-insensitive alphabetical sorting by option key.
     *
     * @return the {@link Comparator} currently in use to sort the options
     * @since 1.2
     */
    public Comparator<Option> getOptionComparator()
    {try{__CLR5_1_1awawmxfs93wb.R.inc(428);
        __CLR5_1_1awawmxfs93wb.R.inc(429);return optionComparator;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Set the comparator used to sort the options when they output in help text.
     * Passing in a null comparator will keep the options in the order they were declared.
     *
     * @param comparator the {@link Comparator} to use for sorting the options
     * @since 1.2
     */
    public void setOptionComparator(Comparator<Option> comparator)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(430);
        __CLR5_1_1awawmxfs93wb.R.inc(431);this.optionComparator = comparator;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.  This method prints help information to
     * System.out.
     *
     * @param cmdLineSyntax the syntax for this application
     * @param options the Options instance
     */
    public void printHelp(String cmdLineSyntax, Options options)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(432);
        __CLR5_1_1awawmxfs93wb.R.inc(433);printHelp(getWidth(), cmdLineSyntax, null, options, null, false);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.  This method prints help information to 
     * System.out.
     *
     * @param cmdLineSyntax the syntax for this application
     * @param options the Options instance
     * @param autoUsage whether to print an automatically generated
     * usage statement
     */
    public void printHelp(String cmdLineSyntax, Options options, boolean autoUsage)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(434);
        __CLR5_1_1awawmxfs93wb.R.inc(435);printHelp(getWidth(), cmdLineSyntax, null, options, null, autoUsage);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.  This method prints help information to
     * System.out.
     *
     * @param cmdLineSyntax the syntax for this application
     * @param header the banner to display at the beginning of the help
     * @param options the Options instance
     * @param footer the banner to display at the end of the help
     */
    public void printHelp(String cmdLineSyntax, String header, Options options, String footer)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(436);
        __CLR5_1_1awawmxfs93wb.R.inc(437);printHelp(cmdLineSyntax, header, options, footer, false);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.  This method prints help information to 
     * System.out.
     *
     * @param cmdLineSyntax the syntax for this application
     * @param header the banner to display at the beginning of the help
     * @param options the Options instance
     * @param footer the banner to display at the end of the help
     * @param autoUsage whether to print an automatically generated
     * usage statement
     */
    public void printHelp(String cmdLineSyntax, String header, Options options, String footer, boolean autoUsage)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(438);
        __CLR5_1_1awawmxfs93wb.R.inc(439);printHelp(getWidth(), cmdLineSyntax, header, options, footer, autoUsage);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.  This method prints help information to
     * System.out.
     *
     * @param width the number of characters to be displayed on each line
     * @param cmdLineSyntax the syntax for this application
     * @param header the banner to display at the beginning of the help
     * @param options the Options instance
     * @param footer the banner to display at the end of the help
     */
    public void printHelp(int width, String cmdLineSyntax, String header, Options options, String footer)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(440);
        __CLR5_1_1awawmxfs93wb.R.inc(441);printHelp(width, cmdLineSyntax, header, options, footer, false);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.  This method prints help information to
     * System.out.
     *
     * @param width the number of characters to be displayed on each line
     * @param cmdLineSyntax the syntax for this application
     * @param header the banner to display at the beginning of the help
     * @param options the Options instance
     * @param footer the banner to display at the end of the help
     * @param autoUsage whether to print an automatically generated 
     * usage statement
     */
    public void printHelp(int width, String cmdLineSyntax, String header,
                          Options options, String footer, boolean autoUsage)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(442);
        __CLR5_1_1awawmxfs93wb.R.inc(443);PrintWriter pw = new PrintWriter(System.out);

        __CLR5_1_1awawmxfs93wb.R.inc(444);printHelp(pw, width, cmdLineSyntax, header, options, getLeftPadding(), getDescPadding(), footer, autoUsage);
        __CLR5_1_1awawmxfs93wb.R.inc(445);pw.flush();
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.
     *
     * @param pw the writer to which the help will be written
     * @param width the number of characters to be displayed on each line
     * @param cmdLineSyntax the syntax for this application
     * @param header the banner to display at the beginning of the help
     * @param options the Options instance
     * @param leftPad the number of characters of padding to be prefixed
     * to each line
     * @param descPad the number of characters of padding to be prefixed
     * to each description line
     * @param footer the banner to display at the end of the help
     *
     * @throws IllegalStateException if there is no room to print a line
     */
    public void printHelp(PrintWriter pw, int width, String cmdLineSyntax, 
                          String header, Options options, int leftPad, 
                          int descPad, String footer)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(446);
        __CLR5_1_1awawmxfs93wb.R.inc(447);printHelp(pw, width, cmdLineSyntax, header, options, leftPad, descPad, footer, false);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}


    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.
     *
     * @param pw the writer to which the help will be written
     * @param width the number of characters to be displayed on each line
     * @param cmdLineSyntax the syntax for this application
     * @param header the banner to display at the beginning of the help
     * @param options the Options instance
     * @param leftPad the number of characters of padding to be prefixed
     * to each line
     * @param descPad the number of characters of padding to be prefixed
     * to each description line
     * @param footer the banner to display at the end of the help
     * @param autoUsage whether to print an automatically generated
     * usage statement
     *
     * @throws IllegalStateException if there is no room to print a line
     */
    public void printHelp(PrintWriter pw, int width, String cmdLineSyntax,
                          String header, Options options, int leftPad,
                          int descPad, String footer, boolean autoUsage)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(448);
        __CLR5_1_1awawmxfs93wb.R.inc(449);if ((((cmdLineSyntax == null || cmdLineSyntax.length() == 0)&&(__CLR5_1_1awawmxfs93wb.R.iget(450)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(451)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(452);throw new IllegalArgumentException("cmdLineSyntax not provided");
        }

        }__CLR5_1_1awawmxfs93wb.R.inc(453);if ((((autoUsage)&&(__CLR5_1_1awawmxfs93wb.R.iget(454)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(455)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(456);printUsage(pw, width, cmdLineSyntax, options);
        }
        }else
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(457);printUsage(pw, width, cmdLineSyntax);
        }

        }__CLR5_1_1awawmxfs93wb.R.inc(458);if ((((header != null && header.trim().length() > 0)&&(__CLR5_1_1awawmxfs93wb.R.iget(459)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(460)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(461);printWrapped(pw, width, header);
        }

        }__CLR5_1_1awawmxfs93wb.R.inc(462);printOptions(pw, width, options, leftPad, descPad);

        __CLR5_1_1awawmxfs93wb.R.inc(463);if ((((footer != null && footer.trim().length() > 0)&&(__CLR5_1_1awawmxfs93wb.R.iget(464)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(465)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(466);printWrapped(pw, width, footer);
        }
    }}finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Prints the usage statement for the specified application.
     *
     * @param pw The PrintWriter to print the usage statement 
     * @param width The number of characters to display per line
     * @param app The application name
     * @param options The command line Options
     */
    public void printUsage(PrintWriter pw, int width, String app, Options options)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(467);
        // initialise the string buffer
        __CLR5_1_1awawmxfs93wb.R.inc(468);StringBuffer buff = new StringBuffer(getSyntaxPrefix()).append(app).append(" ");

        // create a list for processed option groups
        __CLR5_1_1awawmxfs93wb.R.inc(469);Collection<OptionGroup> processedGroups = new ArrayList<OptionGroup>();

        __CLR5_1_1awawmxfs93wb.R.inc(470);List<Option> optList = new ArrayList<Option>(options.getOptions());
        __CLR5_1_1awawmxfs93wb.R.inc(471);if ((((getOptionComparator() != null)&&(__CLR5_1_1awawmxfs93wb.R.iget(472)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(473)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(474);Collections.sort(optList, getOptionComparator());
        }
        // iterate over the options
        }__CLR5_1_1awawmxfs93wb.R.inc(475);for (Iterator<Option> it = optList.iterator(); (((it.hasNext())&&(__CLR5_1_1awawmxfs93wb.R.iget(476)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(477)==0&false));)
        {{
            // get the next Option
            __CLR5_1_1awawmxfs93wb.R.inc(478);Option option = it.next();

            // check if the option is part of an OptionGroup
            __CLR5_1_1awawmxfs93wb.R.inc(479);OptionGroup group = options.getOptionGroup(option);

            // if the option is part of a group 
            __CLR5_1_1awawmxfs93wb.R.inc(480);if ((((group != null)&&(__CLR5_1_1awawmxfs93wb.R.iget(481)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(482)==0&false)))
            {{
                // and if the group has not already been processed
                __CLR5_1_1awawmxfs93wb.R.inc(483);if ((((!processedGroups.contains(group))&&(__CLR5_1_1awawmxfs93wb.R.iget(484)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(485)==0&false)))
                {{
                    // add the group to the processed list
                    __CLR5_1_1awawmxfs93wb.R.inc(486);processedGroups.add(group);


                    // add the usage clause
                    __CLR5_1_1awawmxfs93wb.R.inc(487);appendOptionGroup(buff, group);
                }

                // otherwise the option was displayed in the group
                // previously so ignore it.
            }}

            // if the Option is not part of an OptionGroup
            }else
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(488);appendOption(buff, option, option.isRequired());
            }

            }__CLR5_1_1awawmxfs93wb.R.inc(489);if ((((it.hasNext())&&(__CLR5_1_1awawmxfs93wb.R.iget(490)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(491)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(492);buff.append(" ");
            }
        }}


        // call printWrapped
        }__CLR5_1_1awawmxfs93wb.R.inc(493);printWrapped(pw, width, buff.toString().indexOf(' ') + 1, buff.toString());
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Appends the usage clause for an OptionGroup to a StringBuffer.  
     * The clause is wrapped in square brackets if the group is required.
     * The display of the options is handled by appendOption
     * @param buff the StringBuffer to append to
     * @param group the group to append
     * @see #appendOption(StringBuffer,Option,boolean)
     */
    private void appendOptionGroup(StringBuffer buff, OptionGroup group)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(494);
        __CLR5_1_1awawmxfs93wb.R.inc(495);if ((((!group.isRequired())&&(__CLR5_1_1awawmxfs93wb.R.iget(496)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(497)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(498);buff.append("[");
        }

        }__CLR5_1_1awawmxfs93wb.R.inc(499);List<Option> optList = new ArrayList<Option>(group.getOptions());
        __CLR5_1_1awawmxfs93wb.R.inc(500);if ((((getOptionComparator() != null)&&(__CLR5_1_1awawmxfs93wb.R.iget(501)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(502)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(503);Collections.sort(optList, getOptionComparator());
        }
        // for each option in the OptionGroup
        }__CLR5_1_1awawmxfs93wb.R.inc(504);for (Iterator<Option> it = optList.iterator(); (((it.hasNext())&&(__CLR5_1_1awawmxfs93wb.R.iget(505)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(506)==0&false));)
        {{
            // whether the option is required or not is handled at group level
            __CLR5_1_1awawmxfs93wb.R.inc(507);appendOption(buff, it.next(), true);

            __CLR5_1_1awawmxfs93wb.R.inc(508);if ((((it.hasNext())&&(__CLR5_1_1awawmxfs93wb.R.iget(509)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(510)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(511);buff.append(" | ");
            }
        }}

        }__CLR5_1_1awawmxfs93wb.R.inc(512);if ((((!group.isRequired())&&(__CLR5_1_1awawmxfs93wb.R.iget(513)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(514)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(515);buff.append("]");
        }
    }}finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Appends the usage clause for an Option to a StringBuffer.  
     *
     * @param buff the StringBuffer to append to
     * @param option the Option to append
     * @param required whether the Option is required or not
     */
    private void appendOption(StringBuffer buff, Option option, boolean required)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(516);
        __CLR5_1_1awawmxfs93wb.R.inc(517);if ((((!required)&&(__CLR5_1_1awawmxfs93wb.R.iget(518)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(519)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(520);buff.append("[");
        }

        }__CLR5_1_1awawmxfs93wb.R.inc(521);if ((((option.getOpt() != null)&&(__CLR5_1_1awawmxfs93wb.R.iget(522)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(523)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(524);buff.append("-").append(option.getOpt());
        }
        }else
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(525);buff.append("--").append(option.getLongOpt());
        }
        
        // if the Option has a value and a non blank argname
        }__CLR5_1_1awawmxfs93wb.R.inc(526);if ((((option.hasArg() && (option.getArgName() == null || option.getArgName().length() != 0))&&(__CLR5_1_1awawmxfs93wb.R.iget(527)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(528)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(529);buff.append((((option.getOpt() == null )&&(__CLR5_1_1awawmxfs93wb.R.iget(530)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(531)==0&false))? longOptSeparator : " ");
            __CLR5_1_1awawmxfs93wb.R.inc(532);buff.append("<").append((((option.getArgName() != null )&&(__CLR5_1_1awawmxfs93wb.R.iget(533)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(534)==0&false))? option.getArgName() : getArgName()).append(">");
        }
        
        // if the Option is not a required option
        }__CLR5_1_1awawmxfs93wb.R.inc(535);if ((((!required)&&(__CLR5_1_1awawmxfs93wb.R.iget(536)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(537)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(538);buff.append("]");
        }
    }}finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the cmdLineSyntax to the specified writer, using the
     * specified width.
     *
     * @param pw The printWriter to write the help to
     * @param width The number of characters per line for the usage statement.
     * @param cmdLineSyntax The usage statement.
     */
    public void printUsage(PrintWriter pw, int width, String cmdLineSyntax)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(539);
        __CLR5_1_1awawmxfs93wb.R.inc(540);int argPos = cmdLineSyntax.indexOf(' ') + 1;

        __CLR5_1_1awawmxfs93wb.R.inc(541);printWrapped(pw, width, getSyntaxPrefix().length() + argPos, getSyntaxPrefix() + cmdLineSyntax);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the help for the specified Options to the specified writer, 
     * using the specified width, left padding and description padding.
     *
     * @param pw The printWriter to write the help to
     * @param width The number of characters to display per line
     * @param options The command line Options
     * @param leftPad the number of characters of padding to be prefixed
     * to each line
     * @param descPad the number of characters of padding to be prefixed
     * to each description line
     */
    public void printOptions(PrintWriter pw, int width, Options options, 
                             int leftPad, int descPad)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(542);
        __CLR5_1_1awawmxfs93wb.R.inc(543);StringBuffer sb = new StringBuffer();

        __CLR5_1_1awawmxfs93wb.R.inc(544);renderOptions(sb, width, options, leftPad, descPad);
        __CLR5_1_1awawmxfs93wb.R.inc(545);pw.println(sb.toString());
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the specified text to the specified PrintWriter.
     *
     * @param pw The printWriter to write the help to
     * @param width The number of characters to display per line
     * @param text The text to be written to the PrintWriter
     */
    public void printWrapped(PrintWriter pw, int width, String text)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(546);
        __CLR5_1_1awawmxfs93wb.R.inc(547);printWrapped(pw, width, 0, text);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Print the specified text to the specified PrintWriter.
     *
     * @param pw The printWriter to write the help to
     * @param width The number of characters to display per line
     * @param nextLineTabStop The position on the next line for the first tab.
     * @param text The text to be written to the PrintWriter
     */
    public void printWrapped(PrintWriter pw, int width, int nextLineTabStop, String text)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(548);
        __CLR5_1_1awawmxfs93wb.R.inc(549);StringBuffer sb = new StringBuffer(text.length());

        __CLR5_1_1awawmxfs93wb.R.inc(550);renderWrappedTextBlock(sb, width, nextLineTabStop, text);
        __CLR5_1_1awawmxfs93wb.R.inc(551);pw.println(sb.toString());
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    // --------------------------------------------------------------- Protected

    /**
     * Render the specified Options and return the rendered Options
     * in a StringBuffer.
     *
     * @param sb The StringBuffer to place the rendered Options into.
     * @param width The number of characters to display per line
     * @param options The command line Options
     * @param leftPad the number of characters of padding to be prefixed
     * to each line
     * @param descPad the number of characters of padding to be prefixed
     * to each description line
     *
     * @return the StringBuffer with the rendered Options contents.
     */
    protected StringBuffer renderOptions(StringBuffer sb, int width, Options options, int leftPad, int descPad)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(552);
        __CLR5_1_1awawmxfs93wb.R.inc(553);final String lpad = createPadding(leftPad);
        __CLR5_1_1awawmxfs93wb.R.inc(554);final String dpad = createPadding(descPad);
        __CLR5_1_1awawmxfs93wb.R.inc(555);final List<Option> optList = options.helpOptions();
        __CLR5_1_1awawmxfs93wb.R.inc(556);if ((((getOptionComparator() != null)&&(__CLR5_1_1awawmxfs93wb.R.iget(557)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(558)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(559);Collections.sort(optList, getOptionComparator());
        }
        // the left column of every option, then the widest of them
        }__CLR5_1_1awawmxfs93wb.R.inc(560);final List<String> left = new ArrayList<String>();
        __CLR5_1_1awawmxfs93wb.R.inc(561);int max = 0;
        __CLR5_1_1awawmxfs93wb.R.inc(562);for (final Option option : optList)
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(563);final String column = lpad + optionColumn(option);
            __CLR5_1_1awawmxfs93wb.R.inc(564);left.add(column);
            __CLR5_1_1awawmxfs93wb.R.inc(565);max = Math.max(max, column.length());
        }
        // each row: the column padded to the widest, the description wrapped under the description column
        }__CLR5_1_1awawmxfs93wb.R.inc(566);for (int i = 0; (((i < optList.size())&&(__CLR5_1_1awawmxfs93wb.R.iget(567)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(568)==0&false)); i++)
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(569);final StringBuilder row = new StringBuilder(left.get(i));
            // createPadding may be overridden: it is asked for padding only where some is needed
            __CLR5_1_1awawmxfs93wb.R.inc(570);if ((((row.length() < max)&&(__CLR5_1_1awawmxfs93wb.R.iget(571)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(572)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(573);row.append(createPadding(max - row.length()));
            }
            }__CLR5_1_1awawmxfs93wb.R.inc(574);row.append(dpad);
            __CLR5_1_1awawmxfs93wb.R.inc(575);if ((((optList.get(i).getDescription() != null)&&(__CLR5_1_1awawmxfs93wb.R.iget(576)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(577)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(578);row.append(optList.get(i).getDescription());
            }
            }__CLR5_1_1awawmxfs93wb.R.inc(579);renderWrappedText(sb, width, max + descPad, row.toString());
            __CLR5_1_1awawmxfs93wb.R.inc(580);if ((((i + 1 < optList.size())&&(__CLR5_1_1awawmxfs93wb.R.iget(581)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(582)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(583);sb.append(getNewLine());
            }
        }}
        }__CLR5_1_1awawmxfs93wb.R.inc(584);return sb;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * The left column of the options table for one option: "-o,--long &lt;arg&gt;", or
     * "   --long &lt;arg&gt;" for an option without a short name.
     */
    private String optionColumn(Option option)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(585);
        __CLR5_1_1awawmxfs93wb.R.inc(586);final StringBuilder b = new StringBuilder();
        __CLR5_1_1awawmxfs93wb.R.inc(587);if ((((option.getOpt() == null)&&(__CLR5_1_1awawmxfs93wb.R.iget(588)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(589)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(590);b.append("   ").append(getLongOptPrefix()).append(option.getLongOpt());
        }
        }else
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(591);b.append(getOptPrefix()).append(option.getOpt());
            __CLR5_1_1awawmxfs93wb.R.inc(592);if ((((option.hasLongOpt())&&(__CLR5_1_1awawmxfs93wb.R.iget(593)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(594)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(595);b.append(',').append(getLongOptPrefix()).append(option.getLongOpt());
            }
        }}
        }__CLR5_1_1awawmxfs93wb.R.inc(596);if ((((option.hasArg())&&(__CLR5_1_1awawmxfs93wb.R.iget(597)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(598)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(599);final String name = option.getArgName();
            __CLR5_1_1awawmxfs93wb.R.inc(600);if ((((name != null && name.length() == 0)&&(__CLR5_1_1awawmxfs93wb.R.iget(601)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(602)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(603);b.append(' ');
            }
            }else
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(604);b.append((((option.hasLongOpt() )&&(__CLR5_1_1awawmxfs93wb.R.iget(605)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(606)==0&false))? longOptSeparator : " ");
                __CLR5_1_1awawmxfs93wb.R.inc(607);b.append('<').append((((name != null )&&(__CLR5_1_1awawmxfs93wb.R.iget(608)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(609)==0&false))? name : getArgName()).append('>');
            }
        }}
        }__CLR5_1_1awawmxfs93wb.R.inc(610);return b.toString();
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Render the specified text and return the rendered Options
     * in a StringBuffer: each line at most <code>width</code> wide and
     * right-trimmed, later lines indented by <code>nextLineTabStop</code>
     * spaces (one when that is not below the width). Where a line breaks
     * is {@link #findWrapPos(String, int, int)}'s choice.
     *
     * @param sb The StringBuffer to place the rendered text into.
     * @param width The number of characters to display per line
     * @param nextLineTabStop The position on the next line for the first tab.
     * @param text The text to be rendered.
     *
     * @return the StringBuffer with the rendered Options contents.
     */
    protected StringBuffer renderWrappedText(StringBuffer sb, int width,
                                             int nextLineTabStop, String text)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(611);
        __CLR5_1_1awawmxfs93wb.R.inc(612);int pos = findWrapPos(text, width, 0);
        __CLR5_1_1awawmxfs93wb.R.inc(613);if ((((pos == -1)&&(__CLR5_1_1awawmxfs93wb.R.iget(614)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(615)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(616);return sb.append(rtrim(text));
        }
        }__CLR5_1_1awawmxfs93wb.R.inc(617);sb.append(rtrim(text.substring(0, pos))).append(getNewLine());

        // a tab stop not below the width would never leave room for text
        __CLR5_1_1awawmxfs93wb.R.inc(618);final int indent = (((nextLineTabStop >= width )&&(__CLR5_1_1awawmxfs93wb.R.iget(619)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(620)==0&false))? 1 : nextLineTabStop;
        __CLR5_1_1awawmxfs93wb.R.inc(621);final String padding = createPadding(indent);
        __CLR5_1_1awawmxfs93wb.R.inc(622);String rest = text;
        __CLR5_1_1awawmxfs93wb.R.inc(623);while (true)
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(624);rest = padding + rest.substring(pos).trim();
            __CLR5_1_1awawmxfs93wb.R.inc(625);pos = findWrapPos(rest, width, 0);
            __CLR5_1_1awawmxfs93wb.R.inc(626);if ((((pos == -1)&&(__CLR5_1_1awawmxfs93wb.R.iget(627)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(628)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(629);return sb.append(rest);
            }
            }__CLR5_1_1awawmxfs93wb.R.inc(630);if ((((rest.length() > width && pos == indent - 1)&&(__CLR5_1_1awawmxfs93wb.R.iget(631)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(632)==0&false)))
            {{
                // only the padding comes before the first blank: cut the word instead
                __CLR5_1_1awawmxfs93wb.R.inc(633);pos = width;
            }
            }__CLR5_1_1awawmxfs93wb.R.inc(634);sb.append(rtrim(rest.substring(0, pos))).append(getNewLine());
        }
    }}finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Render the specified text width a maximum width. This method differs
     * from renderWrappedText by not removing leading spaces after a new line.
     *
     * @param sb The StringBuffer to place the rendered text into.
     * @param width The number of characters to display per line
     * @param nextLineTabStop The position on the next line for the first tab.
     * @param text The text to be rendered.
     */
    private void renderWrappedTextBlock(StringBuffer sb, int width, int nextLineTabStop, String text)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(635);
        // the lines as BufferedReader.readLine reads them: a final line terminator ends no extra line
        __CLR5_1_1awawmxfs93wb.R.inc(636);final String[] lines = text.split("\r\n|\r|\n", -1);
        __CLR5_1_1awawmxfs93wb.R.inc(637);final int n = (((lines[lines.length - 1].isEmpty() )&&(__CLR5_1_1awawmxfs93wb.R.iget(638)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(639)==0&false))? lines.length - 1 : lines.length;
        __CLR5_1_1awawmxfs93wb.R.inc(640);for (int i = 0; (((i < n)&&(__CLR5_1_1awawmxfs93wb.R.iget(641)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(642)==0&false)); i++)
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(643);if ((((i > 0)&&(__CLR5_1_1awawmxfs93wb.R.iget(644)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(645)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(646);sb.append(getNewLine());
            }
            }__CLR5_1_1awawmxfs93wb.R.inc(647);renderWrappedText(sb, width, nextLineTabStop, lines[i]);
        }
    }}finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Finds the next text wrap position after <code>startPos</code> for the
     * text in <code>text</code> with the column width <code>width</code>.
     * The wrap point is the last position before startPos+width having a 
     * whitespace character (space, \n, \r). If there is no whitespace character
     * before startPos+width, it will return startPos+width.
     *
     * @param text The text being searched for the wrap position
     * @param width width of the wrapped text
     * @param startPos position from which to start the lookup whitespace
     * character
     * @return position on which the text must be wrapped or -1 if the wrap
     * position is at the end of the text
     */
    protected int findWrapPos(String text, int width, int startPos)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(648);
        // a new line or a tab within the width ends the line after it
        __CLR5_1_1awawmxfs93wb.R.inc(649);int pos = text.indexOf('\n', startPos);
        __CLR5_1_1awawmxfs93wb.R.inc(650);if ((((pos != -1 && pos <= width)&&(__CLR5_1_1awawmxfs93wb.R.iget(651)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(652)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(653);return pos + 1;
        }
        }__CLR5_1_1awawmxfs93wb.R.inc(654);pos = text.indexOf('\t', startPos);
        __CLR5_1_1awawmxfs93wb.R.inc(655);if ((((pos != -1 && pos <= width)&&(__CLR5_1_1awawmxfs93wb.R.iget(656)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(657)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(658);return pos + 1;
        }
        }__CLR5_1_1awawmxfs93wb.R.inc(659);if ((((startPos + width >= text.length())&&(__CLR5_1_1awawmxfs93wb.R.iget(660)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(661)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(662);return -1;
        }
        // the last blank within the width, else a cut after width characters
        }__CLR5_1_1awawmxfs93wb.R.inc(663);for (pos = startPos + width; (((pos >= startPos)&&(__CLR5_1_1awawmxfs93wb.R.iget(664)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(665)==0&false)); --pos)
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(666);final char c = text.charAt(pos);
            __CLR5_1_1awawmxfs93wb.R.inc(667);if ((((c == ' ' || c == '\n' || c == '\r')&&(__CLR5_1_1awawmxfs93wb.R.iget(668)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(669)==0&false)))
            {{
                __CLR5_1_1awawmxfs93wb.R.inc(670);break;
            }
        }}
        }__CLR5_1_1awawmxfs93wb.R.inc(671);return (((pos > startPos )&&(__CLR5_1_1awawmxfs93wb.R.iget(672)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(673)==0&false))? pos : startPos + width;
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Return a String of padding of length <code>len</code>.
     *
     * @param len The length of the String of padding to create.
     *
     * @return The String of padding
     */
    protected String createPadding(int len)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(674);
        __CLR5_1_1awawmxfs93wb.R.inc(675);final char[] padding = new char[len];
        __CLR5_1_1awawmxfs93wb.R.inc(676);Arrays.fill(padding, ' ');
        __CLR5_1_1awawmxfs93wb.R.inc(677);return new String(padding);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    /**
     * Remove the trailing whitespace from the specified String.
     *
     * @param s The String to remove the trailing padding from.
     *
     * @return The String of without the trailing padding
     */
    protected String rtrim(String s)
    {try{__CLR5_1_1awawmxfs93wb.R.inc(678);
        __CLR5_1_1awawmxfs93wb.R.inc(679);if ((((s == null)&&(__CLR5_1_1awawmxfs93wb.R.iget(680)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(681)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(682);return null;
        }
        }__CLR5_1_1awawmxfs93wb.R.inc(683);int end = s.length();
        __CLR5_1_1awawmxfs93wb.R.inc(684);while ((((end > 0 && Character.isWhitespace(s.charAt(end - 1)))&&(__CLR5_1_1awawmxfs93wb.R.iget(685)!=0|true))||(__CLR5_1_1awawmxfs93wb.R.iget(686)==0&false)))
        {{
            __CLR5_1_1awawmxfs93wb.R.inc(687);--end;
        }
        }__CLR5_1_1awawmxfs93wb.R.inc(688);return s.substring(0, end);
    }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}

    // ------------------------------------------------------ Package protected
    // ---------------------------------------------------------------- Private
    // ---------------------------------------------------------- Inner classes
    /**
     * This class implements the <code>Comparator</code> interface
     * for comparing Options.
     */
    private static class OptionComparator implements Comparator<Option>, Serializable
    {
        /** The serial version UID. */
        private static final long serialVersionUID = 5305467873966684014L;

        /**
         * Compares its two arguments for order. Returns a negative
         * integer, zero, or a positive integer as the first argument
         * is less than, equal to, or greater than the second.
         *
         * @param opt1 The first Option to be compared.
         * @param opt2 The second Option to be compared.
         * @return a negative integer, zero, or a positive integer as
         *         the first argument is less than, equal to, or greater than the
         *         second.
         */
        public int compare(Option opt1, Option opt2)
        {try{__CLR5_1_1awawmxfs93wb.R.inc(689);
            __CLR5_1_1awawmxfs93wb.R.inc(690);return opt1.getKey().compareToIgnoreCase(opt2.getKey());
        }finally{__CLR5_1_1awawmxfs93wb.R.flushNeeded();}}
    }

}
