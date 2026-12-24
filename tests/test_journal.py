"""A step is whole or it did not happen (architect/journal.py): real processes are killed
before their n-th change to the run directory, for every kind of change a step makes."""
import fcntl
import os
import shutil
import sys
import tempfile
import unittest
from unittest import mock

from architect import cli, journal, machine, verify
from architect.state import Run
from tests import test_example as ex

setUpModule, tearDownModule = ex.setUpModule, ex.tearDownModule
# the audit events of a change to a directory (os.replace is os.rename), and where each has its dir_fd
WRITES = {"os.rename": 2, "os.remove": 1, "os.rmdir": 1, "os.mkdir": 2}


def state(d):
    """Every file and directory a step may leave changed: not the caches, and not the report
    `submit` leaves in the agent's work/ whatever comes of it."""
    out = {}
    for dp, dns, fs in os.walk(d):
        dns[:] = [x for x in dns if x != ".cache" and not (dp == d and x in (journal._NEW, journal._DONE))]
        out[os.path.relpath(dp, d) + "/"] = None
        for f in fs:
            if f.lstrip(".").startswith("check.json") and os.path.basename(dp) == "work":
                continue
            with open(os.path.join(dp, f), "rb") as fh:
                out[os.path.relpath(os.path.join(dp, f), d)] = fh.read()
    return out


def full(path, dir_fd=-1):
    """The path of a file named relative to an open directory, as shutil.rmtree does."""
    if dir_fd == -1:
        return os.path.abspath(path)
    if sys.platform == "darwin":
        d = os.fsdecode(fcntl.fcntl(dir_fd, fcntl.F_GETPATH, bytes(1024)).rstrip(b"\0"))
    else:
        d = os.readlink(f"/proc/self/fd/{dir_fd}")
    return os.path.join(d, path)


def in_child(d, fn, die_at=None):
    """Run fn() in a forked process that dies, with no cleanup, just before its `die_at`-th
    change under `d`. Returns (whether it died there, the changes it made)."""
    r, w = os.pipe()
    pid = os.fork()
    if pid == 0:
        code = 1
        try:
            os.close(r)
            seen = [0]

            def hook(event, args):
                if event == "open":
                    path = args[0]
                    if not isinstance(path, str) or not (isinstance(args[2], int) and args[2] & (os.O_WRONLY | os.O_RDWR)):
                        return
                    path = full(path)
                elif event in WRITES:
                    path = full(args[0], args[WRITES[event]])
                else:
                    return
                if not path.startswith(d + os.sep):
                    return
                rel = os.path.relpath(path, d)
                if rel.startswith(".cache"):
                    return
                if seen[0] == die_at:
                    os._exit(9)
                seen[0] += 1
                os.write(w, f"{event} {rel}\n".encode())
            sys.addaudithook(hook)
            fn()
            code = 0
        finally:
            os._exit(code)
    os.close(w)
    with os.fdopen(r, encoding="utf-8") as f:
        made = f.read().splitlines()
    code = os.waitstatus_to_exitcode(os.waitpid(pid, 0)[1])
    if code not in (0, 9):
        raise AssertionError(f"the child failed ({code}) after {made[-3:]}")
    return code == 9, made


