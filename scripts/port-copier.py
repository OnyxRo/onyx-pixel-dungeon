"""Dependency closure for porting a mod's classes.

  python porter.py <project root> <mod root> <asset tag> [max rounds]

Compiles the project, and for every class the compiler cannot find, copies that class from
the mod if the mod has exactly one file of that name and the project has none. Also adds
missing Assets constants (sprites, sounds and so on) by copying the mod's file into a
subfolder named after the asset tag. Repeats until a round changes nothing, then prints the
errors that are left for fixing by hand.
"""
import sys, os, re, io, subprocess, shutil, glob

ROOT = os.path.abspath(sys.argv[1]).replace(chr(92), '/').rstrip('/') + '/'
MOD = sys.argv[2].rstrip('/') + '/'
TAG = sys.argv[3]
ROUNDS = int(sys.argv[4]) if len(sys.argv) > 4 else 12
PK = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/'
B = ROOT + PK
import importlib.util
_spec = importlib.util.spec_from_file_location('renames', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'renames.py'))
renames = importlib.util.module_from_spec(_spec); _spec.loader.exec_module(renames)
_spec2 = importlib.util.spec_from_file_location('copyrules', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'copyrules.py'))
copyrules = importlib.util.module_from_spec(_spec2); _spec2.loader.exec_module(copyrules)
MB = MOD + renames.mod_package_dir(MOD)
MASSETS = MOD + ('core/src/main/assets/' if os.path.isdir(MOD + 'core') else 'src/main/assets/')
# mods from before Shattered 0.8 (Satori PD) keep their assets flat in android/src/main/assets (2026-11-14)
if not os.path.isdir(MASSETS) and os.path.isdir(MOD + 'android/src/main/assets/'): MASSETS = MOD + 'android/src/main/assets/'
ASSETS = ROOT + 'core/src/main/assets/'

def LP(p):
    p = os.path.abspath(p)
    return p if p.startswith(chr(92)*2) else chr(92)*2 + '?' + chr(92) + p

def rd(p): return io.open(LP(p), encoding='utf-8', errors='replace', newline='').read()
def wr(p, s): io.open(LP(p), 'w', encoding='utf-8', newline='').write(s)

# index of the mod's classes by simple name
mod_index = {}
for f in glob.glob(MB + '**/*.java', recursive=True):
    mod_index.setdefault(os.path.basename(f)[:-5], []).append(f)

def compile_errors():
    if os.environ.get('FASTJAVAC'):
        # plain javac over the whole tree, no error cap, much faster than gradle (scripts/fastjavac.sh)
        r = subprocess.run(['bash', 'scripts/fastjavac.sh'], cwd=ROOT, capture_output=True, text=True, errors='replace')
        return (r.stdout or '') + (r.stderr or '')
    r = subprocess.run([ROOT + 'gradlew.bat', 'core:compileJava', '--console=plain', '-q'], cwd=ROOT,
                       capture_output=True, text=True, errors='replace')
    out = (r.stdout or '') + (r.stderr or '')
    if r.returncode != 0 and ': error: ' not in out:
        # gradle itself failed, so zero errors would be a lie
        print('gradle failed to compile and gave no javac errors, output follows')
        print(out[:1500])
        sys.exit(2)
    return out

mod_assets_src = rd(MB + 'Assets.java') if os.path.exists(MB + 'Assets.java') else ''

