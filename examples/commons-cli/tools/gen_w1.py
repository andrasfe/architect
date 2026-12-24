"""Write wave W1's cases (waves/W1/cases.json) and the wave's entry lists for wave.json.
Deterministic: run from examples/commons-cli.

    python3 tools/gen_w1.py
"""
import json
import random

P = "org.apache.commons.cli."
S = "Ljava/lang/String;"
SA = "[Ljava/lang/String;"
OS = "Lorg/apache/commons/cli/Options;"
O = "Lorg/apache/commons/cli/Option;"
CL = "Lorg/apache/commons/cli/CommandLine;"
PR = "Ljava/util/Properties;"
CB = "Lorg/apache/commons/cli/CommandLine$Builder;"


def enc(s):
    return "N" if s is None else "S" + "".join(f"{ord(c):04x}" for c in s)


def arr(ts):
    return "N" if ts is None else "VLjava/lang/String;{" + ",".join(enc(t) for t in ts) + "}"


PARSE = [f"({OS}{SA}){CL}", f"({OS}{SA}{PR}){CL}", f"({OS}{SA}Z){CL}", f"({OS}{SA}{PR}Z){CL}"]
R10 = [P + "DefaultParser.parse" + d for d in PARSE]
R11 = [P + "Parser.parse" + d for d in PARSE]
FLAT = f"({OS}{SA}Z){SA}"
R12 = [P + c + ".flatten" + FLAT for c in ("BasicParser", "GnuParser", "PosixParser")]
CLQ = [("hasOption", f"({S})Z"), ("hasOption", "(C)Z"), ("getOptionValue", f"({S}){S}"), ("getOptionValue", f"(C){S}"),
       ("getOptionValue", f"({S}{S}){S}"), ("getOptionValue", f"(C{S}){S}"), ("getOptionValues", f"({S}){SA}"),
       ("getOptionValues", f"(C){SA}"), ("getOptionProperties", f"({S}){PR}"), ("getArgs", f"(){SA}"),
       ("getArgList", "()Ljava/util/List;"), ("getOptions", "()[" + O), ("getParsedOptionValue", f"({S})Ljava/lang/Object;"),
       ("getOptionObject", f"({S})Ljava/lang/Object;"), ("getOptionObject", "(C)Ljava/lang/Object;")]
R13 = [P + "CommandLine." + m + d for m, d in CLQ]
R14 = [P + "CommandLine$Builder.addOption" + f"({O}){CB}", P + "CommandLine$Builder.addArg" + f"({S}){CB}",
       P + "CommandLine$Builder.build" + f"(){CL}"]
R15 = [P + "TypeHandler." + m + d for m, d in [
    ("createValue", f"({S}Ljava/lang/Object;)Ljava/lang/Object;"), ("createValue", f"({S}Ljava/lang/Class;)Ljava/lang/Object;"),
    ("createNumber", f"({S})Ljava/lang/Number;"), ("createDate", f"({S})Ljava/util/Date;"), ("createURL", f"({S})Ljava/net/URL;"),
    ("createFile", f"({S})Ljava/io/File;"), ("createFiles", f"({S})[Ljava/io/File;")]]
R16 = [P + "TypeHandler." + m + d for m, d in [
    ("createObject", f"({S})Ljava/lang/Object;"), ("createClass", f"({S})Ljava/lang/Class;")]]
ROOTS = {"R10": R10, "R11": R11, "R12": R12, "R13": R13, "R14": R14, "R15": R15, "R16": R16}

