"""Cracks Cthulhu's head open for phase 3 of the final fight, used by faces.py.

The two halves of the head are pushed apart in a wedge, with a void full of glowing code inside.
"""
import random
from PIL import Image

BOSS_W, BOSS_H = 181, 163

CX, Y0, Y1 = 90, 43, 85       # crack centre column, top and bottom row
X0, X1 = 46, 142              # only the head moves, the floor tentacles stay
GAP = 30                      # widest gap at the top, in pixels

VOID = (10, 4, 18)
RIM = (150, 30, 70)
RIM2 = (220, 70, 110)
CODE = [(60, 255, 110), (40, 200, 90), (120, 255, 170), (200, 120, 255), (90, 230, 255)]


def crack_x(y):
    # a jagged line, not a ruler cut
    return CX + (0, 1, 1, 0, -1, -1)[(y // 2) % 6]


def gap_at(y, g):
    if y < Y0 or y > Y1:
        return 0
    t = (Y1 - y) / (Y1 - Y0)
    return int(round(g * (t ** 0.8)))


def split(frame, g, seed, ox=0, oy=0):
    """Cracks one frame. ox, oy move the boss coordinates into this frame's."""
    src = frame.load()
    out = frame.copy()
    dst = out.load()
    w, h = frame.size
    rnd = random.Random(seed)
    for by in range(Y0, Y1 + 1):
        y = by + oy
        if y < 0 or y >= h:
            continue
        cg = gap_at(by, g)
        if cg <= 0:
            continue
        cx = crack_x(by) + ox
        left, right = cg // 2, cg - cg // 2
        # was there head at the crack on this row
        solid = any(src[cx + d, y][3] > 0 for d in (-1, 0, 1) if 0 <= cx + d < w)
        x0, x1 = X0 + ox, X1 + ox
        # clear the head span, then put the halves back pushed apart
        row = [src[x, y] for x in range(w)]
        for x in range(x0, x1 + 1):
            dst[x, y] = (0, 0, 0, 0)
        for x in range(x0 - left, x0):
            if 0 <= x < w:
                dst[x, y] = row[x]
        for x in range(x1 + 1, x1 + right + 1):
            if 0 <= x < w:
                dst[x, y] = row[x]
        for x in range(x0, cx):
            nx = x - left
            p = row[x]
            if 0 <= nx < w and p[3] > 0:
                dst[nx, y] = p
        for x in range(cx, x1 + 1):
            nx = x + right
            p = row[x]
            if 0 <= nx < w and p[3] > 0:
                dst[nx, y] = p
        if not solid:
            continue
        # the inside of the head
        for x in range(cx - left, cx + right):
            if not (0 <= x < w):
                continue
            edge = x == cx - left or x == cx + right - 1
            if edge:
                dst[x, y] = RIM2 + (255,) if rnd.random() < 0.5 else RIM + (255,)
                continue
            # deeper down the crack it glows
            depth = (by - Y0) / (Y1 - Y0)
            glow = int(40 * depth)
            c = (VOID[0] + glow, VOID[1] + glow // 3, VOID[2] + glow)
            dst[x, y] = c + (255,)
    # code rain inside the gap, little columns of lit pixels that move with the seed
    for by in range(Y0, Y1 + 1):
        y = by + oy
        cg = gap_at(by, g)
        if cg < 4 or y < 0 or y >= h:
            continue
        cx = crack_x(by) + ox
        left, right = cg // 2, cg - cg // 2
        if dst[cx, y][:3] == (0, 0, 0) and dst[cx, y][3] == 0:
            continue
        for x in range(cx - left + 1, cx + right - 1):
            col = x - (cx - left)
            if (col + seed) % 2 == 0 and rnd.random() < 0.45:
                c = rnd.choice(CODE)
                if rnd.random() < 0.25:
                    c = (230, 255, 235)
                dst[x, y] = c + (255,)
    return out


def opening(base):
    """The crack opening, from the plain phase 3 head to the full gap, shaking as it goes."""
    steps = [0, 0, 1, 2, 3, 4, 6, 8, 11, 14, 18, 22, 26, 30, 32, 31, 30, 30, 30, 30]
    res = Image.new('RGBA', (BOSS_W * len(steps), BOSS_H), (0, 0, 0, 0))
    for i, g in enumerate(steps):
        jitter = (0, 1, -1, 1, 0, -1)[i % 6] if 2 <= i <= 14 else 0
        res.paste(split(base, g, i), (i * BOSS_W + jitter, 0))
    return res
