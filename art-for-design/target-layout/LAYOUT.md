# Target tile layout, 256 x 256

Every Onyx's Pixel Dungeon stage sheet (tiles_sewers.png, tiles_prison.png, tiles_caves.png, tiles_city.png, tiles_halls.png and the ported worlds) is a PNG of exactly 256 x 256 pixels. It holds 16 columns by 16 rows of cells, and each cell is 16 x 16 pixels. Cells are numbered from 0, left to right and then down, so cell 17 is column 2 of row 2. The file tiles_layout_annotated.png shows the sheet with every number and colored groups.

This game draws two layers. The lower layer is a flat top down picture of the floor, with a raised 3/4 view for walls, doors and tall decorations. Walls are cut from a block of stitched variants, so one wall needs many cells. Cells with no number in the tables below are unused and stay transparent.

## Regions of the sheet

| Cells | Rows | What they hold |
| --- | --- | --- |
| 0 to 12 | row 1 | Floor, floor decoration, grass, embers, special floor, mine floor and their alternates. Alternates are picked at random per tile so the floor does not look flat. |
| 16 to 22 | row 2, left half | Entrance stairs, exit stairs, wells, pedestal, special entrance. |
| 24 to 28 | row 2, right half | Chasm and the four chasm edge pieces that are drawn under a floor, special floor, wall or water tile above the pit. |
| 32 to 47 | row 3 | Water with ground stitching. Sixteen variants, the number is 32 plus a bit mask, +1 ground above, +2 ground to the right, +4 ground below, +8 ground to the left. Cell 32 is open water, cell 47 is a water tile with ground on all four sides. |
| 48 to 63 | row 4 | Flat walls, wall decoration, bookshelves, alternates, doors, locked exits. |
| 64 to 79 | row 5 | Flat decorations such as the alchemy pot, barricade, high grass, statue, region decoration and mine rocks. |
| 80 to 111 | rows 6 and 7 | Raised walls. Eight groups of four, each group is the same wall with a different open right and left edge (+1 open right, +2 open left). |
| 112 to 119 | row 8, left half | Raised doors (closed, open, locked, crystal) and the floor drawn on a doorway. |
| 120 to 143 | row 8 right half and row 9 | Raised decorations, in the same order as the flat decorations. |
| 144 to 191 | rows 10 to 12 | Internal walls, the top layer of walls. Three groups of 16, each is a wall corner mask (+1 open right, +2 open below right, +4 open below left, +8 open left). Groups are plain, decorated and wooden. |
| 192 to 223 | rows 13 and 14 | Wall overhangs and the sideways doors, in groups of four (+1 open down right, +2 open down left). |
| 224 to 231 | row 15, left half | Door overhangs. |
| 232 to 255 | row 15 right half and row 16 | Decoration overhangs. |

## Old layout to new layout

The five old mods use the older 16 by 4 layout (64 cells, 16 px each, one row of cells is one 256 pixel strip). Their cell numbers run 0 to 63. Here is where each old cell belongs in the new sheet.

