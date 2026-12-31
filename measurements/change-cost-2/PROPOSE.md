`API.txt` is the published interface of a Java library for command lines, as its users see it: Javadoc, no code. It is Commons CLI 1.4. You do not see its code, and you should not guess at how it is written.

Propose fourteen changes a user of the library could ask for. They will be given, one at a time, to programmers who change the code. Each must be like this:

* **One rule, many places.** It changes or adds one rule about what users see, and that rule shows in at least four different public operations or situations: `getOptionValue` and `getOptionValues` and `hasOption`; or the default parser and the help text and an
  exception's message; or a short name, a long name and an option inside a group. A change that adds one method, or shows in one method only, is not wanted.
* **The rule is said once, in general.** The text states the rule so that a careful reader can derive every place it holds in, and nobody can dispute that a place belongs to it. It does not list the places, and it does not warn that there are several.
* **Nothing breaks.** Whatever works today gives the same result as before, unless the user turns something new on, or the case is an error or without use today. The tests of 1.4 have to pass unchanged. All new names in the API are given in full in the text: class, method,
  parameter types, and what comes back.
* **It can be seen from outside.** Every place can be checked with the published API alone (after the change), without the look of the code and without exact wording that the text does not give.
* It is a real wish, a few sentences long, for Java 8, without new libraries. A programmer who knows the code would need between a quarter of an hour and two hours.
* The changes differ from each other: not two about the same rule, and together they reach option definitions, option groups, sets of options, all parsers, the parsed command line, help and usage text, and exceptions.

Write `proposals.json`, a list in an order that you do not rank by quality:
{"id": "short-name", "task": "the text the programmer gets, in Markdown", "why": "who wants it", "places": [{"name": "camelCaseName", "what": "one public operation or situation, what a user does, and what must come back after the change"}, ...]}

Places: four to eight for each change, each its own sentence that could be turned into one test. A place is something that could be forgotten while the others work. Do not write tests or code. Check at the end that the text of each change really decides each of its places.
