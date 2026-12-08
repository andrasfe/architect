package examples.cli.w2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import architect.harness.Oracle;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;

/**
 * Executable mirror of the root statements R17-R20 of wave W2 (statements/*.lean): the help
 * formatter. Its settings are read through its getters; what it prints is read from the
 * StringWriter under the PrintWriter it is given.
 *
 * Pinned by the comparison with the original wherever this oracle answers ok: every getter,
 * every text renderRenderWrappedText, renderOptions, findWrapPos, createPadding and rtrim
 * return (R18, R19), and the exception type of every call. Checked here: each setter sets
 * its setting and no other (R17); render methods append to the buffer they are given and
 * return it (R18, R19); printWrapped prints the text, line by line, as renderWrappedText
 * renders each line, joined by the formatter's new line, then a line separator (R20);
 * printOptions prints what renderOptions renders, then a line separator (R19); printUsage
 * prints the usage line (the syntax prefix, the application and every option: required ones
 * bare, others in brackets, a group as its options joined by " | ", in brackets unless
 * required, in the comparator's order, each "-opt" or "--long" with " <arg>" when it takes a
 * value) wrapped with the next lines indented after the first word (R20); printHelp prints
 * usage, the header when it is not blank, the options and the footer when it is not blank, and
 * throws IllegalArgumentException, printing nothing, for an empty or null syntax (R20).
 *
 * Left open (FREE): createPadding of a negative length (the original throws
 * NegativeArraySizeException), exception messages. Not admitted: a width below 2 (the
 * original loops forever wrapping a word longer than the width).
 */
public final class HelpOracle implements Oracle {
    static final String P = "org.apache.commons.cli.HelpFormatter.";
    static final String LS = System.lineSeparator();
    private final Map<Object, StringWriter> out = new IdentityHashMap<>();
    private String before;
    private String sbBefore;

    /** Reverse order of the keys; and by length of the key, then the key. */
    static final Comparator<Option> REV = (a, b) -> key(b).compareTo(key(a));
    static final Comparator<Option> LEN = (a, b) -> key(a).length() != key(b).length()
            ? key(a).length() - key(b).length() : key(a).compareTo(key(b));

    static String key(Option o) {
        return o.getOpt() != null ? o.getOpt() : o.getLongOpt();
    }

    @Override
    public Object object(String name) {
        String body = name.substring(2);
        switch (name.substring(0, 2)) {
            case "h:": return formatter(body);
            case "p:": return Recipes.options(Recipes.optionsSpec(body));
            case "w:": {
                StringWriter s = new StringWriter();
                PrintWriter pw = new PrintWriter(s);
                out.put(pw, s);
                return pw;
            }
            case "b:": return new StringBuffer(Recipes.text(body));
            case "C:": return body.equals("rev") ? REV : LEN;
            default: return null;
        }
    }

    /** "h:" a new formatter; "h:w=40;l=2;d=1;s=Usage%e%s;n=%n;o=/;L=//;S=%e;a=val;c=none|rev|len". */
    static HelpFormatter formatter(String body) {
        HelpFormatter h = new HelpFormatter();
        if (body.isEmpty()) return h;
        for (String kv : body.split(";")) {
            String k = kv.substring(0, kv.indexOf('=')), v = Recipes.text(kv.substring(kv.indexOf('=') + 1));
            switch (k) {
                case "w": h.setWidth(Integer.parseInt(v)); break;
                case "l": h.setLeftPadding(Integer.parseInt(v)); break;
                case "d": h.setDescPadding(Integer.parseInt(v)); break;
                case "s": h.setSyntaxPrefix(v); break;
                case "n": h.setNewLine(v); break;
                case "o": h.setOptPrefix(v); break;
                case "L": h.setLongOptPrefix(v); break;
                case "S": h.setLongOptSeparator(v); break;
                case "a": h.setArgName(v); break;
                case "c": h.setOptionComparator(v.equals("none") ? null : v.equals("rev") ? REV : LEN); break;
                default: throw new IllegalArgumentException("setting " + k);
            }
        }
        return h;
    }

    static String settings(HelpFormatter h) {
        return h.getWidth() + "|" + h.getLeftPadding() + "|" + h.getDescPadding() + "|" + h.getSyntaxPrefix() + "|"
                + h.getNewLine() + "|" + h.getOptPrefix() + "|" + h.getLongOptPrefix() + "|" + h.getLongOptSeparator()
                + "|" + h.getArgName() + "|" + System.identityHashCode(h.getOptionComparator());
    }

    /** A formatter with the receiver's settings that exposes the protected render methods. */
    static final class Probe extends HelpFormatter {
        Probe(HelpFormatter h) {
            setWidth(h.getWidth());
            setLeftPadding(h.getLeftPadding());
            setDescPadding(h.getDescPadding());
            setSyntaxPrefix(h.getSyntaxPrefix());
            setNewLine(h.getNewLine());
            setOptPrefix(h.getOptPrefix());
            setLongOptPrefix(h.getLongOptPrefix());
            setLongOptSeparator(h.getLongOptSeparator());
            setArgName(h.getArgName());
            setOptionComparator(h.getOptionComparator());
        }