SETS = [
    "p:o=a|l=alpha~o=b|l=beta|n=1~o=c|l=charlie|n=2~o=-|l=alps~o=D|n=-2|s=3d~o=e|n=1|oa~o=f|l=file|n=1|an=FILE",
    "p:o=a|r~o=b|n=1|r~[r!o=x^o=y]~o=v|l=verbose",
    "p:[o=x|l=extract^o=c|l=create]~o=f|l=file|n=1~o=v",
    "p:o=-|l=verbose~o=-|l=version~o=-|l=verb~o=v|n=1~o=n|l=num|n=-2",
    "p:o=D|n=2|s=3d~o=P|n=-2~o=x|n=1",
    "p:",
    "p:o=a~o=b~o=c|n=1~o=1~o=t|l=t|n=1",
    "p:o=o|n=1|oa~o=m|l=multi|n=-2|oa~o=k|n=1|r",
]
VOCAB = ["-a", "--alpha", "--al", "-ab", "-abc", "-bvalue", "-b=val", "--beta=val", "--beta", "-b", "-c", "c1", "c2",
         "-Dk=v", "-D", "k=v", "-Dkey", "x", "y", "-x", "-y", "-xv", "-", "--", "-1", "-1.5", "foo", "\"quoted\"", "\"a\"b\"",
         "-z", "--zz", "--=x", "-=", "---a", "-alpha", "-verb", "--ver", "--verb", "--verbose", "-version", "-v", "-n", "--num",
         "-f", "--file", "--file=f.txt", "-ffile", "-e", "-eval", "-o", "-ovalue", "-m", "--multi", "--mul", "-k", "kval",
         "-P", "-Pa=b", "-t", "--t", "-t5", "-1t", "-xc", "--extract", "--create", "-cx", "-a1", "-tb"]
PROPS = ["r:", "r:a=true", "r:b=val", "r:zz=1", "r:f=x;v=yes", "r:D=k%ev", "r:x=1;y=no", "r:verbose=TRUE;num=3",
         "r:k=kv;o=", "r:alpha=1;e=ev", "r:t=9;c=cv"]
PARSERS = ["Xd:", "XB:", "XG:", "XX:"]


