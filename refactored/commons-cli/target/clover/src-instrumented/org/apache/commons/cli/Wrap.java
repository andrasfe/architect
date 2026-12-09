/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

/**
 * Wrapping text at a width: where a line breaks, how later lines are indented, padding and
 * trimming. Before, these were protected methods of HelpFormatter that called each other
 * through overridable methods.
 */
final class Wrap {public static class __CLR5_1_116k16kmxfoy2jz{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,1595,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Wrap() {try{__CLR5_1_116k16kmxfoy2jz.R.inc(1532);
    }finally{__CLR5_1_116k16kmxfoy2jz.R.flushNeeded();}}

    /** The text wrapped at the width: each line right-trimmed and ended by the new line; later
     *  lines start with `tab` spaces (one when tab is not below the width) and the rest of the
     *  text without its leading and trailing blanks; a word longer than a line is cut. */
    static String wrap(final String text, final int width, final int tab, final String newLine) {try{__CLR5_1_116k16kmxfoy2jz.R.inc(1533);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1534);int pos = wrapPos(text, width, 0);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1535);if ((((pos == -1)&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1536)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1537)==0&false))) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1538);return rtrim(text);
        }
        }__CLR5_1_116k16kmxfoy2jz.R.inc(1539);final StringBuilder sb = new StringBuilder();
        __CLR5_1_116k16kmxfoy2jz.R.inc(1540);sb.append(rtrim(text.substring(0, pos))).append(newLine);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1541);final int indent = (((tab >= width )&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1542)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1543)==0&false))? 1 : tab;
        __CLR5_1_116k16kmxfoy2jz.R.inc(1544);final String padding = pad(indent);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1545);String rest = text;
        __CLR5_1_116k16kmxfoy2jz.R.inc(1546);while (true) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1547);rest = padding + rest.substring(pos).trim();
            __CLR5_1_116k16kmxfoy2jz.R.inc(1548);pos = wrapPos(rest, width, 0);
            __CLR5_1_116k16kmxfoy2jz.R.inc(1549);if ((((pos == -1)&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1550)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1551)==0&false))) {{
                __CLR5_1_116k16kmxfoy2jz.R.inc(1552);return sb.append(rest).toString();
            }
            }__CLR5_1_116k16kmxfoy2jz.R.inc(1553);if ((((pos == indent - 1)&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1554)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1555)==0&false))) {{
                __CLR5_1_116k16kmxfoy2jz.R.inc(1556);pos = width;   // only the padding before the first blank: cut the word instead
            }
            }__CLR5_1_116k16kmxfoy2jz.R.inc(1557);sb.append(rtrim(rest.substring(0, pos))).append(newLine);
        }
    }}finally{__CLR5_1_116k16kmxfoy2jz.R.flushNeeded();}}

    /** Where the line starting at `start` breaks: after a new line or a tab within the width,
     *  -1 when the rest fits, else at the last blank (' ', '\n', '\r') within the width (not
     *  at `start`), else after `width` characters. */
    static int wrapPos(final String text, final int width, final int start) {try{__CLR5_1_116k16kmxfoy2jz.R.inc(1558);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1559);int pos = text.indexOf('\n', start);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1560);if ((((pos != -1 && pos <= width)&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1561)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1562)==0&false))) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1563);return pos + 1;
        }
        }__CLR5_1_116k16kmxfoy2jz.R.inc(1564);pos = text.indexOf('\t', start);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1565);if ((((pos != -1 && pos <= width)&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1566)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1567)==0&false))) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1568);return pos + 1;
        }
        }__CLR5_1_116k16kmxfoy2jz.R.inc(1569);if ((((start + width >= text.length())&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1570)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1571)==0&false))) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1572);return -1;
        }
        }__CLR5_1_116k16kmxfoy2jz.R.inc(1573);for (pos = start + width; (((pos > start)&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1574)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1575)==0&false)); --pos) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1576);final char c = text.charAt(pos);
            __CLR5_1_116k16kmxfoy2jz.R.inc(1577);if ((((c == ' ' || c == '\n' || c == '\r')&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1578)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1579)==0&false))) {{
                __CLR5_1_116k16kmxfoy2jz.R.inc(1580);return pos;
            }
        }}
        }__CLR5_1_116k16kmxfoy2jz.R.inc(1581);return start + width;
    }finally{__CLR5_1_116k16kmxfoy2jz.R.flushNeeded();}}

    /** n spaces; NegativeArraySizeException for a negative n. */
    static String pad(final int n) {try{__CLR5_1_116k16kmxfoy2jz.R.inc(1582);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1583);return new String(new char[n]).replace('\0', ' ');
    }finally{__CLR5_1_116k16kmxfoy2jz.R.flushNeeded();}}

    /** The text without trailing whitespace; null and "" unchanged. */
    static String rtrim(final String s) {try{__CLR5_1_116k16kmxfoy2jz.R.inc(1584);
        __CLR5_1_116k16kmxfoy2jz.R.inc(1585);if ((((s == null)&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1586)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1587)==0&false))) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1588);return s;
        }
        }__CLR5_1_116k16kmxfoy2jz.R.inc(1589);int end = s.length();
        __CLR5_1_116k16kmxfoy2jz.R.inc(1590);while ((((end > 0 && Character.isWhitespace(s.charAt(end - 1)))&&(__CLR5_1_116k16kmxfoy2jz.R.iget(1591)!=0|true))||(__CLR5_1_116k16kmxfoy2jz.R.iget(1592)==0&false))) {{
            __CLR5_1_116k16kmxfoy2jz.R.inc(1593);--end;
        }
        }__CLR5_1_116k16kmxfoy2jz.R.inc(1594);return s.substring(0, end);
    }finally{__CLR5_1_116k16kmxfoy2jz.R.flushNeeded();}}
}
