# Unleashed Pixel Dungeon, old art for redrawing

Unleashed PD shares its code and its sheets with Goblins PD (same author tree), with the same stage order. Its level classes are under unleashed/src/main/java/com/shatteredpixel/pixeldungeonunleashed/levels.

Cell size in these sheets is 16 x 16 pixels. A tile sheet is 16 cells across. Cells are numbered 0 upwards, left to right, then down, and the numbered copies in upscaled\ show those numbers. The meaning of each old cell is in target-layout\LAYOUT.md under Old layout to new layout.

Water sheets (water0 and so on) are separate small seamless pictures, not part of the tile sheet. This game keeps the same idea, its water0 to water4 are 32 x 32 (the water sheets here are the same size). Redraw each one at 32 x 32.

## Sheets in this folder

| File | Size | Used for in the mod |
| --- | --- | --- |
| tiles0.png | 256 x 64 | Sewers stage (SewerLevel, SewerBossLevel, OpenLevel) |
| tiles1.png | 256 x 64 | Prison stage (PrisonLevel, PrisonBossLevel) |
| tiles2.png | 256 x 64 | Caves stage (CavesLevel, CavesBossLevel, DeadEndLevel) |
| tiles3.png | 256 x 64 | City stage (CityLevel, CityBossLevel, LastShopLevel) |
| tiles4.png | 256 x 64 | Frozen stage (FrozenLevel on floor 1 in late December, FrozenBossLevel) |
| tiles5.png | 256 x 64 | Halls stage (HallsLevel, HallsBossLevel, LastLevel) |
| water0.png | 32 x 32 | Water for sewers |
| water1.png | 32 x 32 | Water for prison |
| water2.png | 32 x 32 | Water for caves |
| water3.png | 32 x 32 | Water for city |
| water4.png | 32 x 32 | Water for the frozen stage |
| water5.png | 32 x 32 | Water for halls and the dead end |

## Upscaled folder

upscaled\ holds _x4 or _x8 copies made with nearest neighbour scaling so you can see the pixels, and _numbered copies with the cell number drawn in each cell.
