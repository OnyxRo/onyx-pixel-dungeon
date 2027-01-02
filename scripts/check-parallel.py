#Runs every test of scripts/check.sh three at a time against the classes that script compiled last, in about a third of
#the time. The list of tests is read from check.sh itself, so a new test only has to be added there. (2027-01-02)
#
#  FAST=1 scripts/check.sh --quick      compiles and runs the short tests
#  python -I scripts/check-parallel.py             everything, output of each test in build/check/<name>.out
#  python -I scripts/check-parallel.py --jobs 4    more at once, each takes up to 1.5 GB of memory
#
#A test that fails is run once more alone, in case two tests got in each other's way. Exit code 1 when one still fails.
import os
import re
import subprocess
import sys
import time
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
OUT = os.path.join(ROOT, 'build', 'check')
jobs = int(sys.argv[sys.argv.index('--jobs') + 1]) if '--jobs' in sys.argv else 3
os.makedirs(OUT, exist_ok=True)
sh = open(os.path.join(ROOT, 'scripts', 'check.sh'), encoding='utf-8').read()
seeds = re.search(r'^SEEDS=(\d+)', sh, re.M)[1]
creatures = re.search(r'^RZ=\(([^)]*)\)', sh, re.M)[1]

tests = []
for line in sh.splitlines():
	m = re.match(r'\s*(?:JAVA_TOOL_OPTIONS="[^"]*" )?run "([^"]*)" (\w+)([^;]*);', line)
	if not m:
		continue
	args = m[3].replace('"$SEEDS"', seeds).replace('"${MOBS[@]}"', '--all').replace('"${ITEMS[@]}"', '--all').replace('${BOSS_ONLY:-}', '')
	if '${RZ[@]}' in args:
		for kind in ('buff:1', 'buff:2', 'buff:3', 'nerf:1', 'nerf:2', 'nerf:3'):
			tests.append(('Randomizer ' + kind, m[2], creatures.split(), ['-Drandomizer.test=' + kind]))
	else:
		name = m[1].split(' (')[0].split(' $')[0]
		tests.append((name, m[2], args.split(), []))


def run(t):
	name, cls, args, opts = t
	start = time.time()
	log = os.path.join(OUT, re.sub(r'\W+', '-', name) + '.out')
	with open(log, 'w', encoding='utf-8') as f:
		rc = subprocess.run(['java', '-Xmx1500m', '-Dsrc.root=' + ROOT, '-Dmob.baseline=' + os.path.join(ROOT, 'scripts', 'test', 'mob-baseline.txt')]
			+ opts + ['@' + os.path.join(ROOT, 'build', 'cp-run.args'), cls] + args,
			cwd=os.path.join(ROOT, 'core', 'src', 'main', 'assets'), stdout=f, stderr=subprocess.STDOUT).returncode
	print(('passed  ' if rc == 0 else 'FAILED  ') + name + '  ' + str(round(time.time() - start)) + 's', flush=True)
	return rc


begin = time.time()
#the longest tests go first so none of them is left running alone at the end
LONG = ('BossArenaTest', 'WorldShuffleTest', 'MobArenaTest', 'ItemArenaTest', 'BossCrawlTest', 'TransformationHeroesTest')
tests.sort(key=lambda t: LONG.index(t[1]) if t[1] in LONG else len(LONG))
with ThreadPoolExecutor(jobs) as pool:
	codes = list(pool.map(run, tests))
bad = [t for t, c in zip(tests, codes) if c]
if bad:
	print('again, one at a time')
	bad = [t for t in bad if run(t)]
text = subprocess.run([sys.executable, '-I', os.path.join(ROOT, 'scripts', 'missing-text.py')], capture_output=True, text=True)
print(('passed  ' if text.returncode == 0 else 'FAILED  ') + 'missing-text')
print('SUMMARY ' + str(len(tests) + 1) + ' tests, failed: ' + (', '.join([t[0] for t in bad] + ['missing-text'] * text.returncode) or 'none') + ', ' + str(round((time.time() - begin) / 60)) + ' minutes')
sys.exit(1 if bad or text.returncode else 0)
