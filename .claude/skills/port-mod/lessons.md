# Porting lessons

Everything earlier ports learned, moved out of SKILL.md on 2026-11-12 so agents stop loading all of it on every turn. Do not read this file whole. Search it for the thing in front of you, then read only the matching section:

```
grep -n -i "<word>" .claude/skills/port-mod/lessons.md      # then sed -n <start>,<end>p on that section
```

Good words to search are a compile error's text, a class or tool name (`port-item`, `edit.py`, `renames`, `BossArenaTest`), or a topic (`boss`, `hero class`, `talent`, `sprite`, `sheet`, `Kotlin`, `strings`, `worktree`, `spawn`, `game mode`, `icon`, `shim`).

## Sections

- The rename table and the error summary
- Known drift from older Shattered bases
- Special cases
- Faster editing, triage and shims (added after the four-mod completion run)
- Bosses, levels and special floors (added after the Abyssalnite and Cursed boss ports)
- Added after the Matt Edition, Experienced perks and Rat King finish (2026-10-15)
- Crash hunting and testing efficiently (2026-10-15)
- Added after Ryuse's PD (2026-10-16)
- Added after Transformation PD (2026-10-16)
- Added after Transformation run 3 (2026-10-16)
- Added after Lovecraft PD (2026-10-16)
- Added after Re-ARranged PD (2026-10-18)
- Added after Summoning PD (2026-10-18)
- Added after the Transformation final run (2026-10-18)
- Added after the Tower PD finish (2026-10-22)
- Added after Polished PD (2026-10-22)
- Added after Elektrocheckers PD (2026-10-22)
- Added after Sandbox PD (2026-10-22)
- Added after Community PD (2026-10-22)
- Added after Blue Archive PD (2026-10-22)
- Added after Re Blue Archive PD (2026-10-22)
- Added after DERanged PD (2026-10-22)
- Added after Xun's PD (2026-10-23)
- Added after Magic Ling batch 2 (2026-10-23)
- Added after Magic Ling batch 4, bosses (2026-10-24)
- Added after Magic Ling batch 5 (2026-10-24)
- Added after Magic Ling batch 3 (2026-10-24)
- Added after the Magic Ling finish (2026-10-24)
- Added after the Magic Ling town (2026-10-24)
- Added after Too Cruel PD Trials (2026-10-25)
- Added after the game modes (2026-10-25)
- Added after the six small mods (2026-10-29)
- Added after Music Implant SPD (2026-10-29)
- Added after the tower defense mode (2026-11-01)
- Added after the 2026-11-01 leftovers run
- Added after the SPS finish (2026-11-01)
- Added after the Tower PD leftovers (2026-11-02)
- Added after the Blue Archive finish (2026-11-02)
- Added after the Ryuse and Xun finish (2026-11-02)

## The rename table and the error summary

