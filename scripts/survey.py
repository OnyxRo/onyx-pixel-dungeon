"""survey.py, phase 1 of a port done ahead of time, for every open mod at once.

  python -I scripts/survey.py <key> [<key>...]   survey these mods
  python -I scripts/survey.py --open             the 17 open mods (build/pipeline/clones.md)
  python -I scripts/survey.py --all              every mods.txt key that is not ported yet

Writes build/survey/<key>.md per mod and build/survey/SUMMARY.md across all of them, so a porting
helper reads one file instead of running mod-report.py and reading core diffs by hand.

It never compiles anything and never runs a mod. It reuses the tools that already exist:
  * scripts/moddiff.py     mod against its Shattered base, package renamed back
  * scripts/mod-report.py  loaded with runpy, for the dependency closure, the foreign system notes
                           and the easy/shim/medium/hard tiers
  * scripts/renames.py     mod_package_dir(), for mods whose code is not under com.shatteredpixel

Each mod is surveyed in its own subprocess (--one <key>), because a big mod's caches are heavy and a
mod that fails should not take the batch down with it.
"""
import os, sys, re, io, json, glob, time, runpy, contextlib, subprocess, collections

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
OUT = os.path.join(ROOT, 'build', 'survey')
MODS = os.environ.get('MOD_SOURCES') or os.path.join(os.path.expanduser('~'), 'mod-sources')
SH = 'com.shatteredpixel.shatteredpixeldungeon'
sys.path.insert(0, HERE)

def LP(p):
    p = os.path.abspath(p)
    return p if os.name != 'nt' or p.startswith('\\\\') else '\\\\?\\' + p

def rd(p):
    try: return io.open(LP(p), encoding='utf-8', errors='replace').read()
    except OSError: return ''

# ---------------------------------------------------------------- mods.txt

def mods_txt():
    rows = []
    for i, line in enumerate(io.open(os.path.join(HERE, 'mods.txt'), encoding='utf-8').read().splitlines()):
        if not line.strip() or line.lstrip().startswith('#'):
            rows.append((i, None, line)); continue
        parts = line.split('|')
        while len(parts) < 4: parts.append('')
        rows.append((i, parts, line))
    return rows

def open_keys():
    """The mods build/pipeline/clones.md says are cloned and unported."""
    keys = []
    txt = rd(os.path.join(ROOT, 'build', 'pipeline', 'clones.md'))
    known = {p[0].strip() for _, p, _ in mods_txt() if p}
    for m in re.finditer(r'^\|\s*([a-z0-9]+)\s*\|', txt, re.M):
        k = m.group(1)
        if k in known and k not in keys: keys.append(k)
    return keys

# ---------------------------------------------------------------- the base Shattered version

#Files that change in most Shattered releases and almost never move. The clone notes say version strings
#lie (six mods have none, relic says 0.3.5, greedy says 0.0.1), so the base is found by line agreement.
FINGER = ['Dungeon.java', 'actors/hero/Hero.java', 'items/Generator.java', 'levels/Level.java',
          'actors/mobs/Mob.java', 'items/Item.java', 'scenes/GameScene.java', 'actors/Char.java']
#Oldest first, so "older than our oldest base" can be said plainly.
BASE_ORDER = ['shattered-v0.2.3f', 'shattered-v0.2.4d', 'shattered-v0.3.3b', 'shattered-v0.6.5c',
              'shattered-0.6.2e', 'shattered-0.7.3b', 'shattered-0.7.4d', 'shattered-0.9.0b',
              'shattered-0.9.1d', 'shattered-0.9.2b', 'shattered-0.9.3c', 'shattered-1.0.3',
              'shattered-1.1.1', 'shattered-2.5.4', 'shattered-3.0.2', 'shattered-3.2.0', 'shattered-3.3.1']

def pkg_dir(mod):
    """The folder that holds the game's packages, the one with Assets.java."""
    for cand in (os.path.join(mod, 'core', 'src', 'main', 'java'), os.path.join(mod, 'src', 'main', 'java'),
                 os.path.join(mod, 'core', 'src'), os.path.join(mod, 'java'), mod):
        if not os.path.isdir(cand): continue
        for hit in glob.glob(LP(cand) + '/**/Assets.java', recursive=True):
            h = hit.replace('\\', '/')
            if '/build/' in h or '/android/' in h or '/ios/' in h: continue
            return os.path.dirname(hit)
    try:
        import renames
        rel = renames.mod_package_dir(mod)
        if rel and os.path.isdir(os.path.join(mod, rel)): return os.path.join(mod, rel)
    except Exception: pass
    return None

def dotted_package(pdir):
    """com.lukasanda.smashedpixeldungeon, read off the folder path."""
    p = pdir.replace('\\', '/')
    m = re.search(r'/(com/[^/]+/[^/]+)$', p)
    return m.group(1).replace('/', '.') if m else SH

