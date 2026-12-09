package examples.cli;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import architect.harness.Oracle;
import examples.cli.Recipes.GroupSpec;
import examples.cli.Recipes.Spec;
import org.apache.commons.cli.AlreadySelectedException;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionBuilder;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.PatternOptionBuilder;

/**
 * Executable mirror of the root statements R1-R9 of the Commons CLI 1.4 run (the option model,
 * harvest/statements/*.lean). Every expectation is computed from the recipe that built the
 * arguments (Recipes.Spec), never from the objects' fields: an option is what its getters
 * show, an Options what its lookups show.
 *
 * Pinned (R1-R9): every getter and predicate of Option; each setter changes its own property
 * and nothing else; values, defaults, clone (equal and independent), equals by both names,
 * hashCode agreeing with equals, toString; the Builder's methods (this builder, the property
 * set) and build (IllegalArgumentException without a name); the name rule (a one-character
 * name is a Java identifier part, '?' or '@', a longer one Java identifier parts only, null
 * allowed); OptionGroup (names and options in insertion order, the selection rule, toString);
 * Options (adding, required keys and groups, lookups with leading hyphens stripped, exact or
 * prefix matching of long names, groups, toString); OptionBuilder.create on the pending state,
 * and the state reset after it; PatternOptionBuilder's codes and parsePattern.
 *
 * Left open (FREE): hashCode's value (only equal options must agree); getValuesList of an
 * option without values (an empty list or null); getId of an option
 * whose key is null or empty; a null name to getMatchingOptions; setType(Object) with a
 * non-Class; exception messages (an unobservable channel).
 */
public final class RootOracle implements Oracle {
    static final String P = "org.apache.commons.cli.";
    static final String IAE = "java.lang.IllegalArgumentException";

    /** The specs behind the X arguments of the current case, by argument position. */
    private final Map<Object, Object> specOf = new java.util.IdentityHashMap<>();
    private Object[] before;
    private String pendingCalls;     // the OptionBuilder calls of the last "q:" recipe

    @Override
    public Object object(String name) {
        String body = name.substring(2);
        Object o, spec;
        switch (name.substring(0, 2)) {
            case "o:": { Spec s = Recipes.spec(body); o = Recipes.option(s); spec = s; break; }
            case "b:": { o = Recipes.builder(body); spec = Recipes.builderSpec(body); break; }
            case "g:": { GroupSpec g = Recipes.groupSpec(body); o = Recipes.group(g); spec = g; break; }
            case "p:": { List<Object> it = Recipes.optionsSpec(body); o = Recipes.options(it); spec = new OptsModel(it); break; }
            case "c:": return Recipes.type(body);
            case "q:": {
                int slash = body.lastIndexOf('/');
                pendingCalls = body.substring(0, slash);
                Pending.apply(pendingCalls);
                String opt = body.substring(slash + 1);
                return new String(opt);
            }
            default: return null;
        }
        specOf.put(o, spec);
        return o;
    }

    @Override
    public boolean admits(String entry, Object[] args) {
        before = new Object[args.length];
        for (int i = 0; i < args.length; i++) before[i] = Show.of(args[i]);
        return true;
    }

    @Override
    public String check(String entry, Object[] a, Object r, Throwable t) {
        try {
            return check0(entry.substring(P.length()), a, r, t);
        } finally {
            specOf.clear();
        }
    }

    /** Arguments from `from` on read the same through the getters as before the call. */
    private String unchanged(Object[] a, int from) {
        for (int i = from; i < a.length; i++) {
            String now = Show.of(a[i]);
            if (!now.equals(before[i])) return "argument " + i + " changed: " + before[i] + " -> " + now;
        }
        return null;
    }

    private static String threw(Throwable t) {
        return t == null ? null : "threw " + t;
    }

    private String expect(Object want, Object got, Throwable t) {
        if (t != null) return threw(t);
        String w = Show.of(want), g = Show.of(got);
        return w.equals(g) ? null : "expected " + w + ", got " + g;
    }

