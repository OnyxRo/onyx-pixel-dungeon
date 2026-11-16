"""shimbench.py, the before and after bench for the old version shim layer (2026-11-16).

Copies the new classes of several mods at once into a throwaway worktree, so one compile measures
every mod, then splits javac's errors back out per mod using the manifest it wrote.

  python -I scripts/shimbench.py copy <worktree> <key> [<key>...] [--renames]
  python -I scripts/shimbench.py report <worktree> <log> [--label NAME]

Class lists come from build/survey/<key>.json (survey.py). A class whose simple name our tree already
has is skipped, same rule as copyall.py. --renames runs the scripts/renames.py table over each file,
leaving it off is the raw "before" number.
"""
import importlib.util, json, os, re, shutil, sys, collections

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
PKGREL = os.path.join('core', 'src', 'main', 'java', 'com', 'shatteredpixel', 'shatteredpixeldungeon')
_spec = importlib.util.spec_from_file_location('renames', os.path.join(ROOT, 'scripts', 'renames.py'))
renames = importlib.util.module_from_spec(_spec); _spec.loader.exec_module(renames)
_spec2 = importlib.util.spec_from_file_location('copyrules', os.path.join(ROOT, 'scripts', 'copyrules.py'))
copyrules = importlib.util.module_from_spec(_spec2); _spec2.loader.exec_module(copyrules)


def have_names(wt):
    names = set()
    for r, ds, fs in os.walk(os.path.join(wt, 'core', 'src', 'main', 'java')):
        for f in fs:
            if f.endswith('.java'): names.add(f[:-5])
    return names


def copy(wt, keys, use_renames, skip_app=False, path_clash=False):
    man = os.path.join(wt, 'build', 'shimbench-manifest.json')
    old = json.load(open(man, encoding='utf-8')) if os.path.exists(man) else {}
    for rel in old:                                   # start from a clean tree every run
        p = os.path.join(wt, rel)
        if os.path.exists(p): os.remove(p)
    have = have_names(wt)
    have_rel = copyrules.tree_paths(os.path.join(wt, PKGREL)) if path_clash else set()
    new, counts, fired = {}, collections.Counter(), collections.Counter()
    for key in keys:
        d = json.load(open(os.path.join(ROOT, 'build', 'survey', key + '.json'), encoding='utf-8'))
        src_root = d['pkg']
        if src_root.startswith('\\\\?\\'): src_root = src_root[4:]
        p = src_root.replace('\\', '/')
        modpkg = p[p.index('/java/') + 6:].replace('/', '.') if '/java/' in p else 'com.shatteredpixel.shatteredpixeldungeon'
        for row in d['rows']:
            cls, rel = row['cls'], row['rel']
            if path_clash:
                if copyrules.clash(have_rel, rel): counts[key + ' skipped'] += 1; continue
            elif cls in have:
                counts[key + ' skipped'] += 1; continue
            src = os.path.join(src_root, *rel.split('/'))
            if not os.path.exists(src): counts[key + ' missing'] += 1; continue
            t = open(src, encoding='utf-8', errors='replace').read()
            if skip_app and copyrules.is_app_class(cls, t):
                counts[key + ' app'] += 1; continue
            if modpkg != 'com.shatteredpixel.shatteredpixeldungeon':   # same package swap copyall.py does
                t = t.replace(modpkg, 'com.shatteredpixel.shatteredpixeldungeon')
            if use_renames:
                t, why = renames.apply(t, own=cls)
                for w in why: fired[w] += 1
            dstrel = os.path.join(PKGREL, *rel.split('/'))
            dst = os.path.join(wt, dstrel)
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            open(dst, 'w', encoding='utf-8', newline='').write(t)
            new[dstrel.replace(os.sep, '/')] = key
            have.add(cls); have_rel.add(rel.replace(os.sep, '/')); counts[key] += 1
    os.makedirs(os.path.dirname(man), exist_ok=True)
    json.dump(new, open(man, 'w', encoding='utf-8'), indent=0)
    print('copied', sum(v for k, v in counts.items() if ' ' not in k), 'files, renames', 'on' if use_renames else 'off')
    for k in sorted(counts): print('  %-20s %d' % (k, counts[k]))
    if fired:
        for k, v in fired.most_common(12): print('  fired %3d x %s' % (v, k))


def report(wt, log, label):
    man = json.load(open(os.path.join(wt, 'build', 'shimbench-manifest.json'), encoding='utf-8'))
    byfile = {}
    for rel, key in man.items(): byfile.setdefault(os.path.basename(rel), key)
    t = open(log, encoding='utf-8', errors='replace').read().split('\n')
    per = collections.Counter(); kinds = collections.Counter(); perkind = collections.defaultdict(collections.Counter)
    for i, l in enumerate(t):
        m = re.match(r'.*[\\/]([A-Za-z0-9_]+\.java):(\d+): error: (.*)', l)
        if not m: continue
        key = byfile.get(m.group(1), 'ours')
        per[key] += 1
        msg = m.group(3)
        if 'cannot find symbol' in msg:
            sym = ''
            for j in range(i + 1, min(i + 6, len(t))):
                s = t[j].strip()
                if s.startswith('symbol:'): sym = re.sub(r'\s+', ' ', s[7:].strip()); break
            kind = 'cannot find symbol: ' + re.sub(r'\(.*', '(..)', sym)[:60]
        else:
            kind = re.sub(r'\b[A-Z]\w+(\.[A-Za-z]\w+)+', lambda mm: mm.group(0).split('.')[-1], msg)[:80]
        kinds[kind] += 1; perkind[kind][key] += 1
    print('==', label, 'total', sum(per.values()))
    for k, v in per.most_common(): print('  %-12s %d' % (k, v))
    print('-- top error kinds')
    for k, v in kinds.most_common(25): print('  %3d  %s   [%s]' % (v, k, ' '.join('%s:%d' % x for x in perkind[k].most_common(4))))
    json.dump({'label': label, 'per': dict(per), 'kinds': kinds.most_common(60)},
              open(os.path.join(ROOT, 'build', 'shimbench', 'res-%s.json' % re.sub(r'\W+', '-', label)), 'w', encoding='utf-8'), indent=1)


if __name__ == '__main__':
    a = [x for x in sys.argv[1:] if not x.startswith('--')]
    flags = [x for x in sys.argv[1:] if x.startswith('--')]
    if a[0] == 'copy':
        copy(a[1], a[2:], '--renames' in flags,
             skip_app='--skipapp' in flags or '--fixes' in flags,
             path_clash='--pathclash' in flags or '--fixes' in flags)
    elif a[0] == 'report':
        lab = next((f.split('=', 1)[1] for f in flags if f.startswith('--label=')), 'run')
        report(a[1], a[2], lab)
