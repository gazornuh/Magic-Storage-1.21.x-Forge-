import re, sys
named2obf = {}
raw = []
cur = None
cls_re = re.compile(r'^(\S+) -> (\S+):$')
mem_re = re.compile(r'^\s+(?:\d+:\d+:)?(\S+)\s+(\S+?)(\((?:[^)]*)\))?\s+->\s+(\S+)$')
for line in open('client_mappings.txt', encoding='utf-8'):
    line = line.rstrip('\n')
    if not line or line.startswith('#'): continue
    m = cls_re.match(line)
    if m:
        cur = [m.group(2), m.group(1), []]
        named2obf[m.group(1)] = m.group(2)
        raw.append(cur); continue
    m = mem_re.match(line)
    if m and cur is not None:
        typ, name, args, obfname = m.group(1), m.group(2), m.group(3), m.group(4)
        cur[2].append((typ, name, (args[1:-1] if args else None), obfname))
PRIM = {'void':'V','int':'I','long':'J','short':'S','byte':'B','char':'C','float':'F','double':'D','boolean':'Z'}
def jt(t):
    if t in PRIM: return PRIM[t]
    if t.endswith('[]'): return '[' + jt(t[:-2])
    return 'L' + named2obf.get(t, t).replace('.', '/') + ';'
out = ['tiny\t2\t0\tofficial\tnamed']
for obf, named, members in raw:
    out.append(f'c\t{obf}\t{named.replace(".", "/")}')
    for typ, name, params, obfname in members:
        if params is None:
            out.append(f'\tf\t{jt(typ)}\t{obfname}\t{name}')
        else:
            pl = params.split(',') if params else []
            d = '(' + ''.join(jt(x) for x in pl) + ')' + jt(typ)
            out.append(f'\tm\t{d}\t{obfname}\t{name}')
open('mappings.tiny','w').write('\n'.join(out)+'\n')
print('ok', len(out), file=sys.stderr)