    private String check0(String e, Object[] a, Object r, Throwable t) {
        String m = e.substring(e.indexOf('.') + 1, e.indexOf('('));
        String owner = e.substring(0, e.indexOf('.'));
        switch (owner) {
            case "Option": return option(e, m, a, r, t);
            case "Option$Builder": return builder(m, a, r, t);
            case "OptionGroup": return group(m, a, r, t);
            case "Options": return options(e, m, a, r, t);
            case "OptionBuilder": return pending(e, a, r, t);
            case "PatternOptionBuilder": return pattern(m, a, r, t);
            default: return "no root for " + e;
        }
    }

    // ------------------------------------------------------------------ Option (R2-R4)

    static boolean hasArg(int n) { return n > 0 || n == Option.UNLIMITED_VALUES; }
    static boolean hasArgs(int n) { return n > 1 || n == Option.UNLIMITED_VALUES; }

    /** R1: the name rule of a short name. */
    static boolean validName(String opt) {
        if (opt == null) return true;
        if (opt.length() == 1) {
            char c = opt.charAt(0);
            return Character.isJavaIdentifierPart(c) || c == '?' || c == '@';
        }
        for (char c : opt.toCharArray()) if (!Character.isJavaIdentifierPart(c)) return false;
        return true;
    }

    static String dump(Spec s) {
        StringBuilder b = new StringBuilder("[ option: ").append(s.opt);
        if (s.lng != null) b.append(" ").append(s.lng);
        b.append(" ");
        if (hasArgs(s.n)) b.append("[ARG...]");
        else if (hasArg(s.n)) b.append(" [ARG]");
        b.append(" :: ").append(s.desc);
        if (s.type != null) b.append(" :: ").append(s.type);
        return b.append(" ]").toString();
    }

