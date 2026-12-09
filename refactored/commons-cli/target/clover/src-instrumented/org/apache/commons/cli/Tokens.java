/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

/**
 * How the default parser reads a single token against the Options: telling an
 * option from an argument (a negative number is an argument), the longest
 * long name a token starts with, and whether a token names a Java-property option ("-Dk=v").
 * Before, these lived as private methods of DefaultParser.
 */
final class Tokens {public static class __CLR5_1_110m10mmxfoy2jc{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,1360,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private Tokens() {try{__CLR5_1_110m10mmxfoy2jc.R.inc(1318);
    }finally{__CLR5_1_110m10mmxfoy2jc.R.flushNeeded();}}

    /** An argument is a token that is no option of the Options, or a number. */
    static boolean isArgument(final Options options, final String token) {try{__CLR5_1_110m10mmxfoy2jc.R.inc(1319);
        __CLR5_1_110m10mmxfoy2jc.R.inc(1320);return !isOption(options, token) || isNumber(token);
    }finally{__CLR5_1_110m10mmxfoy2jc.R.flushNeeded();}}

    private static boolean isNumber(final String token) {try{__CLR5_1_110m10mmxfoy2jc.R.inc(1321);
        __CLR5_1_110m10mmxfoy2jc.R.inc(1322);try {
            __CLR5_1_110m10mmxfoy2jc.R.inc(1323);Double.parseDouble(token);
            __CLR5_1_110m10mmxfoy2jc.R.inc(1324);return true;
        } catch (final NumberFormatException e) {
            __CLR5_1_110m10mmxfoy2jc.R.inc(1325);return false;
        }
    }finally{__CLR5_1_110m10mmxfoy2jc.R.flushNeeded();}}

    private static boolean isOption(final Options options, final String token) {try{__CLR5_1_110m10mmxfoy2jc.R.inc(1326);
        __CLR5_1_110m10mmxfoy2jc.R.inc(1327);if ((((!token.startsWith("-") || token.length() == 1)&&(__CLR5_1_110m10mmxfoy2jc.R.iget(1328)!=0|true))||(__CLR5_1_110m10mmxfoy2jc.R.iget(1329)==0&false))) {{
            __CLR5_1_110m10mmxfoy2jc.R.inc(1330);return false;
        }
        }__CLR5_1_110m10mmxfoy2jc.R.inc(1331);final int eq = token.indexOf('=');
        // a long name or a prefix of one (before any '=')
        __CLR5_1_110m10mmxfoy2jc.R.inc(1332);if ((((!options.getMatchingOptions((((eq == -1 )&&(__CLR5_1_110m10mmxfoy2jc.R.iget(1333)!=0|true))||(__CLR5_1_110m10mmxfoy2jc.R.iget(1334)==0&false))? token : token.substring(0, eq)).isEmpty())&&(__CLR5_1_110m10mmxfoy2jc.R.iget(1335)!=0|true))||(__CLR5_1_110m10mmxfoy2jc.R.iget(1336)==0&false))) {{
            __CLR5_1_110m10mmxfoy2jc.R.inc(1337);return true;
        }
        }__CLR5_1_110m10mmxfoy2jc.R.inc(1338);if ((((!token.startsWith("--") && longPrefix(options, token) != null)&&(__CLR5_1_110m10mmxfoy2jc.R.iget(1339)!=0|true))||(__CLR5_1_110m10mmxfoy2jc.R.iget(1340)==0&false))) {{
            __CLR5_1_110m10mmxfoy2jc.R.inc(1341);return true;
        }
        // a short name, or a short name followed by its value
        }__CLR5_1_110m10mmxfoy2jc.R.inc(1342);final String name = (((eq == -1 )&&(__CLR5_1_110m10mmxfoy2jc.R.iget(1343)!=0|true))||(__CLR5_1_110m10mmxfoy2jc.R.iget(1344)==0&false))? token.substring(1) : token.substring(1, eq);
        __CLR5_1_110m10mmxfoy2jc.R.inc(1345);return options.hasShortOption(name) || !name.isEmpty() && options.hasShortOption(name.substring(0, 1));
    }finally{__CLR5_1_110m10mmxfoy2jc.R.flushNeeded();}}

    /** The longest long name, at least two characters long, that the token (without leading
     *  hyphens) starts with and that leaves at least two characters after it; null if none. */
    static String longPrefix(final Options options, final String token) {try{__CLR5_1_110m10mmxfoy2jc.R.inc(1346);
        __CLR5_1_110m10mmxfoy2jc.R.inc(1347);final String t = Util.stripLeadingHyphens(token);
        __CLR5_1_110m10mmxfoy2jc.R.inc(1348);for (int i = t.length() - 2; (((i > 1)&&(__CLR5_1_110m10mmxfoy2jc.R.iget(1349)!=0|true))||(__CLR5_1_110m10mmxfoy2jc.R.iget(1350)==0&false)); i--) {{
            __CLR5_1_110m10mmxfoy2jc.R.inc(1351);final String prefix = t.substring(0, i);
            __CLR5_1_110m10mmxfoy2jc.R.inc(1352);if ((((options.hasLongOption(prefix))&&(__CLR5_1_110m10mmxfoy2jc.R.iget(1353)!=0|true))||(__CLR5_1_110m10mmxfoy2jc.R.iget(1354)==0&false))) {{
                __CLR5_1_110m10mmxfoy2jc.R.inc(1355);return prefix;
            }
        }}
        }__CLR5_1_110m10mmxfoy2jc.R.inc(1356);return null;
    }finally{__CLR5_1_110m10mmxfoy2jc.R.flushNeeded();}}

    /** The token's first character names an option of the Options that takes two or more
     *  values (a Java property such as "Dkey=value"). The token is not empty. */
    static boolean isJavaProperty(final Options options, final String token) {try{__CLR5_1_110m10mmxfoy2jc.R.inc(1357);
        __CLR5_1_110m10mmxfoy2jc.R.inc(1358);final Option option = options.getOption(token.substring(0, 1));
        __CLR5_1_110m10mmxfoy2jc.R.inc(1359);return option != null && (option.getArgs() >= 2 || option.getArgs() == Option.UNLIMITED_VALUES);
    }finally{__CLR5_1_110m10mmxfoy2jc.R.flushNeeded();}}
}
