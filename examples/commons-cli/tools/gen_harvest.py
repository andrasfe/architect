"""Write the harvest inputs of the Commons CLI 1.4 run (boundary.json, harvest/statements.json,
harvest/cases.json) from the lists below. Deterministic: run it from examples/commons-cli.

    python3 tools/gen_harvest.py
"""
import itertools
import json

P = "org.apache.commons.cli."
S = "Ljava/lang/String;"
O = "Lorg/apache/commons/cli/Option;"
B = "Lorg/apache/commons/cli/Option$Builder;"
OS = "Lorg/apache/commons/cli/Options;"
G = "Lorg/apache/commons/cli/OptionGroup;"


def enc(s):
    return "N" if s is None else "S" + "".join(f"{ord(c):04x}" for c in s)


def ch(c):
    return f"C{ord(c):04x}"


def dump(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=1, ensure_ascii=False)
        f.write("\n")


# ------------------------------------------------------------------ entries per root
GETTERS = [("getId", "()I"), ("getOpt", "()" + S), ("getType", "()Ljava/lang/Object;"), ("getLongOpt", "()" + S),
           ("hasOptionalArg", "()Z"), ("hasLongOpt", "()Z"), ("hasArg", "()Z"), ("getDescription", "()" + S),
           ("isRequired", "()Z"), ("getArgName", "()" + S), ("hasArgName", "()Z"), ("hasArgs", "()Z"),
           ("getValueSeparator", "()C"), ("hasValueSeparator", "()Z"), ("getArgs", "()I")]
SETTERS = [("setType", "(Ljava/lang/Object;)V"), ("setType", "(Ljava/lang/Class;)V"), ("setLongOpt", f"({S})V"),
           ("setOptionalArg", "(Z)V"), ("setDescription", f"({S})V"), ("setRequired", "(Z)V"),
           ("setArgName", f"({S})V"), ("setArgs", "(I)V"), ("setValueSeparator", "(C)V")]
VALUES = [("getValue", "()" + S), ("getValue", "(I)" + S), ("getValue", f"({S}){S}"), ("getValues", "()[" + S),
          ("getValuesList", "()Ljava/util/List;")]
IDENTITY = [("toString", "()" + S), ("equals", "(Ljava/lang/Object;)Z"), ("hashCode", "()I"),
            ("clone", "()Ljava/lang/Object;"), ("addValue", f"({S})Z")]
BUILDER = [("argName", f"({S}){B}"), ("desc", f"({S}){B}"), ("longOpt", f"({S}){B}"), ("numberOfArgs", f"(I){B}"),
           ("optionalArg", f"(Z){B}"), ("required", f"(){B}"), ("required", f"(Z){B}"), ("type", f"(Ljava/lang/Class;){B}"),
           ("valueSeparator", f"(){B}"), ("valueSeparator", f"(C){B}"), ("hasArg", f"(){B}"), ("hasArg", f"(Z){B}"),
           ("hasArgs", f"(){B}"), ("build", f"(){O}")]
GROUP = [("addOption", f"({O}){G}"), ("getNames", "()Ljava/util/Collection;"), ("getOptions", "()Ljava/util/Collection;"),
         ("setSelected", f"({O})V"), ("getSelected", "()" + S), ("setRequired", "(Z)V"), ("isRequired", "()Z"),
         ("toString", "()" + S)]
ADD = [("addOptionGroup", f"({G}){OS}"), ("addOption", f"({S}{S}){OS}"), ("addOption", f"({S}Z{S}){OS}"),
       ("addOption", f"({S}{S}Z{S}){OS}"), ("addRequiredOption", f"({S}{S}Z{S}){OS}"), ("addOption", f"({O}){OS}"),
       ("getOptions", "()Ljava/util/Collection;"), ("getRequiredOptions", "()Ljava/util/List;"), ("toString", "()" + S)]
