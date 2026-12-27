"""Builds eye.png, idle3.png, death.png and pit.png from Onyx's original sheets and the new body (2026-12-27).

Onyx liked the new tentacles and body but not the new eye opening or death, so those keep the original frames. Only what
no longer fits is changed. The body under the eye becomes the new one with void between the face tentacles, the old floor
tentacles and gray cracks go (the game draws the new ones), and the void reaches up behind his fins.

  python -I scripts/cthulhu-art/restore.py     run from the repo root, the originals are read from git
"""
import io, subprocess
from PIL import Image
OLD = "84e3d3e6"; DIR = "core/src/main/assets/sprites/cthulhu/"; W, H = 181, 163
HOLES = [(263,371),(393,371),(303,282),(353,282),(248,337),(408,337),(263,303),(393,303)]
def old(n): return Image.open(io.BytesIO(subprocess.check_output(["git","show",OLD+":"+DIR+n]))).convert("RGBA")
def frames(im):
    per = im.width // W
    return [im.crop((x*W, y*H, x*W+W, y*H+H)) for y in range(im.height//H) for x in range(per)]
def sheet(fr, like):
    o = Image.new("RGBA", like.size); per = like.width // W
    for n, f in enumerate(fr): o.paste(f, (n%per*W, n//per*H))
    return o
def loose(px, near):
    """Everything that is not part of the body, the old floor tentacles, their holes and what dripped off them."""
    seen, gone = set(), []
    for y in range(H):
        for x in range(W):
            if (x,y) in seen or px[x,y][3] == 0: continue
            part, todo = [], [(x,y)]; seen.add((x,y))
            while todo:
                a, b = todo.pop(); part.append((a,b))
                for i in (-1,0,1):
                    for j in (-1,0,1):
                        q = (a+i,b+j)
                        if 0 <= q[0] < W and 0 <= q[1] < H and q not in seen and px[q][3]: seen.add(q); todo.append(q)
            mx = sum(p[0] for p in part)/len(part); my = sum(p[1] for p in part)/len(part)
            if near(part, mx, my): gone += part
    return gone
def by_hole(part, mx, my):
    if len(part) > 1500: return False
    if any(abs(mx-(hx-238)) < 24 and -44 < my-(hy-245) < 14 for hx,hy in HOLES): return True
    return mx < 40 or mx > 141 or my < 44 or my > 154
o1, n1 = frames(old("idle1.png")), frames(Image.open(DIR+"idle1.png").convert("RGBA"))
def rebody(f):
    """Where the frame still shows the old body, the new body goes in. The torn eye and what flies off it stay."""
    p = f.load()
    #he trembles while it opens, so the body can be a pixel or two aside. The part below the face says where it is
    low = [(x,y) for y in range(100, 154, 2) for x in range(45, 136, 2)]
    def off(k, dx, dy):
        a = o1[k].load()
        return sum(p[x,y] != a[x-dx,y-dy] for x, y in low)
    best, dx, dy = min(((k,i,j) for k in range(len(o1)) for i in range(-2,3) for j in range(-2,3)), key=lambda q: off(*q))
    a, b = o1[best].load(), n1[best].load()
    for y in range(H):
        for x in range(W):
            X, Y = x-dx, y-dy
            if 0 <= X < W and 0 <= Y < H and a[X,Y] != b[X,Y] and p[x,y] == a[X,Y]: p[x,y] = b[X,Y]
    for q in loose(p, lambda part, mx, my: len(part) < 400 and any(abs(mx-(hx-238)) < 24 and abs(my-(hy-245)) < 9 for hx,hy in HOLES)): p[q] = (0,0,0,0)
    return f
eye = old("eye.png"); sheet([rebody(f) for f in frames(eye)], eye).save(DIR+"eye.png")
i3 = old("idle3.png"); sheet([rebody(f) for f in frames(i3)], i3).save(DIR+"idle3.png")
de = old("death.png"); fr = frames(de)
for f in fr:
    p = f.load()
    #one of the old tentacles hangs on to him by a drip, nothing of his own is that high
    for y in range(44):
        for x in range(W): p[x,y] = (0,0,0,0)
    def drip(part, mx, my): return by_hole(part, mx, my) or max(q[0] for q in part)-min(q[0] for q in part) < 2 and len(part) > 1
    for q in loose(p, drip): p[q] = (0,0,0,0)
sheet(fr, de).save(DIR+"death.png")
# the void behind his head and fins, a few pixels wider than they ever are
pit = Image.open(DIR+"pit.png").convert("RGBA"); pp = pit.load()
rows = {}
for f in n1 + frames(Image.open(DIR+"idle3.png").convert("RGBA")):
    p = f.load()
    for y in range(H):
        xs = [x for x in range(42, 140) if p[x,y][3]]
        if xs and 40 < y < 100:
            a, b = rows.get(y, (999,-1)); rows[y] = (min(a,min(xs)), max(b,max(xs)))
for y, (a, b) in rows.items():
    for j in range(-4, 5):
        m = 5 - abs(j)//2 + (y*7//3) % 2
        for x in range(a-m, b+m+1):
            X, Y = x+238-234, y+j+245-276
            if 0 <= X < pit.width and 0 <= Y < pit.height: pp[X,Y] = (0,0,0,255)
pit.save(DIR+"pit.png")
print("eye, idle3, death and pit rebuilt")
