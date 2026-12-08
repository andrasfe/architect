"""Write the N3 split (wave W1's parsers) into scripted/N3-propose: proposal.json and the
children's cases. Deterministic: run from examples/commons-cli.

    python3 tools/mk_n3_proposal.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from gen_w1 import SETS, VOCAB, enc, arr  # noqa: E402

D = "scripted/N3-propose"
O = "org.apache.commons.cli."
S = "Ljava/lang/String;"
OS = "Lorg/apache/commons/cli/Options;"
OP = "Lorg/apache/commons/cli/Option;"
OG = "Lorg/apache/commons/cli/OptionGroup;"
L = "Ljava/util/List;"

TOKENS = [O + "Tokens.strip(" + S + ")" + S, O + "Tokens.unquote(" + S + ")" + S,
          O + "Tokens.isArgument(" + OS + S + ")Z", O + "Tokens.longPrefix(" + OS + S + ")" + S,
          O + "Tokens.isJavaProperty(" + OS + S + ")Z"]
REQUIRED = [O + "Required.start(" + OS + ")" + L, O + "Required.update(" + OS + OP + L + ")V",
            O + "Required.check(" + L + ")V", O + "Required.selected(" + OG + ")Z"]
LOOKUP = [O + "Lookup.find([" + OP + S + ")" + OP, O + "Lookup.values([" + OP + S + ")[" + S,
          O + "Lookup.properties([" + OP + S + ")Ljava/util/Properties;"]

# Options with groups that already have a selection (for update and selected)
SELECTED = ["p:o=a|r~o=b|n=1|r~[r!o=x^o=y@x]~o=v|l=verbose", "p:[o=x|l=extract^o=c|l=create@c]~o=f|l=file|n=1~o=v",
            "p:[o=x^o=y]~[r!o=m^o=n@n]~o=k|r"]
ALLSETS = SETS + SELECTED


def keys(spec):
    """The keys of the options of an Options recipe, and which of them are in a group."""
    body = spec[2:]
    out = []
    for item in [x for x in body.split("~") if x]:
        grouped = item.startswith("[")
        inner = item.strip("[]")
        if grouped:
            inner = inner[2:] if inner.startswith("r!") else inner
            inner = inner.split("@")[0]
        for o in inner.split("^") if grouped else [inner]:
            f = dict((p.split("=", 1) + [""])[:2] for p in o.split("|"))
            k = f.get("o") if f.get("o") not in (None, "-") else f.get("l")
            out.append((k, grouped))
    return out


def cases_tokens():
    c = []
    for s in [None, "", "-", "--", "---a", "-a", "--alpha", "a", "\"q\"", "\"", "\"\"", "\"a\"b\"", "x\"y\"", "-\"a\""]:
        c.append({"sig": TOKENS[0], "args": [enc(s)]})
        if s is not None:
            c.append({"sig": TOKENS[1], "args": [enc(s)]})
    extra = ["-alphax", "-alphaxy", "-betaval", "--alphax", "-verbosex", "-Dk", "-1.5", "-1e3", "-NaN", "-Infinity", "--=",
             "-=x", "-b=", "--beta=", "-ab=c", "-x=1", "-a=", "-verbs", "-numx", "-filexyz", "-nu", ""]
    for spec in ALLSETS:
        for t in VOCAB + extra:
            for e in (TOKENS[2], TOKENS[3]):
                c.append({"sig": e, "args": ["X" + spec, enc(t)]})
            for tt in (t, t.lstrip("-")):
                if tt:
                    c.append({"sig": TOKENS[4], "args": ["X" + spec, enc(tt)]})
    return c


def cases_required():
    c = []
    for spec in ALLSETS:
        c.append({"sig": REQUIRED[0], "args": ["X" + spec]})
        for k, grouped in keys(spec):
            c.append({"sig": REQUIRED[1], "args": ["X" + spec, "Xk:" + k, "Xe:"]})
            c.append({"sig": REQUIRED[1], "args": ["X" + spec, "Xk:" + k, "Xe:-"]})
            if grouped:
                c.append({"sig": REQUIRED[3], "args": ["Xg:" + spec + "#" + k]})
        c.append({"sig": REQUIRED[2], "args": ["XE:" + spec[2:]]})
    c.append({"sig": REQUIRED[2], "args": ["Xe:-"]})
    c.append({"sig": REQUIRED[3], "args": ["N"]})
    return c


CLS = ["", "#a;b", "o=a|l=alpha~o=b|n=1|v=bv#rest", "o=D|n=-2|v=k1;v1;k2#", "o=D|n=-2|v=k1;v1~o=D|n=-2|v=k2#x",
       "o=-|l=long|n=2|v=x;y~o=q|n=1|v=only#p;q", "o=a|v=~o=a|n=1|v=second", "o=a~o=a|l=a|n=1|v=z~o=b|l=a|n=-2|v=p;q;r"]
NAMES = ["a", "-a", "--a", "---a", "alpha", "--alpha", "b", "D", "-D", "long", "--long", "q", "x", "", "-", "--", None]


def cases_lookup():
    c = []
    for body in CLS:
        for n in NAMES:
            for e in LOOKUP:
                c.append({"sig": e, "args": ["Xa:" + body, enc(n)]})
    return c


def cases(doc, lit):
    return {"_doc": doc, "domain": {"ints": [0], "alphabet": "a", "max_len": 0}, "literal": lit,
            "samples_per_entry": 0, "entries": []}


REWRITES = {
    O + "DefaultParser": {
        "public CommandLine parse(Options options, String[] arguments, Properties properties, boolean stopAtNonOption)":
            "if (options == null) {\n    throw new NullPointerException(\"options\");\n}\n"
            "return new TokenParse(options, stopAtNonOption).parse(arguments, properties);",
    },
    O + "GnuParser": {
        "protected String[] flatten(Options options, String[] arguments, boolean stopAtNonOption)":
            "return LegacyTokens.gnu(options, arguments, stopAtNonOption);",
    },
    O + "PosixParser": {
        "protected String[] flatten(Options options, String[] arguments, boolean stopAtNonOption) throws ParseException":
            "return LegacyTokens.posix(options, arguments, stopAtNonOption);",
    },
    O + "CommandLine": {
        "public boolean hasOption(String opt)": "return Lookup.find(getOptions(), opt) != null;",
        "public String getOptionValue(String opt)":
            "final String[] values = Lookup.values(getOptions(), opt);\nreturn values == null ? null : values[0];",
        "public String[] getOptionValues(String opt)": "return Lookup.values(getOptions(), opt);",
        "public Properties getOptionProperties(String opt)": "return Lookup.properties(getOptions(), opt);",
    },
}

RATIONALE = (
    "DefaultParser is a 700-line state machine whose state lives in protected fields and whose token tests "
    "(isOption, isLongOption, isShortOption, getLongPrefix, isJavaProperty, quote and hyphen stripping in Util) "
    "are private methods mixed into the dispatch; the required-option bookkeeping is repeated in Parser; "
    "PosixParser keeps its flattening state in instance fields that leak from one call to the next; CommandLine "
    "repeats the name test in four methods. The split moves the token tests into N4 Tokens (strip, unquote, "
    "isArgument, longPrefix, isJavaProperty), the required options and group selections into N5 Required "
    "(start, update, check, selected), and the lookups of a command line into N6 Lookup (find, values, "
    "properties). The glue keeps one state machine per parse in a new glue class TokenParse (one dispatch per "
    "token, the option taking values in one field) that DefaultParser.parse creates for each call, and the two "
    "legacy flattenings as functions in LegacyTokens (GnuParser.flatten and PosixParser.flatten delegate; "
    "PosixParser's state no longer outlives a call). CommandLine's hasOption, getOptionValue, getOptionValues "
    "and getOptionProperties delegate to Lookup. The original's failure on a token \"-=value\" "
    "(StringIndexOutOfBoundsException) is kept. Parser.parse, TypeHandler and the rest of CommandLine keep "
    "their code. Results are the same as the original's on every case the roots pin.")


def main():
    os.makedirs(D + "/contracts", exist_ok=True)
    for name, doc, lit in [
        ("tokens", "Cases for N4 (Tokens), written out: stripping and unquoting edge cases; every W1 token and "
                   "22 more (long-name prefixes with values, numbers, '=' forms, empty) against the eleven Options "
                   "of W1 and three with a group selection.", cases_tokens()),
        ("required", "Cases for N5 (Required), written out: start on every Options; update with every option of "
                     "each (required, grouped, in required groups, in groups with another or the same selection) on "
                     "the Options' own list and an empty list; check on full and empty lists; selected on groups "
                     "with and without a selection and null.", cases_required()),
        ("lookup", "Cases for N6 (Lookup), written out: eight command lines (repeated names, a name that is "
                   "short and long, values and properties) with 17 names (hyphenated, empty, null).",
         cases_lookup())]:
        with open(f"{D}/contracts/{name}.cases.json", "w", encoding="utf-8") as f:
            json.dump(cases(doc, lit), f, indent=1, ensure_ascii=False)
            f.write("\n")
        print(name, len(lit))
    # The concern scan makes every boundary type live; CommandLine is Serializable, so every
    # method of it counts as reachable from any new code, and with it TypeHandler's file, URL
    # and standard-error code. Each child states these (they cap it at G1 for the URL).
    stated = ["io:filesystem", "io:stderr", "network:java.net.URL.<init>"]
    children = {
        "N4": {"interface": TOKENS,
               "owns": ["how the default parser reads one token: hyphens, quotes, option or argument, long-name "
                        "prefixes, Java properties"],
               "contract": {"lean": "contracts/Tokens.lean", "depends": ["harvest/lean/Cli.lean"],
                            "cases": "contracts/tokens.cases.json"},
               "witness": {"kind": "direct", "sources": ["witness/Tokens.java"], "classes": [O + "Tokens"]},
               "concerns": stated},
        "N5": {"interface": REQUIRED,
               "owns": ["what a parse still owes the Options: required options and groups, group selections"],
               "contract": {"lean": "contracts/Required.lean", "depends": ["harvest/lean/Cli.lean"],
                            "cases": "contracts/required.cases.json"},
               "witness": {"kind": "direct", "sources": ["witness/Required.java"], "classes": [O + "Required"]},
               "concerns": stated},
        "N6": {"interface": LOOKUP,
               "owns": ["finding options and their values among the options of a command line"],
               "contract": {"lean": "contracts/Lookup.lean", "depends": ["harvest/lean/Cli.lean"],
                            "cases": "contracts/lookup.cases.json"},
               "witness": {"kind": "direct", "sources": ["witness/Lookup.java"], "classes": [O + "Lookup"]},
               "concerns": stated},
    }
    p = {"kind": "split", "rationale": RATIONALE,
         "glue": {"sources": ["glue/TokenParse.java", "glue/LegacyTokens.java"],
                  "classes": [O + "TokenParse", O + "LegacyTokens"], "rewrites": REWRITES},
         "children": children,
         "oracle": {"sources": ["contracts/SplitOracle.java", "contracts/Recipes.java", "contracts/Show.java"],
                    "class": "examples.cli.n3.SplitOracle"}}
    with open(D + "/proposal.json", "w", encoding="utf-8") as f:
        json.dump(p, f, indent=1, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    main()
