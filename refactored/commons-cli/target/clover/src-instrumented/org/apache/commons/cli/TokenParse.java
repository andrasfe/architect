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
final class TokenParse {public static class __CLR5_1_1wrwrmxfqcnyd{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796796680546L,8589935092L,1364,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private final Options options;
    private final boolean stopAtNonOption;
    private final List<Object> expected;
    private final CommandLine cmd = new CommandLine();
    private Option current;
    private boolean rest;

    TokenParse(final Options options, final boolean stopAtNonOption) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1179);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1180);this.options = options;
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1181);this.stopAtNonOption = stopAtNonOption;
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1182);this.expected = Required.start(options);
    }finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    CommandLine parse(final String[] arguments, final Properties properties) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1183);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1184);if ((((arguments != null)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1185)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1186)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1187);for (final String token : arguments) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1188);token(token);
            }
        }}
        }__CLR5_1_1wrwrmxfqcnyd.R.inc(1189);checkArgument();
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1190);defaults(properties);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1191);Required.check(expected);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1192);return cmd;
    }finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    private void token(final String token) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1193);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1194);if ((((rest)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1195)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1196)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1197);cmd.addArg(token);
        } }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1198);if (((("--".equals(token))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1199)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1200)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1201);rest = true;
        } }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1202);if ((((current != null && current.acceptsArg() && Tokens.isArgument(options, token))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1203)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1204)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1205);current.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(token));
        } }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1206);if ((((token.startsWith("--"))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1207)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1208)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1209);if ((((token.indexOf('=') == -1)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1210)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1211)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1212);longName(token, token);
            } }else {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1213);longNameWithValue(token);
            }
        }} }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1214);if ((((token.startsWith("-") && !"-".equals(token))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1215)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1216)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1217);shortName(token);
        } }else {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1218);unknown(token);
        }
    }}}}}}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    /** A default property names an option not given on the command line. */
    private void defaults(final Properties properties) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1219);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1220);if ((((properties == null)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1221)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1222)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1223);return;
        }
        }__CLR5_1_1wrwrmxfqcnyd.R.inc(1224);for (final Enumeration<?> e = properties.propertyNames(); (((e.hasMoreElements())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1225)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1226)==0&false));) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1227);final String name = e.nextElement().toString();
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1228);final Option option = Defaults.pick(options, cmd, properties, name);
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1229);if ((((option == null)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1230)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1231)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1232);continue;
            }
            // the Options' own option keeps a default value across parses; the command line gets a copy
            }__CLR5_1_1wrwrmxfqcnyd.R.inc(1233);if ((((option.hasArg() && option.getValues() == null)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1234)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1235)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1236);option.addValueForProcessing(properties.getProperty(name));
            }
            }__CLR5_1_1wrwrmxfqcnyd.R.inc(1237);take(option);
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1238);current = null;
        }
    }}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    private void checkArgument() throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1239);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1240);if ((((current != null && current.requiresArg())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1241)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1242)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1243);throw new MissingArgumentException(current);
        }
    }}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    /** The option is given: a copy goes into the command line and may take the next values. */
    private void take(final Option given) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1244);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1245);checkArgument();
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1246);final Option option = (Option) given.clone();
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1247);Required.update(options, option, expected);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1248);cmd.addOption(option);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1249);current = (((option.hasArg() )&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1250)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1251)==0&false))? option : null;
    }finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    /** The option is given with this one value. */
    private void takeWith(final Option option, final String value) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1252);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1253);take(option);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1254);current.addValueForProcessing(value);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1255);current = null;
    }finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    private void unknown(final String token) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1256);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1257);if ((((token.startsWith("-") && token.length() > 1 && !stopAtNonOption)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1258)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1259)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1260);throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        }__CLR5_1_1wrwrmxfqcnyd.R.inc(1261);cmd.addArg(token);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1262);if ((((stopAtNonOption)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1263)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1264)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1265);rest = true;
        }
    }}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    /** "--name" or "-name": a long name or the prefix of exactly one. */
    private void longName(final String name, final String token) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1266);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1267);final List<String> matching = options.getMatchingOptions(name);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1268);if ((((matching.isEmpty())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1269)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1270)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1271);unknown(token);
        } }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1272);if ((((matching.size() > 1)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1273)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1274)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1275);throw new AmbiguousOptionException(name, matching);
        } }else {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1276);take(options.getOption(matching.get(0)));
        }
    }}}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    /** "--name=value" or "-name=value". */
    private void longNameWithValue(final String token) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1277);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1278);final int eq = token.indexOf('=');
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1279);final String name = token.substring(0, eq);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1280);final List<String> matching = options.getMatchingOptions(name);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1281);if ((((matching.isEmpty())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1282)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1283)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1284);unknown(token);
        } }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1285);if ((((matching.size() > 1)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1286)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1287)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1288);throw new AmbiguousOptionException(name, matching);
        } }else {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1289);final Option option = options.getOption(matching.get(0));
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1290);if ((((option.acceptsArg())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1291)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1292)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1293);takeWith(option, token.substring(eq + 1));
            } }else {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1294);unknown(token);
            }
        }}
    }}}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    /** A token with one leading hyphen: a short name, a long name, a long name followed by
     *  its value, a Java property, or several short names together. */
    private void shortName(final String token) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1295);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1296);final String t = Util.stripLeadingHyphens(token);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1297);final int eq = t.indexOf('=');
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1298);if ((((t.length() == 1)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1299)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1300)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1301);if ((((options.hasShortOption(t))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1302)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1303)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1304);take(options.getOption(t));
            } }else {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1305);unknown(token);
            }
        }} }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1306);if ((((eq == -1)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1307)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1308)==0&false))) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1309);if ((((options.hasShortOption(t))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1310)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1311)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1312);take(options.getOption(t));
            } }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1313);if ((((!options.getMatchingOptions(t).isEmpty())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1314)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1315)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1316);longName(token, token);
            } }else {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1317);final String prefix = Tokens.longPrefix(options, t);
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1318);if ((((prefix != null && options.getOption(prefix).acceptsArg())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1319)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1320)==0&false))) {{
                    __CLR5_1_1wrwrmxfqcnyd.R.inc(1321);takeWith(options.getOption(prefix), t.substring(prefix.length()));
                } }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1322);if ((((Tokens.isJavaProperty(options, t))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1323)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1324)==0&false))) {{
                    __CLR5_1_1wrwrmxfqcnyd.R.inc(1325);takeWith(options.getOption(t.substring(0, 1)), t.substring(1));
                } }else {{
                    __CLR5_1_1wrwrmxfqcnyd.R.inc(1326);together(token);
                }
            }}}
        }}} }else {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1327);final String name = t.substring(0, eq);
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1328);final String value = t.substring(eq + 1);
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1329);if ((((name.length() <= 1)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1330)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1331)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1332);final Option option = options.getOption(name);
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1333);if ((((option != null && option.acceptsArg())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1334)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1335)==0&false))) {{
                    __CLR5_1_1wrwrmxfqcnyd.R.inc(1336);takeWith(option, value);
                } }else {{
                    __CLR5_1_1wrwrmxfqcnyd.R.inc(1337);unknown(token);
                }
            }} }else {__CLR5_1_1wrwrmxfqcnyd.R.inc(1338);if ((((Tokens.isJavaProperty(options, name))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1339)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1340)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1341);take(options.getOption(name.substring(0, 1)));
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1342);current.addValueForProcessing(name.substring(1));
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1343);current.addValueForProcessing(value);
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1344);current = null;
            } }else {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1345);longNameWithValue(token);
            }
        }}}
    }}}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}

    /** "-abc": short names together; the first that takes a value takes the rest. */
    private void together(final String token) throws ParseException {try{__CLR5_1_1wrwrmxfqcnyd.R.inc(1346);
        __CLR5_1_1wrwrmxfqcnyd.R.inc(1347);for (int i = 1; (((i < token.length())&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1348)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1349)==0&false)); i++) {{
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1350);final String name = String.valueOf(token.charAt(i));
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1351);if ((((!options.hasOption(name))&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1352)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1353)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1354);unknown((((stopAtNonOption && i > 1 )&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1355)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1356)==0&false))? token.substring(i) : token);
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1357);return;
            }
            }__CLR5_1_1wrwrmxfqcnyd.R.inc(1358);take(options.getOption(name));
            __CLR5_1_1wrwrmxfqcnyd.R.inc(1359);if ((((current != null && token.length() != i + 1)&&(__CLR5_1_1wrwrmxfqcnyd.R.iget(1360)!=0|true))||(__CLR5_1_1wrwrmxfqcnyd.R.iget(1361)==0&false))) {{
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1362);current.addValueForProcessing(token.substring(i + 1));
                __CLR5_1_1wrwrmxfqcnyd.R.inc(1363);return;
            }
        }}
    }}finally{__CLR5_1_1wrwrmxfqcnyd.R.flushNeeded();}}
}
