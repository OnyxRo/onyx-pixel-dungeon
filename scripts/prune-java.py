#Takes out Java that does nothing. Needs a PMD report (csv) of UnusedLocalVariable, UnusedPrivateField and
#UnusedPrivateMethod, everything else it finds itself. Only code without side effects goes. (2027-01-02)
#
#  python -I scripts/prune-java.py pmd.csv            what it would do
#  python -I scripts/prune-java.py pmd.csv --write    does it
#Compile and run the whole check afterwards.
import collections, csv, os, re, sys
ROOT = 'core/src/main/java'
WRITE = '--write' in sys.argv
count = collections.Counter()
#calls that only look something up
LOOK = r'(?:buffs?|getItem|pointsInTalent|hasTalent|findChar|distance|trueDistance|width|height|length|size|level|buffedLvl|get|getClass|isAlive|isEmpty|properties|contains|heroClass|now|center|top|left|right|bottom|scalingDepth|visualcooldown|cooldown|isChallenged|title|entrance|exit|volumeAt|attackingWeapon|weapon|armor)'
PURE = re.compile(r'(?:new\s+\w+(?:<[^<>]*>)?\s*(?:\[\s*\d*\s*\]|\(\s*\))|\((?:int|float|long|Hero|Char|Mob|[A-Z]\w*)\)|' + LOOK + r'\(|[\w.\[\]"\'+\-*/%<>=!?:&|,(){}\s])+')
NEWOK = re.compile(r'new\s+(?!ArrayList|HashMap|HashSet|LinkedHashMap|PointF?\b|\w+\s*\[)\w+')

def mask(s):
	return re.sub(r'//[^\n]*|/\*.*?\*/|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])\'', lambda m: re.sub(r'[^\n]', ' ', m[0]), s, flags=re.S)
def close(m, i, a, b):
	d = 0
	for k in range(i, len(m)):
		if m[k] == a: d += 1
		elif m[k] == b:
			d -= 1
			if not d: return k
	raise ValueError
def skip(m, i):
	while m[i].isspace(): i += 1
	return i
def stmt(m, i):
	"end of the statement that starts at i"
	i = skip(m, i)
	if m[i] == '{': return close(m, i, '{', '}') + 1
	w = re.match(r'(if|for|while)\s*\(', m[i:])
	if w:
		e = stmt(m, close(m, i + w.end() - 1, '(', ')') + 1)
		if w[1] == 'if':
			k = skip(m, e)
			if re.match(r'else\b', m[k:]): e = stmt(m, k + 4)
		return e
	if re.match(r'(do|try|switch|synchronized)\b', m[i:]): raise ValueError
	p = 0
	while True:
		if m[i] in '({': p += 1
		elif m[i] in ')}': p -= 1
		elif m[i] == ';' and p == 0: return i + 1
		i += 1
def cut(s, a, b, put=''):
	"cuts s[a:b], with its whole line when nothing else is on it"
	if not put:
		x = s.rfind('\n', 0, a) + 1; y = s.find('\n', b)
		if not s[x:a].strip() and y >= 0 and not s[b:y].strip(): a, b = x, y + 1
	return s[:a] + put + s[b:]
def pure(e):
	if re.search(r'\+\+|--|(?<![=!<>])=(?!=)', e): return False
	for c in re.finditer(r'([\w.]+)\s*(?:<[^<>()]*>)?\s*\(', e):
		n = c[1].split('.')[-1]
		if n in ('int', 'float') or re.search(r'new\s+$', e[:c.start()]): continue
		if not re.fullmatch(LOOK, n): return False
	if re.search(r'\)\s*[A-Za-z(]', e) and re.search(r'\([A-Z]\w*\)', e): pass
	return not NEWOK.search(e) and '{' not in e

def constant_ifs(s):
	pos = 0
	while True:
		m = mask(s); k = re.compile(r'\bif\s*\(\s*\(?\s*(true|false)\s*\)?\s*\)').search(m, pos)
		if not k: return s
		try:
			b0 = skip(m, k.end()); b1 = stmt(m, b0); e = skip(m, b1); other = None
			if re.match(r'else\b', m[e:]): o0 = skip(m, e + 4); o1 = stmt(m, o0); other = (o0, o1)
		except (ValueError, IndexError): pos = k.end(); count['constant if left'] += 1; continue
		end = other[1] if other else b1
		keep = s[b0:b1] if k[1] == 'true' else s[other[0]:other[1]] if other else ''
		before = re.search(r'else\s*$', m[:k.start()])
		if re.search(r'\bif\s*\($', m[:k.start()]): pos = k.end(); continue
		if not keep and (before or not re.search(r'[;{}]\s*$', m[:k.start()])):
			if not before: pos = k.end(); count['constant if left'] += 1; continue
			s = cut(s, before.start(), end); count['dead branch'] += 1; continue
		if keep.startswith('{') and not before and re.search(r'[;{}]\s*$', m[:k.start()]) and not re.search(r'^\t* *(?:final )?[\w.<>\[\]]+ \w+\s*(?:=|;)', mask(keep)[1:-1], re.M):
			inner = keep[1:-1]; ls = [l for l in inner.split('\n')]
			base = re.search(r'[^\n]*$', s[:k.start()])[0]; ind = [re.match(r'\s*', l)[0] for l in ls if l.strip()]
			cutby = len(min(ind, key=len)) - len(base) if ind and not base.strip() else 0
			keep = '\n'.join(l[cutby:] if cutby > 0 and not l[:cutby].strip() else l for l in ls).strip()
		s = cut(s, k.start(), end, keep); count['dead branch'] += 1

