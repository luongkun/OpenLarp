"""Convert names/bNN.txt ("<family id> <name>") into members.map lines for Renamer.
usage: names_to_map.py <families.tsv> <names-dir> <work.txt> <out members.map>
"""
import os, re, sys

fams = [l.rstrip('\n').split('\t') for l in open(sys.argv[1], encoding='utf-8')]
names = {}
for f in sorted(os.listdir(sys.argv[2])):
    for l in open(os.path.join(sys.argv[2], f), encoding='utf-8'):
        p = l.split()
        if len(p) == 2 and p[0].isdigit():
            if not re.fullmatch(r'[a-z][A-Za-z0-9]*', p[1]):
                print('bad name', p)
                continue
            names[int(p[0])] = p[1]
wanted = set()
for l in open(sys.argv[3], encoding='utf-8'):
    m = re.match(r'(\d+)\|', l)
    if m:
        wanted.add(int(m.group(1)))
missing = sorted(wanted - names.keys())
print('named', len(names), 'worklist', len(wanted), 'missing', len(missing))
if missing:
    print('first missing ids:', missing[:40])
with open(sys.argv[4], 'w', encoding='utf-8') as out:
    out.write('# semantic method names (one entry per override family; generated from names/*.txt)\n')
    for i, n in sorted(names.items()):
        so, sn, sd = fams[i][0], fams[i][1], fams[i][2]
        out.write(f'm {so} {sn} {sd} {n}\n')
