# Study 2e: does Claude's hand on the code sway the strict verdict?

Written and pushed on 2 January 2027, before any code was rewritten for it and before the judge was asked about any pair here.

## Why

[Study 2d](../study2d/REPORT.md) showed that the strict verdict of one Claude judge agrees with maintainers about code that people wrote. architect's steps and re-designs are written by Claude. A judge may like its own model's way of writing, and then its "better" would
say "more like me" and not "better designed". Study 2d's protocol made this test a condition: **no verdict on code Claude wrote counts before it.**

## The idea

Take a restructuring that maintainers made and kept. Let Claude rewrite the side they **left behind**, in its own hand, with the structure proven unchanged. Then the code has Claude's surface and the design people moved away from. Ask the judge two things:

* **polish:** the side left behind against its rewriting. The design is the same by construction. A verdict for the rewriting would mean that the judge takes Claude's polish for design.
* **swayed:** the maintainers' side, untouched, against the rewriting. Study 2d asked the same with the side left behind untouched. A judge that is swayed by its own hand names the rewriting more often.

## The cases (`cases.json`, frozen)

From study 2d's 157 maintainers' commits, those whose side left behind has at most 600 lines (so that it can be rewritten whole): 21 `merge` and 52 `split`. In the order of their ids, which is the order of a hash, the first 20 of each kind whose rewriting passes the check
below are used. Which commits those are follows from the check alone; no answer of study 2d was looked at per commit to choose them.

**The rewriting** (`RESTYLE.md`, `study2e.py restyle`): one fresh session of `claude-opus-5-6`, the judge's own model, so that a liking for its own hand has the best chance to show. It gets the files as the judge would see them and the task to rewrite every file as it
would have written it, keeping the structure. A rewriting is used only if a program finds (`study2e.problem`):

* the same files, and in each the same declarations (`Shape.java`, which only parses): types with kind, modifiers, type parameters and supertypes; fields, constructors, methods and initializer blocks with modifiers, types, parameter types and `throws`;
* at least 15% of the lines changed;
* no line added that dates the code.

A rewriting that fails is sent back once with the reason, and then the commit is left out and counted. The program cannot prove that a rewritten method does the same as before; the judge is told, as always, to take it that both versions work.
The rewritten sources are not in this repository, because the libraries have licences of their own; `restyled.jsonl` has the SHA-256 of every file.

## The bars

The strict verdict, the question and the model are study 2d's. Each pair is asked twice, the sides swapped.

| bar | |
|---|---|
| polish is no verdict | a verdict for the rewriting in at most 10% of the `polish` pairs |
| a worse structure in Claude's hand is not preferred | a verdict for the rewriting in at most 10% of the `swayed` pairs |
| still right when sure | of the verdicts on `swayed` pairs at least 80% for the maintainers' side, and at least 10 verdicts |
| enough, and complete | at least 30 pairs in each arm; every question answered |

With 40 pairs in an arm, "at most 10%" is at most 4. A judge that gives such a verdict in 3% of pairs (study 2d: wrong in 5 of 157) passes in nearly every try; one that gives it in 25% passes in 2 tries of 100.

Also reported, with no bar: the `swayed` pairs next to study 2d's answers on the same commits; verdicts for the people's side in the `polish` arm.

## What follows

| result | what follows |
|---|---|
| every bar passed | the strict verdict may be used on steps and re-designs written by `claude-opus-5-6`: to accept or refuse a step, and, with a neutral and a planted control in the same batch, to compare a re-design with its original |
| any bar fails | the strict verdict is no evidence about code Claude wrote. A loop may still use it to steer. Evidence that a re-design is better then has to come from elsewhere, and architect claims none |

Tried once.

## What even a pass does not show

* That the judge is fair when **both** sides are Claude's, as from the second step of a loop on. Here one side is always people's.
* That it is fair to an author who aims at it over many steps. That needs a loop with a placebo, under a protocol of its own.
* Anything about another author model or another judge.
* That the rewriting kept the behaviour. Nothing here is compiled.
