package examples.cli.n0;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

import architect.harness.Oracle;

/**
 * Executable mirror of N1's and N2's contracts (contracts/Names.lean, contracts/Patterns.lean),
 * independent of the witnesses. Names: valid is the name rule, strip drops at most two leading
 * hyphens, matching is [n] for a name in the collection and otherwise the names starting with
 * n in iteration order, and leaves the collection as it was; a null collection, a null name or
 * a null element is outside the precondition. Patterns: the code table and '!'.
 *
 * Objects: "k:a;b;c" a LinkedHashSet of those names (as the key set of a LinkedHashMap
 * iterates), "k:" an empty one.
 */
public final class ModelOracle implements Oracle {
    static final String P = "org.apache.commons.cli.";
    private List<String> before;

    @Override
    public Object object(String name) {
        if (!name.startsWith("k:")) return null;
        LinkedHashSet<String> s = new LinkedHashSet<>();
        if (name.length() > 2) for (String x : name.substring(2).split(";", -1)) s.add(x);
        return s;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.equals(P + "Names.matching(Ljava/util/Collection;Ljava/lang/String;)Ljava/util/List;")) {
            if (a[0] == null || a[1] == null) return false;
            for (Object x : (Collection<?>) a[0]) if (x == null) return false;
            before = new ArrayList<>();
            for (Object x : (Collection<?>) a[0]) before.add((String) x);
        }
        return true;
    }

    static boolean valid(String s) {
        if (s == null) return true;
        if (s.length() == 1) {
            char c = s.charAt(0);
            return Character.isJavaIdentifierPart(c) || c == '?' || c == '@';
        }
        for (int i = 0; i < s.length(); i++) if (!Character.isJavaIdentifierPart(s.charAt(i))) return false;
        return true;
    }

    static String strip(String s) {
        if (s == null) return null;
        int n = 0;
        while (n < 2 && n < s.length() && s.charAt(n) == '-') n++;
        return s.substring(n);
    }

    static Class<?> code(char c) {
        String t = "@:%+#<>*/";
        Class<?>[] k = {Object.class, String.class, Number.class, Class.class, java.util.Date.class,
            java.io.FileInputStream.class, java.io.File.class, java.io.File[].class, java.net.URL.class};
        int i = t.indexOf(c);
        return i < 0 ? null : k[i];
    }

    @Override
    public String check(String entry, Object[] a, Object r, Throwable t) {
        if (t != null) return "threw " + t;
        String m = entry.substring(P.length(), entry.indexOf('('));
        Object want;
        switch (m) {
            case "Names.valid": want = valid((String) a[0]); break;
            case "Names.strip": want = strip((String) a[0]); break;
            case "Names.matching": {
                String n = (String) a[1];
                List<String> l = new ArrayList<>();
                if (before.contains(n)) l.add(n);
                else for (String x : before) if (x.startsWith(n)) l.add(x);
                List<String> now = new ArrayList<>();
                for (Object x : (Collection<?>) a[0]) now.add((String) x);
                if (!now.equals(before)) return "the collection changed: " + now;
                if (!(r instanceof List)) return "not a list: " + r;
                want = l;
                return l.equals(new ArrayList<>((List<?>) r)) ? null : "expected " + l + ", got " + r;
            }
            case "Patterns.valueClass": want = code((Character) a[0]); break;
            case "Patterns.isCode": want = code((Character) a[0]) != null || (Character) a[0] == '!'; break;
            default: return "no contract for " + entry;
        }
        return java.util.Objects.equals(want, r) ? null : "expected " + want + ", got " + r;
    }
}
