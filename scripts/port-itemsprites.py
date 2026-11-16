"""Copies item pictures from a mod's item sheet into this game's.

  python port-itemsprites.py <project root> <mod root> NAME [NAME ...]

NAME=OTHER copies the mod's NAME under the constant OTHER here, for when this game already has another NAME.

For each ItemSpriteSheet constant named, works out which 16x16 cell the mod drew it in,
pastes that cell into a free cell of the rows kept for other mods' items (rows 13 and 19 of
sprites/items.png), and adds the constant and its size to this game's ItemSpriteSheet.
"""
import sys, os, io, re
from PIL import Image

ROOT = sys.argv[1].rstrip('/') + '/'
MOD = sys.argv[2].rstrip('/') + '/'
NAMES = sys.argv[3:]
PK = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/'
# rows 13 and 19 (zero based 12 and 18) and every row from 33 down are kept for other mods' items.
# The sheet grows by itself when they run out, see free_cell.
def mod_rows(height):
    # ITEM_ROWS=114-121 (one based, inclusive) limits a parallel run to its own rows
    if os.environ.get('ITEM_ROWS'):
        a, b = os.environ['ITEM_ROWS'].split('-')
        return list(range(int(a) - 1, int(b)))
    return [12, 18] + list(range(32, height // 16))

def LP(p):
    p = os.path.abspath(p)
    return p if p.startswith(chr(92) * 2) else chr(92) * 2 + '?' + chr(92) + p

# the mod's package folder is not always the same as this game's
sheets = []
for dirpath, dirs, files in os.walk(LP(MOD + 'core/src/main/java')):
    if 'ItemSpriteSheet.java' in files: sheets.append(os.path.join(dirpath, 'ItemSpriteSheet.java'))
if not sheets:  # Android era mods (SPS) keep sources in <mod>/java
    for dirpath, dirs, files in os.walk(LP(MOD + 'java')):
        if 'ItemSpriteSheet.java' in files: sheets.append(os.path.join(dirpath, 'ItemSpriteSheet.java'))
if not sheets:  # 0.9 mods built only for Android keep every source under android/src/main/java (Serenity)
    for dirpath, dirs, files in os.walk(LP(MOD + 'android/src/main/java')):
        if 'ItemSpriteSheet.java' in files: sheets.append(os.path.join(dirpath, 'ItemSpriteSheet.java'))
if not sheets:  # any other layout (Moonshine keeps code in core/src), walk the mod itself
    for dirpath, dirs, files in os.walk(LP(MOD)):
        dirs[:] = [d for d in dirs if d not in ('build', 'out', '.git', '.gradle')]
        if 'ItemSpriteSheet.java' in files: sheets.append(os.path.join(dirpath, 'ItemSpriteSheet.java'))
assert sheets, 'mod has no ItemSpriteSheet'
ms = io.open(sheets[0], encoding='utf-8', errors='replace').read()
# only the item part of the file, before the small icon sheet nested inside it
cut = ms.find('class Icons')
body = ms[:cut] if cut != -1 else ms
if cut != -1:  # constants written after the nested Icons class (Pushpull PD) belong to the items too
    i = ms.find('{', cut); d = 0
    for j in range(i, len(ms)):
        d += {'{': 1, '}': -1}.get(ms[j], 0)
        if d == 0: body += ms[j + 1:]; break
body = re.sub(r'//[^\n]*', '', body)   # commented out lines can reuse a name (Shittened's SCIMITAR), the last one would win
defs =dict(re.findall(r'int\s+(\w+)\s*=\s*([^;]+);', body))
# cells per row of the mod's sheet. Most use 16, Tower PD uses 32 (a 512 wide sheet)
_w = re.search(r'int\s+WIDTH\s*=\s*(\d+)\s*;', body)
MW = int(_w.group(1)) if _w else 16
_tw = re.search(r'int\s+TX_WIDTH\s*=\s*(\d+)\s*;', body)
if not _w and _tw: MW = int(_tw.group(1)) // 16  # WIDTH = TX_WIDTH / SIZE (Pushpull PD, 512 wide)

HALF = 1000000

def value(name, depth=0):
    assert depth < 20, name
    expr = defs[name]
    # half_xy(x, y), Ringed PD's 8 pixel wide ring cells, two per normal cell. Coded as HALF + index
    expr = re.sub(r'half_xy\(\s*(\d+)\s*,\s*(\d+)\s*\)', lambda m: str(HALF + int(m.group(1)) - 1 + MW * 2 * (int(m.group(2)) - 1)), expr)
    expr = re.sub(r'(?<!\w)xy\(\s*(\d+)\s*,\s*(\d+)\s*\)', lambda m: str(int(m.group(1)) - 1 + MW * (int(m.group(2)) - 1)), expr)
    # xy(OFFSET, x, y), a second sheet's cells numbered after the first (Too Cruel PD's TCPD)
    expr = re.sub(r'xy\(\s*(\w+)\s*,\s*(\d+)\s*,\s*(\d+)\s*\)', lambda m: '(%s + %d)' % (m.group(1), int(m.group(2)) - 1 + MW * (int(m.group(3)) - 1)), expr)
    expr = re.sub(r'[A-Za-z_]\w*', lambda m: str(value(m.group(0), depth + 1)) if m.group(0) in defs else m.group(0), expr)
    assert re.fullmatch(r'[\d\s+\-*()]+', expr), (name, expr)
    return int(eval(expr))

sheet_path = LP(MOD + 'core/src/main/assets/sprites/items.png')
if not os.path.exists(sheet_path): sheet_path = LP(MOD + 'core/src/main/assets/items.png')   # pre 0.8 mods keep it flat
if not os.path.exists(sheet_path): sheet_path = LP(MOD + 'core/src/main/assets/ui/items.png')   # 0.5 and 0.6 mods keep it under ui
if not os.path.exists(sheet_path): sheet_path = LP(MOD + 'core/src/main/assets/sprites/items/items.png')   # Magic Ling keeps it one folder down
if not os.path.exists(sheet_path): sheet_path = LP(MOD + 'android/src/main/assets/items.png')   # 0.7 mods built for Android keep assets there (Re-Remixed)
if not os.path.exists(sheet_path): sheet_path = LP(MOD + 'android/src/main/assets/sprites/items.png')   # 0.9 mods built only for Android (Serenity)
if not os.path.exists(sheet_path): sheet_path = LP(MOD + 'assets/items.png')   # Android era mods with assets at the top (SPS)
if not os.path.exists(sheet_path): sheet_path = LP(MOD + 'android/assets/items.png')   # libGDX era mods with a flat android module (Moonshine)
src = Image.open(sheet_path).convert('RGBA')
# second sheets, film_X = new TextureFilm( Assets.Sprites.ITEMS_X ...) with constant X the first cell (Too Cruel PD)
EXTRA = []
for base, suffix in re.findall(r'film_(\w+)\s*=\s*new\s+TextureFilm\(\s*Assets\.Sprites\.ITEMS_(\w+)', ms):
    p2 = os.path.join(os.path.dirname(sheet_path), 'items_' + suffix.lower() + '.png')
    if base in defs and os.path.exists(p2): EXTRA.append((value(base), Image.open(p2).convert('RGBA')))
EXTRA.sort(key=lambda e: -e[0])
# a sheet with no WIDTH constant and plain ROWn + k numbers (SPS is 20 cells wide) gets its width from the picture
if not _w and 'xy(' not in body: MW = src.width // 16
dstp = ROOT + 'core/src/main/assets/sprites/items.png'
dst = Image.open(dstp).convert('RGBA')
p = ROOT + PK + 'sprites/ItemSpriteSheet.java'
s = io.open(p, encoding='utf-8', newline='').read()
nl = '\r\n' if '\r\n' in s else '\n'
s = s.replace('\r\n', '\n')

def free_cell():
    global dst
    while True:
        for r in mod_rows(dst.height):
            for c in range(16):
                if dst.crop((c * 16, r * 16, c * 16 + 16, r * 16 + 16)).getbbox() is None:
                    if r * 16 + 16 > dst.height:   # a fixed row range can lie below the sheet
                        grown = Image.new('RGBA', (dst.width, r * 16 + 16), (0, 0, 0, 0))
                        grown.paste(dst, (0, 0))
                        dst = grown
                    return c, r
        # nothing free, add eight rows (128 px) at the bottom and look again
        grown = Image.new('RGBA', (dst.width, dst.height + 128), (0, 0, 0, 0))
        grown.paste(dst, (0, 0))
        dst = grown
        print('item sheet grown to', dst.height, 'px high')

consts = ''; rects = ''
for spec in NAMES:
    # NAME=OTHER copies the mod's NAME under the constant OTHER here (when we already own a constant of that name)
    mod_name, _, alias = spec.partition('=')
    name = alias or mod_name
    if re.search(r'int ' + name + r'\s*=', s):
        print('already there', name); continue
    if mod_name not in defs:
        print('NOT IN MOD', mod_name); continue
    i = value(mod_name)
    sheet = src
    for base, img in EXTRA:
        if i >= base:
            i -= base; sheet = img; break
    if i >= HALF:
        j = i - HALF
        x, y = (j % (MW * 2)) * 8, (j // (MW * 2)) * 16
        tile = Image.new('RGBA', (16, 16)); tile.paste(sheet.crop((x, y, x + 8, y + 16)), (0, 0))
    else:
        x, y = (i % MW) * 16, (i // MW) * 16
        tile = sheet.crop((x, y, x + 16, y + 16))
    bb = tile.getbbox()
    if not bb:
        print('EMPTY CELL', name); continue
    c, r = free_cell()
    dst.paste(tile, (c * 16, r * 16))
    consts += '	public static final int %s = xy(%d, %d);\n' % (name, c + 1, r + 1)
    rects += '		assignItemRect(%s, %d, %d);\n' % (name, bb[2], bb[3])
    print('added', name, 'at column', c + 1, 'row', r + 1)
if consts:
    dst.save(dstp)
    a = '	public static final int WOODEN_BOOMERANG = MOD_ITEMS+1;\n'
    assert a in s
    anchor = os.environ.get('ITEM_ANCHOR')   # a constant name, the block goes before its line so parallel merges do not touch
    if anchor:
        ca = '	public static final int %s = ' % anchor
        assert ca in s, anchor
        s = s.replace(ca, consts + ca, 1)
    else:
        s = s.replace(a, a + consts, 1)
    # TX_HEIGHT must equal the sheet height or every picture is stretched
    s = re.sub(r'(int TX_HEIGHT = )\d+;', lambda m: m.group(1) + '%d;' % dst.height, s, count=1)
    a = '		assignItemRect(WOODEN_BOOMERANG, 12, 12);\n'
    assert a in s
    if anchor:
        ra = '		assignItemRect(%s, ' % anchor
        assert ra in s, anchor
        s = s.replace(ra, rects + ra, 1)
    else:
        s = s.replace(a, a + rects, 1)
    io.open(p, 'w', encoding='utf-8', newline='').write(s.replace('\n', nl))
