#!/usr/bin/env python3
"""Make selected vanilla classes public inside the compile-only MC jar.

Forge's patches turn a handful of package-private vanilla members public
(e.g. BlockEntityType$BlockEntitySupplier, which every mod uses through
``BlockEntityType.Builder.of``). Our compile jar is built from the plain
vanilla client, so those classes still carry ACC_PRIVATE/package access and
javac rejects perfectly valid mod code. This script flips ACC_PUBLIC on the
named classes; it never runs at game time and is not shipped in the mod jar.

usage: patch-access.py <jar> <internal/Name.class> [...]
"""
import struct
import sys
import zipfile


def entry_pool(data):
    idx = 10
    count = struct.unpack('>H', data[8:10])[0]
    i = 1
    while i < count:
        tag = data[idx]
        idx += 1
        if tag == 1:
            ln = struct.unpack('>H', data[idx:idx + 2])[0]
            idx += 2 + ln
        elif tag in (7, 8, 16, 19, 20):
            idx += 2
        elif tag == 15:
            idx += 3
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            idx += 4
        elif tag in (5, 6):
            idx += 8
            i += 1
        else:
            raise SystemExit('bad constant pool tag %d' % tag)
        i += 1
    return idx


def main():
    jar = sys.argv[1]
    targets = set(sys.argv[2:])
    src = zipfile.ZipFile(jar)
    out = {}
    patched = []
    for info in src.infolist():
        data = src.read(info.filename)
        if info.filename in targets:
            at = entry_pool(data)
            access = struct.unpack('>H', data[at:at + 2])[0]
            if not access & 0x1:
                data = data[:at] + struct.pack('>H', access | 0x1) + data[at + 2:]
                patched.append(info.filename)
        out[info.filename] = (info, data)
    with zipfile.ZipFile(jar, 'w', zipfile.ZIP_DEFLATED) as dst:
        for name, (info, data) in out.items():
            dst.writestr(info, data)
    print('patched public:', patched or 'nothing')


if __name__ == '__main__':
    main()
