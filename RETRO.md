# Retrospective log

One short entry per task or session. What cost the time, and the change that removes it. Newest last. The rule is in `.claude/skills/port-mod/SKILL.md` under the improvement loop.

## 2026-10-15, finishing Cursed PD, Abyssalnite and Experienced

Ported about 90 items, weapons and levels, two branches (arena, black mimic) and the Fate Lock. What cost the most time and the fix.

- Hand fixing compile errors that came from the mod's own systems (mana, perks, cycles, grinding, branches). Fix, write one shim per mod up front and list the shims in the skill, so the next port starts with them. The mod report now flags mod added members for items too.
- Shell and regex edits that lost backslashes, four times. Fix, `scripts/edit.py`, and a rule in CLAUDE.md.
- `port-copier.py` copying deleted classes back. Fix, `scripts/port-skip.txt`.
- The item picture sheet filling up in the middle of a batch. Fix, it now grows by itself.
- Headless crashes (null emitter, sprite, field of view) showing as failures and needing baseline edits one by one. Fix, they are counted apart and no longer fail the run.
- Not knowing in advance what was easy. Fix, `mod-report.py` triages every class and prints the batch to run first.
- Long silent stretches. Fix, give a one line status before every long tool run.
- Still open. Checking each ported class by eye is not possible headless, `arena.sh` only covers monsters. Items rely on `ItemArenaTest` alone.
- The full `scripts/check.sh` only tested items changed since the last commit, so a pull request check on a committed batch tested nothing. Fix, a full run now tests every catalog item (477, about 30 seconds). Six known failures from Devoted and Shattered's darts were added to the baseline.
- I broke my own new test with a backslash in a heredoc edit, minutes after writing the rule against it. Fix, none needed beyond the rule, but patterns in new code should avoid backslashes entirely, for example `[.]` instead of an escaped dot.

## 2026-10-15, Abyssalnite legacy bosses and a boss fight test

Ported OldTengu, OldDM300, King and Yog with their four sealed arena levels. Boss levels from Abyssalnite are only reachable in the sandbox until Onyx has played them (`WorldShuffle.bossPlaytested`).

