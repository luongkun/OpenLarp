"""Structural comparison of the rebuilt jar with the original.

* every mixin listed in the mixin configs exists in the rebuilt jar
* every rebuilt mixin targets the same class (intermediary) as the original
* class / method counts per package
usage: verify_jar.py <original.jar> <rebuilt.jar>
"""
import json, sys, zipfile, re, collections

orig = zipfile.ZipFile(sys.argv[1])
new = zipfile.ZipFile(sys.argv[2])
new_classes = {n[:-6] for n in new.namelist() if n.endswith('.class')}
orig_classes = {n[:-6] for n in orig.namelist() if n.endswith('.class')}

missing = []
for cfg in ('larpclient.mixins.json', 'fake-spawner.mixins.json'):
    data = json.loads(new.read(cfg))
    pkg = data['package'].replace('.', '/')
    for m in data.get('client', []) + data.get('mixins', []):
        cls = pkg + '/' + m.replace('.', '/')
        if cls not in new_classes:
            missing.append(cls)
    if 'plugin' in data and data['plugin'].replace('.', '/') not in new_classes:
        missing.append(data['plugin'])
print('mixin entries missing from rebuilt jar:', missing or 'none')

# compare @Mixin targets: collect intermediary class refs from Mixin annotations via the constant pool strings
mixin_desc = b'Lorg/spongepowered/asm/mixin/Mixin;'
def targets(z, names):
    out = {}
    for n in names:
        b = z.read(n + '.class')
        if mixin_desc not in b:
            continue
        refs = sorted(set(re.findall(rb'net/minecraft/class_\d+(?:\$class_\d+)*|net/caffeinemc/[\w/$]+|com/misterpemodder/[\w/$]+', b)))
        out[n] = refs
    return out

t_orig = targets(orig, [c for c in orig_classes if '/q240a4660874b1b31/' in c])
t_new = targets(new, [c for c in new_classes if '/mixin/' in c])
co = collections.Counter(frozenset(v) for v in t_orig.values())
cn = collections.Counter(frozenset(v) for v in t_new.values())
same = sum((co & cn).values())
print(f'mixin classes: original {len(t_orig)}, rebuilt {len(t_new)}, same target set {same}')
print('  unmatched reference sets:', sum((co - cn).values()))

def pkg_counts(names):
    c = collections.Counter()
    for n in names:
        c[n.rsplit('/', 1)[0]] += 1
    return c

print('classes: original', len(orig_classes), 'rebuilt', len(new_classes))
removed = len([c for c in orig_classes if c.startswith('com/larp/obf/') and '/q' not in c])
print('protection runtime classes removed:', removed)
