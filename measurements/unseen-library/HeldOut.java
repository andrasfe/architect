import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.apache.commons.csv.*;

/**
 * Held-out behaviour check: seeded random use of the published API of Commons CSV 1.4.
 * HeldOut SEED CASES OUT writes one line per case: what a caller sees, and exception classes.
 * The message texts of exceptions go to OUT.msg, compared separately. Written before either version existed.
 */
public final class HeldOut {
    enum Col { a, B, c, id, name }
    static Random r;
    static StringBuilder seen;
    static StringBuilder messages;

    interface Step { Object run() throws Exception; }

    static void see(final String name, final Step s) {
        seen.append(name).append('=');
        try {
            seen.append(show(s.run()));
        } catch (final Throwable t) {
            seen.append("!").append(t.getClass().getName());
            for (Throwable c = t.getCause(); c != null; c = c.getCause()) seen.append("<").append(c.getClass().getName());
            messages.append(name).append(':').append(String.valueOf(t.getMessage()).replaceAll("@[0-9a-f]+|heldout[0-9]+", "@")).append('|');
        }
        seen.append(';');
    }

    static String show(final Object o) {
        if (o == null) return "null";
        if (o instanceof Object[]) return "A" + show(Arrays.asList((Object[]) o));
        if (o instanceof Collection) {
            final StringBuilder b = new StringBuilder("[");
            for (final Object x : (Collection<?>) o) b.append(show(x)).append(',');
            return b.append(']').toString();
        }
        if (o instanceof Map) {
            final StringBuilder b = new StringBuilder("{");
            for (final Map.Entry<?, ?> e : new TreeMap<Object, Object>((Map<?, ?>) o).entrySet()) b.append(show(e.getKey())).append(':').append(show(e.getValue())).append(',');
            return b.append('}').toString();
        }
        final StringBuilder b = new StringBuilder("'");
        for (final char ch : String.valueOf(o).toCharArray()) {
            if (ch < 32 || ch > 126 || ch == '\\') b.append(String.format("\\u%04x", (int) ch)); else b.append(ch);
        }
        return b.append('\'').toString();
    }

    static <T> T pick(final T... xs) { return xs[r.nextInt(xs.length)]; }
    static boolean odds(final int n) { return r.nextInt(n) == 0; }

    static final Character[] MARKS = {'"', '\'', '#', '\\', ',', ';', '\t', '|', '!', '$', ' ', 'n', '\n', '\r', '\0', 'a'};

    /** One with...() call; a call that throws leaves the format as it was, and the exception is seen. */
    static CSVFormat with(final CSVFormat f) {
        final int k = r.nextInt(30);
        final Character c = odds(3) ? MARKS[r.nextInt(MARKS.length)] : MARKS[r.nextInt(10)];
        final boolean on = r.nextBoolean();
        final CSVFormat[] out = {f};
        final int m = r.nextInt(6);
        final String text = pick("", "NULL", "\\N", "a", " ", "\n", "x,y", "\"\"");
        see("w" + k, new Step() {
            public Object run() throws Exception {
                switch (k) {
                case 0: out[0] = f.withDelimiter(c); break;
                case 1: out[0] = f.withQuote(c); break;
                case 2: out[0] = f.withQuote((Character) null); break;
                case 3: out[0] = f.withQuote(c.charValue()); break;
                case 4: out[0] = f.withCommentMarker(c); break;
                case 5: out[0] = f.withCommentMarker((Character) null); break;
                case 6: out[0] = f.withCommentMarker(c.charValue()); break;
                case 7: out[0] = f.withEscape(c); break;
                case 8: out[0] = f.withEscape((Character) null); break;
                case 9: out[0] = f.withEscape(c.charValue()); break;
                case 10: out[0] = f.withQuoteMode(m < 4 ? QuoteMode.values()[m] : null); break;
                case 11: out[0] = f.withNullString(on ? text : null); break;
                case 12: out[0] = f.withRecordSeparator(on ? "\r\n" : text); break;
                case 13: out[0] = f.withRecordSeparator(c.charValue()); break;
                case 14: out[0] = f.withIgnoreEmptyLines(on); break;
                case 15: out[0] = f.withIgnoreEmptyLines(); break;
                case 16: out[0] = f.withIgnoreSurroundingSpaces(on); break;
                case 17: out[0] = f.withIgnoreSurroundingSpaces(); break;
                case 18: out[0] = f.withAllowMissingColumnNames(on); break;
                case 19: out[0] = f.withAllowMissingColumnNames(); break;
                case 20: out[0] = f.withSkipHeaderRecord(on); break;
                case 21: out[0] = f.withSkipHeaderRecord(); break;
                case 22: out[0] = f.withIgnoreHeaderCase(on); break;
                case 23: out[0] = f.withTrailingDelimiter(on); break;
                case 24: out[0] = f.withTrim(on); break;
                case 25: out[0] = f.withFirstRecordAsHeader(); break;
                case 26: out[0] = f.withHeader(Col.class); break;
                case 27: out[0] = f.withHeader(m == 0 ? null : m == 1 ? new String[0] : m == 2 ? new String[] {"a", "a"}
                        : m == 3 ? new String[] {"a", null, " "} : new String[] {"a", "B", "c"}); break;
                case 28: out[0] = f.withHeaderComments(m == 0 ? null : m == 1 ? new Object[] {"one", null, 3} : new Object[] {"two\nlines"}); break;
                default: out[0] = m == 0 ? f.withTrim() : m == 1 ? f.withTrailingDelimiter() : f.withIgnoreHeaderCase(); break;
                }
                return "ok";
            }
        });
        return out[0];
    }

