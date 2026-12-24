package examples.cli.w1;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import architect.harness.Oracle;
import examples.cli.w1.Recipes.Spec;
import org.apache.commons.cli.AlreadySelectedException;
import org.apache.commons.cli.AmbiguousOptionException;
import org.apache.commons.cli.BasicParser;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.GnuParser;
import org.apache.commons.cli.MissingArgumentException;
import org.apache.commons.cli.MissingOptionException;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.PosixParser;
import org.apache.commons.cli.TypeHandler;
import org.apache.commons.cli.UnrecognizedOptionException;

/**
 * Executable mirror of the root statements R10-R16 of wave W1 (statements/*.lean): the four
 * parsers, CommandLine and TypeHandler. Arguments are built from recipes through the public
 * API (Recipes.java); results are read through their getters (Show.java).
 *
 * Pinned, beyond what the checks below state, by the comparison with the original wherever
 * this oracle answers ok: the exact command line (options in order with their values, left-over
 * arguments in order) or the exact ParseException subclass of every parse, flatten's tokens,
 * every query of a command line, every conversion.
 *
 * Checked here (R10, R11): a parse returns a CommandLine or throws a ParseException
 * (UnrecognizedOptionException only when a token or a default property names no option,
 * AmbiguousOptionException only when a partial long name matches several, MissingOptionException
 * only when the Options require something, MissingArgumentException only for an option that
 * takes values, AlreadySelectedException only when the Options have groups); every option in
 * the command line is an option of the Options, by both names, with no more values than it
 * takes; every left-over argument is a piece of a token; with "--" every later token is a
 * left-over argument. R12: BasicParser.flatten returns its argument array itself, the others a
 * new array whose tokens are pieces of the arguments or "-"/"--" and a long name of the Options
 * (PosixParser completes a partial long name). R13, R14: the queries of a command line
 * (names with up to two leading hyphens; the value getters take names without hyphens) and
 * CommandLine.Builder. R15, R16: TypeHandler's conversions as their Javadoc states.
 *
 * Left open (FREE): what the Options and their options and groups read after a parse (the
 * legacy parsers clear and set values on the Options' own options, and both kinds set the
 * groups' selection, and add a default property's value to the Options' own option); a value
 * getter of CommandLine called with a hyphenated name; getOptionObject's message on standard
 * error; createValue with a type outside PatternOptionBuilder's; exception messages.
 */
public final class ParseOracle implements Oracle {
    static final String P = "org.apache.commons.cli.";
    private final java.util.Map<Object, Object> specOf = new java.util.IdentityHashMap<>();
    private Object[] before;

    @Override
    public Object object(String name) {
        String body = name.substring(2);
        Object o, spec = null;
        switch (name.substring(0, 2)) {
            case "p:": { List<Object> it = Recipes.optionsSpec(body); o = Recipes.options(it); spec = it; break; }
            case "o:": { Spec s = Recipes.spec(body); o = Recipes.option(s); spec = s; break; }
            case "l:": o = Recipes.commandLine(body); spec = body; break;
            case "r:": o = Recipes.properties(body); break;
            case "c:": return Recipes.type(body);
            case "d:": return new DefaultParser();
            case "B:": return new BasicParser();
            case "G:": return new GnuParser();
            case "X:": return new PosixParser();
            case "b:": return new CommandLine.Builder();
            default: return null;
        }
        if (spec != null) specOf.put(o, spec);
        return o;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new Object[a.length];
        for (int i = 0; i < a.length; i++) {
            if (a[i] instanceof String[]) for (String s : (String[]) a[i]) if (s == null) return false;
            before[i] = a[i] instanceof String[] ? new ArrayList<>(Arrays.asList((String[]) a[i])) : Show.of(a[i]);
        }
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object r, Throwable t) {
        try {
            String e = entry.substring(P.length());
            String owner = e.substring(0, e.indexOf('.')), m = e.substring(e.indexOf('.') + 1, e.indexOf('('));
            switch (owner) {
                case "DefaultParser":
                case "Parser": return parse(e, a, r, t);
                case "BasicParser":
                case "GnuParser":
                case "PosixParser": return flatten(owner, a, r, t);
                case "CommandLine": return query(e, m, a, r, t);
                case "CommandLine$Builder": return builder(m, a, r, t);
                case "TypeHandler": return convert(m, a, r, t);
                default: return "no root for " + entry;
            }
        } finally {
            specOf.clear();
        }
    }