| Old cell | Old meaning | New cell |
| --- | --- | --- |
| 0 | Chasm | 24 |
| 1 | Floor | 0 |
| 2 | Grass | 2 |
| 3 | Empty well | 19 |
| 4 | Wall | 48 flat wall, and also the art for the raised wall cells 80 to 83 and the internal wall cells 144 to 159 |
| 5 | Door | 56, also 112 and 224 |
| 6 | Open door | 57, also 113 and 225 |
| 7 | Entrance stairs | 16 |
| 8 | Exit stairs | 17 |
| 9 | Embers | 3 |
| 10 | Locked door | 58, also 114 |
| 11 | Pedestal | 20 |
| 12 | Wall decoration | 49, also 84 to 87 and 160 to 175 |
| 13 | Barricade | 65, also 121 and 233 |
| 14 | Special floor | 4 (also used where the old game had a sign) |
| 15 | High grass | 66, also 122 and 234 |
| 16 | Floor decoration | 1 |
| 17 | Locked exit | 61 |
| 18 | Unlocked exit | 60 |
| 19 | Sign | 4 (this game shows no sign art) |
| 20 | Well | 18 |
| 21 | Statue | 72, also 128 and 240 |
| 22 | Special statue | 73, also 129 and 241 |
| 23 | Bookshelf | 50, also 92 to 95 and 176 to 191 |
| 24 | Alchemy pot | 64, also 120 and 232 |
| 32 | Chasm edge under floor | 25 |
| 33 | Chasm edge under special floor | 26 |
| 34 | Chasm edge under wall | 27 |
| 35 | Chasm edge under water | 28 |
| 38 | Floor, alternate | 6 |
| 39 | Grass, alternate | 8 |
| 40 | Wall, alternate | 52, also 96 to 99 |
| 41 | Embers, alternate | 9 |
| 42 | Wall decoration, alternate | 53, also 100 to 103 |
| 43 | Special floor, alternate | 10 |
| 44 | High grass, alternate | 69, also 125 and 237 |
| 45 | Floor decoration, alternate | 7 |
| 46 | Bookshelf, alternate | 54, also 108 to 111 |
| 47 | Rare floor, alternate | 12 |
| 48 to 63 | Water with ground stitching | 47 down to 32, reversed. New cell = 32 + (63 minus old cell). Old 63 is open water and becomes 32. Old 48 has ground on all four sides and becomes 47. |

Cells 25 to 31, 36 and 37 of an old sheet are normally unused (Pixel Spacebase puts a breaker and a healing tank in 25 and 27).

Cells in the new sheet with no old source (furrowed grass, region decorations, crystal doors, mine rocks, special entrance, the alternates of the rare floor, and most of the raised, internal wall and overhang blocks) must be drawn new, in the style of the old art. For the wall blocks, take the old wall cell as the wall face, draw its top edge for the raised and internal cells, and use the same bricks, color and shading. The Shattered sheets in this folder show exactly how each block is built, so copy their structure and recolor it to the mod.

## Every named cell

