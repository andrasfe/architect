package examples.cli.n3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import architect.harness.Oracle;
import examples.cli.n3.Recipes.Spec;
import org.apache.commons.cli.AlreadySelectedException;
import org.apache.commons.cli.MissingOptionException;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;

/**
 * Executable mirror of the contracts of N3's children (contracts/Tokens.lean,
 * contracts/Required.lean, contracts/Lookup.lean), written from the contracts, independent of
 * the witnesses. Options are read through their public getters only.
 *
 * Objects: "p:SPEC" an Options (Recipes.optionsSpec); "e:" the list of what the last built
 * Options require (a new list of its getRequiredOptions, as a parse starts with); "e:-" an
 * empty list; "E:SPEC" what a new Options from SPEC requires; "g:p:SPEC#KEY" the group of
 * the option KEY of a new Options from SPEC; "k:KEY" a copy of the last built Options' option with that key (as a parse adds
 * it); "a:BODY" the options of a command line (Recipes.commandLineSpecs) as an array.
 */
public final class SplitOracle implements Oracle {
    static final String P = "org.apache.commons.cli.";
    private Options last;
    private List<Object> listBefore;
    private List<String> selectionsBefore;
    private String frameBefore;

    @Override
    public Object object(String name) {
        String body = name.substring(2);
        switch (name.substring(0, 2)) {
            case "p:": last = Recipes.options(Recipes.optionsSpec(body)); return last;
            case "e:": return body.equals("-") ? new ArrayList<Object>() : new ArrayList<Object>(last.getRequiredOptions());
            case "k:": return last.getOption(body) == null ? null : (Option) last.getOption(body).clone();
            case "g:": {
                int hash = body.lastIndexOf('#');
                Options o = Recipes.options(Recipes.optionsSpec(body.substring(2, hash)));
                return o.getOptionGroup(o.getOption(body.substring(hash + 1)));
            }
            case "E:": return new ArrayList<Object>(Recipes.options(Recipes.optionsSpec(body)).getRequiredOptions());
            case "a:": {
                List<Option> l = new ArrayList<>();
                for (Spec s : Recipes.commandLineSpecs(body)) l.add(Recipes.option(s));
                return l.toArray(new Option[0]);
            }
            default: return null;
        }
    }

    /** The groups of the Options' options, each once, in the order of their first option. */
    static List<OptionGroup> groups(Options o) {
        List<OptionGroup> l = new ArrayList<>();
        for (Option x : o.getOptions()) {
            OptionGroup g = o.getOptionGroup(x);
            if (g != null && l.stream().noneMatch(y -> y == g)) l.add(g);
        }
        return l;
    }