        String wrapped(int width, int tab, String text) {
            return renderWrappedText(new StringBuffer(), width, tab, text).toString();
        }

        String options(int width, Options o, int l, int d) {
            return renderOptions(new StringBuffer(), width, o, l, d).toString();
        }

        /** printWrapped's text: each line of the text wrapped, joined by the new line. */
        String block(int width, int tab, String text) {
            StringBuilder b = new StringBuilder();
            try {
                BufferedReader in = new BufferedReader(new StringReader(text));
                String line;
                boolean first = true;
                while ((line = in.readLine()) != null) {
                    if (!first) b.append(getNewLine());
                    first = false;
                    b.append(wrapped(width, tab, line));
                }
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            return b.toString();
        }

        String usageLine(String app, Options options) {
            StringBuilder b = new StringBuilder(getSyntaxPrefix()).append(app).append(' ');
            List<Option> opts = new ArrayList<>(options.getOptions());
            if (getOptionComparator() != null) Collections.sort(opts, getOptionComparator());
            List<OptionGroup> done = new ArrayList<>();
            for (int i = 0; i < opts.size(); i++) {
                Option o = opts.get(i);
                OptionGroup g = options.getOptionGroup(o);
                if (g != null) {
                    if (done.stream().noneMatch(x -> x == g)) {
                        done.add(g);
                        if (!g.isRequired()) b.append('[');
                        List<Option> gl = new ArrayList<>(g.getOptions());
                        if (getOptionComparator() != null) Collections.sort(gl, getOptionComparator());
                        for (int j = 0; j < gl.size(); j++) {
                            item(b, gl.get(j), true);
                            if (j + 1 < gl.size()) b.append(" | ");
                        }
                        if (!g.isRequired()) b.append(']');
                    }
                } else {
                    item(b, o, o.isRequired());
                }
                if (i + 1 < opts.size()) b.append(' ');
            }
            return b.toString();
        }

        void item(StringBuilder b, Option o, boolean required) {
            if (!required) b.append('[');
            b.append(o.getOpt() != null ? "-" + o.getOpt() : "--" + o.getLongOpt());
            if (o.hasArg() && (o.getArgName() == null || !o.getArgName().isEmpty())) {
                b.append(o.getOpt() == null ? getLongOptSeparator() : " ");
                b.append('<').append(o.getArgName() != null ? o.getArgName() : getArgName()).append('>');
            }
            if (!required) b.append(']');
        }
    }

    @Override
    public boolean admits(String entry, Object[] a) {
        String m = entry.substring(P.length(), entry.indexOf('('));
        // a width below 2 makes the original loop forever on a word longer than the width
        for (int i = 0; i < a.length; i++) {
            if (a[i] instanceof Integer && widthAt(m, entry, i) && (Integer) a[i] < 2) return false;
        }
        if (m.equals("setWidth") && (Integer) a[1] < 2) return false;
        before = a.length > 0 && a[0] instanceof HelpFormatter ? settings((HelpFormatter) a[0]) : null;
        sbBefore = a.length > 1 && a[1] instanceof StringBuffer ? a[1].toString() : null;
        return true;
    }

    /** Is argument i (receiver at 0) the width? */
    static boolean widthAt(String m, String entry, int i) {
        switch (m) {
            case "renderWrappedText": case "renderOptions": case "findWrapPos": return i == 2;
            case "printHelp": case "printUsage": case "printOptions": case "printWrapped": return i == 2;
            default: return false;
        }
    }

    @Override
    public String check(String entry, Object[] a, Object r, Throwable t) {
        try {
            return check0(entry, a, r, t);
        } finally {
            out.clear();
        }
    }

