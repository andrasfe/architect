package examples.lang3;

import architect.harness.Oracle;

/**
 * Executable mirror of the root statements R1–R6 (statements/*.lean), for checks on HotSpot.
 * Untrusted, and pinned by digest next to the statements. It uses only the JDK: the
 * case-insensitive match is String.regionMatches(true, ...), as in the statements (E8).
 */
public final class RootOracle implements Oracle {
    static final String P = "org.apache.commons.lang3.StringUtils.";
    static final String S3 = "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;";
    static final String S4 = "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;";

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        boolean ci;
        int m;
        if (entry.equals(P + "replace" + S4)) { ci = false; m = (Integer) a[3]; }
        else if (entry.equals(P + "replace" + S3)) { ci = false; m = -1; }
        else if (entry.equals(P + "replaceIgnoreCase" + S4)) { ci = true; m = (Integer) a[3]; }
        else if (entry.equals(P + "replaceIgnoreCase" + S3)) { ci = true; m = -1; }
        else if (entry.equals(P + "replaceOnce" + S3)) { ci = false; m = 1; }
        else if (entry.equals(P + "replaceOnceIgnoreCase" + S3)) { ci = true; m = 1; }
        else return "no root statement for " + entry;
        String t = (String) a[0], p = (String) a[1], r = (String) a[2];
        if (thrown != null) return "threw " + thrown.getClass().getName();
        if (t == null) return result == null ? null : "null text must give null";
        if (noop(ci, t, p, r, m)) return result == t ? null : "no-op must return the same reference (E5)";
        if (!(result instanceof String)) return "must return a String";
        if (result == t || result == p || result == r) return "replaced result must be a new object";
        String want = rep(ci, t, p, r, m);
        return want.equals(result) ? null : "expected \"" + want + "\"";
    }

    static boolean noop(boolean ci, String t, String p, String r, int m) {
        return t.isEmpty() || p == null || p.isEmpty() || r == null || m == 0 || firstMatch(ci, t, p, 0) < 0;
    }

    static int firstMatch(boolean ci, String t, String p, int from) {
        for (int i = from; i + p.length() <= t.length(); i++) {
            if (t.regionMatches(ci, i, p, 0, p.length())) return i;
        }
        return -1;
    }

    static String rep(boolean ci, String t, String p, String r, int m) {
        StringBuilder b = new StringBuilder();
        int i = 0;
        for (int done = 0; m < 0 || done < m; done++) {
            int j = firstMatch(ci, t, p, i);
            if (j < 0) break;
            b.append(t, i, j).append(r);
            i = j + p.length();
        }
        return b.append(t.substring(i)).toString();
    }
}
