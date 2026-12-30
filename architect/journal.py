"""One step at a time, and each step whole or not at all (DESIGN.md §16.2).

A step changes many files: frozen sources under nodes/, tree.lock, grades.lock, a hybrid, the
log. A process killed between two of them would leave a run that no step produced. So a step
runs in a transaction:

  1. the run directory is locked (flock: the system drops it when the process dies), so two
     commands never step the same run at once;
  2. the state is copied to `.journal/`, which appears under that name only once complete;
  3. the step writes the state files in place;
  4. `.journal/` is renamed away. That rename is the commit.

A step that fails puts the copy back. If the process died, `.journal/` is still there: the
next command puts the copy back before it reads anything (`recover`). `status --check` does
not: it reports the unfinished step, so a committed `.journal/` can never replace the state CI
is asked to check.

This covers a process that dies at any point. It does not flush to disk, so it does not
promise anything about a power failure.
"""
import contextlib
import fcntl
import filecmp
import os
import shutil

from architect import canon

DIR = ".journal"
_NEW, _DONE = DIR + "-new", DIR + "-done"

# what steps write. The agent's nodes/<id>/work/ is not state and is never touched, and the
# inputs a person may edit between steps are covered only by the step that writes them (grow)
STATE = ("roots.lock", "tree.lock", "grades.lock", "budget.json", "runlog.jsonl",
         "hybrids", "lessons", "targets", "plans", "reviews", "nodes")
INPUTS = ("boundary.json", "harvest")


class Busy(Exception):
    """Another process is stepping this run."""


def _is_work(rel):
    parts = rel.split(os.sep)
    return len(parts) >= 3 and parts[0] == "nodes" and parts[2] == "work"


def _tree(root, names):
    """(files, directories) under root/<names>, relative to root, without nodes/*/work/."""
    files, dirs = set(), set()
    for name in names:
        top = os.path.join(root, name)
        if os.path.isdir(top):
            for dp, dns, fs in os.walk(top):
                rel = os.path.relpath(dp, root)
                dns[:] = [d for d in dns if not _is_work(os.path.join(rel, d))]
                dirs.add(rel)
                files |= {os.path.join(rel, f) for f in fs}
        elif os.path.exists(top):
            files.add(name)
    return files, dirs


def _copy(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copyfile(src, dst)


def _begin(d, what, names):
    for x in (_NEW, _DONE):
        shutil.rmtree(os.path.join(d, x), ignore_errors=True)
    new = os.path.join(d, _NEW)
    files, dirs = _tree(d, names)
    for f in files:
        _copy(os.path.join(d, f), os.path.join(new, "files", f))
    canon.dump(os.path.join(new, "journal.json"), {"step": what, "names": list(names), "files": sorted(files),
                                                   "dirs": sorted(dirs)})
    os.rename(new, os.path.join(d, DIR))


def _end(d):
    """The commit (or, after `_put_back`, the end of a rollback)."""
    os.rename(os.path.join(d, DIR), os.path.join(d, _DONE))
    shutil.rmtree(os.path.join(d, _DONE), ignore_errors=True)


def _put_back(d):
    """The state as the journal has it. May itself be interrupted and run again."""
    j = os.path.join(d, DIR)
    meta = canon.load(os.path.join(j, "journal.json"))
    for f in os.listdir(d):         # what a killed canon.dump (or this function) leaves beside the state files
        if f.endswith(".tmp") and any(f.startswith(f".{n}.") for n in meta["names"]):
            os.remove(os.path.join(d, f))
    files, dirs = _tree(d, meta["names"])
    for f in files - set(meta["files"]):
        os.remove(os.path.join(d, f))
    for f in meta["files"]:
        src, dst = os.path.join(j, "files", f), os.path.join(d, f)
        if not (os.path.exists(dst) and filecmp.cmp(src, dst, shallow=False)):
            tmp = os.path.join(os.path.dirname(dst), f".{os.path.basename(dst)}.put-back.tmp")
            _copy(src, tmp)
            os.replace(tmp, dst)
    for x in meta["dirs"]:
        os.makedirs(os.path.join(d, x), exist_ok=True)
    for x in sorted(dirs - set(meta["dirs"]), reverse=True):       # deepest first
        with contextlib.suppress(OSError):          # not empty: it holds an agent's work/
            os.rmdir(os.path.join(d, x))
    _end(d)
    return meta["step"]


def pending(d):
    """The step a journal belongs to: one that is running now, or that died."""
    meta = canon.load(os.path.join(d, DIR, "journal.json"))
    return meta["step"] if meta else None


class Journal:
    """The lock and the transactions of one run directory, for one Run object. Both nest: a
    step called inside another is part of it."""

    def __init__(self, d):
        self.dir, self._locks, self._open, self._undone = d, 0, False, None

    @contextlib.contextmanager
    def locked(self):
        if self._locks == 0:
            fd = os.open(self.dir, os.O_RDONLY)
            try:
                fcntl.flock(fd, fcntl.LOCK_EX | fcntl.LOCK_NB)
            except BlockingIOError:
                os.close(fd)
                raise Busy(f"another architect process is running a step ({pending(self.dir) or 'its gates'}) in {self.dir}")
            self._fd = fd
        self._locks += 1
        try:
            if self._locks == 1:
                self._undone = _put_back(self.dir) if pending(self.dir) else None
            yield
        finally:
            self._locks -= 1
            if self._locks == 0:
                os.close(self._fd)          # drops the lock

    @contextlib.contextmanager
    def transaction(self, what, inputs=False):
        with self.locked():
            if self._open:
                yield
                return
            _begin(self.dir, what, STATE + (INPUTS if inputs else ()))
            self._open = True
            try:
                yield
            except BaseException:
                _put_back(self.dir)
                raise
            else:
                _end(self.dir)
            finally:
                self._open = False

    def recover(self):
        """Undo a step whose process died, and name it; None if there is none (or a live
        process is in the middle of it)."""
        if pending(self.dir) is None:
            return None
        try:
            with self.locked():
                return self._undone
        except Busy:
            return None
