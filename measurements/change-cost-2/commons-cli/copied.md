# Where each rule is held, before and after

"Before" is `original/`, "after" is `src/main/java`. A spot is a place in the code that a complete change has to edit.
Not counted: places that only call another spot, places that only mention the subject, and what is new in any case (the
setters and getters of the change, a new exception class, the setting handed to the command line). New spots are in **bold**.

"Needed" is twice the number before, or five more, whichever is less.

| Change | Before | Needed | After |
|---|---|---|---|
| 1. group-max-selected | 3 | 6 | 7 |
| 2. conversion-cause | 5 | 10 | 11 |
| 3. option-aliases | 5 | 10 | 12 |
| 4. help-ansi-codes | 9 | 14 | 17 |
| 5. strict-queries | 3 | 6 | 9 |
| 6. max-occurrences | 2 | 4 | 5 |
| 7. frozen-options | 13 | 18 | 18 |
| 8. hidden-options | 13 | 18 | 18 |

Length: 200688 characters with the final line end of each file, 200665 without (`original/`: 191180 and 191157).
That is 5.0% more, inside the limit of 200714.

## 1. group-max-selected

Rule: while a group has a selection, no other option of it can be selected.

| Before (3) | After (7) |
|---|---|
| `OptionGroup.setSelected` | `OptionGroup.setSelected` |
| `DefaultParser.handleProperties` | `DefaultParser.handleProperties` |
| `Parser.processProperties` | `Parser.processProperties` |
| | **`DefaultParser.handleLongOptionWithoutEqual`** (`--foo`) |
| | **`DefaultParser.handleLongOptionWithEqual`** (`--foo=bar`) |
| | **`DefaultParser.handleConcatenatedOptions`** (`-abc`) |
| | **`Parser.processOption`** |

`DefaultParser.handleOption` (`-a`) leaves the check to `setSelected`. If the change also stores the selection in another
way, `OptionGroup.getSelected` is one more spot on both sides. Taking the option or its group off the required list was in
2 methods (`updateRequiredOptions` of both parsers, both gone) and is now in 7: the methods above without `setSelected`,
and `handleOption`.

## 2. conversion-cause

Rule: an exception of the class library during a conversion becomes a `ParseException` with a message only.

| Before (5) | After (11) |
|---|---|
| `TypeHandler.createObject`, class not found | the same |
| `TypeHandler.createObject`, no instance | the same |
| `TypeHandler.createNumber` | the same |
| `TypeHandler.createClass` | the same |
| `TypeHandler.createURL` | the same |
| | **`TypeHandler.createValue(String, Class)`, object: class not found** |
| | **`TypeHandler.createValue(String, Class)`, object: no instance** |
| | **`TypeHandler.createValue(String, Class)`, number** |
| | **`TypeHandler.createValue(String, Class)`, class** |
| | **`TypeHandler.createValue(String, Class)`, URL** |
| | **`CommandLine.getParsedOptionValue`, number** |

## 3. option-aliases

Rule: a name stands for an option if it is its short name or its one long name.

| Before (5) | After (12) |
|---|---|
| `Options.addOption(Option)` (entry under the long name) | the same |
| `Options.getMatchingOptions` | the same |
| `CommandLine.resolveOption` (gone) | **`CommandLine.hasOption(String)`** |
| `CommandLine.getOptionValues(String)` | the same |
| `CommandLine.getOptionProperties` | the same |
| | **`Options.addOptionGroup`** (entry under the long name) |
| | **`CommandLine.hasOption(char)`** |
| | **`CommandLine.getParsedOptionValue`** (two lookups) |
| | **`CommandLine.getOptionValue(String)`** |
| | **`CommandLine.getOptionValue(char)`** |
| | **`CommandLine.getOptionValue(String, String)`** |
| | **`CommandLine.getOptionValues(char)`** |

This assumes that an alias is entered in the map of long names. With a map of its own, `Options.getOption`, `hasOption`
and `hasLongOption` are three more on both sides (8 before, 15 after, 13 needed). The entries in
`addOption(String, String, boolean, String)` and `addRequiredOption` are not counted (an earlier version of this file did
count them): the option they create has no aliases. The `char` variants count because an alias may be a single character.

## 4. help-ansi-codes

Rule: every character of a text takes up one column.

