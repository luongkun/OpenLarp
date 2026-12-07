"""Source-level polish of Vineflower output.

* renames `varN` / `varNx` locals and parameters to type-derived names, per method body
* keeps names unique inside the method and away from fields / keywords / types
usage: polish.py <src-root>
"""
import os, re, sys

KEYWORDS = set('''abstract assert boolean break byte case catch char class const continue default do double else enum
extends final finally float for goto if implements import instanceof int interface long native new package private
protected public return short static strictfp super switch synchronized this throw throws transient try void volatile
while true false null var record yield sealed permits'''.split())

PRIM = {'int': 'i', 'long': 'l', 'double': 'd', 'float': 'f', 'boolean': 'flag', 'byte': 'b', 'char': 'c', 'short': 's'}
SPECIAL = {
    'String': 'text', 'Object': 'obj', 'MinecraftClient': 'client', 'ClientPlayerEntity': 'player',
    'PlayerEntity': 'player', 'ClientWorld': 'world', 'World': 'world', 'DrawContext': 'context', 'MatrixStack': 'matrices',
    'Vec3d': 'vec', 'BlockPos': 'pos', 'BlockState': 'state', 'ItemStack': 'stack', 'Entity': 'entity',
    'LivingEntity': 'living', 'Box': 'box', 'Text': 'text', 'MutableText': 'text', 'Identifier': 'id', 'JsonObject': 'json',
    'JsonElement': 'json', 'JsonArray': 'array', 'StringBuilder': 'builder', 'Iterator': 'it', 'Exception': 'e',
    'RuntimeException': 'e', 'IOException': 'e', 'Throwable': 't', 'IllegalArgumentException': 'e',
    'IllegalStateException': 'e', 'InterruptedException': 'e', 'Matrix4f': 'matrix', 'Quaternionf': 'rotation',
    'Vector3f': 'vec', 'Direction': 'direction', 'Hand': 'hand', 'Setting': 'setting', 'Module': 'module',
    'Path': 'path', 'File': 'file', 'UUID': 'uuid', 'Random': 'random', 'RandomGenerator': 'random',
    'VertexConsumer': 'consumer', 'BufferBuilder': 'buffer', 'ByteBuffer': 'buffer', 'Runnable': 'task',
    'CompletableFuture': 'future', 'Optional': 'optional', 'Matcher': 'matcher', 'Pattern': 'pattern',
    'Window': 'window', 'Camera': 'camera', 'Item': 'item', 'Block': 'block', 'Screen': 'screen',
    'BooleanSupplier': 'condition', 'Supplier': 'supplier', 'Consumer': 'consumer', 'Predicate': 'filter',
    'Function': 'fn', 'BiFunction': 'fn', 'Map': 'map', 'List': 'list', 'Set': 'set', 'Collection': 'items',
    'ArrayList': 'list', 'HashMap': 'map', 'HashSet': 'set', 'LinkedHashMap': 'map', 'ArrayDeque': 'queue',
    'Deque': 'queue', 'Entry': 'entry', 'Packet': 'packet',
}

decl_re = re.compile(
    r'(?P<type>\b(?:[A-Z][\w]*(?:\.[A-Z]\w*)*|int|long|double|float|boolean|byte|char|short)'
    r'(?:<[^;(){}=]*?>)?(?:\[\])*)\s+(?P<name>var\d+x*)\b')
lambda_single = re.compile(r'(?<![\w.])(?P<name>var\d+x*)\s*->')
lambda_multi = re.compile(r'\((?P<names>\s*var\d+x*(?:\s*,\s*var\d+x*)+\s*)\)\s*->')
var_tok = re.compile(r'\bvar\d+x*\b')
ident = re.compile(r'\b[A-Za-z_]\w*\b')


def base_name(t):
    t = re.sub(r'<.*>', '', t)
    arr = t.endswith('[]')
    t = t.replace('[]', '')
    simple = t.split('.')[-1]
    if simple in PRIM:
        n = PRIM[simple]
    elif simple in SPECIAL:
        n = SPECIAL[simple]
    else:
        n = simple[0].lower() + simple[1:]
        n = re.sub(r'^(Type)$', 'value', n)
    if arr:
        n = n + 's' if not n.endswith('s') else n + 'Array'
    if n in KEYWORDS:
        n += 'Value'
    return n


