package org.apache.commons.math3.stat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

/**
 * N24: the arithmetic of a frequency table, a sorted map from keys to long counts. Raising a
 * count, reading one, the total, the counts up to a key, the keys of the largest count. A key
 * that does not compare with the table's keys counts as absent and is not added. Counts add
 * in Java's long arithmetic. No state of its own.
 */
final class Tally {
    private Tally() {
    }

    /** Raises k's count by inc (k inserted when absent) and returns true; false, with the
     *  table unchanged, when k does not compare with its keys. */
    static boolean add(SortedMap<Comparable<?>, Long> m, Comparable<?> k, long inc) {
        final Long c;
        try {
            c = m.get(k);
        } catch (ClassCastException ex) {
            return false;
        }
        m.put(k, Long.valueOf(c == null ? inc : c.longValue() + inc));
        return true;
    }

    /** k's count; 0 when k is absent or does not compare with the keys. */
    static long count(SortedMap<Comparable<?>, Long> m, Object k) {
        try {
            final Long c = m.get(k);
            return c == null ? 0 : c.longValue();
        } catch (ClassCastException ex) {
            return 0;
        }
    }

    /** The sum of the counts. */
    static long total(SortedMap<Comparable<?>, Long> m) {
        long s = 0;
        for (Long c : m.values()) {
            s += c.longValue();
        }
        return s;
    }

    /** The sum of the counts of the keys at or before k in the table's order; 0 when k does
     *  not compare with the keys. */
    static long upTo(SortedMap<Comparable<?>, Long> m, Comparable<?> k) {
        final Long own;
        try {
            own = m.get(k);
        } catch (ClassCastException ex) {
            return 0;
        }
        long s = own == null ? 0 : own.longValue();
        for (Long c : m.headMap(k).values()) {
            s += c.longValue();
        }
        return s;
    }

    /** The keys whose count equals the largest count (or 0, if every count is below 0), in order. */
    static List<Comparable<?>> modes(SortedMap<Comparable<?>, Long> m) {
        long top = 0;
        for (Long c : m.values()) {
            top = Math.max(top, c.longValue());
        }
        final List<Comparable<?>> out = new ArrayList<Comparable<?>>();
        for (Map.Entry<Comparable<?>, Long> e : m.entrySet()) {
            if (e.getValue().longValue() == top) {
                out.add(e.getKey());
            }
        }
        return out;
    }
}
