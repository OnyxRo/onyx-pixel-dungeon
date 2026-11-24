"""Item outliers against Shattered (2026-11-23).

    python -I scripts/item-report.py

Reads build/items.tsv (scripts/test/ItemReport.java) and build/balance-all.tsv (how often each item lies on a floor or
sits in a shop, BalanceReport). Writes build/item-findings.json for the item page and prints the outliers.

Weapons are judged by damage per turn at +0, the average of min and max times accuracy over attack time, against
Shattered's own weapons of the same tier (the middle of them, so a sword is the yardstick for tier 3). Reach and the
strength needed are shown beside it. Armor by its top block at +0 against Shattered's armor of that tier. Wands by
their zap at +0 and +3 against Shattered's damage wands. Prices against Shattered's items of the same kind.
Special abilities, enchantments and on-hit effects are not in these numbers, they are read from the code separately.
"""
import json, os, statistics, subprocess, sys
from collections import Counter, defaultdict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
B = lambda f: os.path.join(ROOT, "build", f)
FIRST = set(subprocess.run(["git", "ls-tree", "-r", "--name-only", "0e810728"], cwd=ROOT, capture_output=True, text=True).stdout.split("\n"))
is_shattered = lambda c: ("core/src/main/java/" + c.split("$")[0].replace(".", "/") + ".java") in FIRST

cols = "cls cat kind name value price tier min max acc dly rch str qty drmin drmax zmin zmax z3min z3max charges upg".split()
items = []
for line in open(B("items.tsv"), encoding="utf-8"):
    p = line.rstrip("\n").split("\t")
    r = dict(zip(cols, p))
    for k in cols[4:21]:
        try: r[k] = float(r[k])
        except ValueError: r[k] = -1
    r["sh"] = is_shattered(r["cls"])
    items.append(r)

#how often each item turns up, on the floor and in shops
floors, found, shop = 0, Counter(), Counter()
for line in open(B("balance-all.tsv"), encoding="utf-8"):
    p = line.rstrip("\n").split("\t")
    if p[0] == "FLOOR": floors += 1
    elif p[0] == "ITEM":
        found[p[3]] += 1
        if p[5] == "FOR_SALE": shop[p[3]] += 1
for r in items:
    r["per100"] = round(100 * found[r["cls"]] / floors, 2)
    r["shop100"] = round(100 * shop[r["cls"]] / floors, 2)

med = lambda xs: statistics.median(xs) if xs else None
out = []
def flag(r, what, ratio, note):
    out.append({"cls": r["cls"].split(".")[-1], "full": r["cls"], "name": r["name"], "kind": r["kind"], "what": what, "ratio": round(ratio, 2) if ratio else None,
                "note": note, "price": r["price"], "per100": r["per100"], "shop100": r["shop100"], "sh": r["sh"]})

#--- melee weapons, damage per turn at +0 against Shattered's tier
def dpt(r):
    if r["min"] < 0 or r["max"] <= 0 or r["dly"] <= 0: return None
    return (r["min"] + r["max"]) / 2 * max(r["acc"], 0) / r["dly"]
mel = [r for r in items if r["kind"] == "MeleeWeapon" and r["tier"] >= 1 and dpt(r)]
base = {t: med([dpt(r) for r in mel if r["sh"] and r["tier"] == t]) for t in range(1, 7)}
base = {t: v for t, v in base.items() if v}
for r in mel:
    b = base.get(int(r["tier"]))
    if not b: continue
    x = dpt(r) / b
    r["ratio"] = x
    note = "tier %d, %g to %g damage, accuracy %g, attack time %g, reach %d, strength %d" % (r["tier"], r["min"], r["max"], r["acc"], r["dly"], r["rch"], r["str"])
    if not r["sh"] and (x >= 1.5 or x <= 0.55): flag(r, "melee damage per turn", x, note)
#--- missiles, per throw, against Shattered's missiles of the tier
mis = [r for r in items if r["kind"] in ("MissileWeapon", "Dart") and r["tier"] >= 1 and dpt(r)]
mbase = {t: med([dpt(r) for r in mis if r["sh"] and r["tier"] == t]) for t in range(1, 7)}
for r in mis:
    b = mbase.get(int(r["tier"]))
    if not b: continue
    x = dpt(r) / b
    if not r["sh"] and (x >= 1.6 or x <= 0.5): flag(r, "thrown damage per turn", x, "tier %d, %g to %g, comes %d at a time" % (r["tier"], r["min"], r["max"], r["qty"]))
#--- armor, top block at +0
arm = [r for r in items if r["kind"] == "Armor" and r["tier"] >= 1 and r["drmax"] > 0]
abase = {t: med([r["drmax"] for r in arm if r["sh"] and r["tier"] == t]) for t in range(1, 7)}
for r in arm:
    b = abase.get(int(r["tier"]))
    if not b: continue
    x = r["drmax"] / b
    if not r["sh"] and (x >= 1.5 or x <= 0.6): flag(r, "armor block", x, "tier %d, blocks %g to %g, strength %d" % (r["tier"], r["drmin"], r["drmax"], r["str"]))
#--- damage wands, average zap at +0 and +3
wd = [r for r in items if r["kind"] == "DamageWand" and r["zmax"] > 0]
w0 = med([(r["zmin"] + r["zmax"]) / 2 for r in wd if r["sh"]]); w3 = med([(r["z3min"] + r["z3max"]) / 2 for r in wd if r["sh"]])
for r in wd:
    x0 = (r["zmin"] + r["zmax"]) / 2 / w0; x3 = (r["z3min"] + r["z3max"]) / 2 / w3
    if not r["sh"] and (max(x0, x3) >= 1.6 or max(x0, x3) <= 0.5): flag(r, "wand zap", max(x0, x3), "%g to %g at +0, %g to %g at +3, %g charges" % (r["zmin"], r["zmax"], r["z3min"], r["z3max"], r["charges"]))
#--- prices, against Shattered's items of the same kind
pk = defaultdict(list)
for r in items:
    if r["sh"] and r["price"] > 0: pk[r["kind"]].append(r["price"])
for r in items:
    m = med(pk.get(r["kind"], []))
    if r["sh"] or not m or r["price"] <= 0 or r["kind"] == "Other": continue
    x = r["price"] / m
    if x <= 0.25 or x >= 4: flag(r, "price", x, "costs %d in a floor 6 shop, Shattered's %s cost about %d" % (r["price"], r["kind"].lower(), m))

json.dump({"items": [{k: v for k, v in r.items()} for r in items], "flags": out, "base": base, "floors": floors}, open(B("item-findings.json"), "w", encoding="utf-8"))
for f in sorted(out, key=lambda f: (f["what"], -(f["ratio"] or 0))):
    print("%-24s %-28s %6s  %s | %s per 100 floors, %s in shops" % (f["what"], f["name"][:28], f["ratio"], f["note"], f["per100"], f["shop100"]))
print("SUMMARY %d items, %d flagged, melee yardstick by tier %s" % (len(items), len(out), {t: round(v, 1) for t, v in base.items()}))
