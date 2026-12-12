import ArchLib
open JVM Architect

/-
  Shared state (the concern scan of this split, which reaches it from every child through the boundary's types):
  this child reads and writes none of it. Its entries are static methods of a class without fields; they read
  no static field (the body below holds in every heap).
  static:org.apache.commons.codec.binary.Base64.CHUNK_SEPARATOR
  static:org.apache.commons.codec.language.DoubleMetaphone.ES_EP_EB_EL_EY_IB_IL_IN_IE_EI_ER
  static:org.apache.commons.codec.language.DoubleMetaphone.L_R_N_M_B_H_F_V_W_SPACE
  static:org.apache.commons.codec.language.DoubleMetaphone.L_T_K_S_N_M_B_Z
  static:org.apache.commons.codec.language.DoubleMetaphone.SILENT_START
  static:org.apache.commons.codec.language.RefinedSoundex.US_ENGLISH_MAPPING
  static:org.apache.commons.codec.language.Soundex.US_ENGLISH_MAPPING
  static:org.apache.commons.codec.net.QCodec.PRINTABLE_CHARS
  static:org.apache.commons.codec.net.QuotedPrintableCodec.PRINTABLE_CHARS
  static:org.apache.commons.codec.net.URLCodec.ESCAPE_CHAR
  static:org.apache.commons.codec.net.URLCodec.WWW_FORM_URL
-/
namespace Stmt

def DIGIT := "org/apache/commons/codec/binary/AsciiBits.digit:(II)I"
def VALUE := "org/apache/commons/codec/binary/AsciiBits.value:(II)I"

/-- The ASCII digit of the bits of `b` under `mask`: '1' (49) if any is set, else '0' (48). -/
def digit (b mask : I32) : Int := if b &&& mask = 0#32 then 48 else 49

/-- The bits the ASCII character `c` sets under `mask`: all of them for '1' (49), none otherwise. -/
def value (c mask : Int) : Int := if c = 49 then mask else 0

def body (w : World) (h : Heap) : Prop :=
  (∀ b m : I32, ReturnsInt w DIGIT [.int b, .int m] h (digit b m)) ∧
  (∀ c m : I32, ReturnsInt w VALUE [.int c, .int m] h (value c.toInt m.toInt))

end Stmt
