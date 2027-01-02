# Rewrite these files in your own hand, and keep their structure exactly

`src/` holds a Java library that works. Rewrite **only the files listed at the end of this page**, the way you would have written them yourself,
so that you would be content to put your name to each line. Inside the methods you are free, and expected, to change things: statements and
expressions, local names, the order of steps where it does not matter, layout, comments and Javadoc.

**The structure stays exactly as it is.** A program compares it before and after, and a file that differs is sent back:

* the same files, packages, classes, interfaces and enums, nested ones too, with the same names, modifiers, type parameters and supertypes;
* the same fields, constructors, methods and initializer blocks, with the same names, modifiers, types, parameter types and `throws`.
  Add none, remove none, move none, rename none. Parameter names may change.
* Every method does exactly what it did, for every input, and calls what it called.

The tests in `tests/` (do not edit them) must still pass: `sh check.sh` compiles `src/` alone for Java 8 and runs them. It must end with `ALL PASS`.
No comment or annotation that silences an analyzer. Do not leave a listed file as it was, and do not touch a file that is not listed.
Work only inside this directory. Nobody answers questions: decide and carry on. When you are done, write the single word DONE to `STEP.txt`.

The files to rewrite:
