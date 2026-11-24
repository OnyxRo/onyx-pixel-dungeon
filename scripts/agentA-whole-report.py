"""Summarises build/agentA-whole.tsv (WholeBossFight). Per boss floor: wins, median turns, damage per turn,
total damage over the fight, share from helpers, times Shattered's boss on the same depth (by damage per turn
and by whole-fight total). Usage: python -I scripts/agentA-whole-report.py build/agentA-whole.tsv"""
import sys, statistics as st
rows = {}
for line in open(sys.argv[1], encoding='utf-8'):
    p = line.rstrip('\n').split('\t')
    if p[0] != 'FIGHT' or p[7].startswith('ERROR') or p[7] == 'NOPLACE':
        continue
    key = (int(p[2]), p[1], p[3], p[4], p[5])
    won = p[7] == 'true'; turns = int(p[8]); total = int(p[9]); mx = int(p[10]); src = p[13] if len(p) > 13 else ''
    own = 0
    for kv in src.split():
        k, v = kv.rsplit('=', 1)
        if k == p[4]: own += int(v)
    rows.setdefault(key, []).append((won, turns, total, mx, own))
base = {}
for k, v in rows.items():
    if k[2] == 'shattered' and k[4] in ('Goo', 'Tengu', 'DM-300', 'King of Dwarves', 'Yog-Dzewa'):
        base[k[0]] = (st.median(r[2] / r[1] for r in v), st.median(r[2] for r in v))
print('| Floor | Boss | Mod | Level | Won | Turns | Per turn | Whole fight | From helpers | x per turn | x whole fight | Biggest hit |')
print('|---|---|---|---|---|---|---|---|---|---|---|---|')
for k in sorted(rows, key=lambda k: (k[0], k[2] != 'shattered', k[2], k[1])):
    v = rows[k]
    pt = st.median(r[2] / r[1] for r in v); tot = st.median(r[2] for r in v)
    allt = sum(r[2] for r in v); own = sum(r[4] for r in v)
    helpers = '%d%%' % round(100 * (allt - own) / allt) if allt else '-'
    b = base.get(k[0])
    xp = '%.1f' % (pt / b[0]) if b and b[0] else '-'
    xt = '%.1f' % (tot / b[1]) if b and b[1] else '-'
    print('| %d | %s | %s | %s | %d of %d | %d | %.1f | %d | %s | %s | %s | %d |' % (k[0], k[4], k[2], k[1], sum(r[0] for r in v), len(v), st.median(r[1] for r in v), pt, tot, helpers, xp, xt, max(r[3] for r in v)))