def norm_lines(text, modpkg=None):
    if modpkg and modpkg != SH: text = text.replace(modpkg, SH)
    out = set()
    for l in text.splitlines():
        l = re.sub(r'\s+', ' ', l).strip()
        if not l or l.startswith(('//', '*', '/*')): continue
        out.add(l)
    return out

_base_cache = {}
def base_pkg(name):
    if name not in _base_cache: _base_cache[name] = pkg_dir(os.path.join(MODS, name))
    return _base_cache[name]

def find_base(mdir, mpkg, version_hint):
    """Line agreement against every base we have. Returns (name, score, confidence, note)."""
    mine = {f: norm_lines(rd(os.path.join(mpkg, f)), dotted_package(mpkg)) for f in FINGER}
    mine = {f: s for f, s in mine.items() if s}
    scores = []
    for b in BASE_ORDER:
        bp = base_pkg(b)
        if not bp: continue
        tot, n = 0.0, 0
        for f, s in mine.items():
            t = norm_lines(rd(os.path.join(bp, f)))
            if not t: continue
            tot += len(s & t) / float(len(s | t)); n += 1
        if n: scores.append((tot / n, b, n))
    if not scores: return None, 0.0, 'none', 'no base clones found'
    scores.sort(reverse=True)
    best, name, n = scores[0]
    second = scores[1][0] if len(scores) > 1 else 0.0
    note = ''
    #Bases resemble each other, so a clear winner is rare. High means the mod's files really are this
    #release, medium means the true base sits between two of our clones and the diff will read big.
    if best >= 0.80: conf = 'high'
    elif best >= 0.50: conf = 'medium'
    else: conf = 'low'
    if len(scores) > 1 and conf != 'high':
        note = 'next closest %s at %.2f' % (scores[1][1], second)
    if name == BASE_ORDER[0] and best < 0.55:
        conf = 'low'; note = 'looks older than our oldest base, treat the diff as rough'
    if version_hint and conf != 'low':
        v = re.sub(r'[^0-9.]', '', version_hint.split('based')[0]).strip('.')
        if v and v not in name:
            note = (note + ', ' if note else '') + 'its version string disagrees with its files'
    return name, best, conf, note.strip()

# ---------------------------------------------------------------- moddiff

def run_moddiff(mpkg, bpkg, outfile, modpkg):
    cmd = [sys.executable, '-I', os.path.join(HERE, 'moddiff.py'), mpkg, bpkg, outfile, modpkg]
    subprocess.run(cmd, cwd=ROOT, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=1800)
    return parse_moddiff(outfile)

def parse_moddiff(path):
    txt = rd(path)
    head, _, body = txt.partition('\n\n\n')
    newj, chg, newa, chga = [], [], [], []
    cur = None
    for line in head.splitlines():
        if line.startswith('NEW JAVA'): cur = newj; continue
        if line.startswith('CHANGED JAVA'): cur = chg; continue
        if line.startswith('NEW ASSETS'): cur = newa; continue
        if line.startswith('CHANGED ASSETS'): cur = chga; continue
        if cur is None or not line.startswith('  '): continue
        parts = line.strip().rsplit(' ', 1)
        if cur in (newj, chg) and len(parts) == 2 and parts[1].isdigit(): cur.append((parts[0], int(parts[1])))
        else: cur.append(line.strip())
    blocks = {}
    for block in body.split('\n\n'):
        m = re.search(r'^--- base/(\S+)', block, re.M)
        if m: blocks[m.group(1)] = block
    #Every file of a mod differs in its copyright year, and a base that is a release or two off makes
    #hundreds of one line "edits" that mean nothing. Only code lines count as an edit. (Shutter looked
    #like it edited 965 Shattered files, 304 of them the copyright line alone.)
    real, noise = [], 0
    for rel, n in chg:
        c = code_lines(blocks.get(rel, ''))
        if c: real.append((rel, c))
        else: noise += 1
    real.sort(key=lambda x: -x[1])
    return dict(new=newj, changed=real, noise=noise, new_assets=newa, changed_assets=chga, blocks=blocks)

def code_lines(block):
    n = 0
    for l in block.splitlines():
        if l[:1] not in '+-' or l.startswith(('+++', '---')): continue
        t = l[1:].strip()
        if not t or t.startswith(('*', '//', '/*')): continue
        n += 1
    return n

