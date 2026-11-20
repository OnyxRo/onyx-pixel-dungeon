"""Finds buffs a mod applies and never asks about, so a port does not carry dead code over silently.

Mods are full of buffs whose effect was written into the description and never wired into anything.
They are created, shown on the buff bar, and nothing ever checks whether they are on, so they do
nothing. Greedy PD had four in one batch (IgnoreArmor, ZeroAttack, PositiveBuffProhibition,
ThornsShield). Porting one as written means shipping a buff with a description that lies.

A class counts as inert when every mention of it outside its own file is an import, a Buff.affect,
Buff.prolong or Buff.append that hands it out, or a Buff.detach that takes it away. Nothing reads
it: no buff(X.class), no instanceof X, no isImmune(X.class).

Usage:
    python -I scripts/mod-unused.py <mod folder or key> [Class ...]

With no class names it checks every class under the folder whose name looks like a buff or whose
file sits in a buffs package. The answer is a hint, not a verdict. A class the mod reaches only by
reflection, or one its own patched Shattered code reads, will show up here too.
"""
import os
import re
import sys

HANDOUT = re.compile(r'Buff\s*\.\s*(?:affect|prolong|append|detach|appendAndRemove|affectAndLoseBuff)\s*\(')


def mod_root(arg):
    if os.path.isdir(arg):
        return arg
    guess = os.path.expanduser(os.path.join('~', 'mod-sources', arg))
    if os.path.isdir(guess):
        return guess
    sys.exit('no such mod folder or key: ' + arg)


def java_files(root):
    for dirpath, _dirs, files in os.walk(root):
        for name in files:
            if name.endswith('.java'):
                yield os.path.join(dirpath, name)


def reads(body, name):
    """Lines that do something with this class other than hand it out or import it."""
    found = []
    pattern = re.compile(r'\b' + re.escape(name) + r'\b')
    for line in body.split('\n'):
        if not pattern.search(line):
            continue
        stripped = line.strip()
        if stripped.startswith('import ') or stripped.startswith('//') or stripped.startswith('*'):
            continue
        if HANDOUT.search(line):
            continue
        found.append(stripped)
    return found


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    root = mod_root(sys.argv[1])
    wanted = set(sys.argv[2:])

    text = {}
    for path in java_files(root):
        try:
            text[path] = open(path, encoding='utf-8', errors='replace').read()
        except OSError:
            continue

    owners = {}
    for path in text:
        name = os.path.basename(path)[:-5]
        if wanted:
            if name not in wanted:
                continue
        else:
            rel = path.replace(os.sep, '/')
            if '/buffs/' not in rel and not name.endswith('Buff'):
                continue
        owners[name] = path

    inert = []
    for name, own in sorted(owners.items()):
        read_lines = []
        for path, body in text.items():
            if path == own:
                continue
            read_lines += reads(body, name)
        if not read_lines:
            inert.append((name, os.path.relpath(own, root).replace(os.sep, '/')))

    if not inert:
        print('every class checked is read somewhere outside its own file')
        return
    print('%d class(es) the mod hands out and never reads:' % len(inert))
    for name, rel in inert:
        print('  %-36s %s' % (name, rel))
    print('\nEach one does nothing in the mod. Decide before porting whether to wire it up so it')
    print('matches its description, or to leave it out. Do not ship it as written.')


if __name__ == '__main__':
    main()
