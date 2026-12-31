This directory holds Commons CLI 1.4: `src/main/java`, its tests, and `./test.sh`, which compiles for Java 8 and runs them.

We need a version of it with one certain defect of design, for an experiment: **rules that are written out in every place that uses them, instead of once.** Like code that grew for years by copying.
It has to behave exactly as now, and it has to be as long as now, so that nothing but this defect differs.

`changes.md` holds eight changes that will be asked of programmers later, each about one rule. For **each** of them, find the code of 1.4 that such a change would go into, and see to it that the same decision is made
in at least three separate spots, and in clearly more spots than now: put the body of the shared method in the places that call it, take fields directly where a method was asked, repeat the loop, the lookup, the check, the wrapping, the `add`. Several methods and, where it
can be done, several classes should each hold their own copy. Vary the copies a little, as people do: other names for local variables, a condition the other way round. Do not make the changes themselves, and do not prepare for them.

* Behaviour stays the same for every call of the published or protected API, also for calls the tests do not make: results, exceptions and their messages, order, state left behind. A public method stays, even if the library does not call it any more.
* The length of `src/main/java` in characters stays within 2% of now ({now}). A method that nothing uses any more goes, with its Javadoc, if it is private or package-private and no test uses it. That pays for the copies.
* Nothing else changes: names of what stays, Javadoc and comments of what stays, formatting, order of members. No comment says that something is a copy or hints at this task. The code must read like ordinary code of this library.
* Do not touch `src/test`, `lib` or `test.sh`. `./test.sh` passes with the same 318 tests.

At the end, go through the whole difference against `original/` (the untouched sources) once more and look for a change of behaviour. Then write `control.md`: for each of the eight changes, the rule, and the spots (class and method) that now hold it, before and after.