    private String option(String e, String m, Object[] a, Object r, Throwable t) {
        Spec s = (Spec) specOf.get(a.length > 0 ? a[0] : null);
        Option o = a.length > 0 && a[0] instanceof Option ? (Option) a[0] : null;
        if (m.equals("builder")) {
            String opt = a.length == 0 ? null : (String) a[0];
            if (!validName(opt)) return t instanceof IllegalArgumentException ? null : "expected IllegalArgumentException, got " + (t == null ? r : t);
            if (t != null) return threw(t);
            // observed through build(): the builder of a name alone
            Spec want = new Spec();
            want.opt = opt;
            if (opt == null) return Show.of(r).equals("builder{T" + IAE + "}") ? null : "builder() must build nothing: " + Show.of(r);
            return Show.of(r).equals("builder{" + Show.of(Recipes.option(want)) + "}") ? null : "expected the builder of " + opt + ", got " + Show.of(r);
        }
        if (s == null) return "no recipe for the receiver";
        String frame = unchanged(a, 1);
        if (frame != null) return frame;
        Spec after = s.copy();
        Object want;
        switch (m) {
            case "getId": {
                String k = s.key();
                if (k == null || k.isEmpty()) return Oracle.FREE;
                want = (int) k.charAt(0);
                break;
            }
            case "getOpt": want = s.opt; break;
            case "getLongOpt": want = s.lng; break;
            case "getDescription": want = s.desc; break;
            case "getArgName": want = s.argName; break;
            case "getArgs": want = s.n; break;
            case "isRequired": want = s.req; break;
            case "hasOptionalArg": want = s.optArg; break;
            case "getValueSeparator": want = s.sep; break;
            case "getType": want = s.type; break;
            case "hasLongOpt": want = s.lng != null; break;
            case "hasArg": want = hasArg(s.n); break;
            case "hasArgs": want = hasArgs(s.n); break;
            case "hasArgName": want = s.argName != null && s.argName.length() > 0; break;
            case "hasValueSeparator": want = s.sep > 0; break;
            case "getValue":
                if (a.length == 1) want = s.vals.isEmpty() ? null : s.vals.get(0);
                else if (a[1] instanceof Integer) {
                    int i = (Integer) a[1];
                    if (s.vals.isEmpty()) want = null;
                    else if (i < 0 || i >= s.vals.size()) return t instanceof IndexOutOfBoundsException ? null : "expected IndexOutOfBoundsException, got " + (t == null ? r : t);
                    else want = s.vals.get(i);
                } else want = s.vals.isEmpty() ? a[1] : s.vals.get(0);
                break;
            case "getValues": want = s.vals.isEmpty() ? null : s.vals.toArray(new String[0]); break;
            case "getValuesList":
                // without values: an empty list (the code) or null (its Javadoc), either one
                if (s.vals.isEmpty() && t == null && (r == null || r instanceof List && ((List<?>) r).isEmpty())) {
                    String frame0 = Show.of(o).equals(Show.of(Recipes.option(s))) ? null : "receiver changed";
                    return frame0 == null ? Oracle.FREE : frame0;
                }
                want = new ArrayList<>(s.vals);
                break;
            case "toString": want = dump(s); break;
            case "equals": {
                Object x = a[1];
                boolean eq = x == o || x != null && x.getClass() == Option.class
                        && java.util.Objects.equals(s.opt, ((Option) x).getOpt())
                        && java.util.Objects.equals(s.lng, ((Option) x).getLongOpt());
                want = eq;
                break;
            }
            case "hashCode": {
                if (t != null) return threw(t);
                // equal options agree: an option with the same names, built afresh
                Spec same = new Spec();
                same.opt = s.opt;
                same.lng = s.lng;
                int other = Recipes.option(same).hashCode();
                return other == (Integer) r ? Oracle.FREE : "hashCode " + r + " differs from an equal option's " + other;
            }
            case "clone": {
                if (t != null) return threw(t);
                if (r == o || !(r instanceof Option)) return "clone must be a new Option";
                Option c = (Option) r;
                String w = expect(Recipes.option(s), c, null);
                if (w != null) return "clone: " + w;
                // independent values: the clone's list of values is not the original's
                if (c.getValuesList() == o.getValuesList()) return "clone shares its values with the original";
                return null;
            }
            case "addValue": return t instanceof UnsupportedOperationException ? null : "addValue must throw UnsupportedOperationException";
            case "setLongOpt": after.lng = (String) a[1]; want = null; break;
            case "setOptionalArg": after.optArg = (Boolean) a[1]; want = null; break;
            case "setDescription": after.desc = (String) a[1]; want = null; break;
            case "setRequired": after.req = (Boolean) a[1]; want = null; break;
            case "setArgName": after.argName = (String) a[1]; want = null; break;
            case "setArgs": after.n = (Integer) a[1]; want = null; break;
            case "setValueSeparator": after.sep = (Character) a[1]; want = null; break;
            case "setType":
                if (a[1] != null && !(a[1] instanceof Class)) return Oracle.FREE;
                after.type = (Class<?>) a[1];
                want = null;
                break;
            default: return "no root for Option." + m;
        }
        String w = expect(want, r, t);
        if (w != null) return w;
        // the receiver after the call: a setter changed its own property, nothing else changed
        String now = Show.of(o), should = Show.of(Recipes.option(after));
        if (!now.equals(should)) return "receiver after " + m + ": " + now + ", expected " + should;
        return null;
    }

    // ------------------------------------------------------------------ Option.Builder (R1)

    private String builder(String m, Object[] a, Object r, Throwable t) {
        Spec s = ((Spec) specOf.get(a[0])).copy();
        if (m.equals("build")) {
            if (s.opt == null && s.lng == null) return t instanceof IllegalArgumentException ? null : "build without a name must throw IllegalArgumentException";
            return expect(Recipes.option(s), r, t);
        }
        if (t != null) return threw(t);
        if (r != a[0]) return "a builder method must return this builder";
        switch (m) {
            case "argName": s.argName = (String) a[1]; break;
            case "desc": s.desc = (String) a[1]; break;
            case "longOpt": s.lng = (String) a[1]; break;
            case "numberOfArgs": s.n = (Integer) a[1]; break;
            case "optionalArg": s.optArg = (Boolean) a[1]; break;
            case "required": s.req = a.length == 1 || (Boolean) a[1]; break;
            case "type": s.type = (Class<?>) a[1]; break;
            case "valueSeparator": s.sep = a.length == 1 ? '=' : (Character) a[1]; break;
            case "hasArg": s.n = a.length == 1 || (Boolean) a[1] ? 1 : Option.UNINITIALIZED; break;
            case "hasArgs": s.n = Option.UNLIMITED_VALUES; break;
            default: return "no root for Option.Builder." + m;
        }
        Object built;
        try {
            built = ((Option.Builder) r).build();
        } catch (IllegalArgumentException x) {
            return s.opt == null && s.lng == null ? null : "build threw " + x;
        }
        if (s.opt == null && s.lng == null) return "build without a name must throw";
        return expect(Recipes.option(s), built, null);
    }

