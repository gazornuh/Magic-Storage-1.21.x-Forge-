import re, sys
named2obf = {}
raw_classes = []
cur = None
mem_re = re.compile(r'^\s+(?:\d+:\d+:)?(\S+)\s+(\S+?)(\(.*\)\S*)?\s+->\s+(\S+)$')
cls_re = re.compile(r'^(\S+) -> (\S+):$')
for line in open('client_mappings.txt', encoding='utf-8'):
    line = line.rstrip('\n')
    if not line or line.startswith('#'): continue
    m = cls_re.match(line)
    if m:
        named, obf = m.group(1), m.group(2)
        named2obf[named] = obf
        cur = [obf, named, []]
        raw_classes.append(cur)
        continue
    m = mem_re.match(line)
    if m and cur is not None:
        typ, name, args, obfname = m.groups()
        cur[2].append((typ, name, args or '', obfname))

PRIM = {'void':'V','int':'I','long':'J','short':'S','byte':'B','char':'C','float':'F','double':'D','boolean':'Z'}

def jvm_type(t, mapper):
    if t in PRIM: return PRIM[t]
    if t.endswith('[]'): return '[' + jvm_type(t[:-2], mapper)
    return 'L' + mapper(t) + ';'

def split_args(args):
    inner = args[1:args.index(')')]
    return (inner.split(',') if inner else []), args[args.index(')')+1:]

def desc(typ, args, mapper):
    if not args:
        return jvm_type(typ, mapper)
    a, ret = split_args(args)
    return '(' + ''.join(jvm_type(x, mapper) for x in a) + ')' + jvm_type(ret, mapper)

obfm = lambda t: named2obf.get(t, t)
namem = lambda t: t

out = ['tiny\t2\t0\tofficial\tnamed']
for obf, named, members in raw_classes:
    out.append(f'c\t{obf}\t{named}')
    for typ, name, args, obfname in members:
        kind = 'm' if args else 'f'
        out.append(f'\t{kind}\t{desc(typ,args,obfm)}\t{obfname}\t{desc(typ,args,namem)}\t{name}')
open('mappings.tiny','w').write('\n'.join(out)+'\n')
print('ok', len(out), file=sys.stderr)
