# SPecial Surprise Pixel Dungeon, old art for redrawing

SPS PD is the biggest of the five. Its level classes are under sps/java/com/hmdzl/spspd/levels. The first five sheets are the usual stages and the others are for side and challenge floors.

Cell size in these sheets is 16 x 16 pixels. A tile sheet is 16 cells across. Cells are numbered 0 upwards, left to right, then down, and the numbered copies in upscaled\ show those numbers. The meaning of each old cell is in target-layout\LAYOUT.md under Old layout to new layout.

Water sheets (water0 and so on) are separate small seamless pictures, not part of the tile sheet. This game keeps the same idea, its water0 to water4 are 32 x 32 (the water sheets here are the same size). Redraw each one at 32 x 32.

## Sheets in this folder

| File | Size | Used for in the mod |
| --- | --- | --- |
| tiles0.png | 256 x 64 | Sewers stage (SewerLevel, SewerBossLevel) |
| tiles1.png | 256 x 64 | Prison stage (PrisonLevel, PrisonBossLevel, PrisonChallengeLevel, FishingBossLevel) |
| tiles2.png | 256 x 64 | Caves stage (CavesLevel, CavesBossLevel, InfestBossLevel, DeadEndLevel) |
| tiles3.png | 256 x 64 | City stage (CityLevel, CityBossLevel) |
| tiles4.png | 256 x 64 | Halls stage (HallsLevel, HallsBossLevel, LastLevel) |
| tiles5.png | 256 x 80 | Puzzle sheet, 256 x 80 so it has a fifth row (Sokoban levels, DragonCaveLevel, LearnLevel, RoomOfZotLevel, MinesBossLevel, NewRoomLevel) |
| tiles_beach.png | 256 x 64 | Beach (CaveChallengeLevel, CrabBossLevel) |
| tiles_forest.png | 256 x 64 | Forest (FieldBossLevel, SewerChallengeLevel) |
| tiles_honey.png | 256 x 64 | Honey and pot world (PotLevel) |
| tiles_magic_cave.png | 256 x 64 | Magic cave (BossRushLevel, ChaosLevel) |
| tiles_skeleton.png | 256 x 64 | Skeleton boss arena (SkeletonBossLevel) |
| tiles_snow.png | 256 x 64 | Snow town (IceChallengeLevel) |
| tiles_sp.png | 256 x 64 | Spring festival (BetweenLevel, SpringFestivalLevel) |
| tiles_town.png | 256 x 64 | Town (SafeLevel, ShadowEaterLevel) |
| tiles_vault.png | 256 x 64 | Vault (CityChallengeLevel) |
| water0.png | 32 x 32 | Water for sewers and forest |
| water1.png | 32 x 32 | Water for prison, beach and puzzle floors |
| water2.png | 32 x 32 | Water for caves |
| water3.png | 32 x 32 | Water for city, magic cave |
| water4.png | 32 x 32 | Water for halls |
| water5.png | 32 x 32 | Water for the honey world |
| water6.png | 32 x 32 | Water for the snow town |
| weak_floor.png | 128 x 16 | Custom tiles for the weak floor trap room |

## Note on terrain_features and custom tiles

terrain_features is an overlay sheet and the files under custom_tiles are one off art for special rooms. They are low priority. Redraw the tiles sheets and the water sheets first.

## Upscaled folder

upscaled\ holds _x4 or _x8 copies made with nearest neighbour scaling so you can see the pixels, and _numbered copies with the cell number drawn in each cell.
