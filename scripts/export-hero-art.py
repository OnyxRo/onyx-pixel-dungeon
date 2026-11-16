import os, re, shutil, zipfile, sys

ROOT = r"C:\Users\onyxr\Documents\onyx-pixel-dungeon"
SRC = os.path.join(ROOT, "core", "src", "main", "java", "com", "shatteredpixel", "shatteredpixeldungeon")
ASSETS = os.path.join(ROOT, "core", "src", "main", "assets")

def read(p):
    with open(p, encoding="utf-8") as f:
        return f.read()

# --- Assets.Sprites constants ---
assets_txt = read(os.path.join(SRC, "Assets.java"))
m = re.search(r"class\s+Sprites\s*\{(.*?)\n\t\}", assets_txt, re.S)
sprites = dict(re.findall(r'(\w+)\s*=\s*"([^"]+)"', m.group(1)))

# --- hero -> constant ---
hero_const = {}

def parse_switch(txt, method_name):
    mm = re.search(r"String " + method_name + r"\s*\([^)]*\)\s*\{(.*?)\n\t\}", txt, re.S)
    body = mm.group(1)
    pending = []
    for line in body.splitlines():
        pending += re.findall(r"case\s+([A-Z0-9_]+)\s*:", line)
        ret = re.search(r"Assets\.Sprites\.([A-Z0-9_]+)", line)
        if ret:
            for c in pending:
                hero_const[c] = ret.group(1)
            pending = []
        elif "return" in line:
            pending = []

hc_txt = read(os.path.join(SRC, "actors", "hero", "HeroClass.java"))
parse_switch(hc_txt, "spritesheet")
for f in ("BAHeroes.java", "RBAHeroes.java", "RemixedHeroes.java"):
    parse_switch(read(os.path.join(SRC, "actors", "hero", f)), "spritesheet")

# RemixedHeroes GNOLL is the default branch
hero_const.setdefault("GNOLL", "RR_GNOLL")

# --- enum order / full hero list ---
enum_body = hc_txt.split("public enum HeroClass", 1)[1]
enum_body = enum_body.split(";", 1)[0]
def mod_label(text):
    text = text.strip()
    tag = re.match(r"([a-z]+),\s*(.*)$", text)
    if tag:
        text = tag.group(2)
    elif re.fullmatch(r"[a-z]+", text):
        return text.title() + " PD"
    mm = re.search(r"[A-Z][\w\-' ]*?(?:PD|Dungeon)(?: (?:Reincarnated|Reforged|Remastered))?", text)
    if mm:
        return mm.group(0).strip()
    text = re.split(r"[.,]", text)[0]
    return re.sub(r"^from\s+", "", text).strip()

heroes = []
hero_mod = {}
cur = "Shattered"
for line in enum_body.splitlines():
    cm = re.match(r"\s*//(.*)$", line)
    if cm and cm.group(1).strip():
        lbl = mod_label(cm.group(1))
        if lbl:
            cur = lbl
        continue
    mm = re.match(r"\s*([A-Z][A-Z0-9_]*)\s*\(", line)
    if mm:
        heroes.append(mm.group(1))
        hero_mod[mm.group(1)] = cur

# --- display names ---
props = read(os.path.join(ASSETS, "messages", "actors", "actors.properties"))
names = {}
for k, v in re.findall(r"^actors\.hero\.heroclass\.([a-z0-9_]+)=(.*)$", props, re.M):
    names[k.upper()] = v.strip()

outdir = os.path.join(ROOT, "build", "hero-art")
if os.path.isdir(outdir):
    shutil.rmtree(outdir)
os.makedirs(outdir)

missing = []
written = []
for i, h in enumerate(heroes):
    const = hero_const.get(h)
    if not const or const not in sprites:
        missing.append(h + " (no sheet)")
        continue
    path = os.path.join(ASSETS, sprites[const].replace("/", os.sep))
    if not os.path.isfile(path):
        missing.append(h + " -> " + sprites[const] + " (file missing)")
        continue
    disp = names.get(h, "")
    disp = re.sub(r"[^A-Za-z0-9 \-']", "", disp).strip()
    if not disp:
        disp = re.sub(r"^(RBA|BA|SC|SR|TM|ADD|RR)_", "", h).replace("_", " ").title()
    disp = " ".join(w[0].upper() + w[1:] if w else w for w in disp.split())
    fname = "%02d %s (%s).png" % (i + 1, disp, hero_mod.get(h, "Shattered"))
    shutil.copyfile(path, os.path.join(outdir, fname))
    written.append((fname, sprites[const]))

# avatars sheet as a bonus
shutil.copyfile(os.path.join(ASSETS, "sprites", "avatars.png"),
                os.path.join(outdir, "00 All hero portraits (avatars sheet).png"))

zpath = os.path.join(ROOT, "build", "onyx-hero-pixel-art.zip")
with zipfile.ZipFile(zpath, "w", zipfile.ZIP_DEFLATED) as z:
    for f in sorted(os.listdir(outdir)):
        z.write(os.path.join(outdir, f), f)

print("heroes in enum:", len(heroes))
print("exported:", len(written) + 1)
print("zip:", zpath, os.path.getsize(zpath), "bytes")
if missing:
    print("MISSING:")
    for x in missing:
        print("  ", x)
