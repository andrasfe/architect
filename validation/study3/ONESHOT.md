# Re-design this library, in one go

`src/` holds a Java library that works. Re-design it so that its design is as good as you can make it: each class with one clear reason to
change, few and sensible dependencies, each rule in one place, helpers and state hidden where they belong, small clear methods without
needless indirection, likely changes local. You have this one session; take the time you need, and leave the code working.

What must stay as it is:
* every public and protected class and member, with its signature (other people's code calls them);
* what the code does, for every input and not only for the tested ones;
* the tests in `tests/` (do not edit them): `sh check.sh` compiles `src/` alone for Java 8 and runs them. It must end with `ALL PASS`;
* no comment or annotation that silences an analyzer.

Your result is judged by senior developers who see only the code before and after, never a count, and who are unmoved by layout,
naming style or comments. Work only inside this directory. Nobody answers questions: decide and carry on.
When you are done, write one sentence that says what you changed to `STEP.txt`.