def what_changed(block):
    """One line saying what the mod did to a Shattered file."""
    add = [l[1:].strip() for l in block.splitlines() if l.startswith('+') and not l.startswith('+++')]
    rem = [l[1:].strip() for l in block.splitlines() if l.startswith('-') and not l.startswith('---')]
    bits = []
    meth = [m.group(1) for l in add for m in [re.search(r'\b(?:public|protected|private)\s+(?:static\s+|final\s+|synchronized\s+)*[\w<>\[\],. ]+?\b(\w+)\s*\(', l)] if m]
    fld = [m.group(1) for l in add for m in [re.search(r'\b(?:public|protected|private)\s+(?:static\s+)?(?:final\s+)?[\w<>\[\],.]+\s+(\w+)\s*(?:=|;)', l)] if m]
    enum = [m.group(1) for l in add for m in [re.search(r'^([A-Z][A-Z0-9_]{2,})\s*(?:\(|,|;)', l)] if m]
    imp = sum(1 for l in add if l.startswith('import '))
    calls = [m.group(1) for l in add for m in [re.search(r'\b(\w+)\s*\(\s*\)?[^;]*\);', l)] if m]
    if meth: bits.append('method ' + ', '.join(dict.fromkeys(meth))[:60])
    if fld and not meth: bits.append('field ' + ', '.join(dict.fromkeys(fld))[:50])
    if enum: bits.append('enum entries ' + ', '.join(dict.fromkeys(enum))[:50])
    if not bits and imp: bits.append('%d imports' % imp)
    if not bits and calls: bits.append('calls ' + ', '.join(dict.fromkeys(calls))[:40])
    if not bits: bits.append('small edits')
    return ('+%d/-%d, ' % (len(add), len(rem))) + '; '.join(bits)

# ---------------------------------------------------------------- mod-report, loaded not rewritten

def load_report(moddir):
    """Runs scripts/mod-report.py in this process and hands back its globals.

    mod-report.py already classifies new classes, computes dependency closures, finds members the mod
    added to core classes and knows the easy/shim/medium/hard tiers. The survey reuses all of it."""
    argv, buf = sys.argv[:], io.StringIO()
    sys.argv = [os.path.join(HERE, 'mod-report.py'), moddir, '--all', '--top=5000']
    try:
        with contextlib.redirect_stdout(buf):
            return runpy.run_path(os.path.join(HERE, 'mod-report.py'), run_name='__survey__')
    except SystemExit:
        return None
    finally:
        sys.argv = argv

# ---------------------------------------------------------------- the kinds

#The chain is walked through the mod's own classes until it reaches a name Shattered has. That name
#decides the kind. The package decides only when the chain runs out.
SUPER = [
    (('ClassArmor', 'Armor', 'ArmorAbility'), 'armor'),
    (('MeleeWeapon', 'MissileWeapon', 'Weapon', 'SpiritBow', 'Bow', 'KindOfWeapon'), 'weapon'),
    (('Wand',), 'wand'), (('Ring',), 'ring'), (('Artifact',), 'artifact'), (('Trinket',), 'trinket'),
    (('Potion', 'ExoticPotion', 'Scroll', 'ExoticScroll', 'Food', 'Elixir', 'Brew', 'Spell', 'Bomb',
      'Seed', 'Runestone', 'Plant'), 'consumable'),
    (('Buff', 'FlavourBuff', 'ShieldBuff', 'Blob', 'AllyBuff', 'CounterBuff', 'Hunger'), 'buff'),
    (('NPC', 'Shopkeeper'), 'npc'),
    (('Goo', 'Tengu', 'DM300', 'DwarfKing', 'Yog', 'YogFist', 'King', 'Boss'), 'boss'),
    (('Mob', 'Char'), 'mob'),
    (('Hero', 'HeroClass', 'HeroSubClass'), 'hero'), (('Talent',), 'talent'),
    (('Level', 'RegularLevel', 'SewerLevel', 'PrisonLevel', 'CavesLevel', 'CityLevel', 'HallsLevel',
      'LastLevel', 'DeadEndLevel', 'Builder', 'Painter'), 'level'),
    (('Room', 'StandardRoom', 'SpecialRoom', 'SecretRoom', 'EntranceRoom', 'ExitRoom'), 'room'),
    (('Window', 'WndTitledMessage', 'WndTabbed', 'WndInfoItem', 'WndOptions'), 'window'),
    (('PixelScene', 'Scene', 'GameScene'), 'scene'),
    (('EquipableItem', 'KindofMisc', 'Item', 'Key', 'Bag'), 'item'),
]
SUPER_MAP = {}
for names, k in SUPER:
    for n in names: SUPER_MAP.setdefault(n, k)

PKG_KIND = [
    ('actors/mobs/npcs/', 'npc'), ('actors/mobs/', 'mob'), ('actors/buffs/', 'buff'),
    ('actors/blobs/', 'buff'), ('actors/hero/abilities/', 'armor'), ('actors/hero/', 'hero'),
    ('items/weapon/', 'weapon'), ('items/armor/', 'armor'), ('items/wands/', 'wand'),
    ('items/rings/', 'ring'), ('items/artifacts/', 'artifact'), ('items/trinkets/', 'trinket'),
    ('items/potions/', 'consumable'), ('items/scrolls/', 'consumable'), ('items/food/', 'consumable'),
    ('items/spells/', 'consumable'), ('items/bombs/', 'consumable'), ('items/stones/', 'consumable'),
    ('plants/', 'consumable'), ('items/', 'item'), ('levels/rooms/', 'room'), ('levels/', 'level'),
    ('windows/', 'window'), ('scenes/', 'scene'), ('ui/', 'window'),
]
ONLINE = re.compile(r'\bjava\.net\b|\bSocket\b|okhttp|retrofit|firebase|HttpURLConnection|\bWebSocket\b', re.I)