LOOKUP = [("getOption", f"({S}){O}"), ("getMatchingOptions", f"({S})Ljava/util/List;"), ("hasOption", f"({S})Z"),
          ("hasLongOption", f"({S})Z"), ("hasShortOption", f"({S})Z"), ("getOptionGroup", f"({O}){G}")]
PENDING = [("create", f"(C){O}"), ("create", f"(){O}"), ("create", f"({S}){O}")]
PATTERN = [("getValueClass", "(C)Ljava/lang/Object;"), ("isValueCode", "(C)Z"), ("parsePattern", f"({S}){OS}")]


def sigs(owner, ms):
    return [P + owner + "." + m + d for m, d in ms]


ROOTS = {
    "R1": sigs("Option", [("builder", f"(){B}"), ("builder", f"({S}){B}")]) + sigs("Option$Builder", BUILDER),
    "R2": sigs("Option", GETTERS + SETTERS),
    "R3": sigs("Option", VALUES),
    "R4": sigs("Option", IDENTITY),
    "R5": sigs("OptionGroup", GROUP),
    "R6": sigs("Options", ADD),
    "R7": sigs("Options", LOOKUP),
    "R8": sigs("OptionBuilder", PENDING),
    "R9": sigs("PatternOptionBuilder", PATTERN),
}
EVIDENCE = {"R1": ["E1", "E2", "E3", "E4", "E5"], "R2": ["E6", "E7", "E8", "E9"], "R3": ["E10", "E11", "E12"],
            "R4": ["E13", "E14", "E15", "E16"], "R5": ["E17", "E18", "E19"], "R6": ["E20", "E21", "E22", "E26", "E33"],
            "R7": ["E23", "E24", "E25", "E27"], "R8": ["E28", "E29", "E30"], "R9": ["E31", "E32"]}
ORACLE = ["harvest/oracle/examples/cli/" + f for f in ("RootOracle.java", "Recipes.java", "Show.java", "Pending.java")]

OBSERVERS = [
    P + "Option.getOpt()" + S, P + "Option.getLongOpt()" + S, P + "Option.getDescription()" + S,
    P + "Option.getArgName()" + S, P + "Option.getArgs()I", P + "Option.isRequired()Z", P + "Option.hasOptionalArg()Z",
    P + "Option.getValueSeparator()C", P + "Option.getType()Ljava/lang/Object;", P + "Option.getValuesList()Ljava/util/List;",
    P + "Option$Builder.build()" + O,
    P + "OptionGroup.getOptions()Ljava/util/Collection;", P + "OptionGroup.getSelected()" + S, P + "OptionGroup.isRequired()Z",
    P + "Options.getOptions()Ljava/util/Collection;", P + "Options.getRequiredOptions()Ljava/util/List;",
    P + "Options.toString()" + S,
    "java.util.Collection.toArray()[Ljava/lang/Object;",
    "java.lang.Class.getName()" + S,
]
TYPES = [P + t for t in ("Option", "Option$Builder", "OptionGroup", "Options",
                         "AlreadySelectedException", "ParseException")] + ["java.util.Collection", "java.lang.Class"]
EXCEPTIONS = [P + "AlreadySelectedException", P + "ParseException"]

# ------------------------------------------------------------------ objects
OPTIONS = [
    "o:o=a|l=alpha|d=Alpha", "o:o=b|d=Bee|n=1|an=file", "o:o=-|l=verbose|d=talk%smore",
    "o:o=D|n=-2|v=k;v|s=3d|d=props", "o:o=x|l=ex|n=2|oa|r|an=|t=N|v=1;2", "o:o=z|t=-",
    "o:o=q|l=quiet|n=1|t=F|v=only", "o:o=-", "o:o=|l=empty", "o:o=?|d=help", "o:o=@|n=1|v=x",
    "o:o=long_name|l=other|n=3|v=a;b;c|s=2c|an=item", "o:o=n|l=num|n=1|t=O|r|d=", "o:o=$|l=dollar|n=-2|oa|v=p;q;r",
]
BUILDERS = ["b:o=a", "b:", "b:o=b|l=bee|d=B|n=2|oa|r|an=x|t=N|s=3b", "b:o=-|l=onlylong", "b:o=c|t=-", "b:o=d|d=desc|n=-2"]
GROUPS = ["g:", "g:o=a|d=A^o=b|d=B", "g:r!o=a^o=-|l=long|d=L", "g:o=a^o=b@a", "g:o=a|d=one^o=a|d=two",
          "g:r!o=f|l=file|r^o=d|l=dir@d"]
