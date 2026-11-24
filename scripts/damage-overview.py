"""Damage overview, every monster and trap in the game against plain Shattered (2026-11-23).

    python -I scripts/damage-overview.py

Reads build/balance-all.tsv (the game as Onyx plays it), build/balance-shpd.tsv (the same seeds as plain
Shattered, BalanceReport with -Dbalance.shattered=true) and build/fight-all.tsv (FightReport, monsters and
traps). Writes build/damage-overview.html. Run scripts/balance-pages.py as well for the section pages with
pictures, the overview links to them.

Monster strength is the average fight hit against Shattered's curve (the same fit as balance-pages.py).
A trap's damage is everything the hero lost in the 10 turns after it went off under him, healed every turn.
"""
import ast, json, math, os, re, subprocess, sys
from collections import Counter, defaultdict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA = os.path.join(ROOT, "core/src/main/java")
B = lambda f: os.path.join(ROOT, "build", f)
read = lambda p: open(p, encoding="utf-8", errors="replace").read()

SECTIONS = [("Sewers", 1, 5), ("Prison", 6, 10), ("Caves", 11, 15), ("City", 16, 20), ("Halls", 21, 26)]
sec_of = lambda d: next(i for i, s in enumerate(SECTIONS) if s[1] <= d <= s[2])
REGULAR = ["Rat", "Snake", "Gnoll", "Swarm", "Crab", "Slime", "Skeleton", "Thief", "DM100", "Guard", "Necromancer",
           "Bat", "Brute", "Shaman$RedShaman", "Shaman$BlueShaman", "Shaman$PurpleShaman", "Spinner", "DM200",
           "Ghoul", "Elemental$FireElemental", "Elemental$FrostElemental", "Elemental$ShockElemental", "Warlock", "Monk", "Golem",
           "Succubus", "Eye", "Scorpio"]
REGULAR = {"com.shatteredpixel.shatteredpixeldungeon.actors.mobs." + r for r in REGULAR}

#--- which mod a class comes from. Files in Shattered's first commit are Shattered's, ported monsters are in ModRoster
FIRST = set(subprocess.run(["git", "ls-tree", "-r", "--name-only", "0e810728"], cwd=ROOT, capture_output=True, text=True).stdout.split("\n"))
ROSTER = {}
for m in re.finditer(r'add\(\s*"(\w+)"\s*,\s*([\w.]+)\.class', read(os.path.join(JAVA, "com/shatteredpixel/shatteredpixeldungeon/actors/mobs/ModRoster.java"))):
    ROSTER.setdefault(m.group(2).split(".")[-1], m.group(1))
bp = read(os.path.join(ROOT, "scripts/balance-pages.py"))
MODS = ast.literal_eval(re.search(r"MODS = (\{.*?\n\})", bp, re.S).group(1))
def mod_of(cls):
    path = "core/src/main/java/" + cls.split("$")[0].replace(".", "/") + ".java"
    if path in FIRST: return "shattered"
    simple = cls.split(".")[-1]
    if simple in ROSTER: return ROSTER[simple]
    if simple.split("$")[-1] in ROSTER: return ROSTER[simple.split("$")[-1]]
    low = path.lower()
    for k in sorted(MODS, key=len, reverse=True):
        if k != "shattered" and ("/" + k + "/" in low or "/" + k in low.rsplit("/", 1)[0]): return k
    #the commit that added the file usually names the mod
    msg = subprocess.run(["git", "log", "--diff-filter=A", "--format=%s %b", "--", path], cwd=ROOT, capture_output=True, text=True).stdout.lower()
    for word, k in WORDS:
        if word in msg: return k
    for k, name in sorted(MODS.items(), key=lambda kv: -len(kv[1])):
        if k != "shattered" and (name.lower() + " " in msg or name.lower() + "," in msg or name.lower() + "'" in msg): return k
    return "other mod"
WORDS = ast.literal_eval(re.search(r"WORDS = (\[.*?\])\n", bp, re.S).group(1))
mod_name = lambda k: MODS.get(k, k[:1].upper() + k[1:])

#--- the reports
def load(path):
    floors = Counter(); mobs = defaultdict(Counter); traps = defaultdict(Counter); names = {}; worlds = defaultdict(Counter); fworlds = defaultdict(Counter)
    for line in open(path, encoding="utf-8"):
        p = line.rstrip("\n").split("\t")
        if p[0] == "FLOOR": floors[int(p[1])] += 1; fworlds[sec_of(int(p[1]))][p[3]] += 1
        elif p[0] == "MOB": d = int(p[1]); mobs[p[4]][d] += 1; names.setdefault(p[4], p[5]); worlds[p[4]][p[2]] += 1
        elif p[0] == "TRAP": d = int(p[1]); traps[p[4]][d] += 1; names.setdefault(p[4], p[5]); worlds[p[4]][p[2]] += 1
    return floors, mobs, traps, names, worlds, fworlds
