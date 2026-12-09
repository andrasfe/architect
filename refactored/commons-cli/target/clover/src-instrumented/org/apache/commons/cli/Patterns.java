/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

/**
 * The one-character codes of PatternOptionBuilder's patterns, as one table: the type each
 * code stands for, and which characters are codes ('!' marks a required option and has no
 * type).
 */
final class Patterns {public static class __CLR5_1_1r3r3mxfoy2ih{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,983,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    /** The codes that stand for a type, in the order of {@link #TYPES}. */
    private static final String CODES = "@:%+#<>*/";

    private static final Class<?>[] TYPES = {
        Object.class, String.class, Number.class, Class.class, java.util.Date.class,
        java.io.FileInputStream.class, java.io.File.class, java.io.File[].class, java.net.URL.class,
    };

    private Patterns() {try{__CLR5_1_1r3r3mxfoy2ih.R.inc(975);
    }finally{__CLR5_1_1r3r3mxfoy2ih.R.flushNeeded();}}

    /** The type the code stands for, or null when it stands for none. */
    static Class<?> valueClass(final char code) {try{__CLR5_1_1r3r3mxfoy2ih.R.inc(976);
        __CLR5_1_1r3r3mxfoy2ih.R.inc(977);final int i = CODES.indexOf(code);
        __CLR5_1_1r3r3mxfoy2ih.R.inc(978);return (((i < 0 )&&(__CLR5_1_1r3r3mxfoy2ih.R.iget(979)!=0|true))||(__CLR5_1_1r3r3mxfoy2ih.R.iget(980)==0&false))? null : TYPES[i];
    }finally{__CLR5_1_1r3r3mxfoy2ih.R.flushNeeded();}}

    static boolean isCode(final char c) {try{__CLR5_1_1r3r3mxfoy2ih.R.inc(981);
        __CLR5_1_1r3r3mxfoy2ih.R.inc(982);return c == '!' || CODES.indexOf(c) >= 0;
    }finally{__CLR5_1_1r3r3mxfoy2ih.R.flushNeeded();}}
}
