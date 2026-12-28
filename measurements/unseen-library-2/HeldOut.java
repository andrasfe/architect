import com.eclipsesource.json.*;
import java.io.*;
import java.util.*;

/**
 * Held-out behaviour check: seeded random use of the published API of minimal-json 0.9.5.
 * HeldOut SEED CASES OUT writes one line per case: what a caller sees, and exception classes.
 * The message texts of exceptions, and how output is cut into write calls, go to OUT.msg, compared
 * separately. Written before any re-designed version existed.
 */
public final class HeldOut {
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
            if (t instanceof ParseException) {
                final ParseException p = (ParseException) t;
                seen.append('@').append(p.getOffset()).append('/').append(p.getLine()).append('/').append(p.getColumn()).append('/').append(p.getLocation());
            }
            messages.append(name).append(':').append(t.getMessage()).append('|');
        }
        seen.append(';');
    }

    static String show(final Object o) {
        if (o == null) return "null";
        if (o instanceof JsonValue) return "J" + show(((JsonValue) o).toString());
        if (o instanceof Collection) {
            final StringBuilder b = new StringBuilder("[");
            for (final Object x : (Collection<?>) o) b.append(show(x)).append(',');
            return b.append(']').toString();
        }
        final StringBuilder b = new StringBuilder("'");
        for (final char ch : String.valueOf(o).toCharArray()) {
            if (ch < 32 || ch > 126 || ch == '\\') b.append(String.format("\\u%04x", (int) ch)); else b.append(ch);
        }
        return b.append('\'').toString();
    }

    @SafeVarargs static <T> T pick(final T... xs) { return xs[r.nextInt(xs.length)]; }
    static boolean odds(final int n) { return r.nextInt(n) == 0; }

    // ------------------------------------------------------------------ material

    static String string() {
        if (odds(12)) return "";
        final StringBuilder b = new StringBuilder();
        for (int n = odds(15) ? 100 + r.nextInt(200) : 1 + r.nextInt(8); n > 0; n--) {
            if (odds(4)) b.append(pick("\"", "\\", "\n", "\r", "\t", "\b", "\f", "\0", "\u001f", "\u2027", "\u2028", "\u2029", "\u202a", "/", "'", " ", "!", "#", "[", "]", "\u007f", "\u00e9", "\ud83d\ude00", "\ud800"));
            else b.append((char) ('a' + r.nextInt(6)));
        }
        return b.toString();
    }

    // "Aa" and "BB" share a hash; one-letter names 32 apart share a slot of a 32-slot table
    static String name() { return odds(3) ? string() : pick("a", "b", "c", "A", "!", "Aa", "BB", "AaAa", "BBBB", "AaBB", "x1", "x2", "x3"); }

    static JsonValue leaf() {
        switch (r.nextInt(9)) {
            case 0: return Json.NULL;
            case 1: return Json.TRUE;
            case 2: return Json.FALSE;
            case 3: return Json.value(pick(0, 1, -1, 42, Integer.MAX_VALUE, Integer.MIN_VALUE));
            case 4: return Json.value(pick(0L, -7L, 1L << 40, Long.MIN_VALUE));
            case 5: return Json.value(pick(0f, 1.5f, -0f, 1e10f, 23f, Float.MIN_VALUE));
            case 6: return Json.value(pick(0d, -0d, 3.25, 1e100, 100d, 1e-7, 12345678.0));
            case 7: return Json.parse(pick("1.0", "1e2", "-0", "2147483648", "9223372036854775808", "1E+400", "0.1", "12"));
            default: return Json.value(string());
        }
    }

    static JsonValue tree(final int depth) {
        if (depth == 0 || odds(3)) return leaf();
        if (odds(2)) {
            final JsonArray a = new JsonArray();
            for (int n = r.nextInt(4); n > 0; n--) a.add(tree(depth - 1));
            return a;
        }
        final JsonObject o = new JsonObject();
        for (int n = r.nextInt(4); n > 0; n--) o.add(name(), tree(depth - 1));
        return o;
    }

    static String ws() { return odds(2) ? "" : pick(" ", "\n", "\t", "\r\n", "  \n ", odds(10) ? "\u00a0" : " "); }

    static String text(final int depth) {
        final StringBuilder b = new StringBuilder(ws());
        switch (depth == 0 ? r.nextInt(5) : r.nextInt(9)) {
            case 0: b.append(pick("null", "true", "false")); break;
            case 1: b.append(pick("0", "-0", "1", "-12", "10.25", "1e5", "1E-5", "2.5e+3", "123456789012", "0.0")); break;
            case 2: b.append(show2(string())); break;
            case 3: b.append(pick("\"\\u0041\"", "\"\\uD83D\\ude00x\"", "\"a\\/b\\b\\f\\n\\r\\t\\\\\\\"\"", "\"\"")); break;
            case 4: b.append(r.nextInt()); break;
            case 5: case 6: {
                b.append('[');
                for (int i = 0, n = r.nextInt(4); i < n; i++) { if (i > 0) b.append(','); b.append(text(depth - 1)); }
                b.append(odds(6) ? ws() : "").append(']'); break;
            }
            default: {
                b.append('{');
                for (int i = 0, n = r.nextInt(4); i < n; i++) { if (i > 0) b.append(','); b.append(ws()).append(show2(name())).append(ws()).append(':').append(text(depth - 1)); }
                b.append(ws()).append('}');
            }
        }
        return b.append(ws()).toString();
    }

    static String show2(final String s) {
        final StringBuilder b = new StringBuilder("\"");
        for (final char c : s.toCharArray()) {
            if (c < 32 || c == '"' || c == '\\' || odds(12)) b.append(String.format(odds(2) ? "\\u%04x" : "\\u%04X", (int) c)); else b.append(c);
        }
        return b.append('"').toString();
    }

    static String broken(final String s) {
        final StringBuilder b = new StringBuilder(s);
        for (int n = 1 + r.nextInt(2); n > 0; n--) {
            final int at = r.nextInt(b.length() + 1);
            switch (r.nextInt(4)) {
                case 0: b.setLength(at); break;
                case 1: if (at < b.length()) b.deleteCharAt(at); break;
                case 2: b.insert(at, pick(",", ":", "[", "]", "{", "}", "\"", "\\", "-", ".", "e", "0", "x", "\n", "\t", "nul", "tru", "fals", "\\u12", "\\x", "+", "\u0001", "01", "/")); break;
                default: if (at < b.length()) b.setCharAt(at, "0aeE.+-,:[]{}\"\\ntfu \n".charAt(r.nextInt(21))); break;
            }
        }
        return b.toString();
    }

    static String input() {
        if (odds(150)) { final int n = pick(999, 1000, 1001, 1002); final String o = pick("[", "{\"a\":", "[{\"b\":"); final StringBuilder b = new StringBuilder(); for (int i = 0; i < n; i += o.startsWith("[{") ? 2 : 1) b.append(o); return b.append(pick("", "1", "]")).toString(); }
        if (odds(40)) { final StringBuilder b = new StringBuilder("["); for (int n = r.nextInt(300); n > 0; n--) b.append(text(1)).append(','); return b.append("\"").append(string().replaceAll("[\"\\\\\\x00-\\x1f]", "")).append("\"]").toString(); }
        final String s = text(3);
        return odds(3) ? broken(s) : s;
    }

    /** Gives out what it holds in pieces of random length, and may fail. */
    static Reader reader(final String s, final boolean fails) {
        final Random q = new Random(r.nextLong());
        final int end = fails ? q.nextInt(s.length() + 1) : -1;
        return new Reader() {
            int at;
            @Override public int read(final char[] c, final int off, final int len) throws IOException {
                if (at == end) throw new IOException("reader");
                if (at == s.length()) return -1;
                int n = Math.min(Math.min(len, 1 + q.nextInt(9)), s.length() - at);
                if (end >= 0) n = Math.min(n, Math.max(1, end - at));
                s.getChars(at, at + n, c, off); at += n; return n;
            }
            @Override public void close() { seen.append("CLOSED"); }
        };
    }

    static final class Out extends Writer {
        final StringBuilder all = new StringBuilder(), cuts = new StringBuilder();
        final int fail;
        Out(final int fail) { this.fail = fail; }
        @Override public void write(final char[] c, final int off, final int len) throws IOException {
            cuts.append(len).append(' ');
            if (fail >= 0 && all.length() + len > fail) throw new IOException("writer");
            all.append(c, off, len);
        }
        @Override public void flush() { seen.append("FLUSHED"); }
        @Override public void close() { seen.append("CLOSED"); }
    }

    static final class Own extends PrettyPrint { Own(final char... c) { super(c); } }

    static WriterConfig config() {
        switch (r.nextInt(7)) {
            case 0: return WriterConfig.MINIMAL;
            case 1: return WriterConfig.PRETTY_PRINT;
            case 2: return PrettyPrint.singleLine();
            case 3: return PrettyPrint.indentWithTabs();
            case 4: return PrettyPrint.indentWithSpaces(r.nextInt(5));
            case 5: return new Own('.', '-');
            default: return odds(10) ? null : new Own();
        }
    }

    // ------------------------------------------------------------------ uses

    static class Log extends JsonHandler<Object, Object> {
        final StringBuilder log = new StringBuilder();
        final int stop = odds(12) ? r.nextInt(20) : -1;
        int n;
        Location getLocationNow() { return getLocation(); }
        void at(final String s) {
            final Location l = getLocation();
            log.append(s).append('@').append(l.offset).append('/').append(l.line).append('/').append(l.column).append(' ');
            if (n++ == stop) throw new IllegalStateException("stop");
        }
        @Override public void startNull() { at("n"); }
        @Override public void endNull() { at("N"); }
        @Override public void startBoolean() { at("b"); }
        @Override public void endBoolean(final boolean v) { at("B" + v); }
        @Override public void startString() { at("s"); }
        @Override public void endString(final String v) { at("S" + show(v)); }
        @Override public void startNumber() { at("i"); }
        @Override public void endNumber(final String v) { at("I" + show(v)); }
        @Override public Object startArray() { at("a"); return n % 5 == 0 ? null : (Object) ("a" + n); }
        @Override public void endArray(final Object a) { at("A" + a); }
        @Override public void startArrayValue(final Object a) { at("v" + a); }
        @Override public void endArrayValue(final Object a) { at("V" + a); }
        @Override public Object startObject() { at("o"); return "o" + n; }
        @Override public void endObject(final Object o) { at("O" + o); }
        @Override public void startObjectName(final Object o) { at("m" + o); }
        @Override public void endObjectName(final Object o, final String m) { at("M" + o + show(m)); }
        @Override public void startObjectValue(final Object o, final String m) { at("w" + o + show(m)); }
        @Override public void endObjectValue(final Object o, final String m) { at("W" + o + show(m)); }
    }

    @SuppressWarnings("deprecation")
    static void parse() {
        final String s = input();
        final int how = r.nextInt(6);
        final boolean fails = odds(15);
        see("parse", () -> {
            switch (how) {
                case 0: return Json.parse(s);
                case 1: return Json.parse(reader(s, fails));
                case 2: return odds(2) ? JsonValue.readFrom(s) : JsonValue.readFrom(reader(s, fails));
                case 3: return odds(2) ? JsonObject.readFrom(s) : JsonObject.readFrom(reader(s, fails));
                case 4: return odds(2) ? JsonArray.readFrom(s) : JsonArray.readFrom(reader(s, fails));
                default: { final JsonValue v = Json.parse(s); return Json.parse(v.toString(config())).equals(v) + "/" + v.hashCode(); }
            }
        });
    }

    static void events() {
        final Log h = new Log();
        final JsonParser p = new JsonParser(h);
        for (int n = 1 + r.nextInt(3); n > 0; n--) {
            final String s = input();
            final int size = pick(1, 2, 3, 7, 10, 1024, odds(5) ? 0 : 5, odds(5) ? -1 : 6);
            final boolean fails = odds(15);
            final int how = r.nextInt(3);
            see("parser", () -> { if (how == 0) p.parse(s); else if (how == 1) p.parse(reader(s, fails)); else p.parse(reader(s, fails), size); return "ok"; });
            seen.append(h.log); h.log.setLength(0);
        }
        if (odds(4)) {
            see("noHandler", () -> new JsonParser(null));
            see("noText", () -> { p.parse((String) null); return 0; });
            see("noReader", () -> { p.parse((Reader) null); return 0; });
            see("noReader2", () -> { p.parse((Reader) null, 0); return 0; });
            see("early", () -> new Log().getLocationNow());
            see("two", () -> { final JsonParser q = new JsonParser(h); q.parse("[\n1]"); p.parse("  7"); return h.log; });
        }
        see("locations", () -> {
            final List<Location> l = new ArrayList<>();
            final JsonParser q = new JsonParser(new JsonHandler<Object, Object>() { @Override public void endNumber(final String x) { l.add(getLocation()); } });
            q.parse("[1,\n1]"); q.parse("[1,1,1]");
            return l + "/" + l.get(0).equals(l.get(2)) + l.get(0).equals(l.get(1)) + l.get(1).equals(null) + "/" + l.get(3).hashCode();
        });
    }

    static void write() {
        final JsonValue v = tree(4);
        final WriterConfig c = config();
        final Out out = new Out(odds(8) ? r.nextInt(200) : -1);
        see("write", () -> { if (odds(3)) v.writeTo(out); else v.writeTo(out, c); return "ok"; });
        if (out.fail < 0) seen.append(show(out.all)); else messages.append(out.all);
        messages.append(out.cuts);
        see("string", () -> v.toString(c));
        see("plain", () -> { final StringWriter w = new StringWriter(); v.writeTo(w); return w.toString().equals(v.toString()); });
        if (odds(10)) {
            see("noWriter", () -> { v.writeTo(null); return 0; });
            see("noWriter2", () -> { v.writeTo(null, null); return 0; });
            see("negative", () -> PrettyPrint.indentWithSpaces(-1));
            see("noIndent", () -> v.toString(new Own((char[]) null)));
            see("sharedIndent", () -> { final char[] x = {'x'}; final PrettyPrint p = new Own(x); x[0] = 'y'; return v.toString(p); });
            final WriterConfig was = WriterConfig.MINIMAL;
            try { WriterConfig.MINIMAL = odds(4) ? null : PrettyPrint.singleLine(); see("minimal", () -> v.toString()); } finally { WriterConfig.MINIMAL = was; }
        }
    }

    @SuppressWarnings("deprecation")
    static void values() {
        final JsonValue v = odds(2) ? leaf() : tree(2), w = odds(3) ? v : leaf();
        see("is", () -> "" + v.isObject() + v.isArray() + v.isNumber() + v.isString() + v.isBoolean() + v.isTrue() + v.isFalse() + v.isNull());
        see("int", () -> v.asInt()); see("long", () -> v.asLong()); see("float", () -> v.asFloat()); see("double", () -> v.asDouble());
        see("str", () -> v.asString()); see("bool", () -> v.asBoolean()); see("arr", () -> v.asArray() == v); see("obj", () -> v.asObject() == v);
        see("eq", () -> v.equals(w) + "/" + w.equals(v) + "/" + v.equals(null) + "/" + v.equals("x") + "/" + (v.hashCode() == w.hashCode()) + v.hashCode());
        see("old", () -> JsonValue.TRUE.equals(Json.TRUE) + "" + (JsonValue.NULL == Json.NULL) + (JsonValue.FALSE == Json.FALSE) + JsonValue.valueOf(true) + JsonValue.valueOf(3) + JsonValue.valueOf(4L) + JsonValue.valueOf(2f) + JsonValue.valueOf(2.5) + JsonValue.valueOf((String) null) + JsonValue.valueOf("q")
                + (Json.value(true) == Json.TRUE) + (Json.value((String) null) == Json.NULL) + (Json.parse("null") == Json.NULL) + (Json.parse("true") == Json.TRUE));
        see("bad", () -> odds(2) ? Json.value(pick(Double.NaN, Double.NEGATIVE_INFINITY)) : Json.value(pick(Float.NaN, Float.POSITIVE_INFINITY)));
        see("arrays", () -> {
            switch (r.nextInt(13)) {
                case 0: return Json.array(1, -2); case 1: return Json.array(1L, 1L << 50); case 2: return Json.array(1f, 2.5f); case 3: return Json.array(1d, .5);
                case 4: return Json.array(true, false); case 5: return Json.array("a", null, string()); case 6: return Json.array();
                case 7: return Json.array((int[]) null); case 8: return Json.array((long[]) null); case 9: return Json.array((float[]) null);
                case 10: return Json.array((double[]) null); case 11: return Json.array((boolean[]) null); default: return Json.array((String[]) null);
            }
        });
        see("null", () -> odds(2) ? Json.parse((String) null) : Json.parse((Reader) null));
    }

    static void array() {
        final JsonArray a = odds(3) ? new JsonArray() : (JsonArray) Json.parse("[1,\"b\",null,[2]]");
        final JsonArray view = JsonArray.unmodifiableArray(a), copy = new JsonArray(a);
        final Iterator<JsonValue> old = a.iterator();
        final List<JsonValue> list = a.values();
        for (int n = r.nextInt(8); n > 0; n--) {
            final JsonArray t = odds(8) ? view : a;
            final int i = r.nextInt(a.size() + 2) - (odds(5) ? 1 : 0), k = r.nextInt(17);
            see("a" + k, () -> {
                switch (k) {
                    case 0: return t.add(5) == t; case 1: return t.add(5L) == t; case 2: return t.add(5f) == t; case 3: return t.add(5.5) == t;
                    case 4: return t.add(true) == t; case 5: return t.add(string()) == t; case 6: return t.add(odds(5) ? null : tree(1)) == t;
                    case 7: return t.set(i, 6) == t; case 8: return t.set(i, 6L) == t; case 9: return t.set(i, 6f) == t; case 10: return t.set(i, 6.5) == t;
                    case 11: return t.set(i, false) == t; case 12: return t.set(i, string()) == t; case 13: return t.set(i, odds(5) ? (JsonValue) null : leaf()) == t;
                    case 14: return t.remove(i) == t; case 15: return t.get(i); default: return t.add(pick(Double.NaN, 1d));
                }
            });
        }
        see("a", () -> a + "/" + view + "/" + copy + "/" + a.size() + a.isEmpty() + view.size() + "/" + list + "/" + a.equals(view) + a.equals(copy) + (a.hashCode() == view.hashCode()) + a.hashCode());
        see("iter", () -> { final StringBuilder b = new StringBuilder(); for (final JsonValue v : a) b.append(v).append('|'); return b; });
        see("stale", () -> old.hasNext() ? old.next() : "end");
        see("drop", () -> { final Iterator<JsonValue> i = a.iterator(); i.next(); i.remove(); return 0; });
        see("list", () -> list.add(Json.NULL));
        see("nulls", () -> odds(2) ? new JsonArray(null) : JsonArray.unmodifiableArray(null));
    }

    static void object() {
        final JsonObject o = new JsonObject();
        if (odds(12)) for (int n = pick(100, 126, 127, 128, 130, 200, 254, 255, 256, 300); n > 0; n--) o.add("k" + n % 270, n);
        else for (int n = r.nextInt(5); n > 0; n--) o.add(name(), leaf());
        final JsonObject view = JsonObject.unmodifiableObject(o), copy = new JsonObject(o);
        final Iterator<JsonObject.Member> old = o.iterator();
        final List<String> names = o.names();
        for (int n = r.nextInt(12); n > 0; n--) {
            final JsonObject t = odds(8) ? view : o;
            final String m = odds(25) ? null : o.size() > 0 && odds(2) ? o.names().get(r.nextInt(o.size())) : name();
            final int k = r.nextInt(24);
            see("o" + k, () -> {
                switch (k) {
                    case 0: return t.add(m, 5) == t; case 1: return t.add(m, 5L) == t; case 2: return t.add(m, 5f) == t; case 3: return t.add(m, 5.5) == t;
                    case 4: return t.add(m, true) == t; case 5: return t.add(m, string()) == t; case 6: return t.add(m, odds(5) ? (JsonValue) null : tree(1)) == t;
                    case 7: return t.set(m, 6) == t; case 8: return t.set(m, 6L) == t; case 9: return t.set(m, 6f) == t; case 10: return t.set(m, 6.5) == t;
                    case 11: return t.set(m, false) == t; case 12: return t.set(m, string()) == t; case 13: return t.set(m, odds(5) ? (JsonValue) null : leaf()) == t;
                    case 14: case 15: case 16: return t.remove(m) == t; case 17: return t.get(m);
                    case 18: return t.getInt(m, 9); case 19: return t.getLong(m, 9L) + "/" + t.getFloat(m, 1.5f); case 20: return t.getDouble(m, 2.5);
                    case 21: return t.getBoolean(m, true); case 22: return t.getString(m, null);
                    default: return t.merge(odds(6) ? null : odds(6) ? t : new JsonObject().add(name(), leaf()).add(name(), leaf())) == t;
                }
            });
        }
        see("o", () -> o + "/" + view + "/" + copy + "/" + o.size() + o.isEmpty() + "/" + names + "/" + o.equals(view) + o.equals(copy) + (o.hashCode() == view.hashCode()) + o.hashCode());
        see("gets", () -> { final StringBuilder b = new StringBuilder(); for (final String s : new ArrayList<>(o.names())) b.append(o.get(s)).append(view.get(s)).append(copy.get(s)).append('|'); return b; });
        see("iter", () -> { final StringBuilder b = new StringBuilder(); JsonObject.Member p = null; for (final JsonObject.Member x : o) { b.append(show(x.getName())).append(x.getValue()).append(x.equals(p)).append(x.equals(null)).append(x.hashCode()).append('|'); p = x; } return b; });
        see("members", () -> { final Iterator<JsonObject.Member> i = o.iterator(), j = view.iterator(); return i.next().equals(j.next()); });
        see("stale", () -> old.hasNext() ? old.next().getName() : "end");
        see("drop", () -> { final Iterator<JsonObject.Member> i = o.iterator(); i.next(); i.remove(); return 0; });
        see("list", () -> names.remove("a"));
        see("nulls", () -> odds(2) ? new JsonObject(null) : JsonObject.unmodifiableObject(null));
    }

    /** What a subclass of the two open classes sees of the calls the library makes to itself. */
    static void subclass() {
        final StringBuilder calls = new StringBuilder();
        final JsonObject o = new JsonObject() {
            @Override public JsonObject add(final String n, final JsonValue v) { calls.append("add ").append(n).append(' '); return super.add(n, v); }
            @Override public JsonObject set(final String n, final JsonValue v) { calls.append("set ").append(n).append(' '); return super.set(n, v); }
            @Override public JsonValue get(final String n) { calls.append("get ").append(n).append(' '); return super.get(n); }
            @Override public List<String> names() { calls.append("names "); return super.names(); }
            @Override public int size() { calls.append("size "); return super.size(); }
            @Override public Iterator<JsonObject.Member> iterator() { calls.append("iterator "); return super.iterator(); }
        };
        final JsonArray a = new JsonArray() {
            @Override public JsonArray add(final JsonValue v) { calls.append("add "); return super.add(v); }
            @Override public JsonArray set(final int i, final JsonValue v) { calls.append("set "); return super.set(i, v); }
            @Override public JsonValue get(final int i) { calls.append("get "); return super.get(i); }
            @Override public int size() { calls.append("size "); return super.size(); }
            @Override public List<JsonValue> values() { calls.append("values "); return super.values(); }
            @Override public Iterator<JsonValue> iterator() { calls.append("iterator "); return super.iterator(); }
        };
        for (int n = 2 + r.nextInt(6); n > 0; n--) {
            final int k = r.nextInt(14); final String m = pick("a", "b", "c");
            see("s" + k, () -> {
                switch (k) {
                    case 0: return o.add(m, 1) == o; case 1: return o.add(m, "x") == o; case 2: return o.set(m, 2d) == o; case 3: return o.set(m, true) == o;
                    case 4: return o.merge(new JsonObject().add(m, 1)) == o; case 5: return o.getInt(m, 3); case 6: return o.getString(m, "d"); case 7: return o.remove(m) == o;
                    case 8: return a.add(1) == a; case 9: return a.add("x") == a; case 10: return a.set(0, 2) == a; case 11: return a.isEmpty();
                    case 12: return o.isEmpty(); default: return a.remove(0) == a;
                }
            });
        }
        see("texts", () -> o + "/" + a + "/" + new JsonObject().merge(o) + "/" + new JsonObject(o) + new JsonArray(a) + "/" + new JsonObject(o).equals(o) + o.equals(new JsonObject(o)) + new JsonArray(a).equals(a) + o.hashCode() + a.hashCode());
        see("pretty", () -> new JsonArray().add(o).add(a).toString(WriterConfig.PRETTY_PRINT));
        see("calls", () -> calls);
    }

    public static void main(final String[] a) throws Exception {
        final long seed = Long.parseLong(a[0]);
        try (PrintWriter w = new PrintWriter(a[2], "UTF-8"); PrintWriter m = new PrintWriter(a[2] + ".msg", "UTF-8")) {
            for (int i = 0; i < Integer.parseInt(a[1]); i++) {
                r = new Random(seed * 1000003 + i);
                seen = new StringBuilder(); messages = new StringBuilder();
                final int k = i % 10;
                if (k < 2) parse(); else if (k < 4) events(); else if (k < 6) write(); else if (k == 6) values(); else if (k == 7) array(); else if (k == 8) object(); else if (i % 20 == 9) subclass(); else object();
                w.println(i + "\t" + k + "\t" + seen);
                m.println(i + "\t" + show(messages));
            }
        }
    }
}