    // ------------------------------------------------------------------ R10, R11: parse

    /** Every long name of the Options. */
    static List<String> longs(Options os) {
        List<String> l = new ArrayList<>();
        for (Option o : os.getOptions()) if (o.getLongOpt() != null) l.add(o.getLongOpt());
        return l;
    }

    static boolean pieceOf(String s, List<String> tokens) {
        for (String t : tokens) if (t.contains(s) || t.replace("\"", "").contains(s)) return true;
        return false;
    }

    private String parse(String e, Object[] a, Object r, Throwable t) {
        Options os = (Options) a[1];
        @SuppressWarnings("unchecked")
        List<String> tokens = a[2] == null ? Collections.<String>emptyList() : (List<String>) before[2];
        Properties props = null;
        for (int i = 3; i < a.length; i++) if (a[i] instanceof Properties) props = (Properties) a[i];
        // the arguments array is not changed
        if (a[2] != null && !Arrays.asList((String[]) a[2]).equals(tokens)) return "the arguments array changed";
        if (t != null) {
            if (!(t instanceof ParseException)) return "threw " + t + ", not a ParseException";
            if (t instanceof AmbiguousOptionException) return longs(os).size() >= 2 ? null : "ambiguous with fewer than two long names";
            if (t instanceof UnrecognizedOptionException) {
                for (String s : tokens) if (s.startsWith("-")) return null;
                return props != null && !props.isEmpty() ? null : "unrecognized without a token that starts with '-' or a default";
            }
            if (t instanceof MissingOptionException) return os.getRequiredOptions().isEmpty() ? "missing option, but nothing is required" : null;
            if (t instanceof MissingArgumentException) {
                for (Option o : os.getOptions()) if (o.hasArg() || o.hasOptionalArg()) return null;
                return "missing argument, but no option takes one";
            }
            if (t instanceof AlreadySelectedException) {
                for (Option o : os.getOptions()) if (os.getOptionGroup(o) != null) return null;
                return "already selected, but there are no groups";
            }
            return "threw the base ParseException";
        }
        if (!(r instanceof CommandLine)) return "not a command line: " + r;
        CommandLine c = (CommandLine) r;
        for (Option o : c.getOptions()) {
            String key = o.getOpt() != null ? o.getOpt() : o.getLongOpt();
            Option d = key == null ? null : os.getOption(key);
            if (d == null) return "option " + key + " is not one of the Options";
            if (!java.util.Objects.equals(d.getOpt(), o.getOpt()) || !java.util.Objects.equals(d.getLongOpt(), o.getLongOpt()))
                return "option " + key + " has other names than the Options' one";
            int n = o.getArgs();
            if (n > 0 && o.getValuesList().size() > n) return "option " + key + " holds more than " + n + " values";
            if (!o.hasArg() && !o.hasOptionalArg() && !o.getValuesList().isEmpty() && props == null)
                return "option " + key + " takes no values but holds " + o.getValuesList();
        }
        List<String> args = c.getArgList();
        for (String s : args) if (!pieceOf(s, tokens)) return "left-over argument " + s + " is no piece of a token";
        int dd = tokens.indexOf("--");
        if (dd >= 0) {
            List<String> rest = tokens.subList(dd + 1, tokens.size());
            if (args.size() < rest.size() || !args.subList(args.size() - rest.size(), args.size()).equals(rest))
                return "the tokens after -- are not the last left-over arguments: " + args;
        }
        return null;
    }

    // ------------------------------------------------------------------ R12: flatten