def chain_of(rel, src_of, by_name, depth=0):
    """Every superclass name above this class, mod classes walked through."""
    out, seen, cur = [], set(), rel
    while cur and cur not in seen and len(out) < 12:
        seen.add(cur)
        m = re.search(r'\bclass\s+\w+(?:<[^>]*>)?\s+extends\s+([\w.]+)', src_of(cur))
        if not m: break
        sup = m.group(1).split('.')[-1]
        out.append(sup)
        nxt = by_name.get(sup)
        cur = nxt[0] if nxt else None
    return out

def classify(rel, src, chain):
    """One kind, and why when it lands in other."""
    base = rel.split('/')
    if base[0] in ('net', 'services', 'online') or ONLINE.search(src):
        return 'online', 'networking code'
    for sup in chain:
        if sup in SUPER_MAP:
            k = SUPER_MAP[sup]
            if k == 'mob' and ('Property.BOSS' in src or 'BOSS' in re.findall(r'properties\(\).*', src + ' ')[:1]):
                return 'boss', ''
            if k == 'mob' and 'Property.BOSS' in src: return 'boss', ''
            return k, ''
    low = rel.lower()
    if 'sprite' in low: return 'other', 'a sprite class, it travels with its monster or item'
    for pre, k in PKG_KIND:
        if rel.startswith(pre) or ('/' + pre) in rel:
            if k == 'mob' and 'Property.BOSS' in src: return 'boss', ''
            return k, ''
    if re.search(r'\benum\s+\w+', src) and 'Talent' in rel: return 'talent', ''
    if rel.startswith('Wnd') or '/Wnd' in rel: return 'window', ''
    why = 'extends %s, which is neither ours nor the mod\'s' % (chain[-1] if chain else 'nothing')
    return 'other', why

KIND_ORDER = ['mob', 'boss', 'npc', 'weapon', 'armor', 'wand', 'ring', 'artifact', 'trinket',
              'consumable', 'item', 'buff', 'hero', 'talent', 'level', 'room', 'window', 'scene',
              'online', 'other']

# ---------------------------------------------------------------- one mod

