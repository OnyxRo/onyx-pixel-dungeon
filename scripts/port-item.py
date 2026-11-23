"""Ports weapons, armor, rings, wands, artifacts, potions, scrolls, enchantments and other items from a mod.

  python -I scripts/port-item.py <mod key or folder> Item1 Item2 ... [--no-check] [--skip=Perks,Other]

  mod key or folder  a key from scripts/mods.txt (cloned with scripts/get-mod.sh) or a path to the mod's source

What it does, in order
  1. copies each class from the mod, keeping its folder under items/
  2. fixes known drift from other bases (see ITEM_RULES), including mods that use long for damage
     (Experienced), Dungeon.cycle, Dungeon.Float and friends
  3. copies the item pictures the classes use (port-itemsprites.py) into the rows kept for other mods
  4. runs port-copier.py, which compiles and copies the buffs, effects and helper classes still missing.
     Perks, TreasureBag and GambleBag are never copied (they drag in the mod's own systems),
     add more with --skip. Skipped names are printed.
  5. copies the English text (port-strings.py), and writes a plain placeholder for items with no text
  6. adds each item to the journal Catalog in the right category, so it shows in the sandbox item list
  7. runs scripts/check.sh --quick, headless

It does not add items to the loot tables. Do that by hand if Onyx asks, in Generator.java.
Output is long, so it goes to build/port-item.log and only a summary is printed.
"""
import sys, os, re, io, glob, shutil, subprocess

pos = [a for a in sys.argv[1:] if not a.startswith('--')]
opts = {a.split('=')[0]: (a.split('=')[1] if '=' in a else True) for a in sys.argv[1:] if a.startswith('--')}
if len(pos) < 2:
    print(__doc__); sys.exit(1)
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
mod_arg, names = pos[0], pos[1:]
MODS = os.environ.get('MOD_SOURCES', os.path.expanduser('~/mod-sources'))
MOD = mod_arg if os.path.isdir(mod_arg) else os.path.join(MODS, mod_arg)
#a repo with a wrapper folder around the game (Dragonic keeps it in shattered-pixel-dungeon-master) is entered automatically
if os.path.isdir(MOD) and not os.path.isdir(os.path.join(MOD, "core")):
    for _d in sorted(os.listdir(MOD)):
        if os.path.isdir(os.path.join(MOD, _d, "core")):
            MOD = os.path.join(MOD, _d)
            break
if not os.path.isdir(MOD):
    print('no mod folder at', MOD, ' try scripts/get-mod.sh', mod_arg); sys.exit(1)
MODNAME = os.path.basename(os.path.normpath(MOD))
#the name written into placeholder text, catalog comments and string headers. A wrapper folder gave
#'shattered-pixel-dungeon-master-2' for Survival PD (2026-11-14), so a key from mods.txt uses its title instead
MODLABEL = MODNAME
try:
    for _l in open(os.path.join(ROOT, 'scripts', 'mods.txt'), encoding='utf-8'):
        _f = _l.strip().split('|')
        if len(_f) >= 3 and _f[0] == mod_arg and _f[2]:
            MODLABEL = _f[2].split(',')[0].strip()
except OSError:
    pass
PK = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/'
os.makedirs(ROOT + '/build', exist_ok=True)
LOG = ROOT + '/build/port-item.log'
open(LOG, 'w').close()
# --keep-bags copies TreasureBag and GambleBag too, for mods whose bags only touch the perk system through lines renames.py removes
SKIP = ','.join((['Perks'] if '--keep-bags' in opts else ['Perks', 'TreasureBag', 'GambleBag']) + (opts['--skip'].split(',') if '--skip' in opts else []))

def LP(p):
    p = os.path.abspath(p)
    bs = chr(92)
    return bs * 2 + '?' + bs + p if os.name == 'nt' and not p.startswith(bs * 2) else p
def rd(p): return io.open(LP(p), encoding='utf-8', errors='replace', newline='').read()
def wr(p, s): io.open(LP(p), 'w', encoding='utf-8', newline='').write(s)
def run(cmd, env=None):
    with open(LOG, 'a') as f:
        f.write('\n$ ' + ' '.join(cmd) + '\n'); f.flush()
        e = dict(os.environ); e.setdefault('FASTJAVAC', '1'); e.update(env or {})  # javac, not Gradle, 2026-11-15
        return subprocess.run(cmd, cwd=ROOT, stdout=f, stderr=subprocess.STDOUT, env=e).returncode

