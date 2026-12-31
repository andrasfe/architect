`API.txt` is the published interface of Commons CLI 1.4. `tasks.json` holds eight changes that programmers will be asked to make, each with its places: public operations or situations in which the change must hold.

For each change write one JUnit 4 class, named as `test` says, in the package `org.apache.commons.cli`, as `<test>.java` in this directory:

* Exactly one `@Test` method for each place, with the place's `name` as the method's name, and no other test methods. Helpers are fine.
* It tests what the place says and nothing beyond it. What neither the change's text nor today's documented behaviour decides must not be tested: no wording of messages, no order, no white space, no extra API.
* Every correct solution of the text passes, however it is written. Only published API is used, today's and what the text adds, and nothing package-private.
* A test that has to be passed for one reason only: do not lean on another place of the same change where it can be avoided.
* Java 8, JUnit 4.12, no other library. `lib/` has JUnit and the classes of 1.4, so you can compile what does not need the change, and try how 1.4 behaves today.

Then write `doubts.md`: every place the text does not clearly decide, or that says something wrong about how 1.4 behaves today, with the reason. If there is none, say so.