| Cell | Column | Row | Holds |
| --- | --- | --- | --- |
| 0 | 1 | 1 | Floor |
| 1 | 2 | 1 | Floor decoration |
| 2 | 3 | 1 | Grass |
| 3 | 4 | 1 | Embers |
| 4 | 5 | 1 | Special floor (also used for signs) |
| 5 | 6 | 1 | Mine floor, heavy decoration |
| 6 | 7 | 1 | Floor, alternate 1 (shown on half the floor tiles) |
| 7 | 8 | 1 | Floor decoration, alternate |
| 8 | 9 | 1 | Grass, alternate |
| 9 | 10 | 1 | Embers, alternate |
| 10 | 11 | 1 | Special floor, alternate |
| 11 | 12 | 1 | Mine floor heavy, alternate |
| 12 | 13 | 1 | Floor, alternate 2 (rare, about 5 percent) |
| 16 | 1 | 2 | Entrance stairs |
| 17 | 2 | 2 | Exit stairs |
| 18 | 3 | 2 | Well (full) |
| 19 | 4 | 2 | Well (empty) |
| 20 | 5 | 2 | Pedestal |
| 22 | 7 | 2 | Entrance, special |
| 24 | 9 | 2 | Chasm (pure pit) |
| 25 | 10 | 2 | Chasm edge under floor |
| 26 | 11 | 2 | Chasm edge under special floor |
| 27 | 12 | 2 | Chasm edge under wall |
| 28 | 13 | 2 | Chasm edge under water |
| 32 | 1 | 3 | Water, ground on sides none (open water) |
| 33 | 2 | 3 | Water, ground on sides T |
| 34 | 3 | 3 | Water, ground on sides R |
| 35 | 4 | 3 | Water, ground on sides TR |
| 36 | 5 | 3 | Water, ground on sides B |
| 37 | 6 | 3 | Water, ground on sides TB |
| 38 | 7 | 3 | Water, ground on sides RB |
| 39 | 8 | 3 | Water, ground on sides TRB |
| 40 | 9 | 3 | Water, ground on sides L |
| 41 | 10 | 3 | Water, ground on sides TL |
| 42 | 11 | 3 | Water, ground on sides RL |
| 43 | 12 | 3 | Water, ground on sides TRL |
| 44 | 13 | 3 | Water, ground on sides BL |
| 45 | 14 | 3 | Water, ground on sides TBL |
| 46 | 15 | 3 | Water, ground on sides RBL |
| 47 | 16 | 3 | Water, ground on sides LL |
| 48 | 1 | 4 | Flat wall |
| 49 | 2 | 4 | Flat wall decoration |
| 50 | 3 | 4 | Flat bookshelf |
| 52 | 5 | 4 | Flat wall, alternate |
| 53 | 6 | 4 | Flat wall decoration, alternate |
| 54 | 7 | 4 | Flat bookshelf, alternate |
| 56 | 9 | 4 | Flat door closed |
| 57 | 10 | 4 | Flat door open |
| 58 | 11 | 4 | Flat door locked |
| 59 | 12 | 4 | Flat door crystal |
| 60 | 13 | 4 | Unlocked exit (flat) |
| 61 | 14 | 4 | Locked exit (flat) |
| 64 | 1 | 5 | Alchemy pot (flat) |
| 65 | 2 | 5 | Barricade (flat) |
| 66 | 3 | 5 | High grass (flat) |
| 67 | 4 | 5 | Furrowed grass (flat) |
| 69 | 6 | 5 | High grass, alternate (flat) |
| 70 | 7 | 5 | Furrowed grass, alternate (flat) |
| 72 | 9 | 5 | Statue (flat) |
| 73 | 10 | 5 | Special statue (flat) |
| 74 | 11 | 5 | Region decoration (flat) |
| 75 | 12 | 5 | Region decoration, alternate (flat) |
| 76 | 13 | 5 | Mine crystal / boulder (flat) |
| 77 | 14 | 5 | Mine crystal / boulder alt 1 (flat) |
| 78 | 15 | 5 | Mine crystal / boulder alt 2 (flat) |
| 80 | 1 | 6 | Raised wall, both sides closed |
| 81 | 2 | 6 | Raised wall, open to the right |
| 82 | 3 | 6 | Raised wall, open to the left |
| 83 | 4 | 6 | Raised wall, open both sides |
| 84 | 5 | 6 | Raised wall decoration, both sides closed |
| 85 | 6 | 6 | Raised wall decoration, open to the right |
| 86 | 7 | 6 | Raised wall decoration, open to the left |
| 87 | 8 | 6 | Raised wall decoration, open both sides |
| 88 | 9 | 6 | Raised wall behind a doorway, both sides closed |
| 89 | 10 | 6 | Raised wall behind a doorway, open to the right |
| 90 | 11 | 6 | Raised wall behind a doorway, open to the left |
| 91 | 12 | 6 | Raised wall behind a doorway, open both sides |
| 92 | 13 | 6 | Raised bookshelf, both sides closed |
| 93 | 14 | 6 | Raised bookshelf, open to the right |
| 94 | 15 | 6 | Raised bookshelf, open to the left |
| 95 | 16 | 6 | Raised bookshelf, open both sides |
| 96 | 1 | 7 | Raised wall, alternate, both sides closed |
| 97 | 2 | 7 | Raised wall, alternate, open to the right |
| 98 | 3 | 7 | Raised wall, alternate, open to the left |
| 99 | 4 | 7 | Raised wall, alternate, open both sides |
| 100 | 5 | 7 | Raised wall decoration, alternate, both sides closed |
| 101 | 6 | 7 | Raised wall decoration, alternate, open to the right |
| 102 | 7 | 7 | Raised wall decoration, alternate, open to the left |
| 103 | 8 | 7 | Raised wall decoration, alternate, open both sides |
| 108 | 13 | 7 | Raised bookshelf, alternate, both sides closed |
| 109 | 14 | 7 | Raised bookshelf, alternate, open to the right |
| 110 | 15 | 7 | Raised bookshelf, alternate, open to the left |
| 111 | 16 | 7 | Raised bookshelf, alternate, open both sides |
| 112 | 1 | 8 | Raised door closed |
| 113 | 2 | 8 | Raised door open |
| 114 | 3 | 8 | Raised door locked |
| 115 | 4 | 8 | Raised door crystal |
| 116 | 5 | 8 | Floor shown on a top or bottom doorway |
| 120 | 9 | 8 | Raised alchemy pot |
| 121 | 10 | 8 | Raised barricade |
| 122 | 11 | 8 | Raised high grass |
| 123 | 12 | 8 | Raised furrowed grass |
| 125 | 14 | 8 | Raised high grass, alternate |
| 126 | 15 | 8 | Raised furrowed grass, alternate |
| 128 | 1 | 9 | Raised statue |
| 129 | 2 | 9 | Raised special statue |
| 130 | 3 | 9 | Raised region decoration |
| 131 | 4 | 9 | Raised region decoration, alternate |
| 132 | 5 | 9 | Raised mine crystal blue 1 / boulder |
| 133 | 6 | 9 | Raised mine crystal blue 2 / boulder alt |
| 134 | 7 | 9 | Raised mine crystal green 1 / boulder alt 2 |
| 135 | 8 | 9 | Raised mine crystal green 2 |
| 136 | 9 | 9 | Raised mine crystal red 1 |
| 137 | 10 | 9 | Raised mine crystal red 2 |
| 144 | 1 | 10 | Internal wall (top layer), open nowhere (solid) |
| 145 | 2 | 10 | Internal wall (top layer), open right |
| 146 | 3 | 10 | Internal wall (top layer), open below right |
| 147 | 4 | 10 | Internal wall (top layer), open right, below right |
| 148 | 5 | 10 | Internal wall (top layer), open below left |
| 149 | 6 | 10 | Internal wall (top layer), open right, below left |
| 150 | 7 | 10 | Internal wall (top layer), open below right, below left |
| 151 | 8 | 10 | Internal wall (top layer), open right, below right, below left |
| 152 | 9 | 10 | Internal wall (top layer), open left |
| 153 | 10 | 10 | Internal wall (top layer), open right, left |
| 154 | 11 | 10 | Internal wall (top layer), open below right, left |
| 155 | 12 | 10 | Internal wall (top layer), open right, below right, left |
| 156 | 13 | 10 | Internal wall (top layer), open below left, left |
| 157 | 14 | 10 | Internal wall (top layer), open right, below left, left |
| 158 | 15 | 10 | Internal wall (top layer), open below right, below left, left |
| 159 | 16 | 10 | Internal wall (top layer), open right, below right, below left, left |
| 160 | 1 | 11 | Internal wall decoration (top layer), open nowhere (solid) |
| 161 | 2 | 11 | Internal wall decoration (top layer), open right |
| 162 | 3 | 11 | Internal wall decoration (top layer), open below right |
| 163 | 4 | 11 | Internal wall decoration (top layer), open right, below right |
| 164 | 5 | 11 | Internal wall decoration (top layer), open below left |
| 165 | 6 | 11 | Internal wall decoration (top layer), open right, below left |
| 166 | 7 | 11 | Internal wall decoration (top layer), open below right, below left |
| 167 | 8 | 11 | Internal wall decoration (top layer), open right, below right, below left |
| 168 | 9 | 11 | Internal wall decoration (top layer), open left |
| 169 | 10 | 11 | Internal wall decoration (top layer), open right, left |
| 170 | 11 | 11 | Internal wall decoration (top layer), open below right, left |
| 171 | 12 | 11 | Internal wall decoration (top layer), open right, below right, left |
| 172 | 13 | 11 | Internal wall decoration (top layer), open below left, left |
| 173 | 14 | 11 | Internal wall decoration (top layer), open right, below left, left |
| 174 | 15 | 11 | Internal wall decoration (top layer), open below right, below left, left |
| 175 | 16 | 11 | Internal wall decoration (top layer), open right, below right, below left, left |
| 176 | 1 | 12 | Internal wooden wall for bookshelves, open nowhere (solid) |
| 177 | 2 | 12 | Internal wooden wall for bookshelves, open right |
| 178 | 3 | 12 | Internal wooden wall for bookshelves, open below right |
| 179 | 4 | 12 | Internal wooden wall for bookshelves, open right, below right |
| 180 | 5 | 12 | Internal wooden wall for bookshelves, open below left |
| 181 | 6 | 12 | Internal wooden wall for bookshelves, open right, below left |
| 182 | 7 | 12 | Internal wooden wall for bookshelves, open below right, below left |
| 183 | 8 | 12 | Internal wooden wall for bookshelves, open right, below right, below left |
| 184 | 9 | 12 | Internal wooden wall for bookshelves, open left |
| 185 | 10 | 12 | Internal wooden wall for bookshelves, open right, left |
| 186 | 11 | 12 | Internal wooden wall for bookshelves, open below right, left |
| 187 | 12 | 12 | Internal wooden wall for bookshelves, open right, below right, left |
| 188 | 13 | 12 | Internal wooden wall for bookshelves, open below left, left |
| 189 | 14 | 12 | Internal wooden wall for bookshelves, open right, below left, left |
| 190 | 15 | 12 | Internal wooden wall for bookshelves, open below right, below left, left |
| 191 | 16 | 12 | Internal wooden wall for bookshelves, open right, below right, below left, left |
| 192 | 1 | 13 | Wall overhang, closed both |
| 193 | 2 | 13 | Wall overhang, open down-right |
| 194 | 3 | 13 | Wall overhang, open down-left |
| 195 | 4 | 13 | Wall overhang, open both |
| 196 | 5 | 13 | Wall overhang decoration, closed both |
| 197 | 6 | 13 | Wall overhang decoration, open down-right |
| 198 | 7 | 13 | Wall overhang decoration, open down-left |
| 199 | 8 | 13 | Wall overhang decoration, open both |
| 200 | 9 | 13 | Wall overhang wooden, closed both |
| 201 | 10 | 13 | Wall overhang wooden, open down-right |
| 202 | 11 | 13 | Wall overhang wooden, open down-left |
| 203 | 12 | 13 | Wall overhang wooden, open both |
| 208 | 1 | 14 | Sideways door overhang, open, closed both |
| 209 | 2 | 14 | Sideways door overhang, open, open down-right |
| 210 | 3 | 14 | Sideways door overhang, open, open down-left |
| 211 | 4 | 14 | Sideways door overhang, open, open both |
| 212 | 5 | 14 | Sideways door overhang, closed, closed both |
| 213 | 6 | 14 | Sideways door overhang, closed, open down-right |
| 214 | 7 | 14 | Sideways door overhang, closed, open down-left |
| 215 | 8 | 14 | Sideways door overhang, closed, open both |
| 216 | 9 | 14 | Sideways door overhang, locked, closed both |
| 217 | 10 | 14 | Sideways door overhang, locked, open down-right |
| 218 | 11 | 14 | Sideways door overhang, locked, open down-left |
| 219 | 12 | 14 | Sideways door overhang, locked, open both |
| 220 | 13 | 14 | Sideways door overhang, crystal, closed both |
| 221 | 14 | 14 | Sideways door overhang, crystal, open down-right |
| 222 | 15 | 14 | Sideways door overhang, crystal, open down-left |
| 223 | 16 | 14 | Sideways door overhang, crystal, open both |
| 224 | 1 | 15 | Door overhang closed |
| 225 | 2 | 15 | Door overhang open |
| 226 | 3 | 15 | Door overhang crystal |
| 227 | 4 | 15 | Door sideways |
| 228 | 5 | 15 | Door sideways locked |
| 229 | 6 | 15 | Door sideways crystal |
| 230 | 7 | 15 | Exit underhang |
| 232 | 9 | 15 | Alchemy pot overhang |
| 233 | 10 | 15 | Barricade overhang |
| 234 | 11 | 15 | High grass overhang |
| 235 | 12 | 15 | Furrowed grass overhang |
| 237 | 14 | 15 | High grass overhang, alternate |
| 238 | 15 | 15 | Furrowed overhang, alternate |
| 240 | 1 | 16 | Statue overhang |
| 241 | 2 | 16 | Special statue overhang |
| 242 | 3 | 16 | Region decoration overhang |
| 243 | 4 | 16 | Region decoration overhang, alternate |
| 244 | 5 | 16 | Mine crystal blue overhang / boulder |
| 245 | 6 | 16 | Mine crystal green overhang / boulder alt |
| 246 | 7 | 16 | Mine crystal red overhang / boulder alt 2 |
