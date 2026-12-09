/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

import java.util.ArrayList;
import java.util.List;

/**
 * What a parse still owes the Options: the required options and groups not yet seen, and the
 * selection of each group.
 */
final class Required {public static class __CLR5_1_1w0w0mxfqcny2{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,1179,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Required() {try{__CLR5_1_1w0w0mxfqcny2.R.inc(1152);
    }finally{__CLR5_1_1w0w0mxfqcny2.R.flushNeeded();}}

    /** Clears every group's selection and returns a new list of what the Options require
     *  (keys and groups, in the Options' order). */
    static List<Object> start(final Options options) throws AlreadySelectedException {try{__CLR5_1_1w0w0mxfqcny2.R.inc(1153);
        __CLR5_1_1w0w0mxfqcny2.R.inc(1154);final List<Object> expected = new ArrayList<Object>(options.getRequiredOptions());
        __CLR5_1_1w0w0mxfqcny2.R.inc(1155);for (final OptionGroup group : options.getOptionGroups()) {{
            __CLR5_1_1w0w0mxfqcny2.R.inc(1156);group.setSelected(null);
        }
        }__CLR5_1_1w0w0mxfqcny2.R.inc(1157);return expected;
    }finally{__CLR5_1_1w0w0mxfqcny2.R.flushNeeded();}}

    /** Records that the option was seen: its key (when the option is required) and its group
     *  (by identity, when the group is required) are no longer expected, and the option becomes its group's selection, which throws
     *  AlreadySelectedException when another option of the group was selected. */
    static void update(final Options options, final Option option, final List<Object> expected)
            throws AlreadySelectedException {try{__CLR5_1_1w0w0mxfqcny2.R.inc(1158);
        __CLR5_1_1w0w0mxfqcny2.R.inc(1159);if ((((option.isRequired())&&(__CLR5_1_1w0w0mxfqcny2.R.iget(1160)!=0|true))||(__CLR5_1_1w0w0mxfqcny2.R.iget(1161)==0&false))) {{
            __CLR5_1_1w0w0mxfqcny2.R.inc(1162);expected.remove(option.getKey());
        }
        }__CLR5_1_1w0w0mxfqcny2.R.inc(1163);final OptionGroup group = options.getOptionGroup(option);
        __CLR5_1_1w0w0mxfqcny2.R.inc(1164);if ((((group != null)&&(__CLR5_1_1w0w0mxfqcny2.R.iget(1165)!=0|true))||(__CLR5_1_1w0w0mxfqcny2.R.iget(1166)==0&false))) {{
            __CLR5_1_1w0w0mxfqcny2.R.inc(1167);if ((((group.isRequired())&&(__CLR5_1_1w0w0mxfqcny2.R.iget(1168)!=0|true))||(__CLR5_1_1w0w0mxfqcny2.R.iget(1169)==0&false))) {{
                __CLR5_1_1w0w0mxfqcny2.R.inc(1170);expected.remove(group);
            }
            }__CLR5_1_1w0w0mxfqcny2.R.inc(1171);group.setSelected(option);
        }
    }}finally{__CLR5_1_1w0w0mxfqcny2.R.flushNeeded();}}

    /** Throws MissingOptionException with the list when something is still expected. */
    static void check(final List<Object> expected) throws MissingOptionException {try{__CLR5_1_1w0w0mxfqcny2.R.inc(1172);
        __CLR5_1_1w0w0mxfqcny2.R.inc(1173);if ((((!expected.isEmpty())&&(__CLR5_1_1w0w0mxfqcny2.R.iget(1174)!=0|true))||(__CLR5_1_1w0w0mxfqcny2.R.iget(1175)==0&false))) {{
            __CLR5_1_1w0w0mxfqcny2.R.inc(1176);throw new MissingOptionException(expected);
        }
    }}finally{__CLR5_1_1w0w0mxfqcny2.R.flushNeeded();}}

    /** The group (possibly null, for an option in no group) has a selection. */
    static boolean selected(final OptionGroup group) {try{__CLR5_1_1w0w0mxfqcny2.R.inc(1177);
        __CLR5_1_1w0w0mxfqcny2.R.inc(1178);return group != null && group.getSelected() != null;
    }finally{__CLR5_1_1w0w0mxfqcny2.R.flushNeeded();}}
}