#other file names can be given in that order, for trying the page on a small run
FILES = sys.argv[1:4] if len(sys.argv) >= 4 else ["balance-all.tsv", "balance-shpd.tsv", "fight-all.tsv"]
for f in FILES:
    if not os.path.exists(B(f)): sys.exit("missing build/" + f + ", run BalanceReport and FightReport first (see the header)")
FM, MM, TM, NM, WM, FWM = load(B(FILES[0]))
FS, MS, TS, NS, WS, _ = load(B(FILES[1]))
NM.update({k: v for k, v in NS.items() if k not in NM})
FIGHT = {}
for line in open(B(FILES[2]), encoding="utf-8"):
    c, d, ok, hits, avg, mx, pt, start, kills = (line.rstrip("\n").split("\t") + ["0"])[:9]
    if int(ok) > 0: FIGHT[(c, int(d))] = (int(ok), int(hits), float(avg), int(mx), float(pt), int(kills))
sec_floors = lambda F, i: sum(n for d, n in F.items() if SECTIONS[i][1] <= d <= SECTIONS[i][2])

#--- Shattered's curve, the average fight hit of its regular monsters by floor, fitted as smooth growth
pts = [(d, math.log(FIGHT[(c, d)][2]), n) for c, ds in MM.items() if c in REGULAR for d, n in ds.items() if (c, d) in FIGHT and FIGHT[(c, d)][2] > 0]
sw = sum(n for *_, n in pts); mx_ = sum(d * n for d, _, n in pts) / sw; my_ = sum(y * n for _, y, n in pts) / sw
slope = sum(n * (d - mx_) * (y - my_) for d, y, n in pts) / sum(n * (d - mx_) ** 2 for d, _, n in pts)
curve = lambda d: math.exp(my_ + slope * (d - mx_))
def ratio(c, depths):
    t = w = 0
    for d, n in depths.items():
        f = FIGHT.get((c, d))
        if f and f[2] > 0: t += n * math.log(f[2] / curve(d)); w += n
    return math.exp(t / w) if w else None
reg = [r for r in (ratio(c, MM[c]) for c in REGULAR if c in MM) if r]
STRONG, WEAK = max(reg) * 1.25, min(reg) / 1.25

def floors_text(ds):
    xs = sorted(ds); out = []; i = 0
    while i < len(xs):
        j = i
        while j + 1 < len(xs) and xs[j + 1] == xs[j] + 1: j += 1
        out.append(str(xs[i]) if i == j else "%d-%d" % (xs[i], xs[j])); i = j + 1
    return ", ".join(out)

#--- per stage: how often each thing shows up, modded against plain Shattered
def per100(counter, F, i):
    n = sum(v for d, v in counter.items() if SECTIONS[i][1] <= d <= SECTIONS[i][2]); f = sec_floors(F, i)
    return 100.0 * n / f if f else 0
def dmg_trap(c, d):
    f = FIGHT.get((c, d)); return f[4] * 50 if f else None   #per turn over 50 is the total per trigger
def avg_over(c, ds, fn):
    t = w = 0
    for d, n in ds.items():
        v = fn(c, d)
        if v is not None: t += v * n; w += n
    return t / w if w else None

rows_m, rows_t = [], []
for c in sorted(set(MM) | set(MS)):
    mod = mod_of(c)
    for i, s in enumerate(SECTIONS):
        pm, ps = per100(MM.get(c, {}), FM, i), per100(MS.get(c, {}), FS, i)
        if pm == 0 and ps == 0: continue
        dsm = Counter({d: n for d, n in MM.get(c, {}).items() if s[1] <= d <= s[2]})
        r = ratio(c, dsm) if dsm else None
        hit = avg_over(c, dsm, lambda c, d: FIGHT[(c, d)][2] if (c, d) in FIGHT else None)
        top = max([FIGHT[(c, d)][3] for d in dsm if (c, d) in FIGHT] or [0])
        kills = sum(FIGHT[(c, d)][5] for d in dsm if (c, d) in FIGHT)
        flags = []
        if mod != "shattered" and r is not None and r >= STRONG: flags.append("too strong")
        if mod != "shattered" and r is not None and r <= WEAK: flags.append("too weak")
        if mod == "shattered":
            if ps == 0 and pm >= 1: flags.append("not here in Shattered")
            elif ps >= 5 and pm < ps / 2: flags.append("rarer than Shattered")
            elif ps >= 1 and pm > ps * 2: flags.append("commoner than Shattered")
        if kills: flags.append("can one-shot")
        rows_m.append({"name": re.sub(r"#\d", "", NM.get(c, c.split(".")[-1])), "cls": c.split(".")[-1], "mod": mod_name(mod), "shattered": mod == "shattered",
                       "sec": i, "floors": floors_text(dsm) if dsm else "", "m": round(pm, 1), "s": round(ps, 1),
                       "hit": round(hit, 1) if hit is not None else None, "top": top, "ratio": round(r, 2) if r else None,
                       "worlds": ", ".join(w for w, _ in WM[c].most_common(3)), "flags": flags})
