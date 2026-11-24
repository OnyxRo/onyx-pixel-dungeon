"""Master monster list, every monster in the game with its fight numbers from the game's own floors (2026-11-23).

    python -I scripts/monster-list.py

Reads build/balance-all.tsv (where each monster stands, BalanceReport), build/balance-shpd.tsv (plain Shattered on the
same seeds) and build/gamefight-all.tsv (GameFightReport, fights on the real floors, hero beside the monster and
swinging first). Writes build/monster-list.html, one row per monster.

Per 100 floors counts how many of it stand on 100 freshly built floors of the depths it lives on. Damage times chance
is its average hit times how many stand on a floor. Hit to health is its average hit over its own health, high means
it hurts a lot for how easy it is to kill. Strength labels compare its average hit with Shattered's regular monsters
on the same floors (the same curve as the balance pages).
"""
import base64, io, json, math, os, re, subprocess, sys
from collections import Counter, defaultdict
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA = os.path.join(ROOT, "core/src/main/java")
ASSETS = os.path.join(ROOT, "core/src/main/assets")
B = lambda f: os.path.join(ROOT, "build", f)
def read(path):
    return open(path, encoding="utf-8", errors="replace").read()

#pictures, mod names and mod icons come from balance-pages.py, its helper part is run here
bp = read(os.path.join(ROOT, "scripts/balance-pages.py"))
helpers = bp[bp.index("MODS = {"):bp.index("ITEMS_PNG =")] + bp[bp.index("def mod_icon("):bp.index("#--- read the report")]
g = {"os": os, "re": re, "io": io, "base64": base64, "Image": Image, "subprocess": subprocess, "ROOT": ROOT, "JAVA": JAVA, "ASSETS": ASSETS, "Counter": Counter, "defaultdict": defaultdict}
exec(helpers, g)
mob_picture, mod_of, mod_icon, MODS = g["mob_picture"], g["mod_of"], g["mod_icon"], g["MODS"]
mod_name = lambda k: MODS.get(k, k[:1].upper() + k[1:])

SECTIONS = [("Sewers", 1, 5), ("Prison", 6, 10), ("Caves", 11, 15), ("City", 16, 20), ("Halls", 21, 26)]
sec_of = lambda d: next(i for i, s in enumerate(SECTIONS) if s[1] <= d <= s[2])
REGULAR = {"com.shatteredpixel.shatteredpixeldungeon.actors.mobs." + r for r in
           ["Rat", "Snake", "Gnoll", "Swarm", "Crab", "Slime", "Skeleton", "Thief", "DM100", "Guard", "Necromancer",
            "Bat", "Brute", "Shaman$RedShaman", "Shaman$BlueShaman", "Shaman$PurpleShaman", "Spinner", "DM200",
            "Ghoul", "Elemental$FireElemental", "Elemental$FrostElemental", "Elemental$ShockElemental", "Warlock", "Monk", "Golem",
            "Succubus", "Eye", "Scorpio"]}

def load(path):
    floors = Counter(); mobs = defaultdict(Counter); info = {}; worlds = defaultdict(Counter)
    for line in open(path, encoding="utf-8"):
        p = line.rstrip("\n").split("\t")
        if p[0] == "FLOOR": floors[int(p[1])] += 1
        elif p[0] == "MOB":
            d = int(p[1]); mobs[p[4]][d] += 1; worlds[p[4]][p[2]] += 1
            i = info.setdefault(p[4], {"name": p[5], "hp": [], "sprite": p[11] if len(p) > 11 else ""})
            i["hp"].append(int(p[6]))
    return floors, mobs, info, worlds
FIGHTS = sys.argv[1] if len(sys.argv) > 1 else "gamefight-all.tsv"  #another fight file, for trying the page
for f in ("balance-all.tsv", "balance-shpd.tsv", FIGHTS):
    if not os.path.exists(B(f)): sys.exit("missing build/" + f)
FM, MM, INFO, WM = load(B("balance-all.tsv"))
FS, MS, INFO_S, _ = load(B("balance-shpd.tsv"))
for k, v in INFO_S.items(): INFO.setdefault(k, v)
FIGHT = {}
for line in open(B(FIGHTS), encoding="utf-8"):
    p = line.rstrip("\n").split("\t")
    if int(p[2]) > 0: FIGHT[(p[0], int(p[1]))] = {"n": int(p[2]), "hits": int(p[3]), "avg": float(p[4]), "max": int(p[5]), "turn": float(p[6]), "mode": p[7], "kills": int(p[8])}

