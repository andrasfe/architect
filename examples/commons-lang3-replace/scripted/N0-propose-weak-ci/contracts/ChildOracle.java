package org.apache.commons.lang3;

import architect.harness.Oracle;

/**
 * Executable mirror of the child contracts of this split (FindSpec for N1 and N2,
 * ReplaceSpec for N3), for checks on HotSpot. Untrusted; pinned by digest when frozen.
 * It provides one extra matcher, "alike" (digits match each other), so that the
 * higher-order ReplaceSpec is exercised with a matcher other than the two the old code has.
 */
public final class ChildOracle implements Oracle {
    static final String FIND = "org.apache.commons.lang3.Matcher.find(Ljava/lang/String;Ljava/lang/String;I)I";
    static final String REPLACE = "org.apache.commons.lang3.Replacer.replace(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILorg/apache/commons/lang3/Matcher;)Ljava/lang/String;";

    /** Policies: 0 case-sensitive, 1 the JDK's ignore-case, 2 digits alike. */
    static int policy(Object m) {
        if (m == Matcher.CASE_SENSITIVE) return 0;
        if (m == Matcher.IGNORE_CASE) return 1;
        if (m instanceof Alike) return 2;
        return -1;
    }

    static boolean at(int pol, String t, String p, int i) {
        if (i + p.length() > t.length()) return false;
        if (pol < 2) return t.regionMatches(pol == 1, i, p, 0, p.length());
        for (int j = 0; j < p.length(); j++) {
            char a = t.charAt(i + j), b = p.charAt(j);
            if (a != b && !(Character.isDigit(a) && Character.isDigit(b))) return false;
        }
        return true;
    }

    static int first(int pol, String t, String p, int from) {
        for (int i = from; i + p.length() <= t.length(); i++) if (at(pol, t, p, i)) return i;
        return -1;
    }

    /** A test matcher that satisfies FindSpec for the "digits alike" policy. */
    static final class Alike implements Matcher {
        @Override
        public int find(String text, String pattern, int from) {
            return first(2, text, pattern, from);
        }
    }

    @Override
    public Object object(String name) {
        return name.equals("alike") ? new Alike() : null;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (entry.equals(FIND)) {
            int pol = policy(a[0]);
            String t = (String) a[1], p = (String) a[2];
            int from = (Integer) a[3];
            return pol >= 0 && t != null && p != null && !p.isEmpty() && from >= 0 && from <= t.length();
        }
        if (entry.equals(REPLACE)) {
            String t = (String) a[0], p = (String) a[1], r = (String) a[2];
            int m = (Integer) a[3], pol = policy(a[4]);
            return pol >= 0 && t != null && p != null && r != null && !p.isEmpty() && m != 0 && first(pol, t, p, 0) >= 0;
        }
        return false;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (entry.equals(FIND)) {
            int pol = policy(a[0]);
            String t = (String) a[1], p = (String) a[2];
            int from = (Integer) a[3];
            if (pol < 0 || t == null || p == null || p.isEmpty() || from < 0 || from > t.length()) return PRE;
            if (thrown != null) return "threw " + thrown.getClass().getName();
            int want = first(pol, t, p, from);
            if (pol == 1) {   // N2's weaker contract: some match at or after from, -1 only if none
                int r = (Integer) result;
                if (want < 0) return r == -1 ? null : "expected -1";
                return r >= from && at(1, t, p, r) ? null : "expected a match at or after " + from;
            }
            return result.equals(want) ? null : "expected " + want;
        }
        if (entry.equals(REPLACE)) {
            String t = (String) a[0], p = (String) a[1], r = (String) a[2];
            int m = (Integer) a[3], pol = policy(a[4]);
            if (pol < 0 || t == null || p == null || r == null || p.isEmpty() || m == 0 || first(pol, t, p, 0) < 0) return PRE;
            if (thrown != null) return "threw " + thrown.getClass().getName();
            if (!(result instanceof String) || result == t || result == p || result == r) return "must return a new String";
            StringBuilder b = new StringBuilder();
            int i = 0;
            for (int done = 0; m < 0 || done < m; done++) {
                int j = first(pol, t, p, i);
                if (j < 0) break;
                b.append(t, i, j).append(r);
                i = j + p.length();
            }
            String want = b.append(t.substring(i)).toString();
            return want.equals(result) ? null : "expected \"" + want + "\"";
        }
        return "no contract for " + entry;
    }
}