import importlib.util
_spec = importlib.util.spec_from_file_location('renames', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'renames.py'))
renames = importlib.util.module_from_spec(_spec); _spec.loader.exec_module(renames)

def fix_file(path):
    s = rd(path)
    t, fired = renames.apply(s)
    if t != s:
        wr(path, t); return True
    return False

MPK = renames.mod_package_dir(MOD)
mod_files = {}
for f in glob.glob(LP(MOD) + '/' + MPK + '**/*.java', recursive=True):
    mod_files.setdefault(os.path.basename(f)[:-5], []).append(f)

copied, problems = [], []
for n in names:
    c = mod_files.get(n, [])
    if len(c) != 1:
        problems.append('%s: %s' % (n, 'not found in the mod' if not c else 'name is not unique in the mod')); continue
    rel = os.path.relpath(c[0], LP(MOD) + '/' + MPK).replace(os.sep, '/')
    dest = ROOT + '/' + PK + rel
    if os.path.exists(dest):
        problems.append(n + ': already in the game at ' + rel); continue
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    shutil.copy(c[0], dest)
    wr(dest, renames.apply(rd(dest))[0])
    copied.append(rel)
print('copied', len(copied), 'classes from', MODNAME)

def new_java():
    out = subprocess.run(['git', 'status', '--short', '--untracked-files=all'], cwd=ROOT, capture_output=True, text=True).stdout
    # only files that are new (??), never a game file that was merely edited
    return [l[3:].strip()[len(PK):] for l in out.split('\n') if l.startswith('??') and l.strip().endswith('.java') and l[3:].strip().startswith(PK)]

def fix_prefixed_parent(path):
    # Torment 2026-11-14. The mod's Bow clashed with ours, so port-prefix.py copied it as TormentBow first. The bows
    # copied after it still said "extends Bow" with no import (same package in the mod). Point them at the one
    # <Prefix>Parent in the same folder when Parent itself is not there and not imported.
    src = rd(path)
    m = re.search(r'\bextends\s+([A-Z]\w*)', src)
    if not m: return False
    parent = m.group(1)
    d = os.path.dirname(path)
    if os.path.exists(os.path.join(d, parent + '.java')): return False
    if re.search(r'import\s+[\w.]+\.' + parent + r'\s*;', src): return False
    cands = [f[:-5] for f in os.listdir(d) if f.endswith(parent + '.java') and re.match(r'[A-Z][a-z]+' + parent + r'\.java$', f)]
    if len(cands) != 1: return False
    src = src[:m.start(1)] + cands[0] + src[m.end(1):]
    with open(path, 'w', encoding='utf-8', newline='') as fh: fh.write(src)
    print('  ' + os.path.basename(path) + ' now extends ' + cands[0] + ' (the prefixed copy of ' + parent + ')')
    return True

def fix_all():
    n = 0
    for rel in new_java():
        if fix_file(ROOT + '/' + PK + rel): n += 1
        if fix_prefixed_parent(ROOT + '/' + PK + rel): n += 1
    return n

print('fixed drift in', fix_all(), 'files')

# item pictures
sheet = rd(ROOT + '/' + PK + 'sprites/ItemSpriteSheet.java')
need = set()
for rel in new_java():
    for m in re.finditer(r'ItemSpriteSheet\.([A-Za-z0-9_]+)', rd(ROOT + '/' + PK + rel)):
        if not re.search(r'\b' + m.group(1) + r'\s*=', sheet): need.add(m.group(1))
