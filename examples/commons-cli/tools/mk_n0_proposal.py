import json
O = "org.apache.commons.cli."
rewrites = {
 O + "Option": {
  "public int getId()": "final String key = opt == null ? longOpt : opt;\nreturn key.charAt(0);",
  "public boolean hasArg()": "return numberOfArgs > 0 || numberOfArgs == UNLIMITED_VALUES;",
  "public boolean hasArgs()": "return numberOfArgs > 1 || numberOfArgs == UNLIMITED_VALUES;",
  "public boolean hasArgName()": "return argName != null && !argName.isEmpty();",
  "public String toString()": "final StringBuilder buf = new StringBuilder(\"[ option: \").append(opt);\nif (longOpt != null) {\n    buf.append(' ').append(longOpt);\n}\nbuf.append(' ');\nif (hasArgs()) {\n    buf.append(\"[ARG...]\");\n} else if (hasArg()) {\n    buf.append(\" [ARG]\");\n}\nbuf.append(\" :: \").append(description);\nif (type != null) {\n    buf.append(\" :: \").append(type);\n}\nreturn buf.append(\" ]\").toString();",
  "public boolean equals(Object o)": "if (this == o) {\n    return true;\n}\nif (o == null || getClass() != o.getClass()) {\n    return false;\n}\nfinal Option other = (Option) o;\nreturn java.util.Objects.equals(opt, other.opt) && java.util.Objects.equals(longOpt, other.longOpt);",
  "public int hashCode()": "return java.util.Objects.hash(opt, longOpt);",
  "public static Builder builder(final String opt)": "if (!Names.valid(opt)) {\n    throw new IllegalArgumentException(\"Illegal option name '\" + opt + \"'\");\n}\nreturn new Builder(opt);",
 },
 O + "Options": {
  "public Options addOption(String opt, String description)": "return addOption(new Option(opt, null, false, description));",
  "public Options addOption(String opt, boolean hasArg, String description)": "return addOption(new Option(opt, null, hasArg, description));",
  "public Options addOption(String opt, String longOpt, boolean hasArg, String description)": "return addOption(new Option(opt, longOpt, hasArg, description));",
  "public Options addOption(Option opt)": "final String key = opt.getKey();\nif (opt.hasLongOpt()) {\n    longOpts.put(opt.getLongOpt(), opt);\n}\nif (opt.isRequired()) {\n    // a required key appears once, at the end: re-adding moves it there\n    requiredOpts.remove(key);\n    requiredOpts.add(key);\n}\nshortOpts.put(key, opt);\nreturn this;",
  "public Option getOption(String opt)": "final String key = Names.strip(opt);\nreturn shortOpts.containsKey(key) ? shortOpts.get(key) : longOpts.get(key);",
  "public List<String> getMatchingOptions(String opt)": "return Names.matching(longOpts.keySet(), Names.strip(opt));",
  "public boolean hasOption(String opt)": "final String key = Names.strip(opt);\nreturn shortOpts.containsKey(key) || longOpts.containsKey(key);",
  "public boolean hasLongOption(String opt)": "return longOpts.containsKey(Names.strip(opt));",
  "public boolean hasShortOption(String opt)": "return shortOpts.containsKey(Names.strip(opt));",
 },
 O + "OptionGroup": {
  "public void setSelected(Option option) throws AlreadySelectedException": "if (option == null) {\n    selected = null;\n} else if (selected == null || selected.equals(option.getKey())) {\n    selected = option.getKey();\n} else {\n    throw new AlreadySelectedException(this, option);\n}",
  "public String toString()": "final StringBuilder buff = new StringBuilder(\"[\");\nString sep = \"\";\nfor (final Option option : optionMap.values()) {\n    buff.append(sep);\n    sep = \", \";\n    buff.append(option.getOpt() != null ? \"-\" + option.getOpt() : \"--\" + option.getLongOpt());\n    if (option.getDescription() != null) {\n        buff.append(' ').append(option.getDescription());\n    }\n}\nreturn buff.append(']').toString();",
 },
 O + "PatternOptionBuilder": {
  "public static Object getValueClass(char ch)": "return Patterns.valueClass(ch);",
  "public static boolean isValueCode(char ch)": "return Patterns.isCode(ch);",
  "public static Options parsePattern(String pattern)": "final Options options = new Options();\nchar opt = ' ';\nboolean required = false;\nClass<?> type = null;\n// a character that is not a code names the next option; the codes after it describe it\nfor (int i = 0; i <= pattern.length(); i++) {\n    final boolean end = i == pattern.length();\n    final char ch = end ? ' ' : pattern.charAt(i);\n    if (end || !Patterns.isCode(ch)) {\n        if (opt != ' ') {\n            options.addOption(Option.builder(String.valueOf(opt)).hasArg(type != null).required(required).type(type).build());\n            required = false;\n            type = null;\n        }\n        opt = ch;\n    } else if (ch == '!') {\n        required = true;\n    } else {\n        type = Patterns.valueClass(ch);\n    }\n}\nreturn options;",
 },
}
children = {
 "N1": {"interface": [O + "Names.valid(Ljava/lang/String;)Z", O + "Names.strip(Ljava/lang/String;)Ljava/lang/String;",
                      O + "Names.matching(Ljava/util/Collection;Ljava/lang/String;)Ljava/util/List;"],
        "owns": ["the naming rules: legal short names, reducing a name to its key, matching partial long names"],
        "contract": {"lean": "contracts/Names.lean", "depends": ["harvest/lean/Cli.lean"], "cases": "contracts/names.cases.json"},
        "witness": {"kind": "direct", "sources": ["witness/Names.java"], "classes": [O + "Names"]}},
 "N2": {"interface": [O + "Patterns.valueClass(C)Ljava/lang/Class;", O + "Patterns.isCode(C)Z"],
        "owns": ["the type codes of option patterns"],
        "contract": {"lean": "contracts/Patterns.lean", "depends": ["harvest/lean/Cli.lean"], "cases": "contracts/patterns.cases.json"},
        "witness": {"kind": "direct", "sources": ["witness/Patterns.java"], "classes": [O + "Patterns"]}},
}
rationale = ("The option model repeats its naming rules in three places (OptionValidator for legal names, Util for "
 "stripping hyphens, Options for matching partial long names) and keeps PatternOptionBuilder's type codes in two "
 "parallel switch statements. The split moves the naming rules into one child, N1 Names (valid, strip, matching), "
 "and the pattern codes into another, N2 Patterns (valueClass, isCode). The glue rewrites the entries onto them: "
 "every Options lookup strips the name once through Names.strip and getMatchingOptions is Names.matching over the "
 "long names; Option.builder(opt) checks the name with Names.valid; parsePattern is one loop over the pattern with "
 "Patterns deciding codes and types, and getValueClass and isValueCode delegate to it. Option's predicates, getId "
 "(the first character of the key, without the package-private getKey), equals (by both names, Objects.equals) and "
 "toString are written out without helper calls; hashCode is Objects.hash of the two names, which agrees for equal "
 "options (its value is left open by R4). The convenience overloads of Options.addOption return addOption(Option) "
 "directly, and addOption keeps each required key once, at the end of the list (List.remove of the key, which is "
 "what the original's indexOf/remove did). OptionGroup.setSelected and toString are restated without the iterator "
 "bookkeeping. Results are the same as the original's on every case the roots pin.")
p = {"kind": "split", "rationale": rationale,
     "glue": {"sources": [], "classes": [], "rewrites": rewrites},
     "children": children,
     "oracle": {"sources": ["contracts/ModelOracle.java"], "class": "examples.cli.n0.ModelOracle"}}
json.dump(p, open("proposal.json", "w"), indent=1, ensure_ascii=False)
open("proposal.json", "a").write("\n")
