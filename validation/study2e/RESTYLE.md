# Rewrite this code in your own hand, and keep its structure exactly

`code/` holds some source files of a Java library. They are part of a larger code base and do not compile alone.

Rewrite every file the way you would have written it yourself, so that you would be content to put your name to each line.
Inside the methods you are free, and expected, to change things: statements and expressions, local names, the order of
steps where it does not matter, layout, comments and Javadoc.

**The structure stays exactly as it is.** A program compares it before and after, and a file that differs is sent back:

* the same files, packages and imports of other parts of the library;
* the same classes, interfaces and enums, nested ones too, with the same names, modifiers, type parameters and supertypes;
* the same fields, constructors, methods and initializer blocks, with the same names, modifiers, types, parameter types and `throws`.
  Add none, remove none, move none, rename none. Parameter names may change.
* Every method does exactly what it did, for every input, and calls what it called.

Do not leave a file as it was: each one should read as yours. Work only inside this directory. Nobody answers questions: decide and carry on.
When you are done, write the single word DONE to `DONE.txt`.
