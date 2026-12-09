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
final class TokenParse {public static class __CLR5_1_1w2w2mxfoju0x{public static org_openclover_runtime.CoverageRecorder R;public static org_openclover_runtime.CloverProfile[] profiles = { };@java.lang.SuppressWarnings("unchecked") public static <I, T extends I> I lambdaInc(final int i,final T l,final int si){java.lang.reflect.InvocationHandler h=new java.lang.reflect.InvocationHandler(){public java.lang.Object invoke(java.lang.Object p,java.lang.reflect.Method m,java.lang.Object[] a) throws Throwable{R.inc(i);R.inc(si);try{return m.invoke(l,a);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause()!=null?e.getCause():new RuntimeException("OpenClover failed to invoke instrumented lambda",e);}}};return (I)java.lang.reflect.Proxy.newProxyInstance(l.getClass().getClassLoader(),l.getClass().getInterfaces(),h);}static{org_openclover_runtime.CoverageRecorder _R=null;try{org_openclover_runtime.CloverVersionInfo.An_old_version_of_OpenClover_is_on_compilation_classpath_Required_version_is_5_1_1();if(20261001185458L!=org_openclover_runtime.CloverVersionInfo.getBuildStamp()){org_openclover_runtime.Clover.l("WARNING: The OpenClover version used in instrumentation shall match the runtime version.");org_openclover_runtime.Clover.l("WARNING: Instr=5.1.1#20261001185458,Runtime="+org_openclover_runtime.CloverVersionInfo.getReleaseNum()+"#"+org_openclover_runtime.CloverVersionInfo.getBuildStamp());}R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getNullRecorder();_R=org_openclover_runtime.Clover.getRecorder("\u002f\u0068\u006f\u006d\u0065\u002f\u0075\u0073\u0065\u0072\u002f\u0061\u0072\u0063\u0068\u0069\u0074\u0065\u0063\u0074\u002f\u0072\u0065\u0066\u0061\u0063\u0074\u006f\u0072\u0065\u0064\u002f\u0063\u006f\u006d\u006d\u006f\u006e\u0073\u002d\u0063\u006c\u0069\u002f\u0074\u0061\u0072\u0067\u0065\u0074\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002f\u0063\u006c\u006f\u0076\u0065\u0072\u002e\u0064\u0062",1796793655771L,8589935092L,1347,profiles,new java.lang.String[]{"clover.distributed.coverage",null});}catch(java.lang.SecurityException e){java.lang.System.err.println("ERROR: OpenClover could not be initialised because it has insufficient security privileges. Please consult the OpenClover documentation on the security policy file changes required. ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.NoClassDefFoundError e){java.lang.System.err.println("ERROR: OpenClover could not be initialised. Are you sure you have OpenClover in the runtime classpath? ("+e.getClass()+":"+e.getMessage()+")");}catch(java.lang.Throwable t){java.lang.System.err.println("ERROR: OpenClover could not be initialised because of an unexpected error. ("+t.getClass()+":"+t.getMessage()+")");}R=_R;}}public static final org_openclover_runtime.TestNameSniffer __CLR5_1_1_TEST_NAME_SNIFFER=org_openclover_runtime.TestNameSniffer.NULL_INSTANCE;
    private final Options options;
    private final boolean stopAtNonOption;
    private final List<Object> expected;
    private final CommandLine cmd = new CommandLine();
    private Option current;
    private boolean rest;

    TokenParse(final Options options, final boolean stopAtNonOption) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1154);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1155);this.options = options;
        __CLR5_1_1w2w2mxfoju0x.R.inc(1156);this.stopAtNonOption = stopAtNonOption;
        __CLR5_1_1w2w2mxfoju0x.R.inc(1157);this.expected = Required.start(options);
    }finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    CommandLine parse(final String[] arguments, final Properties properties) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1158);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1159);if ((((arguments != null)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1160)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1161)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1162);for (final String token : arguments) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1163);token(token);
            }
        }}
        }__CLR5_1_1w2w2mxfoju0x.R.inc(1164);checkArgument();
        __CLR5_1_1w2w2mxfoju0x.R.inc(1165);defaults(properties);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1166);Required.check(expected);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1167);return cmd;
    }finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    private void token(final String token) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1168);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1169);if ((((rest)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1170)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1171)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1172);cmd.addArg(token);
        } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1173);if (((("--".equals(token))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1174)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1175)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1176);rest = true;
        } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1177);if ((((current != null && current.acceptsArg() && Tokens.isArgument(options, token))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1178)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1179)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1180);current.addValueForProcessing(Util.stripLeadingAndTrailingQuotes(token));
        } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1181);if ((((token.startsWith("--"))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1182)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1183)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1184);if ((((token.indexOf('=') == -1)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1185)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1186)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1187);longName(token, token);
            } }else {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1188);longNameWithValue(token);
            }
        }} }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1189);if ((((token.startsWith("-") && !"-".equals(token))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1190)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1191)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1192);shortName(token);
        } }else {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1193);unknown(token);
        }
        }}}}}__CLR5_1_1w2w2mxfoju0x.R.inc(1194);if ((((current != null && !current.acceptsArg())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1195)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1196)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1197);current = null;
        }
    }}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    /** A default property names an option not given on the command line. */
    private void defaults(final Properties properties) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1198);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1199);if ((((properties == null)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1200)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1201)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1202);return;
        }
        }__CLR5_1_1w2w2mxfoju0x.R.inc(1203);for (final Enumeration<?> e = properties.propertyNames(); (((e.hasMoreElements())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1204)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1205)==0&false));) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1206);final String name = e.nextElement().toString();
            __CLR5_1_1w2w2mxfoju0x.R.inc(1207);final Option option = Defaults.pick(options, cmd, properties, name);
            __CLR5_1_1w2w2mxfoju0x.R.inc(1208);if ((((option == null)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1209)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1210)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1211);continue;
            }
            }__CLR5_1_1w2w2mxfoju0x.R.inc(1212);if ((((option.hasArg() && (option.getValues() == null || option.getValues().length == 0))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1213)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1214)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1215);option.addValueForProcessing(properties.getProperty(name));
            }
            }__CLR5_1_1w2w2mxfoju0x.R.inc(1216);take(option);
            __CLR5_1_1w2w2mxfoju0x.R.inc(1217);current = null;
        }
    }}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    private void checkArgument() throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1218);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1219);if ((((current != null && current.requiresArg())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1220)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1221)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1222);throw new MissingArgumentException(current);
        }
    }}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    /** The option is given: a copy goes into the command line and may take the next values. */
    private void take(final Option given) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1223);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1224);checkArgument();
        __CLR5_1_1w2w2mxfoju0x.R.inc(1225);final Option option = (Option) given.clone();
        __CLR5_1_1w2w2mxfoju0x.R.inc(1226);Required.update(options, option, expected);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1227);cmd.addOption(option);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1228);current = (((option.hasArg() )&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1229)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1230)==0&false))? option : null;
    }finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    /** The option is given with this one value. */
    private void takeWith(final Option option, final String value) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1231);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1232);take(option);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1233);current.addValueForProcessing(value);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1234);current = null;
    }finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    private void unknown(final String token) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1235);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1236);if ((((token.startsWith("-") && token.length() > 1 && !stopAtNonOption)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1237)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1238)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1239);throw new UnrecognizedOptionException("Unrecognized option: " + token, token);
        }
        }__CLR5_1_1w2w2mxfoju0x.R.inc(1240);cmd.addArg(token);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1241);if ((((stopAtNonOption)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1242)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1243)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1244);rest = true;
        }
    }}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    /** "--name" or "-name": a long name or the prefix of exactly one. */
    private void longName(final String name, final String token) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1245);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1246);final List<String> matching = options.getMatchingOptions(name);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1247);if ((((matching.isEmpty())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1248)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1249)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1250);unknown(token);
        } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1251);if ((((matching.size() > 1)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1252)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1253)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1254);throw new AmbiguousOptionException(name, matching);
        } }else {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1255);take(options.getOption(matching.get(0)));
        }
    }}}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    /** "--name=value" or "-name=value". */
    private void longNameWithValue(final String token) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1256);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1257);final int eq = token.indexOf('=');
        __CLR5_1_1w2w2mxfoju0x.R.inc(1258);final String name = token.substring(0, eq);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1259);final List<String> matching = options.getMatchingOptions(name);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1260);if ((((matching.isEmpty())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1261)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1262)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1263);unknown(token);
        } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1264);if ((((matching.size() > 1)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1265)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1266)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1267);throw new AmbiguousOptionException(name, matching);
        } }else {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1268);final Option option = options.getOption(matching.get(0));
            __CLR5_1_1w2w2mxfoju0x.R.inc(1269);if ((((option.acceptsArg())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1270)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1271)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1272);takeWith(option, token.substring(eq + 1));
            } }else {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1273);unknown(token);
            }
        }}
    }}}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    /** A token with one leading hyphen: a short name, a long name, a long name followed by
     *  its value, a Java property, or several short names together. */
    private void shortName(final String token) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1274);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1275);final String t = Util.stripLeadingHyphens(token);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1276);final int eq = t.indexOf('=');
        __CLR5_1_1w2w2mxfoju0x.R.inc(1277);if ((((t.length() == 1)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1278)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1279)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1280);if ((((options.hasShortOption(t))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1281)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1282)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1283);take(options.getOption(t));
            } }else {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1284);unknown(token);
            }
        }} }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1285);if ((((eq == -1)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1286)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1287)==0&false))) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1288);if ((((options.hasShortOption(t))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1289)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1290)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1291);take(options.getOption(t));
            } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1292);if ((((!options.getMatchingOptions(t).isEmpty())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1293)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1294)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1295);longName(token, token);
            } }else {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1296);final String prefix = Tokens.longPrefix(options, t);
                __CLR5_1_1w2w2mxfoju0x.R.inc(1297);if ((((prefix != null && options.getOption(prefix).acceptsArg())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1298)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1299)==0&false))) {{
                    __CLR5_1_1w2w2mxfoju0x.R.inc(1300);takeWith(options.getOption(prefix), t.substring(prefix.length()));
                } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1301);if ((((Tokens.isJavaProperty(options, t))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1302)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1303)==0&false))) {{
                    __CLR5_1_1w2w2mxfoju0x.R.inc(1304);takeWith(options.getOption(t.substring(0, 1)), t.substring(1));
                } }else {{
                    __CLR5_1_1w2w2mxfoju0x.R.inc(1305);together(token);
                }
            }}}
        }}} }else {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1306);final String name = t.substring(0, eq);
            __CLR5_1_1w2w2mxfoju0x.R.inc(1307);final String value = t.substring(eq + 1);
            __CLR5_1_1w2w2mxfoju0x.R.inc(1308);if ((((name.length() == 1)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1309)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1310)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1311);final Option option = options.getOption(name);
                __CLR5_1_1w2w2mxfoju0x.R.inc(1312);if ((((option != null && option.acceptsArg())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1313)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1314)==0&false))) {{
                    __CLR5_1_1w2w2mxfoju0x.R.inc(1315);takeWith(option, value);
                } }else {{
                    __CLR5_1_1w2w2mxfoju0x.R.inc(1316);unknown(token);
                }
            }} }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1317);if ((((name.isEmpty())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1318)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1319)==0&false))) {{
                // "-=value": the original fails here, reading the first character of an empty name
                __CLR5_1_1w2w2mxfoju0x.R.inc(1320);throw new StringIndexOutOfBoundsException("begin 0, end 1, length 0");
            } }else {__CLR5_1_1w2w2mxfoju0x.R.inc(1321);if ((((Tokens.isJavaProperty(options, name))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1322)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1323)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1324);take(options.getOption(name.substring(0, 1)));
                __CLR5_1_1w2w2mxfoju0x.R.inc(1325);current.addValueForProcessing(name.substring(1));
                __CLR5_1_1w2w2mxfoju0x.R.inc(1326);current.addValueForProcessing(value);
                __CLR5_1_1w2w2mxfoju0x.R.inc(1327);current = null;
            } }else {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1328);longNameWithValue(token);
            }
        }}}}
    }}}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}

    /** "-abc": short names together; the first that takes a value takes the rest. */
    private void together(final String token) throws ParseException {try{__CLR5_1_1w2w2mxfoju0x.R.inc(1329);
        __CLR5_1_1w2w2mxfoju0x.R.inc(1330);for (int i = 1; (((i < token.length())&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1331)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1332)==0&false)); i++) {{
            __CLR5_1_1w2w2mxfoju0x.R.inc(1333);final String name = String.valueOf(token.charAt(i));
            __CLR5_1_1w2w2mxfoju0x.R.inc(1334);if ((((!options.hasOption(name))&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1335)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1336)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1337);unknown((((stopAtNonOption && i > 1 )&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1338)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1339)==0&false))? token.substring(i) : token);
                __CLR5_1_1w2w2mxfoju0x.R.inc(1340);return;
            }
            }__CLR5_1_1w2w2mxfoju0x.R.inc(1341);take(options.getOption(name));
            __CLR5_1_1w2w2mxfoju0x.R.inc(1342);if ((((current != null && token.length() != i + 1)&&(__CLR5_1_1w2w2mxfoju0x.R.iget(1343)!=0|true))||(__CLR5_1_1w2w2mxfoju0x.R.iget(1344)==0&false))) {{
                __CLR5_1_1w2w2mxfoju0x.R.inc(1345);current.addValueForProcessing(token.substring(i + 1));
                __CLR5_1_1w2w2mxfoju0x.R.inc(1346);return;
            }
        }}
    }}finally{__CLR5_1_1w2w2mxfoju0x.R.flushNeeded();}}
}