    static CSVFormat format() {
        CSVFormat f = odds(8) ? CSVFormat.newFormat(pick(',', ';', '\t', 'x'))
                : CSVFormat.valueOf(pick("Default", "Excel", "InformixUnload", "InformixUnloadCsv", "MySQL", "RFC4180", "TDF"));
        for (int i = r.nextInt(5); i > 0; i--) f = with(f);
        return f;
    }

    static void seeFormat(final CSVFormat f) {
        see("fmt", new Step() { public Object run() { return f.toString(); } });
        see("get", new Step() { public Object run() {
            return Arrays.asList(f.getAllowMissingColumnNames(), f.getCommentMarker(), f.getDelimiter(), f.getEscapeCharacter(), f.getHeader(),
                    f.getHeaderComments(), f.getIgnoreEmptyLines(), f.getIgnoreHeaderCase(), f.getIgnoreSurroundingSpaces(), f.getNullString(),
                    f.getQuoteCharacter(), f.getQuoteMode(), f.getRecordSeparator(), f.getSkipHeaderRecord(), f.getTrailingDelimiter(), f.getTrim(),
                    f.isCommentMarkerSet(), f.isEscapeCharacterSet(), f.isNullStringSet(), f.isQuoteCharacterSet());
        } });
        see("ser", new Step() { public Object run() throws Exception { return copy(f).equals(f); } });
    }

    static Object copy(final Object o) throws Exception {
        final ByteArrayOutputStream b = new ByteArrayOutputStream();
        new ObjectOutputStream(b).writeObject(o);
        return new ObjectInputStream(new ByteArrayInputStream(b.toByteArray())).readObject();
    }

    static String text() {
        final StringBuilder b = new StringBuilder();
        if (odds(3)) b.append(pick("a,b,c\n", "id,name\r\n", "a,,c\n", "a,a\n", "A;B;C\n", "\"a\",\"B\"\n", "a, ,\n"));
        final String[] bits = {"a", "bc", "1", "-2.5", " ", "  ", ",", ",", ",", ";", "\t", "|", "\n", "\n", "\r\n", "\r", "\"", "\"", "\"\"", "\"x\"", "\"x,y\"",
            "\"p\nq\"", "'", "#", "#c\n", "\\", "\\n", "\\,", "\\\"", "\\N", "NULL", "\u00e9", "\u2028", "\0", "\b", "\f", "x", "!"};
        for (int i = r.nextInt(18); i > 0; i--) b.append(bits[r.nextInt(bits.length)]);
        return b.toString();
    }

    static Object value() {
        switch (r.nextInt(9)) {
        case 0: return null;
        case 1: return r.nextInt(100) - 50;
        case 2: return r.nextInt(100) / 8.0;
        case 3: return "";
        case 4: return new StringBuilder(text());
        case 5: return Col.B;
        default: return text();
        }
    }

