#Searches every .properties file of a mod for keys or text, whatever the file's encoding.
#Old Chinese mods (Satori PD) keep some files in GBK, which grep shows as junk, and
#python -I ignores PYTHONIOENCODING, so this prints UTF-8 itself. (2026-11-15)
#
#  python -I scripts/grep-mod-strings.py <mod key or folder> word [word ...]
#  python -I scripts/grep-mod-strings.py satori mahou destoryer buffs.mana
#
#Matches are case insensitive against the whole line. Files ending in _xx (other languages) are
#skipped unless --all is given.
import os
import re
import sys

sys.stdout.reconfigure(encoding='utf-8')
args = [a for a in sys.argv[1:] if not a.startswith('--')]
every = '--all' in sys.argv
if len(args) < 2:
	print(__doc__ or 'usage: grep-mod-strings.py <mod> word [word ...]')
	sys.exit(1)
mod = args[0]
if not os.path.isdir(mod):
	mod = os.path.join(os.path.expanduser('~'), 'mod-sources', mod)
words = [w.lower() for w in args[1:]]

for root, dirs, files in os.walk(mod):
	if '.git' in root or os.sep + 'build' in root:
		continue
	for f in files:
		if not f.endswith('.properties'):
			continue
		if not every and re.search(r'_[a-z]{2}(_[A-Z]{2})?\.properties$', f):
			continue
		path = os.path.join(root, f)
		for line in open(path, 'rb').read().split(b'\n'):
			try:
				s = line.decode('utf-8')
			except UnicodeDecodeError:
				s = line.decode('gbk', 'replace')
			low = s.lower()
			if any(w in low for w in words):
				print(os.path.relpath(path, mod) + ': ' + s.strip()[:400])
