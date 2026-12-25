/-
Root statement R1. Option.builder() and Option.builder(opt), the Builder's setters and build():
builder(opt) throws IllegalArgumentException exactly when opt breaks the name rule (E1, E4, E5);
every setter returns this builder with that one property set (E3); build() throws
IllegalArgumentException when neither a short nor a long name is set, and otherwise returns an
option that reads as the builder's properties, with type String unless set (E2).
Evidence: E1, E2, E3, E4, E5. SKETCH: see Cli.lean.
-/
import JVM
import Architect.Cli

namespace Architect.Roots
open JVM Architect.Cli

/-- What a builder stands for: the option view it would build. -/
def Builds (P : Program) (h : Heap) (b : Value) (o : OptView) : Prop :=
  (o.opt = none ∧ o.lng = none ∧ RunsEntry P ⟨BLD, "build", "()" ++ OPTd⟩ [b] h (.throws IAE)) ∨
  ((o.opt ≠ none ∨ o.lng ≠ none) ∧ ∃ h' v, RunsEntry P ⟨BLD, "build", "()" ++ OPTd⟩ [b] h (.ret v h') ∧ Reads P h' v o)

def R1 : (Env → Program) → Prop := fun Q =>
  Root ⟨OPT, "builder", "(" ++ STRd ++ ")Lorg/apache/commons/cli/Option$Builder;"⟩ (fun P h args o =>
    ∀ s, args = [Jopt s] → (¬ ValidName s → o.throwsExactly IAE) ∧
      (ValidName s → ∃ b h', o = .ret b h' ∧ Builds P h' b { opt := s, lng := none, desc := none, argName := none,
        args := UNINIT, required := false, optionalArg := false, sep := 0, type := some "java.lang.String", values := [] })) Q ∧
  ∀ (m : String) (d : String) (set : OptView → List Value → OptView), BuilderSetter m d set →
    Root ⟨BLD, m, d⟩ (fun P h args o => ∀ b rest v, args = b :: rest → Builds P h b v →
      ∃ h', o = .ret b h' ∧ Builds P h' b (set v rest)) Q

end Architect.Roots
