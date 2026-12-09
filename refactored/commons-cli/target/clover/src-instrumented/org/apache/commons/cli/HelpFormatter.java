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
import java.util.Collections;
import java.util.Comparator;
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
{public static class __CLR5_1_15l5lmxfqcnvc{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,425,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(201);
        __CLR5_1_15l5lmxfqcnvc.R.inc(202);this.defaultWidth = width;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'width'.
     *
     * @return the 'width'
     */
    public int getWidth()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(203);
        __CLR5_1_15l5lmxfqcnvc.R.inc(204);return defaultWidth;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Sets the 'leftPadding'.
     *
     * @param padding the new value of 'leftPadding'
     */
    public void setLeftPadding(int padding)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(205);
        __CLR5_1_15l5lmxfqcnvc.R.inc(206);this.defaultLeftPad = padding;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'leftPadding'.
     *
     * @return the 'leftPadding'
     */
    public int getLeftPadding()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(207);
        __CLR5_1_15l5lmxfqcnvc.R.inc(208);return defaultLeftPad;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Sets the 'descPadding'.
     *
     * @param padding the new value of 'descPadding'
     */
    public void setDescPadding(int padding)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(209);
        __CLR5_1_15l5lmxfqcnvc.R.inc(210);this.defaultDescPad = padding;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'descPadding'.
     *
     * @return the 'descPadding'
     */
    public int getDescPadding()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(211);
        __CLR5_1_15l5lmxfqcnvc.R.inc(212);return defaultDescPad;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Sets the 'syntaxPrefix'.
     *
     * @param prefix the new value of 'syntaxPrefix'
     */
    public void setSyntaxPrefix(String prefix)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(213);
        __CLR5_1_15l5lmxfqcnvc.R.inc(214);this.defaultSyntaxPrefix = prefix;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'syntaxPrefix'.
     *
     * @return the 'syntaxPrefix'
     */
    public String getSyntaxPrefix()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(215);
        __CLR5_1_15l5lmxfqcnvc.R.inc(216);return defaultSyntaxPrefix;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Sets the 'newLine'.
     *
     * @param newline the new value of 'newLine'
     */
    public void setNewLine(String newline)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(217);
        __CLR5_1_15l5lmxfqcnvc.R.inc(218);this.defaultNewLine = newline;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'newLine'.
     *
     * @return the 'newLine'
     */
    public String getNewLine()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(219);
        __CLR5_1_15l5lmxfqcnvc.R.inc(220);return defaultNewLine;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Sets the 'optPrefix'.
     *
     * @param prefix the new value of 'optPrefix'
     */
    public void setOptPrefix(String prefix)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(221);
        __CLR5_1_15l5lmxfqcnvc.R.inc(222);this.defaultOptPrefix = prefix;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'optPrefix'.
     *
     * @return the 'optPrefix'
     */
    public String getOptPrefix()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(223);
        __CLR5_1_15l5lmxfqcnvc.R.inc(224);return defaultOptPrefix;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Sets the 'longOptPrefix'.
     *
     * @param prefix the new value of 'longOptPrefix'
     */
    public void setLongOptPrefix(String prefix)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(225);
        __CLR5_1_15l5lmxfqcnvc.R.inc(226);this.defaultLongOptPrefix = prefix;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'longOptPrefix'.
     *
     * @return the 'longOptPrefix'
     */
    public String getLongOptPrefix()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(227);
        __CLR5_1_15l5lmxfqcnvc.R.inc(228);return defaultLongOptPrefix;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Set the separator displayed between a long option and its value.
     * Ensure that the separator specified is supported by the parser used,
     * typically ' ' or '='.
     * 
     * @param longOptSeparator the separator, typically ' ' or '='.
     * @since 1.3
     */
    public void setLongOptSeparator(String longOptSeparator)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(229);
        __CLR5_1_15l5lmxfqcnvc.R.inc(230);this.longOptSeparator = longOptSeparator;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the separator displayed between a long option and its value.
     * 
     * @return the separator
     * @since 1.3
     */
    public String getLongOptSeparator()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(231);
        __CLR5_1_15l5lmxfqcnvc.R.inc(232);return longOptSeparator;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Sets the 'argName'.
     *
     * @param name the new value of 'argName'
     */
    public void setArgName(String name)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(233);
        __CLR5_1_15l5lmxfqcnvc.R.inc(234);this.defaultArgName = name;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Returns the 'argName'.
     *
     * @return the 'argName'
     */
    public String getArgName()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(235);
        __CLR5_1_15l5lmxfqcnvc.R.inc(236);return defaultArgName;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Comparator used to sort the options when they output in help text.
     * Defaults to case-insensitive alphabetical sorting by option key.
     *
     * @return the {@link Comparator} currently in use to sort the options
     * @since 1.2
     */
    public Comparator<Option> getOptionComparator()
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(237);
        __CLR5_1_15l5lmxfqcnvc.R.inc(238);return optionComparator;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Set the comparator used to sort the options when they output in help text.
     * Passing in a null comparator will keep the options in the order they were declared.
     *
     * @param comparator the {@link Comparator} to use for sorting the options
     * @since 1.2
     */
    public void setOptionComparator(Comparator<Option> comparator)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(239);
        __CLR5_1_15l5lmxfqcnvc.R.inc(240);this.optionComparator = comparator;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Print the help for <code>options</code> with the specified
     * command line syntax.  This method prints help information to
     * System.out.
     *
     * @param cmdLineSyntax the syntax for this application
     * @param options the Options instance
     */
    public void printHelp(String cmdLineSyntax, Options options)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(241);
        __CLR5_1_15l5lmxfqcnvc.R.inc(242);printHelp(getWidth(), cmdLineSyntax, null, options, null, false);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(243);
        __CLR5_1_15l5lmxfqcnvc.R.inc(244);printHelp(getWidth(), cmdLineSyntax, null, options, null, autoUsage);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(245);
        __CLR5_1_15l5lmxfqcnvc.R.inc(246);printHelp(cmdLineSyntax, header, options, footer, false);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(247);
        __CLR5_1_15l5lmxfqcnvc.R.inc(248);printHelp(getWidth(), cmdLineSyntax, header, options, footer, autoUsage);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(249);
        __CLR5_1_15l5lmxfqcnvc.R.inc(250);printHelp(width, cmdLineSyntax, header, options, footer, false);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(251);
        __CLR5_1_15l5lmxfqcnvc.R.inc(252);PrintWriter pw = new PrintWriter(System.out);

        __CLR5_1_15l5lmxfqcnvc.R.inc(253);printHelp(pw, width, cmdLineSyntax, header, options, getLeftPadding(), getDescPadding(), footer, autoUsage);
        __CLR5_1_15l5lmxfqcnvc.R.inc(254);pw.flush();
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(255);
        __CLR5_1_15l5lmxfqcnvc.R.inc(256);printHelp(pw, width, cmdLineSyntax, header, options, leftPad, descPad, footer, false);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}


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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(257);
        __CLR5_1_15l5lmxfqcnvc.R.inc(258);if ((((cmdLineSyntax == null || cmdLineSyntax.length() == 0)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(259)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(260)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(261);throw new IllegalArgumentException("cmdLineSyntax not provided");
        }

        }__CLR5_1_15l5lmxfqcnvc.R.inc(262);if ((((autoUsage)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(263)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(264)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(265);printUsage(pw, width, cmdLineSyntax, options);
        }
        }else
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(266);printUsage(pw, width, cmdLineSyntax);
        }

        }__CLR5_1_15l5lmxfqcnvc.R.inc(267);if ((((header != null && header.trim().length() > 0)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(268)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(269)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(270);printWrapped(pw, width, header);
        }

        }__CLR5_1_15l5lmxfqcnvc.R.inc(271);printOptions(pw, width, options, leftPad, descPad);

        __CLR5_1_15l5lmxfqcnvc.R.inc(272);if ((((footer != null && footer.trim().length() > 0)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(273)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(274)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(275);printWrapped(pw, width, footer);
        }
    }}finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Prints the usage statement for the specified application.
     *
     * @param pw The PrintWriter to print the usage statement 
     * @param width The number of characters to display per line
     * @param app The application name
     * @param options The command line Options
     */
    public void printUsage(PrintWriter pw, int width, String app, Options options)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(276);
        __CLR5_1_15l5lmxfqcnvc.R.inc(277);final String line = new StringBuilder(getSyntaxPrefix()).append(app).append(' ')
                .append(Usage.items(options, getOptionComparator(), getArgName(), getLongOptSeparator())).toString();
        __CLR5_1_15l5lmxfqcnvc.R.inc(278);printWrapped(pw, width, line.indexOf(' ') + 1, line);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Print the cmdLineSyntax to the specified writer, using the
     * specified width.
     *
     * @param pw The printWriter to write the help to
     * @param width The number of characters per line for the usage statement.
     * @param cmdLineSyntax The usage statement.
     */
    public void printUsage(PrintWriter pw, int width, String cmdLineSyntax)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(279);
        __CLR5_1_15l5lmxfqcnvc.R.inc(280);int argPos = cmdLineSyntax.indexOf(' ') + 1;

        __CLR5_1_15l5lmxfqcnvc.R.inc(281);printWrapped(pw, width, getSyntaxPrefix().length() + argPos, getSyntaxPrefix() + cmdLineSyntax);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(282);
        __CLR5_1_15l5lmxfqcnvc.R.inc(283);StringBuffer sb = new StringBuffer();

        __CLR5_1_15l5lmxfqcnvc.R.inc(284);renderOptions(sb, width, options, leftPad, descPad);
        __CLR5_1_15l5lmxfqcnvc.R.inc(285);pw.println(sb.toString());
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Print the specified text to the specified PrintWriter.
     *
     * @param pw The printWriter to write the help to
     * @param width The number of characters to display per line
     * @param text The text to be written to the PrintWriter
     */
    public void printWrapped(PrintWriter pw, int width, String text)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(286);
        __CLR5_1_15l5lmxfqcnvc.R.inc(287);printWrapped(pw, width, 0, text);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Print the specified text to the specified PrintWriter.
     *
     * @param pw The printWriter to write the help to
     * @param width The number of characters to display per line
     * @param nextLineTabStop The position on the next line for the first tab.
     * @param text The text to be written to the PrintWriter
     */
    public void printWrapped(PrintWriter pw, int width, int nextLineTabStop, String text)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(288);
        __CLR5_1_15l5lmxfqcnvc.R.inc(289);StringBuffer sb = new StringBuffer(text.length());

        __CLR5_1_15l5lmxfqcnvc.R.inc(290);renderWrappedTextBlock(sb, width, nextLineTabStop, text);
        __CLR5_1_15l5lmxfqcnvc.R.inc(291);pw.println(sb.toString());
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(292);
        __CLR5_1_15l5lmxfqcnvc.R.inc(293);final String lpad = createPadding(leftPad);
        __CLR5_1_15l5lmxfqcnvc.R.inc(294);final String dpad = createPadding(descPad);
        __CLR5_1_15l5lmxfqcnvc.R.inc(295);final List<Option> optList = options.helpOptions();
        __CLR5_1_15l5lmxfqcnvc.R.inc(296);if ((((getOptionComparator() != null)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(297)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(298)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(299);Collections.sort(optList, getOptionComparator());
        }
        // the left column of every option, then the widest of them
        }__CLR5_1_15l5lmxfqcnvc.R.inc(300);final List<String> left = new ArrayList<String>();
        __CLR5_1_15l5lmxfqcnvc.R.inc(301);int max = 0;
        __CLR5_1_15l5lmxfqcnvc.R.inc(302);for (final Option option : optList)
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(303);final String column = lpad + optionColumn(option);
            __CLR5_1_15l5lmxfqcnvc.R.inc(304);left.add(column);
            __CLR5_1_15l5lmxfqcnvc.R.inc(305);max = Math.max(max, column.length());
        }
        // each row: the column padded to the widest, the description wrapped under the description column
        }__CLR5_1_15l5lmxfqcnvc.R.inc(306);for (int i = 0; (((i < optList.size())&&(__CLR5_1_15l5lmxfqcnvc.R.iget(307)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(308)==0&false)); i++)
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(309);final StringBuilder row = new StringBuilder(left.get(i));
            __CLR5_1_15l5lmxfqcnvc.R.inc(310);row.append(createPadding(max - row.length())).append(dpad);
            __CLR5_1_15l5lmxfqcnvc.R.inc(311);if ((((optList.get(i).getDescription() != null)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(312)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(313)==0&false)))
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(314);row.append(optList.get(i).getDescription());
            }
            }__CLR5_1_15l5lmxfqcnvc.R.inc(315);renderWrappedText(sb, width, max + descPad, row.toString());
            __CLR5_1_15l5lmxfqcnvc.R.inc(316);if ((((i + 1 < optList.size())&&(__CLR5_1_15l5lmxfqcnvc.R.iget(317)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(318)==0&false)))
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(319);sb.append(getNewLine());
            }
        }}
        }__CLR5_1_15l5lmxfqcnvc.R.inc(320);return sb;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * The left column of the options table for one option: "-o,--long &lt;arg&gt;", or
     * "   --long &lt;arg&gt;" for an option without a short name.
     */
    private String optionColumn(Option option)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(321);
        __CLR5_1_15l5lmxfqcnvc.R.inc(322);final StringBuilder b = new StringBuilder();
        __CLR5_1_15l5lmxfqcnvc.R.inc(323);if ((((option.getOpt() == null)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(324)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(325)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(326);b.append("   ").append(getLongOptPrefix()).append(option.getLongOpt());
        }
        }else
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(327);b.append(getOptPrefix()).append(option.getOpt());
            __CLR5_1_15l5lmxfqcnvc.R.inc(328);if ((((option.hasLongOpt())&&(__CLR5_1_15l5lmxfqcnvc.R.iget(329)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(330)==0&false)))
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(331);b.append(',').append(getLongOptPrefix()).append(option.getLongOpt());
            }
        }}
        }__CLR5_1_15l5lmxfqcnvc.R.inc(332);if ((((option.hasArg())&&(__CLR5_1_15l5lmxfqcnvc.R.iget(333)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(334)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(335);final String name = option.getArgName();
            __CLR5_1_15l5lmxfqcnvc.R.inc(336);if ((((name != null && name.length() == 0)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(337)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(338)==0&false)))
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(339);b.append(' ');
            }
            }else
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(340);b.append((((option.hasLongOpt() )&&(__CLR5_1_15l5lmxfqcnvc.R.iget(341)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(342)==0&false))? getLongOptSeparator() : " ");
                __CLR5_1_15l5lmxfqcnvc.R.inc(343);b.append('<').append((((name != null )&&(__CLR5_1_15l5lmxfqcnvc.R.iget(344)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(345)==0&false))? name : getArgName()).append('>');
            }
        }}
        }__CLR5_1_15l5lmxfqcnvc.R.inc(346);return b.toString();
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(347);
        __CLR5_1_15l5lmxfqcnvc.R.inc(348);int pos = findWrapPos(text, width, 0);
        __CLR5_1_15l5lmxfqcnvc.R.inc(349);if ((((pos == -1)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(350)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(351)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(352);return sb.append(rtrim(text));
        }
        }__CLR5_1_15l5lmxfqcnvc.R.inc(353);sb.append(rtrim(text.substring(0, pos))).append(getNewLine());

        // a tab stop not below the width would never leave room for text
        __CLR5_1_15l5lmxfqcnvc.R.inc(354);final int indent = (((nextLineTabStop >= width )&&(__CLR5_1_15l5lmxfqcnvc.R.iget(355)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(356)==0&false))? 1 : nextLineTabStop;
        __CLR5_1_15l5lmxfqcnvc.R.inc(357);final String padding = createPadding(indent);
        __CLR5_1_15l5lmxfqcnvc.R.inc(358);String rest = text;
        __CLR5_1_15l5lmxfqcnvc.R.inc(359);while (true)
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(360);rest = padding + rest.substring(pos).trim();
            __CLR5_1_15l5lmxfqcnvc.R.inc(361);pos = findWrapPos(rest, width, 0);
            __CLR5_1_15l5lmxfqcnvc.R.inc(362);if ((((pos == -1)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(363)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(364)==0&false)))
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(365);return sb.append(rest);
            }
            }__CLR5_1_15l5lmxfqcnvc.R.inc(366);if ((((rest.length() > width && pos == indent - 1)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(367)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(368)==0&false)))
            {{
                // only the padding comes before the first blank: cut the word instead
                __CLR5_1_15l5lmxfqcnvc.R.inc(369);pos = width;
            }
            }__CLR5_1_15l5lmxfqcnvc.R.inc(370);sb.append(rtrim(rest.substring(0, pos))).append(getNewLine());
        }
    }}finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(371);
        // the lines as BufferedReader.readLine reads them: a final line terminator ends no extra line
        __CLR5_1_15l5lmxfqcnvc.R.inc(372);final String[] lines = text.split("\r\n|\r|\n", -1);
        __CLR5_1_15l5lmxfqcnvc.R.inc(373);final int n = (((lines[lines.length - 1].isEmpty() )&&(__CLR5_1_15l5lmxfqcnvc.R.iget(374)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(375)==0&false))? lines.length - 1 : lines.length;
        __CLR5_1_15l5lmxfqcnvc.R.inc(376);for (int i = 0; (((i < n)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(377)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(378)==0&false)); i++)
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(379);if ((((i > 0)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(380)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(381)==0&false)))
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(382);sb.append(getNewLine());
            }
            }__CLR5_1_15l5lmxfqcnvc.R.inc(383);renderWrappedText(sb, width, nextLineTabStop, lines[i]);
        }
    }}finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(384);
        // a new line or a tab within the width ends the line after it
        __CLR5_1_15l5lmxfqcnvc.R.inc(385);int pos = text.indexOf('\n', startPos);
        __CLR5_1_15l5lmxfqcnvc.R.inc(386);if ((((pos != -1 && pos <= width)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(387)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(388)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(389);return pos + 1;
        }
        }__CLR5_1_15l5lmxfqcnvc.R.inc(390);pos = text.indexOf('\t', startPos);
        __CLR5_1_15l5lmxfqcnvc.R.inc(391);if ((((pos != -1 && pos <= width)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(392)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(393)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(394);return pos + 1;
        }
        }__CLR5_1_15l5lmxfqcnvc.R.inc(395);if ((((startPos + width >= text.length())&&(__CLR5_1_15l5lmxfqcnvc.R.iget(396)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(397)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(398);return -1;
        }
        // the last blank within the width, else a cut after width characters
        }__CLR5_1_15l5lmxfqcnvc.R.inc(399);for (pos = startPos + width; (((pos > startPos)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(400)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(401)==0&false)); --pos)
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(402);final char c = text.charAt(pos);
            __CLR5_1_15l5lmxfqcnvc.R.inc(403);if ((((c == ' ' || c == '\n' || c == '\r')&&(__CLR5_1_15l5lmxfqcnvc.R.iget(404)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(405)==0&false)))
            {{
                __CLR5_1_15l5lmxfqcnvc.R.inc(406);return pos;
            }
        }}
        }__CLR5_1_15l5lmxfqcnvc.R.inc(407);return startPos + width;
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Return a String of padding of length <code>len</code>.
     *
     * @param len The length of the String of padding to create.
     *
     * @return The String of padding
     */
    protected String createPadding(int len)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(408);
        __CLR5_1_15l5lmxfqcnvc.R.inc(409);final char[] padding = new char[len];
        __CLR5_1_15l5lmxfqcnvc.R.inc(410);Arrays.fill(padding, ' ');
        __CLR5_1_15l5lmxfqcnvc.R.inc(411);return new String(padding);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

    /**
     * Remove the trailing whitespace from the specified String.
     *
     * @param s The String to remove the trailing padding from.
     *
     * @return The String of without the trailing padding
     */
    protected String rtrim(String s)
    {try{__CLR5_1_15l5lmxfqcnvc.R.inc(412);
        __CLR5_1_15l5lmxfqcnvc.R.inc(413);if ((((s == null)&&(__CLR5_1_15l5lmxfqcnvc.R.iget(414)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(415)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(416);return null;
        }
        }__CLR5_1_15l5lmxfqcnvc.R.inc(417);int end = s.length();
        __CLR5_1_15l5lmxfqcnvc.R.inc(418);while ((((end > 0 && Character.isWhitespace(s.charAt(end - 1)))&&(__CLR5_1_15l5lmxfqcnvc.R.iget(419)!=0|true))||(__CLR5_1_15l5lmxfqcnvc.R.iget(420)==0&false)))
        {{
            __CLR5_1_15l5lmxfqcnvc.R.inc(421);--end;
        }
        }__CLR5_1_15l5lmxfqcnvc.R.inc(422);return s.substring(0, end);
    }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}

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
        {try{__CLR5_1_15l5lmxfqcnvc.R.inc(423);
            __CLR5_1_15l5lmxfqcnvc.R.inc(424);return opt1.getKey().compareToIgnoreCase(opt2.getKey());
        }finally{__CLR5_1_15l5lmxfqcnvc.R.flushNeeded();}}
    }

}
