#!/usr/bin/env python3
"""Build the named -> SRG mapping used to reobfuscate the 1.20.1 jar.

Forge 1.20.1 production mods keep Mojang *class* names but call vanilla methods and
fields through their SRG names (m_xxxxx_ / f_xxxxx_). So the mapping we need is:

    (named class, named method, named descriptor) -> SRG method name

The two inputs come straight from the toolchain we already have:
  * mappings.tiny  -- official -> named (produced by tiny-remapper from Mojang maps)
  * joined.tsrg    -- official -> SRG, shipped inside mcp_config-1.20.1.zip

usage: make-srg-mappings.py <mappings.tiny> <joined.tsrg> <out.tiny>
"""
import sys


def read_tiny(path):
    """official -> named class/method/field tables."""
    classes = {}
    methods = {}
    fields = {}
    order = []
    current = None
    with open(path, encoding='utf-8') as handle:
        header = handle.readline().split('\t')
        assert header[0] == 'tiny' and header[1] == '2', header
        for line in handle:
            parts = line.rstrip('\n').split('\t')
            if parts[0] == 'c':
                current = parts[1]
                classes[current] = parts[2]
                order.append(current)
            elif parts[0] == '' and len(parts) > 3 and parts[1] == 'm':
                methods[(current, parts[3], parts[2])] = parts[4]
            elif parts[0] == '' and len(parts) > 3 and parts[1] == 'f':
                fields[(current, parts[3], parts[2])] = parts[4]
    return classes, methods, fields, order


def remap_desc(desc, classmap):
    out = []
    i = 0
    while i < len(desc):
        ch = desc[i]
        if ch == 'L':
            end = desc.index(';', i)
            name = desc[i + 1:end]
            out.append('L' + classmap.get(name, name) + ';')
            i = end + 1
        else:
            out.append(ch)
            i += 1
    return ''.join(out)


def read_tsrg(path):
    """official -> SRG tables (players: classes, members)."""
    classes = {}
    methods = {}
    fields = {}
    current = None
    with open(path, encoding='utf-8') as handle:
        header = handle.readline().split()
        assert header[0] == 'tsrg2', header
        for line in handle:
            if not line.strip() or line.startswith('#'):
                continue
            stripped = line.rstrip('\n')
            if stripped.startswith('\t\t'):
                continue  # parameter names, not needed for reobf
            if stripped.startswith('\t'):
                parts = stripped[1:].split(' ')
                if len(parts) == 4:  # method: name desc srg id
                    methods[(current, parts[0], parts[1])] = parts[2]
                elif len(parts) == 3:  # field: name srg id
                    fields[(current, parts[0])] = parts[1]
            else:
                parts = stripped.split(' ')
                current = parts[0]
                classes[current] = parts[1]
    return classes, methods, fields


def main():
    tiny_path, tsrg_path, out_path = sys.argv[1:4]
    named_cls, named_m, named_f, _ = read_tiny(tiny_path)
    srg_cls, srg_m, srg_f = read_tsrg(tsrg_path)

    # named member -> srg member, per named class
    per_class_m = {}
    per_class_f = {}
    for (owner, obf_name, obf_desc), name in named_m.items():
        srg = srg_m.get((owner, obf_name, obf_desc))
        if srg is None:
            continue
        per_class_m.setdefault(named_cls[owner], {})[(name, remap_desc(obf_desc, named_cls))] = srg
    for (owner, obf_name, obf_desc), name in named_f.items():
        srg = srg_f.get((owner, obf_name))
        if srg is None:
            continue
        per_class_f.setdefault(named_cls[owner], {})[(name, remap_desc(obf_desc, named_cls))] = srg

    lines = ['tiny\t2\t0\tnamed\tsrg']
    count_m = count_f = 0
    for owner in sorted(set(per_class_m) | set(per_class_f)):
        if owner.startswith('net/minecraft/') is False and not per_class_m.get(owner) and not per_class_f.get(owner):
            continue
        lines.append('c\t%s\t%s' % (owner, owner))
        for (name, desc), srg in sorted(per_class_m.get(owner, {}).items()):
            lines.append('\tm\t%s\t%s\t%s' % (desc, name, srg))
            count_m += 1
        for (name, desc), srg in sorted(per_class_f.get(owner, {}).items()):
            lines.append('\tf\t%s\t%s\t%s' % (desc, name, srg))
            count_f += 1
    with open(out_path, 'w', encoding='utf-8') as out:
        out.write('\n'.join(lines) + '\n')
    print('wrote %s: %d methods, %d fields' % (out_path, count_m, count_f))


if __name__ == '__main__':
    main()