class KilledSteps(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.tmp = os.path.realpath(tempfile.mkdtemp(prefix="architect-journal-"))
        os.environ.setdefault("ARCHITECT_CACHE", os.path.join(ex.HERE, "examples", "commons-lang3-replace", ".cache"))
        d = cls.fresh = os.path.join(cls.tmp, "fresh")
        shutil.copytree(os.path.join(ex.HERE, "examples", "commons-lang3-replace"), d,
                        ignore=shutil.ignore_patterns(".cache", "scripted"))
        machine.run_loop(Run(d))
        ex.put_work(Run(d), "N0", os.path.join(ex.SCRIPTED, "N0-propose"))

    @classmethod
    def tearDownClass(cls):
        shutil.rmtree(cls.tmp, ignore_errors=True)

    def killed_everywhere(self, start, step):
        """`step(run)` killed at each point: the next command finds the state before the step
        or after it, never between, and doing the step again gives the same end."""
        d = os.path.join(self.tmp, "run")

        def reset():
            shutil.rmtree(d, ignore_errors=True)
            shutil.copytree(start, d)
        reset()
        before = state(d)
        died, made = in_child(d, lambda: step(Run(d)))
        self.assertFalse(died)
        after = state(d)
        self.assertNotEqual(before["runlog.jsonl"], after["runlog.jsonl"])
        work = [k for k in before if k not in after and "/work/" in k]
        undone = 0
        for i in range(len(made)):
            reset()
            died, _ = in_child(d, lambda: step(Run(d)), i)
            self.assertTrue(died)
            with self.subTest(killed_before=made[i]):
                interrupted = os.path.exists(os.path.join(d, journal.DIR))
                if interrupted:
                    self.assertTrue(any(journal.DIR in p for p in verify.verify(Run(d))["problems"]))
                self.assertEqual(bool(Run(d).journal.recover()), interrupted)
                now = state(d)
                if now["runlog.jsonl"] == before["runlog.jsonl"]:
                    undone += 1
                    self.assertEqual(now, before)
                else:       # committed; at most the submitted work/ is still there
                    self.assertEqual({k: v for k, v in now.items() if "/work/" not in k}, after)
        self.assertGreater(undone, len(made) // 2)
        self.assertTrue(work or step is not self.submit)
        for what in ("grades.lock", ".check.json"):             # done again, it ends the same
            i = max((i for i, x in enumerate(made) if what in x and journal.DIR not in x), default=None)
            if i is not None:
                reset()
                in_child(d, lambda: step(Run(d)), i)
                Run(d).journal.recover()
                step(Run(d))
                self.assertEqual(state(d), after)

    @staticmethod
    def submit(run):
        r = machine.submit(run, "N0", "propose", "t")
        assert r["result"] == "frozen", r

    def test_a_split(self):
        self.killed_everywhere(self.fresh, self.submit)

    def test_a_revisit(self):
        d = os.path.join(self.tmp, "split")
        shutil.copytree(self.fresh, d)
        self.submit(Run(d))
        self.killed_everywhere(d, lambda run: machine.revisit(run, "N0", "a cheaper one"))

    def test_a_recovery_killed_halfway_is_done_again(self):
        d = os.path.join(self.tmp, "twice")
        shutil.copytree(self.fresh, d)
        before = state(d)
        _, made = in_child(d, lambda: self.submit(Run(d)))
        shutil.rmtree(d)
        shutil.copytree(self.fresh, d)
        in_child(d, lambda: self.submit(Run(d)), made.index("open runlog.jsonl") + 1)
        torn = os.path.join(self.tmp, "torn")
        shutil.copytree(d, torn)
        self.assertNotEqual(state(d)["tree.lock"], before["tree.lock"])
        _, undo = in_child(d, lambda: Run(d).journal.recover())
        self.assertEqual(state(d), before)
        for i in range(len(undo)):
            shutil.rmtree(d)
            shutil.copytree(torn, d)
            self.assertTrue(in_child(d, lambda: Run(d).journal.recover(), i)[0])
            Run(d).journal.recover()
            with self.subTest(killed_before=undo[i]):
                self.assertEqual(state(d), before)

    def test_a_step_rejected_halfway_changes_nothing(self):
        d = os.path.join(self.tmp, "late")
        shutil.copytree(self.fresh, d)
        before = state(d)
        with mock.patch.object(machine, "_ratchet_or_reject", side_effect=machine.Rejected("ratchet", "no")):
            r = machine.submit(Run(d), "N0", "propose", "t")
        self.assertEqual((r["result"], r["gate"]), ("rejected", "ratchet"))
        self.assertEqual(state(d), before)


class OneAtATime(unittest.TestCase):
    def setUp(self):
        self.d = os.path.realpath(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.d, True)
        ex.write(os.path.join(self.d, "run.json"), "{}")

    def test_a_second_process_is_turned_away(self):
        run = Run(self.d)
        with run.transaction("first"):
            self.assertIsNone(Run(self.d).journal.recover())       # alive: not undone
            self.assertTrue(os.path.exists(run.p(journal.DIR)))
            with self.assertRaises(machine.Rejected) as x:
                machine.climb(Run(self.d), "N1", [], {})
            self.assertEqual(x.exception.gate, "state")
            self.assertIn("first", x.exception.detail)
        self.assertEqual(os.listdir(self.d), ["run.json"])
        with Run(self.d).locked():                                 # free again
            pass

    def test_a_step_inside_a_step_is_part_of_it(self):
        run = Run(self.d)
        with self.assertRaises(ZeroDivisionError):
            with run.transaction("outer"):
                with run.transaction("inner"):
                    run.write("budget.json", {})
                self.assertTrue(os.path.exists(run.p("budget.json")))
                1 / 0
        self.assertEqual(os.listdir(self.d), ["run.json"])

    def test_the_next_command_undoes_it_and_the_check_only_reports_it(self):
        run = Run(self.d)
        journal._begin(self.d, "submit N1", journal.STATE)
        run.write("tree.lock", {"half": 1})
        with mock.patch.object(verify.machine, "decide", return_value={"action": "done", "why": ""}):
            with ex.contextlib.redirect_stdout(ex.io.StringIO()), ex.contextlib.redirect_stderr(ex.io.StringIO()) as err:
                self.assertEqual(cli.main(["--run", self.d, "status", "--check"]), 20)
                self.assertTrue(os.path.exists(run.p("tree.lock")))
                cli.main(["--run", self.d, "next"])
        self.assertIn("submit N1", err.getvalue())
        self.assertEqual(os.listdir(self.d), ["run.json"])


if __name__ == "__main__":
    unittest.main()