    // ------------------------------------------------------------------ OptionGroup (R5)

    static String groupDump(List<Spec> opts) {
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < opts.size(); i++) {
            Spec o = opts.get(i);
            if (o.opt != null) b.append("-").append(o.opt);
            else b.append("--").append(o.lng);
            if (o.desc != null) b.append(" ").append(o.desc);
            if (i + 1 < opts.size()) b.append(", ");
        }
        return b.append("]").toString();
    }

    /** The options of a group in insertion order, a later option with an existing key
     *  replacing it in place. */
    static List<Spec> members(List<Spec> in) {
        LinkedHashMap<String, Spec> m = new LinkedHashMap<>();
        for (Spec s : in) m.put(s.key(), s);
        return new ArrayList<>(m.values());
    }

    private String group(String m, Object[] a, Object r, Throwable t) {
        GroupSpec g = (GroupSpec) specOf.get(a[0]);
        OptionGroup grp = (OptionGroup) a[0];
        List<Spec> mem = members(g.opts);
        String sel = g.selected;
        boolean req = g.req;
        Object want = null;
        switch (m) {
            case "addOption": {
                if (t != null) return threw(t);
                if (r != grp) return "addOption must return this group";
                List<Spec> all = new ArrayList<>(g.opts);
                all.add((Spec) specOf.get(a[1]));
                mem = members(all);
                want = grp;
                break;
            }
            case "getNames": {
                List<String> k = new ArrayList<>();
                for (Spec s : mem) k.add(s.key());
                want = k;
                break;
            }
            case "getOptions": {
                List<Option> os = new ArrayList<>();
                for (Spec s : mem) os.add(Recipes.option(s));
                want = os;
                break;
            }
            case "setSelected": {
                Option o = (Option) a[1];
                if (o == null) sel = null;
                else {
                    String k = o.getOpt() == null ? o.getLongOpt() : o.getOpt();
                    if (sel == null || sel.equals(k)) sel = k;
                    else {
                        if (!(t instanceof AlreadySelectedException)) return "expected AlreadySelectedException, got " + (t == null ? "a return" : t);
                        t = null;
                    }
                }
                break;
            }
            case "getSelected": want = sel; break;
            case "setRequired": req = (Boolean) a[1]; break;
            case "isRequired": want = req; break;
            case "toString": want = groupDump(mem); break;
            default: return "no root for OptionGroup." + m;
        }
        if (t != null) return threw(t);
        if (!m.equals("addOption")) {
            String w = expect(want, r, null);
            if (w != null) return w;
        }
        String frame = unchanged(a, 1);
        if (frame != null) return frame;
        // the group after the call
        if (!Show.keys(grp.getNames()).equals(Show.keysOf(mem))) return "group names after " + m + ": " + grp.getNames();
        if (!java.util.Objects.equals(grp.getSelected(), sel)) return "selected after " + m + ": " + grp.getSelected() + ", expected " + sel;
        if (grp.isRequired() != req) return "required after " + m;
        return null;
    }

    // ------------------------------------------------------------------ Options (R6, R7)

    static String strip(String s) {
        if (s == null) return null;
        if (s.startsWith("--")) return s.substring(2);
        if (s.startsWith("-")) return s.substring(1);
        return s;
    }

    private String options(String e, String m, Object[] a, Object r, Throwable t) {
        OptsModel mo = ((OptsModel) specOf.get(a[0])).copy();
        Options os = (Options) a[0];
        Object want = null;
        boolean adds = m.startsWith("add");
        switch (m) {
            case "addOption":
            case "addRequiredOption": {
                Spec s;
                if (a.length == 2) s = (Spec) specOf.get(a[1]);
                else {
                    s = new Spec();
                    s.opt = (String) a[1];
                    int k = 2;
                    if (a.length == 5) s.lng = (String) a[k++];
                    if (a.length >= 4) s.n = (Boolean) a[k++] ? 1 : Option.UNINITIALIZED;
                    s.desc = (String) a[k];
                    s.req = m.equals("addRequiredOption");
                    if (!validName(s.opt)) return t instanceof IllegalArgumentException ? unchangedOpts(os, ((OptsModel) specOf.get(a[0]))) : "expected IllegalArgumentException";
                }
                if (s.key() == null) return Oracle.FREE;
                mo.add(s);
                want = os;
                break;
            }
            case "addOptionGroup": mo.addGroup((GroupSpec) specOf.get(a[1])); want = os; break;
            case "getOptions": want = mo.list(); break;
            case "getRequiredOptions": want = mo.required(); break;
            case "getOption": {
                String k = strip((String) a[1]);
                Spec s = mo.shorts.containsKey(k) ? mo.shorts.get(k) : mo.longs.get(k);
                want = s == null ? null : Recipes.option(s);
                break;
            }
            case "getMatchingOptions": {
                if (a[1] == null) return Oracle.FREE;
                String k = strip((String) a[1]);
                List<String> l = new ArrayList<>();
                if (mo.longs.containsKey(k)) l.add(k);
                else for (String n : mo.longs.keySet()) if (n.startsWith(k)) l.add(n);
                want = l;
                break;
            }
            case "hasOption": { String k = strip((String) a[1]); want = mo.shorts.containsKey(k) || mo.longs.containsKey(k); break; }
            case "hasLongOption": want = mo.longs.containsKey(strip((String) a[1])); break;
            case "hasShortOption": want = mo.shorts.containsKey(strip((String) a[1])); break;
            case "getOptionGroup": {
                Option o = (Option) a[1];
                GroupSpec g = mo.groups.get(o.getOpt() == null ? o.getLongOpt() : o.getOpt());
                if (t != null) return threw(t);
                if (g == null) return r == null ? null : "expected no group, got " + Show.of(r);
                if (!(r instanceof OptionGroup)) return "expected a group, got " + Show.of(r);
                return Show.keys(((OptionGroup) r).getNames()).equals(Show.keysOf(members(g.opts))) ? null
                        : "wrong group " + Show.of(r);
            }
            case "toString": want = mo.dump(); break;
            default: return "no root for Options." + m;
        }
        if (t != null) return threw(t);
        if (adds && r != os) return m + " must return this Options";
        if (!adds) {
            String w = expect(want, r, null);
            if (w != null) return w;
        }
        return unchangedOpts(os, mo);
    }

    private String unchangedOpts(Options os, OptsModel mo) {
        String now = Show.of(os), should = Show.of(Recipes.options(mo.items));
        return now.equals(should) ? null : "options after the call: " + now + ", expected " + should;
    }

    /** What an Options holds, as its recipe (and the calls since) say. */
    static final class OptsModel {
        final List<Object> items;
        final LinkedHashMap<String, Spec> shorts = new LinkedHashMap<>();
        final LinkedHashMap<String, Spec> longs = new LinkedHashMap<>();
        final List<Object> req = new ArrayList<>();
        final Map<String, GroupSpec> groups = new LinkedHashMap<>();

        OptsModel(List<Object> items) {
            this.items = new ArrayList<>();
            for (Object it : items) {
                if (it instanceof Spec) add((Spec) it);
                else addGroup((GroupSpec) it);
            }
        }

        OptsModel copy() { return new OptsModel(items); }

        void add(Spec s) {
            items.add(s);
            put(s);
        }

        private void put(Spec s) {
            String k = s.key();
            if (s.lng != null) longs.put(s.lng, s);
            if (s.req) {
                req.remove(k);
                req.add(k);
            }
            shorts.put(k, s);
        }

        void addGroup(GroupSpec g) {
            items.add(g);
            if (g.req) req.add(g);
            for (Spec s : members(g.opts)) {
                Spec c = s.copy();
                c.req = false;
                put(c);
                groups.put(c.key(), g);
            }
        }

        List<Option> list() {
            List<Option> l = new ArrayList<>();
            for (Spec s : shorts.values()) l.add(Recipes.option(s));
            return l;
        }

        List<Object> required() {
            List<Object> l = new ArrayList<>();
            for (Object o : req) l.add(o instanceof GroupSpec ? new Show.Raw(Show.group((GroupSpec) o)) : o);
            return l;
        }

        String dump() {
            StringBuilder b = new StringBuilder("[ Options: [ short {");
            int i = 0;
            for (Map.Entry<String, Spec> e : shorts.entrySet()) b.append(i++ == 0 ? "" : ", ").append(e.getKey()).append('=').append(dump(e.getValue()));
            b.append("} ] [ long {");
            i = 0;
            for (Map.Entry<String, Spec> e : longs.entrySet()) b.append(i++ == 0 ? "" : ", ").append(e.getKey()).append('=').append(dump(e.getValue()));
            return b.append("} ]").toString();
        }

        static String dump(Spec s) { return RootOracle.dump(s); }
    }

    // ------------------------------------------------------------------ OptionBuilder (R8)

    private String pending(String e, Object[] a, Object r, Throwable t) {
        Spec s = new Spec();
        s.type = String.class;
        String calls = a.length == 1 && !(a[0] instanceof Character) ? pendingCalls : "";
        Pending.describe(calls, s);
        if (e.contains("create()")) {
            if (s.lng == null) return t instanceof IllegalArgumentException ? stateReset() : "create() without a long name must throw IllegalArgumentException";
        } else {
            s.opt = a[0] instanceof Character ? String.valueOf((char) (Character) a[0]) : (String) a[0];
            if (!validName(s.opt)) return t instanceof IllegalArgumentException ? stateReset() : "expected IllegalArgumentException";
        }
        String w = expect(Recipes.option(s), r, t);
        return w != null ? w : stateReset();
    }

    /** After create, OptionBuilder holds nothing: create(char) builds the default option. */
    private static String stateReset() {
        Option o = OptionBuilder.create('z');
        Spec d = new Spec();
        d.opt = "z";
        d.type = String.class;
        String got = Show.of(o), want = Show.of(Recipes.option(d));
        return got.equals(want) ? null : "OptionBuilder kept state after create: " + got;
    }

    // ------------------------------------------------------------------ PatternOptionBuilder (R9)

    static Class<?> valueClass(char c) {
        switch (c) {
            case '@': return Object.class;
            case ':': return String.class;
            case '%': return Number.class;
            case '+': return Class.class;
            case '#': return java.util.Date.class;
            case '<': return java.io.FileInputStream.class;
            case '>': return java.io.File.class;
            case '*': return java.io.File[].class;
            case '/': return java.net.URL.class;
            default: return null;
        }
    }

    static boolean code(char c) { return valueClass(c) != null || c == '!'; }

    private String pattern(String m, Object[] a, Object r, Throwable t) {
        switch (m) {
            case "getValueClass": return expect(valueClass((Character) a[0]), r, t);
            case "isValueCode": return expect(code((Character) a[0]), r, t);
            case "parsePattern": {
                String p = (String) a[0];
                List<Object> items = new ArrayList<>();
                char opt = ' ';
                boolean req = false;
                Class<?> type = null;
                for (int i = 0; i <= p.length(); i++) {
                    char ch = i < p.length() ? p.charAt(i) : ' ';
                    boolean end = i == p.length();
                    if (end || !code(ch)) {
                        if (opt != ' ') {
                            Spec s = new Spec();
                            s.opt = String.valueOf(opt);
                            if (!validName(s.opt)) return t instanceof IllegalArgumentException ? null : "expected IllegalArgumentException for option '" + opt + "'";
                            s.n = type != null ? 1 : Option.UNINITIALIZED;
                            s.req = req;
                            s.type = type;
                            items.add(s);
                            req = false;
                            type = null;
                            opt = ' ';
                        }
                        if (!end) opt = ch;
                    } else if (ch == '!') req = true;
                    else type = valueClass(ch);
                }
                return expect(Recipes.options(items), r, t);
            }
            default: return "no root for PatternOptionBuilder." + m;
        }
    }
}
