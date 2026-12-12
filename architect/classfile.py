"""A minimal class-file reader (JVMS §4): the class's flags, supertypes, fields and methods.

Used where a gate needs facts a class file states exactly (DESIGN.md §17.18: a leaf proof carries
over to the hybrid only for static methods of a class without static state), without running
javap and parsing its text.
"""
import struct

ACC_STATIC = 0x0008
ACC_NATIVE = 0x0100
ACC_INTERFACE = 0x0200


def _cp(data, pos, count):
    pool = [None] * count
    i = 1
    while i < count:
        tag = data[pos]
        if tag == 1:                                      # Utf8
            n = struct.unpack_from(">H", data, pos + 1)[0]
            raw = data[pos + 3:pos + 3 + n]
            pool[i] = ("utf8", raw.decode("utf-8", errors="replace"), raw.hex())
            pos += 3 + n
        elif tag in (3, 4):                               # Integer, Float
            pool[i] = ("value", data[pos:pos + 5].hex())
            pos += 5
        elif tag in (5, 6):                               # Long, Double: two entries
            pool[i] = ("value", data[pos:pos + 9].hex())
            pos += 9
            i += 1
        elif tag == 7:                                    # Class
            pool[i] = ("class", struct.unpack_from(">H", data, pos + 1)[0])
            pos += 3
        elif tag == 8:                                    # String
            pool[i] = ("string", struct.unpack_from(">H", data, pos + 1)[0])
            pos += 3
        elif tag in (16, 19, 20):                         # MethodType, Module, Package
            pos += 3
        elif tag in (9, 10, 11, 12, 17, 18):              # refs, NameAndType, (Invoke)Dynamic
            pos += 5
        elif tag == 15:                                   # MethodHandle
            pos += 4
        else:
            raise ValueError(f"unknown constant pool tag {tag}")
        i += 1
    return pool, pos


def read(path):
    """{"name", "super", "interfaces", "flags", "fields": [(name, desc, flags)],
    "methods": [(name, desc, flags)], "constants": {field name: its ConstantValue}} of the
    class file at `path` (names dotted; a constant as its tag and bytes, a string as "S" and the
    hex of its modified UTF-8 bytes)."""
    with open(path, "rb") as f:
        data = f.read()
    if data[:4] != b"\xca\xfe\xba\xbe":
        raise ValueError(f"{path}: not a class file")
    count = struct.unpack_from(">H", data, 8)[0]
    pool, pos = _cp(data, 10, count)

    def utf(i):
        return pool[i][1]

    def cls(i):
        return utf(pool[i][1]).replace("/", ".") if i else None
    flags, this, sup, nif = struct.unpack_from(">HHHH", data, pos)
    pos += 8
    ifs = [cls(struct.unpack_from(">H", data, pos + 2 * k)[0]) for k in range(nif)]
    pos += 2 * nif

    constants = {}

    def members(pos):
        n = struct.unpack_from(">H", data, pos)[0]
        pos += 2
        out = []
        for _ in range(n):
            fl, ni, di, na = struct.unpack_from(">HHHH", data, pos)
            pos += 8
            for _ in range(na):
                an, ln = struct.unpack_from(">HI", data, pos)
                if utf(an) == "ConstantValue" and ln == 2:
                    v = pool[struct.unpack_from(">H", data, pos + 6)[0]]
                    # a string by its bytes (modified UTF-8): decoding would merge strings
                    constants[utf(ni)] = "S" + pool[v[1]][2] if v[0] == "string" else v[1]
                pos += 6 + ln
            out.append((utf(ni), utf(di), fl))
        return out, pos
    fields, pos = members(pos)
    methods, pos = members(pos)
    return {"name": cls(this), "super": cls(sup), "interfaces": ifs, "flags": flags,
            "fields": fields, "methods": methods, "constants": constants}


def stateless_info(path, entries):
    """What lean.prove_leaf needs of one class: static fields, <clinit>, supertypes, and for each
    entry (architect form `a.b.C.m(desc)ret`) whether it is a static, non-native method."""
    c = read(path)
    static = {}
    for e in entries:
        head, desc = e.split("(", 1)
        name = head.rsplit(".", 1)[1]
        m = next((m for m in c["methods"] if m[0] == name and m[1] == "(" + desc), None)
        static[e] = bool(m and m[2] & ACC_STATIC and not m[2] & ACC_NATIVE)
    return {"clinit": any(m[0] == "<clinit>" for m in c["methods"]),
            "static_fields": sum(1 for f in c["fields"] if f[2] & ACC_STATIC),
            "super": c["super"], "interfaces": c["interfaces"], "static": static}
