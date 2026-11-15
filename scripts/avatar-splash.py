#Makes an 800x450 hero select splash from a small avatar, for mods that predate splash art
#(Satori PD's Flandre, 2026-11-15). The avatar is scaled up with no smoothing over a dark glow.
#
#  python -I scripts/avatar-splash.py <avatars.png> <x0> <y0> <x1> <y1> <out.jpg> [r g b]
#
#The box is the avatar's columns and rows on the sheet. Find them first, an old sheet keeps
#each hero's avatar at a different width (Satori's Flandre is columns 92 to 120 of avatars.png).
#r g b is the glow colour, red by default.
import sys
from PIL import Image, ImageDraw

if len(sys.argv) < 7:
	print('usage: avatar-splash.py <avatars.png> x0 y0 x1 y1 <out.jpg> [r g b]')
	sys.exit(1)
src = sys.argv[1]
x0, y0, x1, y1 = (int(v) for v in sys.argv[2:6])
out = sys.argv[6]
rgb = tuple(int(v) for v in sys.argv[7:10]) if len(sys.argv) >= 10 else (150, 20, 40)

face = Image.open(src).convert('RGBA').crop((x0, y0, x1, y1))
print('avatar bounds inside the box', face.getbbox())
scale = max(1, 384 // face.size[1])
big = face.resize((face.size[0] * scale, face.size[1] * scale), Image.NEAREST)
bg = Image.new('RGBA', (800, 450), (rgb[0] // 4, rgb[1] // 4, rgb[2] // 4, 255))
glow = Image.new('RGBA', (800, 450), (0, 0, 0, 0))
d = ImageDraw.Draw(glow)
for r in range(260, 0, -10):
	d.ellipse((400 - r, 225 - r, 400 + r, 225 + r), fill=rgb + (int(90 * (1 - r / 260)),))
bg = Image.alpha_composite(bg, glow)
bg.alpha_composite(big, (400 - big.size[0] // 2, 450 - big.size[1]))
bg.convert('RGB').save(out, quality=92)