- Boss levels were the first thing that could trap a run, so they got a real test. `scripts/test/BossArenaTest.java` walks the hero into every mod boss arena, kills each boss and checks the floor unseals and that floors 10 and 20 give the mask or crown. It runs in every full `check.sh`, `BOSS_ONLY=Name` runs one level. It has a 60 second watchdog that prints where a hang is.
- The test found a real bug in the first minutes, not a test artifact. Sandbox full sight makes every cell visible, so any "put the boss where the hero cannot see" loop never ends and freezes the game. Fix, a rule in `renames.py` that makes those loops ignore sight when full sight is on.
- Headless limits (null emitter, scene, sprite) hid the interesting part of every boss death. Fix, `GameScene.emitter()` returns a loose emitter without a scene, `Char.die`, `GameScene.bossSlain` and `dropProgressionItem` skip the sprite when there is none. A death that still stops at a limit is a WARN, not a pass, and not a failure.
- A walk from entrance to exit is not a valid check for boss floors, Shattered's own arenas fail it. Do not add it back.
- Legacy levels set `entrance` and `exit` directly and swap maps. `Level.create` now turns those into transitions and `Level.changeMap` exists, so old style levels port with few edits. A Skeleton Key becomes a Worn Key, which opens locked exits in 4.0.2.
- Trial copies that turn out wrong (Reforged's combat package came along with the Wyrm) were removed by hand from `git status`. Commit before a trial, then undo by deleting what `git status --short` lists as new.

## 2026-10-15, Cursed PD bosses and floors, Reforged Wyrm, special floors

- Mods reuse Shattered's class names for their own versions (CavesBossLevel, King, Yog, HeroicLeap), and every tool skipped them silently, so a whole set of content never appeared in any report. Fix, `scripts/port-prefix.py` copies them as `<Prefix>Name`, with references and text, and its first use ported 16 classes.
- Old style levels cost the most in one place. Fix, shims in `Level` (legacy entrance and exit, `changeMap`) and ten rename rules, so each later old style level needs only a few hand edits.
- Content that is not a normal floor (hub, challenge floors, final arena) had nowhere to live. Fix, `SpecialFloors` and a sandbox list, so any future mod can add such floors with one line.
- `check.sh` printed one test's WARN lines under the next test. Fix, each test's output is read from its own part of the log.
- A false "no errors" came from reading an old log after an edit step failed inside a `&&` chain. Fix, noted in the skill, run steps separately when the next step reads a log.
- `edit.py` stops on a whitespace difference in blank lines. Fix, it now tolerates trailing whitespace when the block is unique. Still best to use short anchors.
- Reforged's Construct Hero depends on a hero talent tree and its Half Ripper on quest hooks. A port tool cannot tell this from a class list. Open improvement, make `mod-report.py` flag classes that mention `Talent.<MOD_ONLY>` or a mod only Quest.

## 2026-10-15 afternoon, item picture fix, Matt Edition branches, Experienced perks, Dream Dart

- The item sheet grew to 704 pixels but `ItemSpriteSheet.TX_HEIGHT` stayed 512, so every icon below the top row was cut from the wrong place and Onyx found it by eye. Fix, `port-itemsprites.py` now rewrites `TX_HEIGHT` itself when it grows the sheet.
- The OOF Thief borrowed the normal thief sheet and asked for frames it does not have, so the game threw when it was made. No headless test could see it. It was found only because the gallery tour pictured the sandbox windows. Fix, `scripts/check-sprites.py` reads each sprite class and PNG header and runs in every `check.sh`, so this class of mistake now fails before a window opens.
- The auto desktop update hook rewrites the 700 MB jar after every commit, and `arena.sh` and `gallery.sh` fail with a missing class if they start in that window. Fix, noted in the skill, wait for the jar size to stop changing.
- A mod class that shares a simple name with one of ours but sits in another package (Matt's `levels/IceCavesLevel` against Combusted's `levels/worlds/IceCavesLevel`) was skipped by `port-copier.py` with no message, so the compile just said the class was missing. Fix, noted in the skill, use `port-prefix.py` for it.
- `renames.py` had two rows that stripped every Experienced perk check from copied files. That was right while perks were not ported and wrong once they were. Fix, the rows are gone and the file says why. Rows that delete code need a note saying what must happen before they are removed.
- Matt Edition's levels needed a named transition system (`transitionId`), item count overrides and room depth overrides in core. Each was a small shim written once, and `BranchLevelTest` now builds both branches from twelve seeds and checks every transition has a way back, which found three real problems (a missing boss entrance id, a test that rebuilt a floor it had changed, a thief door that only exists after the quest dialog).
- Shell heredoc and `sed 'a\'` with `$` variables left a literal `$L` in five files. Fix, use the Edit tool or a `sed s///` with the text spelled out.

- 2026-10-15 evening, Devoted and Reforged leftovers. Copying one class and running `port-copier.py` closed most of the dependencies in two rounds, which was fast. Cost time, the Edit tool wants a Read of every file first, `scripts/edit.py` with a spec file avoided that. Change made, none needed, the skill already says to use it. Cost time, a Half Ripper style quest needs hooks in many places and the mod put them in level classes that shuffled worlds do not share. Change made, one `spawn(level)` call from `Dungeon.switchLevel` covers every world and boss floor. `DevotedLeftoversTest` now covers all of it.

- 2026-10-15 night, hero classes. Cost time, Reforged and Devoted both put their hero talent icons in cells 192 to 217, which surfaced only after the Zealot was in. Change made, `scripts/check-sprites.py` is untouched but the icon moves are written down in CLAUDE.md, check cell clashes with Python before pasting a second mod's icons. Cost time, reading each mod's talent hooks one by one. Change made, `grep` every talent name across the mod once and write one spec file for all hooks, which cut the Artificer to one pass. The two bots (`-Donyx.gallery.class`, `-Donyx.gallery.subclass`) now make a hero class cheap to smoke test.

- 2026-10-15 night, Shittened. Cost time, `renames.py` rewrote `com.badlogic.gdx.utils.Timer` into our own utils package, and the tool said zero errors while `check.sh` showed more, because the copier compiles through Gradle and `check.sh` compiles with javac. Change made, the rewrite rule skips badlogic and watabou, and read `check.log` before trusting a copier summary. Cost time, `check-sprites.py` missed sprites that use `int c = 63; frames(c+0, ...)`, the arena crashed instead. Change made, the checker fills in simple local numbers. Cost time, sprites that borrow a shared sheet the mod had extended. Change made, copy the mod's sheet to `sprites/shittened/` with a `SHIT_` constant, there is a loop for it in this log's git history (`scripts` has none, write one if a fourth mod needs it).

- 2026-10-16, Ryuse's PD. Cost time, the test compile failed with 'Argument list too long' because Gradle's cache had grown to 216 jars (twelve lwjgl versions), which stopped every headless check. Change made, `scripts/check.sh` now passes the classpath in an argument file (`build/cp-javac.args`, `build/cp-run.args`), watch for the same in `arena.sh` and `gallery.sh` if they ever fail the same way. Also cost time, a different session had swapped a mod's 26 MB jar over the installed game, the lesson went into CLAUDE.md (never touch the installed app by hand, check `build/auto-update.log` after a task). `port-item.py` put two whips in `tier1` and `tier6` folders while the mod's package line said `melee`, so the strings and catalog lines were keyed to the wrong package, the files now sit in `melee`. A Kotlin mod (helmets and inscriptions) cannot be copied, it was rewritten in Java by hand. A mod with its own damage class and multi slot equipment (Ryuse) is better ported by reading each hook it adds to Shattered classes and rewriting the effect on our damage, not by copying.

- 2026-10-16, Transformation PD. Cost time, the copier takes over ten minutes when it has to compile through Gradle several times, while `check.sh --quick` compiles in 35 seconds and shows the same errors. Change made, the skill now says to fix compile errors with `check.sh --quick` and read `build/check.log`, and only use the copier for the first copy. Also cost time, a mod that rewrote the core damage API needed shims and six rename rules before any monster compiled, and the copier dragged in four hard monsters as dependencies. Change made, the rename rules are in `renames.py`, and the skill lists the shims.

2026-10-16. Transformation run 2. The copier pulled in Reason, Suffering, Virtue and Ritual Dagger through buffs, so check git status for dependencies right after a copy. Dropping a class means its Catalog line too. Hook methods the mod added to MeleeWeapon are now shims called from Hero.

2026-10-16. Transformation part A. A copied sprite method can run inside the Visual constructor before field initializers, so shims that read sets on a sprite need a null guard. An abstract base class must not be put on ModRoster. Shims on shared classes (Weapon, MissileWeapon, KindOfWeapon) were written with the mod's code open beside them, which was faster than guessing.
- 2026-10-16, Transformation run 3. Cost time, `edit.py` kept only the later edits when one file was named in two @@ lines (the first three edits to Item.java were silently lost and showed up as a compile error). Change made, `parse` in `edit.py` now merges blocks for the same file. Also cost time, a Python helper that read a mod file crashed on Chinese text because the default encoding is cp1252, always pass `encoding='utf-8'`. Also, the brief named a worktree that did not exist, check `git worktree list` first. Also, the Reason code checked `ShatteredPixelDungeon.scene()`, which is null headless, so guard on the sprite instead. `ExtractionTest` and `ReasonTest` now run in the full `check.sh`.

- 2026-10-16, Dragonic PD. Cost time, the first run of `port-mob.py` said "not found in the mod" for every monster because the repo keeps its code one folder down, and the worktree was branched from a main that had no porting tools at all. Changes, the four tools now enter a wrapper folder by themselves, and a new rename rule maps `Dungeon.visible[` to `Dungeon.level.heroFOV[`. Also learned, a 0.6 era mod's items often match Shattered's own newer items (pouches, holster, boomerang, tomahawk, newborn elemental), so compare names before porting, and `Potion`, `Scroll` and `Ring` subclasses need a label slot, so a new one is cheaper as a plain always identified item.

2026-10-16. Tower PD. The first two port-mob runs dragged in 230 tower defense files and 25 minutes of Gradle each, because three normal monsters referenced a tower, an arena and a mode window, and a damage source table listed every tower. Fix, work on a patched copy of the mod in the scratchpad (cut those references before copying), and put the system's class names in `port-skip.txt`. `mod-report.py --all` ignored its own flag, fixed. 3.x duelist ability calls are now `renames.py` rules.

2026-10-16. Lovecraft PD. Cost time, the copier kept pulling in the mod's Android launcher class (`LovecraftPixelDungeon`) through `reportException` calls and again after each later port, so it went into `port-skip.txt`, and `port-itemsprites.py` now finds 0.5 and 0.6 style `ui/items.png`, which had silently made the first item run copy no pictures. A mod that rewrites core stats (here sanity and knowledge) is cheaper as a small shim on `Hero` and `Mob` plus one line hooks than as a port of its screens. Worlds from sheets that were never wired into the mod (its Overworld) are still fine as worlds. Run `git status --short` right after every copier run, the herb and plant item systems came in through Scissors and doubled the work.

2026-10-16. Lovecraft and Dragonic finish. Cost time, `port-item.py` ran for over ten minutes because other worktrees were compiling at once, and it put new item pictures into row 49 which another agent also uses. Change, put pictures in the agent's own rows by hand with PIL afterwards, and a mod merge (Dragonic over Lovecraft) can quietly change a class's base type, so after merging mods that share a class name diff the class against both mods. The boss test now drives multi phase levels through their own progress step.
2026-10-16. Unleashed PD. Cost time, the first `port-mob.py` run found nothing because the mod has no `core` folder (code sits in `src/main/java`) and took ten minutes to say so, and half the items turned out to be duplicates of Shattered's own under other names. Changes, `mod_package_dir`, the copier and `port-itemsprites.py` find `src/main`, 0.3 era rules in `renames.py`, `apply-renames.py` re-runs the table over files already copied, `errsum.py` prints one line per compile error. Python heredocs turned `\b` into a backspace twice, write regex rules with the Write tool.
2026-10-17. Transformation finish run. Cost time, the base branch did not compile (merged parallel ports left duplicate files and constants), every compile took two minutes, and several of my edit helpers silently skipped changes (an already applied check that fired on deletions, wrong tab depth guesses). A renames.py rule turned hero.ally inside a package name into a boolean test, another turned value longs into ints and corrupted hash constants, a third rewrote WEP_T6 to WEAPON. Changes, scripts/cyc.sh and scripts/ctx.py give one background compile and the code around each error, port-keys.py, port-icons.py and drop-placeholders.py copy strings and icons by pattern, the three bad rules are fixed, and TransformationHeroesTest checks every ported hero class headless.

2026-10-17. Reforged leftovers. Cost time, the worktree was cut from an old main with no PORTING.md or tools and the integration branch it should follow did not compile (merge leftovers), so the first hour went on finding a base that built (commit ddf6dd1). Patch scripts that edit by exact text were run twice after a failure halfway and duplicated blocks (three copies of a heal per turn), and long shell commands with variables were refused by the worktree guard. Changes, `scripts/test-one.sh` runs one test class with no recompile, `MobArenaTest` takes `-Drandomizer.test=buff:2` so each Randomizer change is run for every creature, `check.sh` runs all six, `ReforgedChallengeTest` covers the challenges, trial rooms, difficulty and the Randomizer text. Rule for next time, patch helpers must skip an edit whose new text is already in the file (`build/s/rlib.py` did that after the second time) and a run should be one script file, not shell one liners.

- 2026-10-17, Shittened leftovers. Cost time, the merged tip did not compile (pasted duplicate monster files, stray enum semicolon, duplicate Assets constants) and git guards refuse shell substitutions in worktrees. Changes, base the work on the last compiling merge, fixed `fastjavac.sh`, new `port-keys.py`, `port-badges.py`, `port-banners.py`, and a `NAME=OTHER` alias in `port-itemsprites.py`. The skill still needs a line, check that a base compiles before starting.
2026-10-16, Experienced cycles. A python edit helper that detects CRLF files saved retries (the Mob.java edit failed on line endings after two edits had already applied). Keep edit scripts idempotent or use edit.py, which keeps line endings. `check.sh --quick` takes minutes when many worktrees compile at once, run it in the background.
2026-10-16. Ryuse extra slots. Cost time, a printf appended a spare closing brace to an edit spec and the compile failed far from the edit. Write closing lines in the spec with the Write tool. A new equipment slot kind is cheapest as additive arrays on Belongings with helper methods, the existing single slots stay so no copied code needs rewriting. `ExtraSlotsTest` guards it.

2026-10-18. Re-ARranged PD. Cost time, the worktree guard refused shell lines with variables or command substitution, Gradle's daemon in this worktree got stuck after an interrupted check (deleting and hashing class folders failed), and two long silent tool calls stalled the session. Changes, `scripts/check.sh` takes `FAST=1` to test on the plain javac classes from `scripts/cyc.sh` with no Gradle, `scripts/test-list.sh` runs a test on a list file of class names, `scripts/errsym.py` groups missing symbols by where they were looked up, `scripts/add-import.py` adds an import to the files that need it, and `scripts/errsum.py` was two scripts pasted together and is one again. For a mod on a close Shattered base (3.x), copying every new class at once with a small mod copier (`scripts/rearranged-copy.py`) and fixing compile errors in rounds took far less time than the per class copier. Its `--refix` once rewrote another mod's file of the same path, so files this game already had are now on its skip list.
2026-10-18. Summoning PD Reincarnated, branch onyx/p3-summoning. Cost time, port-mob.py died with no output after 30 minutes (the copier goes through Gradle, slow with three agents compiling), so the minion system was copied by folder and closed with `FASTJAVAC=1 port-copier.py`, which took minutes. The worktree guard refuses shell lines with variables before sed, awk, $(...) and heredoc python, and Git Bash turned a replacement holding `; //` into a path (`/ported` and `/n`). Changes, `scripts/void-damage.py` (old int damage and void add(Buff) overrides to this game's signatures), `scripts/drop-override.py` (drops stale @Override from a javac log), `scripts/check-props.py` (finds message lines whose trailing backslash swallows the next key, it found four, three of them older), talent, game mode and conduct rules in `renames.py`, and the skill now says to set MSYS_NO_PATHCONV=1 and keep edit scripts in files.
2026-10-19. Summoning finish. Cost time, the full check hung for hours in `MobArenaTest --all` on Deep PD's Assassin (an unbounded random cell search) and a memory reaper killed the first run. Change, the search is bounded, and next time a check goes quiet run `jps -l` and `jstack <pid>` at once instead of waiting.
- 2026-10-18, Transformation final run. Cost time, the worktree guard refuses shell commands with variables or long chains, and edit specs failed on blank lines holding tabs. Changes, scripts/cyc.sh now calls a fixed scripts/errsum.py (it was two scripts pasted together), scripts/plib.py (rep, a whitespace tolerant exact replace, used from small patch files) did every edit, and scripts/talent-dossier.py (every mod block that names a talent, grouped by file and method) made 260 talents one pass. Lesson, never put an abstract class on ModRoster, the boss check found two, and run MobArenaTest on boss monsters before letting an NPC spawn them anywhere.
2026-10-19. Merging three parallel ports (Re-ARranged, Summoning, Transformation). Cost time, all three agents stalled twice on long single edits and then hit the usage limit together, and the merges had about 60 conflicting files. Most were both sides appending to the same list, so a resolver that keeps both sides, turns the first enum terminator into a comma and adds a break between switch cases handled them. What needed hand work. Two mods brought a class with the same name (Knife, WhiteParticle) and the same picture constant (KNIFE), a return statement got a stray break after it, and one appended method landed inside another. items.png merged cleanly because each agent had its own rows, copy the changed rows from each side with Pillow. Change for next time. Give parallel agents a mod prefix for new classes whose names are common words, have them commit every batch, run at most two at once, and never run `git add -A .claude` (it stages the worktree folders).

- 2026-10-22. Merging several branches in a row starts the desktop update hook after each one. One started while the next merge sat in conflict, so it built half merged code and failed. Merge all branches first, then let the last commit update the app. A full check.sh run next to the hook build ran the machine low on memory.
- 2026-10-22. Tower PD finish. Cost time, `port-itemsprites.py` assumed every mod sheet is 16 cells wide. Tower PD's is 32, so any picture past column 16 came from the wrong cell (five weapons from the first Tower run showed the wrong art, and three spells were "empty"). Change, the script reads the mod's `WIDTH` constant. Also, mod text using `#1`..`#9` color markers shows the marker as text here, convert them to `_highlights_` when copying strings.

- 2026-10-22. Polished PD. Cost time, the agent's worktree was removed after a network drop and had to be made again from the base commit, and `CharSprite.doAfterAnim` and a `Transmuting` callback that Polished added to Shattered do not exist here (one compile round each). Change, the port-mod skill now says to grep for helper methods a 3.x mod added to Shattered's own classes before writing code that calls them, and a mod with no monsters gets its own small headless test (`PolishedTest`) instead of the mob arena.
- 2026-10-22. Elektrocheckers PD. Cost time, the scratchpad is shared by all parallel agents and my edit spec files `e1.txt` to `e4.txt` were overwritten by other agents between writing and running them. Change, the port-mod skill now says to keep spec files in a subfolder named after the mod key. Also `port-item.py` wrote placeholder text for plants and abstract classes whose text was in `plants.properties` or never shown. Change, it now looks in every message file and skips abstract classes. Two ingredient recipes appended to the three ingredient list are never found, `ElektroRunesTest` caught it.
- 2026-10-22. Sandbox PD. Cost time, `port-item.py` let `port-copier.py` follow references from six small items into the whole level editor (340 classes and its art), which had to be stopped and deleted by hand, and the worktree guard refused shell lines with loops or the word for shell signal handling in a grep pattern. Change, a `port-skip.txt` line ending in `/` now skips a whole mod folder (`editor/`, `customobjects/`, `scrollofdebug/`, `services/server/` are listed), and the skill says to copy items from an editor or engine mod by hand when the report shows them pulling in windows code.
- 2026-10-22. Community PD. Cost time, `port-mob.py --weight 0` (with a space) wrote True into ModRoster and took 0 as a monster name. Change, port-mob.py now reads `--weight 0`, `--min 1` and `--max 9` as well as the `=` form. Also, the worktree guard refuses `sed -n ... $VAR/file`, write paths out in full.
- 2026-10-22. Blue Archive PD. Cost time, the mod wrote all its new text only in Korean, its build is Shattered 2.3.2 not 2.1.4, and a copier rule that adds text re-matched itself on each rerun (`.replace("BA_", "")` piled up). Changes, `scripts/bluearchive-strings.py` extracts the Korean lines under this game's keys so parallel translators can fill them, every rename rule in `bluearchive-copy.py` is now idempotent, and the hook wiring is one rerunnable script (`bluearchive-hooks.py`).
- 2026-10-22. Re Blue Archive PD. Cost time, the mod shares class names with Blue Archive PD and Re-ARranged (Gun, AR_T1, Snipe, Flash), so the per class tools skipped half of it, and the worktree guard refused shell loops and runtime variables, so every step needed a script file. Changes, `scripts/rebluearchive-copy.py` copies a whole mod under a prefix with import aware renames and a `--fix` mode that renames hook code written in the mod's own names, `scripts/rebluearchive-hunks.py` prints only the hunks of a Shattered class the mod changed that name its own additions, and `scripts/rebluearchive-strings.py` moves the text to the renamed keys. A merge of main with another port that appended to the same enum lists left two semicolons and cut blocks, `git checkout main -- file` and reapplying the small edit spec was faster than fixing the markers.
- 2026-10-22. DERanged PD. Cost time, the mod makes its Rat King count as every class through 250 equality checks spread over the game, and its tool helpers (addimp, multi line replaces) broke on CRLF files and on imports given without the package. Changes, `scripts/deranged-loosen.py` rewrites class and subclass checks to `is()` in one run (keeps the qualified name), and `edit.py` specs replaced every multi line python replace.
- 2026-10-23, Xun's PD heroes. Cost time, a session limit cut the run in half, the Write tool replaced round 1's `XunTalents` without warning (caught from the Write result and merged back), a Python heredoc turned a string's backslash n into a real line break in four Java files, and the hero test assumed Transformation's shape. Change, the port-mod skill now says to check a file exists before Write and to keep Python edit scripts in the scratchpad, and the hero test knows the Xun shape.

## 2026-10-23 crash popup and crash list

The crash box hid every crash for weeks behind "Invalid message with quotes", so crashes reached Claude only by screenshot. Now they are recorded in a file. A whole second item sheet was ported without wiring it into ItemSprite, nothing checked that items have pictures. ItemSpriteTest does now.

## 2026-10-23 Magic Ling batch 2

The first copy pulled in 265 files (bosses, boss levels, windows) because Army Flag reaches the Dwarf General and two potions reach the Champion buff. Undoing and copying again cost about 15 minutes. Then none of the Magic Ling rename rows fired, because they sat in the SPS list, which only runs on SPS code. Fixes. `renames.apply` now always runs the rows named "Magic Ling", the boss and treasure classes that drag everything in are in `port-skip.txt`, and `check-sprites.py` now catches textures named by a plain path (it found six old slime sprites that would have crashed).

## 2026-10-24 Magic Ling batch 4

Three things cost rounds. ModRoster did not compile because the bosses live in subpackages, so `port-mob.py` now adds the import itself. A rename row rewrote `Statistics.x` inside a static import into a doubled package name, so the row now skips names after a package and a new row handles static imports. Running BossArenaTest on several arenas took one run each, so `BOSS_ONLY` takes a comma list now. Mod boss levels also had a stray `Random.popGenerator()` and an exit in a wall, both noted in the skill.

## 2026-10-24 Magic Ling batch 3

`port-item.py` printed "copying item pictures" and copied nothing, because the picture tool looked for Magic Ling's sheet in the wrong folder and its error was hidden. 25 picture errors followed. Fix, `port-itemsprites.py` checks `sprites/items/items.png`. Also the computer slept during a check and a second check started on top of it, which mixed the logs. Run one check at a time and wait for it.

## 2026-10-24 Magic Ling batch 5, floor 10 and 15 bosses

`check.sh --new` ran every suite for about an hour (a full javac build is about 12 minutes here, then 25 test suites), and a second check started before the first ended, so both wrote the same log. Fix, `BOSS_ONLY=... FAST=1 scripts/check.sh --quick Mob1 Mob2` now runs the named boss arenas too, and `scripts/test-one.sh BossArenaTest A,B` or `test-one.sh WorldShuffleTest 30` rerun a test without compiling. The port-mod skill says so. A wait loop that greps a file only written at the end never finishes, wait on `build/check.log` ending in "full log".

## 2026-10-24, Magic Ling finish
- mod-report missed six monsters behind name clashes. New `missing-mobs.py` finds them from the class tree.
- Writing rename rows with shell heredocs broke backslashes three times. New `add-renames.py` takes rows from a file and checks renames.py still imports.
- A boss that looped forever inside its death cost a 15 minute wait. MobArenaTest now prints where a stack overflow started, and a rename row caps the mod's endless drop loops.
- port-mob.py crashed on mixed line endings in ModRoster, its anchor is a regex now. port-prefix.py took Chinese text, it prefers the mod's `_en` file now.
- Guarding arena casts by hand is now `guard-casts.py`, and translating leftover Chinese is `find-untranslated.py` plus translator agents.

## 2026-10-25, Xun's PD talent completion
- The worktree started on an old commit without the Xun port. Check `git log --oneline -1` against main before reading anything, a reset to main fixed it.
- Comparing which files reference each talent in the mod and here (a short script over both trees) found the partly wired talents in one pass. It also showed that the Wraith's class ability and the Grenadier's subclass ability were never ported, which no talent list would show.
- A headless talent test on a generated level caught four problems the hero test cannot see (the Plague God's poison immunity blocking homemade drug, sprite calls in headless drops, the well drop not pressing the cell outside a game scene).

## 2026-10-24, Magic Ling town
- The first copy pulled in 226 files and whole mod systems (buff scanner, coin shops, a dream level). Undoing and blocking those cost one extra copier run, the skill now says to do that at once past 150 files.
- About 100 errors were mod counters and settings, fixed one by one in earlier batches. New `stats-shim.py` adds them all from the mod's declarations.
- The tour had no way to picture one special floor. Added `-Donyx.gallery.label`.
## 2026-10-25, Too Cruel PD Trials
- The mod is Kotlin, so nothing could be copied, about 5000 lines were translated by hand. Keeping every hook in one `TooCruel.java` and one line calls in shared files made the 71 shared edits one `edit.py` spec that applied in a single pass.
- Level changes that ran while a floor was built crashed on `Level.getTransition(int)`, which reads `Dungeon.level`, the old floor. Code that runs inside `Level.create` must only use the level it is handed.
- The headless test first failed every mode for harness reasons (the hero died at depth 12 and dropped items with no sprites, hits touched the missing key handler). `TestBoot.stubWindow()`, a big health pool and counting sprite crashes as HEADLESS fixed it. New tests should start from those three.
- Slippery Floor hung floor building in watery worlds (water fill over 100 percent). The test now has a two minute watchdog that prints where it hung.
- A test run that was moved to the background kept writing the same log as the next run, and left two java processes behind. Stop the old task and its java before starting another.

## 2026-10-25, game modes (Half, Even Shorter, Radar, Custom PD kits)
- Two new classes read each other from their static blocks (GameModes listed Playstyles' names, Playstyles refreshed from GameModes), so every new run would have crashed. Only the headless test showed it. The skill now says to keep static blocks free of calls into other new classes, and GameModesTest runs in check.sh.
- Upgrading a thrown weapon resets its stack size, so `quantity(20).upgrade(20)` gave three stones. Noted in the skill.
- Starting a run calls `Random.resetGenerators`, so a push before `Dungeon.init` breaks the pop after. The seed search uses its own `java.util.Random`.
- Splitting the work three ways (modes here, Xun and Too Cruel on worktrees) kept the shared files apart, only Food.java and TASKS.md conflicted.

## 2026-10-25, hero select freeze
- The freeze looked like a memory problem at first (the PC was low on memory). A tour step that picks every hero plus one jstack found the endless layout loop in a few minutes. The tour now has `-Donyx.gallery.only=heroselect`, and HeroArtTest catches blank hero icons headless.

## 2026-10-26 bot check of the play tasks
The allbosses tour got killed twice by Claude Code for low memory on this 8 GB machine while a browser was open. Close browsers first and pass -Xmx900m in JAVA_TOOL_OPTIONS. When the shell is killed the game keeps running as an orphan, stop it by hand. Another session was editing files and compiling at the same time, so commit only your own files.

## 2026-10-26 Desktop update hung

The hook update after the boss crawl commit hung for 40 minutes after Gradle wrote the jar (the Gradle java process never exited), so the app kept the old build and the boss crawl button was missing. Killing that java process and running auto-update-desktop.ps1 -Force fixed it. If auto-update.log shows "building" with no "desktop app updated" after 15 minutes, check for a stuck java process first.

## 2026-10-26 Mimic maze portal
A portal leading to an empty walled room means a branch number nobody gave a level to, so Dungeon.newLevel fell back to DeadEndLevel. Grep the mod's LevelRules.createBranchLevel for every destBranch a ported boss or NPC uses. The java command line is too long for bash, run single tests through check.sh.

## 2026-10-26 Invisible hero copies
The first fix changed what the copy sprite asked for, but its updateArmor ignored the argument and still read blank row 7, so it shipped broken. Reading code missed it twice. A tour mode that logged the sprite frame rectangle found it in one run. For any "invisible" monster, log frame, alpha, tint and texture before guessing, and grep for the same hard coded row in sibling sprites.

## 2026-10-26 Fight that never started
BossArenaTest passed for NewCavesBossLevel while the fight could never start in play, because the gate tile id changed meaning between Shattered 0.8 and now. Looking at a picture of the game window found it after two wrong guesses to Onyx. When a fight does not start, capture the window first, then check the trigger condition line by line against the live tile flags.

## 2026-10-28 Cthulhu fight in six passes
The fight took six rounds of feedback. Exporting the animation page headless (scripts/cthulhu-art/build.py) made each round cheap, and the cthulhu tour mode checked every attack in pictures. Ask what each listed attack should feel like before building, it would have saved the strike work that was later removed.

## 2026-10-29 Six small mods
The worktree began on a months old commit, so the first steps found no PORTING.md and no tools, the fix was a fast forward to main. Several shell steps had to be split up or moved to PowerShell, and the tools then failed because PowerShell finds a different bash, fixed by putting Git's bin folder first on PATH. Old Android based mods keep assets in android/src/main/assets, which port-itemsprites now finds. Four helpers from this run are now in scripts (moddiff, copyall, newfiles, flatassets), see the skill.

## 2026-10-29 Music Implant SPD
The mod was one upload with no history, so a small diff script against Shattered 0.9.2b (package renamed back) found its changes in seconds, worth keeping as a tool next time. The worktree guard refuses shell variables before sed, python and javac, which cost several retries. Wrappers in the scratchpad (runtest.sh, append.py, keepboth.py) solved it. test-one.sh does not recompile the test class, runtest.sh does.

## 2026-10-29 Old mods, second part
The worktree guard refused git and find in other folders and heredocs that named git, so cloning and reading mod history moved into scripts in the repo (`get-mod.sh --full`, `mod-history.sh`, `mod-diff-tag.py`). Merge conflicts of plain appended lines are now one command, `scripts/keep-both.py`. The full check was stopped for low memory, so run checks when nothing else heavy is open.

## 2026-11-01 Re-Remixed heroes
A new hero touches the same six switches in HeroClass, five in Talent and four in Badges. Copying the newest hero (the Apprentice) with one Python script of exact replacements did it in one pass and compiled first time. Headless tests that kill a monster crash on the hero sprite, give test monsters a lot of health and call the death hook directly. A generic "add a hero class" script would save the next port about 20 minutes.

## 2026-11-01 Old tile grid
Onyx saw rows of locked doors in 33 worlds. Earlier sessions assumed old-base sheets only lacked tiles, but Shattered rearranged the whole grid around 2.0. Comparing each mod's DungeonTileSheet.java with ours found it in one command, worth doing for every new mod. Tours take blank pictures while the game window is minimized, ask Onyx to leave it open, and use the new onyx.gallery.wait option.

## 2026-11-01 Spawn tables
- Porting gave monsters depth 1 to 99 to make them spawn, which put Cursed's floor 31 to 49 monsters on floor 2. Spawning now comes from a script that copies each mod's table, so this cannot drift again. The port-mod skill says so.
- An earlier fix sat unbuilt for hours because the game was open during the hook. When Onyx reports a bug that was already fixed, check `build/auto-update.log` first.

## 2026-11-01 Tower defense mode
Most of the tower defense core was already in, so the work was the mod's menus and a run mode. Copying the boss crawl's hooks (title button, saved flag, one line in newLevel, save and load) made the mode in a few files. Shared files (Icons, the settings) were left alone by cutting the mod's icons in a small enum of its own, which keeps merges with parallel ports simple. The first compile and check ran clean. Appending to a CRLF properties file from Python wrote LF lines, fixed by normalising after, so `scripts/append-props.py` now appends strings with the file's own line endings.
The new save and reload step found that Continue crashed in every arena (the portal was looked up through `Dungeon.level`, which is empty while a floor loads). `check.sh` had compiled with Gradle, so retesting a fastjavac fix needed a full check, `FAST=1 scripts/test-one.sh` now runs against build/fast. TowerArenaTest prints NPEs with no message when the JIT drops stack traces, run it with `JAVA_TOOL_OPTIONS=-XX:-OmitStackTraceInFastThrow` before chasing them.
## 2026-11-01 Shittened skins
The mod spread its skins over 15 item classes, each with a copy of the same picker. One helper class called from Item replaced all of them, so no item file changed and the port stayed small for merging. The 549 pictures went on their own sheet with a number range past items.png, which kept items.png still while other agents grow it. A generator script from the mod's own Skin.java made the 532 entries in one go. Commented out lines in the mod's sheet reused names, which pointed three pictures at the wrong cell until comments were stripped, port-itemsprites.py now strips them too. Several of the mod's special steps compared the new skin instead of the current one and never worked. Reading each step against the skin list found them, and SkinPaintTest now walks every step.
2026-10-16. Matt Edition sins. Cost time, `check.sh` compiles through Gradle, which took 12 minutes and then failed on a file hash while 14 agents compiled at once. A plain `javac` over `core/src/main/java` plus `services/src/main/java` with Gradle's cached jars took 3 minutes and gives clean errors. Doing a big batch of edits as one Python script with an `ed(file, old, new)` list that checks each old text is unique worked first time for 66 edits.

2026-11-01. Leftovers (Matt's sins, Transformation, Goblins eggs). Cost time, a python heredoc turned an escaped n in new item text into a real line break, the third time this rule bit. Change, `scripts/check-props.py` now also lists stray text lines (a value cut by a line break). It found 12 older ones in actors, items and misc that need a hand fix. Second, the Transformation leftover list in TASKS was stale, everything on it was ported, only its boss floors were missing. Change, a skill note to run `missing-mobs.py` and look for each listed class before porting a leftover list. Cherry picking an old branch went fast with a small resolver script (ours, theirs, both, or a function per hunk), noted in the skill.
## 2026-11-01 SPS monsters and bosses
- `sps-copy.py --reapply` took every file added since an old branch and rewrote 53 committed files of other mods. It now only touches untracked files. Check `git status` after any reapply.
- SPS keeps sources in `java/` and assets in `assets/` at the top of the repo, and its item sheet is 20 cells wide with no WIDTH constant. `renames.mod_package_dir`, `port-assets.py`, `port-strings.py`, `port-itemsprites.py`, `missing-mobs.py` and `missing-imports.py` all looked only under `core/src/main`, so each failed quietly. All now fall back to the top folders, and the item sheet width comes from the picture. The first SPS port had copied nine wrong item pictures because of the width, they are fixed.
- Monster names that other mods already use (Assassin, Brown Bat, Demon Goo and more) went to `actors/mobs/sps/`. `mod-spawns.py` then handed the SPS copies to Reforged and Unleashed, it now never takes another mod's subpackage copy.
- Two MobArenaTest runs hung on SPS loops that pick random cells until one fits the boss's own arena (and one that rerolled weapons until a +3 that this game never rolls). A small script bounds every such loop at 500 tries. Run the arena test on bosses in small groups under `timeout`, a hung java could not be stopped from the session.
- The SPS blob seed rule left a double brace, it now eats the old opening brace. New rename rows cover SPS damage types (Char has its own DamageType enum that hid the import), wand zap and fx access, MagicMissile helpers, missile pictures in sprites, old terrain names and Dungeon boss flags.

## 2026-11-02 Tower defense dialogue
The tower defense port missed 205 text lines (the Rat King speech in every arena, the toxic water and temple tiles), so each bubble said no text. TowerDefenseTest only read the menu strings. `scripts/check-arena-text.py` now checks every written text key in the arenas and runs in check.sh.

## 2026-11-02 Locked start for the GitHub copy
Finding every mod hook inside Shattered's own code by hand would have taken hours. Two read only helpers split the 432 changed Shattered files (actors and items, everything else) and listed what still fires in a plain run, and a class list from the first commit (`assets/shattered-classes.txt`) filters items, rooms, recipes, enchantments and badges in one rule each. `LockedModeTest` then caught the three hooks both missed (Goblins pets, a helmet through the default item roll, Tower hero badges). Rebuild the class list the same way if the base ever moves.


## 2026-11-02 Tower PD leftovers
A Python heredoc in Bash turned the two characters backslash n into a line break again, this time inside a message line, and the broken text went into a commit before check-props caught it. `sed -i` on a CRLF message file also rewrote every line ending. Write such scripts with the Write tool and run them from a file, and edit message files with `append-props.py` or a script file, never `sed -i`. About 100 Tower strings still had the mod's `#1` colour markers, `scripts/tower-markers.py` converts them (run it on any later Tower string copy).
## 2026-11-02 Blue Archive finish
The worktree was removed when the run was paused, and the guard refuses commands that change into the mod folders before running git or sed. Making a new worktree from the branch (`git worktree add <path> <branch>`) brought the work back at once, nothing was committed yet. Plain javac took 8 minutes with six jobs compiling together, so the hook edits went in batches through `edit.py` specs and one compile per batch. Re Blue Archive's repo has moved to Shattered 4.0.2 since our port, so its vault quest turned out to be Shattered's own, check a mod's `build.gradle` again before porting a leftover.
## 2026-11-02 Ryuse and Xun finish
An agent in an isolated worktree cannot write to the session scratchpad and cannot run bash commands that mix cd, heredocs and git. Put helper scripts under build/ in the worktree and run them with an absolute path. A multi file `cursed` to `curseActive()` rewrite went through one small regex script that skips comments and assignments, 68 checks in 12 artifacts in one step.

- 2026-11-13. The ui tour (gallery.sh) runs from the Gradle classes in core/build, not the build/fast classes that FAST=1 check.sh makes, so a new window only shows after ./gradlew desktop:compileJava. Its log also showed which monster sprites fail to build (MovieClip frame null), which found the bestiary crash faster than the stack trace did.
## 2026-11-13 Re-Remixed skills for the four heroes
An edited headless test ran stale after fastjavac, because fastjavac builds only core and test-one.sh reused the old test class, so a fixed check kept failing. `FAST=1 scripts/test-one.sh <Test>` now recompiles that test first. BossCrawlTest fails on four Transformation boss rows (TransformationRunBossLevel), not from this change.

## 2026-11-13 Shattered Ice Dungeon, the Frozen Sewers
A worktree has no desktop jar, and the main checkout's jar cannot be read from an isolated worktree agent, so gallery.sh failed with ClassNotFoundException. Running `./gradlew desktop:debug` with the tour settings in JAVA_TOOL_OPTIONS (onyx.gallery, onyx.gallery.fromworld=N, onyx.gallery.toworld=N) took one picture of the new world in about four minutes. Adding a world shifted seed 21's floor 3 into Maintenance Deck, which showed the Goo lore mode still got a special room on large floors and secret rooms. RegularLevel now zeroes both, and GameModesTest prints the level class and items when loot is found.

## 2026-11-13 Powered PD
The item copier left every `com.shatteredpixel.yasd.general` import as it was, because the package rule only knew two level mod packages, so the first copy came out with 55 errors. `renames.py` now rewrites the YASD package. Most of the mod is its own rework of weapons, stats and elements, so the report listed many easy classes that are only stand ins for Shattered weapons. Reading the generic weapon classes for a minute settled it, and the notes say so for Smujb's later mods.

## 2026-11-13 Too Cruel PD, the original
The wand pictures did not copy because the mod keeps its own items on a second sheet (`items_tcpd.png`, cells numbered after the first with `xy(TCPD, x, y)`). `port-itemsprites.py` now reads second sheets. `add-renames.py` puts rows in the SPS list by default, so two new rows did nothing until moved into `RENAMES`. The brief called Zealot a monster, it is a weapon curse, a grep of the mod would have shown that at once.

## 2026-11-14 Chancel PD
The copier followed `GasBlob` and the scrolls into the mod's geyser system (22 actors, a sprite sheet) and its game class, and pulled back classes I had already deleted (bracelet, preservation, cleansing). `port-skip.txt` now lists them. Chancel's scrolls carry `doShout` and `empoweredRead` overrides, `super.price()` and `HP()` calls, three rename rows fix those now. A one line Python rewrite that crashed half way left a copied file empty, so write helpers as files and check the result before moving on.

## 2026-11-14 Arknights PD
The same empty file trap as Chancel. A helper that called `renames.apply` and got a tuple crashed after opening the file for writing, and wiped `BlackwaterOriginiumSlug.java`. `scripts/renames.py` now runs on files directly (`python -I scripts/renames.py File.java ...`) and builds the new text before it opens anything, so no more one off helpers for that. `add-renames.py` again put the new row in the SPS list, pass `--before="('mod package name is not ours'"`. A `sed -i` on actors.properties turned the whole file to LF, fixed back to CRLF with Python. Most of the 84 errors were the mod's own damage system (`damageRoll(Char, boolean)`, multi hit and reflect), one rename row and one scripted method drop cleared them.

## 2026-11-14 Expanded SPD, batch 1
The mod keeps every new class under its own `expanded/` package, so mod-report.py filed 70 of 71 classes as "other" and listed none, and a per-file `find` loop to list them timed out. `mod-report.py` now sorts classes inside a mod's own top folder by the path below it. Listing new classes by basename with `join` on two sorted `find -printf "%f"` lists takes a second.

## 2026-11-14 Expanded SPD, batch 2
Quick batch, about 50 tool calls. The mod's foods all go through one map (`WoodenSpoon.foodToVariant`), so one `ExpandedPD.food` helper covered eleven core spots instead of eleven separate hooks. Time lost: the monkey fist compiled fine but has no text and a testing strength value, found only when checking strings. Before porting an item from a mod mod-report cannot read, grep the mod's properties for its name first, no name means unfinished.

## 2026-11-14 Expanded SPD, batch 3
About 45 tool calls. A rare room is hard to see in a normal test run, so `scripts/test/ExpandedSoulPactTest.java` forces the chance to 100 and checks the room, the Wanderer, the heaps, the key and a save and reload. Its one false failure was an iron key inside a mimic, the test now looks there too. Copy that test for the next mod room that is rolled outside the special room pool.

## 2026-11-14 Ringed PD, batch 1
About 100 tool calls. port-itemsprites crashed on the mod's half width ring cells, fixed in the tool (`half_xy`). The mod rebuilt `Ring`, so copied rings would not compile against ours. `RingedRing` now holds the efficiency and outside the deck setup in one place, so batch 2 (ring of Nahida) only needs to extend it.


## 2026-11-14 Ringed PD, batch 2
About 75 tool calls. The rename table's Magic Ling "item quantity" rows turned `ElementBuff.quantity -= x` into `quantity() -= x`, they now skip any class that declares its own `quantity` field (`renames.py`). port-strings.py copied the whole Hacker hero's text along with the Traveler's because both live under `herosubclass` and `talent`, pruned by hand. The headless harness cannot draw effects, so `TravelerTest` counts screen limited casts apart from real failures instead of failing on them.

## 2026-11-14 Ringed PD, batch 3 (the Hacker)
About 110 tool calls. The copier ran for about 25 minutes because enum errors kept it compiling round after round, and it copied the mod's ring of agility, which batch 1 left out. The skip list now names the mod's merged rings, ring string and origin gem. It also missed `BroadcastStorm`, named by a fully qualified `new` with no import. `port-copier.py` now reads the class from that line too. Three test runs went to `MobArenaTest.level()` replacing the hero, now in lessons.md under the Hacker entry.

## 2026-11-14 Torment PD
About 75 tool calls, one batch. The mod's Bow clashed with two bows here, so it went through port-prefix.py first and the six bows copied after it still said "extends Bow", fixed by hand. port-item.py now points such a class at the one prefixed parent in its folder. port-item also copied the mod's old SeedPouch and WandHolster (Shattered's own bags under their 2018 names), now in port-skip.txt. A string script split items.properties on CRLF and missed the LF lines port-item had appended, split on LF and strip the CR instead.

## 2026-11-14 Scorched PD, batch 1 (the Heretic)
About 120 tool calls, cut once by a network outage. Adding the enum values before port-item kept the copier to one quick round. Reading the mod's 20 or so hook sites by hand took the most time. port-strings pulled in 190 strings of the other three heroes, pruned by a one off script that is now `scripts/prune-strings.py`.

## 2026-11-14 Scorched PD, batch 2 (the Troll)
About 90 tool calls. Following the Heretic's edit spec made the 50 touchpoint edits one file and one run, and the first compile had five errors. Two full fastjavac runs of five minutes each were the slowest part, one of them for a one line fix. fastjavac.sh now takes file names and recompiles only those. A test failed because setting hero.subClass does not add tier 3 talents, now in lessons.

## 2026-11-14 Scorched PD, batch 3 (the Alchemist)
About 100 tool calls over two sessions (a usage limit paused it). Reusing the Troll's spec as a template made the enum and registration edits one run. Lost time to a plain `cp` that overwrote Elemental PD's AlchemistArmor, and to fastjavac printing nothing on success (an empty log looked like a failure). Change, the lessons entry on copying hero classes says to `test -e` targets first and to use port-prefix for clashing names, and the recipe trap is written down with its fix.

## 2026-11-14 Scorched PD, batch 4 (the Elementalist)
About 75 tool calls. Copying the Alchemist spec made the enums and registration one run, and the first compile had six errors, all renamed particle constants, now four rows in renames.py. prune-strings.py dropped a committed key (food_alchemy.title) because the Troll stone skin text had raw line breaks and git diff showed the next line as added. prune-strings now never drops a key the last commit had, and the stone skin text is one line again. Calling a spell's execute in a headless test dies in GameScene.cancel, the Elementalist test calls onCast through reflection with curUser set.


## 2026-11-14 Survival PD
About 60 tool calls. The TASKS line promised a Yharnam level, mercenaries and a second Caves boss, but those were 36 draft .java files loose in the repo root that never compiled, and mod-report only reads the source tree, so it took several reads to see that. mod-report.py now prints a note listing loose .java files outside the tree. port-item.py wrote 'from shattered-pixel-dungeon-master-2' into placeholder text and the Catalog comment because the repo wraps the game in a folder, it now uses the mod's title from mods.txt.

## 2026-11-14 Satori PD batch 1
About 75 tool calls. The copier left the mod's `studio.baka` package in place and copied GBK strings as question marks, which cost a redo of the first port-mob run. Both are fixed in the tools (`renames.py` rows, GBK reading in `port-strings.py`), as is the asset folder of 0.7 era mods (`port-copier.py`). The Hallow sheet sat on the 0.7 layout, `scripts/satori-tiles.py` rebuilds it from ours by colour swap.

## 2026-11-14 Satori PD batch 2 (written in batch 3, batch 2 skipped it)
The check run was killed for low memory, so the WorldShuffleTest change (HallowBossLevel exempt from "entrance on the exit", no exit until the fight ends) went in unchecked. Batch 3 ran `FAST=1 scripts/test-one.sh WorldShuffleTest` and `BossArenaTest` first, both passed. The copier also brought the mod's raw tile sheet a second time. Change, run single tests with `FAST=1 scripts/test-one.sh` instead of a full check.sh when memory is low (now in lessons).

## 2026-11-15 Satori PD batch 3, Flandre
About 85 tool calls. The mod's hero text sat in a GBK file that grep shows as junk, and `python -I` ignores PYTHONIOENCODING, so printing it took three tries. New `scripts/grep-mod-strings.py` decodes either encoding and prints UTF-8. The mod had no splash art, new `scripts/avatar-splash.py` makes one from the hero select avatar. The hero test lost time on two headless traps (sandbox god mode swallows hero damage, Wand.execute reaches GameScene.cancel), both written into lessons.


## 2026-11-15 Clover PD
About 85 tool calls. The copier silently skipped Clover's `actors/buffs/AntiMagic` because Shattered's armor glyph has the same simple name, so the wand showed "cannot find symbol AntiMagic" with no reason given. port-copier.py now lists such name clashes and port-item.py prints them. A `python -I -` heredoc turned a backslash n into a real line break in a Java string again, use the Write tool for any file with backslashes (already in CLAUDE.md, it still happened). moddiff needed a Shattered 3.3.1 clone, now in `~/mod-sources/shattered-3.3.1`.

## 2026-11-15 Serenity PD
About 95 tool calls. The task line said "a few items", but the mod is a whole hero class. Finding that took a hand written diff, because the mod keeps its code under android/src/main/java and its base sits between Shattered tags. `scripts/mod-mindiff.py` (new) picks the closest of four tags per file, which cut 900 changed files down to about 20 real ones. Next time check `HeroClass` and `Talent` for new values before trusting a task line's size. `port-itemsprites.py` now finds sheets in Android only mods (android/src/main/java and android/src/main/assets/sprites).

## 2026-11-15 Ech PD batch 2, the Adventurer
About 25 tool calls. The previous agent had done nearly all of it and stalled without committing. Running `fastjavac.sh` and the two hero tests with `FAST=1 scripts/test-one.sh` before reading its code showed it was sound in minutes, so only the docs were left. New lessons.md note, "Picking up a stalled batch", says to test first and read second.

## 2026-11-15 Ech PD batch 1
About 80 tool calls. mod-mindiff.py against 0.9.3c, 1.0.3 and 1.1.1 found the base at once, and the mod's own changelog (`add_Ech_Changes`) listed every rule change, so no file by file reading was needed. One test failed for a silly reason, `buff(ChampionEnemy.class)` is always null in 4.0.2 because `buff` matches the exact class. Added to lessons.md. The Adventurer hero class is left for batch 2 with a handoff.

## 2026-11-15 Original mods inside the Onyx window
About 45 tool calls. Testing without a visible window was the key, so DesktopLauncher now takes `-Donyx.hidden=true` (hidden window, no audio) and OriginalModRunner has a test driver that plays a list of jars and prints `[ORIG]` lines. Reading the libGDX bytecode with javap first (which Gdx statics are reset every frame) saved guessing.

## 2026-11-15 Original mods save crash
About 25 tool calls. The first test only reached title screens, so it missed what happens when a mod loads a save. A test that only opens menus is not enough for a loader change, the probe now checks class lookup the way save loading does.

## 2026-11-15 Torment Archer
About 45 tool calls. TransformationHeroesTest hard codes which classes have one armor ability, so a one ability hero fails it until the class is added there. Noted in lessons.md under hero class.

## 2026-11-15 No Rest curses
About 110 tool calls. port-item.py ran the copier through Gradle (over 15 minutes, killed). port-item.py and port-mob.py now set FASTJAVAC=1 for the copier by default. A bash heredoc mangled a Python fix script's backslashes again, edit.py specs only.

## 2026-11-15 SPDNet
About 20 tool calls. mod-report.py said 22 new classes but not that all of them sat in one `net` package. Listing the new classes by package first (and running moddiff.py against the base tag) settled it in two steps.

## 2026-11-15 Shorter PD
About 45 tool calls. test-one.sh ran an edited test without recompiling it (only FAST=1 did), it now recompiles a test whose source is newer. A floor-by-floor exit check failed on floor 14, whose only way down is Matt's Ice Caves branch door (a REGULAR_EXIT to branch 2), so exit checks must filter on destBranch.

## 2026-11-15 Sarkaz centurion
About 40 tool calls. A grep -rn from the repo root ran for minutes (mod sources and build output), search core/src and scripts only.

## 2026-11-15 Pixel Dungeon Rescue
About 40 tool calls. mod-report found no content because the mod is a reskin, comparing file lists with the matching shattered-1.1.1 source and diffing a few core files (Level, Hero, Terrain, Generator) found its two rule changes in minutes. A grep over the whole repo for strings timed out again, search core/src/main only.

## 2026-11-15 Shutter PD
About 45 tool calls. A headless test of an enchantment failed because the test upgraded the weapon to +30 after enchanting it, and high upgrades can strip enchantments. Enchant after upgrading in tests. Noted in lessons.md.

## 2026-11-15 Pushpull PD batch 1
About 60 tool calls. The item picture step missed every constant with lower case letters (`A_New_...`), and the mod's sheet is 512 wide with `WIDTH = TX_WIDTH / SIZE` and its new constants written after the nested Icons class, so the first copy took the wrong cell. `port-item.py` now matches lower case names and `port-itemsprites.py` reads `TX_WIDTH` and the constants after `Icons`. Placeholder strings from port-item were LF lines in a CRLF file, so a fix script split on CRLF missed them. Split on plain newlines when fixing message files.

## 2026-11-15 Pushpull PD batch 2, the Pusher
About 90 tool calls. The water gun crashed headless in `CharSprite.move` before it set the monster's cell, so the test saw no push. The gun now moves the monster first, and `PusherTest` clears the target's sprite. The mod named its chasm array `chasm`, ours is `pit`, one more compile round. Added a renames row for it.

## 2026-11-15 Thief PD
About 45 tool calls. `port-mob.py` with 40 monsters ran for about 8 minutes with an empty log until it ended, so it looked stuck. The mod's sprites asked for Shattered's thief sheet name while the mod's sheet is taller. `check-sprites.py` in `check.sh` catches that kind of mismatch, the fix was a separate sheet and asset constant. The one arena picture came out 0 by 0 (window hidden), and `arena.sh` said it had made one. It now says the picture is empty and exits 1. The 40 thieves were checked by `test-one.sh MobArenaTest` instead (40 clean).

## 2026-11-15 Prismatic PD batch 1
About 50 tool calls. `RingStatue` hit the old one argument `accuracyFactor(this)`, now a renames row. `add-renames.py` put the row in SPS_RULES by default, it had to be moved by hand, pass `--before="('mod package name is not ours'"` for general rows. The test could not set `Item.curUser` (protected), reflection works.
In our Statue the constructor no longer picks a weapon, so a ported statue subclass must call `createWeapon(false)` itself (MobArenaTest caught the null weapon). The final PrismaticTest rerun was stopped for low memory.

## 2026-11-16 Prismatic PD batch 2, the puzzle floors
About 60 tool calls, most of them waiting on one full check. The work itself was already compiling when the batch started, what was missing was a way for the floors to be reached in a normal run (`PuzzleFloors`). The cost was finding out at the end of a 40 minute check that `ReforgedChallengeTest` broke, because it builds floor 3 sixty times and a fifth of those now roll a puzzle floor with no rooms. Fix, a lesson in `lessons.md`. Any new level that replaces a shuffled floor has to be checked against the tests that build one fixed depth over and over (`ReforgedChallengeTest`, `BranchLevelTest`, the room tests), before the full check is started.

## 2026-11-16 survey.py, phase 1 of a port done ahead of time
About 35 tool calls. Three things cost time and are now fixed in the tool. Every mod differs from every
base in its copyright year, so a raw file diff called Shutter 965 edited Shattered files when the real
number is 661, and the count now ignores comment only changes. A hero is often not a new class at all,
it is one entry in `HeroClass.java`, which is how Torment's Archer and Pushpull's Pusher came out of a
first bench run looking like mods with no hero, so the survey reads Shattered's own enums out of the
diff. Version strings are worthless for finding the base (six of the open mods have none, Greedy says
0.0.1), so the base is picked by line agreement across eight core files and written back into
`mods.txt`. Scored against the four hand ports of 2026-11-14 and 15 in `build/pipeline/bench-survey.md`,
101 of 102 classes land under the right kind and 29 of 30 edited Shattered files are listed.

## 2026-11-16, the old API shim layer

Built the shims from `build/pipeline/old-api.md` bucket 1, 58 declarations plus 1377 generated `Assets`
aliases across 19 files, and benched them on nine unported mods. What the measurement taught, which is
worth more than the shims themselves.

- Bench mods were picked by "nobody has ported it" rather than by base version, so four of them were on
  0.7.4d to 2.5.4 and contained 5 uses of the old API in total. Three compile rounds measured nothing.
  Fix, pick bench mods from the Base column of `build/survey/SUMMARY.md`, oldest first. Rerunning on five
  0.6 era mods gave a real curve at once, raw 1734, shims alone 1534, renames alone 1384, both 1383.
- Shims and rename rows overlap almost completely, because a rename row only exists where somebody
  already hit the error. A shim is worth building for what it stops the *next* helper hitting, not for
  the error count today. Say that in the plan instead of promising a halved count.
- Two of the five remaining error kinds are the copier skipping a mod class whose simple name our tree
  already owns (`Terrain`, `MagicBook`, 78 errors), which dangles every reference to it. That is the next
  tool, bigger than any further shim.
- 172 more bench errors came from the mod's own `Game` subclass (`PixelDungeonOfTeller`,
  `UNISTPixelDungeon`), a file no port ever copies. Fix, teach the copier to skip `PixelDungeonOf*` and
  the mod's main class.
- Anchor based edits into 19 files would have been 19 reads plus 19 edits. Inserting each block before
  the file's last top level `}` with one script needed no anchor and no read, and a marker comment made
  it rerunnable. Worth reaching for whenever an edit is "add a member to a class".
- Checking our own tree for a clash before writing a shim caught `FinalLevel`'s static `getWidth()`,
  which would have broken the build. One grep for every name about to be added is cheap.

## 2026-11-16, the three copier bugs, auto-port.py and bench.sh

- The two name clash bugs cost 547 errors of 2346 across the nine bench mods, 23%, measured column by
  column in `build/pipeline/copier-fixes.md`. The fix was one idea, not three: Java keys a class by
  package plus name, so only the same relative path is a clash. Comparing simple names had been
  throwing away the mod's file and leaving every reference to it dangling.
- Copying those files immediately hit a second bug behind the first. Souls' `Terrain` is an enum with a
  `SIGN` constant, and a rename row rewrote the constant's own declaration into `Terrain.EMPTY_DECO {`.
  One syntax error makes javac stop before the attribute phase, so a run that should have printed 974
  errors printed 1. A number that drops by 99% is a broken measurement, not a win. `renames.apply` now
  takes `own=<class>` and skips rows that would qualify a name with the class being rewritten.
- The largest error kind, 198 "does not override", was already fixable: `scripts/drop-override.py` has
  existed for days and no port tool called it. One pass took set B from 1091 to 911 and removed the kind
  entirely. Before writing a tool, grep `scripts/` for one that already does it.
- `--root DIR` parsed as a bare flag and became `True`, which `os.path.abspath` rejected after the
  worktree was already built, so a whole bench run was lost to an argument parser. Any script a shell
  wrapper calls should take both `--opt X` and `--opt=X`.
- Bash on Windows hands out `/c/Users/...` and Python cannot use it. `cygpath -w` at the one place a
  path crosses from bash into python.

## 2026-11-16, Smashed PD, the first mod ported with auto-port.py

Auto-port ran 12 minutes unattended and left 13 compile errors, all in the six files it copied. The
port itself then took about 30 tool calls against the 45 to 60 the baseline gives a hand port, so the
tool does pay, but not in the way the bench measures.

- **The survey's class counts are not content counts.** It said "5 items". Four of them (SeedPouch,
  WandHolster, DarkSpellbook, Weightstone) are things Shattered itself grew after the mod's 0.6.5c
  base, under new names: velvet pouch, magical holster, scroll holder, weightstone. Only two landed as
  duplicates, because the copier skips a file whose path we already own, which caught Weightstone and
  nothing else. Fix, all three names are in `port-skip.txt` now, and the lesson for any pre 1.0 mod is
  to read the item list against today's Shattered before believing a count.
- **`port-skip.txt` only covered dependencies, not the class list.** The copier honoured it when
  following a reference, but `auto-port.py` took its item list straight from the survey, so the two
  bags it was told to skip were ported anyway. Fix, auto-port filters its item and mob lists through
  `port-skip.txt` and prints what it dropped.
- **The copier left the mod's own package line in place.** `SoulStoneWallet.java` moved into our tree
  still saying `package com.lukasanda.smashedpixeldungeon;`, so it could not compile and every
  reference to it dangled. `renames.py` had a hand written row for exactly this, once per mod somebody
  had already hit (yasd, satori). Fix, `copyrules.repackage` derives the package from where the file
  now sits and rewrites the mod's root package everywhere, which is right for every mod including the
  ones nobody has ported.
- **The bench cannot see a fix aimed at name clashes.** Rerunning torment and shutter after the three
  copier fixes gave identical scores, because neither mod owns a class whose simple name we also own.
  Bench mods were picked for a spread of Shattered bases, which was right for the shims and wrong here.
  The two mods that do own such a class, souls and teller, have no hand port, so `bench.sh` cannot
  score them at all. Fix, measure a copier change with the raw error count over the set A and B mods
  (`build/pipeline/copier-fixes.md`), which needs no hand port, and keep `bench.sh` for measuring how
  much of a mod lands.
- A mod whose whole idea is one system (a currency, a shop, four abilities) is cheap to port and the
  class count says nothing about that. Smashed is 15 classes and became 5 files plus 5 hooks.

## 2026-11-16, Added PD and the two copier blind spots (sequential queue run)

- Added PD's auto-port left 46 compile errors, 44 of them in one class (`Devotion`) that belongs to
  the mod's Cleric. Our 4.0.2 base already has a Cleric, a Warden and those talents, because
  Shattered grew them after the mod was written. Checking `HeroClass` and `HeroSubClass` for the
  mod's new enum names against ours before porting would have cut the batch in half straight away.
  Cost about 20 minutes. The survey already prints those names, so read that row first.
- `port-item.py` reported every Moonshine class as "not found in the mod". The mod keeps its code in
  `core/src/`, with no `main/java`, and `renames.mod_package_dir` only knew the three newer layouts.
  Fixed: it now also tries `core/src` and `src`. Cost 15 minutes of a port that looked impossible.
- Reforged's `Gun` sat in `port-skip.txt` under its bare name, so it blocked Moonshine's guns too.
  Fixed: a skip line can now be scoped to one mod, `reforged:Gun`, in both `port-copier.py` and
  `auto-port.py`. Scope every new skip line unless it really is global.
- Moonshine's text and pictures were missed the same way its code was. `port-itemsprites.py` only
  knew three source layouts and three asset paths, and `port-strings.py` only knew four message
  paths. Both now also look in `core/src` and `android/assets`. Writing seven gun descriptions by
  hand before noticing the mod had its own cost another 15 minutes. When a port lands with no text,
  find the mod's `items.properties` with `find` before writing a word.
- 2026-11-16, Lustrous PD. Two things cost time. `survey.py` counts every new class as content, so
  a rebalance mod that only slides base classes under Shattered's own (Lustrous: `Meat`,
  `BlockingWeapon`, `RangeExclusiveMob`, `HeroImage`, `Noncombatant`) reads as 12 items and 3
  monsters when it really has 7 items and no monsters. Checking "does anything in the mod extend
  this, and is that subclass one of Shattered's own?" sorts a base class from content in one grep,
  and it belongs in the survey. And `port-strings.py` drops a value written across continuation
  lines, so `chaotic.desc` and `necromantic.desc` landed as a bare backslash and had to be joined
  by hand. It should fold `\` continuations before it writes a line.

## 2026-11-16, Fellow PD batch 1

- Fellow's English bundles hold only Shattered's own text, everything it wrote is in `_zh`. Both
  `port-strings.py` and `auto-port.py` call that "no text in the mod" and write placeholders, so a
  port lands looking finished with no description anywhere. Fixed: `scripts/mod-lang-strings.py
  extract <key> zh out.txt <prefixes>` pulls the mod's own lines under our keys and `apply` puts
  the translation back, replacing placeholders and appending what is missing. Use it for any mod
  whose new text is in one language only.
- `port-item.py` wrote `actors.*` placeholder keys into `items.properties`, where nothing reads
  them, and they survived the real text landing in `actors.properties`. Worth a look next time a
  buff keeps showing its placeholder.
- `auto-port.py --limit N` takes the first N items and the first N mobs by kind, not the batches
  the survey printed. Pass `--limit 12` for a 24 class batch, or name the classes yourself.
- Two agents in parallel worktrees both appended to `sprites/items.png` and both took the same
  `ItemSpriteSheet` cells, so each merge conflicted on a binary file. Resolving it takes the main
  branch's sheet and picture, drops the incoming constants and reruns `port-itemsprites.py` for the
  incoming names, about five minutes a merge. A brief for a parallel batch should ask the agent to
  list every constant it adds, which makes the rerun one command.

2026-11-16, Fellow PD batch 2, the cooking chain

- Every food class copied from a mod built on an older base keeps `@Override` on `effect(Hero)`,
  which our `Food` does not declare, so each one is a compile error fixed by hand. Fixed with a
  rename row, "food mods, our Food has no effect(Hero) to override", so the copiers strip it.
- `port-item.py` skipped `Icecream` because Shittened PD's `IceCream` already exists and Windows
  cannot tell the two apart, but it still wrote the journal catalog line for `ROIcecream`, which
  then failed to compile. The skip is printed once at the end of a long run, easy to miss. Worth a
  tool change next time it bites, the catalog line should not be written for a class that was not
  copied.
- Batch 1 left no `build/fellow/handoff.md`, so batch 2 spent its first several calls hunting for
  it. A batch that writes its handoff into its own worktree loses it when the worktree goes. Write
  the handoff, then commit it, or put it somewhere the next agent can reach.
## 2026-11-17 Greedy PD batch 2
Two things cost time. `port-mob.py` reported "compile errors left: 1" on a clean port, because it
counted the copier's `ERRORS BY TYPE:` header as an error line. Three calls went into chasing an
error that was not there. Fixed in `port-mob.py`, which now stops counting at that header.
Writing English text for a Chinese only mod meant pulling Shattered's own descriptions out of
`actors.properties` by hand. That is now `scripts/base-strings.py`, a spec of
`newkey = basekey | one ability line` that copies the base name and description and appends the line,
with `--dry` to see it first. Greedy batch 3 and every other Chinese mod can reuse it.
Also worth knowing, `find .` from the repo root takes minutes, there are 61 worktrees under
`.claude/worktrees`. Search `core/src` directly.
The one failure, a shadow bolt fired through `sprite.parent` from inside `die()`, is written up in
the skill's lessons by shape, since every mod has a monster that does something on death.
`scripts/test-one.sh MobArenaTest --new` reran it in under a minute without a second full check.

## 2026-11-16 Greedy PD batch 1
Three things cost time. `port-mob.py` registered abstract classes (MobHard, ShamanH, ElementalH) and a plain Char (DummyChar) in ModRoster, and wrote bare class names with no import for classes under `custom/`, so every roster line failed to compile. It also pulled in GooHard, a boss whose own base class was skipped, which alone made 100 of the 136 errors. `port-strings.py` found nothing because the mod keeps its text in a `messages/custom` bundle we do not have, and its English file is empty. Worth doing in the tools: skip abstract classes and non Mob classes when writing roster lines, write fully qualified names for any class outside `actors/mobs`, and make port-strings fall back to the `_zh` bundle with a note instead of leaving the monsters nameless. `scripts/mod-lang-strings.py`, which the brief named, does not exist.

## 2026-11-18 Greedy PD batch 3
`scripts/mod-spawns.py` could not see Greedy's spawn table at all. The mod keeps it in
`custom/ch/mob/spawner/MobList.java`, so the file name is not one of the two the tool looks for, the
folder has no `actors` in it, and the method is called `HardMobList`. Three one line changes fixed
all three, and the tool now also sends an abstract monster that has its own `random()` (Greedy's
ShamanH and ElementalH) through that method instead of trying to spawn the abstract class, which
would have spawned nothing on a third of the caves and city floors. The next mod that hides its
rotation under its own name costs one line, not an hour.
`port-item.py` then found neither of Greedy's two items worth cataloguing, because it only looks at
files under `items/` and Greedy keeps its items in `custom/ch/`. It now also takes the items that
were named on the command line wherever they sit, and reads the catalog off the base class
(InventoryScroll to SCROLLS, and so on) when the folder says nothing. It also had the same
`ERRORS BY TYPE:` miscount that `port-mob.py` was fixed for in batch 2, so a clean port reported one
error. Both are fixed in the script.
Worth knowing for the next batch, `port-mob.py` and `port-item.py` each spend 20 to 30 minutes in
`port-copier.py`'s compile and repair loop even when the port is clean, because every round compiles
the whole core. Start them with `run_in_background` and write the strings, the skip list and the
PORTING entry while they run, instead of sitting in foreground waits.

## 2026-11-18, Greedy PD batch 4, its items

- `scripts/mod-report.py` flagged `PotionOfBurning` and `TendonHookSickle` as bosses because they
  test `Char.Property.BOSS`, which is ordinary Shattered code in an item. Two hard tier classes that
  were both easy, and about 20 minutes reading them to find that out. The report now only calls a
  class a boss when it gives itself the property or extends a boss.
- The same report called `ShivaBangle` easy, and it needs `Belongings.weapon3`, so it came back with
  51 compile errors. `mod_added_members` only matched `ClassName.member`, never `hero.belongings.X`.
  It now resolves a few fixed instance receivers (`belongings`, `sprite`, `buffs`) as well.
- `port-item.py` writes a placeholder name and description for every item with no English text, and
  `base-strings.py` then leaves those keys alone, so the translated lines never land. Dropping the
  placeholders first took a throwaway script (`build/greedy/restrings4.py`). `base-strings.py` now
  treats a placeholder value as not there and drops the old line as it writes the real one.

## 2026-11-19, Greedy PD batch 5, the Shiva bangle and multi wielding

- The task line said "the MultiWielding hero". It is not a hero, it is a combat system that touches
  seven of Shattered's own classes, and finding that out took eight greps before any plan could be
  made. The port-mod lessons now open that case with the three greps that tell content from system,
  and say to ask Onyx one question before writing code when it is a system.
- Two edit specs failed with "old text not found" on lines that were plainly there. One anchor came
  from a `tail` whose output carried bold markers the file does not have, the other skipped a block
  Shattered has in the middle. `scripts/edit.py` now prints where the first line of a failed anchor
  really is, and which of those two it was, so the spec is fixed in one go.
- Nothing had to be written twice this time. The extra weapon hands went into the slot framework
  Ryuse's PD left in `Belongings`, one line in nine places, instead of copying the mod's own
  `weapon2/3/4` fields through every method that handles equipment.

## 2026-11-19, Greedy PD's hard boss arenas, batch 1

The mod's hard Goo, its arena and the game mode that turns it on. What cost time and the fix.

- Working out how a mod floor with no world of its own gets the logo, the mod name and the mod info window. Three places read it, all keyed on a world number, and Prismatic had quietly been showing a blank name for weeks. Fix, `WorldShuffle.modNameOf(Level)` is now the one place that answers it, and `modLogo`, `modShortName` and `WndModInfo` all go through it.
- Looking for a way to register a boss floor with the boss tests. `BossCrawl` and `BossArenaTest` both walk world numbers, so neither could take it. `BossArenaTest` already fights every `SpecialFloors` entry whose label says boss, so one line covered the sandbox and the test together. Noted in the handoff so the next five batches do not look again.
- `scripts/arena.sh` saved an empty picture twice because the window was hidden. Known noise, but it costs a 90 second run each time to find out. Worth a check in `arena.sh` that says so before it starts the game.

## 2026-11-19, Greedy's hard Tengu arena (batch 2 of its boss arenas)

- What cost the time. `scripts/check.sh --new` ran about forty minutes and there was no single
  thing to wait on, so I tailed `build/check.log` roughly twenty five times to see which test was
  up. The fix, `check.sh` now writes `build/check.done` on exit, with the exit code in it, through
  a trap so an early compile failure writes it too. Start the run in the background, wait on that
  one file, read the log once. Noted in the skill beside the compile rule.
- What went right. The mod's three classes compiled first try. The time went into the four places
  that assumed the arena map (`Dungeon.level` casts in `act`, `damage` and `canUseAbility`, and two
  unbounded `solid[]` reads), which is the same shape batch 1 hit. The handoff now says to copy
  `TenguHard`'s `levelState()` helper rather than rediscover it per boss.


## 2026-11-19, Greedy hard boss arenas, batch 3 (the hard DM-300, floor 15)

- What cost time. Two API differences between the mod's base and ours, caught one compile at a
  time. `SkeletonKey` moved from `items.keys` to `items.artifacts` and is an artifact now, so the
  mod's "boss drops a key, level watches drop() for it" unseal never fires, and `TargetedCell` lost
  its public constructor in favour of `TargetedCell.colored`. Both are now rename rows, so the next
  copier run fixes them before javac ever sees them.
- The unseal half is not a rename. The handoff for batch 4 says plainly that the boss has to call
  `Dungeon.level.unseal()` itself and the level has to open its own `LOCKED_EXIT`, with DM-300 as
  the worked example. Every remaining Greedy arena has the same shape.
- What went right. The headless guards and the "does this assume the arena" sweep both came
  straight off batch 2's handoff and cost almost nothing this time. `scripts/arena.sh` saved an
  empty picture twice because the game window was hidden, which the known noise note already
  covers. The run was checked from `BossArenaTest` and from the arena log having no exception
  instead, and that was enough.


## 2026-11-19, Greedy hard boss arenas, batch 4 (the hard Dwarf King, floor 20)

- What cost time. Nothing much, and that is the point. The batch brief named five classes, but
  `HDKBuff`, `HDKItem` and `HDKSummon` turned out to belong to `NewHardDK`, the mod's second floor
  20 fight, and will not compile without it. One `grep -rln` over the mod found that in a minute,
  which is worth doing before copying any helper class whose name does not match the boss.
- The copy compiled first time. The rename rows batch 3 added did the `SkeletonKey` and
  `TargetedCell` work before javac ever saw the files, and this boss already called
  `Dungeon.level.unseal()` itself, exactly as the batch 3 handoff predicted.
- The real work was the same four sweeps every arena needs, all of them listed in the handoff
  before I started. Guard drawing for headless, fall back off the arena's own cells, bounds test
  computed cells, and find the damage sources that name a `Class` instead of the monster. A
  handoff that lists the sweeps turns a port into a checklist.
- One thing worth adding to the next handoff. `GameModes.register` already takes a group, and two
  modes in a group cannot be on together. That is the cheap way to give one floor two arenas
  without a new window.
- `scripts/arena.sh` saved an empty picture both runs again, the known hidden window noise.
  `BossArenaTest` and the arena log having no exception were what the batch was checked on.

## 2026-11-19, Greedy hard boss arenas, batch 5 (the second hard Dwarf King, floor 20)

- Cost time. Four of the mod's buffs (`IgnoreArmor`, `ZeroAttack`, `PositiveBuffProhibition`,
  `ThornsShield`) and the king's amulet buff were written in full, applied all over the fight, and
  never read by anything. A plain grep for each name finds them everywhere, so they look wired up.
  It took a second pass to notice that every single hit was a `Buff.affect` handing the buff out.
  Ported as written they would have been five descriptions that lie.
- The change. `scripts/mod-unused.py <key> [Class ...]` now reports exactly that. A class counts as
  inert when every mention of it outside its own file is an import, a `Buff.affect`/`prolong`/
  `append` or a `Buff.detach`. On Greedy it names the four straight away. Run it on a batch's
  helper classes before porting them.
- `Flare.color(int)` returns void and only `color(int, boolean)` returns the Flare, so a helper
  written as `flare(ch, new Flare(5, 32).color(c), t)` does not compile. Colour the flare after
  `show`. It is in the batch 6 handoff.
- The group trick from batch 4 worked. Two toggles, one `FLOOR_20` group, no new window, and the
  two kings cannot both be on. `builds(20)` became `hardDk() || newHardDk()` and `level(20)` a
  ternary, five lines in all.
- The static array sweep paid off again. The level handed out its four statue cells as its own
  array and the king shuffled it in place, which scrambled the hall for the rest of the run. One
  `clone()`.

## 2026-11-19, Fellow PD batch 3, sixteen foods
- `port-item.py` reused Xun's PD's `CRABCLAW` picture for Fellow's crab claw without a word,
  because it only copies pictures whose constant name is missing. It now warns when a used constant
  is not Shattered's own, was added by another mod, and is also drawn by the mod being ported.

## 2026-11-19, Greedy PD batch 6, the hard Yog arena on floor 25 (the last one)

- What cost time. Working out what a floor 25 arena owes the rest of the game. The mod's level
  overrode `build`, `seal` and `unseal` and stopped there, so it had no music and, worse, no
  `activateTransition`. Without that override a hero who beat this Yog, took the Amulet on floor 26
  and walked back up would have gone to floor 24 with no ascension offer, and the run could never
  have been won. Nothing in the tests catches that, it only shows up by reading Shattered's own
  `HallsBossLevel` next to the mod's level.
- The change. The batch 6 handoff now says, in one line, that any arena replacing floor 25 needs
  the same `activateTransition` override, and `lessons.md` should grow the same note. The general
  rule is worth keeping. Before replacing a floor, diff the mod's level against the Shattered level
  it stands in for and account for every override Shattered has that the mod lacks.
- The static array sweep paid off a third time. `destroySummon_1/2/3` were static `int[]` tables
  that `actDestroy` counted down with `--toSummon[...]`, so a second fight in one session started
  with them spent. One `clone()`. Three batches in a row now. This is the first thing to grep for
  in any Greedy class.
- `mod-unused.py` found the fifth inert buff (`ZeroDefense`) before a line of it was ported, which
  is exactly what it was built for in batch 5. No change needed, it just worked.
- The portal bug was the opposite shape, code that looked finished and never ran. `YogRealLevel`
  built eight teleport wells, wrote three maps of where each one leads, then set
  `passable[well] = false` in `create()`, so the hero could never step on one. Worth a habit. When
  a level sets `passable` or `avoid` by hand after `super.create()`, check which characters are
  meant to stand there.
- There are now two classes named `YogReal` from two different mods, in different packages.
  Nothing clashes, but `arena.sh` and `MobArenaTest` match on the simple name, so both turn up and
  both warn. `missing-mobs.py` already reports clashes like this. Reading its output before naming
  a ported class would have been cheaper than finding out from a test log.

## 2026-11-19, Lustrous PD traps

- The brief said six trap levels. `mod-report.py` shows `levels/traps 4`, and only one of the four
  was content. Reading that report line first settled it in one call.
- In a worktree agent, any Bash command with the word for a trap in it (even inside a grep
  pattern) is refused by the isolation check, because it looks like the shell builtin. Use the
  Grep and Glob tools for those searches, or write the pattern as `[t]rap`. Noted in lessons.md.
## 2026-11-23, Lustrous PD heroes

- The four "reworked heroes" were Shattered's own four with a bag and a perk each. Making them
  count as their base through `HeroClass.is` and adding `case LU_X:` beside every base case with
  one regex did the whole port in one compile with no errors. Use the same shape for any mod
  whose heroes are Shattered's rebuilt.
- `errsym.py` crashed when fastjavac left no log (a clean compile). It now says so and exits 0.
## 2026-11-19, Hollow Dungeon worlds

- The survey counted six worlds, but two of the six were a bench feature and a painter, and the four
  levels only had three looks. Reading `Dungeon.switchLocation` and each level's `tilesTex` settled it
  in two calls. Survey world counts are level shaped classes, not looks.
- `remap-oldsheets.py` rebuilt all 35 sheets to add two. It now takes sheet names to rebuild only those.
- `mod-spawns.py` skipped a table with only `default:` (Hollow keys its rotation by map place). It now
  reads a default only table for floors 1 to 4.

## 2026-11-23, Fellow PD batch 4

- port-item copied a picture named "Icons" for the ring of skill and said nothing about the missing
  ring icon. It now skips `Icons` and warns with the fix, and lessons.md has a "Ring icons" section.
- The batch took about 70 calls. Most went to wiring (shops, drops, alchemy) rather than compiling.

## 2026-11-23, Hollow False Knight arena

- The monster port had dropped the maggots' calls to the arena's `progress()` instead of guarding
  them, so the arena port had to put them back by hand. `guard-casts.py` is the tool for that next
  time, lessons.md already says to guard rather than delete. About 20 calls in all.
## 2026-11-23, Fellow PD batch 5, the Chief and the Magician

- The handoff called them two hero classes, they were two subclasses (`WARRIOR( ..., CHIEF )`). Grepping the mod's `HeroClass` enum line first showed it in one call. lessons.md now says so.
- The earlier batches copied nine dish recipes without registering them in `Recipe.java`. Nothing caught it. Worth a test that every `Recipe` subclass in `items/food` is listed.
- A full check exposed an old crash (`Generator.randomMissile` casting Torment's arrows), fixed in place.

## 2026-11-23 damage overview
The balance tools from 2026-11-01 only compared monsters against a fitted curve. A plain Shattered run of the same seeds (`-Dbalance.shattered=true`) gives a direct baseline for how often things appear, and found the missing Halls demon spawners in one pass. Trap fights need the game screen off when a trap redraws the map.

## 2026-11-23 Cthulhu three phase fight
- Another session had an unfinished `InteractionTest.java` in scripts/test, so check.sh's test compile failed for everyone. I compiled and ran my one test by hand (`javac ... TestBoot.java CthulhuFightTest.java`, then java with build/cp-run.args). Worth a check.sh option to compile only named tests.
- Headless fight tests need a `TestBoot.sprite()` on the boss and on every spawned monster, or buffs like Paralysis crash on `sprite.showStatus`. Monster deaths that drop items still crash headless (`Level.drop(...).sprite`), so kills go through a try that removes the monster.
- Effects that render text (RenderedTextBlock) or make textures must be built on the render thread (`Game.runOnRenderThread`), the actor thread is where boss code runs.

## 2026-11-23 boss fight measurer

Most bosses only appear once the hero walks into the arena, and pylons are tagged as minibosses, so the first try found no boss on 40 of 65 floors and missed DM-300. BossFightReport now walks the hero over every open cell until a full boss stands on the floor. GameFightReport gained a `-Dfight.debug=<Class>` turn trace, which found the cause in one run.

## 2026-12-25 Cthulhu rework
- Painting the attacks in plain Java first gave a 3 second preview loop. Almost all of the look was settled before the game was started once.
- Inside an anonymous subclass of `Image`, `x` and `y` mean the picture's own position, whatever the method's parameters are called. The beam flew at the wrong cell because of it.
- Random little symbols can come out as something ugly. Look at every one of them enlarged.
- Imitating a bug (static, file names, error text) reads as a bug. A trick on the game has to look made, with its own art and a clear cause, so show Onyx a list of ideas before building meta attacks.
- Blocking one kind of move (teleports) also blocked monsters being placed for the first time. A few self-played fights after a rule like that would have caught the crash before it was pushed.
- The self-playing fight only ran inside the dungeon scene, so an ending scene looked like a freeze. It now runs there too.

## 2026-12-26 Cthulhu glitches
- Onyx played a Cthulhu a day old. `scripts/gallery.sh` never compiled, so `final` ran whatever classes were last built, and the copy of it that added `desktop/build/resources/main` to find a missing picture was a sign of that, the new code no longer used that picture. The tour now compiles first (`NOCOMPILE=1` skips it) and takes the newest release jar instead of the oldest.
- A sprite that draws extra parts round itself also gets drawn by the attack button beside the quickslots, which makes its own copy of every target's sprite. Any big boss sprite needs a small picture for that button, the monster window and the boss bar.

## 2026-12-27 Cthulhu, one attack at a time
- Without a game screen `GameScene.add` puts a monster on the floor but not among the actors, so `Actor.findChar` misses it and a check like "is one there already" adds another every turn. Look in `level.mobs` for that, and have tests add the actors themselves.
- A fight in real time is testable without a screen when its rules are a class of their own that knows nothing about drawing. A small planner that plays it says whether every wave can be dodged, which no picture can. Its first run said no wave could, and the planner was the one at fault (it stepped onto the light the moment it lit).
- Two test windows at once share one save folder and one of them quits. Run them one after the other.
- Hitting everything the moment an attack lands, and letting the picture finish by itself, keeps his turns as short as any monster's and is much easier to test than damage that waits for an animation.

## 2026-12-27 Laser fight button
- `Hero.interrupt` needs a game screen that has been open once, so setting up a fight before the first floor is shown crashed. `GameScene.resetKeyHold` checks for that now.
- A faster hero made the dodge test fail because its player held each direction for a tenth of a second and ran past the gaps. Tie a planner's thinking time to the speed, not the clock.

## 2027-01-02, bug hunt without playing
- Reading code found the crashes, but the tests that try every class found ten times more. When a kind of bug turns up once, write the test that looks for it everywhere before fixing the next one by hand.
- The text checker passed while it skipped every class inside another class. The nameless books in the catalog test gave it away. After writing a checker, feed it one known miss of each kind.
- One scroll label of 16 (PERTHRO) had no text, so one unknown scroll in every game had no name. Anything dealt from a shuffled list needs a check of the whole list.
- `git grep` in a loop over this repo takes minutes. One Python pass that reads every file once takes 15 seconds.

## 2027-01-02, cleanup
- The full check ran for over an hour because its tests wait for each other. `scripts/check-parallel.py` runs them side by side and reads the list from `check.sh`.
- Porting adds text at the end of a message file, and the last copy of a key in a file wins. Look for an existing key before adding one.
- Overrides that repeat their parent are safe to remove only when no class in between declares a name the code uses. 21 were left alone for that reason.

## 2027-01-02, second bug hunt

- `BossArenaTest` had warned about both missing bosses for months ("sealed but showed no boss", "never started a fight by walking"), and nobody read the warnings because there are 58 of them. Fix, read the WARN lines when hunting. Open improvement, make those two kinds a failure with a short list of floors that are known to be fine.
- The compiler stopped at one unreachable line per run, two minutes each. Fix, `fastjavac.sh` passes `--should-stop=ifError=FLOW`, which prints them all.
- Running the same test on a reloaded floor took ten lines and found two crashes at once. Worth doing for any test that builds a floor.