# A constant another mod already added (Xun's PD's CRABCLAW, 2026-11-19) was silently reused, so the new item showed
# the other mod's picture. Warn when a used name is in our sheet, not in Shattered's own, and also drawn by this mod.
try:
    _base = subprocess.run(['git', 'show', '0e810728:' + PK + 'sprites/ItemSpriteSheet.java'], cwd=ROOT,
                           capture_output=True, text=True).stdout
    _modsheet = rd(os.path.join(MOD, 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSpriteSheet.java'))
    for rel in new_java():
        for m in set(re.findall(r'ItemSpriteSheet\.([A-Za-z0-9_]+)', rd(ROOT + '/' + PK + rel))):
            if m in need or not _base: continue
            pat = r'\b' + m + r'\s*='
            if re.search(pat, sheet) and not re.search(pat, _base) and re.search(pat, _modsheet):
                print('WARNING %s uses %s, which another mod already added. It will show that mod\'s picture. '
                      'Copy this one with scripts/port-itemsprites.py . <mod> %s=<KEY>_%s and point the class at it'
                      % (rel.split('/')[-1], m, m, m))
except Exception as e:
    print('sprite clash check skipped:', e)
# Ring icons live in ItemSpriteSheet.Icons on sprites/item_icons.png, which port-itemsprites does not copy
# (2026-11-23, Fellow's RING_SKILL came through as a picture called "Icons").
need.discard('Icons')
for rel in new_java():
    for m in sorted(set(re.findall(r'ItemSpriteSheet\.Icons\.([A-Za-z0-9_]+)', rd(ROOT + '/' + PK + rel)))):
        if not re.search(r'\b' + m + r'\s*=', sheet):
            print('WARNING %s uses Icons.%s, which we lack. Paste its 8x8 cell from the mod\'s sprites/item_icons.png into a free '
                  'cell of ours and add it to ItemSpriteSheet.Icons (lessons.md, search "ring icon")' % (rel.split('/')[-1], m))
if need:
    print('copying item pictures', ', '.join(sorted(need)))
    run([sys.executable, '-I', 'scripts/port-itemsprites.py', '.', MOD] + sorted(need))

if '--fast' in opts:
    # no dependency closing, the caller compiles with scripts/fastjavac.sh and copies what is missing by hand (wanted when
    # the mod's items lean on its own systems and the copier would drag them all in). ITEM_ROWS=a-b keeps pictures in own rows.
    print('--fast, skipping the copier')
else:
    print('closing dependencies with port-copier (compiles several times, a few minutes) ...')
    run([sys.executable, '-I', 'scripts/port-copier.py', '.', MOD, MODNAME.lower()[:12], '12'], {'PORT_SKIP': SKIP})
    print('fixed drift in', fix_all(), 'more files')
    run([sys.executable, '-I', 'scripts/port-copier.py', '.', MOD, MODNAME.lower()[:12], '6'], {'PORT_SKIP': SKIP})
log = rd(LOG)
tail = log[log.rfind('COPIED:'):] if 'COPIED:' in log else ''
skipped = re.search(r'SKIPPED \(mod only systems\): (.*)', tail)
rem = tail[tail.find('REMAINING:'):] if 'REMAINING:' in tail else ''
def _remaining_errors(block):
    #the copier prints REMAINING:, the error lines, then an ERRORS BY TYPE: summary.
    #counting that header as an error made a clean port report "1 compile error left" (port-mob.py
    #was fixed for this in Greedy batch 2, port-item.py had the same bug, Greedy batch 3)
    out = []
    for l in block.split(chr(10))[1:]:
        if l.strip().startswith('ERRORS BY TYPE'): break
        if l.strip(): out.append(l)
    return out

rem_lines = _remaining_errors(rem)

run([sys.executable, '-I', 'scripts/port-strings.py', '.', MOD, MODLABEL])

# placeholder text for items the mod never described
props = ROOT + '/core/src/main/assets/messages/items/items.properties'
ptext = rd(props)
# text can sit in any message file (plants in plants.properties, blobs in actors.properties), so look in all of them
alltext = ''.join(rd(p) for p in glob.glob(ROOT + '/core/src/main/assets/messages/*/*.properties') if not re.search(r'_[a-z]{2}(_[A-Z]{2})?\.properties$', p))
ph = []
for rel in copied:
    key = rel[:-5].replace('/', '.').lower()
    if key + '.name=' in alltext: continue
    src = ROOT + '/' + PK + rel
    if os.path.exists(LP(src)) and re.search(r'\babstract\s+class\b', rd(src)): continue  # never shown in game
    words = re.sub(r'(?<=[a-z0-9])(?=[A-Z])', ' ', os.path.basename(rel)[:-5]).lower()
    ptext += '\n%s.name=%s\n%s.desc=The %s, from %s. The mod gave it no description.' % (key, words, key, words, MODLABEL)
    ph.append(os.path.basename(rel)[:-5])
if ph:
    wr(props, ptext.rstrip('\n') + '\n'); print('no text in the mod for', ', '.join(ph), ', wrote placeholders')

# journal catalog
CATS = [  # (path prefix under items/, catalog), first match wins
    ('weapon/melee/', 'MELEE_WEAPONS'), ('weapon/missiles/darts/', 'TIPPED_DARTS'), ('weapon/missiles/', 'THROWN_WEAPONS'),
    ('weapon/thrown/', 'THROWN_WEAPONS'), ('weapon/enchantments/', 'ENCHANTMENTS'), ('weapon/curses/', 'ENCHANTMENTS'),
    ('weapon/', 'MISC_EQUIPMENT'), ('armor/glyphs/', 'GLYPHS'), ('armor/curses/', 'GLYPHS'), ('armor/', 'ARMOR'),
    ('wands/', 'WANDS'), ('rings/', 'RINGS'), ('artifacts/', 'ARTIFACTS'), ('trinkets/', 'TRINKETS'),
    ('potions/exotic/', 'EXOTIC_POTIONS'), ('potions/brews/', 'BREWS_ELIXIRS'), ('potions/elixirs/', 'BREWS_ELIXIRS'),
    ('potions/', 'POTIONS'), ('scrolls/exotic/', 'EXOTIC_SCROLLS'), ('scrolls/', 'SCROLLS'), ('stones/', 'STONES'),
    ('plants/', 'SEEDS'), ('food/', 'FOOD'), ('bombs/', 'BOMBS'), ('spells/', 'SPELLS'),
]
cat_path = ROOT + '/' + PK + 'journal/Catalog.java'
cs = rd(cat_path)
nl = '\r\n' if '\r\n' in cs else '\n'
#a mod that keeps its items outside items/ (Greedy's are in custom/ch/), so the catalog comes from
#the base class instead of the folder
BASES = [('InventoryScroll', 'SCROLLS'), ('ExoticScroll', 'EXOTIC_SCROLLS'), ('Scroll', 'SCROLLS'),
    ('ExoticPotion', 'EXOTIC_POTIONS'), ('Potion', 'POTIONS'), ('Wand', 'WANDS'), ('Ring', 'RINGS'),
    ('Artifact', 'ARTIFACTS'), ('Trinket', 'TRINKETS'), ('MeleeWeapon', 'MELEE_WEAPONS'),
    ('MissileWeapon', 'THROWN_WEAPONS'), ('Armor', 'ARMOR'), ('Food', 'FOOD')]
lines, regd = [], []
for rel in copied:
    n = os.path.basename(rel)[:-5]
    #only the items that were asked for, never a base class the copier dragged in beside them
    if not rel.startswith('items/') and n not in names: continue
    src = rd(ROOT + '/' + PK + rel)
    if re.search(r'\b(abstract\s+class|interface)\s+' + n + r'\b', src) or not re.search(r'class\s+' + n + r'\b', src): continue
    if re.search(r'\bclass\s+' + n + r'\s+extends\s+(Buff|FlavourBuff)\b', src) or '/traits/' in rel: continue
    if rel.startswith('items/'):
        sub = rel[len('items/'):]
        cat = next((c for p, c in CATS if sub.startswith(p)), 'MISC_CONSUMABLES')
    else:
        ext = re.search(r'class\s+' + n + r'\s+extends\s+(\w+)', src)
        cat = next((c for b, c in BASES if ext and ext.group(1) == b), 'MISC_CONSUMABLES')
    fq = 'com.shatteredpixel.shatteredpixeldungeon.' + rel[:-5].replace('/', '.')
    if fq + '.class' in cs: continue
    lines.append('\t\t%s.addItems(%s.class);' % (cat, fq)); regd.append(n)
if lines:
    anchor = re.search(r'\r?\n\s*\}\r?\n\r?\n\tpublic static ArrayList<Catalog> equipmentCatalogs', cs)
    block = nl + nl + '\t\t//items ported from ' + MODLABEL + nl + nl.join(lines)
    cs = cs[:anchor.start()] + block + cs[anchor.start():]
    wr(cat_path, cs)
print('added to the journal catalog:', len(regd))

print('compile errors left:', len(rem_lines))
_log = rd(LOG)
_sum = _log[_log.rfind('ERRORS BY TYPE:'):].splitlines()[1:] if 'ERRORS BY TYPE:' in _log else []
for l in [x for x in _sum if x.startswith('  ')][:14]: print('  ', l.strip()[:160])
if rem_lines: print('   full errors in build/compile-errors.log')
if skipped: print('not copied, mod only systems:', skipped.group(1), '(code that uses them has to be edited out by hand)')
clash = re.search(r'NAME CLASH, not copied, copy by hand under a new name: (.*)', tail)
if clash: print('not copied, a class of the same name already exists elsewhere:', clash.group(1))
for p in problems: print('could not port:', p)
if '--no-check' not in opts and not rem_lines:
    rc = run(['bash', 'scripts/check.sh', '--quick'])
    for l in rd(ROOT + '/build/check.log').split('\n'):
        if l.startswith(('FAIL', 'WARN', 'SUMMARY')): print('  ', l[:200])
    print('check', 'passed' if rc == 0 else 'FAILED')
print('log:', os.path.relpath(LOG, ROOT))