OPTSETS = ["p:", "p:o=a|l=alpha~o=b|l=beta|n=1|r~o=-|l=alps", "p:o=a~[r!o=x^o=y]~o=c|r",
           "p:o=v|l=verbose~o=-|l=version~o=-|l=verb", "p:o=a|r~o=a|r|d=again", "p:[o=f|l=file^o=-|l=dir@f]~o=g|l=go",
           "p:o=a|l=all~o=A|l=almost-all~o=b|l=block-size|n=1~[r!o=x|l=extract^o=c|l=create]"]
NAMES = [None, "", "a", "b", "-a", "--a", "alpha", "--alpha", "al", "-al", "--al", "alp", "verb", "-verb", "--version",
         "version", "x", "-", "--", "---a", "A", "almost", "block", "file", "--dir", "f", "c", "q", "long_name"]
ARGNAMES = [None, "", "file", "x y"]
SHORTNAMES = [None, "a", "b", "z", "?", "@", "-", " ", "\"", "ab", "a-b", "a_b", "$", "1", "long", "é", "x y"]
CHARS = [chr(c) for c in range(32, 127)] + ["é", "\u0000"]
CLASSES = ["c:S", "c:N", "c:O", "c:F", "c:C", "c:U", "c:D", "c:E", "N"]
BOOLS = ["Z0", "Z1"]
INTS = [-3, -2, -1, 0, 1, 2, 3, 7]
PENDINGS = ["", "L=longer", "A|D=described", "N=argn|M=3|R", "S|O|T=N", "S=3a|OM=2|R0|L=lo", "M|R1|A0", "OM|T=-",
            "TO=F|D=d|L=lo|N=n", "A1|S=2c"]
PATTERNS = ["", "a", "abc", "a:b@cde>f+n%t/m*z#", "vp:!f/", "!a", "a!b:", "aa", "a b", " ", "a-", "%a", "a%:",
            "x!%y", "@", "a!!", "ab!c<d*", "é", "a?b@"]


def lit(cases, sig, *args):
    cases.append({"sig": sig, "args": list(args)})


