"""Compiler-driven repair of common decompiler artifacts.

Reads javac diagnostics (path:line: error: msg / source line / caret line) and patches the sources in place:
  * mixin `this` used as the target type          -> ((Target) (Object) this)
  * mixin `this` compared with the target type    -> (Object) this
  * typed for-each over a raw collection           -> for (T v : (Iterable<T>) (Iterable<?>) expr)
  * `T x = <Object expr>` (raw generic return)     -> T x = (T) <expr>
usage: compile_fix.py <javac-log> [<javac-log> ...]
"""
import re, sys, collections

diag = re.compile(r'^(?P<path>[A-Za-z]:\\[^:]+\.java|/[^:]+\.java):(?P<line>\d+): error: (?P<msg>.*)$')


def parse(paths):
    out = []
    for p in paths:
        try:
            lines = open(p, encoding='utf-8', errors='replace').read().splitlines()
        except FileNotFoundError:
            continue
        for i, l in enumerate(lines):
            m = diag.match(l)
            if not m:
                continue
            caret = None
            for j in range(i + 1, min(i + 6, len(lines))):
                if lines[j].strip() == '^':
                    caret = lines[j].index('^')
                    break
                if diag.match(lines[j]):
                    break
            out.append((m.group('path'), int(m.group('line')), m.group('msg'), caret))
    # de-duplicate (gradle prints stdout+stderr)
    return list(dict.fromkeys(out))


def matching_paren(s, start):
    depth = 0
    for k in range(start, len(s)):
        if s[k] == '(':
            depth += 1
        elif s[k] == ')':
            depth -= 1
            if depth == 0:
                return k
    return -1


def fix_line(src_line, msg, col):
    m = re.match(r'incompatible types: (\w+Mixin\w*) cannot be converted to (.+)$', msg)
    if m and col is not None and src_line.startswith('this', col):
        if re.match(r'this\s+instanceof\b', src_line[col:]):  # a cast here would throw before the type test
            return src_line[:col] + '(Object) this' + src_line[col + 4:]
        return src_line[:col] + f'(({m.group(2)}) (Object) this)' + src_line[col + 4:]
    m = re.match(r'incomparable types: (\w+Mixin\w*) and (.+)$', msg) or re.match(r'incomparable types: (.+) and (\w+Mixin\w*)$', msg)
    if m:
        line = re.sub(r'(?:\(Object\) )+this', 'this', src_line)
        new = re.sub(r'(?<![\w.])this(?=\s*[!=]=)', '(Object) this', line)
        new = re.sub(r'(?<=[!=]= )this\b(?!\s*\.)', '(Object) this', new)
        if new != src_line:
            return new
    m = re.match(r'incompatible types: ([\w.<>]+) cannot be converted to ([\w.]+)$', msg)
    if m and 'instanceof' in src_line:
        target = m.group(2).split('.')[-1]
        new = re.sub(r'(?<![\w.)])([\w.]+)(\s+instanceof\s+(?:[\w.]+\.)?' + re.escape(target) + r'\b)', r'((Object) \1)\2', src_line)
        if new != src_line:
            return new
    if m:
        target = m.group(2).split('.')[-1]
        new = re.sub(r'\(((?:[\w.]+\.)?' + re.escape(target) + r')\)(?!\s*\(Object\))', r'(\1) (Object) ', src_line, count=1)
        if new != src_line and m.group(1) != 'Object':
            return new
    m = re.match(r'incompatible types: Object cannot be converted to (.+)$', msg)
    if m:
        fe = re.match(r'^(\s*for \((?:final )?)(.+?) (\w+) : (.*)$', src_line)
        if fe and '(Iterable<' not in src_line:
            head, typ, var, rest = fe.groups()
            # rest = expr) {   -> find the ')' closing the for header
            depth = 1
            for k, ch in enumerate(rest):
                if ch == '(':
                    depth += 1
                elif ch == ')':
                    depth -= 1
                    if depth == 0:
                        expr = rest[:k]
                        box = {'int': 'Integer', 'long': 'Long', 'double': 'Double', 'float': 'Float', 'boolean': 'Boolean',
                               'char': 'Character', 'byte': 'Byte', 'short': 'Short'}.get(typ, typ)
                        return f'{head}{typ} {var} : (Iterable<{box}>) (Iterable<?>) {expr}{rest[k:]}'
        dm = re.match(r'^(\s*(?:final )?)([A-Za-z_][\w.<>\[\], ?]*?) (\w+) = (.*)$', src_line)
        if dm and col is not None:
            prefix_len = len(dm.group(1)) + len(dm.group(2)) + 1 + len(dm.group(3)) + 3
            if col >= prefix_len:
                typ = dm.group(2)
                return src_line[:prefix_len] + f'({typ}) ' + src_line[prefix_len:]
        am = re.match(r'^(\s*)([\w.\[\]]+) = (.*)$', src_line)
        if am and col is not None and col == len(am.group(1)) + len(am.group(2)) + 3 and re.fullmatch(r'[\w.<>\[\], ?]+', m.group(1).strip()) and 'CAP#' not in m.group(1):
            return src_line[:col] + f'({m.group(1)}) ' + src_line[col:]
    return None