#Shattered's curve, the average hit of its regular monsters by floor, a smooth growth fitted through them
pts = [(d, math.log(FIGHT[(c, d)]["avg"]), n) for c, ds in MM.items() if c in REGULAR for d, n in ds.items() if (c, d) in FIGHT and FIGHT[(c, d)]["avg"] > 0]
sw = sum(n for *_, n in pts); mx = sum(d * n for d, _, n in pts) / sw; my = sum(y * n for _, y, n in pts) / sw
slope = sum(n * (d - mx) * (y - my) for d, y, n in pts) / sum(n * (d - mx) ** 2 for d, _, n in pts)
curve = lambda d: math.exp(my + slope * (d - mx))
def ratio(c, ds):
    t = w = 0
    for d, n in ds.items():
        f = FIGHT.get((c, d))
        if f and f["avg"] > 0: t += n * math.log(f["avg"] / curve(d)); w += n
    return math.exp(t / w) if w else None
reg = [r for r in (ratio(c, MM[c]) for c in REGULAR if c in MM) if r]
STRONG, WEAK = max(reg) * 1.25, min(reg) / 1.25

def floors_text(ds):
    xs = sorted(ds); out = []; i = 0
    while i < len(xs):
        j = i
        while j + 1 < len(xs) and xs[j + 1] == xs[j] + 1: j += 1
        out.append(str(xs[i]) if i == j else "%d to %d" % (xs[i], xs[j])); i = j + 1
    return ", ".join(out)

rows, icons = [], {}
for c in sorted(set(MM) | set(MS)):
    ds = MM.get(c, Counter()); dss = MS.get(c, Counter())
    alld = ds if ds else dss
    info = INFO[c]
    key = mod_of(c, True); icons.setdefault(key, mod_icon(key))
    built = sum(FM[d] for d in ds) or 1
    per = sum(ds.values()) / built if ds else 0
    built_s = sum(FS[d] for d in (dss or ds)) or 1
    per_s = sum(dss.values()) / built_s if dss else 0
    t = w = turn = 0; top = 0; kills = 0; modes = Counter(); fought = 0
    for d, n in alld.items():
        f = FIGHT.get((c, d))
        if not f: continue
        fought += f["n"]
        if f["hits"]: t += f["avg"] * n; w += n
        turn += f["turn"] * n; top = max(top, f["max"]); kills += f["kills"]; modes[f["mode"]] += n
    hit = t / w if w else (0 if fought else None)
    tw = sum(n for d, n in alld.items() if (c, d) in FIGHT)
    turn = turn / tw if tw else None
    hp = sum(info["hp"]) / len(info["hp"])
    r = ratio(c, alld)
    if not fought: how = "Could not be fought"
    elif not w: how = "Never hurt the hero"
    elif modes.most_common(1)[0][0] == "far": how = "Hurt the hero from a distance"
    else: how = ""
    rows.append({"name": re.sub(r"#\d", "", info["name"]), "cls": c.split(".")[-1], "mod": key, "shattered": key == "shattered",
                 "pic": mob_picture(info["sprite"]), "floors": floors_text(alld), "first": min(alld), "stages": sorted({sec_of(d) for d in alld}),
                 "per": round(per * 100, 1), "perS": round(per_s * 100, 1), "hp": round(hp), "hit": round(hit, 1) if hit is not None else None,
                 "top": top, "turn": round(turn, 2) if turn is not None else None, "dxc": round(hit * per, 3) if hit else 0,
                 "dth": round(hit / hp, 3) if hit and hp else None, "ratio": round(r, 2) if r else None, "kills": kills, "fights": fought,
                 "how": how, "worlds": ", ".join(w_ for w_, _ in WM[c].most_common(3)), "onlyShattered": not ds})

data = {"rows": rows, "strong": round(STRONG, 2), "weak": round(WEAK, 2), "seeds": FM[1], "stages": [s[0] for s in SECTIONS],
        "mods": {k: [mod_name(k), v] for k, v in icons.items()}}
page = read(os.path.join(ROOT, "scripts/monster-list-page.html")).replace("/*DATA*/null", json.dumps(data, separators=(",", ":")))
open(B("monster-list.html"), "w", encoding="utf-8").write(page)
print("SUMMARY %d monsters, %d not fought, %d never hurt the hero, curve on %d points, strong %.2f weak %.2f" % (
    len(rows), sum(1 for r in rows if r["how"] == "Could not be fought"), sum(1 for r in rows if r["how"] == "Never hurt the hero"), len(pts), STRONG, WEAK))