def boolean_returns(s):
	a = re.compile(r'\bif\s*\(')
	pos = 0
	while True:
		m = mask(s); k = a.search(m, pos)
		if not k: return s
		pos = k.end()
		try: c = close(m, k.end() - 1, '(', ')')
		except ValueError: continue
		t = re.compile(r'\s*(?:\{\s*return (true|false);\s*\}|return (true|false);)\s*(?:else\s*(?:\{\s*return (true|false);\s*\}|return (true|false);)|return (true|false);(?=\s*\}))').match(m, c + 1)
		if not t or '/' in s[c + 1:t.end()] or re.search(r'else\s*$', m[:k.start()]) or not re.search(r'[;{}]\s*$', m[:k.start()]): continue
		x = t[1] or t[2]; y = t[3] or t[4] or t[5]
		if x == y: continue
		cond = s[k.end():c].strip()
		if '\n' in cond and '//' in cond: continue
		if x == 'false':
			cond = cond[1:] if re.fullmatch(r'![\w.]+(\([^()]*\))?', cond) else '!' + cond if re.fullmatch(r'[\w.]+(\([^()]*\))?', cond) else '!(' + cond + ')'
		s = s[:k.start()] + 'return ' + cond + ';' + s[t.end():]; count['boolean return'] += 1

def empty_ifs(s):
	pos = 0
	while True:
		m = mask(s); k = re.compile(r'\bif\s*\(').search(m, pos)
		if not k: return s
		pos = k.end()
		try: c = close(m, k.end() - 1, '(', ')')
		except ValueError: continue
		t = re.compile(r'\s*(?:\{\s*\}|;)').match(m, c + 1)
		if not t or s[c + 1:t.end()].strip('{}; \t\r\n') or re.match(r'\s*else\b', m[t.end():]): continue
		if not pure(m[k.end():c]): count['empty if left'] += 1; continue
		b = re.search(r'else\s*$', m[:k.start()])
		if not b and not re.search(r'[;{}]\s*$', m[:k.start()]): continue
		s = cut(s, b.start() if b else k.start(), t.end()); count['empty if'] += 1; pos = 0

def declared(s, rows):
	lines = s.split('\n')
	for rule, line, msg in sorted(rows, key=lambda r: -r[1]):
		name = re.search(r"'(\w+)", msg); i = line - 1
		if not name or i >= len(lines): continue
		name = name[1]
		if rule == 'UnusedPrivateMethod':
			if len(re.findall(r'\b' + name + r'\b', mask('\n'.join(lines)))) != 1: continue
			m = mask('\n'.join(lines)); a = sum(len(l) + 1 for l in lines[:i]); b = m.find('{', a)
			if b < 0 or ';' in m[a:b]: continue
			e = close(m, b, '{', '}'); j = '\n'.join(lines).count('\n', 0, e)
			if lines[j].strip() != '}' and i != j: continue
			while i > 0 and re.match(r'\s*(@|//|\*|/\*)', lines[i - 1]): i -= 1
			del lines[i:j + 1]; count['unused method'] += 1; continue
		d = re.fullmatch(r'\s*(?:(?:private|static|final|protected)\s+)*[\w.]+(?:<[\w<>, .?]*>)?(?:\[\])*\s+' + name + r'(?:\[\])?\s*(?:=(.*))?;\s*', mask(lines[i]))
		if not d or (d[1] and not pure(d[1])): count['left ' + rule] += 1; continue
		if rule == 'UnusedPrivateField' and len(re.findall(r'\b' + name + r'\b', mask('\n'.join(lines)))) != 1: count['left ' + rule] += 1; continue
		if rule == 'UnusedLocalVariable' and re.search(r'(\)|else)\s*$', mask(lines[i - 1])): continue
		if rule == 'UnusedLocalVariable':
			#a later assignment still needs the name
			rest = mask('\n'.join(lines[i + 1:])); deep = 0; end = 0
			for end, ch in enumerate(rest):
				deep += (ch == '{') - (ch == '}')
				if deep < 0: break
			if re.search(r'(?<!\.)\b' + name + r'\b', rest[:end]): count['left ' + rule] += 1; continue
		del lines[i]; count[rule] += 1
	return '\n'.join(lines)

rows = collections.defaultdict(list)
for r in csv.DictReader(open(sys.argv[1], encoding='utf-8', errors='replace')):
	if r['Rule'] in ('UnusedLocalVariable', 'UnusedPrivateField', 'UnusedPrivateMethod'):
		rows[os.path.normcase(os.path.abspath(r['File']))].append((r['Rule'], int(r['Line']), r['Description']))
def one(p):
	count.clear()
	old = open(p, encoding='utf-8', newline='').read(); crlf = '\r\n' in old; s = old.replace('\r\n', '\n')
	s = declared(s, rows.get(os.path.normcase(os.path.abspath(p)), []))
	s = empty_ifs(boolean_returns(constant_ifs(s)))
	if WRITE and s != old.replace('\r\n', '\n'): open(p, 'w', encoding='utf-8', newline='').write(s.replace('\n', '\r\n') if crlf else s)
	return dict(count), old.count('\n') - s.count('\n')
if __name__ == '__main__':
	from multiprocessing import Pool
	files = [os.path.join(d, f) for d, _, fs in os.walk(ROOT) for f in fs if f.endswith('.java')]
	total = collections.Counter(); gone = 0
	with Pool(6) as pool:
		for c, g in pool.imap_unordered(one, files, 40): total.update(c); gone += g
	print(dict(total), 'lines gone', gone)
