#Finds text the code asks for with Messages.get that no English strings file has, which shows up in the game
#as "!!!NO TEXT FOUND!!!". Looks at every class that can end up running the line, so a base class that leaves a
#text to its children is only listed with the children that lack it. (2027-01-02)
#
#  python -I scripts/missing-text.py            one line per missing key, exit code 1 when there are any
import collections
import glob
import os
import re
import sys

sys.stdout.reconfigure(encoding='utf-8')
os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
JAVA = 'core/src/main/java/'
GAME = 'com.shatteredpixel.shatteredpixeldungeon.'

keys = set()
for p in glob.glob('core/src/main/assets/messages/**/*.properties', recursive=True):
	if re.search(r'_[a-z]{2}(-\w+)?\.properties$', p):
		continue
	for line in open(p, encoding='utf-8', errors='ignore'):
		if '=' in line and not line.startswith('#'):
			keys.add(line.split('=', 1)[0].strip().lower())

LEX = re.compile(r'"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'|//[^\n]*|/\*.*?\*/', re.S)
text = {}
for d, _, fs in os.walk(JAVA):
	for f in fs:
		if f.endswith('.java'):
			p = (d + '/' + f).replace('\\', '/')
			s = open(p, encoding='utf-8', errors='ignore').read()
			text[p] = LEX.sub(lambda m: '\n' * m[0].count('\n') if m[0].startswith('/*') else m[0], s)
def name(p):
	return p[len(JAVA):-5].replace('/', '.').replace(GAME, '').lower()


named = collections.defaultdict(list)
for p in text:
	named[os.path.basename(p)[:-5]].append(p)
imports = {p: dict((m[1].rsplit('.', 1)[-1], m[1]) for m in re.finditer(r'^import\s+(?:static\s+)?([\w.]+);', s, re.M)) for p, s in text.items()}

#every class of every file, also the ones inside others and the unnamed ones, as the file plus $Name$Name
HEAD = re.compile(r'((?:\b(?:public|private|protected|final|abstract|static|strictfp)\s+)*)\b(class|enum|interface)\s+(\w+)\s*(?:<.*?>)?\s*(?:extends\s+([\w.]+))?', re.S)
NEW = re.compile(r'\bnew\s+([\w.]+)\s*(?:<[^()]*>)?\s*\(')
BLANK = re.compile(r'"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'|//[^\n]*')


class Cls:
	def __init__(self, file, id, base, abstract, outer):
		self.file, self.id, self.base, self.abstract, self.outer, self.inner = file, id, base, abstract, outer, {}


classes, spans = {}, {}
for p, s in text.items():
	s = BLANK.sub(lambda m: ' ' * len(m[0]), s)
	root = name(p)
	stack, last, spot, n = [], 0, [], 0
	for m in re.finditer(r'[{};]', s):
		if m[0] == '{':
			head, c = s[last:m.start()], None
			outer = next((x[0] for x in reversed(stack) if x[0]), None)
			h = HEAD.search(head)
			if h:
				c = Cls(p, root if not outer else outer.id + '$' + h[3].lower(), h[4], 'abstract' in h[1] or h[2] == 'interface', outer)
				if outer:
					outer.inner[h[3]] = c
			elif head.rstrip().endswith(')'):
				#the "new Thing(" whose bracket closes right before this brace
				depth, e = 0, len(head.rstrip()) - 1
				back = s[max(0, last - 3000):last] + head.rstrip()
				e = len(back) - 1
				while e >= 0:
					depth += (back[e] == ')') - (back[e] == '(')
					if depth == 0:
						break
					e -= 1
				h = re.search(r'\bnew\s+([\w.]+)\s*(?:<[^()]*>)?\s*$', back[:max(e, 0)])
				if h and outer:
					n += 1
					c = Cls(p, outer.id + '$' + str(n), h[1], False, outer)
			if c:
				classes[c.id] = c
			stack.append((c, m.start()))
		elif m[0] == '}' and stack:
			c, at = stack.pop()
			if c:
				spot.append((at, m.start(), c))
		last = m.end()
	spans[p] = sorted(spot, key=lambda x: x[1] - x[0])


def inner(c, x, seen=()):
	"""a class inside c or inside what c grows from"""
	while c and c.id not in seen:
		if x in c.inner:
			return c.inner[x]
		seen += (c.id,)
		c = up(c)
	return None


def top(full):
	"""com.x.Y.Z as a class"""
	parts = full.split('.')
	for i in range(len(parts), 0, -1):
		p = JAVA + '/'.join(parts[:i]) + '.java'
		if p in text:
			c = classes.get(name(p))
			for x in parts[i:]:
				c = c and c.inner.get(x)
			return c
	return None


def find(p, cls, at=None):
	"""the class called cls as seen from class at in file p"""
	parts = cls.split('.')
	if parts[0] == 'com':
		return top(cls)
	c, o = None, at
	while o and not c:
		c = o if o.id.rsplit('$', 1)[-1].rsplit('.', 1)[-1] == parts[0].lower() else inner(o, parts[0])
		o = o.outer
	if not c and parts[0] in imports[p]:
		c = top(imports[p][parts[0]])
	if not c:
		near = os.path.dirname(p) + '/' + parts[0] + '.java'
		c = classes.get(name(near)) if near in text else None
	if not c and len(named.get(parts[0], [])) == 1 and parts[0] not in imports[p]:
		c = classes.get(name(named[parts[0]][0]))
	for x in parts[1:]:
		c = c and inner(c, x)
	return c


ups = {}
def up(c):
	if c.id not in ups:
		ups[c.id] = None
		ups[c.id] = find(c.file, c.base, c.outer) if c.base else None
		if ups[c.id] is c:
			ups[c.id] = None
	return ups[c.id]


children = collections.defaultdict(list)
for c in list(classes.values()):
	if up(c):
		children[up(c).id].append(c)


def below(c):
	out, todo = {}, [c]
	while todo:
		x = todo.pop()
		if x.id not in out:
			out[x.id] = x
			todo += children[x.id]
	return out.values()


def has(c, key):
	"""whether c or a class it grows from has this text, the way Messages.get looks for it"""
	seen = set()
	while c and c.id not in seen:
		if c.id + '.' + key in keys:
			return True
		seen.add(c.id)
		c = up(c)
	return False


#the empty slots of the alchemy window, which are never described
EMPTY = {'items.wands.wand$placeholder', 'items.artifacts.necronomicon$alchemywandplaceholder'}

#asked for by a shared class, only under a condition the children without it never meet
NEVER = {'name_summoner': 'only Ryuse\'s ghosts, which have it', 'effect_desc': 'skipped by the helmets that answer no to hasEffect'}

missing = {}
for p, s in text.items():
	if 'Messages.get' not in s:
		continue
	for m in re.finditer(r'Messages\.get\(\s*(this|[\w.]+\.class)\s*,\s*"([^"]+)"\s*[,)]', s):
		line = s[s.rfind('\n', 0, m.start()) + 1:s.find('\n', m.start())].strip()
		key = m[2].lower()
		if line.startswith('//') or '//' in line.split('Messages.get')[0] or key in ('name', 'desc', 'short_desc') or key in NEVER:
			continue #defaults that the classes using them replace, checked in the game by BuffTest and TextTest
		at = next((c for a, b, c in spans[p] if a < m.start() < b), None)
		if m[1] == 'this':
			who = [c for c in below(at) if not c.abstract] if at else []
		else:
			c = find(p, m[1][:-6], at)
			who = [c] if c else []
		for c in who:
			if c.id not in EMPTY and not has(c, key):
				missing.setdefault((c.id, key), []).append((name(p), s.count('\n', 0, m.start()) + 1, ' '.join(line.split())))
for (q, key), at in sorted(missing.items()):
	print(q + '.' + key + '\t' + at[0][0] + ':' + str(at[0][1]) + '\t' + at[0][2][:200])
print('SUMMARY missing text: ' + str(len(missing)))
sys.exit(1 if missing else 0)
