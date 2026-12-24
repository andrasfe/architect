package examples.cli.n3;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;

/**
 * (Wave W1: the recipes of the harvest's oracle, plus command lines and properties.)
 * The objects the root oracles hand to entries as arguments (X<name>), built through the
 * public API only, so the same recipe builds the same client-visible object on the original
 * and on any refactoring. Each recipe is also parsed into a plain description (Spec), which is
 * what the oracles compare against: they never read an object's fields.
 *
 * Grammar (no spaces):
 *   option   "o:" fields            fields joined by '|': o=NAME (short name; o=- for null),
 *                                   l=NAME (long name), d=TEXT (description; absent = null),
 *                                   n=INT (setArgs), oa (optional argument), r (required),
 *                                   an=TEXT (argName), t=CODE (type: S String, N Number,
 *                                   O Object, F File, C Class, U URL, D Date, - null),
 *                                   v=A;B;... (values, added one by one as a parser adds them,
 *                                   before the number of values and the separator are set), s=HEX (value separator char)
 *   builder  "b:" fields            Option.builder(o) (o absent or o=-: builder()), then the
 *                                   fields through the builder's own methods
 *   group    "g:" [r!] options      an OptionGroup; options joined by '^', each "o:..." fields
 *                                   without the prefix; "r!" first: required; "@KEY" after the
 *                                   options: setSelected on the option with that key
 *   options  "p:" items             an Options; items joined by '~': an option's fields, or a
 *                                   group "[" ... "]" in the group grammar (without "g:")
 *   class    "c:" CODE              a Class, by type code
 *   command  "l:" options "#" args  a CommandLine made by CommandLine.Builder: options as in
 *                                   an Options recipe (no groups), then the left-over arguments
 *                                   joined by ';'
 *   props    "r:" k=v;k=v           a Properties (keys and values with the escapes above)
 */
public final class Recipes {
    private Recipes() {}

    /** What a client observes of an option, as written in a recipe. */
    public static final class Spec {
        public String opt, lng, desc, argName;
        public int n = -1;                  // Option.UNINITIALIZED
        public boolean req, optArg;
        public char sep;
        public Class<?> type = String.class;
        public final List<String> vals = new ArrayList<>();

        public String key() { return opt == null ? lng : opt; }

        public Spec copy() {
            Spec s = new Spec();
            s.opt = opt; s.lng = lng; s.desc = desc; s.argName = argName; s.n = n; s.req = req;
            s.optArg = optArg; s.sep = sep; s.type = type; s.vals.addAll(vals);
            return s;
        }
    }

    public static Class<?> type(String code) {
        switch (code) {
            case "S": return String.class;
            case "N": return Number.class;
            case "O": return Object.class;
            case "F": return java.io.File.class;
            case "E": return java.io.FileInputStream.class;
            case "C": return Class.class;
            case "U": return java.net.URL.class;
            case "D": return java.util.Date.class;
            case "-": return null;
            default: throw new IllegalArgumentException("type code " + code);
        }
    }

    public static String text(String v) {
        return v.replace("%s", " ").replace("%p", "|").replace("%t", "~").replace("%c", "^").replace("%e", "=")
                .replace("%n", "\n").replace("%q", "\"").replace("%%", "%");
    }

    public static Spec spec(String fields) {
        Spec s = new Spec();
        s.type = String.class;
        if (fields.isEmpty()) return s;
        for (String f : fields.split("\\|")) {
            int eq = f.indexOf('=');
            String k = eq < 0 ? f : f.substring(0, eq), v = eq < 0 ? null : text(f.substring(eq + 1));
            switch (k) {
                case "o": s.opt = "-".equals(v) ? null : v; break;
                case "l": s.lng = v; break;
                case "d": s.desc = v; break;
                case "n": s.n = Integer.parseInt(v); break;
                case "oa": s.optArg = true; break;
                case "r": s.req = true; break;
                case "an": s.argName = v; break;
                case "t": s.type = type(v); break;
                case "v": for (String x : v.split(";", -1)) s.vals.add(x); break;
                case "s": s.sep = (char) Integer.parseInt(v, 16); break;
                default: throw new IllegalArgumentException("field " + f);
            }
        }
        return s;
    }

    /** An option as a recipe describes it, through the constructor and the setters. */
    public static Option option(Spec s) {
        Option o = new Option(s.opt, s.lng, false, s.desc);
        o.setOptionalArg(s.optArg);
        o.setRequired(s.req);
        o.setArgName(s.argName);
        o.setType(s.type);
        // the values go in as a parser adds them, while the option takes any number of them
        // and has no separator yet; then the number of values is set
        if (!s.vals.isEmpty()) o.setArgs(Option.UNLIMITED_VALUES);
        for (String v : s.vals) addValue(o, v);
        o.setArgs(s.n);
        o.setValueSeparator(s.sep);
        return o;
    }

