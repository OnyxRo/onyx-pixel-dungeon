# Art for Claude Design

This folder holds old tile art from five mods, ready to hand to Claude Design so it can redraw each sheet into this game's tile layout. The game needs every sheet as a PNG of exactly 256 x 256 pixels with 16 x 16 cells.

## What is in here

| Folder | What it holds |
| --- | --- |
| target-layout | This game's own sheets (sewers, prison, caves, city, halls, water and terrain features), LAYOUT.md that explains every region of the 256 x 256 sheet and the old to new cell mapping, and tiles_layout_annotated.png which shows the grid with numbers and colors. |
| deep | Deep Pixel Dungeon, 8 tile sheets, 5 water sheets, terrain features and 3 custom tile files. |
| goblins | Goblins Pixel Dungeon, 6 tile sheets and 6 water sheets. |
| unleashed | Unleashed Pixel Dungeon, 6 tile sheets and 6 water sheets. |
| sps | SPecial Surprise Pixel Dungeon, 15 tile sheets, 7 water sheets and 1 custom tile file. |
| spacebase | Pixel Spacebase, 4x scale, 8 tile sheets, 5 water sheets, terrain features and custom tiles. |

Each mod folder has its original files with their original names, an upscaled folder (4x or 8x pictures and copies with the cell number drawn on each cell) and a README.md that lists every sheet, its size and where the mod used it.

## What to drop into Claude Design, mod by mod

For any one mod, upload these four things together.

1. The whole target-layout folder.
2. LAYOUT.md (it is in that folder).
3. tiles_layout_annotated.png (also in that folder).
4. The mod's own folder, with its upscaled folder.

Do one mod at a time. Start with a stage sheet such as tiles0 (the sewers) and check the result before asking for the rest. Spacebase is the hardest one because its art is 4 times bigger than ours and has some different cells, so do it last.

## Prompt to paste into Claude Design

Paste this and change the mod name and the sheet name.

```
I am attaching the old tile sheets from the Pixel Dungeon mod MODNAME and the target layout for my game. Please redraw the sheet SHEETNAME into my game's 256 x 256 tile layout.

Read LAYOUT.md first. It says what each cell of the 256 x 256 target sheet holds, and it has a table that maps every old cell number to the new cell number. The folder target-layout has this game's own finished sheets, which show how each block is built, and tiles_layout_annotated.png shows the cell numbers. The old sheet is in the mod's folder, and the numbered copy in its upscaled folder shows the old cell numbers.

What I need

1. Redraw the old sheet cell by cell. Each old cell goes to the new cell that the mapping table in LAYOUT.md gives, 16 x 16 pixels, keeping the art style, palette and pixel look of the mod. Do not smooth or blur. Hard pixels only.
2. Cells that do not exist in the old sheet (the raised walls, internal walls, overhangs, raised decorations, furrowed grass, region decoration, crystal door and so on) must be drawn new in the same style. Build them the way the example sheets in target-layout are built, with the old wall and floor art as the source of the bricks, colors and shading.
3. The 16 water cells in row 3 are the old water pictures with ground stitched on each side. The old sheet counts these the other way round, so the new cell is 32 plus (63 minus the old cell).
4. Give me one PNG that is exactly 256 x 256 pixels, 16 columns by 16 rows of 16 pixel cells, with a transparent background wherever the original is transparent. No border, no grid lines, no numbers and no labels in the final PNG.
5. Name it after the old sheet, for example tiles0_redrawn.png.
6. After the PNG, give me a short table that lists each new cell number, whether it was copied from an old cell (and which one) or drawn new, so I can check it.

For the water sheets (water0 and so on) redraw each one at 32 x 32 pixels, seamless, in the same style.

Do the sheets one at a time and wait for me to say go before starting the next one.
```

For Pixel Spacebase add this line to the prompt. "This mod is drawn at 4x scale, so each cell is 64 x 64 pixels. Redraw it by hand at 16 x 16 pixels, do not just shrink it."

## Getting the finished PNGs back to Claude Code

Save each finished PNG into this folder structure on your computer.

`art-for-design\done\<mod>\`

For example `art-for-design\done\deep\tiles0_redrawn.png`. Use the mod folder name (deep, goblins, unleashed, sps or spacebase). When you are done, tell Claude Code that the art is in art-for-design\done and which mods are ready, and it will wire the sheets into the game as new worlds.

## Size

The folder is about 5 MB.
