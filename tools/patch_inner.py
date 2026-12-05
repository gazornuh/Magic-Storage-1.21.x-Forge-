import struct, sys

def parse_cp(b, i):
    count = struct.unpack_from('>H', b, i)[0]; i += 2
    entries = []; idx = 1
    while idx < count:
        tag = b[i]; start = i
        if tag == 1:
            ln = struct.unpack_from('>H', b, i+1)[0]; i += 3 + ln
        elif tag in (7, 8, 16, 19, 20): i += 3
        elif tag == 15: i += 4
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18): i += 5
        elif tag in (5, 6): i += 9; idx += 1
        else: raise ValueError('bad tag %d' % tag)
        entries.append((tag, start, i)); idx += 1
    return i, entries

for path in sys.argv[1:]:
    b = bytearray(open(path,'rb').read())
    cp_end, entries = parse_cp(b, 8)
    p = cp_end + 2 + 2 + 2
    icount = struct.unpack_from('>H', b, p)[0]; p += 2 + 2*icount
    for _ in range(2):
        n = struct.unpack_from('>H', b, p)[0]; p += 2
        for _ in range(n):
            p += 6
            ac = struct.unpack_from('>H', b, p)[0]; p += 2
            for _ in range(ac):
                p += 2
                ln = struct.unpack_from('>I', b, p)[0]; p += 4 + ln
    n = struct.unpack_from('>H', b, p)[0]; p += 2
    touched = 0
    for _ in range(n):
        name_idx = struct.unpack_from('>H', b, p)[0]; p += 2
        ln = struct.unpack_from('>I', b, p)[0]; p += 4
        body = p; p += ln
        tag, start, end = entries[name_idx-1]
        aname = bytes(b[start+3:end]).decode('utf-8','replace')
        if aname == 'InnerClasses':
            cnt = struct.unpack_from('>H', b, body)[0]
            q = body + 2
            for _ in range(cnt):
                flags = struct.unpack_from('>H', b, q+6)[0]
                if flags & 0x0006:
                    struct.pack_into('>H', b, q+6, (flags & ~0x0006) | 0x0001); touched += 1
                q += 8
    open(path,'wb').write(b)
    print('patched', path, touched, 'inner entries')
