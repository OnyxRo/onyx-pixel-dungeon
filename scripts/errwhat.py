"""errwhat.py <javac log> [kind]
For every error of a kind, prints what the code actually wrote, so a shim can be written for it.
  kind override  the signature on the line after a "does not override" error
  kind method    the symbol: line of every "cannot find symbol" method error
  kind other     every non "cannot find symbol" error message with its source line
Counts identical lines and prints most common first (2026-11-16, shim layer).
"""
import collections, os, re, sys

log = sys.argv[1]
kind = sys.argv[2] if len(sys.argv) > 2 else 'override'
root = sys.argv[3] if len(sys.argv) > 3 else '.'   # javac prints paths relative to the tree it ran in
t = open(log, encoding='utf-8', errors='replace').read().split('\n')
out = collections.Counter(); where = {}
for i, l in enumerate(t):
    m = re.match(r'(.*[\\/]([A-Za-z0-9_]+\.java)):(\d+): error: (.*)', l)
    if not m: continue
    path, f, ln, msg = m.group(1), m.group(2), int(m.group(3)), m.group(4)
    if kind == 'override' and 'does not override' not in msg: continue
    if kind == 'method' and 'cannot find symbol' not in msg: continue
    if kind == 'other' and ('cannot find symbol' in msg or 'does not override' in msg): continue
    key = None
    if kind == 'override':
        try: src = open(os.path.join(root, path), encoding='utf-8', errors='replace').read().split('\n')
        except OSError: continue
        for j in range(ln, min(ln + 4, len(src))):
            s = src[j].strip()
            if s and not s.startswith('@'): key = re.sub(r'\s+', ' ', s)[:110]; break
    elif kind == 'method':
        sym = loc = ''
        for j in range(i + 1, min(i + 6, len(t))):
            s = t[j].strip()
            if s.startswith('symbol:'): sym = re.sub(r'\s+', ' ', s[7:])
            if s.startswith('location:'): loc = re.sub(r'\s+', ' ', s[9:]); break
        if not sym.startswith(' method') and not sym.strip().startswith('method'): continue
        key = (sym.strip() + '  @ ' + re.sub(r'com\.shatteredpixel\.shatteredpixeldungeon\.', '', loc.strip()))[:120]
    else:
        src_line = ''
        try:
            src = open(os.path.join(root, path), encoding='utf-8', errors='replace').read().split('\n')
            src_line = re.sub(r'\s+', ' ', src[ln - 1].strip())[:60]
        except OSError: pass
        key = (msg[:70] + '  ||  ' + src_line)
    if key:
        out[key] += 1; where.setdefault(key, set()).add(f)
for k, v in out.most_common(40):
    print('%3d  %-112s %s' % (v, k, ' '.join(sorted(where[k])[:2])))
