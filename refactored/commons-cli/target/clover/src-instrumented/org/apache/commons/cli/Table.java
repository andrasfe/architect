/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

/**
 * The left column of the options table for one option: "-o,--long <arg>", or "   --long <arg>"
 * for an option without a short name. Before, a block inside HelpFormatter.renderOptions.
 */
final class Table {public static class __CLR5_1_1vbvbmxfoju0m{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793655771L,8589935092L,1154,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Table() {try{__CLR5_1_1vbvbmxfoju0m.R.inc(1127);
    }finally{__CLR5_1_1vbvbmxfoju0m.R.flushNeeded();}}

    static String prefix(final Option o, final String optPrefix, final String longOptPrefix, final String longSeparator,
            final String argName) {try{__CLR5_1_1vbvbmxfoju0m.R.inc(1128);
        __CLR5_1_1vbvbmxfoju0m.R.inc(1129);final StringBuilder b = new StringBuilder();
        __CLR5_1_1vbvbmxfoju0m.R.inc(1130);if ((((o.getOpt() == null)&&(__CLR5_1_1vbvbmxfoju0m.R.iget(1131)!=0|true))||(__CLR5_1_1vbvbmxfoju0m.R.iget(1132)==0&false))) {{
            __CLR5_1_1vbvbmxfoju0m.R.inc(1133);b.append("   ").append(longOptPrefix).append(o.getLongOpt());
        } }else {{
            __CLR5_1_1vbvbmxfoju0m.R.inc(1134);b.append(optPrefix).append(o.getOpt());
            __CLR5_1_1vbvbmxfoju0m.R.inc(1135);if ((((o.hasLongOpt())&&(__CLR5_1_1vbvbmxfoju0m.R.iget(1136)!=0|true))||(__CLR5_1_1vbvbmxfoju0m.R.iget(1137)==0&false))) {{
                __CLR5_1_1vbvbmxfoju0m.R.inc(1138);b.append(',').append(longOptPrefix).append(o.getLongOpt());
            }
        }}
        }__CLR5_1_1vbvbmxfoju0m.R.inc(1139);if ((((o.hasArg())&&(__CLR5_1_1vbvbmxfoju0m.R.iget(1140)!=0|true))||(__CLR5_1_1vbvbmxfoju0m.R.iget(1141)==0&false))) {{
            __CLR5_1_1vbvbmxfoju0m.R.inc(1142);final String name = o.getArgName();
            __CLR5_1_1vbvbmxfoju0m.R.inc(1143);if ((((name != null && name.length() == 0)&&(__CLR5_1_1vbvbmxfoju0m.R.iget(1144)!=0|true))||(__CLR5_1_1vbvbmxfoju0m.R.iget(1145)==0&false))) {{
                __CLR5_1_1vbvbmxfoju0m.R.inc(1146);b.append(' ');
            } }else {{
                __CLR5_1_1vbvbmxfoju0m.R.inc(1147);b.append((((o.hasLongOpt() )&&(__CLR5_1_1vbvbmxfoju0m.R.iget(1148)!=0|true))||(__CLR5_1_1vbvbmxfoju0m.R.iget(1149)==0&false))? longSeparator : " ");
                __CLR5_1_1vbvbmxfoju0m.R.inc(1150);b.append('<').append((((name != null )&&(__CLR5_1_1vbvbmxfoju0m.R.iget(1151)!=0|true))||(__CLR5_1_1vbvbmxfoju0m.R.iget(1152)==0&false))? name : argName).append('>');
            }
        }}
        }__CLR5_1_1vbvbmxfoju0m.R.inc(1153);return b.toString();
    }finally{__CLR5_1_1vbvbmxfoju0m.R.flushNeeded();}}
}
