"""Canonical serialisation and hashing.

Every state file is written by `dump` (sorted keys, two-space indent, trailing newline, no
timestamps), so two runs from the same state write byte-identical files (DESIGN.md §16.2).
"""
import hashlib
import json
import os


def dumps(obj) -> str:
    return json.dumps(obj, sort_keys=True, indent=2, ensure_ascii=False) + "\n"


def dump(path, obj):
    import tempfile
    d = os.path.dirname(os.path.abspath(path))
    os.makedirs(d, exist_ok=True)
    fd, tmp = tempfile.mkstemp(dir=d, prefix="." + os.path.basename(path) + ".", suffix=".tmp")
    try:
        with os.fdopen(fd, "w", encoding="utf-8", newline="\n") as f:
            f.write(dumps(obj))
        os.chmod(tmp, 0o644)
        os.replace(tmp, path)       # atomic: readers see the old file or the new one, never part
    except BaseException:
        if os.path.exists(tmp):
            os.remove(tmp)
        raise


def load(path, default=None):
    if not os.path.exists(path):
        return default
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def sha256_bytes(b: bytes) -> str:
    return hashlib.sha256(b).hexdigest()


def sha256_text(s: str) -> str:
    return sha256_bytes(s.encode("utf-8"))


def sha256_file(path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def digest_obj(obj) -> str:
    """Digest of a JSON value in canonical form."""
    return sha256_text(json.dumps(obj, sort_keys=True, separators=(",", ":"), ensure_ascii=False))


def normalized_text(path) -> str:
    """Line endings to LF, trailing whitespace stripped, one final newline.
    Nothing else is normalised: a change to a comment is a change (conservative)."""
    with open(path, encoding="utf-8") as f:
        lines = f.read().replace("\r\n", "\n").split("\n")
    return "\n".join(l.rstrip() for l in lines).rstrip("\n") + "\n"


def read_text(path) -> str:
    """A text file as UTF-8; a file that is not UTF-8 (older Java sources are ISO-8859-1, as
    javac's -encoding of their build said) is read as ISO-8859-1, which maps every byte."""
    with open(path, "rb") as f:
        data = f.read()
    try:
        text = data.decode("utf-8")
    except UnicodeDecodeError:
        text = data.decode("iso-8859-1")
    return text.replace("\r\n", "\n").replace("\r", "\n")      # as text mode reads it
