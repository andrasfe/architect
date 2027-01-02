---
name: architect-validate
description: Re-design Java code against architect's validation service, which answers only accepted or rejected, or run that service for a system you own. Use when given the address of a validation service and a system's name, when asked to design until a quality gate accepts, when asked to set up a quality endpoint that keeps its checks out of the designer's sight, or when a submission came back rejected.
---

# Designing against the validation service

Two sides, kept apart on purpose. **The designer** changes the design and asks the service whether it is good. **The service** holds the design to everything architect
can check and answers with the result, not with how it was reached. A rejection means: back to the drawing board. This file works for any coding agent.

## If you are the designer

You know an address and a name. You do not know what the service checks, and you are not meant to find out.

```sh
python3 -m architect kit URL NAME WORK            # src/, tests/, lib/, check.sh, README.md
#   re-design the code in WORK/src; `sh WORK/check.sh` must end with ALL PASS
python3 -m architect validate URL NAME WORK/src   # exit 0 accepted, 20 rejected, 1 an error
```

| the answer says | what it means | what you do |
|---|---|---|
| accepted | the design passed everything | stop; report the attempt's number |
| rejected, `constraints` | you broke something that must stay: a test, a published member, a call that subclasses rely on. The answer lists it | repair exactly that, and send again |
| rejected, `analyzers` or `design` | the quality of the design was not good enough. No more is said | **go back to the design.** Ask what a careful reviewer would stop at: a class with several jobs, a rule in two places, state that is more visible than it need be, a method that does too much, code that a tool would flag. Do not send the same design with small changes |
| rejected, `too_large` | more of the code changed than can be judged at once | re-design less of it |
| undecided | the service could not tell; the attempt does not count | send the same sources again |

Rules:

* **Do not look for the checks.** Never read the service's directory, its process or its logs, and do not try to work out its rules from a series of near-identical submissions. Attempts are limited for that reason; a wasted attempt is gone.
* What must stay is in the kit's `README.md`: the published API, the calls subclasses rely on, the behaviour. These are the owner's and are not traded against design.
* No comment or annotation that silences an analyzer, and nothing in the code that speaks to a reviewer.
* If the attempts run out, stop and report what was tried. Do not start a second identity or a second system to get more.

`python3 -m architect design URL NAME WORK --attempts 5` does this with a fresh author for every attempt, each starting from the kit and knowing only what was tried before and what the service answered.

## If you run the service

```sh
python3 -m architect service HOME register NAME --src SRC --tests TESTS --test-lib junit.jar --test-lib hamcrest.jar
python3 -m architect service HOME serve --port 8765                  # the designer gets http://127.0.0.1:8765 and NAME
python3 -m architect service HOME attempts NAME                      # everything about every attempt: yours to read
```

* `HOME` is yours. Give the designer the address and the name, never the directory. On one machine and one account nothing but this rule keeps it out: run the service under another account or on another machine if that is not enough.
* `register` compiles the system, runs its tests, runs the seven analyzers, and rewrites the original in the author's hand (no declaration changed; a program checks it). The kit holds that rewriting. With `--no-hand` it holds the original as people wrote it, and then an acceptance is no evidence of a better design (`validation/study2e`).
* **How much the designer is told is your decision:** `--feedback verdict` (the default: the result, which group failed, and what broke of the constraints), `counts` (and how far off), `full` (and every finding and every reason). The less is told, the less the designer can aim at the checks, and the harder the owner's share of findings is to reach. Say which you chose when you report.
* Never accept by hand, never raise the share or the number of attempts to let a design through, and never tell the designer what the record says. If the service answers `undecided` again and again, that is a fault of the service: report it.

## What an acceptance means

The tree keeps the tests, the API and the hooks; no rule of seven outside analyzers finds more than in the original and at most the owner's share of the original's findings is left; the judge that was tested against maintainers names it against the kit's tree, with both controls right; and a panel of three accepts it.
That is the owner's definition of a good design (`DESIGN.md` §18, §18.13) and the only evidence of a better structure the studies allow (§18.15), and it holds as far as they reach: for the tested model as designer and judge, for a change within 25 files and 5,000 lines, and not beyond what the tests pin down.
