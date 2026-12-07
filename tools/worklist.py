"""Compact per-method worklist for semantic naming.
usage: worklist.py <families.tsv> <src-root> <out.txt>
line: id | refs | Owner.name(params)->ret | calls | strings | fields | short body
"""
import os, re, sys, collections

fam_path, root, out_path = sys.argv[1:4]
fams = [l.rstrip('\n').split('\t') for l in open(fam_path, encoding='utf-8')]

src_cache = {}
def source(owner):
    top = owner.split('$')[0]
    p = os.path.join(root, top.replace('/', os.sep) + '.java')
    if p not in src_cache:
        src_cache[p] = open(p, encoding='utf-8').read() if os.path.exists(p) else ''
    return src_cache[p]

all_src = []
for dp, _, fs in os.walk(root):
    for f in fs:
        if f.endswith('.java'):
            all_src.append(open(os.path.join(dp, f), encoding='utf-8').read())
tok = collections.Counter()
for s in all_src:
    tok.update(re.findall(r'(?:\.|::|\b)([a-z]\w*)\s*(?=\(|\b)', s))

def simple(t):
    t = t.split('/')[-1]
    return t.split('$')[-1]

TYPES = 'Int|Double|Float|Long|Byte|Char|Short|Boolean|Flag|Text|Obj|String|IntValue|DoubleValue|FloatValue|LongValue|Ints|Doubles|Floats|Longs|Bytes|FloatArray|DoubleArray|IntArray|Vec3d|Box|List|Map|Set|Matrix4f|Snapshot|State|Mode|Callback'
PLACEHOLDER = re.compile(r'^(update|check)\d*$|^(handle|test|compute)[A-Z]|For[A-Z]|^(get|is|set)(' + TYPES + r')\d*$|^get\w*\d+$')
PRIMS = {'Z': 'bool', 'B': 'byte', 'C': 'char', 'S': 'short', 'I': 'int', 'J': 'long', 'F': 'float', 'D': 'double', 'V': 'void'}

def desc_types(d):
    def conv(x):
        dims = len(x) - len(x.lstrip('['))
        x = x.lstrip('[')
        base = simple(x[1:-1]) if x.startswith('L') else PRIMS[x]
        return base + '[]' * dims
    args = [conv(a) for a in re.findall(r'\[*(?:L[^;]+;|[ZBCSIJFD])', d[1:d.index(')')])]
    return args, conv(d[d.index(')') + 1:])

def body_of(src, name, nparams):
    for m in re.finditer(r'\n[ \t]+(?:@\w+(?:\([^)]*\))?\s+)*(?:(?:public|private|protected|static|final|synchronized|abstract|default)\s+)*[\w<>\[\],.? ]+\s' + re.escape(name) + r'\(([^)]*)\)[^;{]*\{', src):
        ps = m.group(1).strip()
        cnt = 0 if not ps else ps.count(',') + 1 - ps.count('<') * 0
        # crude generic-comma correction
        cnt = 0 if not ps else len(re.split(r',(?![^<]*>)', ps))
        if cnt != nparams:
            continue
        i = m.end() - 1
        depth = 0
        for j in range(i, len(src)):
            if src[j] == '{': depth += 1
            elif src[j] == '}':
                depth -= 1
                if depth == 0:
                    return src[i + 1:j]
    return None

out = open(out_path, 'w', encoding='utf-8')
rows = []
for i, f in enumerate(fams):
    so, sn, sd, no, nn, nd, kind, acc, cnt = f
    if kind != 'H' or no.startswith('com/larpclient/protection') or not PLACEHOLDER.search(nn):
        continue
    args, ret = desc_types(nd)
    body = body_of(source(no), nn, len(args)) or ''
    b = re.sub(r'"(?:[^"\\]|\\.)*"', '"S"', body)
    calls = []
    for c in re.findall(r'(?:([A-Z]\w*)\.|\.)?([a-z]\w*)\(', b):
        k = (c[0] + '.' if c[0] else '') + c[1]
        if c[1] not in ('getValue', 'get', 'equals', 'max', 'min', 'abs', 'clamp', 'if', 'for', 'while', 'switch', 'catch', 'size', 'add', 'put', 'isEmpty', 'contains', 'of', 'valueOf', 'floor', 'sqrt', 'sin', 'cos', 'round', 'toString', 'return', 'synchronized') and k not in calls:
            calls.append(k)
    strs = []
    for s in re.findall(r'"((?:[^"\\\n]|\\.){2,40})"', body):
        if s not in strs: strs.append(s)
    fields = []
    for fl in re.findall(r'this\.(\w+)(?!\()', b):
        if fl not in fields: fields.append(fl)
    flat = ' '.join(body.split())
    short = flat if len(flat) <= 90 else ''
    vis = 'pub' if int(acc) & 1 else ('prv' if int(acc) & 2 else 'pkg')
    st = ' static' if int(acc) & 8 else ''
    refs = tok.get(nn, 0)
    line = f'{i}|{vis}{st}|{nn}({", ".join(args)})->{ret}|{",".join(calls[:6])}|{"/".join(strs[:3])}|{short}'
    rows.append((no, line))
rows.sort(key=lambda r: r[0])
cur = None
for key, l in rows:
    if key != cur:
        out.write('## ' + key + '\n'); cur = key
    out.write(l + '\n')
print(len(rows), 'methods')
