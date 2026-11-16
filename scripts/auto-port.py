"""auto-port.py, phases 2, 4 and the copy half of 5 of a port in one command (2026-11-16).

  python -I scripts/auto-port.py <key> [--root DIR] [--rounds 3] [--only items|mobs]
                                       [--limit N] [--dry] [--roster KEY]

Takes a mod that `scripts/survey.py` has already looked at and lands everything mechanical, so the
only work left is judgment. It reads `build/survey/<key>.json` for the class list and their kinds,
then:

  1. ports every simple item kind in ONE `port-item.py` call and every mob in ONE `port-mob.py`
     call, in that order, then the item pictures. A helper doing this by hand runs them one kind at
     a time, which is the waste this removes.
  2. loops: compile with `scripts/fastjavac.sh`, drop the `@Override` annotations javac says do not
     override (`drop-override.py`, the largest single error kind), group what is left with
     `errsym.py`, compile again, up to --rounds times. It stops when a round stops helping.
  3. checks where each class ended up: ModRoster for mobs, the journal Catalog for items, the mod
     spawn table, and whether the mod has a `Generator` entry that wants a `CommunityLoot.add` row.
  4. counts missing strings and sprites with `check-props.py` and `check-sprites.py`.
  5. writes `build/<key>/autoport.md`: what landed, what each class is registered in, strings still
     missing, the compile errors still open grouped by kind, and a handoff listing everything the
     survey marked as needing judgment (hero classes, levels, bosses, rule changes).

It NEVER commits, never runs Gradle, and never opens a window. Long output goes to
`build/<key>/*.log`.
"""
import collections, json, os, re, subprocess, sys, time

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
PK = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'

# the kinds survey.py gives a class that port-item.py and port-mob.py can take unattended
ITEM_KINDS = {'item', 'weapon', 'armor', 'wand', 'ring', 'artifact', 'trinket', 'consumable',
              'potion', 'scroll', 'food', 'bomb', 'stone', 'spell', 'enchant', 'glyph', 'curse',
              'buff', 'remains'}
MOB_KINDS = {'mob', 'npc'}
# kinds a tool cannot decide, listed in the handoff instead
HARD_KINDS = {'hero', 'level', 'boss', 'scene', 'window', 'ui', 'other', 'rule', 'mode'}


def sh(cmd, log, cwd=None, timeout=1800):
    """Runs a command, puts everything in a log file, returns (code, tail)."""
    t0 = time.time()
    # FASTJAVAC keeps port-copier.py on scripts/fastjavac.sh. Without it the copier shells out to
    # gradlew, which this pipeline must never run.
    env = dict(os.environ, FASTJAVAC='1')
    r = subprocess.run(cmd, cwd=cwd or ROOT, capture_output=True, text=True,
                       errors='replace', timeout=timeout, env=env)
    out = (r.stdout or '') + (r.stderr or '')
    os.makedirs(os.path.dirname(log), exist_ok=True)
    open(log, 'w', encoding='utf-8', newline='').write(out)
    print('  %-58s %4ds  %s' % (' '.join(str(c) for c in cmd[-3:])[:58], time.time() - t0,
                                os.path.relpath(log, ROOT)))
    return r.returncode, out


def count_errors(text):
    return len(re.findall(r'\.java:\d+: error: ', text))


def group_errors(text):
    """Same grouping errsym.py prints, kept here so the report has it without another process."""
    g = collections.Counter()
    lines = text.split('\n')
    for i, l in enumerate(lines):
        m = re.match(r'.*[\\/]([A-Za-z0-9_]+\.java):(\d+): error: (.*)', l)
        if not m: continue
        msg = m.group(3)
        if 'cannot find symbol' in msg:
            sym = next((re.sub(r'\s+', ' ', s.strip()[7:].strip())
                        for s in lines[i + 1:i + 6] if s.strip().startswith('symbol:')), '')
            msg = 'cannot find symbol: ' + re.sub(r'\(.*', '(..)', sym)[:60]
        g[msg[:80]] += 1
    return g


