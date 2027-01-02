# Pixel Spacebase, old art for redrawing

Pixel Spacebase is a sci fi space station. Its art is drawn at 4x, so a cell is 64 x 64 pixels instead of 16 x 16 and a tile sheet is 1024 pixels wide, still 16 cells across. Its level classes are under spacebase/core/src/main/java/com/wafitz/pixelspacebase/levels.

Cell size in these sheets is 64 x 64 pixels. A tile sheet is 16 cells across. Cells are numbered 0 upwards, left to right, then down, and the numbered copies in upscaled\ show those numbers. The meaning of each old cell is in target-layout\LAYOUT.md under Old layout to new layout.

Water sheets (water0 and so on) are separate small seamless pictures, not part of the tile sheet. This game keeps the same idea, its water0 to water4 are 32 x 32 (the water sheets here are 128 x 128 and need to shrink to 32 x 32). Redraw each one at 32 x 32.

## Sheets in this folder

| File | Size | Used for in the mod |
| --- | --- | --- |
| tiles0.png | 1024 x 256 | Maintenance deck (MaintenanceLevel, MaintenanceBossLevel) |
| tiles1.png | 1024 x 256 | Security Block (SecurityBlockLevel, SecurityBossLevel) |
| tiles2.png | 1024 x 256 | Engineering (EngineeringLevel, EngineeringBossLevel, DeadEndLevel) |
| tiles3.png | 1024 x 512 | Habitation Ring, 1024 x 512 so it has 8 rows (HabitationRingLevel, LastWorkshopLevel). The extra rows are special decoration pieces. |
| tiles4.png | 1024 x 256 | Containment Deck (DeepContainmentDeckLevel, DeepContainmentCoreLevel, LastLevel) |
| tiles_security_arena.png | 1024 x 256 | Tiles swapped in during the Security boss fight arena phase (SecurityBossLevel) |
| tiles_decorators.png | 1024 x 256 | Decoration sheet, no level class names it directly |
| holodeck_tiles_active.png | 1024 x 256 | Holodeck boss floor, powered up (HolodeckBossLevel) |
| holodeck_tiles_powered_down.png | 1024 x 512 | Holodeck boss floor, powered down, 1024 x 512 (HolodeckBossLevel) |
| terrain_features.png | 1024 x 512 | Overlay sheet for raised decoration pieces, see note below |
| terrain_features_old.png | 1024 x 512 | Older version of the overlay sheet |
| water0.png | 128 x 128 | Water for Maintenance |
| water1.png | 128 x 128 | Water for Security Block |
| water2.png | 128 x 128 | Water for Engineering |
| water3.png | 128 x 128 | Water for Habitation Ring and the Holodeck |
| water4.png | 128 x 128 | Water for Containment Deck and the dead end |
| water_thing.png | 1024 x 64 | Strip of extra water pictures, 1024 x 64 |
| alien_planet_tiles.png | 1024 x 256 | Custom tiles for the alien planet area |
| holodeck_grid.png | 192 x 192 | Custom holodeck grid pieces |
| holodeck_halls.png | 192 x 192 | Custom holodeck hall pieces |
| security_exit.png | 1024 x 1024 | Custom large tile for the security exit |
| security_quests.png | 512 x 256 | Custom tiles for the security quest rooms |
| weak_floor.png | 512 x 64 | Custom tiles for the weak floor trap room |

## Scale

Every cell in this mod is 64 x 64 pixels. A 1024 x 256 sheet is 16 cells across and 4 cells down, the same old layout as the others, just 4 times bigger. The final output still has to be 256 x 256 with 16 pixel cells, so shrink the art to a quarter (hand redraw pixel by pixel in the new size, do not just blur it). Sheets that are 1024 wide are not scaled again in upscaled\, they only get a numbered copy. The cell numbers are the same as in the old layout table.

Spacebase moved a few cells compared with the other mods. Entrance is cell 8 and exit is cell 7 (the other mods use 7 and 8). Cell 2 is a lighted vent instead of grass, cell 15 is an off vent in the high grass slot, cell 16 doubles as stabilized plasma, cell 24 is a crafting table, 25 a breaker and 27 a healing tank. Treat these as the closest match in the new layout (vents become grass and high grass cells, the extras have no home in the new sheet and can go in the free cells 5, 11 and 76 to 78).

## Note on terrain_features and custom tiles

terrain_features is an overlay sheet and the files under custom_tiles are one off art for special rooms. They are low priority. Redraw the tiles sheets and the water sheets first.

## Upscaled folder

upscaled\ holds _x4 or _x8 copies made with nearest neighbour scaling so you can see the pixels, and _numbered copies with the cell number drawn in each cell.
