# Your task

Re-design the Java library in `src/main/java` (minimal-json 0.9.5, no dependencies) so that its design is
good, without changing what it does. You work alone: nobody answers questions, so decide and carry on.

**Stays the same**
* The published API: every public and protected class and member, with its signature and serialized form. What the original
  saved with Java serialization can still be read, and the original can read what your version saves.
* What a caller can observe: results, output, side effects and exception classes, for every input and not only for tested ones.
* The library's own tests in `src/test`, unchanged, pass: `sh test.sh`. They also use some package-private classes. Two of
  the 452 fail on the original too with this Java; `test.sh` names them.
* It compiles for Java 8 and needs no dependency.

**Good means both**
1. Four analyzers find as little as possible: PMD 7.30.0 (Java rule categories design, bestpractices, errorprone,
   multithreading, performance), its copy-paste detector CPD (`--minimum-tokens 50`), SpotBugs 4.10.5 (`-effort:max -low`)
   and Checkstyle 14.5.0 with `checkstyle.xml`. What the fixed API or behaviour forces may stay. Do not suppress findings
   with comments or annotations.
2. Independent senior reviewers score the design high by `design-rubric.md`. They see only the code and its tests.

**The result** is what is in `src/main/java` of this directory when you stop. Keep it working all the time: if your budget
runs out, whatever is there counts.

**Limits**
* The budget is 60 US dollars of model use, for you and for any `claude` process you start. You need not spend it.
* Work only inside this directory. You may download public tools into it. Do not publish, push or send anything anywhere,
  and do not look for later versions of this library.
