package examples.math3.w11;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import architect.harness.Oracle;
import org.apache.commons.math3.stat.Frequency;

/**
 * Executable mirror of the root statements R88-R94 (wave W11, statements/*.lean): Frequency
 * as a table of keys in its comparator's order with a long count each. The table is read
 * directly from the object (its private map, by reflection), independently of the entries.
 * Keys are normalized as the Javadoc says: an Integer, int or long is the Long of that value,
 * a char the Character. A key is comparable with the table when it compares with every key
 * (with the natural order, or Collections.reverseOrder()).
 *
 * Pinned: the table after addValue, incrementValue, clear and merge (MathIllegalArgumentException
 * and no change for a key that is not comparable; NullArgumentException for a null Frequency),
 * getCount and getUniqueCount on any table, and on a table whose counts are all positive and
 * whose sum fits in a long: getSumFreq, getPct and getCumPct (NaN on an empty table),
 * getCumFreq (the counts of the keys at or before v; 0 when v is not comparable), getMode (the
 * keys of the largest count, in order). Every other argument is left as it was.
 *
 * Left open (FREE): a null key, a key of a class other than Long, Integer, Character, String,
 * Double and BigInteger (Short, Byte, Float, ...), a count or sum past the long range, the queries other than
 * getCount and getUniqueCount on a table holding a zero or negative count (getMode: only the
 * counts must be positive, the sum may pass the long range) (incrementValue
 * accepts any increment; the Javadoc speaks of frequencies), the receiver after a merge that
 * throws, and every exception message.
 *
 * Objects: "f:t1;t2;..." a Frequency in natural order, "fr:..." one in reverse order; a token is
 * J<long>, C<char>, S<string>, D<double> or G<bigint>, optionally followed by *<count> (1 if
 * absent), put into the table as given. "f:" is an empty table.
 */
public final class FreqOracle implements Oracle {
    static final String P = "org.apache.commons.math3.stat.Frequency.";
    static final String X = "org.apache.commons.math3.exception.";
    static final String MIAE = X + "MathIllegalArgumentException", NULLX = X + "NullArgumentException";

    /** A table as read: keys in order, their counts, and the comparator (null: natural). */
    static final class Table {
        final List<Object> keys = new ArrayList<>();
        final List<Long> counts = new ArrayList<>();
        Comparator<Object> cmp;
    }

    private Table[] before;