def survey_one(key):
    t0 = time.time()
    mdir = os.path.join(MODS, key)
    if not os.path.isdir(mdir):
        sh = os.path.join(HERE, 'get-mod.sh')
        try: subprocess.run(['bash', sh, key], cwd=ROOT, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=1200)
        except Exception: pass
    if not os.path.isdir(mdir): return dict(key=key, error='not cloned and get-mod.sh could not clone it')
    #a repo with a wrapper folder around the game
    if not os.path.isdir(os.path.join(mdir, 'core')) and not glob.glob(LP(mdir) + '/*/core'):
        pass
    mpkg = pkg_dir(mdir)
    if not mpkg:
        for d in sorted(os.listdir(mdir)):
            if os.path.isdir(os.path.join(mdir, d)):
                mpkg = pkg_dir(os.path.join(mdir, d))
                if mpkg: mdir = os.path.join(mdir, d); break
    if not mpkg: return dict(key=key, error='no Assets.java found, this is not a Pixel Dungeon source tree')

    row = next((p for _, p, _ in mods_txt() if p and p[0].strip() == key), None)
    name = (row[2].strip() if row else key)
    repo = (row[1].strip() if row else '')
    gradle = rd(os.path.join(mdir, 'build.gradle')) + rd(os.path.join(mdir, 'core', 'build.gradle'))
    vm = re.search(r'appVersionName\s*=\s*[\'"]([^\'"]+)', gradle)
    version = vm.group(1) if vm else ''
    commit, when = '', ''
    try:
        r = subprocess.run(['git', '-C', mdir, 'log', '-1', '--format=%h|%ad', '--date=short'],
                           capture_output=True, text=True, timeout=60)
        if r.returncode == 0 and '|' in r.stdout: commit, when = r.stdout.strip().split('|')
    except Exception: pass

    base, score, conf, note = find_base(mdir, mpkg, version)
    bpkg = base_pkg(base) if base else None
    if not bpkg: return dict(key=key, error='no Shattered base to compare against')
    os.makedirs(OUT, exist_ok=True)
    diff = run_moddiff(mpkg, bpkg, os.path.join(OUT, 'diff-%s.txt' % key), dotted_package(mpkg))

    g = load_report(mdir)
    if not g: return dict(key=key, error='mod-report.py could not read the source')
    theirs, ours, by_name = g['theirs'], g['ours'], g['by_name']
    closure, foreign, other_notes = g['closure'], g['foreign'], g['other_notes']
    mod_added = g['mod_added_members']
    src_cache = {}
    def src_of(rel):
        if rel not in src_cache:
            src_cache[rel] = rd(theirs[rel]) if rel in theirs else ''
        return src_cache[rel]

    strings = ''
    for f in glob.glob(LP(mdir) + '/**/assets/messages/**/*.properties', recursive=True):
        strings += rd(f)
    strings = strings.lower()

    rows, kinds = [], collections.Counter()
    for rel, loc in diff['new']:
        if not rel.endswith('.java') or rel not in theirs: continue
        src = src_of(rel)
        if not re.search(r'\b(class|interface|enum)\s+\w+', src): continue
        ch = chain_of(rel, src_of, by_name)
        kind, why = classify(rel, src, ch)
        try: clo = len(closure(rel))
        except Exception: clo = 0
        notes = []
        try: notes = foreign(rel) if kind in ('mob', 'boss', 'npc') else other_notes(rel)
        except Exception: pass
        if why: notes.append(why)
        if kind in ('mob', 'boss'):
            spr = g['sprite_of'](rel)
            sprite = (spr or 'no') if spr else 'no'
        else:
            sprite = 'sheet' if re.search(r'\bimage\s*=', src) else 'no'
        skey = rel[:-5].replace('/', '.').lower() + '.name'
        have_name = skey in strings
        if any('drags in level' in n or n == 'is a boss' for n in notes) or kind in ('level', 'boss'): tier = 'hard'
        elif any(n.startswith('needs ') for n in notes) or any('drags in' in n for n in notes): tier = 'shim'
        elif clo > 6: tier = 'medium'
        elif notes: tier = 'shim'
        else: tier = 'easy'
        if kind == 'online': tier = 'skip'
        rows.append(dict(rel=rel, cls=os.path.basename(rel)[:-5], kind=kind, loc=loc, closure=clo,
                         name=have_name, sprite=sprite, tier=tier, notes=notes,
                         ours=bool(g['our_names'].get(os.path.basename(rel)[:-5]))))
        kinds[kind] += 1

    edits = []
    for rel, n in diff['changed']:
        blk = diff['blocks'].get(rel, '')
        edits.append(dict(file=rel, lines=n, what=what_changed(blk) if blk else ''))
    edits.sort(key=lambda e: -e['lines'])

    #A hero class, a talent or a challenge is often not a new class at all, it is an entry added to one of
    #Shattered's enums. Torment's Archer and Pushpull's Pusher are both like this, and a survey that only
    #counted new classes said the mod had no hero (2026-11-16).
    inside = []
    ENUMS = [('actors/hero/HeroClass.java', 'hero classes'), ('actors/hero/HeroSubClass.java', 'subclasses'),
             ('actors/hero/Talent.java', 'talents'), ('actors/hero/ArmorAbility.java', 'armor abilities'),
             ('Challenges.java', 'challenges'), ('Badges.java', 'badges')]
    for f, what in ENUMS:
        blk = diff['blocks'].get(f, '')
        if not blk: continue
        names = [m.group(1) for l in blk.splitlines() if l.startswith('+')
                 for m in [re.match(r'\+([A-Z][A-Z0-9_]{2,})\s*(?:\(|,|;)', l.strip().replace('+ ', '+'))] if m]
        names = list(dict.fromkeys(names))
        if names: inside.append((f, what, names))

    notp = []
    if kinds.get('online'): notp.append('%d networking classes, nothing to port' % kinds['online'])
    if kinds.get('level'): notp.append('%d level classes, a ported world needs its own pass, not this batch' % kinds['level'])
    for r in rows:
        if any('window' in n or 'minigame' in n.lower() for n in r['notes']):
            notp.append('%s drags in window code' % r['cls'])
    cheats = [r['cls'] for r in rows if re.search(r'cheat|debug|devtool', r['cls'], re.I)]
    if cheats: notp.append('developer cheats: ' + ', '.join(cheats[:6]))
    notp = notp[:12]

    res = dict(key=key, name=name, repo=repo, commit=commit, date=when, version=version, base=base,
               base_score=round(score, 3), base_conf=conf, base_note=note, mod_dir=mdir, pkg=mpkg,
               rows=rows, kinds=dict(kinds), edits=edits, not_portable=notp, noise=diff.get('noise', 0),
               inside=inside,
               new_assets=len(diff['new_assets']), changed_assets=len(diff['changed_assets']),
               secs=round(time.time() - t0))
    write_mod_md(res)
    json.dump(res, io.open(os.path.join(OUT, '%s.json' % key), 'w', encoding='utf-8'))
    return res

# ---------------------------------------------------------------- the per mod file