def harvest_cases():
    c = []
    opt = lambda m, d: P + "Option." + m + d
    for r in OPTIONS:
        for m, d in GETTERS + VALUES[:1] + VALUES[3:] + IDENTITY[:1] + IDENTITY[2:4]:
            lit(c, opt(m, d), "X" + r)
        for i in (-1, 0, 1, 2, 5):
            lit(c, opt("getValue", "(I)" + S), "X" + r, f"I{i}")
        for dflt in (None, "dflt"):
            lit(c, opt("getValue", f"({S}){S}"), "X" + r, enc(dflt))
        lit(c, opt("addValue", f"({S})Z"), "X" + r, enc("v"))
        for other in OPTIONS[:8] + [r]:
            lit(c, opt("equals", "(Ljava/lang/Object;)Z"), "X" + r, "X" + other)
        lit(c, opt("equals", "(Ljava/lang/Object;)Z"), "X" + r, "N")
        lit(c, opt("equals", "(Ljava/lang/Object;)Z"), "X" + r, enc("a"))
        for k in CLASSES:
            lit(c, opt("setType", "(Ljava/lang/Class;)V"), "X" + r, "X" + k if k != "N" else "N")
            lit(c, opt("setType", "(Ljava/lang/Object;)V"), "X" + r, "X" + k if k != "N" else "N")
        lit(c, opt("setType", "(Ljava/lang/Object;)V"), "X" + r, enc("java.lang.String"))
        for s in (None, "", "longer", "verbose"):
            lit(c, opt("setLongOpt", f"({S})V"), "X" + r, enc(s))
            lit(c, opt("setDescription", f"({S})V"), "X" + r, enc(s))
        for s in ARGNAMES:
            lit(c, opt("setArgName", f"({S})V"), "X" + r, enc(s))
        for b in BOOLS:
            lit(c, opt("setOptionalArg", "(Z)V"), "X" + r, b)
            lit(c, opt("setRequired", "(Z)V"), "X" + r, b)
        for i in INTS:
            lit(c, opt("setArgs", "(I)V"), "X" + r, f"I{i}")
        for s in ("=", ",", "\u0000", " ", "é"):
            lit(c, opt("setValueSeparator", "(C)V"), "X" + r, ch(s))
    for s in SHORTNAMES:
        lit(c, opt("builder", f"({S}){B}"), enc(s))
    lit(c, opt("builder", f"(){B}"))
    bl = lambda m, d: P + "Option$Builder." + m + d
    for r in BUILDERS:
        lit(c, bl("build", f"(){O}"), "X" + r)
        for s in ARGNAMES:
            lit(c, bl("argName", f"({S}){B}"), "X" + r, enc(s))
            lit(c, bl("desc", f"({S}){B}"), "X" + r, enc(s))
        for s in (None, "", "long", "other-name"):
            lit(c, bl("longOpt", f"({S}){B}"), "X" + r, enc(s))
        for i in INTS:
            lit(c, bl("numberOfArgs", f"(I){B}"), "X" + r, f"I{i}")
        for b in BOOLS:
            lit(c, bl("optionalArg", f"(Z){B}"), "X" + r, b)
            lit(c, bl("required", f"(Z){B}"), "X" + r, b)
            lit(c, bl("hasArg", f"(Z){B}"), "X" + r, b)
        for k in CLASSES:
            lit(c, bl("type", f"(Ljava/lang/Class;){B}"), "X" + r, "X" + k if k != "N" else "N")
        for s in ("=", ";", "\u0000"):
            lit(c, bl("valueSeparator", f"(C){B}"), "X" + r, ch(s))
        for m in ("required", "valueSeparator", "hasArg", "hasArgs"):
            lit(c, bl(m, f"(){B}"), "X" + r)
    gp = lambda m, d: P + "OptionGroup." + m + d
    for r in GROUPS:
        for m, d in GROUP:
            if d.startswith("()"):
                lit(c, gp(m, d), "X" + r)
        for o in OPTIONS[:3] + ["o:o=a|d=new", "o:o=-|l=long|d=again", "o:o=f|l=file", "o:o=d"]:
            lit(c, gp("addOption", f"({O}){G}"), "X" + r, "X" + o)
            lit(c, gp("setSelected", f"({O})V"), "X" + r, "X" + o)
        lit(c, gp("setSelected", f"({O})V"), "X" + r, "N")
        for b in BOOLS:
            lit(c, gp("setRequired", "(Z)V"), "X" + r, b)
    op = lambda m, d: P + "Options." + m + d
    for r in OPTSETS:
        for m in ("getOptions", "getRequiredOptions", "toString"):
            lit(c, op(m, [d for mm, d in ADD if mm == m][0]), "X" + r)
        for n in NAMES:
            for m, d in LOOKUP[:5]:
                lit(c, op(m, d), "X" + r, enc(n))
        for o in OPTIONS[:6] + ["o:o=c|l=create", "o:o=f", "o:o=-|l=dir", "o:o=a|r", "o:o=x|l=extract"]:
            lit(c, op("getOptionGroup", f"({O}){G}"), "X" + r, "X" + o)
            lit(c, op("addOption", f"({O}){OS}"), "X" + r, "X" + o)
        for g in GROUPS:
            lit(c, op("addOptionGroup", f"({G}){OS}"), "X" + r, "X" + g)
        for s in SHORTNAMES:
            lit(c, op("addOption", f"({S}{S}){OS}"), "X" + r, enc(s), enc("desc"))
        for s, b in itertools.product(["a", "b", "z", "-", "ab", None], BOOLS):
            lit(c, op("addOption", f"({S}Z{S}){OS}"), "X" + r, enc(s), b, enc("d"))
        for s, l, b in itertools.product(["a", "b", "?", "a b", None], [None, "alpha", "zeta"], BOOLS):
            lit(c, op("addOption", f"({S}{S}Z{S}){OS}"), "X" + r, enc(s), enc(l), b, enc("d"))
            lit(c, op("addRequiredOption", f"({S}{S}Z{S}){OS}"), "X" + r, enc(s), enc(l), b, enc("d"))
    pb = lambda d: P + "OptionBuilder.create" + d
    for calls in PENDINGS:
        for s in SHORTNAMES[1:]:
            lit(c, pb(f"({S}){O}"), f"Xq:{calls}/{s}")
    for s in ("a", "?", "@", " ", "\"", "-", "1", "é"):
        lit(c, pb(f"(C){O}"), ch(s))
    lit(c, pb(f"(){O}"))
    pt = lambda m, d: P + "PatternOptionBuilder." + m + d
    for x in CHARS:
        lit(c, pt("getValueClass", "(C)Ljava/lang/Object;"), ch(x))
        lit(c, pt("isValueCode", "(C)Z"), ch(x))
    for p in PATTERNS:
        lit(c, pt("parsePattern", f"({S}){OS}"), enc(p))
    return c


