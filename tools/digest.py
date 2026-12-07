"""Compact digest of obfuscated classes (member signatures only) to support manual naming."""
import os, re, sys, collections

root = sys.argv[1]
pattern = re.compile(sys.argv[3]) if len(sys.argv) > 3 else re.compile(r'^([a-z][a-z0-9_]?)$')
out = open(sys.argv[2], 'w', encoding='utf-8')
files = {}
for dp, _, fs in os.walk(os.path.join(root, 'com', 'larpclient')):
    for f in fs:
        if f.endswith('.java'):
            p = os.path.join(dp, f)
            files[p] = open(p, encoding='utf-8').read()

simple_names = {os.path.splitext(os.path.basename(p))[0]: p for p in files}
refs = collections.defaultdict(set)
for p, src in files.items():
    me = os.path.splitext(os.path.basename(p))[0]
    for n in set(re.findall(r'\b([A-Za-z][A-Za-z0-9_]*)\b', src)):
        if n in simple_names and n != me and pattern.match(n):
            refs[n].add(me)

decl = re.compile(r'^\s*(?:@\w+\s+)*(public |private |protected |static |final |abstract |sealed |non-sealed )*(class|interface|enum|record) ')
strip_str = re.compile(r'"(?:[^"\\]|\\.)*"')
for p in sorted(files):
    name = os.path.splitext(os.path.basename(p))[0]
    if not pattern.match(name):
        continue
    src = files[p]
    rel = os.path.relpath(p, root).replace('\\', '/')
    out.write(f'=== {rel}  (used by: {", ".join(sorted(refs[name])[:8])})\n')
    depth = 0
    type_depths = []
    pending_type = False
    for l in src.splitlines():
        code = strip_str.sub('""', l)
        s = l.strip()
        is_member = type_depths and depth == type_depths[-1]
        if decl.match(l) or (is_member and s and not s.startswith(('@', '}', '//', '*', '/*'))):
            if len(s) > 160:
                s = s[:160] + '...'
            if decl.match(l) or is_member:
                out.write('  ' + '  ' * max(0, len(type_depths) - 1) + s + '\n')
        if decl.match(l):
            pending_type = True
        for ch in code:
            if ch == '{':
                depth += 1
                if pending_type:
                    type_depths.append(depth)
                    pending_type = False
            elif ch == '}':
                if type_depths and depth == type_depths[-1]:
                    type_depths.pop()
                depth -= 1
    strs = []
    for s in re.findall(r'"((?:[^"\\]|\\.){3,70})"', src):
        if s not in strs:
            strs.append(s)
    if strs:
        out.write('  STR: ' + ' | '.join(strs[:10]) + '\n')