def fix_captures(lines, items):
    """`local variables referenced from a lambda expression must be final or effectively final`:
    copy the variable into a final local before the statement that creates the lambda and use the copy inside."""
    fixed = 0
    todo = {}
    for line, msg, col in items:
        if 'referenced from a lambda expression must be final' not in msg and \
           'referenced from an inner class must be final' not in msg:
            continue
        if col is None:
            continue
        m = re.match(r'\w+', lines[line - 1][col:])
        if not m:
            continue
        var = m.group(0)
        # lambda header: nearest line at/above with '->' (or 'new ... {' for inner classes)
        h = line - 1
        while h >= 0 and '->' not in lines[h] and not re.search(r'\bnew\s+[\w.<>]+\(.*\)\s*\{', lines[h]):
            h -= 1
        if h < 0:
            continue
        # statement start: walk up while the previous line does not end a statement/block
        s = h
        while s > 0 and not re.search(r'[;{}]\s*$', lines[s - 1]) and not lines[s - 1].strip().startswith('//'):
            s -= 1
        todo.setdefault((s, var), []).append((h, line - 1))
    for (s, var), spans in sorted(todo.items(), key=lambda kv: -kv[0][0]):
        # declared type: search upwards for "<Type> var" (param or local)
        typ = None
        for k in range(s, max(-1, s - 400), -1):
            dm = re.search(r'(?:^|[(,]\s*|\s)((?:final\s+)?[\w.]+(?:<[^;()]*?>)?(?:\[\])*)\s+' + re.escape(var) + r'\s*(?:[=;,)]|:)', lines[k])
            if dm and dm.group(1).split()[-1] not in ('return', 'new', 'else', 'case', 'throw'):
                typ = dm.group(1).replace('final ', '').strip()
                break
        if typ is None:
            typ = 'var'
        copy = var + 'Final'
        text = '\n'.join(lines)
        k2 = 2
        while re.search(r'\b' + copy + r'\b', text):
            copy = f'{var}Final{k2}'
            k2 += 1
        # end of the lambda/inner class body: brace-match from the header line
        end = max(l for _, l in spans)
        h0 = min(h for h, _ in spans)
        depth, started = 0, False
        for k in range(h0, min(len(lines), h0 + 2000)):
            for ch in re.sub(r'"(?:[^"\\]|\\.)*"', '""', lines[k]):
                if ch == '{':
                    depth += 1; started = True
                elif ch == '}':
                    depth -= 1
            if started and depth <= 0:
                end = max(end, k)
                break
        for k in range(h0, end + 1):
            seg = lines[k]
            if k == h0 and '->' in seg:
                head, arrow, tail = seg.partition('->')
                lines[k] = head + arrow + re.sub(r'(?<![\w.])' + re.escape(var) + r'\b', copy, tail)
            else:
                lines[k] = re.sub(r'(?<![\w.])' + re.escape(var) + r'\b', copy, seg)
        indent = re.match(r'\s*', lines[s]).group(0)
        lines.insert(s, f'{indent}final {typ} {copy} = {var};')
        fixed += 1
    return fixed


def main():
    diags = parse(sys.argv[1:])
    by_file = collections.defaultdict(list)
    for path, line, msg, col in diags:
        by_file[path].append((line, msg, col))
    fixed = 0
    for path, items in by_file.items():
        lines = open(path, encoding='utf-8').read().split('\n')
        if any('must be final or effectively final' in msg for _, msg, _ in items):
            fixed += fix_captures(lines, items)
            open(path, 'w', encoding='utf-8').write('\n'.join(lines))
            continue
        done = set()
        for line, msg, col in sorted(items, key=lambda x: (x[0], -(x[2] or 0))):
            if (line, msg) in done:
                continue
            new = fix_line(lines[line - 1], msg, col)
            if new and new != lines[line - 1]:
                lines[line - 1] = new
                fixed += 1
                done.add((line, msg))
        open(path, 'w', encoding='utf-8').write('\n'.join(lines))
    print('diagnostics', len(diags), 'fixed', fixed)


if __name__ == '__main__':
    main()
