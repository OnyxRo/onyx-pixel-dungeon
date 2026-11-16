"""Text for mods that only wrote their new strings in another language (2026-11-16).

  python -I scripts/mod-lang-strings.py extract <mod key> <lang> <out.txt> <key prefix> [prefix ...]
  python -I scripts/mod-lang-strings.py apply <translated.txt> [<label>]

Several Chinese and Korean mods leave their base `items.properties` holding only Shattered's own
text and put everything they wrote in `items_zh.properties` (or `_ko`, `_ru`). `port-strings.py`
finds nothing for them and writes "the mod gave it no description" placeholders, which is how a
port lands with no text at all.

`extract` pulls every line of the mod's `<lang>` bundles whose key starts with one of the prefixes
and that our bundles either lack or still hold a placeholder for, and writes them as key=value for
translating. `apply` reads the same key=value format back, replacing a key where we already have it
and appending it to the right bundle otherwise. Both keep line endings and write UTF-8.

Prefixes are our keys, for example `actors.mobs.treants` or `items.food.`. One class is enough,
the whole subtree under it comes along.
"""
import io, os, re, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
OURS = os.path.join(ROOT, 'core', 'src', 'main', 'assets', 'messages')
BUNDLES = ['actors', 'items', 'misc', 'windows', 'levels', 'scenes', 'ui', 'journal', 'plants']
PLACEHOLDER = re.compile(r'The mod gave it no (description|text)|!!!NO TEXT!!!|^TODO')


def bundle_path(name, lang=None):
    f = name + ('_' + lang if lang else '') + '.properties'
    return os.path.join(OURS, name, f)


def read_props(path):
    """key -> value, joining the mod's wrapped lines. Keeps the order it read them in."""
    out = {}
    if not os.path.exists(path):
        return out
    text = io.open(path, encoding='utf-8', errors='replace').read()
    key = None
    for line in text.replace('\r\n', '\n').split('\n'):
        if not line.strip() or line.lstrip().startswith('#'):
            key = None
            continue
        if '=' in line and not line.startswith((' ', '\t')):
            key, _, val = line.partition('=')
            key = key.strip()
            out[key] = val
        elif key:
            out[key] += line
    return out


def our_bundle_for(key):
    head = key.split('.', 1)[0]
    return head if head in BUNDLES else None


def extract(modkey, lang, out, prefixes):
    mod = os.path.join(os.path.expanduser('~'), 'mod-sources', modkey,
                       'core', 'src', 'main', 'assets', 'messages')
    rows = []
    for name in BUNDLES:
        src = os.path.join(mod, name, name + '_' + lang + '.properties')
        if not os.path.exists(src):
            continue
        theirs = read_props(src)
        ours = read_props(bundle_path(name))
        for k, v in theirs.items():
            if not any(k.startswith(p) for p in prefixes):
                continue
            if k in ours and not PLACEHOLDER.search(ours[k]):
                continue
            rows.append((k, v))
    io.open(out, 'w', encoding='utf-8', newline='\n').write(
        ''.join('%s=%s\n' % r for r in rows))
    print('wrote %s, %d lines from %s (%s)' % (out, len(rows), modkey, lang))


def apply(path, label):
    rows = []
    for line in io.open(path, encoding='utf-8').read().replace('\r\n', '\n').split('\n'):
        if not line.strip() or line.lstrip().startswith('#') or '=' not in line:
            continue
        k, _, v = line.partition('=')
        rows.append((k.strip(), v))
    done = added = 0
    for name in BUNDLES:
        mine = [r for r in rows if our_bundle_for(r[0]) == name]
        if not mine:
            continue
        p = bundle_path(name)
        if not os.path.exists(p):
            continue
        raw = io.open(p, encoding='utf-8', errors='replace').read()
        nl = '\r\n' if '\r\n' in raw else '\n'
        lines = raw.replace('\r\n', '\n').split('\n')
        have = {}
        for i, line in enumerate(lines):
            if '=' in line and not line.lstrip().startswith('#'):
                have.setdefault(line.partition('=')[0].strip(), i)
        new = []
        for k, v in mine:
            if k in have:
                lines[have[k]] = k + '=' + v
                done += 1
            else:
                new.append(k + '=' + v)
                added += 1
        if new:
            if lines and lines[-1] == '':
                lines.pop()
            lines += ['', '###' + label] + new + ['']
        io.open(p, 'w', encoding='utf-8', newline=nl).write(nl.join(lines))
    print('replaced %d, appended %d' % (done, added))


if __name__ == '__main__':
    if len(sys.argv) > 1 and sys.argv[1] == 'extract' and len(sys.argv) >= 6:
        extract(sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5:])
    elif len(sys.argv) > 1 and sys.argv[1] == 'apply' and len(sys.argv) >= 3:
        apply(sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else 'ported text')
    else:
        print(__doc__)
