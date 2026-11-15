"""Builds Satori PD's Hallow world tile sheet in assets/environment/worlds/.

Satori's tiles_hallow.png is a recolour of its own tiles_halls.png, drawn on Shattered 0.7's sheet layout, which
differs from ours in the wall, door and decoration rows. So the sheet is built from our own tiles_halls.png:
  - a cell that is the same in Satori's halls sheet and ours is copied from Satori's hallow sheet as it is
  - every other cell is our halls cell with each colour swapped for the colour Satori's recolour turned it into
    (the most common hallow colour at the pixels where Satori's halls sheet had that colour)
Colours the recolour never touched keep their own value. Also copies the water.
Run from the repo root, python -I scripts/satori-tiles.py [--stats]
"""
import os, sys
from collections import Counter, defaultdict
from PIL import Image

SRC = os.path.expanduser('~/mod-sources/satori/android/src/main/assets/')
OUT = 'core/src/main/assets/environment/worlds/'
OURS = 'core/src/main/assets/environment/tiles_halls.png'

hal = Image.open(SRC + 'tiles_hallow.png').convert('RGBA')
sat = Image.open(SRC + 'tiles_halls.png').convert('RGBA')
our = Image.open(OURS).convert('RGBA')

votes = defaultdict(Counter)
hp, sp = hal.load(), sat.load()
for y in range(256):
    for x in range(256):
        a, b = sp[x, y], hp[x, y]
        if a[3] == 0 or b[3] == 0: continue
        votes[a][b] += 1
cmap = {k: v.most_common(1)[0][0] for k, v in votes.items()}
if '--stats' in sys.argv:
    agree = sum(v.most_common(1)[0][1] for v in votes.values()); total = sum(sum(v.values()) for v in votes.values())
    print('colours', len(cmap), 'pixels agreeing with the map', agree, 'of', total)

def same(a, b, x, y):
    return list(a.crop((x, y, x + 16, y + 16)).getdata()) == list(b.crop((x, y, x + 16, y + 16)).getdata())

out = our.copy()
op = out.load()
copied = mapped = 0
for i in range(256):
    x, y = (i % 16) * 16, (i // 16) * 16
    if same(sat, our, x, y):
        out.paste(hal.crop((x, y, x + 16, y + 16)), (x, y)); copied += 1
    else:
        for yy in range(y, y + 16):
            for xx in range(x, x + 16):
                p = op[xx, yy]
                if p[3] and p in cmap: op[xx, yy] = cmap[p]
        mapped += 1
os.makedirs(OUT, exist_ok=True)
out.save(OUT + 'tiles_hallow.png')
Image.open(SRC + 'water5.png').save(OUT + 'water_hallow.png')
print('cells copied from the hallow sheet', copied, 'recoloured from ours', mapped)
