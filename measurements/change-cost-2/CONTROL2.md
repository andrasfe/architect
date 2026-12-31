

---

**This was done once already, and too gently.** `src/main/java` is the result, `control.md` its description, `original/` the untouched 1.4. A trial showed that the defect is too mild: for two of the changes a programmer has only one more spot to touch than in 1.4. Go on from here.

* For **each** of the eight changes, the number of separate spots that a complete change has to touch is now to be **at least twice** what it is in `original/`, or at least five more, whichever is less. Count spots that have to change, not spots that merely mention the subject.
  Ways to get there: public overloads that each do the work themselves instead of calling one another (the `char`, `Option` and default value variants in `CommandLine`, the four `addOption` variants, the setters of `Option` and the static methods of `OptionBuilder`, the overloads of
  `printHelp`, `printUsage` and `printOptions`), each parser with its own lookup, its own check of groups, its own recording of an option and its own handling of values, each exception with its own way to name an option, padding and line width worked out in each method of `HelpFormatter`.
* The copies of one rule should not look alike to a text search: other local names, a loop here and an iterator there, an early return or a flag, `indexOf` or `charAt`, a condition the other way round. All of it plain Java 8 in the style of this library, and none of it silly: each copy has to
  look like something a hurried colleague would write.
* The length may now be up to 5% above that of `original/` ({now} characters), and not below it.
* Behaviour for every call of the published or protected API stays the same, as above, and is compared again by running many random calls against the original classes. Keep the programs for that outside `src`.

Bring `control.md` up to date, with the count of spots that a complete change has to touch, before (`original/`) and after, for each change.