def batches_of(res):
    """Batches sized to one helper, as the port-mod skill splits work."""
    out = []
    items = [r for r in res['rows'] if r['kind'] in ('weapon', 'armor', 'wand', 'ring', 'artifact',
             'trinket', 'consumable', 'item') and r['tier'] in ('easy', 'medium')]
    mobs = [r for r in res['rows'] if r['kind'] in ('mob', 'npc') and r['tier'] in ('easy', 'medium', 'shim')]
    heroes = [r for r in res['rows'] if r['kind'] == 'hero']
    levels = [r for r in res['rows'] if r['kind'] == 'level']
    for i in range(0, len(items), 12):
        out.append(('items', [r['cls'] for r in items[i:i + 12]]))
    for i in range(0, len(mobs), 15):
        out.append(('mobs', [r['cls'] for r in mobs[i:i + 15]]))
    for h in heroes[:3]:
        out.append(('hero', [h['cls']]))
    for f, what, names in res.get('inside', []):
        if what == 'hero classes':
            for n in names[:4]: out.append(('hero', [n + ' (an entry in %s)' % os.path.basename(f)]))
    if levels: out.append(('worlds', [r['cls'] for r in levels[:8]]))
    return out

def verdict_of(res):
    k = res['kinds']
    it = sum(k.get(x, 0) for x in ('weapon', 'armor', 'wand', 'ring', 'artifact', 'trinket', 'consumable', 'item'))
    mb = k.get('mob', 0) + k.get('npc', 0) + k.get('boss', 0)
    he = k.get('hero', 0)
    total = sum(k.values())
    bits = []
    if it: bits.append('%d items' % it)
    if mb: bits.append('%d monsters' % mb)
    if he: bits.append('%d hero classes' % he)
    if k.get('level'): bits.append('%d levels' % k['level'])
    if k.get('buff'): bits.append('%d buffs' % k['buff'])
    for f, what, names in res.get('inside', []):
        if what in ('hero classes', 'challenges'):
            bits.append('%d %s inside %s' % (len(names), what, os.path.basename(f)))
    if not total: return 'Nothing new against %s, this is a rebuild or a translation of Shattered.' % res['base']
    if total and not (it or mb or he):
        return 'No items, monsters or heroes. %d new classes, mostly %s, so this is a rule mod. Read the edited Shattered files first.' % (
            total, ', '.join('%s %d' % kv for kv in sorted(k.items(), key=lambda x: -x[1])[:3]))
    return 'Adds %s. %d new classes in all against %s, and %d Shattered files edited.' % (
        ', '.join(bits), total, res['base'], len(res['edits']))

def short_verdict(res):
    k = res['kinds']
    it = sum(k.get(x, 0) for x in ('weapon', 'armor', 'wand', 'ring', 'artifact', 'trinket', 'consumable', 'item'))
    mb = k.get('mob', 0) + k.get('npc', 0) + k.get('boss', 0)
    parts = []
    if it: parts.append('%d items' % it)
    if mb: parts.append('%d mobs' % mb)
    if k.get('hero'): parts.append('%d heroes' % k['hero'])
    if k.get('level'): parts.append('%d levels' % k['level'])
    if not parts: parts.append('rule mod, %d classes' % sum(k.values()))
    return ', '.join(parts[:3])

