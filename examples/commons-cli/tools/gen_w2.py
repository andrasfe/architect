"""Write wave W2 (the help formatter): waves/W2/cases.json, evidence.json and wave.json.
Deterministic: run from examples/commons-cli.

    python3 tools/evidence.py tools/src/w2-evidence.json waves/W2/evidence.json SRC TEST
    python3 tools/gen_w2.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from gen_w1 import SETS, enc  # noqa: E402

P = "org.apache.commons.cli."
H = P + "HelpFormatter."
S = "Ljava/lang/String;"
OS = "Lorg/apache/commons/cli/Options;"
PW = "Ljava/io/PrintWriter;"
SB = "Ljava/lang/StringBuffer;"

SETTINGS = [("Width", "I"), ("LeftPadding", "I"), ("DescPadding", "I"), ("SyntaxPrefix", S), ("NewLine", S),
            ("OptPrefix", S), ("LongOptPrefix", S), ("LongOptSeparator", S), ("ArgName", S)]
R17 = [H + f"set{n}({d})V" for n, d in SETTINGS] + [H + f"get{n}(){d}" for n, d in SETTINGS] + \
      [H + "setOptionComparator(Ljava/util/Comparator;)V"]
R18 = [H + f"renderWrappedText({SB}II{S}){SB}", H + f"findWrapPos({S}II)I", H + f"createPadding(I){S}",
       H + f"rtrim({S}){S}", H + f"printWrapped({PW}I{S})V", H + f"printWrapped({PW}II{S})V"]
R19 = [H + f"renderOptions({SB}I{OS}II){SB}", H + f"printOptions({PW}I{OS}II)V"]
R20 = [H + f"printUsage({PW}I{S})V", H + f"printUsage({PW}I{S}{OS})V",
       H + f"printHelp({PW}I{S}{S}{OS}II{S})V", H + f"printHelp({PW}I{S}{S}{OS}II{S}Z)V"]
ROOTS = {"R17": R17, "R18": R18, "R19": R19, "R20": R20}
EVIDENCE = {"R17": ["E201", "E215", "E202", "E203"], "R18": ["E209", "E211", "E212", "E213", "E214"],
            "R19": ["E208", "E210"], "R20": ["E204", "E205", "E206", "E207"]}

FORMATTERS = ["h:", "h:w=40", "h:w=20;l=2;d=1", "h:s=Usage%e%s;n=%n;o=/;L=//;S=%e;a=val", "h:c=none",
              "h:c=rev", "h:c=len;l=0;d=0", "h:n=<br>;a=X"]
HELP_SETS = SETS + [
    "p:o=a|l=aaa|d=aaaaaaa~o=b|d=bbb%sbbb%sbbbbbbbbbbbbbbbb%sbbb~o=-|l=long|n=1|an=FILE|d=the%sfile%sto%sread",
    "p:o=x|n=1|an=|d=empty%sarg%sname~o=y|l=why|n=1|d=a%sdescription%sthat%sis%squite%slong%sand%swill%swrap%sover%sseveral%slines%sof%sthe%shelp",
    "p:[r!o=x|d=extract^o=c|d=create]~o=f|l=file|n=1|an=F~o=v|r|d=verbose",
    "p:o=B|d=Upper~o=a|d=lower~o=-|l=Zeta|d=last~[o=m|l=mmm|n=-2|an=k=v^o=-|l=nnn]"]
TEXTS = ["", "a", "Thisisatest.", "This is a test.",
         "The quick brown fox jumps over the lazy dog and keeps running far far away from here",
         "aaaaaa\t aaaaaa", "line one\nline two\n\nline four", "  leading and trailing  ", "x" * 50,
         "a\r\nb", "tab\there and there", "x y", "   ", "endsnl\n", "word  word   word    word"]
WIDTHS = [2, 3, 5, 7, 10, 20, 40, 80]
TABS = [0, 1, 2, 4, 8, 30]


def I(n):
    return "I" + str(n)


def cases():
    c = []
    vals = {"I": [2, 10, 74, 200], S: ["", "use: ", "\n", "\r\n", "--", "=", None]}
    for h in FORMATTERS:
        for n, d in SETTINGS:
            c.append({"sig": H + f"get{n}(){d}", "args": ["X" + h]})
            for v in vals[d]:
                if d == "I" and n != "Width" and v == 2:
                    v = 0
                c.append({"sig": H + f"set{n}({d})V", "args": ["X" + h, I(v) if d == "I" else enc(v)]})
        for cmp in ("N", "XC:rev", "XC:len"):
            c.append({"sig": R17[-1], "args": ["X" + h, cmp]})
    # text
    for i, h in enumerate(FORMATTERS):
        for ti, t in enumerate(TEXTS + [None]):
            for w in WIDTHS:
                for tab in TABS:
                    if (ti + w + tab + i) % 3 == 0:
                        sb = "Xb:" if (w + tab) % 2 == 0 else "Xb:pre%s"
                        c.append({"sig": R18[0], "args": ["X" + h, sb, I(w), I(tab), enc(t)]})
                if i < 2:
                    for start in (0, 1, 5):
                        c.append({"sig": R18[1], "args": ["X" + h, enc(t), I(w), I(start)]})
                if (ti + w + i) % 2 == 0:
                    c.append({"sig": R18[4], "args": ["X" + h, "Xw:", I(w), enc(t)]})
                    c.append({"sig": R18[5], "args": ["X" + h, "Xw:", I(w), I(TABS[(ti + w) % len(TABS)]), enc(t)]})
        for n in (-1, 0, 1, 7):
            c.append({"sig": R18[2], "args": ["X" + h, I(n)]})
        for s in (None, "", "a  ", " a\t\n", "   ", "a b"):
            c.append({"sig": R18[3], "args": ["X" + h, enc(s)]})
    # options, usage, help
    for i, h in enumerate(FORMATTERS):
        for si, o in enumerate(HELP_SETS):
            for w in (10, 40, 74):
                for l, d in ((0, 0), (1, 3), (3, 1)):
                    if (si + w + l + i) % 2 == 0:
                        c.append({"sig": R19[0], "args": ["X" + h, "Xb:" if l else "Xb:pre", I(w), "X" + o, I(l), I(d)]})
                    else:
                        c.append({"sig": R19[1], "args": ["X" + h, "Xw:", I(w), "X" + o, I(l), I(d)]})
                for app in ("app", "my-app"):
                    c.append({"sig": R20[1], "args": ["X" + h, "Xw:", I(w), enc(app), "X" + o]})
        for syn in ("app", "app [options] file", "a b c d e f g h i j k l m n o p q r s t u v w x y z", ""):
            for w in (5, 20, 74):
                c.append({"sig": R20[0], "args": ["X" + h, "Xw:", I(w), enc(syn)]})
        hdrs = [None, "", "  ", "Header text that is long enough to wrap at the smaller widths"]
        for k, syn in enumerate(["app", "", None, "app [opts] files"]):
            for j, hdr in enumerate(hdrs):
                o = HELP_SETS[(i + j + k) % len(HELP_SETS)]
                ftr = hdrs[(j + k) % 4]
                w = (20, 40, 74)[(j + k + i) % 3]
                base = ["X" + h, "Xw:", I(w), enc(syn), enc(hdr), "X" + o, I(1), I(3), enc(ftr)]
                c.append({"sig": R20[2], "args": base})
                c.append({"sig": R20[3], "args": base + ["Z" + str((j + k) % 2)]})
    return c


TYPES = [P + "HelpFormatter", "java.io.PrintWriter", "java.lang.StringBuffer", "java.util.Comparator"]
OBSERVERS = ["java.lang.StringBuffer.toString()" + S]


def main():
    lit = cases()
    with open("waves/W2/cases.json", "w", encoding="utf-8") as f:
        json.dump({"_doc": "Cases for R17-R20 (wave W2), all written out (tools/gen_w2.py): every setting read and set "
                           "on eight formatters (defaults, widths, paddings, prefixes, new lines, separators, argument "
                           "names, no or two other comparators) with typical, empty and null values; wrapping 16 texts "
                           "(empty, one word longer than the line, spaces, tabs, new lines, carriage returns, leading "
                           "and trailing blanks, null) at widths 2-80 and tab stops 0-30 into empty and non-empty "
                           "buffers and printed; wrap positions, padding, trimming; the options of twelve Options at "
                           "three widths and paddings rendered and printed; usage lines with and without Options; "
                           "printHelp with empty, blank, null and long headers, footers and syntaxes.",
                   "domain": {"ints": [0], "alphabet": "a", "max_len": 0}, "literal": lit, "samples_per_entry": 0,
                   "entries": []}, f, indent=1, ensure_ascii=False)
        f.write("\n")
    print(len(lit))
    ev = json.load(open("waves/W2/evidence.json", encoding="utf-8"))["evidence"]
    oracle = ["oracle/examples/cli/w2/HelpOracle.java", "oracle/examples/cli/w2/Recipes.java",
              "oracle/examples/cli/w2/Show.java"]
    wave = {
        "_doc": "Wave W2 of the Commons CLI 1.4 run: HelpFormatter (its settings, wrapping text, the options table, "
                "usage lines and the whole help) on a given PrintWriter. The printHelp overloads that print to "
                "System.out are left out (standard output is not observed). Written by tools/gen_w2.py.",
        "name": "W2",
        "boundary": {"entries": [e for r in ROOTS.values() for e in r], "types": TYPES, "observers": OBSERVERS,
                     "exceptions": []},
        "group": {"oracle_class": "examples.cli.w2.HelpOracle", "cases": "cases.json"},
        "roots": {r: {"lean": f"statements/{r}.lean", "depends": ["harvest/lean/Cli.lean", "lean/Help.lean"],
                      "entries": ROOTS[r], "evidence": EVIDENCE[r], "oracle_sources": oracle} for r in ROOTS},
        "evidence": ev,
        "observations": {
            "HelpFormatter (R17-R20)": {
                "settings": "pinned: each getter's value (defaults included); a setter sets its setting and no other",
                "rendered text": "pinned: renderWrappedText, renderOptions, findWrapPos, createPadding, rtrim exactly",
                "printed text": "pinned: what each print method writes, in terms of the rendered text and the usage line",
                "createPadding of a negative length": "free (the original throws NegativeArraySizeException)",
                "a width below 2": "not admitted (the original wraps forever)",
                "exception message": "free (unobservable channel)",
                "printHelp to System.out": "not in the boundary (standard output is not observed)"}},
    }
    with open("waves/W2/wave.json", "w", encoding="utf-8") as f:
        json.dump(wave, f, indent=1, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    main()
