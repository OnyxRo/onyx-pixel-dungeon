"""mod-mindiff.py <mod package folder> <mod package.dotted> <tag> [<tag> ...]

For mods whose Shattered base is unclear. Diffs every java file of the mod against the same file
in each ~/mod-sources/shattered-<tag> clone and keeps the closest tag, ignoring imports, comments
and whitespace. What is left over is the mod's own change. Prints "lines tag file", biggest first.
Example (Serenity, Android only layout):
  python -I scripts/mod-mindiff.py ~/mod-sources/serenity/android/src/main/java/com/seasluggames/serenitypixeldungeon/android com.seasluggames.serenitypixeldungeon.android 0.9.1d 0.9.2b 0.9.3c
"""
import os, sys, difflib
MOD = os.path.expanduser(sys.argv[1])
PKG = sys.argv[2]
TAGS = sys.argv[3:]
SP = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
def norm(t):
    t = t.replace(PKG, 'com.shatteredpixel.shatteredpixeldungeon')
    out = []
    for l in t.splitlines():
        s = l.strip()
        if not s or s.startswith('import ') or s.startswith('//') or s.startswith('*') or s.startswith('/*'):
            continue
        out.append(' '.join(s.split()))
    return out
rows = []
for d, _, fs in os.walk(MOD):
    for f in fs:
        if not f.endswith('.java'): continue
        p = os.path.join(d, f)
        rel = os.path.relpath(p, MOD).replace(os.sep, '/')
        m = norm(open(p, encoding='utf-8', errors='replace').read())
        best = None
        for t in TAGS:
            bp = os.path.expanduser('~/mod-sources/shattered-%s/%s/%s' % (t, SP, rel))
            if not os.path.exists(bp): continue
            b = norm(open(bp, encoding='utf-8', errors='replace').read())
            n = sum(1 for l in difflib.unified_diff(b, m, n=0) if l[:1] in '+-' and l[:3] not in ('+++', '---'))
            if best is None or n < best[0]: best = (n, t)
        rows.append((best[0] if best else 9999, best[1] if best else 'NEW', rel))
rows.sort(reverse=True)
for r in rows:
    if r[0] > 0: print(r[0], r[1], r[2])