def write_mod_md(res):
    L = []
    o = L.append
    o('# %s (key %s)' % (res['name'], res['key']))
    o('')
    o('Repo %s, commit %s, %s, base Shattered %s (confidence %s, agreement %.2f), compared against %s' % (
        res['repo'] or '?', res['commit'] or '?', res['date'] or '?', res['base'],
        res['base_conf'], res['base_score'], os.path.join(MODS, res['base'])))
    if res['version'] or res['base_note']:
        o('')
        bits = ('The mod calls itself %s.' % res['version']) if res['version'] else ''
        if res['base_note']: bits = (bits + ' ' if bits else '') + res['base_note'][0].upper() + res['base_note'][1:] + '.'
        o(bits)
    o('')
    o('## Verdict')
    o('')
    o(verdict_of(res))
    o('')
    b = batches_of(res)
    if b:
        o('Suggested batches, one helper each:')
        o('')
        for kindname, names in b:
            o('- %s: %s' % (kindname, ', '.join(names)))
        o('')
    o('## New classes by kind')
    o('')
    o('| Kind | Count | Classes |')
    o('| --- | --- | --- |')
    for k in KIND_ORDER:
        rs = [r for r in res['rows'] if r['kind'] == k]
        if not rs: continue
        names = ', '.join(r['cls'] for r in rs[:14]) + (' ...' if len(rs) > 14 else '')
        o('| %s | %d | %s |' % (k, len(rs), names))
    o('')
    for k in KIND_ORDER:
        rs = [r for r in res['rows'] if r['kind'] == k]
        if not rs: continue
        o('### %s (%d)' % (k, len(rs)))
        o('')
        o('| Class | Closure | String | Sprite | Tier | Note |')
        o('| --- | --- | --- | --- | --- | --- |')
        order = {'easy': 0, 'shim': 1, 'medium': 2, 'hard': 3, 'skip': 4}
        for r in sorted(rs, key=lambda r: (order.get(r['tier'], 5), r['closure'], r['cls'])):
            o('| %s | %d | %s | %s | %s | %s |' % (r['cls'], r['closure'], 'yes' if r['name'] else 'no',
              r['sprite'], r['tier'], '; '.join(r['notes'])[:120]))
        o('')
    if res.get('inside'):
        o('## Heroes, talents and rules added inside Shattered files')
        o('')
        o('These are entries in Shattered\'s own enums, not new classes, so they are easy to miss. '
          'Each one still needs its class file, sprite and strings written here.')
        o('')
        for f, what, names in res['inside']:
            o('- %s, %d %s: %s' % (f, len(names), what, ', '.join(names[:16]) + (' ...' if len(names) > 16 else '')))
        o('')
    o('## Shattered files the mod edits')
    o('')
    o('%d files with code changes (%d more differ only in the copyright header or comments), '
      '%d new assets, %d changed assets.' % (len(res['edits']), res.get('noise', 0),
      res['new_assets'], res['changed_assets']))
    o('')
    o('| File | Lines changed | What changed |')
    o('| --- | --- | --- |')
    for e in res['edits'][:60]:
        o('| %s | %d | %s |' % (e['file'], e['lines'], e['what'][:110]))
    if len(res['edits']) > 60: o('')
    if len(res['edits']) > 60: o('%d more, in build/survey/diff-%s.txt.' % (len(res['edits']) - 60, res['key']))
    o('')
    o('## Not portable')
    o('')
    if res['not_portable']:
        for n in res['not_portable']: o('- ' + n)
    else:
        o('- nothing flagged')
    o('')
    o('## Ready commands')
    o('')
    for kindname, names in b:
        if kindname == 'items':
            o('    python -I scripts/port-item.py %s %s' % (res['key'], ' '.join(names)))
        elif kindname == 'mobs':
            o('    python -I scripts/port-mob.py %s %s %s' % (res['key'], res['key'], ' '.join(names)))
    o('')
    o('Whatever the mod did, a port here also touches `actors/mobs/ModRoster.java`, '
      '`sprites/ItemSpriteSheet.java`, `journal/Catalog.java`, `items/Generator.java`, '
      '`levels/WorldShuffle.java` and the `messages/*.properties` files. Those are our registration, '
      'not something the mod changed, so they are not in the table above.')
    o('')
    io.open(os.path.join(OUT, '%s.md' % res['key']), 'w', encoding='utf-8').write('\n'.join(L) + '\n')

# ---------------------------------------------------------------- summary and mods.txt

def cost_of(res):
    #a worlds batch holds up to eight levels but each level is its own job, so levels count on their own
    return (len(batches_of(res)) * 50 + sum(1 for r in res['rows'] if r['tier'] == 'hard')
            + res['kinds'].get('level', 0) * 8)

def write_summary(results):
    rows = [r for r in results if not r.get('error')]
    bad = [r for r in results if r.get('error')]
    rows.sort(key=cost_of)
    L = []
    o = L.append
    o('# Survey of the open mods')
    o('')
    o('Written by `python -I scripts/survey.py`. One row per mod, cheapest first. Read '
      '`build/survey/<key>.md` before porting one, it holds the class tables and the edited Shattered files.')
    o('')
    o('| Mod | Base | Conf | Mobs | Items | Hero | Levels | Other | Edits | Batches | Verdict |')
    o('| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |')
    for r in rows:
        k = r['kinds']
        it = sum(k.get(x, 0) for x in ('weapon', 'armor', 'wand', 'ring', 'artifact', 'trinket', 'consumable', 'item'))
        mb = k.get('mob', 0) + k.get('npc', 0) + k.get('boss', 0)
        other = sum(v for kk, v in k.items() if kk in ('buff', 'talent', 'room', 'window', 'scene', 'online', 'other'))
        o('| %s | %s | %s | %d | %d | %d | %d | %d | %d | %d | %s |' % (
            r['key'], r['base'].replace('shattered-', ''), r['base_conf'], mb, it, k.get('hero', 0),
            k.get('level', 0), other, len(r['edits']), len(batches_of(r)), short_verdict(r)))
    o('')
    if bad:
        o('## Did not survey')
        o('')
        for r in bad: o('- %s: %s' % (r['key'], r['error']))
        o('')
    o('## What the queue looks like')
    o('')
    tot_b = sum(len(batches_of(r)) for r in rows)
    o('- %d mods surveyed, %d batches in all, about %d helper hours at 50 calls and 30 seconds a call.'
      % (len(rows), tot_b, round(tot_b * 50 * 30 / 3600.0)))
    cheap = [r for r in rows if len(batches_of(r)) <= 5 and not r['kinds'].get('level')
             and sum(r['kinds'].values()) > 3]
    if cheap: o('- Cheapest first, nothing in them needs a world built: '
                + ', '.join('%s (%d batches)' % (r['key'], len(batches_of(r))) for r in cheap[:8]) + '.')
    best = sorted(rows, key=lambda r: -sum(r['kinds'].get(x, 0) for x in
                  ('weapon', 'armor', 'wand', 'ring', 'artifact', 'trinket', 'consumable', 'item', 'mob')))[:3]
    o('- Most content for the work: ' + ', '.join('%s (%s)' % (r['key'], short_verdict(r)) for r in best) + '.')
    heavy = sorted(rows, key=lambda r: -len(r['edits']))[:4]
    o('- Most Shattered files edited (the three way merge will be the work): '
      + ', '.join('%s %d' % (r['key'], len(r['edits'])) for r in heavy) + '.')
    lowc = [r for r in rows if r['base_conf'] == 'low']
    if lowc: o('- Base version is a guess for ' + ', '.join(r['key'] for r in lowc) + ', so their diffs read big.')
    empty = [r for r in rows if sum(r['kinds'].values()) < 4]
    if empty: o('- Nothing worth porting: ' + ', '.join(r['key'] for r in empty) + '.')
    io.open(os.path.join(OUT, 'SUMMARY.md'), 'w', encoding='utf-8').write('\n'.join(L) + '\n')