    private String check0(String entry, Object[] a, Object r, Throwable t) {
        String m = entry.substring(P.length(), entry.indexOf('('));
        HelpFormatter h = (HelpFormatter) a[0];
        if (m.startsWith("get")) {
            if (t != null) return "threw " + t;
            return settings(h).equals(before) ? null : "a getter changed the settings";
        }
        if (m.startsWith("set")) {
            if (t != null) return "threw " + t;
            HelpFormatter want = formatter("");
            String b = before;
            String now = settings(h);
            // the setting is the argument now
            Object got;
            switch (m) {
                case "setWidth": got = h.getWidth(); break;
                case "setLeftPadding": got = h.getLeftPadding(); break;
                case "setDescPadding": got = h.getDescPadding(); break;
                case "setSyntaxPrefix": got = h.getSyntaxPrefix(); break;
                case "setNewLine": got = h.getNewLine(); break;
                case "setOptPrefix": got = h.getOptPrefix(); break;
                case "setLongOptPrefix": got = h.getLongOptPrefix(); break;
                case "setLongOptSeparator": got = h.getLongOptSeparator(); break;
                case "setArgName": got = h.getArgName(); break;
                case "setOptionComparator": got = h.getOptionComparator(); break;
                default: return "no root for " + m;
            }
            if (m.equals("setOptionComparator") ? got != a[1] : !java.util.Objects.equals(got, a[1]))
                return m + " did not set it: " + got;
            // every other setting is unchanged
            String[] x = b.split("\\|", -1), y = now.split("\\|", -1);
            int idx = java.util.Arrays.asList("setWidth", "setLeftPadding", "setDescPadding", "setSyntaxPrefix", "setNewLine",
                    "setOptPrefix", "setLongOptPrefix", "setLongOptSeparator", "setArgName", "setOptionComparator").indexOf(m);
            if (x.length != y.length) return null;   // a separator inside a value: compared above
            for (int i = 0; i < x.length; i++) if (i != idx && !x[i].equals(y[i])) return m + " changed another setting";
            return null;
        }
        String now = settings(h);
        if (!now.equals(before)) return m + " changed the settings";
        switch (m) {
            case "createPadding": {
                int n = (Integer) a[1];
                if (n < 0) return Oracle.FREE;
                if (t != null) return "threw " + t;
                return r.equals(String.join("", Collections.nCopies(n, " "))) ? null : "not " + n + " spaces";
            }
            case "rtrim": {
                if (t != null) return "threw " + t;
                String s = (String) a[1];
                if (s == null) return r == null ? null : "rtrim(null) is not null";
                int e = s.length();
                while (e > 0 && Character.isWhitespace(s.charAt(e - 1))) e--;
                return s.substring(0, e).equals(r) ? null : "not the text without trailing whitespace";
            }
            case "findWrapPos": {
                if (t != null) return t instanceof NullPointerException && a[1] == null ? null : "threw " + t;
                int p = (Integer) r, w = (Integer) a[2], s = (Integer) a[3];
                return p == -1 || p > s && p <= s + w + 1 ? null : "position " + p + " is outside the line";
            }
            case "renderWrappedText":
            case "renderOptions": {
                if (t != null) return t instanceof NullPointerException ? null : "threw " + t;
                if (r != a[1]) return m + " must return its buffer";
                return r.toString().startsWith(sbBefore) ? null : m + " changed what the buffer held";
            }
            default:
                break;
        }
        // the print methods: what the PrintWriter received
        StringWriter sw = out.get(a[1]);
        String printed = sw == null ? "" : sw.toString();
        Probe p = new Probe(h);
        String want;
        switch (entry.substring(P.length())) {
            case "printWrapped(Ljava/io/PrintWriter;ILjava/lang/String;)V":
                if (a[3] == null) return t instanceof NullPointerException ? null : "expected NullPointerException";
                want = p.block((Integer) a[2], 0, (String) a[3]) + LS;
                break;
            case "printWrapped(Ljava/io/PrintWriter;IILjava/lang/String;)V":
                if (a[4] == null) return t instanceof NullPointerException ? null : "expected NullPointerException";
                want = p.block((Integer) a[2], (Integer) a[3], (String) a[4]) + LS;
                break;
            case "printOptions(Ljava/io/PrintWriter;ILorg/apache/commons/cli/Options;II)V":
                want = p.options((Integer) a[2], (Options) a[3], (Integer) a[4], (Integer) a[5]) + LS;
                break;
            case "printUsage(Ljava/io/PrintWriter;ILjava/lang/String;)V": {
                String syn = (String) a[3];
                want = p.block((Integer) a[2], h.getSyntaxPrefix().length() + syn.indexOf(' ') + 1, h.getSyntaxPrefix() + syn) + LS;
                break;
            }
            case "printUsage(Ljava/io/PrintWriter;ILjava/lang/String;Lorg/apache/commons/cli/Options;)V": {
                String line = p.usageLine((String) a[3], (Options) a[4]);
                want = p.block((Integer) a[2], line.indexOf(' ') + 1, line) + LS;
                break;
            }
            default: {   // printHelp(pw, width, syntax, header, options, leftPad, descPad, footer[, autoUsage])
                String syn = (String) a[3], header = (String) a[4], footer = (String) a[8];
                if (syn == null || syn.isEmpty()) {
                    if (!(t instanceof IllegalArgumentException)) return "expected IllegalArgumentException, got " + (t == null ? "a return" : t);
                    return printed.isEmpty() ? null : "printed before throwing";
                }
                int w = (Integer) a[2];
                boolean auto = a.length > 9 && (Boolean) a[9];
                if (auto) {
                    String line = p.usageLine(syn, (Options) a[5]);
                    want = p.block(w, line.indexOf(' ') + 1, line) + LS;
                } else {
                    want = p.block(w, h.getSyntaxPrefix().length() + syn.indexOf(' ') + 1, h.getSyntaxPrefix() + syn) + LS;
                }
                if (header != null && header.trim().length() > 0) want += p.block(w, 0, header) + LS;
                want += p.options(w, (Options) a[5], (Integer) a[6], (Integer) a[7]) + LS;
                if (footer != null && footer.trim().length() > 0) want += p.block(w, 0, footer) + LS;
            }
        }
        if (t != null) return "threw " + t;
        return printed.equals(want) ? null : "printed " + Show.of(printed) + ", expected " + Show.of(want);
    }
}
