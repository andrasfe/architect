"""The run's state: files in the repository, nothing else (DESIGN.md §16.2).

    run.json          configuration: pinned inputs, seed, sample sizes, budgets, policies
    boundary.json     B: entries, boundary types, observers, channels and their observability
    harvest/          the inputs of the harvest step (hand-written in this slice)
    roots.lock        frozen root statements and root checks, with digests
    tree.lock         nodes, interfaces, contract digests, splits, implementations, status
    grades.lock       grade per obligation, retired obligations, signed downgrades
    lessons/<c>.json  lessons and nogoods of a contract (by digest), so they are not tried again
    budget.json       re-decompositions and revisits per contract, and the limit
    nodes/<id>/       frozen contract, glue, implementation, proposals and their check results
    hybrids/<k>.json  the class set of hybrid k and the result of every gate on it
    targets/T<k>.json the target designs adopted, in order (target.py; only ever stricter)
    plans/            likely changes, and the plans compared before the first target (plans.py)
    reviews/V<k>.json what the design panels answered, in order (review.py)
    runlog.jsonl      append-only log of every step
    .cache/           downloads and build products (not committed; reproducible)
    .journal/         the state before the step in progress (journal.py; never committed)
"""
import contextlib
import os

from architect import canon, journal

ROOT_NODE = "N0"


class Run:
    def __init__(self, path):
        self.dir = os.path.realpath(path)      # real path: git reports real paths too
        if not os.path.exists(self.p("run.json")):
            raise SystemExit(f"{self.dir}: no run.json here (is this a run directory?)")
        self.config = canon.load(self.p("run.json"))
        self.cache = os.environ.get("ARCHITECT_CACHE") or self.p(".cache")
        # during a replay: the roots, entries and other boundary items (types, exceptions,
        # observers) a later `extend` adds, which are not there yet at the step replayed
        self.hidden_roots, self.hidden_entries, self.hidden_boundary = set(), set(), {}
        self.hidden_targets = set()      # target files (targets/T<k>.json) a later step adopts
        self.replaying = False           # a replay works in a scratch copy it throws away
        self.journal = journal.Journal(self.dir)

    def p(self, *parts):
        return os.path.join(self.dir, *parts)

    def rel(self, path):
        return os.path.relpath(path, self.dir)

    # ---- one step at a time, whole or not at all (journal.py)
    def locked(self):
        return contextlib.nullcontext() if self.replaying else self.journal.locked()

    def transaction(self, what, inputs=False):
        return contextlib.nullcontext() if self.replaying else self.journal.transaction(what, inputs)

    # ---- state files
    def boundary(self):
        b = canon.load(self.p("boundary.json"))
        if b is not None and self.hidden_entries:
            b = dict(b, entries=[e for e in b["entries"] if e not in self.hidden_entries])
        if b is not None and self.hidden_boundary:
            b = dict(b, **{k: [x for x in b.get(k, []) if x not in v] for k, v in self.hidden_boundary.items()})
        return b

    def roots(self):
        return canon.load(self.p("roots.lock"))

    def tree(self):
        return canon.load(self.p("tree.lock"))

    def grades(self):
        return canon.load(self.p("grades.lock"), {"obligations": {}, "retired": {}})

    def budget(self):
        return canon.load(self.p("budget.json"), {"limit": self.config.get("budget_per_node", 3), "used": {}})

    def lessons(self, contract):
        """Lessons and nogoods of a contract, keyed by its digest (DESIGN.md §14.5)."""
        return canon.load(self.p("lessons", f"{contract}.json"), {"contract": contract, "lessons": [], "nogoods": []})

    def hybrid(self, k):
        return canon.load(self.p("hybrids", f"{k}.json"))

    def write(self, name, obj):
        canon.dump(self.p(name), obj)

    # ---- the log: one canonical JSON object per line, no timestamps
    def log(self, event):
        steps = self.log_entries()
        event = dict(event, step=len(steps) + 1)
        with open(self.p("runlog.jsonl"), "a", encoding="utf-8", newline="\n") as f:
            f.write(canon.json.dumps(event, sort_keys=True, ensure_ascii=False) + "\n")
        return event["step"]

    def log_entries(self):
        if not os.path.exists(self.p("runlog.jsonl")):
            return []
        with open(self.p("runlog.jsonl"), encoding="utf-8") as f:
            return [canon.json.loads(l) for l in f if l.strip()]

    # ---- proposals (hand-written in this slice; agent records later, §16.4)
    def proposals(self, node):
        d = self.p("nodes", node, "proposals")
        if not os.path.isdir(d):
            return []
        return sorted(n for n in os.listdir(d) if os.path.exists(os.path.join(d, n, "proposal.json")))

    def proposal_dir(self, node, name):
        return self.p("nodes", node, "proposals", name)
