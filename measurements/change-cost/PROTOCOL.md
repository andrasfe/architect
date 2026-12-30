# What does a later change cost in the new design? A pilot

Written and pushed before any session that counts. Two sessions were run before, both on the original (`blank-header`, `ask-by-option`), to try the runner. They were solved, used
0.26 and 0.53 US dollars at list prices, and are not part of the data. Nothing has been run on the re-design or on the control.

## Question

Everything known so far about architect's designs is opinion: analyzers' rules and reviewers of one model. A design is good if later changes are cheap in it. That can be measured:
**give the same change to the same kind of agent in the old and in the new design, and see what it uses.** This pilot asks two things, in this order.

1. Does the measure see a difference that is certainly there?
2. If so: does a later change cost less in architect's re-design of Commons CLI than in the original?

## Versions

| | |
|---|---|
| `original` | Commons CLI 1.4 |
| `architect` | `refactored/commons-cli-design2`, the re-design whose panel accepted it |
| `scrambled` | the control: 1.4 with every parameter, local variable, private field and private method renamed to `q1`, `q2`, ..., and without comments (`Scramble.java`). It behaves the same and is certainly harder to work in. It is worse to read, not worse designed |

All three pass the same 318 tests of 1.4.

## Changes

Seven changes the library's maintainers really made later (`commons-cli/tasks.json`, from the [change list](https://commons.apache.org/proper/commons-cli/changes.html)). Taken from the entries of 1.5.0 to 1.9.0 that let a user do something
new or change what they see, and that can be said in a few sentences about the published API without another change first. They were picked to reach different parts: parser, command line, options, help.
The agent that picked them had worked on the re-design. To keep that from mattering, the changes are real ones, each is described from what users see, and none was dropped after a look at how either design
would take it. Not every entry that qualifies is in: CLI-321, CLI-322, CLI-323, CLI-326 and CLI-332 were left out for being several changes, one word, or in need of another one first.

Each change has a hidden test that uses the published API only. `change_cost.py check` shows without any agent that each fails on all three versions and passes on release 1.9.0, so what it asks for is what the maintainers did.

## Sessions

Three for every version and change, 63 in all, in random order, four at a time: a fresh Claude Code agent (`claude-opus-5-6`), without project notes, memory or plugins, in a directory whose name says nothing. It gets the change, the
library's tests and the rule to hand in what it would hand in for review. It is not told about designs or a comparison. It works until it stops, at most 30 minutes or 5 US dollars at list prices.
On the subscription only: a session stops at once on an API key, on paid overage, or when a usage window reaches 80%. One that was stopped so, or by a crash, is run again; every other one counts.

## Measures

* **Main: what the session used,** in US dollars at list prices, as Claude Code reports it. Solved or not, it counts.
* Solved: the library's tests as they were given, and the hidden test, pass. If two versions differ by more than 10 percentage points in the share solved, that is reported before the cost.
* Without a decision: output tokens, turns, minutes, files and lines changed under `src/main`. Sessions whose log names another version of the library are listed.

## Analysis

`change_cost.py analyse`. For each change, the mean of the logarithm of the cost over its three sessions, version against original. The change is the unit, so there are seven differences. Test: all 128 ways to flip their signs, two-sided, at 0.05.
Size: the ratio of costs, and the ratio for each change.

Simulated beforehand, with sessions that vary by 30% and changes whose effect varies by 15%, both guesses: with no difference the test rejects in 6% of cases. A ratio of 1.15 is found in 18% of cases, 1.25 in 39%, 1.4 in 70% and 1.6 in 92%.
**So this pilot misses small differences.**

## What follows, fixed now

| result | what follows |
|---|---|
| `scrambled` does not cost more at 0.05 | the measure does not see enough: nothing is said about the re-design, and the measure is changed or dropped |
| it does, and `architect` differs at 0.05 | on this library a later change costs less, or more, in the re-design. That is said with the ratio, also if it goes against architect |
| it does, and `architect` does not differ | no difference shown |

In no case does a rule of architect change. This is one library, and architect was developed on it; by the ground rules (DESIGN.md §18.12) the library is the unit. What the pilot gives beyond its answer is the noise of a session, from which the
number of libraries for a real study follows.

## What even a clear result does not show

* What people would need. An agent reads differently.
* That the design is the reason. Two versions differ in names, comments and formatting too.
* Anything about large changes. These take minutes.
* The model has surely seen Commons CLI and its later releases, which helps most where the code is most like them: in the original. That works against the re-design.