    static void seeRecord(final CSVRecord x) {
        see("rec", new Step() { public Object run() {
            final List<Object> v = new ArrayList<Object>();
            for (final String s : x) v.add(s);
            return Arrays.asList(v, x.size(), x.getRecordNumber(), x.getCharacterPosition(), x.getComment(), x.hasComment(), x.isConsistent(), x.toString());
        } });
        see("map", new Step() { public Object run() { return x.toMap(); } });
        for (final String n : new String[] {"a", "A", "b", "name", null, " "}) {
            see("n", new Step() { public Object run() { return x.get(n); } });
            see("m", new Step() { public Object run() { return x.isMapped(n) + "/" + x.isSet(n); } });
        }
        final int i = r.nextInt(5) - 1;
        see("i", new Step() { public Object run() { return x.get(i); } });
        see("e", new Step() { public Object run() { return x.get(pick(Col.a, Col.B, Col.id)); } });
        if (odds(4)) see("ser", new Step() { public Object run() throws Exception { return ((CSVRecord) copy(x)).toString(); } });
    }

    /** A reader that hands out few characters at a time, and may fail. */
    static Reader reader(final String t) {
        final int step = 1 + r.nextInt(4), fail = odds(12) ? r.nextInt(20) : -1;
        if (odds(2)) return new StringReader(t);
        return new FilterReader(new StringReader(t)) {
            private int n;
            @Override public int read(final char[] c, final int o, final int l) throws IOException {
                if (++n == fail) throw new IOException("no more");
                return super.read(c, o, Math.min(l, step));
            }
        };
    }

    static void parse() {
        final CSVFormat f = format();
        final String t = text();
        final CSVParser[] p = new CSVParser[1];
        final int how = r.nextInt(6);
        see("open", new Step() { public Object run() throws Exception {
            if (how == 0) p[0] = CSVParser.parse(t, f);
            else if (how == 1) p[0] = new CSVParser(reader(t), f, 7, 3);
            else if (how == 2) {
                final Path file = Files.createTempFile("heldout", ".csv");
                try { Files.write(file, t.getBytes(StandardCharsets.UTF_8)); p[0] = CSVParser.parse(file.toFile(), StandardCharsets.UTF_8, f); p[0].getHeaderMap(); }
                finally { file.toFile().delete(); }
            } else if (how == 3) p[0] = new CSVParser(reader(t), f);
            else p[0] = f.parse(reader(t));
            return "ok";
        } });
        final CSVParser q = p[0];
        if (q == null) return;
        see("head", new Step() { public Object run() { return q.getHeaderMap(); } });
        if (odds(2)) {
            see("all", new Step() { public Object run() throws Exception {
                final List<CSVRecord> l = q.getRecords();
                for (final CSVRecord x : l) seeRecord(x);
                return l.size();
            } });
        } else {
            final Iterator<CSVRecord>[] it = new Iterator[1];
            see("it", new Step() { public Object run() { it[0] = q.iterator(); return "ok"; } });
            for (int i = 0; i < 7 && it[0] != null; i++) {
                final int k = r.nextInt(12);
                see("s", new Step() { public Object run() throws Exception {
                    if (k == 0) { q.close(); return "closed"; }
                    if (k == 1) { it[0].remove(); return "removed"; }
                    if (k == 2) { it[0] = q.iterator(); return "again"; }
                    if (k == 3) return q.getRecords().size();
                    if (k < 7) return it[0].hasNext();
                    final CSVRecord x = it[0].next();
                    if (x != null) seeRecord(x);
                    return x == null ? "none" : "next";
                } });
                see("at", new Step() { public Object run() { return q.getCurrentLineNumber() + "/" + q.getRecordNumber() + "/" + q.isClosed(); } });
            }
        }
        see("end", new Step() { public Object run() throws Exception {
            final String at = q.getCurrentLineNumber() + "/" + q.getRecordNumber();
            q.close(); q.close();
            return at + q.isClosed() + q.iterator().hasNext();
        } });
    }

    /** A result set with the given rows: just what a reader of columns by number and label needs. */
    static java.sql.ResultSet rows(final Object[][] rows) {
        final int[] at = {-1};
        final Object meta = java.lang.reflect.Proxy.newProxyInstance(HeldOut.class.getClassLoader(), new Class<?>[] {java.sql.ResultSetMetaData.class},
                new java.lang.reflect.InvocationHandler() {
                    public Object invoke(final Object o, final java.lang.reflect.Method m, final Object[] a) throws Throwable {
                        if (m.getName().equals("getColumnCount")) return 3;
                        if (m.getName().equals("getColumnLabel")) return "L" + a[0];
                        if (m.getName().equals("getColumnName")) return "N" + a[0];
                        throw new java.sql.SQLException(m.getName());
                    }
                });
        return (java.sql.ResultSet) java.lang.reflect.Proxy.newProxyInstance(HeldOut.class.getClassLoader(), new Class<?>[] {java.sql.ResultSet.class},
                new java.lang.reflect.InvocationHandler() {
                    public Object invoke(final Object o, final java.lang.reflect.Method m, final Object[] a) throws Throwable {
                        if (m.getName().equals("getMetaData")) return meta;
                        if (m.getName().equals("next")) return ++at[0] < rows.length;
                        if (m.getName().equals("getObject")) return rows[at[0]][(Integer) a[0] - 1];
                        if (m.getName().equals("getString")) return rows[at[0]][(Integer) a[0] - 1] == null ? null : String.valueOf(rows[at[0]][(Integer) a[0] - 1]);
                        throw new java.sql.SQLException(m.getName());
                    }
                });
    }

