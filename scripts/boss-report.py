"""Boss fights against Shattered's own boss of the same floor (2026-11-23).

    python -I scripts/boss-report.py [build/boss-fights.tsv]

Reads BossFightReport's output and prints a markdown table, one row per boss that fights, with its damage per
turn and health against Shattered's boss on that floor. Floor 20 and 25 Shattered bosses fight through helpers
(the Dwarf King summons, Yog's fists), so there the yardstick is the old King of Dwarves, the one Shattered used
before 0.8 (ported in Combusted), and Yog's 1000 health.
"""
import os, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "build", "boss-fights.tsv")
rows = []
for line in open(path, encoding="utf-8"):
    p = line.rstrip("\n").split("\t")
    if p[0] != "BOSS": continue
    mod = p[13].split("/")[-1].replace(".png", "") if "/" in p[13] else p[13]
    rows.append({"level": p[1].split(".")[-1], "d": int(p[2]), "normal": p[3] == "true", "cls": p[4].split(".")[-1], "name": p[5],
                 "fights": int(p[6]), "hits": int(p[7]), "avg": float(p[8]), "max": int(p[9]), "turn": float(p[10]), "kills": int(p[11]), "hp": int(p[12]), "mod": mod})

#yardsticks, damage per turn and health of Shattered's boss on each floor
base = {}
for r in rows:
    if r["mod"] == "shattered" and r["cls"] in ("Goo", "Tengu", "DM300"): base[r["d"]] = (r["turn"], r["hp"], r["name"])
king = [r for r in rows if r["cls"] == "King" and r["mod"] == "combusted"]
if king: base[20] = (king[0]["turn"], 300, "old King of Dwarves")
base[25] = (base.get(20, (0,))[0] * 1.3, 1000, "the old King times 1.3, Yog's health")

print("| Floor | Boss | Mod | In normal runs | Damage per turn | Times Shattered's | Biggest hit | Health | Times Shattered's health |")
print("|---|---|---|---|---|---|---|---|---|")
for r in sorted(rows, key=lambda r: (r["d"], -r["turn"])):
    if r["turn"] == 0: continue
    b = base.get(r["d"])
    x = r["turn"] / b[0] if b and b[0] else None
    hx = r["hp"] / b[1] if b and b[1] and r["hp"] > 1 else None
    print("| %d | %s | %s | %s | %.1f | %s | %d | %d | %s |" % (r["d"], r["name"], r["mod"], "yes" if r["normal"] else "", r["turn"],
          "%.1f" % x if x else "", r["max"], r["hp"], "%.1f" % hx if hx else ""))
print()
print("Never hurt the hero:", ", ".join(sorted({"%s (%s, %d)" % (r["name"], r["mod"], r["d"]) for r in rows if r["turn"] == 0})))
print("Yardsticks:", {d: (round(v[0], 1), v[1], v[2]) for d, v in sorted(base.items())})