    /** A value added as the parsers add one (the package's own entry for it). */
    static void addValue(Option o, String v) {
        try {
            Method m = Option.class.getDeclaredMethod("addValueForProcessing", String.class);
            m.setAccessible(true);
            m.invoke(o, v);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new IllegalArgumentException("recipe value " + v + ": " + e.getCause(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Option.Builder builder(String fields) {
        Spec s = spec(fields);
        Option.Builder b = s.opt == null ? Option.builder() : Option.builder(s.opt);
        for (String f : fields.isEmpty() ? new String[0] : fields.split("\\|")) {
            int eq = f.indexOf('=');
            String k = eq < 0 ? f : f.substring(0, eq);
            switch (k) {
                case "l": b.longOpt(s.lng); break;
                case "d": b.desc(s.desc); break;
                case "n": b.numberOfArgs(s.n); break;
                case "oa": b.optionalArg(true); break;
                case "r": b.required(); break;
                case "an": b.argName(s.argName); break;
                case "t": b.type(s.type); break;
                case "s": b.valueSeparator(s.sep); break;
                case "o": break;
                default: throw new IllegalArgumentException("builder field " + f);
            }
        }
        return b;
    }

    /** The spec a builder recipe stands for (a builder's type is String unless set). */
    public static Spec builderSpec(String fields) {
        return spec(fields);
    }

    /** A group recipe: [r!]opt^opt...[@key]. */
    public static final class GroupSpec {
        public boolean req;
        public final List<Spec> opts = new ArrayList<>();
        public String selected;
    }

    public static GroupSpec groupSpec(String body) {
        GroupSpec g = new GroupSpec();
        if (body.startsWith("r!")) {
            g.req = true;
            body = body.substring(2);
        }
        int at = body.lastIndexOf('@');
        if (at >= 0) {
            g.selected = body.substring(at + 1);
            body = body.substring(0, at);
        }
        if (!body.isEmpty()) for (String o : body.split("\\^")) g.opts.add(spec(o));
        return g;
    }

    public static OptionGroup group(GroupSpec g) {
        OptionGroup grp = new OptionGroup();
        grp.setRequired(g.req);
        for (Spec s : g.opts) grp.addOption(option(s));
        if (g.selected != null) {
            for (Option o : grp.getOptions()) {
                if (g.selected.equals(o.getOpt() == null ? o.getLongOpt() : o.getOpt())) {
                    try {
                        grp.setSelected(o);
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                }
            }
        }
        return grp;
    }

    /** A command line recipe: options joined by '~', '#', arguments joined by ';'. */
    public static org.apache.commons.cli.CommandLine commandLine(String body) {
        int hash = body.indexOf('#');
        String os = hash < 0 ? body : body.substring(0, hash), as = hash < 0 ? "" : body.substring(hash + 1);
        org.apache.commons.cli.CommandLine.Builder b = new org.apache.commons.cli.CommandLine.Builder();
        if (!os.isEmpty()) for (String o : os.split("~")) b.addOption(option(spec(o)));
        if (!as.isEmpty()) for (String a : as.split(";", -1)) b.addArg(text(a));
        return b.build();
    }

    public static List<Spec> commandLineSpecs(String body) {
        int hash = body.indexOf('#');
        String os = hash < 0 ? body : body.substring(0, hash);
        List<Spec> l = new ArrayList<>();
        if (!os.isEmpty()) for (String o : os.split("~")) l.add(spec(o));
        return l;
    }

    public static List<String> commandLineArgs(String body) {
        int hash = body.indexOf('#');
        String as = hash < 0 ? "" : body.substring(hash + 1);
        List<String> l = new ArrayList<>();
        if (!as.isEmpty()) for (String a : as.split(";", -1)) l.add(text(a));
        return l;
    }

    public static java.util.Properties properties(String body) {
        java.util.Properties p = new java.util.Properties();
        if (!body.isEmpty()) for (String kv : body.split(";")) {
            int eq = kv.indexOf('=');
            p.setProperty(text(kv.substring(0, eq)), text(kv.substring(eq + 1)));
        }
        return p;
    }

    /** An options recipe: items joined by '~', a group in brackets. */
    public static List<Object> optionsSpec(String body) {
        List<Object> items = new ArrayList<>();
        if (body.isEmpty()) return items;
        for (String it : body.split("~")) {
            if (it.startsWith("[") && it.endsWith("]")) items.add(groupSpec(it.substring(1, it.length() - 1)));
            else items.add(spec(it));
        }
        return items;
    }

    public static Options options(List<Object> items) {
        Options os = new Options();
        for (Object it : items) {
            if (it instanceof Spec) os.addOption(option((Spec) it));
            else os.addOptionGroup(group((GroupSpec) it));
        }
        return os;
    }
}
