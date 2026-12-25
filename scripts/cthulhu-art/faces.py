# Makes the sheets the game uses from the ones build.py exports to art-for-design/cthulhu-animations/sheets.
# Run it after build.py:  python -I scripts/cthulhu-art/faces.py
# The eight resting floor tentacles come out of his picture into arms.png (8 across, 2 rows, at rest and one pixel up),
# so the game can move each on its own. idle1, eye, idle3s and split are his face without them, the last two with
# the head cracked open. Every attack is drawn by the game itself (sprites/CthulhuPaint.java).
import os, sys
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import split

SRC = os.path.join(HERE, '..', '..', 'art-for-design', 'cthulhu-animations', 'sheets')
DEST = os.path.join(HERE, '..', '..', 'core', 'src', 'main', 'assets', 'sprites', 'cthulhu')
W, H, AW, AH = 181, 163, 40, 46
HOLES = [(25, 126), (155, 126), (65, 37), (115, 37), (10, 92), (170, 92), (25, 58), (155, 58)]
ROCK = {(93, 85, 96), (70, 63, 73), (50, 44, 53), (34, 30, 37), (107, 90, 98), (74, 61, 68), (42, 32, 38)}

def load(n): return np.array(Image.open(os.path.join(SRC, n + '.png')).convert('RGBA'))
def save(a, n): (a if isinstance(a, Image.Image) else Image.fromarray(a)).save(os.path.join(DEST, n + '.png'), optimize=True)

def rock(f):
    m = np.zeros(f.shape[:2], bool)
    for c in ROCK: m |= (f[..., :3] == c).all(2)
    return m

idle = load('idle1')
frames = [idle[:, i * W:(i + 1) * W] for i in range(4)]
body = np.zeros((H, W), bool)
body[42:152, 41:140] = True
masks = [(f[..., 3] > 0) & ~body & ~rock(f) for f in frames]

arms = np.zeros((AH * 2, AW * 8, 4), np.uint8)
yy, xx = np.mgrid[0:H, 0:W]
near = np.argmin([np.hypot(xx - x, (yy - (y - 18)) * 0.6) for x, y in HOLES], 0)
for row, fr in ((0, 0), (1, 2)):
    for y, x in zip(*np.nonzero(masks[fr])):
        k = near[y, x]
        arms[row * AH + y - HOLES[k][1] + AH - 7, k * AW + x - HOLES[k][0] + AW // 2] = frames[fr][y, x]
save(arms, 'arms')

both = np.logical_or.reduce(masks)
def bare(n):
    s = load(n)
    for y in range(s.shape[0] // H):
        for x in range(s.shape[1] // W):
            f = s[y * H:(y + 1) * H, x * W:(x + 1) * W]
            f[both & ~rock(f)] = 0
    return s

save(bare('idle1'), 'idle1')
save(bare('eye'), 'eye')
three = Image.fromarray(bare('idle3'))
open3 = Image.new('RGBA', three.size)
for i in range(4):
    open3.paste(split.split(three.crop((i * W, 0, i * W + W, H)), split.GAP, i), (i * W, 0))
save(open3, 'idle3s')
save(split.opening(three.crop((0, 0, W, H))), 'split')
print('faces and arms written')

# the soft spot of a caught tentacle, a raw sucker that swells and glows, 4 frames
import math
w = Image.new('RGBA', (64, 16))
for f in range(4):
    R = 4.2 + f * 0.75
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, (y - 8.5) * 1.15)
            c = None
            if d < R * 0.32: c = (255, 250, 220)
            elif d < R * 0.62: c = (255, 150, 170)
            elif d < R * 0.85: c = (226, 60, 110)
            elif d < R: c = (110, 16, 52)
            elif d < R + 1: c = (12, 27, 14)
            elif d < R + 3 and (x + y) % 2 == 0: c = (255, 90, 140, 60 + f * 35)
            if c: w.putpixel((f * 16 + x, y), c if len(c) == 4 else c + (255,))
save(w, 'wound')
