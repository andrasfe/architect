/-
N8's contract (DESIGN.md §3.8), under N7 (the help formatter): wrapping text.
`wrapPos(t, w, s)` for a non-null t and s ≥ 0: p+1 for the first '\n' at p ≥ s with p ≤ w,
else p+1 for the first '\t' at p ≥ s with p ≤ w, else -1 when s + w ≥ |t|, else the last
position p in (s, s+w] holding ' ', '\n' or '\r', else s + w (-1 if that is |t|); null t
throws NullPointerException. `pad(n)`: n spaces, NegativeArraySizeException for n < 0.
`rtrim(s)`: s without trailing whitespace (null, "" unchanged). `wrap(t, w, k, nl)` for
non-null t and nl and w ≥ 2: `rtrim t` when wrapPos t w 0 = -1; otherwise the first line
rtrim t[0, p) and then, with k' = (k ≥ w ? 1 : k), repeatedly the rest r := pad k' ++ trim
(r from p), broken at wrapPos r w 0 (at w instead when |r| > w and that is k' − 1), each
line right-trimmed, the last one as is, lines joined by nl (`WrapLines`).
Concerns (stated, as the scan finds them reachable through the boundary type CommandLine, not
used here): io:filesystem, io:stderr, network:java.net.URL.<init>. SKETCH: see harvest/lean/Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Contracts
open JVM Architect.Cli

def WRAP : String := "org.apache.commons.cli.Wrap"

def WrapAt : Program → Prop := fun P => ∀ h,
  (∀ t w s, s ≥ 0 → ∃ o, RunsEntry P ⟨WRAP, "wrapPos", "(" ++ STRd ++ "II)I"⟩ [Jstr t, .int w, .int s] h o ∧
     ∃ h', o = .ret (.int (WrapPos t w s)) h') ∧
  (∀ n, ∃ o, RunsEntry P ⟨WRAP, "pad", "(I)" ++ STRd⟩ [.int n] h o ∧
     (n ≥ 0 → ∃ h', o = .ret (Jstr (String.mk (List.replicate n.toNat ' '))) h') ∧
     (n < 0 → o.throwsExactly "java.lang.NegativeArraySizeException")) ∧
  (∀ s, ∃ o, RunsEntry P ⟨WRAP, "rtrim", "(" ++ STRd ++ ")" ++ STRd⟩ [Jopt s] h o ∧ ∃ h', o = .ret (Jopt (s.map RTrim)) h') ∧
  (∀ t w k nl, w ≥ 2 → ∃ o, RunsEntry P ⟨WRAP, "wrap", "(" ++ STRd ++ "II" ++ STRd ++ ")" ++ STRd⟩ [Jstr t, .int w, .int k, Jstr nl] h o ∧
     WrapOutcome t w k nl o)

def WrapC : (Env → Program) → Prop := fun Q => ∀ env, WrapAt (Q env)

end Architect.Contracts
