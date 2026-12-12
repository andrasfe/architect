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

def DECODE := "org/apache/commons/codec/binary/Base64Digits.decode:(I)I"
def ENCODE := "org/apache/commons/codec/binary/Base64Digits.encode:(IZ)I"

/-- The value of a base64 digit of either alphabet: A-Z 0-25, a-z 26-51, 0-9 52-61, '+' and '-' 62,
    '/' and '_' 63; -1 for anything else (what Commons Codec 1.4's DECODE_TABLE gives a byte). -/
def decode (b : Int) : Int :=
  if 65 ≤ b ∧ b ≤ 90 then b - 65
  else if 97 ≤ b ∧ b ≤ 122 then b - 97 + 26
  else if 48 ≤ b ∧ b ≤ 57 then b - 48 + 52
  else if b = 43 ∨ b = 45 then 62
  else if b = 47 ∨ b = 95 then 63
  else -1

/-- The digit of a 6-bit value: 0-25 A-Z, 26-51 a-z, 52-61 0-9, 62 '+' (URL-safe '-'), 63 '/'
    (URL-safe '_'): Commons Codec 1.4's STANDARD_ENCODE_TABLE and URL_SAFE_ENCODE_TABLE. -/
def encode (v : Int) (urlSafe : Bool) : Int :=
  if v < 26 then v + 65
  else if v < 52 then v + 71
  else if v < 62 then v - 4
  else if v = 62 then (if urlSafe then 45 else 43)
  else (if urlSafe then 95 else 47)

def body (w : World) (h : Heap) : Prop :=
  (∀ b : I32, ReturnsInt w DECODE [.int b] h (decode b.toInt)) ∧
  (∀ v : I32, ∀ u : Bool, 0 ≤ v.toInt → v.toInt ≤ 63 → ReturnsInt w ENCODE [.int v, jbool u] h (encode v.toInt u))

end Stmt
