#!/usr/bin/env python3
"""Rewrite the 1.21 resource tree for 1.20.1.

* data folders are singular in 1.21 and plural in 1.20.1
  (recipe -> recipes, loot_table -> loot_tables, tags/block -> tags/blocks)
* shaped recipe results name their item with "item", not Minecraft 1.20.5+'s "id"
* NeoForge's neoforge.mods.toml becomes Forge's mods.toml with mandatory flags
* pack.mcmeta drops the 1.21.2 supported_formats block and targets pack_format 15
"""
import json
import pathlib
import shutil

ROOT = pathlib.Path('src/main/resources')
DATA = ROOT / 'data'

RENAMES = {
    'recipe': 'recipes',
    'loot_table': 'loot_tables',
    'advancement': 'advancements',
    'predicate': 'predicates',
    'item_modifier': 'item_modifiers',
}

# 1. data folder layout
for namespace in DATA.iterdir():
    if not namespace.is_dir():
        continue
    for old, new in RENAMES.items():
        src = namespace / old
        if src.is_dir():
            dst = namespace / new
            if dst.exists():
                shutil.rmtree(dst)
            src.rename(dst)
            print('moved', src, '->', dst)
    for sub in ('tags/block', 'tags/item', 'tags/fluid'):
        src = namespace / sub
        if src.is_dir():
            dst = namespace / (sub + 's')
            if dst.exists():
                shutil.rmtree(dst)
            src.rename(dst)
            print('moved', src, '->', dst)

# 2. recipe results and loot tables
for path in DATA.rglob('*.json'):
    data = json.loads(path.read_text())
    changed = False
    result = data.get('result')
    if isinstance(result, dict) and 'id' in result:
        result['item'] = result.pop('id')
        changed = True
    if changed:
        path.write_text(json.dumps(data, indent=2) + '\n')
        print('rewrote result in', path)

# 3. pack.mcmeta
(ROOT / 'pack.mcmeta').write_text(json.dumps({
    'pack': {
        'description': 'Magic Storage resources and data',
        'pack_format': 15,
    }
}, indent=2) + '\n')

# 4. mods.toml
toml = '''modLoader = "javafml"
loaderVersion = "[47,)"
license = "MIT"
issueTrackerURL = "https://example.com/magicstorage/issues"

[[mods]]
modId = "magicstorage"
version = "${file.jarVersion}"
displayName = "Magic Storage"
authors = "Arena"
description = \'\'\'A magical centralised storage network: one block to access everything, searchable, craftable, upgradable.\'\'\'

[[dependencies.magicstorage]]
modId = "forge"
mandatory = true
versionRange = "[47,)"
ordering = "NONE"
side = "BOTH"

[[dependencies.magicstorage]]
modId = "minecraft"
mandatory = true
versionRange = "[1.20.1,1.20.2)"
ordering = "NONE"
side = "BOTH"

[[dependencies.magicstorage]]
modId = "jei"
mandatory = false
versionRange = "[15,)"
ordering = "AFTER"
side = "BOTH"
'''
(ROOT / 'META-INF' / 'mods.toml').write_text(toml)
(ROOT / 'META-INF' / 'neoforge.mods.toml').unlink(missing_ok=True)
print('wrote mods.toml')
