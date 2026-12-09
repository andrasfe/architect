/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The items of a usage line: every option of the Options in the comparator's order, an
 * option of a group as the whole group the first time one of its options comes up. Before,
 * this was spread over three methods of HelpFormatter.
 */
final class Usage {public static class __CLR5_1_114q14qmxfoju1h{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793655771L,8589935092L,1540,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Usage() {try{__CLR5_1_114q14qmxfoju1h.R.inc(1466);
    }finally{__CLR5_1_114q14qmxfoju1h.R.flushNeeded();}}

    static String items(final Options options, final Comparator<Option> order, final String argName,
            final String longSeparator) {try{__CLR5_1_114q14qmxfoju1h.R.inc(1467);
        __CLR5_1_114q14qmxfoju1h.R.inc(1468);final StringBuilder b = new StringBuilder();
        __CLR5_1_114q14qmxfoju1h.R.inc(1469);final List<OptionGroup> done = new ArrayList<OptionGroup>();
        __CLR5_1_114q14qmxfoju1h.R.inc(1470);final List<Option> list = sorted(options.getOptions(), order);
        __CLR5_1_114q14qmxfoju1h.R.inc(1471);for (int i = 0; (((i < list.size())&&(__CLR5_1_114q14qmxfoju1h.R.iget(1472)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1473)==0&false)); i++) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1474);final Option option = list.get(i);
            __CLR5_1_114q14qmxfoju1h.R.inc(1475);final OptionGroup group = options.getOptionGroup(option);
            __CLR5_1_114q14qmxfoju1h.R.inc(1476);if ((((group == null)&&(__CLR5_1_114q14qmxfoju1h.R.iget(1477)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1478)==0&false))) {{
                __CLR5_1_114q14qmxfoju1h.R.inc(1479);item(b, option, option.isRequired(), argName, longSeparator);
            } }else {__CLR5_1_114q14qmxfoju1h.R.inc(1480);if ((((!done.contains(group))&&(__CLR5_1_114q14qmxfoju1h.R.iget(1481)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1482)==0&false))) {{
                __CLR5_1_114q14qmxfoju1h.R.inc(1483);done.add(group);
                __CLR5_1_114q14qmxfoju1h.R.inc(1484);b.append(group(group, order, argName, longSeparator));
            }
            }}__CLR5_1_114q14qmxfoju1h.R.inc(1485);if ((((i + 1 < list.size())&&(__CLR5_1_114q14qmxfoju1h.R.iget(1486)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1487)==0&false))) {{
                __CLR5_1_114q14qmxfoju1h.R.inc(1488);b.append(' ');
            }
        }}
        }__CLR5_1_114q14qmxfoju1h.R.inc(1489);return b.toString();
    }finally{__CLR5_1_114q14qmxfoju1h.R.flushNeeded();}}

    /** A group's clause: its options in the comparator's order joined by " | ", in brackets
     *  unless the group is required. */
    static String group(final OptionGroup group, final Comparator<Option> order, final String argName,
            final String longSeparator) {try{__CLR5_1_114q14qmxfoju1h.R.inc(1490);
        __CLR5_1_114q14qmxfoju1h.R.inc(1491);final StringBuilder b = new StringBuilder();
        __CLR5_1_114q14qmxfoju1h.R.inc(1492);if ((((!group.isRequired())&&(__CLR5_1_114q14qmxfoju1h.R.iget(1493)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1494)==0&false))) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1495);b.append('[');
        }
        }__CLR5_1_114q14qmxfoju1h.R.inc(1496);final List<Option> members = sorted(group.getOptions(), order);
        __CLR5_1_114q14qmxfoju1h.R.inc(1497);for (int j = 0; (((j < members.size())&&(__CLR5_1_114q14qmxfoju1h.R.iget(1498)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1499)==0&false)); j++) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1500);if ((((j > 0)&&(__CLR5_1_114q14qmxfoju1h.R.iget(1501)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1502)==0&false))) {{
                __CLR5_1_114q14qmxfoju1h.R.inc(1503);b.append(" | ");
            }
            }__CLR5_1_114q14qmxfoju1h.R.inc(1504);item(b, members.get(j), true, argName, longSeparator);
        }
        }__CLR5_1_114q14qmxfoju1h.R.inc(1505);if ((((!group.isRequired())&&(__CLR5_1_114q14qmxfoju1h.R.iget(1506)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1507)==0&false))) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1508);b.append(']');
        }
        }__CLR5_1_114q14qmxfoju1h.R.inc(1509);return b.toString();
    }finally{__CLR5_1_114q14qmxfoju1h.R.flushNeeded();}}

    private static List<Option> sorted(final java.util.Collection<Option> options, final Comparator<Option> order) {try{__CLR5_1_114q14qmxfoju1h.R.inc(1510);
        __CLR5_1_114q14qmxfoju1h.R.inc(1511);final List<Option> list = new ArrayList<Option>(options);
        __CLR5_1_114q14qmxfoju1h.R.inc(1512);if ((((order != null)&&(__CLR5_1_114q14qmxfoju1h.R.iget(1513)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1514)==0&false))) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1515);Collections.sort(list, order);
        }
        }__CLR5_1_114q14qmxfoju1h.R.inc(1516);return list;
    }finally{__CLR5_1_114q14qmxfoju1h.R.flushNeeded();}}

    private static void item(final StringBuilder b, final Option o, final boolean required, final String argName,
            final String longSeparator) {try{__CLR5_1_114q14qmxfoju1h.R.inc(1517);
        __CLR5_1_114q14qmxfoju1h.R.inc(1518);if ((((!required)&&(__CLR5_1_114q14qmxfoju1h.R.iget(1519)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1520)==0&false))) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1521);b.append('[');
        }
        }__CLR5_1_114q14qmxfoju1h.R.inc(1522);if ((((o.getOpt() != null)&&(__CLR5_1_114q14qmxfoju1h.R.iget(1523)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1524)==0&false))) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1525);b.append('-').append(o.getOpt());
        } }else {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1526);b.append("--").append(o.getLongOpt());
        }
        }__CLR5_1_114q14qmxfoju1h.R.inc(1527);if ((((o.hasArg() && (o.getArgName() == null || o.getArgName().length() != 0))&&(__CLR5_1_114q14qmxfoju1h.R.iget(1528)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1529)==0&false))) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1530);b.append((((o.getOpt() == null )&&(__CLR5_1_114q14qmxfoju1h.R.iget(1531)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1532)==0&false))? longSeparator : " ");
            __CLR5_1_114q14qmxfoju1h.R.inc(1533);b.append('<').append((((o.getArgName() != null )&&(__CLR5_1_114q14qmxfoju1h.R.iget(1534)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1535)==0&false))? o.getArgName() : argName).append('>');
        }
        }__CLR5_1_114q14qmxfoju1h.R.inc(1536);if ((((!required)&&(__CLR5_1_114q14qmxfoju1h.R.iget(1537)!=0|true))||(__CLR5_1_114q14qmxfoju1h.R.iget(1538)==0&false))) {{
            __CLR5_1_114q14qmxfoju1h.R.inc(1539);b.append(']');
        }
    }}finally{__CLR5_1_114q14qmxfoju1h.R.flushNeeded();}}
}
