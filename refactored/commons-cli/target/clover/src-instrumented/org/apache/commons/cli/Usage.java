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
final class Usage {public static class __CLR5_1_113x13xmxfoy2jr{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,1511,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Usage() {try{__CLR5_1_113x13xmxfoy2jr.R.inc(1437);
    }finally{__CLR5_1_113x13xmxfoy2jr.R.flushNeeded();}}

    static String items(final Options options, final Comparator<Option> order, final String argName,
            final String longSeparator) {try{__CLR5_1_113x13xmxfoy2jr.R.inc(1438);
        __CLR5_1_113x13xmxfoy2jr.R.inc(1439);final StringBuilder b = new StringBuilder();
        __CLR5_1_113x13xmxfoy2jr.R.inc(1440);final List<OptionGroup> done = new ArrayList<OptionGroup>();
        __CLR5_1_113x13xmxfoy2jr.R.inc(1441);final List<Option> list = sorted(options.getOptions(), order);
        __CLR5_1_113x13xmxfoy2jr.R.inc(1442);for (int i = 0; (((i < list.size())&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1443)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1444)==0&false)); i++) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1445);final Option option = list.get(i);
            __CLR5_1_113x13xmxfoy2jr.R.inc(1446);final OptionGroup group = options.getOptionGroup(option);
            __CLR5_1_113x13xmxfoy2jr.R.inc(1447);if ((((group == null)&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1448)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1449)==0&false))) {{
                __CLR5_1_113x13xmxfoy2jr.R.inc(1450);item(b, option, option.isRequired(), argName, longSeparator);
            } }else {__CLR5_1_113x13xmxfoy2jr.R.inc(1451);if ((((!done.contains(group))&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1452)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1453)==0&false))) {{
                __CLR5_1_113x13xmxfoy2jr.R.inc(1454);done.add(group);
                __CLR5_1_113x13xmxfoy2jr.R.inc(1455);b.append(group(group, order, argName, longSeparator));
            }
            }}__CLR5_1_113x13xmxfoy2jr.R.inc(1456);if ((((i + 1 < list.size())&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1457)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1458)==0&false))) {{
                __CLR5_1_113x13xmxfoy2jr.R.inc(1459);b.append(' ');
            }
        }}
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1460);return b.toString();
    }finally{__CLR5_1_113x13xmxfoy2jr.R.flushNeeded();}}

    /** A group's clause: its options in the comparator's order joined by " | ", in brackets
     *  unless the group is required. */
    static String group(final OptionGroup group, final Comparator<Option> order, final String argName,
            final String longSeparator) {try{__CLR5_1_113x13xmxfoy2jr.R.inc(1461);
        __CLR5_1_113x13xmxfoy2jr.R.inc(1462);final StringBuilder b = new StringBuilder();
        __CLR5_1_113x13xmxfoy2jr.R.inc(1463);if ((((!group.isRequired())&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1464)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1465)==0&false))) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1466);b.append('[');
        }
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1467);final List<Option> members = sorted(group.getOptions(), order);
        __CLR5_1_113x13xmxfoy2jr.R.inc(1468);for (int j = 0; (((j < members.size())&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1469)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1470)==0&false)); j++) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1471);if ((((j > 0)&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1472)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1473)==0&false))) {{
                __CLR5_1_113x13xmxfoy2jr.R.inc(1474);b.append(" | ");
            }
            }__CLR5_1_113x13xmxfoy2jr.R.inc(1475);item(b, members.get(j), true, argName, longSeparator);
        }
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1476);if ((((!group.isRequired())&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1477)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1478)==0&false))) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1479);b.append(']');
        }
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1480);return b.toString();
    }finally{__CLR5_1_113x13xmxfoy2jr.R.flushNeeded();}}

    private static List<Option> sorted(final java.util.Collection<Option> options, final Comparator<Option> order) {try{__CLR5_1_113x13xmxfoy2jr.R.inc(1481);
        __CLR5_1_113x13xmxfoy2jr.R.inc(1482);final List<Option> list = new ArrayList<Option>(options);
        __CLR5_1_113x13xmxfoy2jr.R.inc(1483);if ((((order != null)&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1484)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1485)==0&false))) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1486);Collections.sort(list, order);
        }
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1487);return list;
    }finally{__CLR5_1_113x13xmxfoy2jr.R.flushNeeded();}}

    private static void item(final StringBuilder b, final Option o, final boolean required, final String argName,
            final String longSeparator) {try{__CLR5_1_113x13xmxfoy2jr.R.inc(1488);
        __CLR5_1_113x13xmxfoy2jr.R.inc(1489);if ((((!required)&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1490)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1491)==0&false))) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1492);b.append('[');
        }
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1493);if ((((o.getOpt() != null)&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1494)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1495)==0&false))) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1496);b.append('-').append(o.getOpt());
        } }else {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1497);b.append("--").append(o.getLongOpt());
        }
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1498);if ((((o.hasArg() && (o.getArgName() == null || o.getArgName().length() != 0))&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1499)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1500)==0&false))) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1501);b.append((((o.getOpt() == null )&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1502)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1503)==0&false))? longSeparator : " ");
            __CLR5_1_113x13xmxfoy2jr.R.inc(1504);b.append('<').append((((o.getArgName() != null )&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1505)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1506)==0&false))? o.getArgName() : argName).append('>');
        }
        }__CLR5_1_113x13xmxfoy2jr.R.inc(1507);if ((((!required)&&(__CLR5_1_113x13xmxfoy2jr.R.iget(1508)!=0|true))||(__CLR5_1_113x13xmxfoy2jr.R.iget(1509)==0&false))) {{
            __CLR5_1_113x13xmxfoy2jr.R.inc(1510);b.append(']');
        }
    }}finally{__CLR5_1_113x13xmxfoy2jr.R.flushNeeded();}}
}
