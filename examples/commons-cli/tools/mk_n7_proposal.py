"""Write the N7 split (wave W2's help formatter) into scripted/N7-propose: proposal.json and
the children's cases. Deterministic: run from examples/commons-cli.

    python3 tools/mk_n7_proposal.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from gen_w1 import enc  # noqa: E402
from gen_w2 import HELP_SETS, TEXTS  # noqa: E402

D = "scripted/N7-propose"
O = "org.apache.commons.cli."
S = "Ljava/lang/String;"
OS = "Lorg/apache/commons/cli/Options;"
OP = "Lorg/apache/commons/cli/Option;"
OG = "Lorg/apache/commons/cli/OptionGroup;"
CMP = "Ljava/util/Comparator;"

WRAP = [O + f"Wrap.wrap({S}II{S}){S}", O + f"Wrap.wrapPos({S}II)I", O + f"Wrap.pad(I){S}", O + f"Wrap.rtrim({S}){S}"]
USAGE = [O + f"Usage.items({OS}{CMP}{S}{S}){S}", O + f"Usage.group({OG}{CMP}{S}{S}){S}"]
TABLE = [O + f"Table.prefix({OP}{S}{S}{S}{S}){S}"]


def I(n):
    return "I" + str(n)


def cases_wrap():
    c = []
    texts = TEXTS + [" a", "a ", "\ta", "a\n", "\n\n", "x" * 9 + " " + "y" * 9, "ab\rcd ef", "one two three four five six"]
    for ti, t in enumerate(texts):
        for w in (2, 3, 4, 5, 7, 10, 20, 40):
            for k in (-1, 0, 1, 2, 4, 8, 30):
                if (ti + w + k) % 2 == 0 or k == -1:
                    c.append({"sig": WRAP[0], "args": [enc(t), I(w), I(k), enc(["\n", "\r\n", "<br>", ""][(ti + k) % 4])]})
            for s in (0, 1, 3, 9):
                c.append({"sig": WRAP[1], "args": [enc(t), I(w), I(s)]})
        c.append({"sig": WRAP[1], "args": [enc(t), I(-3), I(0)]})
        c.append({"sig": WRAP[3], "args": [enc(t)]})
    for w in (0, 1, 5):
        c.append({"sig": WRAP[1], "args": ["N", I(w), I(0)]})
    for n in (-2, -1, 0, 1, 3, 12):
        c.append({"sig": WRAP[2], "args": [I(n)]})
    c.append({"sig": WRAP[3], "args": ["N"]})
    return c


def groups(spec):
    """(spec, key) for one option of each group of an Options recipe."""
    out = []
    for item in [x for x in spec[2:].split("~") if x]:
        if item.startswith("["):
            inner = item.strip("[]")
            inner = inner[2:] if inner.startswith("r!") else inner
            first = inner.split("@")[0].split("^")[0]
            f = dict((p.split("=", 1) + [""])[:2] for p in first.split("|"))
            out.append(f.get("o") if f.get("o") not in (None, "-") else f.get("l"))
    return out


OPTS = ["o=a", "o=a|l=alpha", "o=-|l=long", "o=b|n=1", "o=b|l=beta|n=1", "o=-|l=file|n=1", "o=f|n=1|an=FILE",
        "o=-|l=file|n=1|an=FILE", "o=x|n=1|an=", "o=-|l=x|n=1|an=", "o=D|n=-2|an=k=v", "o=o|n=1|oa", "o=m|l=mmm|n=2"]
CMPS = ["N", "XC:rev", "XC:len", "XC:ci"]


def cases_usage():
    c = []
    for si, spec in enumerate(HELP_SETS):
        for ci, cmp in enumerate(CMPS):
            for a, sep in (("arg", " "), ("val", "="), (None, None)):
                if (si + ci) % 2 == 0 or a == "arg":
                    c.append({"sig": USAGE[0], "args": ["X" + spec, cmp, enc(a), enc(sep)]})
            for k in groups(spec):
                c.append({"sig": USAGE[1], "args": ["Xg:" + spec + "#" + k, cmp, enc("arg"), enc(" ")]})
                c.append({"sig": USAGE[1], "args": ["Xg:" + spec + "#" + k, cmp, enc(None), enc("=")]})
    return c


def cases_table():
    c = []
    for o in OPTS:
        for op, lp, sep, a in (("-", "--", " ", "arg"), ("/", "//", "=", "val"), ("", "", "", ""), (None, None, None, None)):
            c.append({"sig": TABLE[0], "args": ["Xo:" + o, enc(op), enc(lp), enc(sep), enc(a)]})
    return c


def cases(doc, lit):
    return {"_doc": doc, "domain": {"ints": [0], "alphabet": "a", "max_len": 0}, "literal": lit,
            "samples_per_entry": 0, "entries": []}


HF = O + "HelpFormatter"
REWRITES = {HF: {
    "protected StringBuffer renderWrappedText(StringBuffer sb, int width,":
        "if (text == null) {\n    throw new NullPointerException(\"text\");\n}\n"
        "return sb.append(Wrap.wrap(text, width, nextLineTabStop, String.valueOf(getNewLine())));",
    "protected int findWrapPos(String text, int width, int startPos)": "return Wrap.wrapPos(text, width, startPos);",
    "protected String createPadding(int len)": "return Wrap.pad(len);",
    "protected String rtrim(String s)": "return Wrap.rtrim(s);",
    "protected StringBuffer renderOptions(StringBuffer sb, int width, Options options, int leftPad, int descPad)":
        "final String lpad = createPadding(leftPad);\n"
        "final String dpad = createPadding(descPad);\n"
        "final List<Option> optList = options.helpOptions();\n"
        "if (getOptionComparator() != null) {\n    Collections.sort(optList, getOptionComparator());\n}\n"
        "// the left column of every option, then the widest of them\n"
        "final List<String> left = new ArrayList<String>();\n"
        "int max = 0;\n"
        "for (final Option option : optList) {\n"
        "    final String prefix = lpad + Table.prefix(option, getOptPrefix(), getLongOptPrefix(), getLongOptSeparator(), getArgName());\n"
        "    left.add(prefix);\n"
        "    max = Math.max(max, prefix.length());\n"
        "}\n"
        "// each row: the column padded to the widest, the description wrapped under the description column\n"
        "for (int i = 0; i < optList.size(); i++) {\n"
        "    final StringBuilder row = new StringBuilder(left.get(i));\n"
        "    if (row.length() < max) {\n        row.append(createPadding(max - row.length()));\n    }\n"
        "    row.append(dpad);\n"
        "    if (optList.get(i).getDescription() != null) {\n        row.append(optList.get(i).getDescription());\n    }\n"
        "    renderWrappedText(sb, width, max + descPad, row.toString());\n"
        "    if (i + 1 < optList.size()) {\n        sb.append(getNewLine());\n    }\n"
        "}\n"
        "return sb;",
    "public void printUsage(PrintWriter pw, int width, String app, Options options)":
        "final String line = new StringBuilder(getSyntaxPrefix()).append(app).append(' ')\n"
        "        .append(Usage.items(options, getOptionComparator(), getArgName(), getLongOptSeparator())).toString();\n"
        "printWrapped(pw, width, line.indexOf(' ') + 1, line);",
}}

RATIONALE = (
    "HelpFormatter is an 1,100-line class whose text layout is a web of protected, overridable methods "
    "(renderWrappedText calls findWrapPos, rtrim and createPadding through this), whose options table builds its "
    "left column inline, and whose usage line is spread over printUsage, appendOptionGroup and appendOption. The "
    "split moves the wrapping algorithm into N8 Wrap (wrap, wrapPos, pad, rtrim, pure functions of their "
    "arguments), the usage items into N9 Usage (items, group) and the left column of the table into N10 Table "
    "(prefix). The glue rewrites the four text methods to delegate to Wrap (renderWrappedText appends Wrap.wrap "
    "with the formatter's new line), renderOptions as two passes (left columns and their widest, then rows padded "
    "to it with the description wrapped under it), and printUsage(pw, width, app, options) as the syntax prefix, "
    "the application and Usage.items. The printing methods and the settings keep their code. Results are the same "
    "as the original's on every case the roots pin.")


def main():
    os.makedirs(D + "/contracts", exist_ok=True)
    for name, doc, lit in [
        ("wrap", "Cases for N8 (Wrap), written out: 23 texts (blanks, tabs, new lines, carriage returns, words longer "
                 "than the line) at widths 2-40 with tab stops -1 to 30 and four new lines; wrap positions from "
                 "four starts, a negative width and a null text; padding of negative to 12; trimming.", cases_wrap()),
        ("usage", "Cases for N9 (Usage), written out: the items of twelve Options (groups, required groups and "
                  "options, argument names, long-only options) and the clause of each of their groups, with no "
                  "comparator and three, several argument names and separators, null ones.", cases_usage()),
        ("table", "Cases for N10 (Table), written out: thirteen options (short, long, both, with values, argument "
                  "names, empty argument names, optional values) with four prefix sets, null ones.", cases_table())]:
        with open(f"{D}/contracts/{name}.cases.json", "w", encoding="utf-8") as f:
            json.dump(cases(doc, lit), f, indent=1, ensure_ascii=False)
            f.write("\n")
        print(name, len(lit))
    stated = ["io:filesystem", "io:stderr", "network:java.net.URL.<init>"]
    dep = ["harvest/lean/Cli.lean"]
    children = {
        "N8": {"interface": WRAP, "owns": ["wrapping text at a width: break positions, indentation, padding, trimming"],
               "contract": {"lean": "contracts/Wrap.lean", "depends": dep, "cases": "contracts/wrap.cases.json"},
               "witness": {"kind": "direct", "sources": ["witness/Wrap.java"], "classes": [O + "Wrap"]},
               "concerns": stated},
        "N9": {"interface": USAGE, "owns": ["the items of a usage line: options and groups in order"],
               "contract": {"lean": "contracts/Usage.lean", "depends": dep + ["harvest/waves/W2/lean/Help.lean"],
                            "cases": "contracts/usage.cases.json"},
               "witness": {"kind": "direct", "sources": ["witness/Usage.java"], "classes": [O + "Usage"]},
               "concerns": stated},
        "N10": {"interface": TABLE, "owns": ["the left column of the options table"],
                "contract": {"lean": "contracts/Table.lean", "depends": dep, "cases": "contracts/table.cases.json"},
                "witness": {"kind": "direct", "sources": ["witness/Table.java"], "classes": [O + "Table"]},
                "concerns": stated},
    }
    p = {"kind": "split", "rationale": RATIONALE, "glue": {"sources": [], "classes": [], "rewrites": REWRITES},
         "children": children,
         "oracle": {"sources": ["contracts/HelpSplitOracle.java", "contracts/Recipes.java", "contracts/Show.java"],
                    "class": "examples.cli.n7.HelpSplitOracle"}}
    with open(D + "/proposal.json", "w", encoding="utf-8") as f:
        json.dump(p, f, indent=1, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    main()