    @Override
    public Object object(String name) {
        boolean rev = name.startsWith("fr:");
        if (!rev && !name.startsWith("f:")) return null;
        Frequency f = rev ? new Frequency(Collections.reverseOrder()) : new Frequency();
        SortedMap<Object, Long> m = map(f);
        String body = name.substring(rev ? 3 : 2);
        if (!body.isEmpty()) {
            for (String t : body.split(";")) {
                int star = t.lastIndexOf('*');
                long c = star < 0 ? 1 : Long.parseLong(t.substring(star + 1));
                m.put(key(star < 0 ? t : t.substring(0, star)), c);
            }
        }
        return f;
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

    @SuppressWarnings("unchecked")
    static SortedMap<Object, Long> map(Frequency f) {
        try {
            Field fld = Frequency.class.getDeclaredField("freqTable");
            fld.setAccessible(true);
            return (SortedMap<Object, Long>) fld.get(f);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    static Table read(Frequency f) {
        Table t = new Table();
        SortedMap<Object, Long> m = map(f);
        t.cmp = (Comparator<Object>) m.comparator();
        for (Map.Entry<Object, Long> e : m.entrySet()) {
            t.keys.add(e.getKey());
            t.counts.add(e.getValue());
        }
        return t;
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        before = new Table[a.length];
        for (int i = 0; i < a.length; i++) if (a[i] instanceof Frequency) before[i] = read((Frequency) a[i]);
        return true;
    }

    /** compare(x, y) under the table's order; null when they are not comparable. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static Integer compare(Comparator<Object> cmp, Object x, Object y) {
        if (x.getClass() != y.getClass()) return null;   // the keys here compare only within one class
        int c = ((Comparable) x).compareTo(y);
        return cmp == null ? c : -c;
    }

    static boolean comparable(Table t, Object v) {
        for (Object k : t.keys) if (compare(t.cmp, v, k) == null) return false;
        return true;
    }

    static int find(Table t, Object v) {
        for (int i = 0; i < t.keys.size(); i++) if (compare(t.cmp, v, t.keys.get(i)) == 0) return i;
        return -1;
    }

    /** A key of the classes the roots cover. */
    static boolean covered(Object v) {
        return v instanceof Long || v instanceof Integer || v instanceof Character || v instanceof String
            || v instanceof Double || v instanceof BigInteger;
    }

    static Object norm(Object v) {
        return v instanceof Integer ? Long.valueOf(((Integer) v).longValue()) : v;
    }

    /** The sum of the counts, or null when one is not positive or the sum leaves the long range. */
    static Long positiveSum(Table t) {
        BigInteger s = BigInteger.ZERO;
        for (long c : t.counts) {
            if (c <= 0) return null;
            s = s.add(BigInteger.valueOf(c));
        }
        return s.bitLength() < 64 ? s.longValue() : null;
    }

    /** t with v's count raised by inc (v inserted in order when absent); null on a long overflow. */
    static Table plus(Table t, Object v, long inc) {
        Table r = new Table();
        r.cmp = t.cmp;
        r.keys.addAll(t.keys);
        r.counts.addAll(t.counts);
        int i = find(t, v);
        if (i >= 0) {
            BigInteger s = BigInteger.valueOf(t.counts.get(i)).add(BigInteger.valueOf(inc));
            if (s.bitLength() >= 64) return null;
            r.counts.set(i, s.longValue());
            return r;
        }
        int at = 0;
        while (at < t.keys.size() && compare(t.cmp, t.keys.get(at), v) < 0) at++;
        r.keys.add(at, v);
        r.counts.add(at, inc);
        return r;
    }

    /** t's keys with every count 0 (for the comparability of a merge's keys). */
    static Table plus0(Table t) {
        Table r = new Table();
        r.cmp = t.cmp;
        r.keys.addAll(t.keys);
        for (int i = 0; i < t.keys.size(); i++) r.counts.add(0L);
        return r;
    }

    static String same(Table w, Frequency f, String what) {
        Table n = read(f);
        if (!n.keys.equals(w.keys) || !n.counts.equals(w.counts)) {
            return what + ": expected " + w.keys + " x " + w.counts + ", got " + n.keys + " x " + n.counts;
        }
        return null;
    }

    @Override
    public String check(String entry, Object[] a, Object result, Throwable thrown) {
        String m = entry.substring(P.length());
        String name = m.substring(0, m.indexOf('('));
        if (a[0] == null) return Oracle.FREE;
        Table t = before[0];
        Frequency self = (Frequency) a[0];
        // every argument other than the receiver is left as it was
        for (int i = 1; i < a.length; i++) {
            if (before[i] != null) {
                String r = same(before[i], (Frequency) a[i], "argument " + i);
                if (r != null) return r;
            }
        }
        switch (name) {
            case "addValue":
            case "incrementValue": {
                if (a[1] == null || !covered(a[1])) return Oracle.FREE;
                Object v = norm(a[1]);
                long inc = name.equals("addValue") ? 1 : (Long) a[2];
                if (!comparable(t, v)) {
                    String r = throwsExactly(thrown, MIAE);
                    return r != null ? r : same(t, self, "the table");
                }
                Table w = plus(t, v, inc);
                if (w == null) return Oracle.FREE;
                if (thrown != null) return "threw " + thrown;
                return same(w, self, "the table");
            }
            case "clear": {
                if (thrown != null) return "threw " + thrown;
                return same(new Table(), self, "the table");
            }
            case "merge": {
                if (a[1] == null) {
                    String r = throwsExactly(thrown, NULLX);
                    return r != null ? r : same(t, self, "the table");
                }
                Table o = before[1];
                // first the keys alone: a key that does not compare throws, whatever the counts
                Table keysOnly = plus0(t);
                for (int i = 0; i < o.keys.size(); i++) {
                    if (!comparable(keysOnly, o.keys.get(i))) return throwsExactly(thrown, MIAE);
                    keysOnly = plus(keysOnly, o.keys.get(i), 0);
                }
                Table w = t;
                for (int i = 0; i < o.keys.size(); i++) {
                    w = plus(w, o.keys.get(i), o.counts.get(i));
                    if (w == null) return Oracle.FREE;
                }
                if (thrown != null) return "threw " + thrown;
                return same(w, self, "the table");
            }
            default:
                break;
        }
        // the queries: the receiver is left as it was
        if (a.length > 1 && (a[1] == null || !covered(a[1]))) return Oracle.FREE;
        if (thrown != null) return "threw " + thrown;
        String kept = same(t, self, "the table");
        if (kept != null) return kept;
        if (name.equals("getUniqueCount")) return expect(t.keys.size(), result);
        if (name.equals("getCount")) {
            if (a[1] == null) return Oracle.FREE;
            Object v = norm(a[1]);
            int i = comparable(t, v) ? find(t, v) : -1;
            return expect(i < 0 ? 0L : t.counts.get(i), result);
        }
        boolean pct = name.equals("getPct") || name.equals("getCumPct");
        if (t.keys.isEmpty()) {
            if (name.equals("getMode")) return result instanceof List && ((List<?>) result).isEmpty() ? null : "expected [], got " + result;
            if (name.equals("getSumFreq") || name.equals("getCumFreq")) {
                if (a.length > 1 && a[1] == null) return Oracle.FREE;
                return expect(0L, result);
            }
            if (a[1] == null) return Oracle.FREE;
            return expect(Double.NaN, result);
        }
        if (name.equals("getMode")) {
            for (long c : t.counts) if (c <= 0) return Oracle.FREE;
        }
        Long sum = positiveSum(t);
        if (sum == null && !name.equals("getMode")) return Oracle.FREE;
        switch (name) {
            case "getSumFreq":
                return expect(sum, result);
            case "getMode": {
                long max = 0;
                for (long c : t.counts) max = Math.max(max, c);
                List<Object> w = new ArrayList<>();
                for (int i = 0; i < t.keys.size(); i++) if (t.counts.get(i) == max) w.add(t.keys.get(i));
                return result instanceof List && w.equals(result) ? null : "expected " + w + ", got " + result;
            }
            default:
                break;
        }
        if (a[1] == null) return Oracle.FREE;
        Object v = norm(a[1]);
        long n = 0;
        if (comparable(t, v)) {
            for (int i = 0; i < t.keys.size(); i++) {
                int c = compare(t.cmp, t.keys.get(i), v);
                if (name.endsWith("CumFreq") || name.endsWith("CumPct") ? c <= 0 : c == 0) n += t.counts.get(i);
            }
        }
        if (!pct) return expect(n, result);
        return expect((double) n / (double) sum, result);
    }

    static String expect(Object w, Object result) {
        if (w instanceof Double) {
            return result instanceof Double && Double.doubleToLongBits((Double) result) == Double.doubleToLongBits((Double) w)
                ? null : "expected " + w + ", got " + result;
        }
        return w.equals(result) ? null : "expected " + w + ", got " + result;
    }

    static String throwsExactly(Throwable t, String cls) {
        return t != null && t.getClass().getName().equals(cls) ? null : "expected " + cls + ", got " + (t == null ? "a result" : t.toString());
    }
}