    static void print() {
        final CSVFormat f = format();
        final StringBuilder out = new StringBuilder();
        final CSVPrinter[] p = new CSVPrinter[1];
        see("open", new Step() { public Object run() throws Exception { p[0] = odds(3) ? f.print(out) : new CSVPrinter(out, f); return "ok"; } });
        for (int i = r.nextInt(7); i > 0 && p[0] != null; i--) {
            final int k = r.nextInt(10);
            see("p" + k, new Step() { public Object run() throws Exception {
                final Object[] v = new Object[r.nextInt(4)];
                for (int j = 0; j < v.length; j++) v[j] = value();
                switch (k) {
                case 0: p[0].print(value()); break;
                case 1: p[0].println(); break;
                case 2: p[0].printComment(text()); break;
                case 3: p[0].printRecord(Arrays.asList(v)); break;
                case 4: p[0].printRecords(Arrays.asList(Arrays.asList(v), new Object[] {"q", null}, "single", value())); break;
                case 5: p[0].printRecords(new Object[] {v, Arrays.asList(v), 4}); break;
                case 6: p[0].flush(); break;
                case 7: p[0].printRecords((Object[]) v); break;
                case 8: p[0].printRecords(rows(new Object[][] {{value(), value(), value()}, {null, 1, "z"}})); break;
                default: p[0].printRecord(v); break;
                }
                return out.length();
            } });
        }
        if (p[0] != null) see("close", new Step() { public Object run() throws Exception { final boolean same = p[0].getOut() == out; p[0].close(); return same; } });
        see("out", new Step() { public Object run() { return out; } });
        final StringBuilder o2 = new StringBuilder();
        see("direct", new Step() { public Object run() throws Exception {
            f.print(value(), o2, true); f.print(value(), o2, false); f.println(o2); f.printRecord(o2, value(), value()); return "ok";
        } });
        see("o2", new Step() { public Object run() { return o2; } });
        see("format", new Step() { public Object run() { return f.format(value(), value(), value()); } });
    }

    static void model() {
        final CSVFormat f = format(), g = odds(3) ? f : format();
        seeFormat(f);
        see("eq", new Step() { public Object run() { return f.equals(g) + "/" + g.equals(f) + "/" + f.equals(null) + "/" + (!f.equals(g) || f.hashCode() == g.hashCode()); } });
        see("hash", new Step() { public Object run() { return f.getQuoteMode() == null ? f.hashCode() : "enum"; } });
        see("header", new Step() { public Object run() { final String[] h = f.getHeader(); if (h != null && h.length > 0) h[0] = "changed"; return f.getHeader(); } });
        see("sql", new Step() { public Object run() throws Exception {
            return Arrays.asList(f.withHeader(rows(new Object[0][])).getHeader(), f.withHeader(rows(new Object[0][]).getMetaData()).getHeader(),
                    f.withHeader((java.sql.ResultSet) null).getHeader());
        } });
        see("null", new Step() { public Object run() throws Exception { return odds(2) ? f.parse(null) : CSVParser.parse((String) null, f); } });
        see("nullOut", new Step() { public Object run() throws Exception { return odds(2) ? f.print(null) : new CSVPrinter(new StringBuilder(), null); } });
    }

    public static void main(final String[] a) throws Exception {
        final long seed = Long.parseLong(a[0]);
        try (PrintWriter w = new PrintWriter(a[2], "UTF-8"); PrintWriter m = new PrintWriter(a[2] + ".msg", "UTF-8")) {
            for (int i = 0; i < Integer.parseInt(a[1]); i++) {
                r = new Random(seed * 1000003 + i);
                seen = new StringBuilder();
                messages = new StringBuilder();
                final int k = i % 5;
                if (k < 2) parse(); else if (k < 4) print(); else model();
                w.println(i + "\t" + k + "\t" + seen);
                m.println(i + "\t" + show(messages));
            }
        }
    }
}