def main():
    entries = sorted(set(e for es in ROOTS.values() for e in es))
    dump("boundary.json", {
        "_doc": "B of the Commons CLI 1.4 run (Apache-2.0): the public API of the option model (Option and its Builder, OptionGroup, Options, the deprecated OptionBuilder, PatternOptionBuilder); the waves add the parsers, CommandLine, TypeHandler and HelpFormatter. Objects are observed through their getters, never their fields; JDK collections through toArray and classes by name.",
        "channels": {"class_initialisation": "unobservable", "default_toString_of_internal_objects": "unobservable",
                     "exception_messages": "unobservable", "reflection_on_internal_classes": "unobservable",
                     "serialization": "unobservable", "stack_traces": "unobservable"},
        "entries": entries, "types": TYPES, "observers": OBSERVERS, "exceptions": EXCEPTIONS})
    dump("harvest/statements.json", {
        "_doc": "The root statements to harvest: Lean statement, its dependencies, entries, evidence, and the executable mirror used for checks on HotSpot.",
        "oracle_class": "examples.cli.RootOracle",
        "roots": {r: {"depends": ["harvest/lean/Cli.lean"], "entries": ROOTS[r], "evidence": EVIDENCE[r],
                      "lean": f"harvest/statements/{r}.lean", "oracle_sources": ORACLE} for r in ROOTS}})
    dump("harvest/cases.json", {
        "_doc": "Cases for the root checks on HotSpot, all written out (tools/gen_harvest.py): every getter, value accessor and identity method on fourteen options (short only, long only, both, none, an empty name, '?', '@', '$', values with and without a separator, null and non-String types); every setter with typical and edge values; builder names that pass and break the name rule; every Builder method on six builders; every OptionGroup method on six groups (empty, required, selected, a repeated key); adding options, groups and names (valid, invalid, repeated, required) to seven Options and looking up names with zero, one, two and three hyphens, prefixes, exact long names and nulls; OptionBuilder.create after ten sets of pending calls on seventeen names; PatternOptionBuilder on every printable character and nineteen patterns.",
        "domain": {"ints": [0], "alphabet": "a", "max_len": 0},
        "literal": harvest_cases(), "samples_per_entry": 0, "entries": []})


main()