| Before (9) | After (17) |
|---|---|
| `HelpFormatter.findWrapPos` | the same |
| `HelpFormatter.renderWrappedText` | the same |
| `HelpFormatter.rtrim` (blanks before a code at the end of a line) | the same |
| `HelpFormatter.renderOptions`, column of the descriptions | the same |
| `HelpFormatter.renderOptions`, padding | the same |
| `HelpFormatter.printUsage(PrintWriter, int, String, Options)`, indent | the same |
| `HelpFormatter.printUsage(PrintWriter, int, String)`, indent | the same |
| `HelpFormatter.printHelp(PrintWriter, ..., boolean)`, is there a header | the same |
| `HelpFormatter.printHelp(PrintWriter, ..., boolean)`, is there a footer | the same |
| | **`HelpFormatter.printHelp(PrintWriter, ..., boolean)`, indent of the usage text** |
| | **`HelpFormatter.printHelp(PrintWriter, ..., String)`, is there a header** |
| | **`HelpFormatter.printHelp(PrintWriter, ..., String)`, is there a footer** |
| | **`HelpFormatter.printOptions`, column of the descriptions** |
| | **`HelpFormatter.printOptions`, padding** |
| | **`HelpFormatter.printOptions`, where a line is wrapped** |
| | **`HelpFormatter.printWrapped(PrintWriter, int, String)`, where a line is wrapped** |
| | **`HelpFormatter.printWrapped(PrintWriter, int, int, String)`, where a line is wrapped** |

Which text goes where: header and footer through `printWrapped` without a tab stop, usage text through `printWrapped`
with one, the option list through `printOptions`, but with the `printHelp` that takes `autoUsage` through `renderOptions`,
`renderWrappedText` and `findWrapPos`. Only `HelpFormatter` lays out text, so there is no second class.

The test for an empty argument name (`appendOption`, `renderOptions`, now also `printOptions`) and for an empty syntax
text (`printHelp`, now in both variants with a writer) matter only for texts that consist of codes alone. They are not counted.

## 5. strict-queries

Rule: a question about an option that is not on the command line gets the answer "not there".

| Before (3) | After (9) |
|---|---|
| `CommandLine.resolveOption` (gone) | **`CommandLine.hasOption(String)`** |
| `CommandLine.getOptionValues(String)` | the same |
| `CommandLine.getOptionProperties` | the same |
| | **`CommandLine.hasOption(char)`** |
| | **`CommandLine.getParsedOptionValue`** |
| | **`CommandLine.getOptionValue(String)`** |
| | **`CommandLine.getOptionValue(char)`** |
| | **`CommandLine.getOptionValue(String, String)`** |
| | **`CommandLine.getOptionValues(char)`** |

`getOptionValue(char, String)` and the two `getOptionObject` call one of these. Only `CommandLine` answers such
questions, so there is no second class.

## 6. max-occurrences

Rule: every use of an option in the arguments is put on the command line, however often it comes.

| Before (2) | After (5) |
|---|---|
| `DefaultParser.handleOption` | `DefaultParser.handleOption` (`-f a`, `-f=a`, `-fa`) |
| `Parser.processOption` | `Parser.processOption` |
| | **`DefaultParser.handleLongOptionWithoutEqual`** (`--file a`) |
| | **`DefaultParser.handleLongOptionWithEqual`** (`--file=a`) |
| | **`DefaultParser.handleConcatenatedOptions`** (`-vv`) |

Entries of a `Properties` object do not count as a use. They are recorded in `DefaultParser.handleProperties` (before:
`handleOption`) and `Parser.processProperties`, which the change leaves alone.

## 7. frozen-options

Rule: the definition can be changed at any time.

| Before (13) | After (18) |
|---|---|
| `Options.addOption(Option)`, `addOptionGroup` | the same |
| `OptionGroup.addOption`, `setRequired` | the same |
| `Option.setType(Class)`, `setLongOpt`, `setOptionalArg`, `setDescription`, `setRequired`, `setArgName`, `setArgs`, `setValueSeparator` | the same |
| `Option.clone` (the clone belongs to no set) | the same |
| | **`Options.addOption(String, String)`** |
| | **`Options.addOption(String, boolean, String)`** |
| | **`Options.addOption(String, String, boolean, String)`** |
| | **`Options.addRequiredOption`** |
| | **`Option.setType(Object)`** |

## 8. hidden-options

Rule: a text that lists or names options does so for all of them.