    private String flatten(String owner, Object[] a, Object r, Throwable t) {
        if (owner.equals("BasicParser")) {
            if (t != null) return "threw " + t;
            return r == a[2] ? null : "BasicParser.flatten must return its arguments";
        }
        if (t != null) return t instanceof ParseException ? null : "threw " + t;
        if (r == a[2]) return owner + ".flatten must return a new array";
        @SuppressWarnings("unchecked")
        List<String> tokens = (List<String>) before[2];
        for (String s : (String[]) r) {
            if (isLongName(s, (Options) a[1])) continue;   // a partial long name expanded (PosixParser)
            if (s.equals("--") || s.equals("-") || s.startsWith("-") && pieceOf(s.substring(1), tokens) || s.startsWith("--") && pieceOf(s.substring(2), tokens)) continue;
            if (!pieceOf(s, tokens)) return "token " + s + " is no piece of an argument";
        }
        return null;
    }

    /** "-NAME" or "--NAME" for a long name of one of the options (read through its getter). */
    private static boolean isLongName(String s, Options o) {
        String n = s.startsWith("--") ? s.substring(2) : s.startsWith("-") ? s.substring(1) : null;
        if (n == null) return false;
        for (Option x : o.getOptions()) if (n.equals(x.getLongOpt())) return true;
        return false;
    }

    // ------------------------------------------------------------------ R13: CommandLine

    static String strip(String s) {
        if (s.startsWith("--")) return s.substring(2);
        return s.startsWith("-") ? s.substring(1) : s;
    }

    private String query(String e, String m, Object[] a, Object r, Throwable t) {
        CommandLine c = (CommandLine) a[0];
        List<Spec> opts = Recipes.commandLineSpecs((String) specOf.get(c));
        List<String> args = Recipes.commandLineArgs((String) specOf.get(c));
        String name = a.length > 1 ? (a[1] instanceof Character ? String.valueOf((char) (Character) a[1]) : (String) a[1]) : null;
        Object want;
        switch (m) {
            case "hasOption": {
                String k = strip(name);
                boolean has = false;
                for (Spec s : opts) has |= k.equals(s.opt) || k.equals(s.lng);
                want = has;
                break;
            }
            case "getOptionValue":
            case "getOptionValues":
            case "getOptionProperties": {
                if (name.startsWith("-")) return t == null ? Oracle.FREE : "threw " + t;
                List<String> vals = new ArrayList<>();
                Properties p = new Properties();
                for (Spec s : opts) {
                    if (name.equals(s.opt) || name.equals(s.lng)) {
                        vals.addAll(s.vals);
                        if (s.vals.size() >= 2) p.put(s.vals.get(0), s.vals.get(1));
                        else if (s.vals.size() == 1) p.put(s.vals.get(0), "true");
                    }
                }
                if (m.equals("getOptionProperties")) want = p;
                else if (m.equals("getOptionValues")) want = vals.isEmpty() ? null : vals.toArray(new String[0]);
                else if (a.length == 3) want = vals.isEmpty() ? a[2] : vals.get(0);
                else want = vals.isEmpty() ? null : vals.get(0);
                break;
            }
            case "getArgs": want = args.toArray(new String[0]); break;
            case "getArgList": want = args; break;
            case "getOptions": {
                List<Option> l = new ArrayList<>();
                for (Spec s : opts) l.add(Recipes.option(s));
                want = l.toArray(new Option[0]);
                break;
            }
            case "getParsedOptionValue":
            case "getOptionObject": {
                String k = strip(name);
                Spec found = null;
                for (Spec s : opts) if (found == null && (k.equals(s.opt) || k.equals(s.lng))) found = s;
                if (name.startsWith("-")) return Oracle.FREE;
                List<String> vals = new ArrayList<>();
                for (Spec s : opts) if (name.equals(s.opt) || name.equals(s.lng)) vals.addAll(s.vals);
                if (found == null || vals.isEmpty()) { want = null; break; }
                try {
                    want = TypeHandler.createValue(vals.get(0), found.type);
                } catch (UnsupportedOperationException x) {   // createDate, createFiles (E123)
                    return t instanceof UnsupportedOperationException ? null : "expected an UnsupportedOperationException, got " + (t == null ? Show.of(r) : t);
                } catch (ParseException x) {
                    if (m.equals("getOptionObject")) { want = null; break; }
                    return t instanceof ParseException ? null : "expected a ParseException, got " + (t == null ? Show.of(r) : t);
                }
                break;
            }
            default: return "no root for CommandLine." + m;
        }
        if (t != null) return "threw " + t;
        String w = Show.of(want), g = Show.of(r);
        if (!w.equals(g)) return "expected " + w + ", got " + g;
        String now = Show.of(c);
        return now.equals(before[0]) ? null : "the command line changed: " + now;
    }

