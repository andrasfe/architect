# What does it cost until a later change is complete? Second try

Written and pushed before any case that counts. The first try ([`../change-cost`](../change-cost/REPORT.md)) did not see its own control, so its measure was not to be used again as it was. This one changes the control, the changes and the measure, and uses new sessions.

## Question

1. Does the measure see a defect of design that is certainly there?
2. If so: does a later change cost less in architect's re-design of Commons CLI than in the original?

## Versions

| | |
|---|---|
| `original` | Commons CLI 1.4 |
| `architect` | `refactored/commons-cli-design2`, the re-design whose panel accepted it |
| `copied` | the control: 1.4 with the rules that the changes are about written out in several places instead of once (`commons-cli/copied.patch`, made by `CONTROL.md`) |

All three pass the same 318 tests of 1.4. The control is at most 5% longer than the original, keeps its names and comments, and has one defect: copies. `change_cost2.py check` shows without any agent that this defect is there: in at least seven of the eight changes, and 1.4 times as many on average, a solution that is
known to be correct touches more spots of code in the control than in the original.

The control was made twice. The first one (`CONTROL.md`) had only about a fifth more spots to touch, for two changes a single one. When eight agents that were told every place made the changes in it, they used 1.01 times what the same had cost in the original. A defect that mild cannot tell whether
the measure works, so before any case that counts it was made stronger (`CONTROL2.md`), with 1.4 set as the least before the second one was seen. The second one
reached 1.43, and cost 1.08 times the original in the same preparation, one agent for each change. By the simulation below, a true ratio of that size would mostly not be found. The study runs all the same, because the agents that count are not told the places, and what they miss is part of the cost. **That preparation is a first hint of its own: for an agent that knows all places, mild copying costs nothing that shows.** It also means that a control
that is seen shows that the measure sees *heavy* copying, no more.

## Changes

Eight changes (`commons-cli/tasks.json`), each about **one rule that shows in several operations**, so that a place can be forgotten. How they came about:

1. A fresh agent that saw only the published API with its Javadoc (`commons-cli/API.txt`, no code of any version) proposed fourteen by the text in `PROPOSE.md`, each with four to eight places where the rule shows (`commons-cli/proposals.json`).
2. The first eight in its order were taken, before anything was tried. Nobody chose among them.
3. Another fresh agent wrote one test for each place, from the text and the API alone (`TESTS.md`). It found one place, `missingFile` of `conversion-cause`, that the text does not ask for and that is wrong about 1.4 (`commons-cli/doubts.md`). That place was dropped.
4. Eight more fresh agents each made one change in the original, without the tests. All eight solutions passed all tests of all places, and the library's own.
5. The same was done in the control, with the same outcome. Nothing of all this was done on the re-design: no agent was given a change there, and how it would take one was not looked at.

The agent that runs this study built architect. It did not write the changes, the places, the tests or the solutions.

## A case

One version, one change. A fresh Claude Code agent (`claude-opus-5-6`), without project notes, memory or plugins, in a directory whose name says nothing, gets the change, the library's tests and the rule to hand in what it would hand in for review. It is not told that there are places,
hidden tests, designs or a comparison. Then all places are tried. **What was missed goes to another fresh agent as a user's report**, one line for each place, with the code as the first one left it. This goes on until nothing is missed and the library's tests pass, or until three reports
were sent. An agent works at most 40 minutes or 8 US dollars at list prices.

**In two stages.** Stage 1 is the original against the control: three cases for each version and change, 48 in all. Stage 2, the original against the re-design, another 48 with new cases for the original too, is run only if stage 1 sees the control; the runner refuses it otherwise.
Within a stage the order is random, four at a time. On the subscription only: everything stops at once on an API key, on paid overage, or when a usage window reaches 80%. A case that was stopped so, or whose agent crashed or needed more than 40 minutes, runs again
from the start and is listed with the results. Every other one counts, also one that reached 8 US dollars.

## Measures

* **Main: the cost until complete,** the sum over all agents of a case in US dollars at list prices, as Claude Code reports it. A case that three reports did not complete counts with what it used. If two versions differ by more than 10 percentage points in the share completed, that is said before the cost.
* **Second: places missed at first,** the share of places at which the first agent's work does not hold.
* Without a decision: the first agent's cost, turns, minutes, files and lines changed. Cases whose log names another version of the library are listed.

## Analysis

`change_cost2.py analyse`, each stage by itself. The change is the unit, so there are eight differences. For the cost, the mean of its logarithm over three cases, version against original; for the places, the mean share missed. Test: all 256 ways to flip the signs, two-sided, at 0.05.

Simulated beforehand (`power.py`), for sessions that vary by 12% (as in the first try) to 25% and changes whose effect varies by 15%: with no difference the test rejects in 4 to 5% of cases. A ratio of 1.15 is found in 26 to 44%, 1.2 in 40 to 67%, 1.3 in 69 to 93%, 1.4 in 87 to 99%.

## What follows, fixed now

| result | what follows |
|---|---|
| stage 1: `copied` does not cost more at 0.05, or not more than 1.05 times, which its length alone could explain | the measure does not see enough: nothing is said about the re-design. After two failed tries **the measure is dropped**, not tried a third time in this form |
| it does, and in stage 2 `architect` differs at 0.05 | on this library a later change of this kind costs less, or more, in the re-design. That is said with the ratio, also if it goes against architect |
| it does, and in stage 2 `architect` does not differ | no difference shown |

The second measure decides nothing. It is reported either way, for both versions.

In no case does a rule of architect change. This is one library, and architect was developed on it; by the ground rules (DESIGN.md §18.12) the library is the unit.

## What even a clear result does not show

* What people would need. An agent reads differently, and does not get tired of the third copy.
* Anything about changes that stay in one place. These were made so that they do not.
* That a real design is as bad as the control. The control's copies sit exactly where the changes go. It shows that the measure can see, not how much a usual defect costs.
* That the design is the reason. The re-design differs from the original in names, comments and formatting too.
* The model has surely seen Commons CLI, which helps most where the code is most like it: in the original, and in the control.