| Before (13) | After (18) |
|---|---|
| `HelpFormatter.printUsage(PrintWriter, int, String, Options)`, options | the same |
| `HelpFormatter.appendOptionGroup` (gone) | **`HelpFormatter.printUsage(PrintWriter, int, String, Options)`, members of a group** |
| `HelpFormatter.renderOptions` (one list) | `HelpFormatter.renderOptions`, column of the descriptions |
| | **`HelpFormatter.renderOptions`, lines** |
| | **`HelpFormatter.printOptions`, column of the descriptions** |
| | **`HelpFormatter.printOptions`, lines** |
| | **`HelpFormatter.printHelp(PrintWriter, ..., boolean)`, options** |
| | **`HelpFormatter.printHelp(PrintWriter, ..., boolean)`, members of a group** |
| `MissingOptionException.createMessage` | the same |
| `AmbiguousOptionException.createMessage` | the same |
| `AlreadySelectedException`, constructor (name typed in part only) | the same |
| `MissingArgumentException`, constructor (name typed in part only) | the same |
| `DefaultParser.checkRequiredOptions` (gone), throws with names only | `DefaultParser.parse` |
| `Parser.checkRequiredOptions`, throws with names only | the same |
| `DefaultParser.handleLongOptionWithoutEqual`, throws with names only | the same |
| `DefaultParser.handleLongOptionWithEqual`, throws with names only | the same |
| `PosixParser.flatten`, throws with names only (twice) | the same |

"Throws with names only": `MissingOptionException` and `AmbiguousOptionException` get names, not options, so the place
that throws has to say which of them are hidden. Without the places that throw it is 7 before and 12 after, and in
`HelpFormatter` alone 3 and 8.

`Options.helpOptions`, from which the help took its options, stays because a test uses it. The library no longer calls it.

## Copies outside the eight rules, and what paid for the length

Written out where they were used, and gone: `Option.add`, `processValue` and `hasNoValues`; `OptionValidator.isValidChar`
and `isValidOpt`; `DefaultParser.getLongPrefix`, `handleLongOption`, `isArgument`, `isOption` and `checkRequiredOptions`;
`PosixParser.processOptionToken`, `init` and `gobble`; `HelpFormatter.renderWrappedTextBlock`. All were private. Some of
them had one caller only, so their removal copies nothing. It pays for the copies above.

## How the behaviour was compared

One program makes the same random calls on the classes of `original/` and of `src/main/java` and compares results,
exceptions with their messages and contents, printed text and the state left behind: options and parses with all four
parsers, queries, every method of `HelpFormatter`, `TypeHandler`, `Option` and the builders. 0 differences in 2.4 million
cases with the final code. To see whether it notices anything, 51 faults were put into the changed code one at a time: all
51 were noticed. The public and protected signatures are the same, and `./test.sh` passes with 318 tests.

## Limit: subclasses that override methods

Calls behave as before. But where a body was copied, the library no longer goes through the method it came from,
so an override of that method in a user's subclass is not reached from there any more:

| Overridden method | No longer reached from |
|---|---|
| `HelpFormatter.printHelp(PrintWriter, ..., boolean)` | `printHelp(PrintWriter, ..., String)` |
| `HelpFormatter.printUsage(PrintWriter, int, String, Options)` | `printHelp` with `autoUsage` |
| `HelpFormatter.printOptions` | `printHelp(PrintWriter, ..., boolean)` and the variants that print to `System.out` |
| `HelpFormatter.renderOptions` | `printOptions` |
| `HelpFormatter.printWrapped(PrintWriter, int, int, String)` | `printWrapped(PrintWriter, int, String)` |
| `HelpFormatter.renderWrappedText`, `findWrapPos` | `printOptions`, both `printWrapped` |
| `HelpFormatter.createPadding` | `printOptions` (padding up to the column), `printWrapped(PrintWriter, int, String)` |
| `CommandLine.hasOption(String)`, `getOptionValue(String)`, `getOptionValues(String)` | the `char` variants |
| `CommandLine.getOptionValues(String)` | `getOptionValue(String)` |
| `CommandLine.getOptionValue(String)` | `getOptionValue(String, String)`, `getParsedOptionValue` |
| `Options.addOption(Option)` | `addOptionGroup`, `addRequiredOption`, `addOption` with several arguments |
| `Options.addOption(String, String, boolean, String)` | `addOption` with two or three arguments |
| `Option.setType(Class)` | `setType(Object)` |

Also, an `OptionGroup` subclass whose `setSelected` allows a second option now gets an `AlreadySelectedException` from
the four new spots of rule 1, which check before they call it. An `Option` subclass whose `isRequired` stays true after
`setRequired(false)` is no longer put on the required list by `addOptionGroup`. An override of `Options.getOptions` now
also affects `renderOptions`, `printOptions` and `Parser.parse`. An override of `Parser.getOptions` is no longer asked for
the group in `processProperties`.

The text of a `NullPointerException` that the JVM raises itself can differ, because newer JVMs describe the expression
that was null. Exceptions that the library creates have the same text.
