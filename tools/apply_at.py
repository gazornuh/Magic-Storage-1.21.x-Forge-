import struct, sys, os

TARGETS = {
    'net/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier',
    'net/minecraft/client/gui/screens/MenuScreens$ScreenConstructor',
}

def parse_cp(b, i):
    """return (cp_end_index, list of (tag, start, payload...))"""
    count = struct.unpack_from('>H', b, i)[0]; i += 2
    entries = []
    idx = 1
    while idx < count:
        tag = b[i]
        start = i
        if tag == 1:
            ln = struct.unpack_from('>H', b, i+1)[0]; i += 3 + ln
        elif tag in (7, 8, 16, 19, 20):
            i += 3
        elif tag in (15,):
            i += 4
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            i += 5
        elif tag in (5, 6):
            i += 9; idx += 1
        else:
            raise ValueError('bad tag %d at %d' % (tag, i))
        entries.append((tag, start, i))
        idx += 1
    return i, entries

def patch(path, names):
    b = bytearray(open(path, 'rb').read())
    i = 8
    cp_end, entries = parse_cp(b, i)
    j = cp_end
    access_off = j
    access = struct.unpack_from('>H', b, j)[0]
    changed = False
    # make class public, drop private/protected
    new_access = (access & ~0x0006) | 0x0001
    if new_access != access:
        struct.pack_into('>H', b, access_off, new_access); changed = True
    # patch InnerClasses attribute entries
    i = j + 2 + 2 + 2 + 2 + 2  # access, this, super, interfaces_count, (fields...) skip handled below
    # walk: after access_flags(2) this_class(2) super_class(2) interfaces_count(2)+ifaces, fields, methods
    p = j + 2 + 2 + 2
    icount = struct.unpack_from('>H', b, p)[0]; p += 2 + 2*icount
    for _ in range(2):  # fields then methods
        n = struct.unpack_from('>H', b, p)[0]; p += 2
        for _ in range(n):
            p += 6  # access,name,desc
            ac = struct.unpack_from('>H', b, p)[0]; p += 2
            for _ in range(ac):
                p += 2
                ln = struct.unpack_from('>I', b, p)[0]; p += 4 + ln
    # class attributes
    n = struct.unpack_from('>H', b, p)[0]; p += 2
    for _ in range(n):
        name_idx = struct.unpack_from('>H', b, p)[0]; p += 2
        ln = struct.unpack_from('>I', b, p)[0]; p += 4
        body = p
        p += ln
        # resolve attribute name
        tag, start, end = entries[name_idx-1]
        aname = bytes(b[start+3:end]).decode('utf-8', 'replace')
        if aname == 'InnerClasses':
            cnt = struct.unpack_from('>H', b, body)[0]
            q = body + 2
            for _ in range(cnt):
                inner, outer, iname, flags = struct.unpack_from('>HHHH', b, q)
                flags = (flags & ~0x0006) | 0x0001
                struct.pack_into('>H', b, q + 6, flags)
                q += 8
            changed = True
    if changed:
        open(path, 'wb').write(b)
        print('patched', path)

for name in TARGETS:
    p = os.path.join('mcclasses', name + '.class')
    patch(p, TARGETS)