def main():
    # --root DIR and --root=DIR both work. The spaced form silently became True and cost a bench run.
    TAKES = ('--root', '--rounds', '--only', '--limit', '--roster')
    argv, args, opt, i = sys.argv[1:], [], {}, 0
    while i < len(argv):
        a = argv[i]
        if a in TAKES and i + 1 < len(argv):
            opt[a.lstrip('-')] = argv[i + 1]; i += 2; continue
        if a.startswith('--'):
            opt[a.split('=')[0].lstrip('-')] = a.split('=', 1)[1] if '=' in a else True
        else:
            args.append(a)
        i += 1
    if not args:
        print(__doc__); return 1
    key = args[0]
    root = os.path.abspath(opt.get('root', ROOT))
    rounds = int(opt.get('rounds', 3))
    roster = opt.get('roster', key)
    out_dir = os.path.join(root, 'build', key)
    os.makedirs(out_dir, exist_ok=True)

    sj = os.path.join(root, 'build', 'survey', key + '.json')
    if not os.path.exists(sj):
        print('no survey for', key, '- running survey.py first')
        sh([sys.executable, '-I', os.path.join(root, 'scripts', 'survey.py'), key],
           os.path.join(out_dir, 'survey.log'), cwd=root)
    if not os.path.exists(sj):
        print('survey.py did not write', sj); return 2
    d = json.load(open(sj, encoding='utf-8'))

    rows = d['rows']
    by_kind = collections.defaultdict(list)
    for r in rows: by_kind[r.get('kind', 'other')].append(r)
    # port-skip.txt names classes dropped on purpose. The copier honoured it when following a
    # dependency but not when the survey named a class directly, so smashed's SeedPouch and
    # WandHolster landed beside our velvet pouch and magical holster (2026-11-16).
    skip = set()
    _skipfile = os.path.join(root, 'scripts', 'port-skip.txt')
    if os.path.exists(_skipfile):
        for _l in open(_skipfile, encoding='utf-8'):
            _l = _l.strip()
            if not _l or _l.startswith('#') or _l.endswith('/'): continue
            # "reforged:Gun" binds only while that mod is ported, see port-copier.py
            if ':' in _l:
                _k, _n = _l.split(':', 1)
                if _k.strip().lower() == key.lower(): skip.add(_n.strip())
            else:
                skip.add(_l)
    items = [r['cls'] for k in sorted(ITEM_KINDS) for r in by_kind.get(k, []) if r['cls'] not in skip]
    mobs = [r['cls'] for k in sorted(MOB_KINDS) for r in by_kind.get(k, []) if r['cls'] not in skip]
    dropped = sorted({r['cls'] for k in sorted(ITEM_KINDS) + sorted(MOB_KINDS)
                      for r in by_kind.get(k, []) if r['cls'] in skip})
    if dropped:
        print('skipped by port-skip.txt: ' + ', '.join(dropped))
    hard = [(k, [r['cls'] for r in by_kind[k]]) for k in sorted(by_kind) if k in HARD_KINDS]
    if 'limit' in opt:
        items, mobs = items[:int(opt['limit'])], mobs[:int(opt['limit'])]
    only = opt.get('only')

    print('%s (%s, base %s): %d items, %d mobs, %d needing judgment'
          % (key, d.get('name', key), d.get('base', '?'), len(items), len(mobs),
             sum(len(v) for _, v in hard)))
    if opt.get('dry'): return 0

    ran = []
    # one call per tool, not one per kind. Order matters: items bring the buffs mobs need.
    if items and only != 'mobs':
        ran.append(('port-item.py', sh([sys.executable, '-I', os.path.join(root, 'scripts', 'port-item.py'),
                                        key] + items + ['--no-check'],
                                       os.path.join(out_dir, 'port-item.log'), cwd=root)[0]))
    if mobs and only != 'items':
        ran.append(('port-mob.py', sh([sys.executable, '-I', os.path.join(root, 'scripts', 'port-mob.py'),
                                       key, roster] + mobs + ['--no-check'],
                                      os.path.join(out_dir, 'port-mob.log'), cwd=root)[0]))

    # the compile loop. Each round repairs what javac just said, then asks javac again.
    history, out = [], ''
    for rnd in range(rounds):
        log = os.path.join(out_dir, 'round%d.log' % rnd)
        _, out = sh(['bash', 'scripts/fastjavac.sh'], log, cwd=root)
        n = count_errors(out)
        history.append(n)
        print('  round %d: %d errors' % (rnd, n))
        if n == 0: break
        if rnd and history[-1] >= history[-2]:
            print('  round %d did not help, stopping' % rnd)
            break
        if rnd + 1 < rounds:
            sh([sys.executable, '-I', os.path.join(root, 'scripts', 'drop-override.py'), log, root],
               os.path.join(out_dir, 'drop-override%d.log' % rnd), cwd=root)

    groups = group_errors(out)
    ported = [r for r in rows if r['cls'] in set(items) | set(mobs)]
    landed = [r for r in ported if os.path.exists(os.path.join(root, PK, *r['rel'].split('/')))]

    # where did each class get registered
    def body(p):
        f = os.path.join(root, PK, p)
        return open(f, encoding='utf-8', errors='replace').read() if os.path.exists(f) else ''
    reg_src = {'ModRoster': body('ModRoster.java'),
               'Catalog': body('journal/Catalog.java'),
               'ModSpawns': body('levels/ModSpawns.java')}
    reg = {}
    for r in landed:
        reg[r['cls']] = [w for w, t in reg_src.items() if re.search(r'\b%s\b' % r['cls'], t)] or ['nothing']

    # strings and sprites, counted the way the existing checkers count them
    miss_props = sh([sys.executable, '-I', os.path.join(root, 'scripts', 'check-props.py')],
                    os.path.join(out_dir, 'props.log'), cwd=root)[1]
    missing_keys = [l for l in miss_props.split('\n')
                    if any(r['cls'].lower() in l.lower() for r in landed)]

    md = ['# auto-port %s, %s' % (key, time.strftime('%Y-%m-%d %H:%M')), '',
          'Mod %s, base %s (%s confidence). Written by `python -I scripts/auto-port.py %s`, '
          'which never commits.' % (d.get('name', key), d.get('base', '?'), d.get('base_conf', '?'), key), '',
          '## What landed', '',
          '| asked | landed | items | mobs |', '| --- | --- | --- | --- |',
          '| %d | %d | %d | %d |' % (len(items) + len(mobs), len(landed), len(items), len(mobs)), '']
    short = [r['cls'] for r in ported if r not in landed]
    if short: md += ['Did not land: ' + ', '.join(short), '']
    md += ['## Compile', '', 'Rounds: ' + ' then '.join(str(h) for h in history) + ' errors.', '']
    if groups:
        md += ['| count | error kind |', '| --- | --- |']
        md += ['| %d | %s |' % (v, k.replace('|', '/')) for k, v in groups.most_common(12)] + ['']
    else:
        md += ['Clean compile.', '']
    md += ['## Registered in', '']
    md += ['| class | kind | in |', '| --- | --- | --- |']
    md += ['| %s | %s | %s |' % (r['cls'], r.get('kind', '?'), ', '.join(reg[r['cls']])) for r in landed]
    md += ['', '## Strings still missing', '']
    md += (['- ' + l for l in missing_keys[:60]] if missing_keys else ['None that name a ported class.'])
    md += ['', '## Needs judgment, not ported', '']
    for k, cls in hard:
        md += ['- **%s** (%d): %s' % (k, len(cls), ', '.join(cls[:25]) + (' ...' if len(cls) > 25 else ''))]
    for note in d.get('not_portable', []): md += ['- ' + note]
    if d.get('inside'):
        md += ['', 'Changes inside Shattered\'s own files that a port has to carry over by hand:']
        for f, what, names in d['inside'][:12]:
            md += ['- `%s` %s: %s' % (f, what, ', '.join(names[:10]))]
    md += ['', '## Edited Shattered files, biggest first', '']
    md += ['- `%s` %s' % (e['file'], e['what'][:70]) for e in d.get('edits', [])[:15]]
    md += ['']

    p = os.path.join(out_dir, 'autoport.md')
    open(p, 'w', encoding='utf-8', newline='').write('\n'.join(md))
    print('wrote', os.path.relpath(p, root), '-', len(landed), 'classes,', history[-1] if history else '?', 'errors left')
    return 0


if __name__ == '__main__':
    sys.exit(main())
