package examples.math3.w11;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import architect.harness.Oracle;

/**
 * Executable mirror of N24's contract (contracts/Tally.lean), independent of the witness: the
 * map is read as its keys in order with their counts; a key compares with the table when it
 * is of the keys' class (the tables here hold keys of one class, in natural or reverse
 * order). add raises the count in Java's long arithmetic, or returns false and changes
 * nothing; count, total, upTo and modes read the table and change nothing. A null map or key
 * is outside the precondition.
 *
 * Objects: "m:t1;t2;..." a TreeMap in natural order, "mr:..." one in reverse order, with the
 * tokens of FreqOracle (J, C, S, D, G, optionally *count).
 */
public final class TallyOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.Tally.";

    private List<Object> keys;
    private List<Long> counts;
    private boolean rev;

    @Override
    public Object object(String name) {
        boolean r = name.startsWith("mr:");
        if (!r && !name.startsWith("m:")) return null;
        TreeMap<Object, Long> m = r ? new TreeMap<Object, Long>(Collections.reverseOrder()) : new TreeMap<Object, Long>();
        String body = name.substring(r ? 3 : 2);
        if (!body.isEmpty()) {
            for (String t : body.split(";")) {
                int star = t.lastIndexOf('*');
                long c = star < 0 ? 1 : Long.parseLong(t.substring(star + 1));
                m.put(key(star < 0 ? t : t.substring(0, star)), c);
            }
        }
        return m;
    }

    static Object key(String t) {
        String s = t.substring(1);
        switch (t.charAt(0)) {
            case 'J': return Long.valueOf(s);
            case 'C': return Character.valueOf(s.charAt(0));
            case 'S': return s;
            case 'D': return Double.valueOf(s);
            case 'G': return new BigInteger(s);
            default: throw new IllegalArgumentException("token " + t);
        }
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        if (a[0] == null || (a.length > 1 && a[1] == null)) return false;
        @SuppressWarnings("unchecked")
        SortedMap<Object, Long> m = (SortedMap<Object, Long>) a[0];
        rev = m.comparator() != null;
        keys = new ArrayList<>();
        counts = new ArrayList<>();
        for (Map.Entry<Object, Long> e : m.entrySet()) {
            keys.add(e.getKey());
            counts.add(e.getValue());
        }
        return true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    Integer compare(Object x, Object y) {
        if (x.getClass() != y.getClass()) return null;
        int c = ((Comparable) x).compareTo(y);
        return rev ? -c : c;
    }

    boolean comparable(Object v) {
        for (Object k : keys) if (compare(v, k) == null) return false;
        return true;
    }

    String unchanged(Object map) {
        return table(map, keys, counts);
    }

    @SuppressWarnings("unchecked")
    static String table(Object map, List<Object> ks, List<Long> cs) {
        List<Object> k = new ArrayList<>();
        List<Long> c = new ArrayList<>();
        for (Map.Entry<Object, Long> e : ((SortedMap<Object, Long>) map).entrySet()) {
            k.add(e.getKey());
            c.add(e.getValue());
        }
        return k.equals(ks) && c.equals(cs) ? null : "the map: expected " + ks + " x " + cs + ", got " + k + " x " + c;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        if (thrown != null) return "threw " + thrown;
        String name = entry.substring(P.length(), entry.indexOf('('));
        switch (name) {
            case "add": {
                Object v = a[1];
                long inc = (Long) a[2];
                if (!comparable(v)) {
                    if (!Boolean.FALSE.equals(result)) return "expected false, got " + result;
                    return unchanged(a[0]);
                }
                if (!Boolean.TRUE.equals(result)) return "expected true, got " + result;
                List<Object> ks = new ArrayList<>(keys);
                List<Long> cs = new ArrayList<>(counts);
                int i = 0;
                while (i < ks.size() && compare(ks.get(i), v) < 0) i++;
                if (i < ks.size() && compare(ks.get(i), v) == 0) {
                    cs.set(i, cs.get(i) + inc);       // Java's long addition
                } else {
                    ks.add(i, v);
                    cs.add(i, inc);
                }
                return table(a[0], ks, cs);
            }
            case "count":
            case "upTo": {
                Object v = a[1];
                long w = 0;
                if (comparable(v)) {
                    for (int i = 0; i < keys.size(); i++) {
                        int c = compare(keys.get(i), v);
                        if (c == 0 || (name.equals("upTo") && c < 0)) w += counts.get(i);
                    }
                }
                String r = unchanged(a[0]);
                if (r != null) return r;
                return Long.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
            }
            case "total": {
                long w = 0;
                for (long c : counts) w += c;
                String r = unchanged(a[0]);
                if (r != null) return r;
                return Long.valueOf(w).equals(result) ? null : "expected " + w + ", got " + result;
            }
            case "modes": {
                long top = 0;
                for (long c : counts) if (c > top) top = c;
                List<Object> w = new ArrayList<>();
                for (int i = 0; i < keys.size(); i++) if (counts.get(i) == top) w.add(keys.get(i));
                String r = unchanged(a[0]);
                if (r != null) return r;
                if (result == a[0]) return "returned the map";
                return result instanceof List && w.equals(result) ? null : "expected " + w + ", got " + result;
            }
            default:
                return "no contract for " + entry;
        }
    }
}
