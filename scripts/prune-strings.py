"""Drops the strings port-strings.py added that belong to other parts of the mod (added 2026-11-14, Scorched PD).

  python -I scripts/prune-strings.py word1 word2 ... [--file=core/src/main/assets/messages/actors/actors.properties] [--dry]

port-strings.py on Talent or HeroSubClass pulls every key the mod added under those prefixes, including
other heroes' talents and subclasses. This looks only at lines not yet committed (git diff) and keeps a line
when its key contains one of the words (case does not matter). Talent keys (actors.hero.talent.<name>.x) are
kept only when <name> itself is one of the words or contains one, so pass the talent names in lower case.
"""
import subprocess, re, os, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
args = [a for a in sys.argv[1:] if not a.startswith('--')]
opts = {a.split('=')[0]: (a.split('=', 1)[1] if '=' in a else True) for a in sys.argv[1:] if a.startswith('--')}
if not args:
    print(__doc__); sys.exit(1)
words = [w.lower() for w in args]
P = os.path.join(ROOT, opts.get('--file', 'core/src/main/assets/messages/actors/actors.properties'))
diff = subprocess.run(['git', 'diff', '-U0', '--', P], cwd=ROOT, capture_output=True, text=True, encoding='utf-8').stdout
added = set(l[1:].split('=')[0].strip() for l in diff.split('\n') if l.startswith('+') and not l.startswith('+++') and '=' in l)

def keep(k):
    m = re.match(r'actors\.hero\.talent\.([a-z_0-9]+)\.', k)
    if m:
        return any(w in m.group(1) for w in words)
    return any(w in k.lower() for w in words)

# never drop a key the last commit already had. A committed value with raw line breaks made git diff
# show the next key as added, and it was dropped (2026-11-14, Scorched Elementalist lost food_alchemy.title)
rel = os.path.relpath(P, ROOT).replace(os.sep, '/')
head = subprocess.run(['git', 'show', 'HEAD:' + rel], cwd=ROOT, capture_output=True, text=True, encoding='utf-8').stdout
committed = set(l.split('=')[0].strip('\r').strip() for l in head.split('\n') if '=' in l)
drop = {k for k in added if not keep(k) and k not in committed}
if opts.get('--dry'):
    for k in sorted(drop): print('drop', k)
else:
    raw = open(P, encoding='utf-8', newline='').read()
    out = [line for line in raw.split('\n') if line.split('=')[0].strip('\r').strip() not in drop]
    open(P, 'w', encoding='utf-8', newline='').write('\n'.join(out))
print('dropped', len(drop), 'kept', len(added) - len(drop))
