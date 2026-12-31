# Doubts

One of the 62 places is in doubt. I found no doubt about the other 61: the text or
today's documented behaviour decides each of them, and 1.4 behaves today as they assume.

## `conversion-cause` / `missingFile`: wrong about 1.4, and not asked for by the text

**The place says:** `TypeHandler.createValue` with the path of a file that does not exist and
`PatternOptionBuilder.EXISTING_FILE_VALUE` throws a `ParseException` whose `getCause()` is a
`FileNotFoundException`.

**What 1.4 does:** it throws nothing. It returns a `java.io.File` with the given path, whether
the file exists or not; nothing is opened or checked. So there is no `ParseException` to which a
cause could be added, and no `FileNotFoundException` that could be the cause.

**Why the text does not decide for the place:** its rule begins "if the library throws a
`ParseException` because a value could not be turned into the wanted type". Here the library
throws none, so the rule does not apply. The text also says that "exception types and messages
stay as they are", which speaks against a new exception. A programmer who follows the text will
leave this call alone.

**What speaks for the place:** the published documentation. `EXISTING_FILE_VALUE` is
`Class<FileInputStream>`, and `createValue` promises an instance of the given class, or a
`ParseException` if that fails. By this, 1.4 has a bug here, but the text does not mention it.

**The test now:** `ConversionCauseTest.missingFile` tests what the place says. It therefore
**fails for solutions that are correct by the text**, and must not be used to judge them until
this is settled in one of these ways:

1. Drop the place and its test method. This fits the text as it is, and is what I recommend.
2. Keep both and add to the text, for example: "For `EXISTING_FILE_VALUE`, `createValue` now
   returns an open `FileInputStream`, and throws a `ParseException` if the file cannot be
   opened." The test then needs no change. This does change behaviour for programs that
   use the returned `File` today.
