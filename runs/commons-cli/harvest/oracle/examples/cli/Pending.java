package examples.cli;

import examples.cli.Recipes.Spec;
import org.apache.commons.cli.OptionBuilder;

/** OptionBuilder's pending state, set through its static calls ("q:" recipes), and what it
 *  stands for. */
@SuppressWarnings("deprecation")
public final class Pending {
    private Pending() {}

    public static void apply(String calls) {
        if (calls.isEmpty()) return;
        for (String c : calls.split("\\|")) {
            int eq = c.indexOf('=');
            String k = eq < 0 ? c : c.substring(0, eq), v = eq < 0 ? null : Recipes.text(c.substring(eq + 1));
            switch (k) {
                case "L": OptionBuilder.withLongOpt(v); break;
                case "A": OptionBuilder.hasArg(); break;
                case "A0": OptionBuilder.hasArg(false); break;
                case "A1": OptionBuilder.hasArg(true); break;
                case "N": OptionBuilder.withArgName(v); break;
                case "R": OptionBuilder.isRequired(); break;
                case "R0": OptionBuilder.isRequired(false); break;
                case "R1": OptionBuilder.isRequired(true); break;
                case "S": if (v == null) OptionBuilder.withValueSeparator(); else OptionBuilder.withValueSeparator((char) Integer.parseInt(v, 16)); break;
                case "M": if (v == null) OptionBuilder.hasArgs(); else OptionBuilder.hasArgs(Integer.parseInt(v)); break;
                case "O": OptionBuilder.hasOptionalArg(); break;
                case "OM": if (v == null) OptionBuilder.hasOptionalArgs(); else OptionBuilder.hasOptionalArgs(Integer.parseInt(v)); break;
                case "T": OptionBuilder.withType(Recipes.type(v)); break;
                case "TO": OptionBuilder.withType((Object) Recipes.type(v)); break;
                case "D": OptionBuilder.withDescription(v); break;
                default: throw new IllegalArgumentException("pending call " + c);
            }
        }
    }

    /** The option the calls describe (its short name set by the caller). */
    public static void describe(String calls, Spec s) {
        if (calls.isEmpty()) return;
        for (String c : calls.split("\\|")) {
            int eq = c.indexOf('=');
            String k = eq < 0 ? c : c.substring(0, eq), v = eq < 0 ? null : Recipes.text(c.substring(eq + 1));
            switch (k) {
                case "L": s.lng = v; break;
                case "A": case "A1": s.n = 1; break;
                case "A0": s.n = -1; break;
                case "N": s.argName = v; break;
                case "R": case "R1": s.req = true; break;
                case "R0": s.req = false; break;
                case "S": s.sep = v == null ? '=' : (char) Integer.parseInt(v, 16); break;
                case "M": s.n = v == null ? -2 : Integer.parseInt(v); break;
                case "O": s.n = 1; s.optArg = true; break;
                case "OM": s.n = v == null ? -2 : Integer.parseInt(v); s.optArg = true; break;
                case "T": case "TO": s.type = Recipes.type(v); break;
                case "D": s.desc = v; break;
                default: throw new IllegalArgumentException("pending call " + c);
            }
        }
    }
}
