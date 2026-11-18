"""Writes English strings for a mod whose own text is not in English, by reusing
Shattered's line for the thing the mod built its version from.

  python -I scripts/base-strings.py <spec file> [--bundle=actors] [--dry]

Spec file, one rule per line, blank lines and lines starting with # ignored:

  custom.ch.mob.sewer.crabh = actors.mobs.crab | Drains your food and leaves you weakened.
      copies the base's .name and .desc, and appends the ability line to the
      description after a blank line. Use "|n" instead of "|" to join with a
      single newline.
  custom.ch.mob.sewer.snakeh = actors.mobs.snake
      the same with no extra line.
  custom.ch.mob.prison.guardh.scorpion = actors.mobs.guard.scorpion
      copies one key as it stands (used when the base key exists on its own).
  custom.ch.mob.prison.dm100h$skylightning.ondeath := Watch out for the lightning!
      writes the text given.

Keys already in the bundle are left alone, so the spec can be rerun. The bundle
is core/src/main/assets/messages/<bundle>/<bundle>.properties, actors by default.
"""
import io, os, re, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
args = [a for a in sys.argv[1:] if not a.startswith('--')]
opts = {a.split('=')[0]: (a.split('=')[1] if '=' in a else True) for a in sys.argv[1:] if a.startswith('--')}
if not args:
    print(__doc__); sys.exit(1)
bundle = opts.get('--bundle', 'actors')
P = os.path.join(ROOT, 'core', 'src', 'main', 'assets', 'messages', bundle, bundle + '.properties')

raw = io.open(P, 'r', encoding='utf-8').read()
crlf = '\r\n' in raw
lines = raw.replace('\r\n', '\n').split('\n')
vals = {}
for ln in lines:
    if '=' in ln and not ln.lstrip().startswith('#'):
        k, v = ln.split('=', 1)
        vals[k.strip()] = v

# port-item.py and port-mob.py write a placeholder name and description for anything the mod never
# described in English. Those keys are present, so without this every translated line was left alone
# and had to be stripped out by hand first (Greedy's items, 2026-11-18). A key whose value is one of
# those placeholders counts as not there, and the old line is dropped as the new one is written.
PLACEHOLDER = re.compile(r'The mod gave it no description|, from .*\. The mod ')

def taken(key):
    return key in vals and not PLACEHOLDER.search(vals[key])

replaced = set()

out, missing, skipped = [], [], []
for ln in io.open(args[0], 'r', encoding='utf-8').read().replace('\r\n', '\n').split('\n'):
    ln = ln.strip()
    if not ln or ln.startswith('#'):
        continue
    if ':=' in ln:
        key, text = ln.split(':=', 1)
        key = key.strip()
        if taken(key): skipped.append(key); continue
        if key in vals: replaced.add(key)
        out.append('%s=%s' % (key, text.strip()))
        continue
    if '=' not in ln:
        print('cannot read rule: ' + ln); continue
    key, rest = ln.split('=', 1)
    key = key.strip()
    sep = '\\n\\n'
    extra = ''
    if '|n' in rest:
        rest, extra = rest.split('|n', 1); sep = '\\n'
    elif '|' in rest:
        rest, extra = rest.split('|', 1)
    base, extra = rest.strip(), extra.strip()
    if base in vals:
        if taken(key): skipped.append(key); continue
        if key in vals: replaced.add(key)
        out.append('%s=%s' % (key, vals[base]))
        continue
    if base + '.name' not in vals:
        missing.append(base); continue
    for part in ('name', 'desc'):
        k = key + '.' + part
        if taken(k): skipped.append(k); continue
        if k in vals: replaced.add(k)
        v = vals[base + '.' + part]
        if part == 'desc' and extra:
            v = v + sep + extra
        out.append('%s=%s' % (k, v))

if missing:
    print('no such base key: ' + ', '.join(sorted(set(missing))))
if skipped:
    print('already there, left alone: %d keys' % len(skipped))
if '--dry' in opts:
    print('\n'.join(out) if out else 'nothing to add')
    sys.exit(0)
if out:
    if replaced:
        lines = [l for l in lines
                 if not ('=' in l and l.split('=', 1)[0].strip() in replaced)]
        print('replaced %d placeholder lines' % len(replaced))
    while lines and lines[-1] == '':
        lines.pop()
    text = '\n'.join(lines + out + [''])
    if crlf:
        text = text.replace('\n', '\r\n')
    io.open(P, 'w', encoding='utf-8', newline='').write(text)
print('added %d lines to %s' % (len(out), os.path.relpath(P, ROOT)))