def method_spans(src):
    """Yield (start, end) spans for each outermost method/lambda-containing member body inside type bodies."""
    spans = []
    depth = 0
    i = 0
    n = len(src)
    type_depths = []
    member_start = None
    in_str = None
    last_stmt = 0
    while i < n:
        ch = src[i]
        if in_str:
            if ch == '\\':
                i += 2
                continue
            if ch == in_str:
                in_str = None
            i += 1
            continue
        if ch in '"\'':
            # text blocks
            if src.startswith('"""', i):
                j = src.find('"""', i + 3)
                i = j + 3 if j >= 0 else n
                continue
            in_str = ch
            i += 1
            continue
        if ch == '/' and src.startswith('//', i):
            j = src.find('\n', i)
            i = j if j >= 0 else n
            continue
        if ch == '/' and src.startswith('/*', i):
            j = src.find('*/', i)
            i = j + 2 if j >= 0 else n
            continue
        if ch == '{':
            header = src[last_stmt:i]
            is_type = re.search(r'\b(class|interface|enum|record)\s+\w+', header) and not re.search(r'\bnew\s', header)
            if is_type and (not type_depths or depth + 1 > type_depths[-1]) and member_start is None:
                type_depths.append(depth + 1)
            elif type_depths and depth == type_depths[-1] and member_start is None:
                member_start = last_stmt
            depth += 1
            last_stmt = i + 1
        elif ch == '}':
            if member_start is not None and type_depths and depth == type_depths[-1] + 1:
                spans.append((member_start, i + 1))
                member_start = None
            if type_depths and depth == type_depths[-1]:
                type_depths.pop()
            depth -= 1
            last_stmt = i + 1
        elif ch == ';':
            if member_start is None:
                last_stmt = i + 1
        i += 1
    return spans


def split_redeclarations(body):
    """Vineflower sometimes re-declares the same varN with another type once the first one is dead
    (typically after a string switch). Give every re-declaration its own token from that point on."""
    done = set()
    while True:
        positions = {}
        for m in decl_re.finditer(body):
            positions.setdefault(m.group('name'), []).append((m.start('name'), m.group('type')))
        # only same-block re-declarations (a deeper one is a legal shadow inside an anonymous class)
        def depth(p):
            return body.count('{', 0, p) - body.count('}', 0, p)
        for n in list(positions):
            d0 = depth(positions[n][0][0])
            positions[n] = [positions[n][0]] + [x for x in positions[n][1:] if depth(x[0]) == d0]
        todo = [(n, d) for n, d in positions.items() if n not in done and len(d) >= 2 and len({t for _, t in d}) >= 2]
        if not todo:
            return body
        name, decls = todo[0]
        done.add(name)
        # tokens before the 2nd declaration keep the name; between declaration k and k+1 they get suffix dk
        out = []
        bounds = [p for p, _ in decls[1:]] + [len(body)]
        out.append(body[:bounds[0]])
        for k in range(len(bounds) - 1):
            out.append(re.sub(r'\b' + name + r'\b', f'{name}d{k + 2}', body[bounds[k]:bounds[k + 1]]))
        body = ''.join(out)
    return body


var_tok = re.compile(r'\bvar\d+x*(?:d\d+)?\b')
decl_re = re.compile(
    r'(?P<type>\b(?:[A-Z][\w]*(?:\.[A-Z]\w*)*|int|long|double|float|boolean|byte|char|short)'
    r'(?:<[^;(){}=]*?>)?(?:\[\])*)\s+(?P<name>var\d+x*(?:d\d+)?)\b')


def polish_body(body, reserved, file_used):
    body = split_redeclarations(body)
    decls = {}
    for m in decl_re.finditer(body):
        decls.setdefault(m.group('name'), m.group('type'))
    for m in lambda_single.finditer(body):
        decls.setdefault(m.group('name'), None)
    for m in lambda_multi.finditer(body):
        for nm in m.group('names').split(','):
            decls.setdefault(nm.strip(), None)
    if not decls:
        return body
    used = set(ident.findall(body)) | reserved | file_used
    mapping = {}
    for v in sorted(decls, key=lambda s: (len(s), s)):
        t = decls[v]
        base = base_name(t) if t else 'arg'
        nm = base
        k = 2
        while nm in used or nm in KEYWORDS:
            nm = f'{base}{k}'
            k += 1
        used.add(nm)
        file_used.add(nm)
        mapping[v] = nm
    return var_tok.sub(lambda m: mapping.get(m.group(0), m.group(0)), body)


def polish_file(path):
    src = open(path, encoding='utf-8').read()
    if 'var' not in src:
        return False
    fields = set(re.findall(r'^\s+(?:[\w<>\[\], ?.]+)\s+(\w+)\s*(?:=|;)', src, re.M))
    types = set(re.findall(r'\b([A-Z]\w*)\b', src))
    reserved = fields | types | {'mc'}
    file_used = set(ident.findall(src))
    out = []
    pos = 0
    for s, e in method_spans(src):
        out.append(src[pos:s])
        out.append(polish_body(src[s:e], reserved, file_used))
        pos = e
    out.append(src[pos:])
    new = ''.join(out)
    if new != src:
        open(path, 'w', encoding='utf-8').write(new)
        return True
    return False


if __name__ == '__main__':
    changed = 0
    left = 0
    for dp, _, fs in os.walk(sys.argv[1]):
        for f in fs:
            if f.endswith('.java'):
                p = os.path.join(dp, f)
                if polish_file(p):
                    changed += 1
                left += len(var_tok.findall(open(p, encoding='utf-8').read()))
    print('files changed', changed, 'remaining varN tokens', left)