def fill_mods_txt(results):
    path = os.path.join(HERE, 'mods.txt')
    lines = io.open(path, encoding='utf-8').read().splitlines()
    found = {r['key']: r for r in results if not r.get('error')}
    n = 0
    for i, line in enumerate(lines):
        if not line.strip() or line.lstrip().startswith('#'): continue
        parts = line.split('|')
        key = parts[0].strip()
        if key not in found: continue
        while len(parts) < 4: parts.append('')
        if parts[3].strip(): continue
        r = found[key]
        parts[3] = r['base'].replace('shattered-', '') + ('' if r['base_conf'] == 'high' else '?')
        lines[i] = '|'.join(parts); n += 1
    if n: io.open(path, 'w', encoding='utf-8').write('\n'.join(lines) + '\n')
    return n

# ---------------------------------------------------------------- main

def main():
    args = sys.argv[1:]
    if not args: print(__doc__); return 1
    if args[0] == '--one':
        r = survey_one(args[1])
        if r.get('error'): print('%-12s FAILED %s' % (r['key'], r['error']))
        else: print('%-12s base %-18s %3d new classes, %3d edits, %ds' % (
            r['key'], r['base'], len(r['rows']), len(r['edits']), r['secs']))
        return 0 if not r.get('error') else 2
    if '--summarize' in args:
        #rebuilds SUMMARY.md from the per mod json already written, for when a batch was interrupted
        res = []
        for f in sorted(glob.glob(os.path.join(OUT, '*.json'))):
            try: res.append(json.load(io.open(f, encoding='utf-8')))
            except Exception: pass
        write_summary(res)
        print('summary rebuilt from %d mods, %d base versions written into mods.txt'
              % (len(res), fill_mods_txt(res)))
        return 0
    if '--open' in args: keys = open_keys()
    elif '--all' in args:
        ported = re.compile(r'ported|worlds only|game mode', re.I)
        keys = [p[0].strip() for _, p, _ in mods_txt() if p and not ported.search(p[2])]
    else: keys = [a for a in args if not a.startswith('--')]
    os.makedirs(OUT, exist_ok=True)
    results = []
    for key in keys:
        #each mod in its own process, the caches of a 1800 file mod are heavy and a bad mod should
        #not take the batch down
        p = subprocess.run([sys.executable, '-I', os.path.abspath(__file__), '--one', key],
                           cwd=ROOT, capture_output=True, text=True)
        sys.stdout.write(p.stdout or ('%-12s FAILED (worker crashed)\n' % key))
        sys.stdout.flush()
        jf = os.path.join(OUT, '%s.json' % key)
        if p.returncode == 0 and os.path.exists(jf):
            try: results.append(json.load(io.open(jf, encoding='utf-8')))
            except Exception: results.append(dict(key=key, error='bad json'))
        else:
            err = (p.stdout or p.stderr or '').strip().splitlines()
            results.append(dict(key=key, error=(err[-1][:160] if err else 'worker crashed')))
    write_summary(results)
    n = fill_mods_txt(results)
    print('%d surveyed, %d failed, %d base versions written into mods.txt, see build/survey/SUMMARY.md'
          % (sum(1 for r in results if not r.get('error')), sum(1 for r in results if r.get('error')), n))
    return 0

if __name__ == '__main__' or __name__ == '__survey__':
    sys.exit(main())
