/* $$ This file has been instrumented by OpenClover 5.1.1#20261001185458 $$ */package org.apache.commons.cli;

import java.util.Enumeration;
import java.util.List;
import java.util.Properties;

/**
 * One run of the default parser over a token vector: a state machine with one dispatch per
 * token. Tokens says what a token is, Required keeps what the Options still require. The
 * option that takes the next values is `current`; after "--" (or the first non-option when
 * stopping there) every token is a left-over argument.
 */
final class TokenParse {public static class __CLR5_1_1vhvhmxfoy2j6{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796794319971L,8589935092L,1318,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private final Options options;
    private final boolean stopAtNonOption;
    private final List<Object> expected;
    private final CommandLine cmd = new CommandLine();
    private Option current;
    private boolean rest;

    TokenParse(final Options options, final boolean stopAtNonOption) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1133);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1134);this.options = options;
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1135);this.stopAtNonOption = stopAtNonOption;
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1136);this.expected = Required.start(options);
    }finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    CommandLine parse(final String[] arguments, final Properties properties) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1137);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1138);if ((((arguments != null)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1139)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1140)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1141);for (final String token : arguments) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1142);token(token);
            }
        }}
        }__CLR5_1_1vhvhmxfoy2j6.R.inc(1143);checkArgument();
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1144);defaults(properties);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1145);Required.check(expected);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1146);return cmd;
    }finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    private void token(final String token) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1147);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1148);if ((((rest)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1149)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1150)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1151);cmd.addArg(token);
        } }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1152);if (((("--".equals(token))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1153)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1154)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1155);rest = true;
        } }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1156);if ((((current != null && current.acceptsArg() && Tokens.isArgument(options, token))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1157)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1158)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1159);current.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(token));
        } }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1160);if ((((token.startsWith("--"))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1161)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1162)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1163);if ((((token.indexOf('=') == -1)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1164)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1165)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1166);longName(token, token);
            } }else {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1167);longNameWithValue(token);
            }
        }} }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1168);if ((((token.startsWith("-") && !"-".equals(token))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1169)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1170)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1171);shortName(token);
        } }else {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1172);unknown(token);
        }
    }}}}}}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    /** A default property names an option not given on the command line. */
    private void defaults(final Properties properties) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1173);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1174);if ((((properties == null)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1175)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1176)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1177);return;
        }
        }__CLR5_1_1vhvhmxfoy2j6.R.inc(1178);for (final Enumeration<?> e = properties.propertyNames(); (((e.hasMoreElements())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1179)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1180)==0&false));) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1181);final String name = e.nextElement().toString();
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1182);final Option option = Defaults.pick(options, cmd, properties, name);
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1183);if ((((option == null)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1184)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1185)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1186);continue;
            }
            }__CLR5_1_1vhvhmxfoy2j6.R.inc(1187);if ((((option.hasArg() && option.getValues() == null)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1188)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1189)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1190);option.addValueForProcessing(properties.getProperty(name));
            }
            }__CLR5_1_1vhvhmxfoy2j6.R.inc(1191);take(option);
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1192);current = null;
        }
    }}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    private void checkArgument() throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1193);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1194);if ((((current != null && current.requiresArg())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1195)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1196)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1197);throw new MissingArgumentException(current);
        }
    }}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    /** The option is given: a copy goes into the command line and may take the next values. */
    private void take(final Option given) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1198);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1199);checkArgument();
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1200);final Option option = (Option) given.clone();
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1201);Required.update(options, option, expected);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1202);cmd.addOption(option);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1203);current = (((option.hasArg() )&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1204)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1205)==0&false))? option : null;
    }finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    /** The option is given with this one value. */
    private void takeWith(final Option option, final String value) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1206);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1207);take(option);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1208);current.addValueForProcessing(value);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1209);current = null;
    }finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    private void unknown(final String token) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1210);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1211);if ((((token.startsWith("-") && token.length() > 1 && !stopAtNonOption)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1212)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1213)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1214);throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        }__CLR5_1_1vhvhmxfoy2j6.R.inc(1215);cmd.addArg(token);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1216);if ((((stopAtNonOption)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1217)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1218)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1219);rest = true;
        }
    }}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    /** "--name" or "-name": a long name or the prefix of exactly one. */
    private void longName(final String name, final String token) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1220);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1221);final List<String> matching = options.getMatchingOptions(name);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1222);if ((((matching.isEmpty())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1223)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1224)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1225);unknown(token);
        } }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1226);if ((((matching.size() > 1)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1227)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1228)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1229);throw new AmbiguousOptionException(name, matching);
        } }else {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1230);take(options.getOption(matching.get(0)));
        }
    }}}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    /** "--name=value" or "-name=value". */
    private void longNameWithValue(final String token) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1231);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1232);final int eq = token.indexOf('=');
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1233);final String name = token.substring(0, eq);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1234);final List<String> matching = options.getMatchingOptions(name);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1235);if ((((matching.isEmpty())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1236)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1237)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1238);unknown(token);
        } }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1239);if ((((matching.size() > 1)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1240)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1241)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1242);throw new AmbiguousOptionException(name, matching);
        } }else {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1243);final Option option = options.getOption(matching.get(0));
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1244);if ((((option.acceptsArg())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1245)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1246)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1247);takeWith(option, token.substring(eq + 1));
            } }else {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1248);unknown(token);
            }
        }}
    }}}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    /** A token with one leading hyphen: a short name, a long name, a long name followed by
     *  its value, a Java property, or several short names together. */
    private void shortName(final String token) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1249);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1250);final String t = Util.stripLeadingHyphens(token);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1251);final int eq = t.indexOf('=');
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1252);if ((((t.length() == 1)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1253)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1254)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1255);if ((((options.hasShortOption(t))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1256)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1257)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1258);take(options.getOption(t));
            } }else {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1259);unknown(token);
            }
        }} }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1260);if ((((eq == -1)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1261)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1262)==0&false))) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1263);if ((((options.hasShortOption(t))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1264)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1265)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1266);take(options.getOption(t));
            } }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1267);if ((((!options.getMatchingOptions(t).isEmpty())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1268)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1269)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1270);longName(token, token);
            } }else {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1271);final String prefix = Tokens.longPrefix(options, t);
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1272);if ((((prefix != null && options.getOption(prefix).acceptsArg())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1273)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1274)==0&false))) {{
                    __CLR5_1_1vhvhmxfoy2j6.R.inc(1275);takeWith(options.getOption(prefix), t.substring(prefix.length()));
                } }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1276);if ((((Tokens.isJavaProperty(options, t))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1277)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1278)==0&false))) {{
                    __CLR5_1_1vhvhmxfoy2j6.R.inc(1279);takeWith(options.getOption(t.substring(0, 1)), t.substring(1));
                } }else {{
                    __CLR5_1_1vhvhmxfoy2j6.R.inc(1280);together(token);
                }
            }}}
        }}} }else {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1281);final String name = t.substring(0, eq);
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1282);final String value = t.substring(eq + 1);
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1283);if ((((name.length() <= 1)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1284)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1285)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1286);final Option option = options.getOption(name);
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1287);if ((((option != null && option.acceptsArg())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1288)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1289)==0&false))) {{
                    __CLR5_1_1vhvhmxfoy2j6.R.inc(1290);takeWith(option, value);
                } }else {{
                    __CLR5_1_1vhvhmxfoy2j6.R.inc(1291);unknown(token);
                }
            }} }else {__CLR5_1_1vhvhmxfoy2j6.R.inc(1292);if ((((Tokens.isJavaProperty(options, name))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1293)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1294)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1295);take(options.getOption(name.substring(0, 1)));
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1296);current.addValueForProcessing(name.substring(1));
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1297);current.addValueForProcessing(value);
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1298);current = null;
            } }else {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1299);longNameWithValue(token);
            }
        }}}
    }}}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}

    /** "-abc": short names together; the first that takes a value takes the rest. */
    private void together(final String token) throws ParseException {try{__CLR5_1_1vhvhmxfoy2j6.R.inc(1300);
        __CLR5_1_1vhvhmxfoy2j6.R.inc(1301);for (int i = 1; (((i < token.length())&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1302)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1303)==0&false)); i++) {{
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1304);final String name = String.valueOf(token.charAt(i));
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1305);if ((((!options.hasOption(name))&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1306)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1307)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1308);unknown((((stopAtNonOption && i > 1 )&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1309)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1310)==0&false))? token.substring(i) : token);
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1311);return;
            }
            }__CLR5_1_1vhvhmxfoy2j6.R.inc(1312);take(options.getOption(name));
            __CLR5_1_1vhvhmxfoy2j6.R.inc(1313);if ((((current != null && token.length() != i + 1)&&(__CLR5_1_1vhvhmxfoy2j6.R.iget(1314)!=0|true))||(__CLR5_1_1vhvhmxfoy2j6.R.iget(1315)==0&false))) {{
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1316);current.addValueForProcessing(token.substring(i + 1));
                __CLR5_1_1vhvhmxfoy2j6.R.inc(1317);return;
            }
        }}
    }}finally{__CLR5_1_1vhvhmxfoy2j6.R.flushNeeded();}}
}