- `scripts/renames.py` is the one table of fixes for old code (renamed methods, `Assets.SND_X` to `Assets.Sounds.X`, flat `Assets.KUPUA` to `Assets.Sprites.KUPUA`, a mod's own package name to ours, long damage to int, `Dungeon.cycle`, helpers like `TargetedCell.colored`). `port-mob.py`, `port-item.py` and `port-copier.py` run it over every file they copy. Add a row when you fix the same compile error twice. The rows come from errors met so far, they were not mined from Shattered's history.
- Mods whose code lives under another package (Cursed PD is `cursedpixeldungeon`, Rat King 2 is `zrp200.rkpd2`) are found automatically (`renames.mod_package_dir`) and the package name is rewritten. Text kept under `resources/<package>/messages` is found by `port-strings.py`.
- After a failed compile the tools print "ERRORS BY TYPE", at most 14 lines, one per kind with its files. The full compiler output is in `build/compile-errors.log`.
- A ported file that fails to compile is cheaper to fix in place than to delete and port again. Run `python -I scripts/port-copier.py . ~/mod-sources/<key> <key> 6` after each round of hand fixes, it compiles and prints the summary.

## Known drift from older Shattered bases

Mods on Shattered 0.8 and older hit these. The first two are fixed by `port-mob.py` automatically.

| Compile error | Fix |
| --- | --- |
| `attackDelay() ... attempting to assign weaker access privileges` | make it `public float attackDelay()` |
| `throwChar ... required: Char,Ballistica,int,boolean,boolean,Object` | add `, this` as the last argument |
| `add(Buff) in X cannot override add(Buff) in Mob, return type void is not compatible with boolean` | return boolean. An empty override becomes `{ return false; }` |
| `move(int) in X cannot override move(int) in Char, overridden method is final` | override `onMove` style hooks instead, or drop the override and port the effect another way |
| `cannot find symbol class SkeletonKey` and other vanilla classes removed since 0.8 (`WndBag.Mode`, `WndBag.Listener`, `Terrain.SIGN`, `Speck.KIT`) | the mod cannot supply them, stub or remove. Usually a sign the class belongs to a boss level or an item and is not worth porting |
| `Bones.get()` returns a list now | take the first item |
| `BuffIndicator.<Something>` the mod added | use an existing icon that is close |
| `Dungeon.cycle`, `Dungeon.escalatingDepth`, `Dungeon.oofedItems` and other core members the mod added | the monster belongs to that mod's own game mode, skip it (mod-report marks these hard) |
| `damageRoll()` returns long, `EXP = 45000000000L` | an Experienced PD monster built for its giant numbers, skip it |

## Special cases

- **Stats in a table (Reforged).** `GetConstants()` and `Constants.mobs.<name>` mean the monster class has no numbers in it. Run `reforged-stats.py`, write the class by hand on Shattered's `Mob` (`HP`, `defenseSkill`, `EXP`, `maxLvl`, `damageRoll`, `attackSkill`, `drRoll`, `loot`). Reforged's `maxLvl` of -2 is not a level cap, pick one from the depth the monster belongs to. Its combat system (`combat/`) is not ported, so on-hit effects become `attackProc` overrides and ranged attacks keep Shattered's flow, which calls `onAttackComplete()` from the sprite's missile callback.
- **Monsters with no text.** Some mods never wrote strings (nine of Abyssalnite's). `port-mob.py` writes a plain name and a description that says so. Read them in PORTING.md later and write better ones when Onyx asks.
- **Borrowed sprites.** A monster that uses another monster's sprite can crash, because sprites often cast their character (`((Warlock)ch).onZapComplete()`). `MobArenaTest` catches this. Fix it with a small sprite subclass, like `ChronosSkullSprite`.
- **Bosses.** They need their boss level, and `WorldShuffle.bossWorldFor`, `modBossLevel` and `dropProgressionItem` for floors 10 and 20. The Devoted bosses are the model. Leave them for a task of their own.
- **Weapons and items.** `python -I scripts/port-item.py <mod key> Item1 Item2 ...` does for items what `port-mob.py` does for monsters. It copies the classes, fixes drift (long damage, `Dungeon.cycle`, `Dungeon.Float`, `internalTier`, `abilityChargeUse`, `durabilityPerUse`), copies item pictures, closes dependencies (never copying Perks, TreasureBag or GambleBag, add more with `--skip=`), copies strings, writes placeholder text, adds each item to the journal Catalog in the right category (which also puts it in the sandbox item list) and runs the check. It does not add loot table entries. `scripts/check.sh` then runs `ItemArenaTest` on changed items (strings, picture, save and reload, damage at +0 and +3, a hit on a rat, enchantment and glyph procs). `ItemArenaTest --all` covers every catalog item. Known headless limits (emitters on the stub sprite) go in `scripts/test/mob-baseline.txt` as "Class what". Test run on 2026-10-14, Experienced's seven weapons needed two hand fixes after the tool (a loot bag replaced by Gold, one by-hand edit that is now a rule).
- **Shims added for mods.** `Hero.enemy()` returns the enemy being attacked. `TargetedCell.colored(pos, color)` replaces the mod's `new TargetedCell(pos, color)`. `Random` is imported automatically when a copied file uses it.
- **Mod reports.** `mod-report.py` no longer counts a class as new when we have the same class name anywhere (Rat King 2 showed Shattered's own curses as new).
- **Spawning follows the mod (2026-11-01).** Never give monsters depth 1 to 99 to make them spawn. Cursed's and Abyssalnite's were set that way and put 100 damage monsters on floor 2. Spawning comes from `scripts/mod-spawns.py --write`, which copies the mod's own table and lines its regions up with ours (`MOD_STARTS`, `WORLD_TABLES` for levels from regions we lack). Check `python -I scripts/mod-spawns.py -v` and the NOT IN GAME line after a port.

## Faster editing, triage and shims (added after the four-mod completion run)

- **Edit with `scripts/edit.py`, never heredocs or sed.** Write a plain text spec with the Write tool (`@@ file`, then `<<<<` old `====` new `>>>>`), run `python -I scripts/edit.py spec.txt`. It keeps each file's line endings, stops if an old text is missing or appears twice, and needs no backslash escaping. Use `--dry` to test. The shell mangled backslashes (`\1` became a control character) four times in one session, each cost several round trips.
- **Triage before porting.** `mod-report.py --all` now tiers every class, not only monsters. Items and weapons come out as easy, shim or hard, plus a ready `port-item.py` command for the easy batch. Port easy first, in one command. Then write the shim (next point), then the shim tier. Leave hard (bosses, levels) for a live session.
- **One compat shim per mod, written on purpose.** When several errors name the same missing core member (`Dungeon.fireDamage`, `Hero.MP`, `Mob.spawnAt`), add it once to the core class as a small additive field or method with a comment naming the mod, then port again. Do not patch each copied class. Shims already in core, so do not write them again
  - Cursed PD, `Hero.MP`, `MAX_MP`, `magicSkill`, `loseMP`, `increaseMagicSkill` with the `MpRegen` buff, `MeleeWeapon.damageMultiplier`, `Char.isEnemy`, `HPPercent`, `missingHP`, `Mob.spawnAt`, `spawnAround4`, `followHero`, `Hero.ready` made public.
  - Abyssalnite, `Food.clean` and `cureinfc`, reverse lookups only in `ExoticPotion.exoToReg` and `ExoticScroll.exoToReg` for exotic items that have no brewing recipe.
  - Experienced PD, `Dungeon.respawnBoost`, `additionalMobs`, `fireDamage`, `oofedItems`, `LimitedDrops` entries, `Hero.grinding` and `totalExp`, branches `BRANCH_ARENA` and `BRANCH_BLACK` in `Dungeon.newLevel`, `MimicSprite.Black`.
- **Exotic potions and scrolls need an `exoToReg` entry** or `ItemArenaTest` reports "no public constructor". Add the reverse lookup only.
- **`port-skip.txt` is the never copy list.** If `port-copier.py` keeps bringing back a class you deleted, add its name to `scripts/port-skip.txt`. `mod-report.py` marks those classes as skip.
- **The item sheet grows by itself** (`port-itemsprites.py` adds eight rows when full). No manual step.
- **Headless crashes** from a null emitter, sprite or field of view print as `HEADLESS (not counted)` in `MobArenaTest` and no longer fail the run. Use `-Dstrict=true` to see them as failures. Check that the monster really behaves in `arena.sh` when one shows up.
- **Dead code left by renames.** `Dungeon.cycle` becomes `0`, so Experienced code shows `0 > 0` branches. They compile and do nothing. Leave them, a rewrite is not worth the time.

## Bosses, levels and special floors (added after the Abyssalnite and Cursed boss ports)

- **Classes that share a name with Shattered's own** (a mod's CavesBossLevel, King, Yog, Goo, HeroicLeap) are skipped by every other tool, so they never show in mod-report. Use `python -I scripts/port-prefix.py <mod> <Prefix> levels/CavesBossLevel actors/mobs/King ...`. It copies them as `<Prefix>Name`, renames every reference, copies their text under the new key, and closes dependencies. Then register them yourself.
- **Registering a boss floor.** `WorldShuffle.modBossVariants(world, depth)` lists every fight a mod gives for a boss floor, `modBossLevel` picks one by seed. Add the mod to `modBossVariants`. A new mod's boss floors stay sandbox only until `bossPlaytested` lists it, which only Onyx decides after playing them.
- **Levels that are not boss floors** (hubs, challenge floors, arenas) go in `levels/SpecialFloors.java`. They show in the sandbox Floors panel under Special floors, and `SpecialFloors.travel()` moves the hero to one.
- **Old style levels** (mods on Shattered 0.7 and older) set `entrance` and `exit` directly and swap maps with their own `changeMap`. `Level.create` now gives them transitions and `Level.changeMap` exists. Renames handle the rest (`press` to `occupyCell`, `standardRooms`, `nMobs`, `respawnTime`, `Bones.get`, `SkeletonKey` to `WornKey`, `scaleWithDepth`). A level built on `RegularLevel` with rooms is faster to rebuild from this game's own matching boss level, as `CursedSewerBossLevel` was.
- **Always run the boss test after registering a floor.** `scripts/test/BossArenaTest.java` runs in every full `check.sh`. `BOSS_ONLY=Name scripts/check.sh --new` runs one. FAIL lines are real, a hang prints its stack. Check what it prints as WARN, those are fights it could not finish headless, play them in the sandbox. Do not add a walk from entrance to exit as a check, Shattered's own arenas fail it.
- **Sandbox full sight breaks "spawn the boss out of sight" loops.** The rename rule `boss placement out of sight` handles the usual form. Any new loop of that kind needs `&& !Dungeon.seeAll()`.
- **Trial copies.** `port-copier.py` follows references into whole systems (Reforged's combat package came along with the Wyrm). Commit first, read the COPIED list, and add what should never come in to `scripts/port-skip.txt`. Undo a trial by deleting what `git status --short` shows as new.
- **`edit.py` tolerates trailing whitespace** differences when the block is unique, but not different line counts. Prefer several one line edits to one long block when a file's blank lines are unknown.
- **Do not trust a copier result printed after a failed edit step.** Chaining commands with `&&` and then reading a log can show the old log. Read the log's time, or run the steps one at a time.

## Added after the Matt Edition, Experienced perks and Rat King finish (2026-10-15)

- **Sprites are checked by `scripts/check-sprites.py`** (part of every `check.sh`). A sprite that names a frame its picture does not have crashes the game when the monster is made, and no headless test can see it. When a port borrows another sheet, check the frame numbers against the picture size, the OOF Thief used rows the normal thief sheet does not have.
- **`TX_HEIGHT` in `ItemSpriteSheet` must equal the height of `sprites/items.png`.** `port-itemsprites.py` keeps it in step when it grows the sheet. If a sheet is ever grown by hand, change the constant too, or every icon is stretched.
- **Same simple name, different package.** `port-copier.py` and `mod-report.py` skip a mod class when this game has a class with that simple name anywhere. Matt's `levels/IceCavesLevel` was skipped because Combusted has `levels/worlds/IceCavesLevel`. Use `port-prefix.py <mod> <Prefix> levels/IceCavesLevel` and then change every reference by hand. A class that is named in a reference but never copied is the sign of this.
- **Branches.** Branch 2 holds Experienced's arena (floor 28), Matt's Thieves Guild (floors 8 and 9) and Matt's Ice Caves (floors 14 to 18), picked by depth in `Dungeon.newLevel`. Named transitions (`transitionId`, `targetTransitionId`) pair one door with one door, an unnamed lookup prefers unnamed transitions. A door that must work in a mod's own boss level and ours should leave the target id null. `scripts/test/BranchLevelTest.java` builds every transition and its way back, add new branches to it.
- **Perks exist now.** `Hero.perks`, `Perks.Perk`, and the hooks listed in `Perks.java`. `renames.py` no longer strips perk checks from copied Experienced code. A new perk needs its enum entry, its strings under `actors.hero.perks.*`, its hook, and a line in `PerksTest`.
- **The auto desktop update hook rewrites `desktop/build/libs/desktop-*.jar` after each commit.** For a few minutes `arena.sh` and `gallery.sh` fail with `NoClassDefFoundError`. Wait until the jar size stops changing, then run them again.
- **Seeing windows.** `JAVA_TOOL_OPTIONS=-Donyx.gallery.only=ui scripts/gallery.sh <folder>` takes about 40 seconds and pictures the sandbox windows, the hero window, the perks window and the display settings. Add a case to `Gallery.java` for any new window, then read the pictures with the image reader. Check `build/gallery-ui.log` for exceptions, a window that fails to build shows up there.
- **Shims added in this round** (do not write them again). `LevelTransition.transitionId`, `Level.getTransition(type, id)`, `Level.canSpawnItems`, `canSpawnFood`, `canSpawnGurItems`, `canFeeling`, `splashRegionOverride`, `RegularLevel.setItemsToSpawn` and the per kind counts, depth overrides on `StandardRoom.createRoom`, `EntranceRoom.createEntrance`, `ExitRoom.createExit`, `Weapon.special` and `Armor.special` (Matt's special augments), `Enchantment.removableByUpgrade` and `Glyph.removableByUpgrade`, `Hero.vitalityBonus`, `Dungeon.vitalityPotionsUsed`, `SPDSettings.animSpeed`.
- **Left out on purpose, so a report that lists them is not a mistake.** Matt's Seven Sins mode, armor magic levels (Scroll of Magic Upgrade, Scroll of Pure Magic, Magic Infuse), Experienced's cycle system and Efficient Bartering perk, Armor Kit and Tome of Mastery. `port-skip.txt` lists the ones a tool would otherwise copy.

## Crash hunting and testing efficiently (2026-10-15)

- Headless tests (`check.sh`) cannot see sprite, effect, font or scene crashes. Real window bots can. Read the Working faster section in CLAUDE.md for the modes, and use them before writing any new harness.
- A bot that kills bosses with `die()` finds crashes in death handlers (the shared Pylon cast to a Caves boss level). Damage bosses in phases first, then kill. Check every shared mob class for casts of `Dungeon.level` to one boss level class when a mod adds its own boss level.
- Special floors and mod levels built on depth 25 or above need clamps wherever a table is indexed by depth (`SecretRoom.secretsForFloor`, room pools).
- Do not compile or run gradle while a tour is running.

## Added after Ryuse's PD (2026-10-16)

- **A hero class is a long list of touchpoints.** Copy the Zealot or Summoner ones, `HeroClass` (enum, init, mastery badge, armor abilities, sprite, splash, unlock), `HeroSubClass`, `Badges` (mastery, unlock, boss slain, victory, the two class maps, the mastery switch), `Talent` (three tiers, subclass tier, the Heroic Energy icon case), `Icons.get(HeroClass)`, `ClassArmor`, `Assets` sprite and splash, strings in `actors.properties` (heroclass short desc, desc, unlock, subclass short desc and desc, ability strings, `shopkeeper.talk_prison_<class>`) and `misc.properties` (badge).
- **Copying a hero's classes by hand (2026-11-14, Scorched Alchemist).** Run `test -e` on every target before `cp`, a plain `cp` of the mod's `items/armor/AlchemistArmor` overwrote Elemental PD's file. Clashing names go through `port-prefix.py`. A recipe whose `brew` returns one of its own inputs (the mod's pistol loading) makes the item come back twice, because AlchemyScene puts inputs with quantity left back in the bag. Return `duplicate()` and set the input's quantity to 0. Temporary item boosts that several item types share (the Innovator's) fit as two fields on `Item` added in `Item.buffedLvl`, which Weapon, Armor and Ring all call.
- **A mod with no talents for its hero** gets Shattered talents picked to suit the class, say so in PORTING.md.
- **Kotlin mods.** The tools cannot copy `.kt`. Read the effect in each class and write it in Java.
- **A new equipment slot** needs `Belongings` (field, accessor, bundle, clear, iterator, randomEquipped, uncurse), `WndBag` (the slot and the `equipped` count), and one static helper class that the rest of the game calls, so each hook is a single line. Generator needs a `Category` and its `classes` and `defaultProbs`. Put the items in the Catalog so the sandbox lists them.
- **Check where a copied file sits against its package line.** `port-item.py` made a `tier1` folder for a class whose package line said `melee`, and its strings were keyed to the wrong package. Move the file, then fix the strings.
- **If `check.sh` says 'Argument list too long'** the classpath outgrew one command line. It now uses argument files, do the same in any new script that builds a classpath from Gradle's cache.

## Added after Transformation PD (2026-10-16)

- **Compile with `scripts/check.sh --quick`, not the copier.** The copier goes through Gradle several times and takes over ten minutes. `check.sh --quick` compiles in 35 seconds, its errors are in `build/check.log`. Use the copier once for the copy, then fix by hand with check.sh.
- **Damage tags.** Transformation passes `DamageTag...` through every hit. `renames.py` rewrites its overrides of `damage`, `attackProc`, `defenseProc` and `attack` to this game's signatures, and `Char` has shims for calls. A mod with a different combat API needs the same kind of rules, write them first.
- **The copier pulls hard dependencies in.** After a copy, read `git status --short` and delete the ones you did not choose (Obscura came with Wild Dread, hero replicas with Twisted Mirror). Use `rm -f "${S:?}/${f:?}.java"`, a bare variable path is blocked by the safety check. Remove their roster and catalog lines too.
- **Monsters in a subpackage** (`actors/mobs/tmobs`) need an import in `ModRoster`.
- **Fixed stat mods.** Transformation's monsters have 100 to 250 HP at any depth, so register them deep (floor 11 and below).
- **Shims added for Transformation**, do not write again. See PORTING.md under Transformation PD.

## Added after Transformation run 3 (2026-10-16)

- **A mod system tied to its hero class** (Reason, the Friar) can be ported without the class. Gate the effects on the buff being present instead of on the subclass, stand in existing icons (`BuffIndicator`, `HeroIcon`, `SpellSprite`), turn floating text icons into plain `showStatus`, drop the talent hooks, and list every cut in PORTING.md. Do not add talent entries that no class can ever pick.
- **Bookkeeping a mod adds to `Item.upgrade`** (Extraction's `upgradeScrollUses`) stays additive. Only the scroll and the infusion write it, it is saved only when above 0, and a test (`ExtractionTest`) compares plain upgrades before and after.
- **Check `git worktree list` before starting** when a brief names a worktree. `git worktree add ../<name> -b <branch> <base>` makes it. A commit runs the post-commit hook, which starts the desktop update, so use `git -c core.hooksPath=/dev/null commit` when the brief says to leave the desktop app alone.
- **Python helpers must open mod source with `encoding='utf-8'`**, several Transformation files hold Chinese text.

## Added after Lovecraft PD (2026-10-16)

- **Very old mods** (0.5 and 0.6 era) keep tiles under `tiles/`, mobs under `mobs/` and the item sheet at `ui/items.png`. `port-itemsprites.py` finds all three now. Their mobs extend classes from other packages, so check each copied mob for missing imports of Rat, Thief, Scorpio.
- **Core systems a mod rewrote** (Lovecraft sanity and knowledge) get a small shim on Hero and Mob, not a port of their windows. Say what was left out in PORTING.md.
- **Monster spawning for a mod with few monsters** needs its own spawner (see LovecraftSpawner), because a mod with roster entries replaces the whole rotation otherwise. Give the roster lines weight 0.
- **New potions need potion labels.** `Potion.colors` holds 17 now. Make two more by hue shifting an existing sprite pair (regular and exotic, 16 cells apart) with PIL.
- **Floors that never shuffle** (1, 4, 9, 14, 19, 5k) cannot hold a mod room, add it from `WorldLevel.initRooms` to any floor of that mod instead.

## Added after Re-ARranged PD (2026-10-18)

- **A mod on Shattered 3.x copies best in one go.** Write a small copier like `scripts/rearranged-copy.py` (every class new to the mod, its own rename rules, a skip list for classes this game already has at the same path), copy all, then fix compile errors in rounds with `scripts/cyc.sh` and `python -I scripts/errsym.py`, which groups missing symbols by where they were looked up.
- **Hooks into Shattered's classes go in helper classes**, one line per hook in the shared file (see `RearrangedHero`, `RearrangedTalents`, `RearrangedChar`, `RearrangedWeapons`). Parallel ports then merge with few conflicts.
- **Diff the mod against its Shattered base** to find those hooks. Clone the base tag beside the mod sources (shallow, with long paths on) and diff file by file.
- **Icons on a separate sheet.** `TalentIcon`, `HeroIcon` and `BuffIcon` draw icon numbers of 10000 and up from `interfaces/rearranged/*`. Another mod can use the same trick with its own offset.
- **When Gradle is stuck** (an interrupted check leaves its daemon writing class files), run `FAST=1 scripts/check.sh`, it tests the plain javac build. `scripts/test-list.sh <Test> <list file>` runs one test on many classes.
- **Mods with two message bundles** (Re-ARranged reads `new_messages` before `messages`). Merge them into one bundle in the scratchpad and point `port-strings.py` at that folder.
- **Keep tool calls small.** One edit spec per few files, never one huge file in one call, and commit as soon as a batch compiles. Two stalls in this port came from long silent calls.

## Added after Summoning PD (2026-10-18)

- **When port-mob.py or port-item.py go quiet, copy by folder.** A mod system that lives in its own packages (Summoning's `actors/mobs/minions`, `items/weapon/melee/staffs`, `items/magic`) is faster to copy whole, then close with `FASTJAVAC=1 python -I scripts/port-copier.py . ~/mod-sources/<key> <key> 10`, which compiles with `fastjavac.sh` instead of Gradle. Then `python -I scripts/apply-renames.py <files>` on what you copied by hand.
- **Old signatures in bulk.** `python -I scripts/void-damage.py <files>` turns `public int damage(int, Object)` and `public void add(Buff)` overrides into this game's forms. `python -I scripts/drop-override.py build/fj.log` removes every @Override javac says overrides nothing (read its list, a hook that matters needs a shim instead).
- **Classes that share a simple name with ours in another package** (Summoning's `minions.Imp`, `minions.Mimic`, `minions.Slime`) can be copied by hand under their own package, the tools skip them but Java does not mind.
- **Message files.** `python -I scripts/check-props.py` lists lines whose trailing backslash swallows the next key (a monster then shows "has no name string"), `--fix` removes the backslash.
- **Git Bash rewrites arguments that look like paths.** A replacement holding `; //` became `/ported` and `/n`. Put `export MSYS_NO_PATHCONV=1` in front of any command that passes code as an argument, or write the edit as a spec file for `edit.py`.
- **The worktree guard** refuses lines with `$VAR` before sed or awk, `$(...)` command lists and python heredocs with regexes. Quote variables (`"$F"`), put python in a file in the scratchpad, and put long argument lists in a small wrapper script.
- **New scroll or potion.** A rune needs a free cell for the regular picture and the cell 16 below it for the exotic one, an entry in `Scroll.runes`, the class appended to the Generator deck with a weight in both prob arrays, and both `regToExo` and `exoToReg`.
- **Mod rooms with four size categories** (older Shattered) must drop the last weight, this game has three, or the level builder crashes on a null size.

## Added after the Transformation final run (2026-10-18)

- **A mod system scattered over many classes** (a talent catalog) ports fastest as one hooks class (TransformationTalents) with one line calls. Find every place first with scripts/talent-dossier.py, then write all hooks, then wire the calls with scripts/plib.py patch files.
- **Never put an abstract class on ModRoster**, and run MobArenaTest on boss monsters before an NPC may spawn them away from their arena.

## Added after the Tower PD finish (2026-10-22)

- **Item sheets wider than 16 cells.** `port-itemsprites.py` reads the mod's `WIDTH` from its ItemSpriteSheet (Tower PD uses 32). If a copied picture looks wrong or "EMPTY CELL" shows for an item the mod draws, check that constant first.
- **Hundreds of item pictures (2026-11-01, Shittened skins).** Do not grow `items.png`, other agents grow it in parallel. Copy the mod's sheet whole to `sprites/<key>/` and give its pictures numbers from a base past the end of items.png, as `SkinSprites` does (`BASE = 0x8000`, checked first in `ItemSprite.frame` and `pick`). `scripts/port-skins.py` shows how to make the constants and sizes from the mod's ItemSpriteSheet. Strip `//` comments before reading a mod's sheet, Shittened had commented out lines that reuse names like SCIMITAR.
- **A system the mod spread over many item classes** (an action, a picker, a name rule) goes in one helper class that `Item` calls, keyed on the item's exact class. Nothing in the 16 items had to change for the skins.
- **Text color markers.** Tower PD writes `#1text#1` for colored text. This game only reads `_text_`, convert them when copying strings.
- **A mod hero with no subclasses or talents** (Tower PD's BETA and ALPHA placeholders) gets Shattered subclasses, talents and armor abilities that work without that class's own gear, picked to suit. Run `TransformationHeroesTest <CLASS> ...` on it, the test now takes class names and casts each starting hero spell.

## Added after Polished PD (2026-10-22)

- **A mod that only retunes Shattered** (Polished) ports as an option, not as content. Put the changes behind one `Challenges` bit marked as an option (skip it in the random picker in `HeroSelectScene`), route each hook through one helper class (`PolishedPD`) and write a small headless test that checks the option off and on.
- **3.x mods add helpers to Shattered's classes** (`CharSprite.doAfterAnim`, a callback on `Transmuting`, `Buff.Polished.prolongAligned`). Grep the mod's copy of a Shattered class for the method before calling it from ported code, and write the small local version instead.
- **If the worktree vanishes**, make a new one from the base commit named in the brief with `git worktree add -b <branch> <path> <commit>` and carry on there.

## Added after Elektrocheckers PD (2026-10-22)

- **Parallel runs share the scratchpad.** Put edit specs and helper scripts in `scratchpad/<mod key>/`, not loose files with short names. Another agent overwrote `e1.txt` between my write and my run.
- **Recipes go in the list matching their ingredient count** in `Recipe.java` (one, two or three). A recipe in the wrong list compiles and is never found.
- **A mod rune or item effect that ends on a sprite effect** runs fine headless up to that line. Wrap casts in a test helper that reports a NullPointerException as info, then check the result (see `ElektroRunesTest`).

## Added after Sandbox PD (2026-10-22)

- **Mods that are mostly a tool** (a level editor, a debug console). When `mod-report.py` says an item "drags in windows and ui code", the copier will follow it into the whole tool. Add the tool's folders to `port-skip.txt` first (a line ending in `/` skips a folder), or copy the few classes by hand and fix their editor calls with small shims.
- **Rings, scrolls and potions outside their deck** keep the picture set in their initializer, because `reset()` runs in the parent constructor first. Override `isKnown()` to return true, and for a ring also `reset()` and `setKnown()`, or the handler throws on an unknown class.
- **Traps have a sandbox list now.** `WndSandboxTraps` lists `Bestiary.TRAP`. Add a ported trap there and it can be placed from the sandbox panel.

## Added after Community PD (2026-10-22)

- **A mod with no worlds whose monsters fit any floor** (Community's level feeling monsters) gets a small spawner that edits the rotation from `Level.createMob` (see `CommunitySpawner`), with its roster lines at weight 0.
- **A mod that keeps a variant inside a Shattered class** (Community's `Elemental.PoisonElemental`) becomes its own class with a prefix, and a sprite subclass can swap only the texture when the mod's sheet is the same size as ours.
- **Check borrowed sheets against frame numbers.** Community's guard sheet is wider than ours, so the Failed Defender uses the mod's copy under `sprites/community/`.

## Added after Blue Archive PD (2026-10-22)

- **Check the mod's own build.gradle for its base**, the survey can be wrong (Blue Archive said 2.1.4, its build is 2.3.2). Clone that Shattered tag to the scratchpad and diff against it.
- **Mods that rewrite all of Shattered's heroes** (Blue Archive) port as new classes beside the old ones. Prefix every class, talent, subclass, icon and asset constant, put the hooks in a few helper classes, and keep the one line calls in Shattered's files in one rerunnable script (`scripts/bluearchive-hooks.py`). Shattered's `case WARRIOR: default:` switches give new classes the Warrior's talents and items, clear the list in the hook first.
- **Korean or Chinese only text.** Some mods only filled their `_ko` or `_zh` bundles. Extract the needed lines under this game's keys (`scripts/bluearchive-strings.py extract`), split them in chunks, translate them with parallel agents that get Onyx's writing rules, then `append`.
- **Copier rules must be idempotent.** A rule whose output still matches its own pattern grows on every `--refix`.

## Added after Re Blue Archive PD (2026-10-22)

- **A mod whose class names clash with ours or with a parallel port** ports fastest with a prefix copier, see `scripts/rebluearchive-copy.py` (every new class gets the prefix, imports, fully qualified names and enum entries are renamed, the mod's added members of Shattered classes go to shim calls by rule). Write hook code in the mod's own names and run `--fix` on it.
- **Find the hooks with `rebluearchive-hunks.py`** (copy it and point it at the new mod), it shows only the changed hunks that name something the mod added, a few hundred lines instead of thousands.
- **Icon offsets in use.** Re-ARranged 10000, Blue Archive 30000, Re Blue Archive 50000. Check the highest offset first in `TalentIcon`, `BuffIcon` and `HeroIcon.pick`.
- **Merging main after a parallel port** that appended to the same enum or list, take main's file and reapply your own small edits, keep both sides only for plain appended lines.

## Added after DERanged PD (2026-10-22)

- **A hero that counts as other classes** (DERanged's Rat King) needs no edits in each effect. `HeroClass.is` and `HeroSubClass.is` answer for him, and `python -I scripts/deranged-loosen.py` rewrites `x.heroClass == HeroClass.Y` and `x.subClass == HeroSubClass.Y` into `is()` calls in game logic folders. Extend its lists if another hero shares classes.
- **Talents that stand for other talents** go in one table with one hook in `Hero.pointsInTalent` (see `DerangedKing.BORROWED`), built from the mod's two argument `hasTalent` and `pointsInTalent` calls with a small script.
- **Python helpers on Windows files.** Normalize CRLF before multi line replaces, or use `edit.py` specs, which handle it.

## Added after Xun's PD (2026-10-23)
- Before writing a new helper class with the Write tool, check the file does not exist yet (`ls`). Write replaces a file without a word, and a later round's `XunTalents` replaced round 1's version this way. Look for a mod's earlier helpers with `grep -rl "//xun"` first.
- A mod hero whose icons sit on its own sheets needs no sheet edits. Copy its hero, buff and talent sheets to `interfaces/<key>/` and draw icon numbers of 40000 and up from them in `HeroIcon`, `BuffIcon` and `TalentIcon` (the Re-ARranged sheets use 10000 the same way). Pick a new base for the next mod.
- A mod terrain tile (Xun's underpass) does not port, every world sheet would need the tile. Keep the cells in a small `Blob` subclass whose `evolve` copies `cur` to `off`, and show the cell as an existing terrain.
- `TransformationHeroesTest` takes hero class names and checks text, talents, subclasses and save and load. Heroes with a different shape (three subclasses, five talents) need their shape added to the test, as was done for Xun's.
- Python heredocs inside Bash turn a backslash n inside a Java string into a real line break. Write Python edit scripts to the scratchpad with the Write tool and run them from there.

## Added after Magic Ling batch 2 (2026-10-23)
- **Before a big copy, list each monster's missing imports** (a short loop over its import lines, checking which classes we lack). A monster whose list names a boss, a boss level or a window will drag the whole system in. Drop it from the batch or put that class in `port-skip.txt` first, then fix the few broken lines by hand.
- **If the copied files still show the mod's names** (`Statistics.bossRushMode` and the like) after a port, the rename rows did not run. Check which list in `renames.py` holds them. Only the plain `RENAMES` list runs on every mod.
- **Mod sprites that name a picture by a plain path** (`texture("Boss/SLMKING0.png")`) are not covered by the Assets check. `check-sprites.py` lists them now, copy each picture to `sprites/<key>/` and change the path.

## Added after Magic Ling batch 4, bosses (2026-10-24)
- **Magic Ling bosses extend `actors/Boss`**, which is in core now with `GameScene.bossReady` and `Level.playBossMusic`. Port a boss with `port-mob.py ... --weight=0`, then copy its level by hand and run `apply-renames.py` on it. A short list of each boss's missing imports first (as in batch 2) shows which ones drag in windows.
- **Read every mod boss level for three traps.** A `Random.popGenerator()` with no push before it (crashes the build), an exit transition in cell 0 or only added after the fight (the hero lands in a wall coming back up), and casts of `Dungeon.level` to the boss's own level in the boss's `die` (crashes in the sandbox anywhere else).
- **`BOSS_ONLY=A,B,C scripts/check.sh --new`** runs the boss test on several arenas in one go.
- **A boss test warning "never started a fight by walking"** can come from a door check, the test moves the hero without closing doors behind it. Accept `OPEN_DOOR` in the level's trigger.

## Added after Magic Ling batch 5 (2026-10-24)
- **A full compile takes about 12 minutes now and `check.sh --new` about an hour.** For a boss batch run `BOSS_ONLY=A,B FAST=1 scripts/check.sh --quick Boss1 Boss2` once, then rerun single tests without compiling with `scripts/test-one.sh BossArenaTest A,B`, `test-one.sh WorldShuffleTest 30` or `test-one.sh MobArenaTest Boss1`. Never start a second check while one runs, they share `build/check.log` and `build/fast`.
- **Guard every cast of the floor to a boss's own arena** in one go with a small regex script (state reads fall back to null or a won state, statement calls get `if (Dungeon.level instanceof X)`, position reads fall back to -1). MobArenaTest spawns bosses on an ordinary floor and fails on each unguarded cast.
- **A boss arena whose exit sits in cell 0 until the fight ends** fails WorldShuffleTest. Use the cell the mod opens as stairs later, sealed in the walls until then.

## Added after Magic Ling batch 3 (2026-10-24)
- **mod-report's "easy monster" list can hold items.** Magic Ling keeps weapons and books under `actors/mobs/bosses/galaxy`. Check that each class extends a Mob before `port-mob.py`, and that the class is not commented out (Nxhy Guard was).
- **If port-item.py leaves many "cannot find symbol ItemSpriteSheet.X" errors,** the picture step failed quietly. Run `port-itemsprites.py . ~/mod-sources/<key>/ NAMES...` by hand and read its error.

## Added after the Magic Ling finish (2026-10-24)
- **mod-report misses monsters.** It skips a class when any class of that name exists here (Magic Ling's Fire Dragon, its Golden City gnolls). Run `python -I scripts/missing-mobs.py <key>` at the end of a mod, it walks the class tree and lists missing monsters and name clashes. A clash in another package can be copied under its own package with the same name (Java keeps them apart), or with `port-prefix.py`.
- **Plan with `python -I scripts/missing-imports.py <key> Class... --depth=2`.** It shows what each class drags in, nested. A window, a hub NPC or a whole minigame deep in the list means add it to `port-skip.txt` first.
- **`scripts/fastjavac.sh` compiles everything in about 90 seconds now.** Use it between hand fixes, then `python -I scripts/errsym.py build/fj.log` groups the errors. Do not start it while a `check.sh` run is in its test stage.
- **New rename rows go through `python -I scripts/add-renames.py rows.txt [--before=...]`**, rows written with the Write tool. It skips rows already there and undoes the change if renames.py stops importing. Shell heredocs broke backslashes in rows three times this run. Order matters, a row that removes an assignment must come before the row that turns the same name into `false`.
- **`python -I scripts/guard-casts.py <Arena> files...`** guards every cast of the floor to a boss's own arena in one go.
- **Untranslated text.** `python -I scripts/find-untranslated.py --out=f.txt` lists English lines still in Chinese, split the file and give each part to a translator agent with Onyx's writing rules, check keys and placeholders, then `--apply=translated.txt`. Magic Ling's English file left 840 lines in Chinese.
- **A mod's deep floors (past 26) and side branches become special floors.** Replace each jump to them (`InterlevelScene.curTransition.destDepth = 33`) with `SpecialFloors.travel(...)` or `SpecialFloors.leave()`. Give special floor labels the word "boss" so BossArenaTest plays them, and pass one word per name in `BOSS_ONLY` (it splits on spaces).
- **Static imports of constants break renames.** A row that turns `Window.X_COLOR` into a number also turns `import static ...Window.X_COLOR;` into broken code. For named constants add them to our class instead of renaming.

## Added after the Magic Ling town (2026-10-24)
- **A mod's missing counters and settings** (`Statistics.X`, `SPDSettings.X()`) go in with `python -I scripts/stats-shim.py build/fj.log` after a compile. It copies each declaration from the mod into `MagicLingStats` (point it at another class for another mod), rewrites the references and adds rename rows. It took 200 errors to 50 in one step.
- **When the copier pulls in more than 150 files, undo and block first.** Delete the untracked files, `git checkout` Assets.java, trace who drags each system in from the `missing-imports.py --depth=5` tree, add those to `port-skip.txt`, then copy again.
- **See one special floor with the tour.** `JAVA_TOOL_OPTIONS="-Donyx.gallery.only=allbosses -Donyx.gallery.label=<text>" scripts/gallery.sh "Onyx Gallery"`, it compiles with Gradle first. The pictures land in a folder of that name in the repo, delete it afterwards.

## Added after Too Cruel PD Trials (2026-10-25)

- A Kotlin mod cannot go through the copier. Read its hook files first (`hooks/*.kt`), list every place the mod's Java calls them, and give each its own one line call into a single helper class. All 71 shared edits then fit one `edit.py` spec.
- Anything that runs inside `Level.create` must only use the level it is handed. `Level.getTransition(int)`, `Dungeon.level` and `Dungeon.hero.pos` still belong to the previous floor there.
- Water and grass fill rates near 1 never finish painting (`Patch.generate` loops). Cap any multiplier on them.
- A headless test for modes should call `TestBoot.stubWindow()`, give the hero a large health pool, spawn Shattered's own monsters (`MobSpawner.getMobRotation`) and count sprite or game screen crashes as HEADLESS. Give it a watchdog thread so a hang prints where it is stuck.

## Added after the game modes (2026-10-25)
- **Mods that only change how a run plays** (shorter dungeons, starting kits, stat sliders, challenge packs) go in as game modes. `GameModes.register(id, mod, maxLevel, group)` adds one, `GameModes.on(id)` checks it, the Game modes window lists it with text from `gamemodes.<id>` and `gamemodes.<id>_desc` in misc.properties. A changed floor order goes through `GameModes.nextDepth` and `prevDepth`, never `depth + 1`.
- **Static blocks must not call into another new class** that has its own static state. Two classes that read each other while loading throw ExceptionInInitializerError on first use, which crashes every new run.
- **Upgrading a thrown weapon resets its stack size.** Call `upgrade(n)` before `quantity(n)`.
- **`Dungeon.init` resets the random generators.** Code that builds runs in a loop (the Radar search) must use its own `java.util.Random`, not push and pop the game's.

## Added after the six small mods (2026-10-29)
- **Check the worktree's base first.** Compare `git log --oneline -1` with main. A worktree made from an old commit has none of the tools, and `git merge --ff-only main` brings it up to date.
- **Diff a single import mod against its Shattered base** with `python -I scripts/moddiff.py <mod> <shattered tag clone> build/diff-<key>.txt <mod package>`. It renames the package back, ignores whitespace, and lists new classes, changed classes by size and new assets. Shattered's 0.7 tags are v0.7.3b and v0.7.4d (there is no plain v0.7.4), check with `git ls-remote --tags`.
- **Copy every new class at once** with `python -I scripts/copyall.py build/diff-<key>.txt <mod java root> <mod package> [names to skip]`. It skips names this game already has. Then `python -I scripts/newfiles.py --renames --sub OLD NEW ...` runs the renames and regex fixes on the untracked files only.
- **Old mods with flat asset names** (`Assets.TILES_TOWN = "tiles_town.png"`) go in with `python -I scripts/flatassets.py <key> <mod assets dir> NAME...`, which copies each file to `assets/<key>/` and puts the path into the copied code. Android era mods keep assets in `android/src/main/assets`, which `port-itemsprites.py` now reads too.
- **A mod whose content only makes sense together** (Trap Dungeon's traps and monster rotation, a speedrun timer) goes in as a game mode with one helper class, and its monsters, items and traps also go in the sandbox lists and the catalog. A hero class mini game (Lore's Goo) can be a mode that turns any hero into it, which needs no badge, splash or class armor work.
- **Reskinned boss arenas from 0.7 mods** (Re-Remixed's) are easiest as a subclass of the matching Abyssalnite `Old*BossLevel` with only `tilesTex` and `waterTex` changed.

## Added after Music Implant SPD (2026-10-29)
- **Mods uploaded as one commit.** `python -I scripts/mod-diff.py <mod root> <shattered tag root> <mod package path> <out.txt>` lists new and changed files against a Shattered tag (clone it shallow, try two nearby tags and keep the one with fewer diff lines) and writes the unified diffs to `<out.txt>.diff`. Split the diff per file with awk to read one class at a time.
- **`scripts/test-recompile.sh <Test> [args]`** recompiles one test class with TestBoot and runs it, `test-one.sh` alone runs the old class file.
- **A whole run rework** (light, horror, satiation, perks) goes in as many small game modes from one helper class, with a conflict table in `onSet`, like Too Cruel and `MusicImplant`.

## Added after the tower defense mode (2026-11-01)

- **A mod's menus as a run mode.** Copy the boss crawl's hooks (a title button, a flag saved with the run, one line in `Dungeon.newLevel`, store and restore in the Dungeon bundle). `TowerDefense` is the second example. Cut a mod's icons in a small enum of its own (`TowerIcons`) instead of growing `Icons`, so parallel ports do not collide.
- **Appending strings.** `python -I scripts/append-props.py <target> <mod file> --rename old.prefix.=new.prefix. --comment "text"` copies a mod's keys under a new prefix with the target's own line endings. Several message files are CRLF.
- **Levels that read `Dungeon.level` in `restoreFromBundle` crash on Continue**, because `Dungeon.loadLevel` sets it to null first. Use the level's own fields. Write a save and reload step into any test of a new level type.

## Added after the 2026-11-01 leftovers run
- **Check a leftover list against the repo first.** Lists in TASKS go stale. Run `python -I scripts/missing-mobs.py <key>` and look for each named class under `core/src/main/java` before porting, the Transformation list named 25 classes that were all in already.
- **Bringing an old branch onto main.** Cherry pick it with `-n`, then resolve with a small script that walks the conflict markers and applies a rule per file and hunk (ours, theirs, both, or a function). Keep both for appended lines, merge single conditions by hand. Bit flags and sheet cells the old branch used are often taken on main, move them to the next free ones.
- **Never write message text through a shell heredoc.** `scripts/check-props.py` now reports stray text lines, run it after adding strings.

## Added after the SPS finish (2026-11-01)
- **Android era mods** (SPS) keep code in `<mod>/java` and art in `<mod>/assets`. The tools now look there too. If one fails with a None path or "no ItemSpriteSheet", it is a tool still missing that fallback.
- **Item sheets with no WIDTH constant** get the width from the picture (SPS is 20 cells). Crop the copied row and look at it once before trusting it.
- **Mod names other mods already use** go in a mod subpackage (`actors/mobs/sps/`, `sprites/sps/`), with the imports in every new file pointed at them. `port-strings.py` reads their text with `SUBPKG=sps`, and `mod-spawns.py` keeps each mod to its own copies.
- **Boss code that loops until a random cell fits its arena** hangs the arena test and the sandbox spawn list. Bound such loops (500 tries, then give up) before testing, and run MobArenaTest on bosses in small groups under `timeout`.
- **`sps-copy.py --reapply` only touches untracked files.** Never point a reapply at committed files of other mods.

## Added after the Tower PD leftovers (2026-11-02)
- **One or two new item pictures** need no sheet edit. Save each as its own small file under `sprites/<key>/` and add a row to a tiny per mod class like `TowerItemSprites` (a number base, one line each in `ItemSprite.frame` and `pick`). Pick a base nobody uses yet (Shittened 0x8000, Tower 0xE000, stay below 0x10000, which the EX sheet uses).
- **Mod colour markers.** `python -I scripts/tower-markers.py [--apply] <properties...>` turns `#1text#1` into `_text_` (names lose them). Run it after copying strings from Tower PD or any mod that uses them.
- **Never `sed -i` a message file** (it rewrites CRLF) and never put backslash n inside a Bash heredoc. Use the Write tool for a script file.

## Added after the Blue Archive finish (2026-11-02)
- **A mod that "reworks" Shattered's heroes may only hide them.** Read its `initClassTalents` and `HeroClass` before porting a rework. Blue Archive and Re Blue Archive only took the six out of hero select, so the port is a roster game mode (`BlueArchiveModes.hides`, one line in `HeroClass.isUnlocked` and the hero button loop). Copy it for any mod whose heroes replace the six.
- **NPC pictures a mod swapped** (shopkeeper, blacksmith, Imp) go through one helper called at the end of the Shattered sprite's constructor (`BlueArchiveNpcSprites`), shown while the mod's mode is on or on its worlds (`WorldShuffle.modKey(Dungeon.level)`).
- **Hidden per class badges** for ported heroes can be added by name with `Badges.Badge.valueOf` from one register call at the end of the badge map static block (`BlueArchiveBadges`), no per hero lines.
- **Shared sheets with empty cells** (`effects/text_icons.png`) can take a mod's extra icons in place when the cells are empty here. Compare cell by cell first.
- **If the worktree disappears mid run**, `git worktree add <path> <branch>` brings the branch back, uncommitted work is lost, so commit after each batch.

## Added after the Ryuse and Xun finish (2026-11-02)
- **Isolated worktree agents** cannot write to the session scratchpad and get bash commands refused when they mix cd, heredocs and git or javac with computed paths. Keep helper scripts in `build/<job>/` inside the worktree, run them with an absolute path, and call javac with plain relative paths (`javac @build/cp-javac.args -d build/test ...`).
- **`scripts/test-recompile.sh` only compiles the test and TestBoot.** A test that calls `MobArenaTest.level` needs `scripts/test/MobArenaTest.java` on the same javac line.
- **"Only after metamorphosis" talent parts** are lines in the mod that test `heroClass != OWN_CLASS`. Grep the mod for each talent with that test and give each one hook in the mod helper class, as `XunTalents` does.

## Added after Shattered Ice Dungeon (2026-11-13)
- One picture of one world from a worktree: `JAVA_TOOL_OPTIONS="-Donyx.gallery=<abs out> -Donyx.gallery.fromworld=N -Donyx.gallery.toworld=N -Donyx.gallery.wait=20" ./gradlew desktop:debug`. N is the world's index in WorldShuffle.WORLDS (count the .class lines). gallery.sh needs a desktop jar the worktree does not have.
- An old 256x64 sheet goes through `scripts/convert-oldtiles.py OLD BASE OUT` in one step and maps walls, floor, water and doors right (checked on the Frozen Sewers picture).
- Appending a world changes later seed rolls, so a seeded test can fail in a different world. Read the failure for the level class before blaming the new world.

## Rework mods (2026-11-13, Powered PD)

- Smujb's YASD mods (Powered PD, key `powered`) keep code in `com.shatteredpixel.yasd.general`. `renames.py` rewrites that package now. Their "easy" weapons and armor (Basic, Blunt, Sharp, BasicArmor and so on) are tierless stand ins for Shattered's own gear, and their rings and stat potions feed a power, focus and perception system this game lacks. Skip them, port the monsters and the self contained items, and turn morale effects into something Shattered has (Powered's drinks now clear fear).
- A mod difficulty setting fits as a `GameModes` group (see `PoweredPD`), scaling health in `Mob.onAdd` beside the Ascension and Too Cruel hooks.

## Second item sheets and rename rows (2026-11-13, original Too Cruel PD)

- A mod with a second item sheet (Too Cruel's `items_tcpd.png`, `film_TCPD`, `xy(TCPD, x, y)`) is handled by `port-itemsprites.py` now.
- `add-renames.py` inserts before the Magic Ling row, which sits in `SPS_RULES`. Those rows only run on SPS code. For a general rule pass `--before="('mod package name is not ours'"` so it lands in `RENAMES`.
- Too Cruel's `com.watabou.utils.function` is `java.util.function`, and its `ListUtils` and `UnorderedPair` are in core `utils/`. Rename rows do both.
- A recipe that changes an item in place (Too Cruel's tri wand augment) must return a copy here, the alchemy pot keeps inputs in slots and would hand back the same object twice.

## Added after Chancel PD (2026-11-14)

- Chancel PD (Noodlemire) has more potions and scrolls than labels, handled by its `ItemExistenceHandler`. Here they go outside the decks (picture in the initializer, `isKnown` true), and a harmful potion adds itself to `mustThrowPots` in its initializer so it is thrown by default. Its `isDangerKnown`, `setDangerKnown`, `harmful` and `AC_SHOUT` lines can simply be deleted.
- Shattered Trap Dungeon was built on Chancel, so check it first. Skelecrabat and ThunderCloud were already here and mod-report showed no monsters for that reason.
- `Dungeon.playAt(sound, cell)` exists now as a shim for mods that scale sound by distance.

## Added after Arknights PD (2026-11-14)

- Mods on the 0.6.5 base with a multi hit or reflect damage system (Arknights) override `multipleDamage`, `multipleDefenseProc`, `pretendDefenseFactor` and `magicalDamage`. Drop the first three (they only serve the mod's heroes) and turn `magicalDamage` into `damage` with an `AntiMagic.RESISTS.contains(src.getClass())` check. `onAttackComplete(rangeType)` becomes `onAttackComplete()`.
- To rerun the rename table on files already copied, use `python -I scripts/renames.py File.java ...`, never a one off helper.
- A mod whose heroes are Shattered's classes rebuilt in place (Chen is the Warrior, Exusiai the Huntress) and whose guns are hero skills, not items, has no hero class to port. Check `HeroClass` for new enum values before planning a hero batch.
- When such a rework still has its own small rules worth keeping (Lustrous PD, 2026-11-23), add copies of the base heroes as new classes that count as the base through `HeroClass.is` (see `LustrousHeroes.base`), and add `case LU_X:` beside every base `case X:` with the regex in `build/lustrous/heroes.py`. Leave out `ModsUnlock`, `RearrangedRework`, `RemixedClassSkills` and the initHero, masteryBadge and isUnlocked switches, which need their own lines.
- A mod whose `Assets` sprite constants were not copied (port-copier stops when the compile fails) needs them added by hand next to the last ported mod's constants, with the sheets copied to `sprites/<key>/`.

## Mods with their own package folder (2026-11-14, Expanded SPD)
- When a mod keeps all its classes under one folder of its own (`shatteredpixeldungeon/expanded/...`), copy that folder straight across under the same package. No renames are needed and nothing clashes. Give its English text its own bundle (`messages/<key>/<key>.properties` plus a line in `Messages.prop_files`) instead of merging into actors.properties.
- A mod "challenge" whose window says coming soon may never be wired to spawning (Expanded's talented enemies). Check where the classes are created before assuming a hook exists, and turn it into a game mode.
- An item class with no name string in the mod is unfinished (Expanded's MonkeyFist, also a testing STRReq). Grep the properties for each class before copying, and leave such items out.

## Added after Ringed PD batch 1 (2026-11-14)

- **A mod that rebuilt the Ring class** (Ringed PD added efficiency, sockets and a per ring tick). Do not copy its rings as they are. Write them on `items/rings/RingedRing.java`, which gives efficiency, a fixed picture through `ringImage()`, always known, and a `RingedBuff` whose `act` calls `tick`. Rings that are Shattered rings merged in pairs (agility, kung fu and the like) duplicate what we have, leave them out.
- **Ring pictures in 8 pixel half cells** (`half_xy` in the mod's ItemSpriteSheet). `port-itemsprites.py` reads them now. A `xy(` inside `half_xy(` used to be parsed as a normal cell.
- **port-item drags in whole systems through one item.** A thrown weapon called `ElementBuff.apply` and pulled in the element system. Grep each class for mod only helpers before the copy, or delete the dragged files after.


## Added after Ringed PD batch 2 (2026-11-14)

- **A subclass added to a Shattered hero** goes through `HeroClass.subClasses()`, appended after Re-ARranged's third subclass (see `ElementBuff.withTraveler`), gated on `ModsUnlock.locked()`. Do not add it to the enum constructor, `RearrangedRework.subClasses` only adds its third when the base has exactly two.
- **A mod system that touches Shattered's own wands and terrain** (Ringed's elements) runs every hook through one gate (`ElementBuff.applyIfOn`, on only while the hero uses the mod's subclass or item), so other runs play as in Shattered.
- **Effects in a headless test.** Give sprites a parent (`root.add(sprite)`) and passive mobs, then count a crash whose top frame is in `noosa`, `scenes`, `sprites` or `effects` as a screen limit, as `TravelerTest` does.
- **port-strings.py on Talent or HeroSubClass** pulls every key the mod added under those prefixes, including other heroes'. Prune afterwards.

## Added after Ringed PD batch 3, the Hacker (2026-11-14)
- A hero class port goes fastest as one helper class (`HackerHero`, like `RemixedHeroes`) with the kit and one static method per talent hook, then one line edit spec for every touchpoint in the lessons list above. Add the enum values (HeroClass, HeroSubClass, Talent, Badges) before running the copier, or the copier sees only missing enum errors.
- A small hero with no talents of its own (Torment's Archer, 2026-11-15) takes one edit spec anchored on the `SR_CLERIC` lines of HeroClass, Talent, Badges, ClassArmor, Icons, Wandmaker, ItemSpriteSheet and Assets (see `build/torment/archer.spec`), borrowed Shattered talents and subclasses like the Tower heroes, and a line in check.sh for `TransformationHeroesTest <CLASS>`. That test hard codes which classes have one armor ability or one subclass, add the class there.
- `MobArenaTest.level()` makes a fresh plain hero. A hero test that needs the class kit calls `HeroClass.X.initHero( Dungeon.hero )` after it, and sets `Dungeon.challenges` after `Dungeon.init()` (init reads the settings).
- Tests that need sight fill `hero.fieldOfView` and `Dungeon.level.heroFOV` with true, the headless floor computes no field of view.
- A mod ring the earlier batch left out on purpose can come back through the copier when a kit names it (Ringed's ring of agility). Such classes go in `port-skip.txt` the batch they are left out.
- When `scripts/check.sh` holds someone else's uncommitted edit, commit your own lines without it. Apply the same insertion to `git show HEAD:scripts/check.sh > tmp`, then `git update-index --cacheinfo 100644,$(git hash-object -w tmp),scripts/check.sh`.

## Added after Torment PD (2026-11-14)

- A mod from about 2018 keeps its text in `core/src/main/resources/<package>/messages/`, and its new things may only have Russian text (`*_ru.properties`). port-strings finds nothing and writes placeholders. Grep the `_ru` file for the keys and translate.
- A mod that kept ammunition as a number in `Dungeon` (Torment's `Dungeon.arrows`) ports cleaner as a stackable item in the backpack, so no core field or save key is needed.
- items.properties has mixed line endings (old lines CRLF, appended ones LF). Split on LF and strip CR when editing it from Python.

## Added after Scorched PD batch 1, the Heretic (2026-11-14)
- A mod that adds several hero classes gets one batch per class. Each class's talents take icon numbers 80000 plus the mod's own number, all from one copied talent sheet (`TalentIcon` checks 80000 first).
- `scripts/prune-strings.py <words>` drops the other heroes' strings port-strings pulled in. Run it right after the copier.
- Check the mod's helper methods before porting their callers. Scorched's `Weapon.hereticProc` returned at its first line, so a whole set of curse effects never ran in the mod and was left out.
- A block the mod wrote inline in `Char.damage` (the Summoner's fiends) can be lifted into the helper with a short script (`build/scorched/extract.py`). Replace bare `buff(` with `ch.buff(` and `this.` with `ch.`.
- Enum names collide across mods (Scorched's ALCHEMIST and ELEMENTALIST already exist here). Grep HeroClass and HeroSubClass for every new name before planning.

## Added after Scorched PD batch 2, the Troll (2026-11-14)
- `scripts/fastjavac.sh File.java ...` recompiles just those files into build/fast in seconds. Use it for a one line fix before `FAST=1 scripts/test-one.sh`, instead of a five minute full fastjavac.
- A test that sets `hero.subClass` directly must call `Talent.initSubclassTalents(hero)`, or `upgradeTalent` on tier 3 talents does nothing.
- `Camera.main` is null headless. Guard camera shakes in helper code the tests call.
- A talent effect the mod pasted into many monster classes (Scorched's Boulder is Coming) can be one hook in `Hero.damage`. Find the attacker from `src`, a Char itself, or the monster class a bolt is nested in (`src.getClass().getEnclosingClass()`).
- `ActionIndicator.Action` in 4.0.2 wants actionName(), indicatorColor() and primaryVisual(), old mods give getIcon().
- A FlavourBuff given with `Buff.affect` and no time runs out on its first act. Mods that used one as a flag (Upgrade Mastery) never kept it, use a plain Buff.

## Added after Scorched PD batch 4, the Elementalist (2026-11-14)
- An old mod's TargetedSpell that is never used up (Scorched's ElementalSpell) needs its own targeter in 4.0.2, whose `affectTarget` ends the cast. See `ElementalSpell.onCast`.
- In a headless test, `item.execute(hero, AC_CAST)` dies in `GameScene.cancel` before `curUser` is set. Set `Item.curUser` and `curItem` by reflection and call `onCast`, as `ElementalistTest` does.
- A mod field added to a Shattered buff (TimeBubble.bend_time) can be a small marker FlavourBuff beside it.


## Added after Satori PD batch 1 (2026-11-14)

- A mod whose package does not start with `com` (Satori's `studio.baka.satoripixeldungeon`) slipped past the package rename row, so the first copy had dozens of missing symbol errors. It has its own rows in `renames.py` now. For the next one, add a row the same way before running the copier.
- Old mods (Shattered 0.7) keep their assets flat in `android/src/main/assets`. `port-copier.py` now looks there when `core/src/main/assets` is missing.
- Some Chinese mods save their base `.properties` in GBK, which came through as question marks. `port-strings.py` now reads GBK when the file is not UTF-8.
- A 256x256 tile sheet on Shattered 0.7's layout that only recolours a stage sheet can be rebuilt from our own sheet by a colour swap map, see `scripts/satori-tiles.py`. Compare cells with RGB data lists, `ImageChops.difference(...).getbbox()` on RGBA only looks at alpha and says every cell matches.

## Added after Satori PD batches 2 and 3 (2026-11-15)
- A boss floor with no exit until the fight ends (HallowBossLevel, DragonBossLevel) needs an exemption in WorldShuffleTest's "entrance on the exit" check.
- When the computer runs low on memory, skip the full check.sh and run the tests that matter one at a time with `FAST=1 scripts/test-one.sh <Test>` after `scripts/fastjavac.sh`.
- `python -I scripts/grep-mod-strings.py <key> <words>` finds a mod's strings in UTF-8 or GBK files and prints them readably. Plain grep shows GBK as junk.
- A hero from a mod with no splash art gets one from its avatar, `python -I scripts/avatar-splash.py <avatars.png> x0 y0 x1 y1 <out.jpg>`. Find the avatar's columns first, old sheets are not evenly spaced.
- A mod hero that predates talents gets new ones. Borrow Shattered's icon numbers (Mage 32 to 51, Berserker 11 to 13, Warlock 46 to 48) and say in each talent's text that it is new.
- A mod system every hero had (Satori's mana) can live in a buff on just the ported hero, so Hero needs no new field or save key.
- A mod staff that is the Mage's staff with a twist (Laevatein) ports as a MagesStaff subclass, so the many `instanceof MagesStaff` checks still work. Give it its own imbue selector and a separate feed method, leave `imbueWand` alone (transmutation calls it).
- Hero tests. `Dungeon.sandbox = true` turns on god mode, set `Dungeon.sandboxGod = false` or the hero takes no damage. Hero.damage reaches GameScene before it takes health, so check the rule itself as well. Item.execute and Wand.execute call GameScene.cancel, call the helper method directly.


## Added after Clover PD (2026-11-15)

- A mod class with the same simple name as one of ours in another package (Clover's `actors/buffs/AntiMagic`, Shattered's `armor/glyphs/AntiMagic`) is never copied. The copier now prints NAME CLASH. Copy it by hand under a new name (`AntiMagicBuff`) and fix the imports.
- When a mod adds a `Char.Property` and marks Shattered monsters with it, keep the list in a static helper (`AntiMagicBuff.isMagic`) instead of adding the enum value and touching every constructor.
- A mod that adds a second field to Weapon (Clover's `enchantment2`) can usually be done as one wrapper enchantment (`DoubleEnchant`) plus a `hasEnchant` check, which keeps saves and the six info and name methods untouched.
- Check for an existing similar buff before adding mob hooks. Community PD's `Silencing.Effect` already had checks in Eye, Shaman and Warlock, so a subclass of it got those for free.
- Shattered 3.3.1 base for moddiff is cloned at `~/mod-sources/shattered-3.3.1`.

## Added after Serenity PD (2026-11-15)
- A task line's size guess can be wrong. Serenity's "a few items" was a whole hero class. Grep the mod's `HeroClass` and `Talent` for new values before planning.
- When the mod's base falls between Shattered tags (a 0.9.1 base with 0.9.2 talents), clone two or three nearby tags and run `python -I scripts/mod-mindiff.py <mod package folder> <mod package> <tag>...`. It keeps the closest tag per file, so only the mod's own changes are left.
- A ported hero whose name Shattered already uses (Cleric, Priest, Monk) gets an `SR_` style prefix on the enum and a new display name.
- `Char.buff(Class)` matches the exact class in 4.0.2, so `buff(ChampionEnemy.class)` or any abstract parent is always null. Use `buffs(Parent.class)` (Ech PD, 2026-11-15).
- A mod built from edits inside Shattered's classes often has a changelog of its own in `ui/changelist`. Grep the mod's name there first, it lists every rule change faster than reading the mindiff (Ech PD, 2026-11-15).
- Picking up a stalled batch (2026-11-15, Ech Adventurer). Run `scripts/fastjavac.sh` and `FAST=1 scripts/test-one.sh <its test>` on the uncommitted work before reading any of it. If both pass, review only the diff of hooks and the strings, then finish the docs and commit.

## Added after Shutter PD (2026-11-15)

- In a test, enchant a weapon after upgrading it. `upgrade(30)` on an enchanted weapon can strip the enchantment and the test then finds no effect.
- An enchantment that calls `weapon.proc` for extra targets can call itself again. Guard it with a static flag (see `BetterBlocking.inRays`).
- A mod whose commits are mostly rule tweaks still lists its new items in mod-report. `git log --author=<name>` on a full clone (`git fetch --unshallow`) gives the change list in one screen.

## Lower case item names and hero damage in tests (2026-11-15, Pushpull PD)

- Mods that name items `A_New_Sword` need the picture copier to match lower case constants (fixed in `port-item.py`). A sheet with `WIDTH = TX_WIDTH / SIZE` is read from `TX_WIDTH` now, and constants written after the nested `Icons` class are found too.
- `hero.damage` in a headless test reaches `GameScene.resetKeyHold` and throws. Set `hero.damageInterrupt = false` before each call, also before damage that bounces back to the hero.
- (2026-11-15, Pushpull) A mod talent that raises an item's level for a while by calling `upgrade()` and `degrade()` also uncurses armor and fills seals. Port it as a bonus in `Armor.buffedLvl` or `Ring.buffedLvl` read from the buff instead. A mod that moves a monster with `sprite.move` before setting `pos` stops headless at `CharSprite.worldToCamera`, set `pos` first. Pushpull's hero talent icons use 110000 plus the mod's number.

## A new level that replaces a shuffled floor (2026-11-16, Prismatic PD)

Prismatic's puzzle floors replace the shuffled world on floor 3, 8, 13 and 18. That quietly broke `ReforgedChallengeTest`, which builds floor 3 for sixty seeds and counts the rooms it finds, because a fifth of those floors were suddenly a puzzle with no rooms at all.

Before starting a full check on a level that can replace a normal floor, grep the tests for the depths it takes (`grep -n "depth = 3\|depth = 8\|depth = 13\|depth = 18" scripts/test/*.java`). Any test that builds one fixed depth many times and counts what it finds needs a line that skips the new level. Also make `WorldShuffle.shuffles(depth)` false for that floor, or `WorldShuffleTest` fails with "shuffled floor is not a known world".

## A mod written against an old Shattered may be half in our base already (2026-11-16, Added PD)

Mods from 0.9.x often added what Shattered itself added later. Added PD's Cleric, its Warden
subclass and its Cleric talents are all in our 4.0.2 base, so two thirds of its port was already
done. Before planning a batch, read the survey's "Heroes, talents and rules added inside Shattered
files" row and grep our `HeroClass`, `HeroSubClass` and `Talent` for each name. What is left is the
real port. For Added PD that was one hero, the DM-301.

A hero class whose mod only wrote tier 1 talents borrows Shattered's tiers 2 and 3 from the nearest
hero, as the Torment Archer did, and a mod hero with no class armor borrows that hero's armor and
abilities too. A talent that does nothing in the mod is left out, not ported as a dead row.

## Mod source layouts and scoped skip lines (2026-11-16, Moonshine PD)

`renames.mod_package_dir` now tries `core/src/main/java`, `src/main/java`, `java`, `core/src` and
`src`. If a copier says "not found in the mod" for every class, print `mod_package_dir` for that mod
first, the layout is the usual reason.

`port-skip.txt` lines can be scoped, `reforged:Gun` binds only while Reforged is ported. A bare name
blocks that class in every mod, which is almost never what a skip means. Scope new lines.

## When a port lands with no text or no pictures, it is the layout (2026-11-16, Moonshine PD)

Three tools look for the mod's files by path, and each one knew a different set of layouts:
`renames.mod_package_dir` (code), `port-itemsprites.py` (ItemSpriteSheet and items.png) and
`port-strings.py` (messages). All three now also know `core/src` and `android/assets`. If a port
comes out with placeholder text or "EMPTY CELL" pictures, run `find <mod> -name items.properties`
and `find <mod> -name items.png` first. Never write a description by hand before checking whether
the mod wrote one.

## A mod's "new monsters" may be Shattered's own (2026-11-16, Flashcard PD)

`survey.py` calls a class new when it differs from the base Shattered it was diffed against. A mod
that edits Slime, Snake or Necromancer therefore shows them as new, and `port-mob.py` will register
them in `ModRoster` as that mod's monsters. Check every monster name in a batch against our own
`actors/mobs/` before running the copier, and delete any roster line that names a Shattered class.

## fastjavac OK does not always mean check.sh compiles (2026-11-16, Flashcard PD)

`fastjavac.sh` builds against the Gradle cache jars, `check.sh` can build against the official
Shattered jar and its libs instead. A mod class that imports something only one of them carries
(Flashcard PD's `org.json`) compiles in the first and fails in the second. If `check.sh` fails at
"compile" with "package X does not exist" right after a clean fastjavac, the import is the reason.
Replace that use rather than adding a jar, a ported mod rarely needs it.

## Two batches in parallel both grow items.png (2026-11-16, Flashcard and Lustrous)

Agents in worktrees each call `port-itemsprites.py`, which appends to `sprites/items.png` and writes
`ItemSpriteSheet` constants at the next free cell. Both pick the same cell, so the merge conflicts
on a binary file and on the constant block. Resolve it like this: keep the branch you merged into
for both `items.png` and `ItemSpriteSheet.java`, drop the incoming constants, then rerun
`port-itemsprites.py . ~/mod-sources/<key> NAME NAME ...` for the incoming batch so its pictures land
in fresh cells. Never hand merge the two constant lists, the numbers will not match the picture.

## English text for a mod written in Chinese (2026-11-17, Greedy PD batch 2)

`port-strings.py` copies nothing from a mod whose English bundle is empty, so the text has to be
written. Do not retype Shattered's descriptions, and do not paste them through your own context.
Most of these monsters are a Shattered monster with one trick added, so write a spec for
`scripts/base-strings.py`:

```
custom.ch.mob.sewer.crabh = actors.mobs.crab | Drains your food and leaves you weakened.
custom.ch.mob.prison.guardh.scorpion = actors.mobs.guard.scorpion
custom.ch.mob.prison.dm100h$skylightning.ondeath := Watch out for the lightning!
```

The first form copies the base's `.name` and `.desc` and appends the ability line after a blank line
(`|n` joins with a single newline), the second copies one key as it stands, the third writes the text
given. Keys already in the bundle are left alone, so a spec can be rerun, and `--dry` prints what it
would add. Read the mod's `*_zh.properties` for the ability line and translate only that line. Keep
the spec in `build/<key>/strings.txt` so the next batch can copy its shape.

Two paths to remember. The message bundles are in `core/src/main/assets/messages/`, not `resources`.
And `Messages.get` walks up to the superclass when a key is missing, so a nested monster like
`SkeletonH$RevivedSkeleton` needs no text of its own.

One real failure came out of the same batch, and it is worth knowing by shape. A monster that fires
`MagicMissile.boltFromChar(sprite.parent, ...)` from inside `die()` fails the arena with
`Group.recycle ... because "group" is null`, because a sprite that is not on a scene has no parent.
That is a bug in the ported code, not a headless limit, so do not baseline it. Wrap the bolt in
`if (sprite != null && sprite.parent != null) { ... }` and leave everything the bolt's callback does
to the visible case. Guard the cell too, `Dungeon.level.randomRespawnCell` returns -1 on a full floor.

## What the task calls a thing is not what it is (2026-11-19, Greedy's MultiWielding)

TASKS.md had "the MultiWielding hero" waiting as the last of Greedy PD. It is not a hero. It is a
combat system, extra weapon fields on `Belongings` and an attack that swings all of them, and the
file that carries the name is a 221 line helper in `actors/hero/`. Nine of the mod's files touch it
and seven of those are Shattered's own.

Spend the first three greps on what the thing actually is before planning anything:

```
grep -rln "<Name>" --include=*.java ~/mod-sources/<key>      how many files, and whose
grep -rc  "<Name>" --include=*.java -r ~/mod-sources/<key>   where the weight sits
grep -n "class <Name>\|extends\|public " ~/mod-sources/<key>/.../<Name>.java | head -30
```

A name that only shows up in Shattered's own classes is a system, not content, and a system needs a
decision from Onyx before any code is written, because it changes every run. Ask it as one question
with a recommendation. For this one the answer was to hang the whole thing on the mod's artifact,
so a run plays exactly as before until that artifact is found.

Second thing worth keeping. Before copying a mod's extra equipment fields, look for what this game
already grew. Ryuse's PD left a whole extra slot framework in `Belongings` (`extraArmors`,
`extraHelmets`, `extraRings`, `extraArtifacts`, `freeExtraX()`, `inExtraSlot`, `clearExtraSlot`,
all gated on `ModsUnlock.locked()`, with the `WndBag` row and the Equipment Page reading them).
Adding `extraWeapons` to it took one line in each of nine places and brought bundling, the lost
inventory debuff and both windows with it. Copying the mod's own `weapon2/3/4` would have meant
touching every one of those by hand.

## Anchor an edit spec on grep output, never on what a tool result printed (2026-11-19)

`tail` and `sed` output of a markdown file can reach you with bold markers the file does not have,
so an anchor copied out of it fails with "old text not found" on a line you can see. The same goes
for an anchor that skips a block in the middle, Shattered's own code often has one where the mod
has none. `scripts/edit.py` now says which it was, so read its hint instead of grepping again. Take
anchors from `grep -n` and check whitespace with `cat -A` when tabs are in play.

## A buff the mod never reads (2026-11-19, Greedy PD batch 5)

Mods ship buffs whose effect lives only in the description. They are declared, given an icon, handed
out all over a fight with `Buff.affect`, and nothing anywhere asks whether they are on. Greedy had
five at once: `IgnoreArmor`, `ZeroAttack`, `PositiveBuffProhibition`, `ThornsShield` and the king's
amulet buff `DamageCheater`. Grepping the name finds hits in half a dozen files, so they look wired
up. Every hit was the buff being handed out.

Run `python -I scripts/mod-unused.py <key> [Class ...]` on a batch's helper classes before porting
them. It calls a class inert when every mention outside its own file is an import, a
`Buff.affect`/`prolong`/`append`, or a `Buff.detach`.

When one turns up, decide and write the decision into the file's header comment. Either wire it so
it does what the description says, or leave it out. Shipping it as written means shipping a lie on
the buff bar. Where the wearer is one of your own ported classes, do it there (an
`attackIgnoresArmor` override, a check in the boss's own `damage`), with no change to Shattered.
Only reach into Shattered's own code when there is nowhere else, and then it is one line behind
`ModsUnlock.locked()`, the way `ZeroAttack.apply` sits in `Char.attack` and
`PositiveBuffProhibition.blocks` in `Buff.attachTo`.

## Replacing a floor that the ending runs through (2026-11-19, Greedy PD batch 6, floor 25)

Search words: floor 25, amulet, ascension, activateTransition, HallsBossLevel, win, ending.

Greedy's hard Yog arena replaces floor 25. Its level class overrode `build`, `seal` and `unseal`
and nothing else. Shattered's own `HallsBossLevel` also overrides `activateTransition`, and that
override is the whole ending. It is what offers the ascent when a hero walks back up to the
entrance carrying the Amulet, and without it the hero just goes to floor 24, never gets
`AscensionChallenge`, and the run can never be won. No test catches this, and the arena passes
`check.sh` and `BossArenaTest` without it.

The rule. Before a ported level replaces one of Shattered's own, list every method Shattered's
level overrides and account for each one the mod's level does not. `playLevelMusic` is the one
that is merely missed. `activateTransition`, `restoreFromBundle` and anything that hands out a
quest item or a win are the ones that break the game quietly.

Floor 25 in particular owes:
- `activateTransition`, copied from `HallsBossLevel`, for the ascent offer.
- `playLevelMusic` with `HallsLevel.HALLS_TRACK_LIST`, `Assets.Music.HALLS_BOSS` and
  `HALLS_BOSS_FINALE`, ending in `THEME_FINALE` after the boss falls.
- A `die()` that does what `YogDzewa.die()` does. `GameScene.bossSlain()`, the boss challenge
  badge, `Statistics.bossScores[4]`, `Badges.validateTakingTheMick(cause)` and
  `Dungeon.level.unseal()`, which is what opens the way down to floor 26 and the Amulet.

## A level that builds something it then makes unreachable (2026-11-19, Greedy PD batch 6)

Search words: passable, avoid, create, portal, well, unreachable.

`YogRealLevel` built eight teleport wells, wrote three full maps of where each one leads, handled
them in `occupyCell`, and then set `passable[well] = false` in `create()`. The hero could never
step on one, so none of it ever ran. It reads as finished code.

When a ported level sets `passable`, `avoid` or `solid` by hand after `super.create()`, work out
which characters are meant to stand on those cells. `avoid` alone keeps mobs off without shutting
the hero out, which is almost always what was wanted.

## Traps and the worktree guard (2026-11-19, Lustrous PD)

- A bare trap word in a Bash command (grep pattern, file name, `TRAP`) is refused in a worktree
  agent, because the guard reads it as the shell builtin. Use the Grep or Glob tool, or `[t]rap`.
- A ported trap with no world to place it goes in `Bestiary.TRAP`, which puts it in the sandbox
  trap list and the journal. Leave Shattered's own trap lists alone.

## Ring icons (2026-11-23, Fellow batch 4)

- A ported ring's `icon = ItemSpriteSheet.Icons.RING_X` lives on `sprites/item_icons.png` (8x8 cells,
  16 per row, rings in row 0). port-itemsprites does not copy it. Find an empty cell in our sheet
  with PIL (`crop(...).getbbox() is None`), paste the mod's cell there, and add the constant and its
  `assignIconRect` to `ItemSpriteSheet.Icons`. Row 0 cell 12 is Xun's vision, 13 is Fellow's skill.
- Mob raw part drops. `Mob.food` and `foodChance` exist (Fellow batch 1). Our `foodChance()` scales
  by 0.05, so a mod override that returns a flat chance becomes `foodChance = flat / 0.05`.
- A new ring in `Generator.Category.RING` needs a new gem in `Ring.gems` (and `items.rings.ring.<gem>` text),
  or every run start fails with IndexOutOfBounds in `ItemStatusHandler`. Copy the mod's `RING_<GEM>` picture.

## Mod "hero classes" that are subclasses (2026-11-23, Fellow PD)

Before planning a hero batch, read the mod's `HeroClass` enum lines. Fellow's chief and magician were a third subclass for the Warrior and Mage. Add them through one helper (`FellowPD.withSubclasses`, chained after `ElementBuff.withTraveler` in `HeroClass.subClasses`), not new classes. Tests that count subclasses (`RearrangedReworkTest`) must skip the extra ones. A mod challenge with no free bit goes in as a game mode. Check that every copied dish's `Recipe` is listed in `Recipe.java`, port-item does not register them.