for c in sorted(set(TM) | set(TS)):
    mod = mod_of(c)
    for i, s in enumerate(SECTIONS):
        pm, ps = per100(TM.get(c, {}), FM, i), per100(TS.get(c, {}), FS, i)
        if pm == 0 and ps == 0: continue
        dsm = Counter({d: n for d, n in TM.get(c, {}).items() if s[1] <= d <= s[2]})
        dmg = avg_over(c, dsm, dmg_trap)
        rows_t.append({"name": NM.get(c, c.split(".")[-1]), "cls": c.split(".")[-1].split("$")[-1], "mod": mod_name(mod), "shattered": mod == "shattered",
                       "sec": i, "floors": floors_text(dsm) if dsm else "", "m": round(pm, 1), "s": round(ps, 1),
                       "dmg": round(dmg, 1) if dmg is not None else None, "top": max([FIGHT[(c, d)][3] for d in dsm if (c, d) in FIGHT] or [0]), "flags": []})
#a trap is flagged against the Shattered traps of its stage, by damage per trigger and by how often it shows up
for i in range(len(SECTIONS)):
    sh = [r for r in rows_t if r["sec"] == i and r["shattered"] and r["dmg"]]
    shmax = max([r["dmg"] for r in sh] or [0])
    for r in rows_t:
        if r["sec"] != i: continue
        if r["dmg"] is not None and shmax and r["dmg"] > shmax * 1.5: r["flags"].append("hits harder than any Shattered trap here")
        if r["s"] == 0 and r["m"] >= 1: r["flags"].append("not here in Shattered")
        elif r["s"] >= 5 and r["m"] > r["s"] * 2: r["flags"].append("commoner than Shattered")
        elif r["s"] >= 5 and r["m"] < r["s"] / 2: r["flags"].append("rarer than Shattered")

#--- stage totals
stages = []
for i, s in enumerate(SECTIONS):
    fm, fs = sec_floors(FM, i), sec_floors(FS, i)
    def total(D, F, fn):
        t = 0
        for c, ds in D.items():
            for d, n in ds.items():
                if s[1] <= d <= s[2]:
                    v = fn(c, d)
                    if v: t += v * n
        return t / F if F else 0
    hit = lambda c, d: FIGHT[(c, d)][4] if (c, d) in FIGHT else None
    stages.append({"name": s[0], "first": s[1], "last": s[2], "floorsM": fm, "floorsS": fs,
                   "mobsM": round(sum(n for ds in MM.values() for d, n in ds.items() if s[1] <= d <= s[2]) / fm, 1),
                   "mobsS": round(sum(n for ds in MS.values() for d, n in ds.items() if s[1] <= d <= s[2]) / fs, 1),
                   "trapsM": round(sum(n for ds in TM.values() for d, n in ds.items() if s[1] <= d <= s[2]) / fm, 1),
                   "trapsS": round(sum(n for ds in TS.values() for d, n in ds.items() if s[1] <= d <= s[2]) / fs, 1),
                   "pressM": round(total(MM, fm, hit), 2), "pressS": round(total(MS, fs, hit), 2),
                   "trapDmgM": round(total(TM, fm, dmg_trap), 1), "trapDmgS": round(total(TS, fs, dmg_trap), 1),
                   "worlds": [[mod_name(k), round(100.0 * n / fm, 1)] for k, n in FWM[i].most_common()]})

data = {"stages": stages, "mobs": rows_m, "traps": rows_t, "strong": round(STRONG, 2), "weak": round(WEAK, 2),
        "seeds": FM[1], "pages": ["balance-floors-%d-%d.html" % (s[1], s[2]) for s in SECTIONS]}
page = read(os.path.join(ROOT, "scripts/damage-overview-page.html")).replace("/*DATA*/null", json.dumps(data, separators=(",", ":")))
open(B("damage-overview.html"), "w", encoding="utf-8").write(page)
fl = lambda rows: sum(1 for r in rows if r["flags"])
print("SUMMARY %d monster rows (%d flagged), %d trap rows (%d flagged), curve fit on %d points, strong %.2f weak %.2f" % (
    len(rows_m), fl(rows_m), len(rows_t), fl(rows_t), len(pts), STRONG, WEAK))
