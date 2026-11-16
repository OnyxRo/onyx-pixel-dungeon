"""Copies the English text for newly ported classes from a mod's message files.

  python strings.py <project root> <mod root> <label for the section comment>

Looks at every java file git sees as new or changed under the game package, works out the
message key prefix for each class (and its inner classes), and appends any keys with that
prefix that the project's own bundle does not have yet.
"""
import sys, os, io, re, glob, subprocess
ROOT = sys.argv[1].rstrip('/') + '/'
MOD = sys.argv[2].rstrip('/') + '/'
LABEL = sys.argv[3]
SUBPKG = os.environ.get('SUBPKG', '')  # SUBPKG=sps, see copy_from
PK = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/'
MSG = 'core/src/main/assets/messages/'

def LP(p):
    p = os.path.abspath(p)
    return p if p.startswith(chr(92) * 2) else chr(92) * 2 + '?' + chr(92) + p
def rd(p):
    # Satori PD keeps its base strings in GBK, not UTF-8. Decode that properly so the Chinese can be translated (2026-11-14)
    b = io.open(LP(p), 'rb').read()
    try: return b.decode('utf-8')
    except UnicodeDecodeError:
        try: return b.decode('gbk')
        except UnicodeDecodeError: return b.decode('utf-8', errors='replace')

out = subprocess.run(['git', 'status', '--short', '--untracked-files=all'], cwd=ROOT, capture_output=True, text=True).stdout
files = [l[3:].strip() for l in out.split('\n') if l.strip().endswith('.java') and PK in l]
# PORT_SINCE=<commit> also counts every java file changed since that commit, for strings redone after a commit
if os.environ.get('PORT_SINCE'):
    d = subprocess.run(['git', 'diff', '--name-only', os.environ['PORT_SINCE']], cwd=ROOT, capture_output=True, text=True).stdout
    files += [l.strip() for l in d.split('\n') if l.strip().endswith('.java') and PK in l]
extra = sys.argv[4:]
for e in extra: files += [p.replace(os.sep, '/')[len(ROOT):] for p in glob.glob(ROOT + PK + e)]
prefixes = {}
for f in sorted(set(files)):
    rel = f[len(PK):-5]
    key = rel.replace('/', '.').lower()
    prefixes.setdefault(key.split('.')[0], set()).add(key)

total = 0

def fold(text):
    # A .properties value may run over several lines, each but the last ending in a backslash.
    # Join them before anything is copied, or the value lands here as a bare backslash and the
    # item shows up with no description (Lustrous PD's chaotic and necromantic, 2026-11-16).
    cont = chr(92)
    out, buf = [], None
    for line in text.replace('\r\n', '\n').split('\n'):
        buf = line if buf is None else buf + line.strip()
        if buf.endswith(cont) and not buf.endswith(cont + cont):
            buf = buf[:-1]
            continue
        out.append(buf)
        buf = None
    if buf is not None: out.append(buf)
    return out


def copy_from(src, dst, keys, bundle):
    global total
    s = rd(dst); nl = '\r\n' if '\r\n' in s else '\n'
    have = set(re.findall(r'^([^#=\s][^=]*)=', s, flags=re.M))
    add = []
    for line in fold(rd(src)):
        m = re.match(r'([^#=\s][^=]*)=', line)
        if not m: continue
        k = m.group(1)
        # classes copied into a mod subpackage because the name was taken (actors/mobs/sps/Assassin) read the mod's key without it
        for p in keys:
            short = p.replace('.' + SUBPKG + '.', '.') if SUBPKG else p
            if short != p and (k.startswith(short + '.') or k.startswith(short + '$')):
                k2 = p + k[len(short):]
                if k2 not in have:
                    add.append(k2 + line[len(k):]); have.add(k2)
        if k in have: continue
        if any(k.startswith(p + '.') or k.startswith(p + '$') for p in keys):
            add.append(line); have.add(k)
    if add:
        s = s.rstrip('\r\n') + nl + nl + '###' + LABEL + nl + nl.join(add) + nl
        io.open(dst, 'w', encoding='utf-8', newline='').write(s)
        total += len(add)
        print(bundle, len(add))

for bundle, keys in prefixes.items():
    dst = ROOT + MSG + bundle + '/' + bundle + '.properties'
    if not os.path.exists(dst): continue
    # Re-ARranged and its forks keep their newer text in new_messages, which wins over messages
    nm = MOD + 'core/src/main/assets/new_messages/' + bundle + '/' + bundle + '.properties'
    if os.path.exists(LP(nm)): copy_from(nm, dst, keys, bundle)
    src = MOD + MSG + bundle + '/' + bundle + '.properties'
    # Magic Ling keeps Chinese in the plain file and English in <bundle>_en.properties
    if os.path.exists(LP(MOD + MSG + bundle + '/' + bundle + '_en.properties')):
        src = MOD + MSG + bundle + '/' + bundle + '_en.properties'
    if not os.path.exists(LP(src)):
        # older mods keep text under resources/<package path>/messages
        hits = glob.glob(LP(MOD + 'core/src/main/resources') + '/**/*messages/' + bundle + '/' + bundle + '.properties', recursive=True)
        # Android era mods (SPS) keep them under resources/ at the top
        hits = hits or glob.glob(LP(MOD + 'resources') + '/**/*messages/' + bundle + '/' + bundle + '.properties', recursive=True)
        # libGDX era mods (Moonshine) keep them beside the code in core/src, with no assets folder
        hits = hits or glob.glob(LP(MOD + 'core/src') + '/**/messages/' + bundle + '/' + bundle + '.properties', recursive=True)
        # and some keep the whole assets tree under android/
        hits = hits or glob.glob(LP(MOD + 'android/assets') + '/**/messages/' + bundle + '/' + bundle + '.properties', recursive=True)
        if hits: src = hits[0]
    if os.path.exists(LP(src)): copy_from(src, dst, keys, bundle)
print('strings added', total)
