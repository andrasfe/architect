/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

/**
 * Wrapping text at a width: where a line breaks, how later lines are indented, padding and
 * trimming. Before, these were protected methods of HelpFormatter that called each other
 * through overridable methods.
 */
final class Wrap {public static class __CLR5_1_117d17dmxfoju1o{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793655771L,8589935092L,1631,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Wrap() {try{__CLR5_1_117d17dmxfoju1o.R.inc(1561);
    }finally{__CLR5_1_117d17dmxfoju1o.R.flushNeeded();}}

    /** The text wrapped at the width: each line right-trimmed and ended by the new line; later
     *  lines start with `tab` spaces (one when tab is not below the width) and the rest of the
     *  text without its leading and trailing blanks; a word longer than a line is cut. */
    static String wrap(final String text, final int width, final int tab, final String newLine) {try{__CLR5_1_117d17dmxfoju1o.R.inc(1562);
        __CLR5_1_117d17dmxfoju1o.R.inc(1563);int pos = wrapPos(text, width, 0);
        __CLR5_1_117d17dmxfoju1o.R.inc(1564);if ((((pos == -1)&&(__CLR5_1_117d17dmxfoju1o.R.iget(1565)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1566)==0&false))) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1567);return rtrim(text);
        }
        }__CLR5_1_117d17dmxfoju1o.R.inc(1568);final StringBuilder sb = new StringBuilder();
        __CLR5_1_117d17dmxfoju1o.R.inc(1569);sb.append(rtrim(text.substring(0, pos))).append(newLine);
        __CLR5_1_117d17dmxfoju1o.R.inc(1570);final int indent = (((tab >= width )&&(__CLR5_1_117d17dmxfoju1o.R.iget(1571)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1572)==0&false))? 1 : tab;
        __CLR5_1_117d17dmxfoju1o.R.inc(1573);final String padding = pad(indent);
        __CLR5_1_117d17dmxfoju1o.R.inc(1574);String rest = text;
        __CLR5_1_117d17dmxfoju1o.R.inc(1575);while (true) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1576);rest = padding + rest.substring(pos).trim();
            __CLR5_1_117d17dmxfoju1o.R.inc(1577);pos = wrapPos(rest, width, 0);
            __CLR5_1_117d17dmxfoju1o.R.inc(1578);if ((((pos == -1)&&(__CLR5_1_117d17dmxfoju1o.R.iget(1579)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1580)==0&false))) {{
                __CLR5_1_117d17dmxfoju1o.R.inc(1581);return sb.append(rest).toString();
            }
            }__CLR5_1_117d17dmxfoju1o.R.inc(1582);if ((((rest.length() > width && pos == indent - 1)&&(__CLR5_1_117d17dmxfoju1o.R.iget(1583)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1584)==0&false))) {{
                __CLR5_1_117d17dmxfoju1o.R.inc(1585);pos = width;   // only the padding before the first blank: cut the word instead
            }
            }__CLR5_1_117d17dmxfoju1o.R.inc(1586);sb.append(rtrim(rest.substring(0, pos))).append(newLine);
        }
    }}finally{__CLR5_1_117d17dmxfoju1o.R.flushNeeded();}}

    /** Where the line starting at `start` breaks: after a new line or a tab within the width,
     *  -1 when the rest fits, else at the last blank (' ', '\n', '\r') within the width, else
     *  after `width` characters (-1 if that is the end). */
    static int wrapPos(final String text, final int width, final int start) {try{__CLR5_1_117d17dmxfoju1o.R.inc(1587);
        __CLR5_1_117d17dmxfoju1o.R.inc(1588);int pos = text.indexOf('\n', start);
        __CLR5_1_117d17dmxfoju1o.R.inc(1589);if ((((pos != -1 && pos <= width)&&(__CLR5_1_117d17dmxfoju1o.R.iget(1590)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1591)==0&false))) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1592);return pos + 1;
        }
        }__CLR5_1_117d17dmxfoju1o.R.inc(1593);pos = text.indexOf('\t', start);
        __CLR5_1_117d17dmxfoju1o.R.inc(1594);if ((((pos != -1 && pos <= width)&&(__CLR5_1_117d17dmxfoju1o.R.iget(1595)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1596)==0&false))) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1597);return pos + 1;
        }
        }__CLR5_1_117d17dmxfoju1o.R.inc(1598);if ((((start + width >= text.length())&&(__CLR5_1_117d17dmxfoju1o.R.iget(1599)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1600)==0&false))) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1601);return -1;
        }
        }__CLR5_1_117d17dmxfoju1o.R.inc(1602);for (pos = start + width; (((pos >= start)&&(__CLR5_1_117d17dmxfoju1o.R.iget(1603)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1604)==0&false)); --pos) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1605);final char c = text.charAt(pos);
            __CLR5_1_117d17dmxfoju1o.R.inc(1606);if ((((c == ' ' || c == '\n' || c == '\r')&&(__CLR5_1_117d17dmxfoju1o.R.iget(1607)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1608)==0&false))) {{
                __CLR5_1_117d17dmxfoju1o.R.inc(1609);break;
            }
        }}
        }__CLR5_1_117d17dmxfoju1o.R.inc(1610);if ((((pos > start)&&(__CLR5_1_117d17dmxfoju1o.R.iget(1611)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1612)==0&false))) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1613);return pos;
        }
        }__CLR5_1_117d17dmxfoju1o.R.inc(1614);pos = start + width;
        __CLR5_1_117d17dmxfoju1o.R.inc(1615);return (((pos == text.length() )&&(__CLR5_1_117d17dmxfoju1o.R.iget(1616)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1617)==0&false))? -1 : pos;
    }finally{__CLR5_1_117d17dmxfoju1o.R.flushNeeded();}}

    /** n spaces; NegativeArraySizeException for a negative n. */
    static String pad(final int n) {try{__CLR5_1_117d17dmxfoju1o.R.inc(1618);
        __CLR5_1_117d17dmxfoju1o.R.inc(1619);return new String(new char[n]).replace('\0', ' ');
    }finally{__CLR5_1_117d17dmxfoju1o.R.flushNeeded();}}

    /** The text without trailing whitespace; null and "" unchanged. */
    static String rtrim(final String s) {try{__CLR5_1_117d17dmxfoju1o.R.inc(1620);
        __CLR5_1_117d17dmxfoju1o.R.inc(1621);if ((((s == null || s.isEmpty())&&(__CLR5_1_117d17dmxfoju1o.R.iget(1622)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1623)==0&false))) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1624);return s;
        }
        }__CLR5_1_117d17dmxfoju1o.R.inc(1625);int end = s.length();
        __CLR5_1_117d17dmxfoju1o.R.inc(1626);while ((((end > 0 && Character.isWhitespace(s.charAt(end - 1)))&&(__CLR5_1_117d17dmxfoju1o.R.iget(1627)!=0|true))||(__CLR5_1_117d17dmxfoju1o.R.iget(1628)==0&false))) {{
            __CLR5_1_117d17dmxfoju1o.R.inc(1629);--end;
        }
        }__CLR5_1_117d17dmxfoju1o.R.inc(1630);return s.substring(0, end);
    }finally{__CLR5_1_117d17dmxfoju1o.R.flushNeeded();}}
}