    // ------------------------------------------------------------------ R14: CommandLine.Builder

    private String builder(String m, Object[] a, Object r, Throwable t) {
        if (t != null) return "threw " + t;
        CommandLine.Builder b = (CommandLine.Builder) a[0];
        switch (m) {
            case "addOption":
            case "addArg": {
                if (r != b) return m + " must return this builder";
                CommandLine c = b.build();
                Object last = m.equals("addOption") ? c.getOptions()[c.getOptions().length - 1] : c.getArgList().get(c.getArgList().size() - 1);
                return last == a[1] || last.equals(a[1]) ? null : m + " did not add its argument last";
            }
            case "build":
                return r instanceof CommandLine && r == b.build() ? null : "build must return the builder's command line";
            default: return "no root for CommandLine.Builder." + m;
        }
    }

    // ------------------------------------------------------------------ R15, R16: TypeHandler

    private String convert(String m, Object[] a, Object r, Throwable t) {
        String s = (String) a[0];
        switch (m) {
            case "createNumber": {
                if (s == null) return Oracle.FREE;
                try {
                    Object want = s.indexOf('.') >= 0 ? (Object) Double.valueOf(s) : (Object) Long.valueOf(s);
                    return t == null && want.equals(r) ? null : "expected " + want + ", got " + (t == null ? r : t);
                } catch (NumberFormatException x) {
                    return t instanceof ParseException ? null : "expected a ParseException, got " + (t == null ? r : t);
                }
            }
            case "createDate":
            case "createFiles": return t instanceof UnsupportedOperationException ? null : "expected UnsupportedOperationException";
            case "createFile": return t == null && r instanceof java.io.File && ((java.io.File) r).getPath().equals(new java.io.File(s).getPath()) ? null : "expected the file " + s;
            case "createURL": {
                try {
                    java.net.URL u = new java.net.URL(s);
                    return t == null && r instanceof java.net.URL && u.toExternalForm().equals(((java.net.URL) r).toExternalForm()) ? null : "expected the URL " + u;
                } catch (java.net.MalformedURLException x) {
                    return t instanceof ParseException ? null : "expected a ParseException, got " + (t == null ? r : t);
                }
            }
            case "createClass": {
                try {
                    Class<?> k = Class.forName(s);
                    return t == null && r == k ? null : "expected " + k;
                } catch (ClassNotFoundException x) {
                    return t instanceof ParseException ? null : "expected a ParseException, got " + (t == null ? r : t);
                }
            }
            case "createObject": {
                Class<?> k;
                try {
                    k = Class.forName(s);
                } catch (ClassNotFoundException x) {
                    return t instanceof ParseException ? null : "expected a ParseException, got " + (t == null ? r : t);
                }
                if (t != null) return t instanceof ParseException ? null : "threw " + t;
                return r != null && r.getClass() == k ? null : "expected a new " + k.getName();
            }
            case "createValue": {
                Object type = a[1];
                if (type == String.class) return t == null && r == s ? null : "a String value is the string itself";
                Class<?>[] known = {Object.class, Number.class, java.util.Date.class, Class.class, java.io.File.class,
                    java.io.FileInputStream.class, java.io.File[].class, java.net.URL.class};
                for (Class<?> k : known) {
                    if (type == k) {
                        String via = k == Object.class ? "createObject" : k == Number.class ? "createNumber"
                                : k == java.util.Date.class ? "createDate" : k == Class.class ? "createClass"
                                : k == java.io.File[].class ? "createFiles" : k == java.net.URL.class ? "createURL" : "createFile";
                        return convert(via, a, r, t);
                    }
                }
                return t == null && r == null ? Oracle.FREE : "another type gives null";
            }
            default: return "no root for TypeHandler." + m;
        }
    }
}