    static List<String> selections(Options o) {
        List<String> l = new ArrayList<>();
        for (OptionGroup g : groups(o)) l.add(String.valueOf(g.getSelected()));
        return l;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean admits(String entry, Object[] a) {
        String m = entry.substring(P.length(), entry.indexOf('('));
        // every argument is non-null, except the string of strip and the name of a lookup
        for (int i = 0; i < a.length; i++)
            if (a[i] == null && !m.equals("Tokens.strip") && !(m.startsWith("Lookup.") && i == 1) && !m.equals("Required.selected")) return false;
        if (m.equals("Tokens.isJavaProperty") && ((String) a[1]).isEmpty()) return false;
        // Tokens and Lookup change nothing: what their Options or options read before the call
        frameBefore = m.startsWith("Tokens.") || m.startsWith("Lookup.") ? frame(a) : null;
        if (m.startsWith("Required.")) {
            if (a[0] instanceof Options) selectionsBefore = selections((Options) a[0]);
            for (Object x : a) if (x instanceof List) listBefore = new ArrayList<>((List<Object>) x);
        }
        return true;
    }

    static String frame(Object[] a) {
        StringBuilder b = new StringBuilder();
        for (Object x : a) if (x instanceof Options || x instanceof Option[]) b.append(Show.of(x)).append(';');
        return b.toString();
    }

    static String strip(String s) {
        if (s == null) return null;
        if (s.startsWith("--")) return s.substring(2);
        return s.startsWith("-") ? s.substring(1) : s;
    }

    static String longPrefix(Options o, String token) {
        String t = strip(token);
        for (int i = t.length() - 2; i >= 2; i--) if (o.hasLongOption(t.substring(0, i))) return t.substring(0, i);
        return null;
    }

    static boolean isOption(Options o, String t) {
        if (!t.startsWith("-") || t.length() < 2) return false;
        int eq = t.indexOf('=');
        String head = eq < 0 ? t : t.substring(0, eq);
        String name = head.substring(1);
        return !o.getMatchingOptions(head).isEmpty()
            || !t.startsWith("--") && longPrefix(o, t) != null
            || o.hasShortOption(name)
            || !name.isEmpty() && o.hasShortOption(name.substring(0, 1));
    }

    static boolean number(String t) {
        try { Double.parseDouble(t); return true; } catch (NumberFormatException e) { return false; }
    }

    static boolean named(Option o, String n) { return n.equals(o.getOpt()) || n.equals(o.getLongOpt()); }

    @Override
    @SuppressWarnings("unchecked")
    public String check(String entry, Object[] a, Object r, Throwable t) {
        String m = entry.substring(P.length(), entry.indexOf('('));
        if (frameBefore != null && !frame(a).equals(frameBefore)) return m + " changed its Options or options: " + frame(a);
        Object want;
        if (m.startsWith("Lookup.") && a[1] == null) {   // a null name: no answer for no options, else NPE
            if (((Option[]) a[0]).length > 0) return t instanceof NullPointerException ? null : "expected NullPointerException, got " + (t == null ? "a return" : t);
            if (t != null) return "threw " + t;
            if (m.equals("Lookup.properties")) return r instanceof Properties && ((Properties) r).isEmpty() ? null : "expected no properties";
            return r == null ? null : "expected null";
        }
        switch (m) {
            case "Tokens.strip": want = strip((String) a[0]); break;
            case "Tokens.unquote": {
                String s = (String) a[0];
                int n = s.length();
                want = n >= 2 && s.charAt(0) == '"' && s.charAt(n - 1) == '"' && !s.substring(1, n - 1).contains("\"")
                    ? s.substring(1, n - 1) : s;
                break;
            }
            case "Tokens.isArgument": want = !isOption((Options) a[0], (String) a[1]) || number((String) a[1]); break;
            case "Tokens.longPrefix": want = longPrefix((Options) a[0], (String) a[1]); break;
            case "Tokens.isJavaProperty": {
                Option o = ((Options) a[0]).getOption(((String) a[1]).substring(0, 1));
                want = o != null && (o.getArgs() >= 2 || o.getArgs() == Option.UNLIMITED_VALUES);
                break;
            }
            case "Required.start": {
                if (t != null) return "threw " + t;
                Options o = (Options) a[0];
                for (String s : selections(o)) if (!s.equals("null")) return "a group keeps a selection: " + selections(o);
                want = new ArrayList<Object>(o.getRequiredOptions());
                if (!want.equals(r)) return "expected " + want + ", got " + r;
                // a new list of its own: it can be changed, and changing it leaves the Options as they were
                List<Object> l = (List<Object>) r;
                try {
                    l.add("\u0000probe");
                    if (!l.remove(l.size() - 1).equals("\u0000probe")) return "the list does not keep what is added";
                    if (!l.isEmpty()) l.remove(0);
                } catch (UnsupportedOperationException x) {
                    return "the list cannot be changed";
                }
                return want.equals(new ArrayList<Object>(o.getRequiredOptions())) ? null : "the list shares the Options' own list";
            }
            case "Required.update": {
                Options o = (Options) a[0];
                Option x = (Option) a[1];
                List<Object> list = (List<Object>) a[2];
                String key = x.getOpt() != null ? x.getOpt() : x.getLongOpt();
                List<Object> exp = new ArrayList<>(listBefore);
                if (x.isRequired()) exp.remove(key);
                OptionGroup g = o.getOptionGroup(x);
                if (g != null && g.isRequired()) exp.remove(g);
                if (!exp.equals(list)) return "expected the list " + exp + ", got " + list;
                List<String> sel = new ArrayList<>(selectionsBefore);
                int gi = g == null ? -1 : groups(o).indexOf(g);
                if (g != null) {
                    String was = selectionsBefore.get(gi);
                    if (!was.equals("null") && !was.equals(key)) {
                        if (!(t instanceof AlreadySelectedException)) return "expected AlreadySelectedException, got " + (t == null ? "a return" : t);
                    } else {
                        if (t != null) return "threw " + t;
                        sel.set(gi, key);
                    }
                } else if (t != null) return "threw " + t;
                return sel.equals(selections(o)) ? null : "expected the selections " + sel + ", got " + selections(o);
            }
            case "Required.check": {
                List<Object> list = (List<Object>) a[0];
                if (list.isEmpty()) return t == null ? null : "threw " + t;
                if (!(t instanceof MissingOptionException)) return "expected MissingOptionException, got " + (t == null ? "a return" : t);
                return ((MissingOptionException) t).getMissingOptions() == list ? null : "the exception does not carry the list";
            }
            case "Required.selected": {
                OptionGroup g = (OptionGroup) a[0];
                want = g != null && g.getSelected() != null;
                break;
            }
            case "Lookup.find": {
                if (t != null) return "threw " + t;
                String k = strip((String) a[1]);
                Option f = null;
                for (Option o : (Option[]) a[0]) if (f == null && named(o, k)) f = o;
                return r == f ? null : "expected the option " + Show.of(f) + ", got " + Show.of(r);
            }
            case "Lookup.values": {
                List<String> v = new ArrayList<>();
                for (Option o : (Option[]) a[0]) if (named(o, (String) a[1])) v.addAll(o.getValuesList());
                want = v.isEmpty() ? null : v.toArray(new String[0]);
                break;
            }
            case "Lookup.properties": {
                Properties p = new Properties();
                for (Option o : (Option[]) a[0]) {
                    if (!named(o, (String) a[1])) continue;
                    List<String> v = o.getValuesList();
                    if (v.size() >= 2) p.put(v.get(0), v.get(1));
                    else if (v.size() == 1) p.put(v.get(0), "true");
                }
                want = p;
                break;
            }
            default: return "no contract for " + entry;
        }
        if (t != null) return "threw " + t;
        if (want instanceof String[] && r instanceof String[]) return Arrays.equals((String[]) want, (String[]) r) ? null : "expected " + Arrays.toString((String[]) want) + ", got " + Arrays.toString((String[]) r);
        return java.util.Objects.equals(want, r) ? null : "expected " + want + ", got " + r;
    }
}
