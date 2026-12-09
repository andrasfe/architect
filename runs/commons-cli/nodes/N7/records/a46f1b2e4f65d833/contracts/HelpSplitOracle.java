package examples.cli.n7;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import architect.harness.Oracle;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;

/**
 * Executable mirror of the contracts of N7's children (contracts/Wrap.lean, Usage.lean,
 * Table.lean), written from the contracts. Each check computes the expected result (or the
 * expected exception type) and compares.
 *
 * Objects: "p:SPEC" an Options (Recipes.optionsSpec); "g:p:SPEC#KEY" the group of option KEY
 * of a new Options from SPEC; "o:SPEC" an Option (Recipes.spec); "C:rev" the reverse key
 * order, "C:len" by key length then key, "C:ci" case-insensitive by key.
 */
public final class HelpSplitOracle implements Oracle {
    static final String P = "org.apache.commons.cli.";

    static String key(Option o) {
        return o.getOpt() != null ? o.getOpt() : o.getLongOpt();
    }

    static final Comparator<Option> REV = (a, b) -> key(b).compareTo(key(a));
    static final Comparator<Option> LEN = (a, b) -> key(a).length() != key(b).length()
            ? key(a).length() - key(b).length() : key(a).compareTo(key(b));
    static final Comparator<Option> CI = (a, b) -> key(a).compareToIgnoreCase(key(b));

    @Override
    public Object object(String name) {
        String body = name.substring(2);
        switch (name.substring(0, 2)) {
            case "p:": return Recipes.options(Recipes.optionsSpec(body));
            case "g:": {
                int hash = body.lastIndexOf('#');
                Options o = Recipes.options(Recipes.optionsSpec(body.substring(2, hash)));
                return o.getOptionGroup(o.getOption(body.substring(hash + 1)));
            }
            case "o:": return Recipes.option(Recipes.spec(body));
            case "C:": return body.equals("rev") ? REV : body.equals("len") ? LEN : CI;
            default: return null;
        }
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        String m = entry.substring(P.length(), entry.indexOf('('));
        switch (m) {
            case "Wrap.wrap": return a[0] != null && a[3] != null && (Integer) a[1] >= 2;
            case "Usage.items": case "Usage.group": case "Table.prefix": return a[0] != null;
            default: return true;
        }
    }

    // ---------------------------------------------------------------- Wrap

    static int pos(String text, int width, int start) {
        int nl = text.indexOf('\n', start);
        if (nl != -1 && nl <= width) return nl + 1;
        int tab = text.indexOf('\t', start);
        if (tab != -1 && tab <= width) return tab + 1;
        if (start + width >= text.length()) return -1;
        int p = start + width;
        while (p >= start && " \n\r".indexOf(text.charAt(p)) < 0) p--;
        if (p > start) return p;
        return start + width == text.length() ? -1 : start + width;
    }

    static String rtrim(String s) {
        if (s == null) return null;
        int e = s.length();
        while (e > 0 && Character.isWhitespace(s.charAt(e - 1))) e--;
        return s.substring(0, e);
    }

    static String spaces(int n) {
        if (n < 0) throw new NegativeArraySizeException();
        return String.join("", Collections.nCopies(n, " "));
    }

    static String wrap(String text, int width, int tab, String nl) {
        List<String> lines = new ArrayList<>();
        int p = pos(text, width, 0);
        if (p == -1) return rtrim(text);
        lines.add(rtrim(text.substring(0, p)));
        int indent = tab >= width ? 1 : tab;
        String pad = spaces(indent);
        String rest = text;
        while (true) {
            rest = pad + rest.substring(p).trim();
            p = pos(rest, width, 0);
            if (p == -1) {
                lines.add(rest);
                return String.join(nl, lines);
            }
            if (rest.length() > width && p == indent - 1) p = width;
            lines.add(rtrim(rest.substring(0, p)));
        }
    }

    // ---------------------------------------------------------------- Usage, Table

    static List<Option> sorted(Collection<Option> c, Comparator<Option> order) {
        List<Option> l = new ArrayList<>(c);
        if (order != null) l.sort(order);
        return l;
    }

    static String item(Option o, boolean required, String argName, String sep) {
        String s = o.getOpt() != null ? "-" + o.getOpt() : "--" + o.getLongOpt();
        if (o.hasArg() && !"".equals(o.getArgName()))
            s += (o.getOpt() == null ? sep : " ") + "<" + (o.getArgName() != null ? o.getArgName() : argName) + ">";
        return required ? s : "[" + s + "]";
    }

    static String group(OptionGroup g, Comparator<Option> order, String argName, String sep) {
        List<String> items = new ArrayList<>();
        for (Option o : sorted(g.getOptions(), order)) items.add(item(o, true, argName, sep));
        String s = String.join(" | ", items);
        return g.isRequired() ? s : "[" + s + "]";
    }

    static String items(Options options, Comparator<Option> order, String argName, String sep) {
        List<String> parts = new ArrayList<>();
        List<OptionGroup> seen = new ArrayList<>();
        for (Option o : sorted(options.getOptions(), order)) {
            OptionGroup g = options.getOptionGroup(o);
            if (g == null) parts.add(item(o, o.isRequired(), argName, sep));
            else if (seen.stream().anyMatch(x -> x == g)) parts.add("");
            else {
                seen.add(g);
                parts.add(group(g, order, argName, sep));
            }
        }
        return String.join(" ", parts);
    }

    static String prefix(Option o, String optPrefix, String longPrefix, String sep, String argName) {
        String s = o.getOpt() == null ? "   " + longPrefix + o.getLongOpt()
                : optPrefix + o.getOpt() + (o.getLongOpt() != null ? "," + longPrefix + o.getLongOpt() : "");
        if (o.hasArg()) {
            if ("".equals(o.getArgName())) s += " ";
            else s += (o.getLongOpt() != null ? sep : " ") + "<" + (o.getArgName() != null ? o.getArgName() : argName) + ">";
        }
        return s;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String check(String entry, Object[] a, Object r, Throwable t) {
        String m = entry.substring(P.length(), entry.indexOf('('));
        Object want;
        try {
            switch (m) {
                case "Wrap.wrap": want = wrap((String) a[0], (Integer) a[1], (Integer) a[2], (String) a[3]); break;
                case "Wrap.wrapPos": want = pos((String) a[0], (Integer) a[1], (Integer) a[2]); break;
                case "Wrap.pad": want = spaces((Integer) a[0]); break;
                case "Wrap.rtrim": want = a[0] == null || ((String) a[0]).isEmpty() ? a[0] : rtrim((String) a[0]); break;
                case "Usage.items": want = items((Options) a[0], (Comparator<Option>) a[1], (String) a[2], (String) a[3]); break;
                case "Usage.group": want = group((OptionGroup) a[0], (Comparator<Option>) a[1], (String) a[2], (String) a[3]); break;
                case "Table.prefix": want = prefix((Option) a[0], (String) a[1], (String) a[2], (String) a[3], (String) a[4]); break;
                default: return "no contract for " + entry;
            }
        } catch (RuntimeException x) {
            if (t == null) return "expected " + x.getClass().getName() + ", got " + Show.of(r);
            return t.getClass() == x.getClass() ? null : "expected " + x.getClass().getName() + ", got " + t;
        }
        if (t != null) return "threw " + t;
        return java.util.Objects.equals(want, r) ? null : "expected " + Show.of(want) + ", got " + Show.of(r);
    }
}
