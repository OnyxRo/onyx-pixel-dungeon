# Deep Pixel Dungeon, old art for redrawing

Deep Pixel Dungeon walks floors 1 to 7 in a Forest, 8 to 10 in the Prison, 11 to 15 in the Caves, 16 to 20 in the City and 22 to 25 in the Halls. Its level classes are under core/src/main/java/com/mochi/deeppixeldungeon/levels.

Cell size in these sheets is 16 x 16 pixels. A tile sheet is 16 cells across. Cells are numbered 0 upwards, left to right, then down, and the numbered copies in upscaled\ show those numbers. The meaning of each old cell is in target-layout\LAYOUT.md under Old layout to new layout.

Water sheets (water0 and so on) are separate small seamless pictures, not part of the tile sheet. This game keeps the same idea, its water0 to water4 are 32 x 32 (the water sheets here are the same size). Redraw each one at 32 x 32.

## Sheets in this folder

| File | Size | Used for in the mod |
| --- | --- | --- |
| tiles0.png | 256 x 64 | Sewers stage (SewerLevel, also part of the prison boss floor) |
| tiles1.png | 256 x 64 | Prison stage (PrisonLevel on floors 8 and 9, SewerBossLevel) |
| tiles2.png | 256 x 64 | Caves stage (CavesLevel floors 11 to 14, CavesBossLevel, DeadEndLevel) |
| tiles3.png | 256 x 64 | City stage (CityLevel floors 16 to 19, CityBossLevel, last shop) |
| tiles4.png | 256 x 64 | Halls stage (HallsLevel floors 22 to 24, HallsBossLevel, LastLevel) |
| tiles5.png | 256 x 64 | Caves Annex, an extra branch of the caves (CavesAnnex) |
| tiles7.png | 256 x 64 | Gnoll area (GnollLevel, GnollBossLevel) |
| tiles8.png | 256 x 64 | Forest, the opening stage on floors 1 to 7 (ForestLevel, ForestBossLevel) |
| water0.png | 32 x 32 | Water for sewers, forest and gnoll area |
| water1.png | 32 x 32 | Water for prison |
| water2.png | 32 x 32 | Water for caves |
| water3.png | 32 x 32 | Water for city |
| water4.png | 32 x 32 | Water for halls, caves annex, forest boss, gnoll boss and dead end |
| terrain_features.png | 256 x 128 | Overlay sheet for raised decoration pieces (high grass and similar), see note below |
| prison_exit.png | 256 x 256 | Custom large tile for the prison exit room |
| prison_quests.png | 128 x 64 | Custom tiles for prison quest rooms |
| weak_floor.png | 128 x 16 | Custom tiles for the weak floor trap room |

## Note on terrain_features and custom tiles

terrain_features is an overlay sheet and the files under custom_tiles are one off art for special rooms. They are low priority. Redraw the tiles sheets and the water sheets first.

## Upscaled folder

upscaled\ holds _x4 or _x8 copies made with nearest neighbour scaling so you can see the pixels, and _numbered copies with the cell number drawn in each cell.
