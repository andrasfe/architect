package examples.cli.n7;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import examples.cli.n7.Recipes.GroupSpec;
import examples.cli.n7.Recipes.Spec;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;

/** What a client sees of a value, through the public getters only, as one string. */
public final class Show {
    private Show() {}

    /** A value shown as given (an expectation already in this form). */
    public static final class Raw {
        final String s;
        public Raw(String s) { this.s = s; }
    }

    public static String of(Object v) {
        if (v == null) return "null";
        if (v instanceof Raw) return ((Raw) v).s;
        if (v instanceof String) return "\"" + v + "\"";
        if (v instanceof Integer) return "I" + v;
        if (v instanceof Long) return "J" + v;
        if (v instanceof Double) return "D" + v;
        if (v instanceof Boolean) return "Z" + v;
        if (v instanceof Character) return "C" + (int) (Character) v;
        if (v instanceof Class) return "class:" + ((Class<?>) v).getName();
        if (v instanceof Option) {
            Option o = (Option) v;
            return "option{" + of(o.getOpt()) + "," + of(o.getLongOpt()) + "," + of(o.getDescription()) + ","
                    + of(o.getArgName()) + "," + o.getArgs() + "," + o.isRequired() + "," + o.hasOptionalArg() + ","
                    + (int) o.getValueSeparator() + "," + of(o.getType()) + "," + of(o.getValuesList()) + "}";
        }
        if (v instanceof Option.Builder) {
            try {
                return "builder{" + of(((Option.Builder) v).build()) + "}";
            } catch (RuntimeException e) {
                return "builder{T" + e.getClass().getName() + "}";
            }
        }
        if (v instanceof OptionGroup) {
            OptionGroup g = (OptionGroup) v;
            return "group" + keys(g.getNames()) + (g.isRequired() ? "!" : "") + "@" + g.getSelected();
        }
        if (v instanceof Options) {
            Options o = (Options) v;
            return "options{" + of(new ArrayList<>(o.getOptions())) + "," + of(o.getRequiredOptions()) + "," + of(o.toString()) + "}";
        }
        if (v instanceof CommandLine) {
            CommandLine c = (CommandLine) v;
            return "cmd{" + of(c.getOptions()) + "," + of(c.getArgList()) + "}";
        }
        if (v instanceof java.util.Properties) return "props" + new java.util.TreeMap<>((java.util.Properties) v);
        if (v instanceof java.io.File) return "file:" + ((java.io.File) v).getPath();
        if (v instanceof java.net.URL) return "url:" + ((java.net.URL) v).toExternalForm();
        if (v instanceof Throwable) return "T" + v.getClass().getName();
        if (v instanceof Object[]) {
            List<Object> l = new ArrayList<>();
            for (Object x : (Object[]) v) l.add(x);
            return "array" + of(l);
        }
        if (v instanceof Collection) {
            StringBuilder b = new StringBuilder("[");
            int i = 0;
            for (Object x : (Collection<?>) v) b.append(i++ == 0 ? "" : ", ").append(of(x));
            return b.append("]").toString();
        }
        return v.getClass().getName() + ":" + v;
    }

    public static String keys(Collection<String> names) {
        return of(new ArrayList<>(names));
    }

    public static String keysOf(List<Spec> specs) {
        List<String> k = new ArrayList<>();
        for (Spec s : specs) k.add(s.key());
        return of(k);
    }

    public static String group(GroupSpec g) {
        return "group" + keysOf(g.opts) + (g.req ? "!" : "") + "@" + g.selected;
    }
}