def parse_cases(rnd):
    c = []
    fixed = [[], None, ["--"], ["-"], ["--", "-a"], ["foo", "-a"], ["-a", "foo", "-b", "v"], ["-ab"], ["-abc", "x"],
             ["--alpha", "--", "--beta"], ["-Dk=v", "-Dx=y"], ["-D", "k=v", "-D", "a"], ["--ver"], ["--verb"], ["-verb"],
             ["-b"], ["-c", "one"], ["-k"], ["-xy"], ["-x", "-y"], ["-tb", "-t"], ["-1"], ["-b", "-1"], ["-b", "-1.5x"]]
    for si, s in enumerate(SETS):
        vecs = [list(v) if v is not None else None for v in fixed]
        for _ in range(36):
            vecs.append([rnd.choice(VOCAB) for _ in range(rnd.randint(0, 5))])
        for vi, v in enumerate(vecs):
            for p in PARSERS:
                owner = "DefaultParser" if p == "Xd:" else "Parser"
                k = (si + vi) % 4
                d = PARSE[k]
                args = [p, "X" + s, arr(v)]
                if "Properties" in d:
                    args.append("X" + PROPS[(si * 7 + vi) % len(PROPS)])
                if d.endswith(f"Z){CL}"):
                    args.append("Z" + str((vi // 4) % 2))
                c.append({"sig": P + owner + ".parse" + d, "args": args})
                if vi < 12 or vi % 3 == 0:   # the plain form too, so each vector meets each parser plainly
                    c.append({"sig": P + owner + ".parse" + PARSE[0], "args": [p, "X" + s, arr(v)]})
            if v is not None and (vi % 2 == 0):
                for cls, rcv in (("BasicParser", "XB:"), ("GnuParser", "XG:"), ("PosixParser", "XX:")):
                    for z in ("Z0", "Z1"):
                        c.append({"sig": P + cls + ".flatten" + FLAT, "args": [rcv, "X" + s, arr(v), z]})
    return c


CLS = ["l:", "l:#a;b", "l:o=a|l=alpha~o=b|n=1|v=bv#rest", "l:o=D|n=-2|v=k1;v1;k2#",
       "l:o=D|n=-2|v=k1;v1~o=D|n=-2|v=k2#x", "l:o=n|l=num|n=1|t=N|v=42~o=d|n=1|t=N|v=1.5~o=e|n=1|t=N|v=zz",
       "l:o=f|n=1|t=F|v=a.txt~o=u|n=1|t=U|v=http://x.org/a~o=w|n=1|t=U|v=nourl~o=c|n=1|t=C|v=java.lang.String",
       "l:o=k|n=1|t=C|v=no.Such~o=s|n=1|t=S|v=str~o=z|n=1|t=D|v=2020", "l:o=-|l=long|n=2|v=x;y~o=q|n=1|v=only#p;q",
       "l:o=a|v=~o=a|n=1|v=second", "l:o=g|n=1|t=O|v=java.util.ArrayList~o=h|n=1|t=O|v=nope.X"]
NAMES = ["a", "-a", "--a", "alpha", "--alpha", "b", "D", "-D", "n", "num", "d", "e", "f", "u", "w", "c", "k", "s", "z",
         "long", "q", "g", "h", "x", "", "-", "--"]


def cl_cases():
    c = []
    for r in CLS:
        for m, d in CLQ:
            if d.startswith("()"):
                c.append({"sig": P + "CommandLine." + m + d, "args": ["X" + r]})
            elif d.startswith("(C"):
                for n in ("a", "D", "n", "q", "z", "x"):
                    args = ["X" + r, f"C{ord(n):04x}"] + ([enc("dflt")] if d.startswith(f"(C{S}") else [])
                    c.append({"sig": P + "CommandLine." + m + d, "args": args})
            else:
                for n in NAMES:
                    args = ["X" + r, enc(n)] + ([enc("dflt")] if d.startswith(f"({S}{S}") else [])
                    c.append({"sig": P + "CommandLine." + m + d, "args": args})
    for o in ["o:o=a", "o:o=-|l=long|n=1|v=x", "o:o=b|n=-2|v=1;2"]:
        c.append({"sig": R14[0], "args": ["Xb:", "X" + o]})
    for a in ["x", "", "-a", None]:
        c.append({"sig": R14[1], "args": ["Xb:", enc(a)]})
    c.append({"sig": R14[2], "args": ["Xb:"]})
    return c


def th_cases():
    c = []
    nums = ["1", "-2", "1.5", "abc", ".5", "1e3", "", "9223372036854775807", "9223372036854775808", "0x10", "-0.0", "NaN",
            "1.2.3", " 3", "+4", None]
    urls = ["http://x.org/a", "notaurl", "file:/tmp/x", "https://a.b:8080/p?q=1#f", "", "mailto:a@b.c", "jar:x"]
    files = ["a.txt", "/tmp/x", "", "dir/sub/", "./a/../b"]
    classes = ["java.lang.String", "java.util.ArrayList", "java.util.Vector", "no.such.Class", "java.lang.Integer",
               "java.util.List", "", "java.lang.Object[]", "int"]
    sig = lambda m: [e for e in R15 + R16 if e.split(".")[-1].startswith(m + "(")]
    for n in nums:
        c.append({"sig": sig("createNumber")[0], "args": [enc(n)]})
    for u in urls:
        c.append({"sig": sig("createURL")[0], "args": [enc(u)]})
    for f in files:
        c.append({"sig": sig("createFile")[0], "args": [enc(f)]})
        c.append({"sig": sig("createFiles")[0], "args": [enc(f)]})
        c.append({"sig": sig("createDate")[0], "args": [enc(f)]})
    for k in classes:
        if k != "java.lang.Object[]":
            c.append({"sig": sig("createClass")[0], "args": [enc(k)]})
        if k in ("java.lang.String", "java.util.ArrayList", "java.util.Vector", "no.such.Class", "java.lang.Integer", "java.util.List", ""):
            c.append({"sig": sig("createObject")[0], "args": [enc(k)]})
    for code in "SNOCFEUD":
        for v in {"S": ["s"], "N": ["7", "2.5", "x"], "O": ["java.util.ArrayList", "no.X"], "C": ["java.lang.String", "no.X"],
                  "F": ["f.txt"], "E": ["g.txt"], "U": ["http://x.org/", "bad"], "D": ["2020"]}[code]:
            for e in sig("createValue"):
                c.append({"sig": e, "args": [enc(v), "Xc:" + code]})
    c.append({"sig": sig("createValue")[1], "args": [enc("v"), "N"]})
    c.append({"sig": sig("createValue")[1], "args": [enc("v"), "Xc:" + "D"]})
    return c


def main():
    rnd = random.Random(20261208)
    lit = parse_cases(rnd) + cl_cases() + th_cases()
    with open("waves/W1/cases.json", "w", encoding="utf-8") as f:
        json.dump({"_doc": "Cases for R10-R16 (wave W1), all written out (tools/gen_w1.py): each of the four parsers on eight Options (long and short names, values, optional values, unlimited values with a separator, required options and groups, groups, partial long names that are ambiguous, Java properties, an empty set, digits as names, a name that is short and long at once) with 24 fixed and 36 seeded token vectors over 70 tokens (concatenations, '=' values, negative numbers, quotes, '-', '--', unknown names), every overload with stopAtNonOption both ways and eleven sets of default properties; the three flatten strategies on half of them; every CommandLine query on eleven command lines (values, Java properties, every value type, a missing class, a bad URL, a bad number) with 27 names; CommandLine.Builder; every TypeHandler conversion on typical and malformed input.",
                   "domain": {"ints": [0], "alphabet": "a", "max_len": 0}, "literal": lit, "samples_per_entry": 0,
                   "entries": []}, f, indent=1, ensure_ascii=False)
        f.write("\n")
    print(len(lit))
    write_wave()


TYPES = [P + t for t in ("CommandLine", "CommandLine$Builder", "DefaultParser", "Parser", "BasicParser", "GnuParser",
                         "PosixParser", "TypeHandler", "MissingOptionException", "MissingArgumentException",
                         "UnrecognizedOptionException", "AmbiguousOptionException")] + [
    "java.util.Properties", "java.io.File", "java.net.URL"]
OBSERVERS = [P + "CommandLine.getOptions()[" + O, P + "CommandLine.getArgList()Ljava/util/List;",
             P + "CommandLine$Builder.build()" + CL, "java.util.Properties.toString()" + S,
             "java.io.File.getPath()" + S, "java.net.URL.toExternalForm()" + S]
EXCEPTIONS = [P + t for t in ("MissingOptionException", "MissingArgumentException", "UnrecognizedOptionException",
                              "AmbiguousOptionException")]
EVIDENCE = {"R10": ["E101", "E102", "E103", "E104", "E105", "E106", "E107", "E108"],
            "R11": ["E101", "E104", "E105", "E106", "E107", "E108", "E109"],
            "R12": ["E110", "E111", "E112", "E113"], "R13": [f"E{i}" for i in range(114, 121)],
            "R14": ["E126"], "R15": ["E121", "E122", "E123", "E124"], "R16": ["E125"]}
ORACLE = ["oracle/examples/cli/w1/ParseOracle.java", "oracle/examples/cli/w1/Recipes.java",
          "oracle/examples/cli/w1/Show.java"]


def write_wave():
    ev = json.load(open("waves/W1/evidence.json", encoding="utf-8"))["evidence"]
    entries = [e for r in ROOTS.values() for e in r]
    wave = {
        "_doc": "Wave W1 of the Commons CLI 1.4 run: the four command-line parsers (DefaultParser and the legacy "
                "Parser with Basic, Gnu and Posix flattening), CommandLine and its Builder, and TypeHandler's "
                "conversions. Written by tools/gen_w1.py.",
        "name": "W1",
        "boundary": {"entries": entries, "types": TYPES, "observers": OBSERVERS, "exceptions": EXCEPTIONS},
        "group": {"oracle_class": "examples.cli.w1.ParseOracle", "cases": "cases.json"},
        "roots": {r: {"lean": f"statements/{r}.lean", "depends": ["harvest/lean/Cli.lean", "lean/Parse.lean"],
                      "entries": ROOTS[r], "evidence": EVIDENCE[r], "oracle_sources": ORACLE} for r in ROOTS},
        "evidence": ev,
        "observations": {
            "parsers (R10-R12)": {
                "command line": "pinned: the options in order with their values and the left-over arguments in order, "
                                "or the exact ParseException subclass",
                "exception message": "free (unobservable channel)",
                "flatten": "pinned: the tokens; BasicParser returns its argument array itself",
                "arguments array": "pinned unchanged",
                "Options after a parse": "free (the legacy parsers reset and fill the Options' own options' values; "
                                         "both kinds set group selections)"},
            "CommandLine (R13, R14)": {
                "queries": "pinned: every answer, except a value getter called with a hyphenated name (free)",
                "getOptionObject's message on standard error": "free (unobservable channel)",
                "Builder": "pinned: returns itself, the item added last"},
            "TypeHandler (R15, R16)": {
                "conversions": "pinned: value or exception type as the Javadoc states",
                "createValue with a type outside PatternOptionBuilder's": "free"}},
    }
    with open("waves/W1/wave.json", "w", encoding="utf-8") as f:
        json.dump(wave, f, indent=1, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    main()