def add_asset(const, section):
    """section is the nested class in Assets, like Sprites or Sounds."""
    body = ''
    ms = re.search(r'public static class ' + section + r'\s*\{', mod_assets_src)
    if ms:
        nxt = mod_assets_src.find('public static class', ms.end())
        body = mod_assets_src[ms.end(): nxt if nxt != -1 else len(mod_assets_src)]
    m = re.search(r'public static final (?:String|Object)\s+' + re.escape(const) + r'\s*=\s*"([^"]+)"', body)
    if not m:
        # Shattered before 0.8 kept every name flat in Assets, sounds as SND_NAME
        flat = ('SND_' + const) if section == 'Sounds' else const
        m = re.search(r'public static final String\s+' + re.escape(flat) + r'\s*=\s*"([^"]+)"', mod_assets_src)
    if not m: return False
    path = m.group(1)
    if not os.path.exists(LP(MASSETS + path)): return False
    d, f = os.path.split(path)
    if not d: d = 'sounds' if section == 'Sounds' else 'sprites'
    newpath = d + '/' + TAG + '/' + f if '/' + TAG not in d else path
    os.makedirs(os.path.dirname(ASSETS + newpath), exist_ok=True)
    shutil.copy(LP(MASSETS + path), ASSETS + newpath)
    # art kept at 4x (Pixel Spacebase) comes down to our 16 px grid, nearest neighbour
    _sc = LP(MASSETS + 'asset_pixel_scale.txt')
    if path.endswith('.png') and os.path.exists(_sc):
        _n = int(io.open(_sc).read().strip() or 1)
        if _n > 1:
            from PIL import Image
            _im = Image.open(ASSETS + newpath).convert('RGBA')
            _im.resize((max(1, _im.width // _n), max(1, _im.height // _n)), Image.NEAREST).save(ASSETS + newpath)
    p = B + 'Assets.java'
    s = rd(p); nl = '\r\n' if '\r\n' in s else '\n'
    m2 = re.search(r'public static class ' + section + r'\s*\{', s)
    if not m2 or re.search(r'\b' + re.escape(const) + r'\s*=', s[m2.end():m2.end() + 200000].split('public static class')[0]):
        return False
    line = nl + '\t\tpublic static final String %s = "%s"; //ported, %s' % (const, newpath, TAG)
    s = s[:m2.end()] + line + s[m2.end():]
    wr(p, s)
    return True

copied_total = []
skipped = []
clashes = []
# PORT_SKIP is a comma list of class names, set by port-item.py. Perks and the treasure bags are always skipped.
SKIP = set(filter(None, os.environ.get('PORT_SKIP', '').split(','))) | {'Perks', 'TreasureBag', 'GambleBag'}
# scripts/port-skip.txt lists classes that were dropped on purpose and must not be copied back in
_skipfile = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'port-skip.txt')
# A line may be scoped to one mod, "reforged:Gun", and then only binds while that mod is being
# ported. Without that, one mod's skipped class name blocks every other mod's class of that name
# (2026-11-16, Reforged's Gun blocked all of Moonshine's guns).
_modkey = os.path.basename(MOD.rstrip('/')).lower()
if os.path.exists(_skipfile):
    for _l in open(_skipfile, encoding='utf-8'):
        _l = _l.strip()
        if not _l or _l.startswith('#'): continue
        if ':' in _l:
            _k, _n = _l.split(':', 1)
            if _k.strip().lower() == _modkey: SKIP.add(_n.strip())
        else:
            SKIP.add(_l)
SKIP_DIRS = [s for s in SKIP if s.endswith('/')]
for rnd in range(ROUNDS):
    out = compile_errors()
    blocks = re.split(r'(?=^\S.*?: error: )', out, flags=re.M)
    changed = False
    want = set()
    for b in blocks:
        if ': error: ' not in b: continue
        m = re.search(r'symbol:\s+class (\w+)', b)
        if m: want.add(m.group(1))
        m = re.search(r'error: package ([\w.]+) does not exist', b)
        if m:
            # the offending import line names the class
            m2 = re.search(r'import (?:static )?[\w.]*?\.([A-Z]\w+)[\w.]*;', b)
            if m2: want.add(m2.group(1))
            # or a fully qualified name in the code, new a.b.c.Cls() (2026-11-14, Ringed's BroadcastStorm was missed)
            m3 = None if m2 else re.search(re.escape(m.group(1)) + r'\.([A-Z]\w+)', b)
            if m3: want.add(m3.group(1))
        m = re.search(r'symbol:\s+variable (\w+)\s*\n\s*location:\s+class (\w+)', b)
        if m and m.group(2) in ('Sprites', 'Sounds', 'Music', 'Environment', 'Interfaces', 'Effects', 'Splashes', 'Messages', 'Fonts'):
            if add_asset(m.group(1), m.group(2)):
                changed = True
                copied_total.append('asset ' + m.group(1))
    for name in sorted(want):
        cands = mod_index.get(name, [])
        if len(cands) != 1: continue
        # classes that drag in the mod's own systems are never copied by hand free, they are reported instead
        if name in SKIP:
            if name not in skipped: skipped.append(name)
            continue
        rel = os.path.relpath(cands[0], MB).replace(os.sep, '/')
        # a port-skip.txt line ending in / skips a whole mod folder (Sandbox PD's editor/)
        if any(rel.startswith(d) for d in SKIP_DIRS):
            if name not in skipped: skipped.append(name)
            continue
        if os.path.exists(B + rel): continue
        # the mod's own Game subclass drags in Preferences and the whole app, and no port wants it
        # (172 of 1734 errors across nine mods, 2026-11-16)
        if copyrules.is_app_class(name, rd(cands[0])):
            if name not in skipped: skipped.append(name + " (the mod's own app class)")
            continue
        # Java keys a class by package plus name, so our levels/Terrain and the mod's
        # levels/terrain/Terrain live together. Only the same path is a true clash, and skipping
        # on the simple name alone left every reference dangling (souls Terrain 46 errors,
        # teller MagicBook 32, 2026-11-16).
        if glob.glob(B + '**/' + name + '.java', recursive=True):
            if name not in clashes: clashes.append(name + ' (mod ' + rel + ', we have one too)')
        os.makedirs(os.path.dirname(B + rel), exist_ok=True)
        shutil.copy(LP(cands[0]), B + rel)
        # the package follows where the file now lives, not where the mod kept it (smashed, 2026-11-16)
        _txt, _ = copyrules.repackage(rd(B + rel), rel)
        wr(B + rel, renames.apply(_txt, own=name)[0])
        copied_total.append(rel)
        changed = True
    n = out.count(': error: ')
    print('round %d: %d error lines, copied so far %d' % (rnd, n, len(copied_total)))
    if not changed: break

io.open(ROOT + '../porter_last.txt', 'w', encoding='utf-8').write(out) if False else None
print('COPIED:')
for c in copied_total: print('  ' + c)
if skipped: print('SKIPPED (mod only systems): ' + ', '.join(skipped))
if clashes: print("SAME SIMPLE NAME AS ONE OF OURS, copied at the mod's own package: " + ', '.join(sorted(set(clashes))))
print('REMAINING:')
seen = set()
for b in re.split(r'(?=^\S.*?: error: )', out, flags=re.M):
    if ': error: ' not in b: continue
    first = b.split('\n')[0]
    first = re.sub(r'^.*shatteredpixeldungeon.', '', first)
    sym = re.search(r'symbol:\s+(.*)', b)
    loc = re.search(r'location:\s+(.*)', b)
    line = first + ' || ' + (sym.group(1).strip() if sym else '') + ' || ' + (loc.group(1).strip() if loc else '')
    if line not in seen:
        seen.add(line); print('  ' + line[:230])

# the full compiler output stays in a file, and a short summary is printed for the port tools to show
io.open(ROOT + 'build/compile-errors.log', 'w', encoding='utf-8').write(out)
groups = {}
for m in re.finditer(r'^(\S.*?\.java):(\d+): error: (.*)$', out, flags=re.M):
    f = os.path.basename(m.group(1))
    msg = m.group(3).strip()
    if msg == 'cannot find symbol':
        tail = out[m.end():m.end() + 300]
        sym = re.search(r'symbol:\s+(.*)', tail)
        msg += ' ' + (sym.group(1).strip() if sym else '')
    msg = re.sub(r'\(.*', '', msg)[:70]
    groups.setdefault(msg, {}).setdefault(f, 0)
    groups[msg][f] += 1
print('ERRORS BY TYPE:')
ranked = sorted(groups.items(), key=lambda kv: -sum(kv[1].values()))
for msg, files in ranked[:12]:
    names = ', '.join(sorted(files)[:3]) + (' and %d more' % (len(files) - 3) if len(files) > 3 else '')
    print('  %dx %s (%s)' % (sum(files.values()), msg, names))
if len(ranked) > 12: print('  and %d more kinds, see build/compile-errors.log' % (len(ranked) - 12))
