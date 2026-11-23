# Task queue

The cloud routine does the first unchecked task and checks it off. Smallest first. Details for each item are in PORTING.md and CLAUDE.md. Tasks marked "batched" stay unchecked until finished. Each run does one batch and notes progress in PORTING.md. Ports of Summoning, Shittened, Re-ARranged and the leftovers of Experienced, Reforged, Abyssalnite and Cursed PD live in DANIEL.md and are worked only by Daniel's routine.

- [x] Update README.md to match the current game (54 worlds from 14 mods, ported monsters and weapons, sandbox, desktop app). Keep its existing structure.
- [x] Sandbox. Add a one-click "Only this mod" button per mod in the Floors and worlds panel, which turns every other mod off in `Dungeon.sandboxOffMods`.
- [x] Add a check to `WorldShuffleTest` that every ported monster in `Bestiary.isPorted` has a name string. Fix any that are missing.
- [x] Hotkeys. Ctrl+R regenerates the current floor with a newly rolled world, which may come from a different mod. Ctrl+N jumps to a random new floor. Both work in sandbox runs. Decide whether they should work in normal runs and note the choice in PORTING.md.
- [x] Move the mod logo from the top right to the top left. Clicking it opens a panel summarizing what that mod changes, based on the mod creator's own description (README, store page or changelog). Write each summary in plain words, and credit the source.
- [x] Start screen modes. Add "Single mod" (locks every floor to one chosen mod's worlds, monsters and items) beside the current "Shuffle" mode.
- [x] Port Rat King PD 2 monsters and weapons. Checked 2026-10-14, nothing to port. The repo is Zrp200/rkpd2 (key `ratking`). It adds no monsters, and its weapon classes are Shattered's own curses plus a Dream Dart that reuses Cleansing dart art, so the earlier counts came from renamed packages. Its changes are hero and balance changes. Update 2026-10-15, the Dream Dart is ported (catalog and sandbox).
- [x] Devoted leftovers and Reforged Half Ripper and Gun. Done 2026-10-15 evening. Void trap floor, bounty hunter infusion, ally summons, Half Ripper quest, Gun.
- [x] Zealot hero class (Devoted) and Artificer hero class with the Construct Hero (Reforged). Done 2026-10-15 (night).
- [x] Reforged leftovers. Done 2026-10-17. Scroll of Decay and Growth (rune JERA), the seven new challenges with the Challenge Cup, four trial rooms, the pressure plate trap and the unlock window, the difficulty setting, the Randomizer with all 150 creature changes, the bat membrane. Heavy Blow, Lunge and Effective Shot trackers need no port (the Mace, Rapier and Gun already do that natively). Details and what stays out are in PORTING.md.
- [ ] Sandbox. Play the Reforged leftovers. Hero select, Difficulty button and the Challenges list (new challenges show only after a cup unlocks them, sandbox shows all). Start a run with each new challenge. Find a trial room (Floors and worlds, or play floors 1 to 24 in a normal run), check the cup, the gates and the pressure plates. Check the Randomizer window on floor 1 and that the picked creature really behaves differently. Read a Scroll of Decay and Growth from the item list.
- [ ] Sandbox. Pick the Zealot and the Artificer on the hero select screen (they are unlocked in sandbox runs). Play each to level 6 and pick a subclass. Check the Zealot's Blood Vial, the Artificer's Gun and the Construct ally. Tell Claude what looks wrong or feels too strong.
- [ ] Sandbox. Play the new pieces from 2026-10-15 evening. Floors and worlds, Special floors, Shadow realm (Void trap). The Summon allies button in the sandbox panel. Spawn the Bounty Hunter and infuse an item. The Half Ripper appears on floor 24 of a normal run and walks up with you. Tell Claude what looks wrong.
- [ ] Sandbox. Play the Abyssalnite and Cursed boss floors, the final arena and Cursed's challenge floors (Floors and worlds, then Special floors) and tell Claude which boss floors are safe to turn on for normal runs (`WorldShuffle.bossPlaytested`).
- [x] Cursed PD mana bar. Built 2026-10-15, a thin blue bar under the health bar that shows when the hero carries a power item or has spent mana (`StatusPane`). Seen on screen 2026-10-15, it shows once mana is spent.
- [x] Port Ryuse's PD in full (2026-10-16). Repo is Ryuse/My-Pixel-Dungeon, key `ryuse` in scripts/mods.txt. What was left out is listed in PORTING.md.
- [x] Ryuse extra slots (2026-10-16), 5 extra armors, 4 extra artifacts, 4 extra rings, Equipment Page, Damage class. See PORTING.md.
- [x] Port Pixel Dungeon Reforged monsters and weapons. Done 2026-10-14 for six regular monsters (kobold, spitter, ballista, quick firing ballista, fiend, unholy priest) and the Leech curse. Its Gun is the same weapon as Matt Edition's Glock, already in the catalog.
- [x] Batched. Port Transformation PD monsters (59) and weapons (35). Finished 2026-10-16 with what is portable. Run 2 added 43 items and Transform Mimic, the rest needs the mod's hero talents, classes, tower levels or core systems and is listed in PORTING.md. Run 1 notes follow. Part A of the leftovers done the same day (Red Envelope, Hiking Backpack, Slime armors, Twisted Mirror, Portable Black Hole, Tatteki, Auxiliary Core), part B (Upgrade Extraction, Scroll of Extraction, the Reason system) is another instance's. 15 monsters (13 spawn, Land Piranha and Phantom Land Piranha are sandbox only) and 15 weapons are in (see PORTING.md). Still to do. Monsters needing hero copies or stasis (Twisted Mirror, Hero Replica, Obscura, Wild Dread), the bosses (Warrior, Huntress, Rogue, Gold, Death Knight, Gentleman Elf, Hunger Knight, Great Demon, Great Shoper, Succubus, Elf Wine Cup) and the ones tied to its hero talents or badges (Corpse, Death Butterfly, Dark Mechanical Fist, Alienated Prismatic Guard). Weapons Tatteki, Portable Black Hole, Auxiliary Core, Palermo Sword, Sakura Blossom Blade, Two Handed Greatsword, Venomous Sickle and the nine tier 6 ones the report marks shim or hard.
  - Checked 2026-11-01. All of the above had been ported by later runs. The missing piece was the mod's own boss floors, now in as sandbox only boss floors (see PORTING.md).
- [x] Port Tower PD (Pixel Towers). Finished 2026-10-16 with what is portable. 12 worlds, 23 monsters, 15 weapons, 10 other items. Its towers, arenas, waves, bosses and hero spells need the tower defense core and are listed in PORTING.md under Tower Pixel Dungeon.
- [x] Stop and wait for Onyx. Before Magic Ling, open an issue asking whether to port all of it or a curated set, with a short list of its most distinctive monsters. Onyx answered on 2026-10-23 by asking for the port in batches of ten percent.
- [x] Batched. Port Magic Ling PD monsters (about 350 files) and weapons (74), about 30 monsters per run. Finished 2026-10-24 (batches 6 to 14, see PORTING.md).
  - Batch 1 (2026-10-17), 81 easy monsters, the weapons and items.
  - Batch 2 (2026-10-23, the first ten percent of the big port), 27 monsters, see PORTING.md.
  - Batch 3 (2026-10-24, fifteen percent more), 7 monsters and 17 weapons, wands and items, see PORTING.md.
  - Batch 4 (2026-10-24), the boss groundwork (the Boss base class, GameScene.bossReady, Level.playBossMusic, boss rush always off) and six bosses with five floor 5 arenas. Qliphoth, Crivus Fruits, the Slime Prince (both versions), Sky Goo and the Crab King. Sandbox only until Onyx plays them, see PORTING.md.
  - Batch 5 (2026-10-24), floor 10 and 15 bosses with four arenas. Diamond Knight (chest maze), Diamond King and its harder form, Rival (deep shadow), DM-720 with its pylons. Sandbox only until Onyx plays them, see PORTING.md.
  - Batches 6 to 14 (2026-10-24), the dialog window, every remaining boss with its arena (floors 5, 15, 20 and 25 plus special floors for the hollow, Sothoth, White Yan, Sky Dead, DM-Zero and the Fire Dragon), the Golden City monsters, 21 more weapons and items, and 820 lines of untranslated text.
- [ ] Sandbox. Play the new Magic Ling fights. Floor 15 (Roger, Magic Girl, Fire Magic Girl, Saka Fish), floor 20 (Dwarf General, Dwarf Master), floor 25 (Yog), floor 5 (Crivus Star Fruits), and the special floors (hollow theatre, Cerberus, Morpheus, the two hollow minigames, Sothoth, White Yan, Sky Dead, DM-Zero, Fire Dragon). Talking starts the Dwarf General, Fire Magic Girl and Sothoth fights, the headless test cannot.
- [x] Port Magic Ling's town and hotel as special floors (2026-10-24), 62 characters, see PORTING.md.
- [ ] Sandbox. Visit Magic Ling's town and hotel (Floors panel, Special floors) and talk to the townspeople.
- [ ] Sandbox. Play Magic Ling's boss floors. Force a Magic Ling world and skip to floor 5, 10 and 15 (start new sandbox runs to get the other arenas). Check the chest maze on floor 10 starts its fight, the headless test could not walk into it.
- [x] Infrastructure, done 2026-10-14 as `scripts/port-item.py` (all item kinds) and `scripts/test/ItemArenaTest.java`. Original text, build `scripts/port-weapon.py` the way `port-mob.py` works (copy the weapon and its item sprite, close dependencies, copy strings, add to the journal catalog and the loot tables, headless check), and add weapon checks to `MobArenaTest` (stats roll, enchantments, save and reload). Re-ARranged alone has 97 weapons, so this pays off quickly.
- [x] Matt Edition leftovers. Done 2026-10-15 except the Seven Sins mode and armor magic levels (see PORTING.md). Ported the wands, Throwing Chains, Icy Core, Binding curses, Potion of Vitality, the animation speed setting, the Friendly Thief quest with the Thieves Guild branch and the Ice Caves branch.
- [x] Matt Edition Seven Sins, Consuming Greed and I Hate Myself challenges, armor magic levels with Scroll of Magic Upgrade and Scroll of Pure Magic. Done 2026-10-16, headless checks only. Left out and why are in PORTING.md.
  - Merged onto main on 2026-11-01, MattSinsTest passes.
- [ ] Play Matt Edition's Seven Sins on screen. Hero select, Sins button (sandbox opens it), try Greed (gold multiplier in the buff), Sloth (turn limit per floor), Envy with an empty pack, and the I Hate Myself and Consuming Greed challenges. Read a Scroll of Magic Upgrade on armor from the sandbox item list
- [x] Experienced PD Perks. Done 2026-10-15, 17 of 18 perks. The cycle system stays out.
- [x] Fix the item pictures (`TX_HEIGHT`) and the OOF Thief sprite. Done 2026-10-15, with `scripts/check-sprites.py` so it cannot come back unseen.
- [x] Port Dragonic PD. Done 2026-10-16. Dragon Lair world, 8 monsters, the Dragon boss (sandbox only for now), the Viking and Dragon Knight heroes, 7 weapons, 7 items. Onyx to play the Dragon fight and both heroes, then add Dragonic to `bossPlaytested`. Left out, the Nilheim world (no art in the repo) and items that Shattered already has. See PORTING.md.
- [x] Port Lovecraft PD in full (2026-10-16). 6 worlds, 18 monsters, 3 NPCs, about 90 items, the herb system, three rooms. What was left out is in PORTING.md.
- [ ] Sandbox. Play a Lovecraft world (force Overworld or an Eldritch world). Check the sanity bar (a horror monster hitting you), a plant waking up as a living plant, firing a gun with the SHOOT action, cutting a plant with the Scissors and brewing a herb with the Tincture Bottle, and the elder sign room (drop the sign on the floor sign).
- [x] Finish Lovecraft and Dragonic (2026-10-16). Knowledge gating, Weightstone, Dividing, Heavy Crossbow, Boomerang, Chakram, four chest and key kinds, Nilheim, Dragon phase test. Onyx to play a Lovecraft world and the Dragon fight in the sandbox.
- [x] Port Unleashed PD (all but worlds, which Onyx is redrawing). 23 monsters, 4 items, see PORTING.md. Its six worlds are listed there for later.
- [x] Finish the leftovers of Matt Edition, Reforged, Shittened and Transformation (started 2026-10-17, one agent per mod, each on its own worktree branch). All branches merged, checked 2026-10-22. Only Matt's Seven Sins stays out, as Onyx asked.
- [x] Port the 2026-10-17 batch of 14 mods in full. Polished, Elektrocheckers, Sandbox PD, Community, Blue Archive, Re Blue Archive, DERanged, Re-ReARranged and Xun's PD came in on 2026-10-22 and 23. Estranged added nothing. Half PD, Even Shorter PD, Radar and Custom PD's starting kits are game modes (2026-10-25), Too Cruel PD Trials too (see PORTING.md).
- [ ] Sandbox. Try the Game modes button on the hero select screen (options panel). Start a Half PD run and an Even Shorter run, try a few Radar playstyles and a Required items search (for example "ring of" by floor 5), a Custom PD starting kit, and some Too Cruel modifiers. Tell Claude what feels wrong.
- [x] Port Xun's PD (2026-10-23, merged, the last 28 dead talents and the Wavechaser and Trapper pieces finished 2026-10-25). 66 weapons, 41 items, 6 monsters, the Explorer, Wraith and Engineer heroes with 9 subclasses, 9 armor abilities and 123 talents. The talents that did nothing were finished on 2026-10-25 (Wraith debuff buffs, Grenadier bombs, trap talents, Wavechaser swimming), only a few metamorphosis side effects are left out, see PORTING.md.
- [ ] Sandbox. Play the Explorer, Wraith and Engineer from hero select. Try the shovel actions, the underpass, the Engineer's pulse and fitting a metal part to a weapon, armor and wand, and spawn the Xun monsters from the sandbox list. Then try the talents finished on 2026-10-25, a Wraith whose weakness wears off, a Grenadier throwing a lit bomb and a Trapper stepping on a trap.
- [x] Finish Ryuse's PD and Xun's PD (2026-11-02, branch `onyx/p7-ryusexun`). Ryuse's five helmet slots, the five ring and five artifact limit, the Equipment Page tab and the Polluted Sewers loading tile. Xun's talent parts for other heroes and the Cursed Power artifact checks. See PORTING.md.
- [ ] Sandbox. Start any new run and open the inventory. There is an Equipment Page tab. Wear three helmets from the sandbox item list and check all three show on the page and the backpack keeps only the first.
- [ ] Sandbox. Force the Polluted Sewers world and take the stairs down to a new floor. The loading screen should be the mod's green scrolling tile instead of the splash picture.
- [ ] Sandbox. As the Warrior (or the Freeman, whose catalog now offers these talents), read a scroll of metamorphosis and swap a talent for Apart Anything or Demolition. Check the SMELT action on a spare sword and the DEMOLISH action on the pickaxe at a barricade or door.
- [ ] Sandbox. As the Wraith with Cursed Power at +3, wear a cursed horn of plenty or cloak of shadows and check it charges and can be used.
- [x] Finish Tower PD. Done 2026-10-22. The arenas, towers and bosses came in on 2026-10-17. The last run added its three heroes (Necromancer, Tank, Priest), all 31 hero spells, the spell book, 11 rooms, Free Bee, Magic Shard, Gorematia Spirit, the wisp of light, Blood Reaper, Scroll of Unspeakable Horrors and the Evasion glyph. Left out on purpose, its menu scenes, Curved Knife, its copy of the Short Sword, Mercenary (unfinished in the mod) and the debug tools (see PORTING.md).
- [x] Pick which mods are in a normal run. Done 2026-10-22. The Mods button on the hero select screen opens a list with a tick box per mod, replacing the one mod Single mod choice.
- [x] Transformation PD, rest after the 2026-10-17 finish run. Done 2026-10-22. Freeman, the catalog, cleric spells, Surface town and the NPCs came in on 2026-10-18, the Necronomicon and the last talents on 2026-10-19, and Quick Search, Slime Greenhouse, Original Monster, Quality Absorption and the Slime Girl's Sprout action on 2026-10-22. Still out on purpose, the Extraction Raid, the Dungeon Doctor's Chinese only quiz and the mod's game modes (see PORTING.md).
- [ ] Sandbox. Play the new classes from hero select (now also the Tower Necromancer, Tank and Priest, and the Mods picker), each tower boss floor, and a Transformation world on floors 10 to 25 to see its boss.
- [x] Experienced PD cycle system and Efficient Bartering. Done 2026-10-16, as multipliers (no 64 bit stats), opt in by the Endless cycles challenge or the sandbox button. Merged 2026-10-17, Endless cycles is challenge 17 and always unlocked.
- [x] Ryuse extra equipment slots, Equipment Page and Damage class. Merged 2026-10-17 from `onyx/p2-ryuseslots`. Matt's Seven Sins branch (`onyx/p2-mattsins`) stays unmerged, Onyx said to leave it.
- [x] Finish Transformation PD, Summoning PD Reincarnated and Re-ARranged PD in full (Onyx asked 2026-10-18). Merged 2026-10-19 from onyx/p3-transf, onyx/p3-summoning and onyx/p3-rearranged, what stays out is in PORTING.md. Summoning's starting knife is `ConjurerKnife` because Re-ARranged also has a `Knife`.
- [ ] Sandbox. Play the new heroes. Re-ARranged's Gunner, Samurai, Adventurer, Knight, Medic and Archer, Summoning's Conjurer (summon with the froggit staff), Transformation's Freeman (metamorphosis windows, the prism). Then a Labs world on floors 21 to 24 and floor 25 with Labs forced (Rebel leader), the Abyss world on floors 21 to 24, the temple and Surface town special floors, and the Cursed talents challenge.
- [x] Batched. The last core pieces of Transformation, Summoning and Re-ARranged (Onyx asked 2026-10-19). Started 2026-10-19 on branches onyx/p4-transf, onyx/p4-summoning and onyx/p4-rearranged, one agent each. Anything that changes Shattered's own heroes or items is an opt in challenge, so normal runs stay the same. Merged 2026-10-22.
- [x] Wire in the redrawn Deep, Unleashed and Spacebase art (2026-10-19). 18 new worlds, Deep's three older worlds get the new sheets. See PORTING.md.
- [x] Redraw the SPS sheets in Claude Design (14 tile sheets, tiles5 skipped), then hand them to Claude Code.
- [x] Wire in the redrawn SPS art (2026-10-19). 14 new worlds. See PORTING.md.

- [x] Crash list. Every crash goes into crashes/crashes.jsonl, "fix bugs" works through it (2026-10-23)
- [x] Journal item list crash from the Transformation item sheet (2026-10-23)
- [x] FirebloomHerb and SorrowmossHerb need description text (2026-10-29, rewritten to match their effects)
- [ ] Bot check of the sandbox play tasks (2026-10-26). All headless tests passed. The every boss floor tour checked floors 0 to 251 and fixed two crashes (a Caves pylon dying before it powered up, and arriving at Transformation's Surface town). Air challenge boss floor logs vision errors at the map edge (caught, not a crash).
  - 2026-10-29. Full bot games (floor 1 to 26 and back, seed 4242) passed with no crash for Gunner, Samurai, Adventurer, Knight, Medic, Archer, Conjurer, Freeman, Necro hero, Tank, Tower priest, Explorer and Wraith. Engineer, Summoner and Rat King passed on 2026-11-01, and so did the new Elf, Necromancer and Gnoll. The boss tour from 252 ended by itself after 3 floors, at Forest Poison's boss floor (254) the bot's exit did not work ("used the exit, went false") and the tour quit. Find why, then run 254 onward.
- [x] Port the content of the 19 tiny Shattered mods (2026-10-29, all done or skipped by 2026-11-13, checked against PORTING.md. Only Minecraft PD is left, a retexture waiting for redrawn art, and Palantir has nothing portable). Five helper branches hold work in progress, none compiled yet. Each branch has a "paused" note with exact next steps at the end of its PORTING.md. Merge them into main one at a time once each compiles and passes check.sh.
  - `worktree-agent-a78c077696a5ed1a2`, Elemental PD. Done and merged 2026-10-31 (Alchemist hero, flask, stones, three game modes, three boss floors in the sandbox). See PORTING.md.
  - `worktree-agent-aa7f11d7f6aae4aa6`, Music Implant (written as game modes, never compiled) and Clairvoyant (not started, it adds an Apprentice hero).
  - `worktree-agent-a256479b2be8b8ca5`, Modded, Speedrun and Old Speedrun as game modes (strings still to write). Lore (Goo hero), Trap Dungeon (36 monsters, 38 traps) and Re-Remixed (levels, town, skills) not started.
  - `onyx/p6-oldmods` (in worktree agent-a509795745a9576f3), the six very old mods. Soft written as a game mode (never compiled). Buttered's Arena mode and 3oiDburg's two tweaks planned, not started. Shattered Ice Dungeon and Shattered Ice PD only add art that needs redrawing, Minecraft is only a retexture.
  - Done 2026-10-30, merged. `worktree-agent-a41ac4823a86cfe66`, the four Sprouted mods. Easier Sprouted becomes nine game modes plus the Unstable Wand, Regrown adds a Sacrificial Dagger and Monster Soul, Deistic adds races, race artifacts, Blastseed and the Arcane Singularity. Palantir has nothing portable (Sokoban floors that need Sprouted).
  - `items.png` changes on several branches will conflict. Rerun each branch's `port-itemsprites.py` line on top of main instead of merging the picture.

- [x] Boss crawl option on the title screen, bosses easiest to hardest (2026-10-26)
- [x] Boss crawl ends on the Amulet floor after the last boss, taking the Amulet ends the run and ranks it (2026-10-27)
- [x] Song playlists. Name a playlist, add or remove songs, play it in order or shuffled (2026-10-27)
- [x] Twelve new Onyx badges with the onyx gem icon (2026-10-27). World Hopper, Mod Sampler, Every Floor a New World, Boss Buffet, Complete All Bosses, Curious, Sharpshooter, Inscribed, True Love, Capybara Friend, Short Story, Mixtape
- [ ] Sandbox can't earn badges, so play a normal run to see the new Onyx badges pop up (World Hopper by floor 14 or so, Mod Sampler, Capybara Friend if a sewer floor has the nest)
- [x] Songs. Name of the song playing at the top left (click it to like, ban, skip or add mid game), list opens on the playing song, add button on every song that defaults to the last playlist used, ban button that keeps a song out of every shuffle, and no more music cut out when clicking in the Songs window (2026-10-27)
- [x] Boss crawl in segments (2026-10-27). Not a sandbox run any more. Starts in Transformation's surface town (the Dungeon Doctor's village), and before each floor's bosses the hero is back in the town with 1500 more gold, a merchant who sells every item without running out, and a glowing lake that heals 10 a turn and stops hunger
- [x] Boss crawl merchant buys items too, and lists his goods from most to least expensive (2026-10-27)
- [ ] Play a boss crawl and check the merchant prices, the gold amount and the pool glow on screen
- [x] Mods button on the title screen in place of News, a list of every mod with its summary and a cross to ban it from the shuffle and the boss crawl (2026-10-28)
- [x] Boss crawl difficulty after picking the hero. Easy, medium, hard and insane go through a quarter, half, three quarters or all of each floor's bosses (2026-10-28)
- [ ] Look at the Mods list and the boss crawl difficulty window on screen
- [x] Songs. A song picked by hand no longer loops forever, it plays once and carries on with random songs. Skip always works, from the floor's own music too (it starts a shuffle). A shuffled song keeps playing across floors instead of being replaced by the floor's music (2026-10-28)
- [x] Boss crawl bosses sorted easiest to hardest on every floor and split into four groups of about the same size. Easy fights the easiest group, each step up adds the next, Insane fights all. Three copy fights taken out (2026-10-28)
- [x] Check that Abyssalnite's final floor (Cthulhu) can be won. Done 2026-10-28, the fight was rebuilt from Onyx's animation page, he can be beaten and the floor opens an exit where he was
- [ ] Play the new Cthulhu fight (sandbox, Special floors, Final arena) and say what to change. He now grasps, slams, mind blasts and fires the beam, the tentacle strike is gone and all music is off for now
- [x] Port the six small mods (2026-10-29). Modded PD, Speedrun PD and Old Speedrun PD as game modes, Shattered Pixel Lore as The Goo's Story game mode, Shattered Trap Dungeon as the Trap Dungeon game mode with its 30 monsters, 22 traps and 19 items, Re-Remixed's boss arenas, town and very last floor
- [x] Port Re-Remixed Dungeon's three hero classes (Elf, Necromancer, Gnoll) with their skills system, and its run layout (town on floor 0, fake amulet on 26, real one on 27) as a game mode (2026-11-01). See PORTING.md
- [x] Onyx reviewed every world's stage (2026-11-01). The stages were right. The 33 worlds that looked wrong had tile sheets in the old Shattered grid and were rebuilt (`scripts/remap-oldsheets.py`)
- [ ] Onyx checks the 33 rebuilt worlds on the Fixed Worlds Check page (`build/world-stage-check/Fixed Worlds Check.html`, he pastes his answers)
- [ ] Play the Elf, Necromancer and Gnoll on screen (Skills button, deathlings, Gnoll sheep) and the Town and Two Amulets game mode
- [ ] Play the new game modes on screen (Speedrun timer and restart, Bones%, The Goo's Story, Trap Dungeon) and Re-Remixed's three boss arenas in the sandbox
- [x] Port Re-Remixed Dungeon's twelve skills for the Warrior, Mage, Rogue and Huntress with their mana, as the Re-Remixed skills game mode (2026-11-13)
- [ ] Play the Re-Remixed skills mode on screen with each of the four heroes
- [x] Port Music Implant SPD (light, horror, satiation and 34 perks as game modes, candle, torch, wax and wick). See PORTING.md
- [ ] Play Music Implant's game modes on screen (Light and Horror, Satiation, a few perks) and say what to change
- [x] Port Clairvoyant PD (the Apprentice hero with the Channeller, Spell Hand, Eighterstaff, Power Bracelet, Wild Magic, stable elementals). See PORTING.md
- [ ] Play the Apprentice on screen (spell hand, Wild Magic, Channeller) and say what to change
- [ ] Run the headless tests for Soft, WuWuWu and the Buttered Arena (`scripts/test-one.sh GameModesTest` after `FAST=1 scripts/check.sh --quick`), then play the Arena on screen and say what to change Headless part done 2026-11-13, GameModesTest passed 402 of 402 and the Arena played all its waves. Only the on screen play is left.
- [ ] Play Elemental PD's Alchemist and its three boss floors (Special floors in the sandbox panel). Built 2026-10-30, not seen on screen yet.
- [ ] Play the Sprouted mod ports on screen. The nine Easier Sprouted modes and the four Deistic races in the Game modes window, a Deistic race run to floor 10 (race artifact from the floor 5 boss, Tome of Specialty from Tengu), and the Sacrificial Dagger, Monster Soul and Machine Kit from the sandbox item list
- [x] Balance check (2026-11-01). `scripts/test/BalanceReport.java` builds 150 seeded runs and lists every monster and item per floor, `scripts/balance-report.py` turns it into charts (page at https://claude.ai/artifact/7jX1cz5JRVjYiSV9YJXbbB).
- [x] Balance fix (2026-11-01). Every mod's world now spawns what the mod itself spawned on that floor (`scripts/mod-spawns.py` writes `ModSpawns`), instead of the roster's depth ranges. Matt's guild and snowfield follow its own tables too. Floors 1 to 5 no longer have any monster that can one-shot 30 health.
- [ ] Play a few early floors in Cursed, Abyssalnite and Deep worlds and say whether the monsters feel right now. SPS now has every monster its tables name (2026-11-01).
- [x] Badge popup shows the badge name and what earned it under the icon, and stays 3 seconds (2026-11-01). Not seen on screen yet.
- [x] Balance pages for every section with real fight damage (2026-11-01), `build/balance-floors-*.html`.
- [ ] Onyx to decide on Unleashed's Frozen Caves. Its wolves come from Unleashed's frozen region (its floors 25 to 29) but the world sits in our caves, so they hit about 28 against a caves average of 16.
- [ ] Onyx to decide on the balance findings in BALANCE.md (12 monsters too strong, 17 too weak against Shattered). Nothing changes in the game until he says so.
- [x] Port everything left that needs no redrawing (2026-11-01), run as parallel branches, merged one at a time. All four merged and checked together on 2026-11-02
  - Tower PD's tower defense as a game mode with its own title screen button, like the boss crawl
  - The rest of SPS's monsters, and add them to its spawn tables
  - Shittened's Skin system
  - Transformation's bosses and talent tied monsters, Matt's Seven Sins branch (`onyx/p2-mattsins`), Goblins' pet eggs
- [x] Tower PD's tower defense game as its own mode (2026-11-01). Tower defense button on the title screen, the mod's level select and tower selection screens, story and endless arenas with unlocks, the victory window. See PORTING.md.
- [ ] Play the tower defense mode. Title screen, Tower defense, pick a hero, look at the level select (arrows, amulet button for modes, castle button for towers, story and endless button at the top left) and start Arena 1. Buy a tower from the gnoll shop, place it, hold the waves and win. Check the window after the win and that Next arena starts Arena 2. Say if any screen looks wrong, they have not been seen on screen yet.
- [x] Port Shittened PD item skins (2026-11-01). 532 skins for 16 items, the skin journal page, 16 badges, the lego step, the soiled fist speeches. See PORTING.md.
- [ ] Play the Shittened skins in a sandbox run. Give yourself a Leather Armor and a Firebloom seed, choose APPLY DYE on the armor and pick the seed, the armor should turn orange. Try the Warrior's Seal with a seed and then fix it to armor (the armor sparkles in the seal's colour), a Spirit Bow with a Torch (it should shoot flaming arrows), and the Glaive with an Unstable Brew twice. Open the journal, catalog, fifth button, to see the skins page. Note that sandbox runs do not fill the journal, a normal run does. Tell Claude what looks wrong.
- [ ] Play Transformation's own boss floors in the sandbox. Force a Transformation world and skip to floor 5 (the Warrior), 10 (the Rogue's prison, start new sandbox runs until it rolls), 15 (the Huntress), 20 (beat the Dwarf King, then talk to the shop owner on the throne for the Great Shopper) and 25 (beat Yog, then talk to the Great Imp). Tell Claude which ones can go into normal runs
- [x] Goblins PD pet eggs and the hero pet fields, so pets hatch in play (2026-11-01). See PORTING.md.
- [ ] Hatch a Goblins pet on screen. Give yourself a klik soulorb from the sandbox item list, walk 200 turns (or drop it on a fire), break it open and check the Spider Klik follows you down the stairs. Try the egg too (10 turns makes a Bunny)
- [x] Port the rest of SPS (2026-11-01). Every monster its spawn tables name, 50 more regular monsters, its floor 5 to 20 bosses on its own arenas (sandbox only) and six side boss arenas as special floors, three wands and nine enchantments. Left out and why is in PORTING.md.
- [ ] Play SPS worlds and its boss floors in the sandbox (force an SPS world, skip to 5, 10, 15 or 20, and Special floors, SPecial Surprise PD) and say what to change. Not seen on screen yet.
- [x] Locked start for friends. A copy from GitHub plays plain Shattered until Yog is beaten, Onyx's copy keeps everything with a Friend view switch (2026-11-02). See PORTING.md.
- [ ] Turn Friend view on (top left of the title screen) and look at the welcome window, hero select and a few floors, then say what to change

- [x] Finish Tower PD's leftovers (2026-11-02). Rat King news on the level select, the mode window with Tutorials and puzzles (the mod's tutorial and puzzle stage) and Versus shown locked, the Curved Knife, Tower colour markers fixed. Mercenary stays out, the mod never finished it. See PORTING.md.
- [ ] Play the Tower PD leftovers. Title screen, Tower defense, pick a hero. On the level select press the mode button at the top left, read each mode's info, pick Tutorials and puzzles and start the tutorial, read the signs and place a tower. Win Arena 1 in story mode, go back to the level select and press Start, the Rat King should speak first. In a sandbox run give yourself a Curved Knife from the item list as the Duelist and check its picture and text (its ability ends the run on purpose).
- [x] Finish Blue Archive PD and Re Blue Archive PD (2026-11-02). Students Only game modes for both, Sora, Cherino and Akira as the shop, forge and Imp NPCs, the students' badges, the punching bag on floor 26 and Re Blue Archive's small visual extras. See PORTING.md.
- [ ] Try the Students Only modes. On hero select open Game modes, Blue Archive PD, turn on Students Only and close the window. Only the nine students should be left on hero select. Do the same with Re Blue Archive PD (eleven students). In a sandbox run with either mode on, skip to floor 6 and check the shopkeeper is Sora (a girl, no coin), floors 11 to 14 for Cherino at the forge, and with Re Blue Archive's mode floors 16 to 19 for Akira as the Imp. Then skip to floor 26 and hit the punching bag above the Amulet.
- [ ] Play Noa (Re Blue Archive) to Tengu, pick Double Barrel and equip a second handgun, it should ask which hand. Look at a gun in the upgrade window (bullet damage line), and with 2000 favor at the blacksmith check the Engrave button. As Mari, the miracle damage numbers should carry a small new icon.
- [x] Title screen Game Modes button in place of Tower defense, a grid of every mod with game modes plus Tower defense, each with its mod icon (2026-11-13)
- [ ] Look at the Game Modes grid on the title screen. Turn a mode on from a tile, press Play and check it is on in the run. Press the Tower defense tile and check it still opens tower defense.
- [x] Goo's Story, the Goo absorbs items it lands on, its talents have icons, hero select is locked to the Goo (2026-11-13)
- [ ] Play the Goo's Story again. Walk onto an item, check the talent window shows four icons, and check hero select only offers the Goo. Then decide whether floors 1 to 4 should be locked to plain sewers.
- [x] Port Shattered Ice Dungeon as one sewers world, the Frozen Sewers, with its tiles, icy water and drifting snow (2026-11-13)
- [x] Check PD-ice for anything Shattered Ice Dungeon did not already bring. Nothing new, its other region sheets are plain old Shattered art (2026-11-13)
- [ ] Look at the Frozen Sewers world on screen. In the sandbox pick it for floor 2 or 3, check the walls, floor, water and doors look right and the snow drifts

## Smaller Shattered mods, port one at a time (added 2026-11-13)

Onyx's order. Finish one mod (port, check, commit) before starting the next, to keep usage down. Repos are in `scripts/mods.txt`.

- [x] Port Powered PD (key `powered`, about 9% the size of Shattered). Smujb's rework, elements and a custom game setup. Skip what newer Cursed PD would bring. Done 2026-11-13. Jellyfish, shop guardians, beer and whiskey, and its difficulty as game modes. The rest is its own weapon and stat system, see `docs/game-notes.md`
- [ ] Try Powered PD in play. Turn on Powered Shops in Game modes, rob a shop and see the four golden guardians rise. Drink a beer and check the stumbling feels fair. Look for jellyfish in piranha pools from floor 4
- [x] Port what the original Too Cruel PD has beyond Trials (key `toocruelold`, 9%). Done 2026-11-13. Nature Wands (basis wand, thermal, fluid and cycling tri wands) and Mirror of Rage (Mirror Wraith) as game modes. Zealot turned out to be a weapon curse. Blackjack, Dance Dance and Dynasties left out, see PORTING.md
- [ ] Try Nature Wands and Mirror of Rage. Turn on Nature Wands in Game modes, find a basis wand, put it in the alchemy pot with two seeds (for example Firebloom and Icecap) and zap the tri wand. Turn on Mirror of Rage and see the wraiths rise
- [x] Port the original Too Cruel PD's better curses (Ain't No Rest For the Wicked, key `toocruelold`, 17 weapon curses in `items/weapon/curses/challenged`, Zealot the biggest) as a game mode. Done 2026-11-15, the No Rest for the Wicked mode, see PORTING.md
- [ ] Try No Rest for the Wicked. Turn it on in Game modes under Too Cruel Pixel Dungeon, then wear a cursed weapon (about a third of the weapons you find are cursed). Try a zealot weapon, kill something and watch the hero take over
- [x] Port Chancel PD (key `chancel`, 9%). Done 2026-11-14. Gear only, its crab and cloud were already here from Trap Dungeon and its bow is a Huntress rework. Pavise, knobkerry, kpinga, two darts, four stones, four scrolls, four potions, ring of aptitude and more, see `docs/game-notes.md`
- [ ] Try Chancel PD's gear. In the sandbox item list pick the pavise, the scroll of supernova, the potion of thunderstorm and the stone of linkage, and check each one does what its description says
- [x] Port Arknights PD (key `arknights`, 8%). Done 2026-11-14. Its sixteen monsters, in the sandbox and the bestiary. The heroes, the guns (Exusiai's skills) and the Frost Nova story stay out, see `docs/game-notes.md`
- [ ] Look at Arknights PD's monsters. In the sandbox monster list pick the Dublinn scout, the touch of the Sanguinarch and the Sarkaz engineering drone and check they fight the way their descriptions say
- [x] Port Arknights PD's Sarkaz centurion, its floor 5 boss (`SarkazCenturion`, 394 lines, `SewerBossLevel` summons slugs and scouts), as a boss floor like the Devoted bosses. Done 2026-11-15. Arknights has no worlds, so the fight is a sandbox Special floor only (not on floor 5 of a run, not in the boss crawl)
- [ ] Play the Sarkaz centurion in the sandbox. Floors panel, Special floors, Arknights PD, "Sarkaz centurion boss, the sewer arena". Walk to the middle of the top room. Check the charged blow, the two rages (slugs come in) and the sleep after each rage (scouts come in)
- [x] Port Expanded SPD (key `expanded`, 6%). Stronger versions of every regular monster, soul pact rooms.
  - Batch 1 done 2026-11-14. The 22 talented enemies as the Talented Enemies game mode, the golden skeleton as a rare prison skeleton, the energy slime in the sandbox
  - Batch 2 done 2026-11-14. The wooden spoon trinket and its 13 foods, the claymore, the Spectronomicon artifact and the vitality glyph. The monkey fist is left out, the mod never finished it
  - Batch 3 done 2026-11-14. Soul pact rooms with the Wanderer, who trades upgraded gear for max health. The mod's two soul pact badges are left out
- [ ] Try a soul pact room. They are rare (about one every 8 to 10 floors past the sewers). Behind an iron door the Wanderer sells four upgraded items, each paid for with max health that never comes back
- [ ] Try the wooden spoon. In the sandbox give yourself the Wooden spoon trinket, then pick up food on the next floors. Rations, pasties, berries and cooked meat should turn into the mod's foods (bread, buns, honey, ribs, golden berries and more)
- [ ] Try Talented Enemies. Turn it on in Game modes, start a run and read a few monster descriptions, each says its new ability at the end. Shamans should bless their friends and golems should seal doors
- [x] Port Ringed PD (key `ringed`, 4%). New rings, elemental buffs, traveler spells.
  - Batch 1 done 2026-11-14. Rings of healing, take out, time traveler and discount, the iron thimble, the wedding ring, the old ring, the shard of hunger, the viper and the slime with a ring
  - Batch 2 done 2026-11-14. The Traveler, a third subclass for the Mage (gnosis eye, elemental skills and bursts for all 13 wands, elemental reactions, three talents), the ring of Nahida and the Nanbei green beans
  - Batch 3 done 2026-11-14. The Hacker hero class (portable terminal, hacks, overclock, Trojan Master, Architect, Broadcast Storm, hologram dagger, cracked terminal) and the Threshold Line challenge
- [ ] Try the Ringed PD rings. In the sandbox give yourself a ring of time traveler and a ring of take out and wear both. Walking should feel quicker, the time traveler ring's percent shows on its icon after you hit things, and a free meal message turns up now and then. Then visit the blacksmith with 1500 favor for the iron thimble
- [ ] Try the Traveler. Start a Mage, beat Tengu (or use the sandbox) and pick the Traveler from the mask. You get a gnosis eye. Zap the staff at a monster, it now uses an elemental skill for 2 charges. Fire a wand of fire at something standing in water to see a reaction name pop up. When the eye shows 100, use its Elemental burst. The toggle action on the eye switches back to normal zaps
- [ ] Try the Hacker. Pick him on the hero select screen. Tap the portable terminal and pick a monster, a number pops up and its health bar shrinks for good. Hit things to add more. Watch the temperature on the terminal's quickslot, at the limit it stops working until it cools. Try the Threshold Line challenge too, you start with 1000 gold that slowly drains
- [x] Port Torment PD (key `torment`, 4%). Bows and arrows, venom wands, new swords.
  - Done 2026-11-14 in one batch. Six bows with arrows, eleven melee weapons, the cobalt scythe, wand of plasma, experience belt, impulse and soporific, composite armor, electroshock and four monsters. The Archer hero is a separate task below
- [ ] Try the Torment PD bows. In the sandbox give yourself an exact bow and equip it. You should get a quiver of arrows. Tap the bow and pick a monster to shoot, then walk over to pick some arrows back up. Try the double shortswords too, their menu switches between a fast and an accurate style
- [x] Port Torment PD's Archer hero (key `torment`). A fifth class from the mod, 15% more damage, starts with the old bow and 50 arrows, has its own sprite (`archer.png`) and class armor
  - Done 2026-11-15. `HeroClass.TM_ARCHER`, the Torment Archer, with the mod's sprite, kit and mithril chainmail with Sharp Eye. The mod had no talents or subclasses, so he uses the Huntress's talents, Sniper and Warden, and three new Sharp Eye talents
- [ ] Try the Torment Archer. Pick him on the hero select screen. He holds the old bow and has 50 arrows. Shoot a few monsters with the bow's Shoot action. In the sandbox give him class armor and use Sharp Eye, every enemy in sight should catch fire and stay rooted
- [x] Port Scorched PD (key `scorched`, 3%). Elemental spells, pistol, siege machine. All four heroes are in.
  - Batch 1 done 2026-11-14, the Heretic hero class (two subclasses, 26 talents, three armor abilities, bone blade, blind powder, fiends). Left, one batch each. The Alchemist (Pistol clashes with Lovecraft's `guns/Pistol`, Siege Machine, Exoskeleton, Mount N Load, Anvil and WndAnvil, InnovationSpell). The Elementalist (ElementalSpell, SpellWeave and WndSpellWeave, ElementalArmor, ClothArmorVariant, Reaction, ElixirOfEmberBlood, Resonance, Aether Blink, Conduit). Handoff in `build/scorched/handoff.md`
  - Batch 2 done 2026-11-14, the Troll hero class (Warsmith and Geomancer, 26 talents, Sapper, Cape and Great Throwing Weapon, smith's hammer, reforge window).
  - Batch 3 done 2026-11-14, the Alchemist hero class (Trailblazer and Innovator, 26 talents, Exoskeleton, Siege Machine and Mount N Load, the pistol you load with potions in the alchemy pot, the innovation spell). Left, the Elementalist.
  - Batch 4 done 2026-11-14, the Elementalist hero class (Binder and Spellweaver, 26 talents, Resonance, Aether Blink and Conduit, the fire, frost, lightning and chaos spells, the spell weave window, elixir of ember blood).
- [ ] Try the Elementalist. Pick her on the hero select screen. Tap the fire spell once to focus it, then again and pick a monster to burn it. Frost and lightning work the same way. As a Binder, focus fire and hit something next to you. As a Spellweaver, cast a few spells and tap the weave button on the right.
- [ ] Try the Heretic. Pick him on the hero select screen. Tap your bone blade or armor and choose curse, then upgrade it and see the curse stay. With cursed stench or overgrowth armor, getting hit freezes or roots the monsters you can see. As the Summoner, kill a burning or bleeding monster to raise a fiend
- [x] Port Survival PD (key `survival`, 3%). Yharnam level, mercenaries, second Caves boss.
  - Done 2026-11-14 in one batch. Frying pan, tinder, five foods and two game modes. The Yharnam level, mercenaries and second Caves boss were never in the mod's game, only unfinished drafts in its repo root, so they were left out
- [ ] Try Survival PD. In the Game modes window turn on Cooking Kit and Foraging and start a run. Kill a rat, pick up the dead rat, then tap the frying pan and pick the rat to fry it into a tailed cutlet. Walk through tall grass to find berries and puffballs
- [x] Port Satori PD (key `satori`, 2%). Touhou theme, hallow level and boss.
  - Batch 1 done 2026-11-14. The Hallow world, the unknown presence, the serpent blade and the peachwood sword of lightning.
  - Batch 2 done 2026-11-14. The Hallow boss floor (`HallowBossLevel`, `MazeBalanca`, the Author NPC). It guards floor 25 after a Hallow world in place of Yog (sandbox only until Onyx plays it) and is under Special floors as "Author boss, the Hallow mazes". The Author gives a +3 wand of humor where the mod gave the Amulet.
  - Batch 3 done 2026-11-15. Flandre Scarlet as a new hero class (`SatoriFlandre`), open from the start and hidden in the locked friend copy. Laevatein (`MahoStaff`), mana, dissolving in water, the quicklime reagent, the Destroyer and Devil subclasses, Scarlet Night as her one armor ability, and 21 new talents made up to fit her kit.
- [ ] Try Flandre Scarlet. Pick her on the hero select screen. Tap a wand or Laevatein and pick Charge to pay mana for a charge (her wands never recharge by themselves). Feed a spare wand to Laevatein with Imbue. Step in water to see her dissolve, and throw quicklime at a puddle to dry it
- [x] Port Clover PD (key `clover`, under 1%). A few items. Done 2026-11-15, wand of anti-magic, flying carpet, stone of double enchantment, four-leaf clover and the Forgetful game mode.
- [ ] Try Clover PD's things. In the sandbox item list find the wand of anti-magic and zap a shaman, warlock or golem (it drains their magic, then zap anything else to release the stored energy as damage). Equip the flying carpet and tap Fly. Put two stones of enchantment in the alchemy pot for a stone of double enchantment. Turn on Forgetful under Clover Pixel Dungeon in the Game modes window
- [x] Port Serenity PD (key `serenity`, under 1%). A few items. Done 2026-11-15. It turned out to be a hero class, the Cleric, ported as the Serene Cleric with the Priest and Monk subclasses, 17 talents, handwraps and the Holy Leap, plus the Hardier Heroes game mode.
- [ ] Try the Serene Cleric. Pick him on the hero select screen (he uses the Mage's look, as in the mod). Check the handwraps hit hard, take Blessing of Protection and stand at full health to see the barrier, and at level 10 or more with Blessing of Life let something kill you with no ankh to see him rise again two levels lower. Also try the Hardier Heroes game mode under Serenity PD in the Game modes window.
- [x] Port Ech PD (key `ech`, under 1%). Huntress combo and the Abyssal Nightmare.
  - Batch 1 done 2026-11-15. Champion Horde, Possessed Monsters and Ech Rules game modes, six new champion kinds, the abyssal nightmare.
  - Batch 2 done 2026-11-15. The Adventurer hero class (the Ech Adventurer), see PORTING.md.
- [ ] Try the Ech Adventurer. Pick him on the hero select screen. He starts with the staff, seal, cloak, bow and all four bags but only 13 health. Kill Tengu and read the mask to become the All Rounder, then look at the 13 armor abilities when you make class armor
- [ ] Try Ech PD's modes. In the Game modes window under Ech Pixel Dungeon turn on Champion Horde and Possessed Monsters and start a run. Look for champions with new colours, and kill a darkened possessed monster to see an abyssal nightmare climb out. Ech Rules makes everything much harder

## Play original mods (asked 2026-11-15)

- [x] Play original mods, first part (2026-11-15). Mods list on the title screen, Play an original mod button, `WndOriginalMods`. The 40 mods that publish a desktop jar on GitHub are in `assets/original-mods.txt`. The first tap downloads the jar to %LOCALAPPDATA%\OnyxPixelDungeon\originals\(key), then it runs as its own program with user.home set to its own folder, so its saves stay apart. `make-exe.ps1` now keeps java.exe in the app's Java for this.
- [x] Play original mods inside the Onyx window instead of a pop up (2026-11-15, `OriginalModRunner`). Old engine mods still open in their own window.
- [ ] Try it. Title screen, Mods, Play an original mod, tap Ech Pixel Dungeon (24 MB). It should download and play right in the Onyx window. Esc on its title screen comes back.
- [x] Original mods with no desktop jar (2026-11-15). 28 built from their own source and uploaded to the `original-mods` pre-release on GitHub, now in `original-mods.txt` (68 mods in all). Only build fixes were made (Android modules dropped, newer Gradle, deleted library test versions swapped for releases, two dead imports).
- [x] Four original mods that did not build (Clairvoyant, Girls Frontline PD Reborn, Music Implant, Ryuse's PD). Built and added to the list 2026-11-15, 72 mods in all.

## Final port queue (set 2026-11-15)

Every Shattered mod left on Dominowood371's public mod list (github.com/Dominowood371/Pixel-Dungeon) that has code on GitHub, plus the leftovers of mods already in. Work top to bottom, one mod per fresh session (or one agent), commit, check it off, then the next. Sizes for the new ones are the bytes of Java files Shattered does not have, as a share of Shattered's core (this reads a little low, Chancel measured 5% this way and 9% the old way). Add each new key to scripts/mods.txt when the port starts.

Leftovers of mods already in

- [x] Fix four Transformation sandbox boss floors (Prison new boss, Huntress boss, city boss, halls boss) that build TransformationRunBossLevel instead of their own level. Found by BossCrawlTest on 2026-11-13. Fixed 2026-11-15, the chooser now honours the asked for variant, normal runs still get the tower boss.
- [x] Port Torment PD's Archer hero (key `torment`). See the item above in the Torment section.
- [x] Port Arknights PD's Sarkaz centurion, the floor 5 boss (key `arknights`). See the item above in the Arknights section.
- [x] Port the original Too Cruel PD's 17 weapon curses (key `toocruelold`). See the item above in the Too Cruel section.
- Blocked, out of the queue. Minecraft PD's retexture (key `minecraft`), the last piece of the 19 tiny mods task. Its tiles, items and UI art are copied straight from Mojang's Minecraft textures, which the mod's GPL license cannot cover, so none of it can ship here. The whole set has to be redrawn from scratch before there is anything to port. Checked 2026-11-13, confirmed and moved out of the queue 2026-11-19.
- [x] Greedy PD leftovers (key `greedy`). All six hard boss arenas landed 2026-11-19, one batch each, which finishes the mod. Batch 1 the `Boss` base, hard Goo, his arena and the Game modes toggle `GreedyHardBosses`. Batch 2 hard Tengu, his beam counter and his arena. Batch 3 hard DM-300, its spell turrets and its arena. Batch 4 the hard Dwarf King and his throne room. Batch 5 the mod's second floor 20 fight, NewHardDK and NewHDKLevel with the HDKBuff, HDKItem and HDKSummon helpers. Batch 6 the floor 25 arena, YogReal with YogRealFist and YogRealLevel. The Shiva bangle and multi wielding went in the same day. See the Greedy items at the end of this file.
- [x] Fellow PD leftovers (key `fellow`). All items done 2026-11-23. The Chief and the Magician (the mod's third Warrior and Mage subclasses, they were never hero classes) with their six talents, the start kit and the Crazy Plants game mode done 2026-11-23, which finishes the mod. The Feast armor ability and the bone soup stay out (see PORTING.md).
- [ ] Try Fellow's two new subclasses. Start a Warrior, beat Tengu and pick the Chief, take More Recipes and cook a dungeon salad, and try IMAGINE on a fellow cola. Then start a Mage, pick the Magician, zap a few times and press the Tricks button to cast them. Tell Claude what feels off.
- [x] Lustrous PD leftovers (key `lustrous`). Its four reworked heroes are in as the Lustrous Warrior, Mage, Rogue and Huntress (2026-11-23, see PORTING.md). The traps were done 2026-11-19. The "six trap levels" turned out to be four trap classes, and only the armageddon trap is new content (see PORTING.md).
- [ ] Try the four Lustrous heroes. On the hero select screen pick the Lustrous Warrior, Mage, Rogue or Huntress. Each plays like the Shattered hero of the same name with the class bag from the start. The Mage should see a wand's level after one zap, the Huntress should see enemies 2 tiles away through walls, and the Rogue should find more secret rooms. Tell Claude if any of them feels too close to the Shattered hero to be worth keeping.
- [ ] Try the Lustrous armageddon trap. In the sandbox place it from the trap list on a deep floor and step on it. More monsters should arrive, everyone gets thrown onto grass, grass covers the floor and fires start away from you. Tell Claude whether it should also turn up on floors 22 to 24 like in the mod, it is sandbox only for now.
- [x] Hollow Dungeon leftovers (key `hollow`). Worlds done 2026-11-19 (the Forgotten Crossroads, King's Pass and Dirtmouth, the mod's only three looks). Geo and the map quest with Cornifer done 2026-11-23. The False Knight arena came in 2026-11-23 as a floor 5 boss variant. Benches (a mod terrain) and the Shade death mechanic stay out.
- [ ] Sandbox. Play the False Knight arena on floor 5 with the Hollow world forced. Walk into the big room to start the fight, beat all three forms and walk out. If it plays well, tell Claude to switch it on for normal runs.

New mods, smallest first

- [x] Shorter PD (trashboxbobylev/shorter-pixel-dungeon). A game mode, Shorter Dungeon (2026-11-15, see PORTING.md).
- [ ] Try the Shorter Dungeon mode. On hero select open Game modes, pick Shorter Pixel Dungeon, and play a few regions. Tell Claude if the levels, shop prices or armor ability charge feel off.
- [x] SPDNet (saqfish/spdnet, 1%). Online multiplayer, port only what works offline. Nothing to port, every addition needs the server (2026-11-15, see PORTING.md).
- [x] Pixel Dungeon Rescue (bcasiello/pixel-dungeon-rescue, 1%). A reskin of Shattered 1.1 for young children. Its two rule changes are game modes, Bashable Bookshelves and Rescue Supplies (2026-11-15, see PORTING.md).
- [ ] Try the Rescue modes. On hero select open Game modes, pick Pixel Dungeon Rescue and switch on Bashable Bookshelves and Rescue Supplies. Tap a bookshelf next to the hero to knock it down. Tell Claude if the extra food and healing feel like too much.
- [x] Shutter PD (trashboxbobylev/shutter-pixel-dungeon, 1%). Advanced rapier, burnt pan, phantastical bow, pickaxe+ and the blocking enchantment. Its rebalance rules and Knightresque hero were left out (2026-11-15, see PORTING.md).
- [ ] Try the Shutter weapons. In the sandbox spawn an advanced rapier, a burnt pan and a phantastical bow and fight a few monsters. Hit four times in a row with the pan to see the damage build up. Tell Claude if any of them feel too strong.
- [x] Hexagonal PD (dimsfromdergachy/hexagonal-pixel-dungeon, 1%). Nothing to port. It only turns the square grid into hexagons, which would mean rewriting every level and every mod, so it was left out (2026-11-15, see PORTING.md).
- [x] Pushpull PD (msler555/pushpull-pixel-dungeon-master, 1%). Batch 1 (its six items) and batch 2 (the Pusher hero class) done 2026-11-15.
- [ ] Play the Pusher. Pick him on the hero select screen, push monsters with the water gun (the first quickslot) into walls, each other and chasms, and try Forge the Abyss once you have his armor. Tell Claude if the gun feels too weak or the abyss creation too strong.
- [ ] Try the Pushpull items. In the sandbox spawn desperate three blades, a ring of refining, a gravitometer, a wand of life and some bloodvenom dartblades. Fight a few monsters with the blades and watch both of you lose health. Tell Claude if the ring feels too strong.
- [x] Thief PD (hoto-mocha/thief-pixel-dungeon, 2%). Its 40 thieves and the Thieves Only game mode, done 2026-11-15 (see PORTING.md).
- [ ] Try Thieves Only. On hero select open Game modes, pick Thief Pixel Dungeon and switch on Thieves Only, then start a run. Every monster should be a thief of some colour. Tell Claude if losing items to them gets too annoying.
- [x] Prismatic PD (l-luna/prismatic-pixel-dungeon, 3%). Batch 1 done 2026-11-15 (wands of sapping and channeling, ring statue). Batch 2 done 2026-11-16, all four puzzle floors with pressure pads, pushable sheep and the resetting and fleecing traps. They turn up on floor 3, 8, 13 or 18, one chance in five each. Left out, the mod's six floor regions and its debug scroll.
- [ ] Play a Prismatic puzzle floor. Start a run and look for a floor with pressure pads and sheep (floors 3, 8, 13 and 18, about one in five each), or open one from the sandbox Floors panel. Push the sheep onto the pads to open the doors. Tell Claude if a puzzle cannot be solved or a sheep will not move.
- [ ] Try the Prismatic wands. In the sandbox spawn a wand of sapping and a wand of channeling. Zap a monster with sapping and watch your health come back with a side effect, then get poisoned or weakened and zap channeling at a monster to pass it on. Tell Claude if sapping heals too much.
- [x] Smashed PD (lukasanda/smashedpixeldungeon, 3%). Done 2026-11-16 as the Smashed Souls game mode, the soul stone, the wallet that outlives a run and the soul shop with its four abilities. Four of its five items were things Shattered itself grew later and were left out (see PORTING.md).
- [ ] Try Smashed Souls. On hero select open Game modes, pick Smashed Pixel Dungeon and switch on Smashed Souls, then open the Soul shop button. Souls drop from about one monster death in a hundred, so the shop is a long game. Tell Claude if that rate is too slow to bother with.
- [x] Flashcard PD (andersenj/flashcard-pixel-dungeon, 4%). Done 2026-11-16 as the Flashcards game mode and the mystical card. Its reworked Tengu and prison boss levels are a later pass (see PORTING.md).
- [ ] Try the Flashcards mode. On hero select open Game modes, switch on Flashcards, then find the mystical card on floor 1 and read it. It asks one of ten questions about the dungeon and a right answer lets you pick a reward. Tell Claude whether the questions are any good, and write him better ones if you like, they live in misc.properties under flashcard.flashdecks.
- [ ] Fellow PD (xuyy21/fantong-pixel-dungeon, 4%). Batch 1 done 2026-11-16, its four monsters
  (armed skeleton, hell chomper, fungal man, treant), its six NPCs (Momiji, Old Doge, Ling, Small
  Leaf, Yanmu, staff), the paw with rings, the dungeon barbecue, the bat corpse, the big eyeball
  and the food that came with them, plus the buffs potion addiction, food empowerment and pursued.
  Batch 2 done 2026-11-16, the cooking chain, the recipe book and folder, six recipe books and six
  dishes (mushroom cookie, honey roast, tempura, mushroom soup, flavoured juice, golden pudding),
  slime jelly and half a honeypot.
  Batch 3 done 2026-11-19, sixteen more foods and books (black pudding, elemental shaved ice,
  scorpio tail and its tempura, roast bat, larva and fried larva, venom gland and antidote candy,
  stargazy pie, crab claw, elemental core).
  Batch 4 done 2026-11-23, the last items (mandrake root, mandrake wine and its book, mandrake
  draught, warlock heart, calabash gourd, ring of skill, food bag, goo stylus, camp cookware, the
  berry cake book) and the drops. Crabs, scorpios, spinners, elementals, swarms, warlocks and
  mandrakes now drop their parts, and shops sell cookware and the mod's recipe books.
  Batch 5 done 2026-11-23, the Chief and the Magician subclasses, their talents, the start kit
  and the Crazy Plants game mode. The mod is finished.
- [ ] UNIST PD (mango-tree/unist-pixel-dungeon, 5%)
- [x] Moonshine PD (juh9870/moonshine, 5%). Done 2026-11-16. Seven guns with bullets and attachments, three effect wands with their gases, the cast net, balls of steel and throwing club. Its test hero, its test level and its aiming rewrite were left out (see PORTING.md).
- [ ] Decide whether Moonshine's guns should drop in normal runs. The mod never put them in a loot table, it only handed them to a test hero, so right now they are in the journal catalog and the sandbox only. Try a gun from the sandbox item list first (take a bullet stack too, and a barrel and a lock), then tell Claude which tiers they should drop at, or that they should stay sandbox only.
- [x] Lustrous PD (zrp200/lustrous-pixel-dungeon, 5%). Items done 2026-11-16. Two weapon curses
  (chaotic and necromantic), the glyph of holy providence, the curse of volatility, the cord, the
  obsidian knife and the teleportation bomb. The mod adds no monsters of its own, only base classes
  under Shattered's, so nothing went in the bestiary. Its six trap levels and its four reworked
  heroes are still to do (see PORTING.md).
- [ ] Try the Lustrous curses. In the sandbox take a weapon, curse it until you get chaotic or
  necromantic, and hit things with it. Chaotic should do something different on every hit and
  necromantic should leave a wraith behind. Tell Claude if chaotic ever locks the game up.
- [ ] Hollow Dungeon (quasistellar/hollowdungeon, 5%). Monsters done 2026-11-16, thirteen of them including the False Knight and his maggots. Its three worlds came in 2026-11-19 and spawn its Aspids, Vengeflies and Husks on floors 2 and 3. Geo and Cornifer's map came in 2026-11-23, and the False Knight arena the same day.
- [ ] Spawn the Hollow Dungeon monsters from the sandbox list (Aspid, Vengefly, Wandering Husk, Shade, and the False Knight, who fights in three phases) and tell Claude how they feel. They drop the mod's Geo on every kill. The Aspid, Vengefly and Husk now also spawn on Hollow world floors.
- [ ] Play a Hollow world floor and try Geo. Kill Husks and Vengeflies for Geo, pick up the Geo piles, find Cornifer by the stairs on a Forgotten Crossroads floor, buy his map for 100 Geo and check the layout shows. Sell leftover Geo to a shopkeeper for gold.
- [ ] DaiDuo Dungeon (badcw/DaiduoDungeon, 5%). Not on the list's code column, found by search.
- [x] Added PD (addedpd-dev/added-pixel-dungeon, 6%). Done 2026-11-16 as the DM-301 hero, his mechanical body and his two ways. Its Cleric, Warden and Cleric talents were things Shattered itself grew later, so they were left out (see PORTING.md).
- [ ] Play the DM-301 on screen. Pick him on hero select, check the mechanical body grows with his level, punch things bare handed, then take the Tracer way and use the teleport engine. Tell Claude what feels wrong.
- [ ] Relic PD (0puny0/relicpixeldungeon, 8%)
- [ ] Teller's PD (1015561267/pixel_dungeon_of_teller, 9%)
- [ ] Pixel Dungeon Souls (smujb/pixel-dungeon-souls, 11%)
- [ ] Star PD (invinciblestars/star-pixel-dungeon, 11%)
- [x] Greedy PD (borgfield/greedy-pixel-dungeon, 19%). Finished 2026-11-19, the whole mod. See the Greedy lines above.
- [ ] Custom PD 2 (gmax1010gh-create/custompixeldungeon2, 26%)
- [ ] Legendary PD (AND-12/legendary-pixel-dungeon-Official-, 36%). Found by search, check it is the same mod first.
- [ ] Tomorrows RogueNights (patriot-ball/ark_pd, 37%)

Bigger mods planned on 2026-11-13, smallest first (sizes measured the old way)

- [ ] Girls Frontline PD (key `girlsfrontline`, 11%). Older version of Reborn. Do it after Reborn and port only what Reborn lacks.
- [ ] Fushigi no PD (key `fushigi`, 13%). Prison and Caves midboss floors, surface level, dragons.
- [ ] Radish PD (key `radish`, 16%). New monsters and a spell queue.
- [ ] Gensokyo PD (key `gensokyo`, 18%). Touhou bosses and NPCs.
- [ ] ARranged PD (key `arranged`, 19%). Mostly in Re-ARranged already, check for leftovers.
- [ ] Cursed PD, the newer one (key `cursednew`, 20%). Elements, chaos wands, new levels.
- [ ] Infinite PD (key `infinite`, 20%). Experienced continued, battle pass, Black Mimic floor.
- [ ] Girls Frontline PD Reborn (key `gfreborn`, 24%). Dolls as heroes, new bosses and levels.
- [ ] Darkest PD (key `darkest`, 31%). Sanity style system, new artifacts and NPCs. Part Kotlin.
- [ ] Extended Experienced PD (key `extendedexp`, 33%). Black Mimic floor, item shops, custom weapons, much of it is Experienced.
- [ ] Overgrown PD (key `overgrown`, 48%). Plant monsters and items, overworld, Ravine of Time. A few pieces already came in through Magic Ling.
- [ ] Touhou PD Reloaded (key `touhou`, 50%). Touhou heroes and bosses, spell cards, card shops.
- [ ] Warped PD (key `warped`, 193%). Town and overworld, weather and seasons, temperature, growing plants, skill trees, guns. Online co-op left out.

No license on GitHub. Onyx said on 2026-11-15 to include them if the queue goes ahead, last in line

- [ ] Harder Sprouted PD (smujb/harder-sprouted-pd, 40%)
- [ ] Jojo's Bizarre Dungeon (pjs9322/jojo_pixdun_easy, 5%)

Cannot be ported. Source deleted from GitHub (Sprouted PD, Rivals PD, the older Touhou PD, Carbonized PD) or never published (Loot Dungeon Shattered, Plugin, Origins, Statistics, Frog, Raid, Embers, Whisky, Final, both Yoruitaru Touhou mods).

- [x] Port Greedy PD (key `greedy`, 43 monsters, 55 items, 1 hero, 6 levels). Batched. Finished 2026-11-19.
  - [x] Batch 1, the first 15 monsters (2026-11-16). 18 roster entries, see PORTING.md. GooHard and the mod's Boss base are skipped.
  - [x] Batch 2, the sewer and prison monsters (2026-11-17). 12 roster entries, see PORTING.md.
  - [x] Batch 3, the hall monsters and the mimic pieces (2026-11-18). 5 roster entries, 2 items, see PORTING.md. EnemyTome and MimicDocs are skipped.
  - [x] Add greedy to `scripts/mod-spawns.py` once its monsters are all in (2026-11-18)
  - [x] Batch 4, its potions and other items (2026-11-18). 17 items, see PORTING.md. TestChest and ShivaBangle are skipped.
  - [x] Batch 5, the Shiva bangle and multi wielding (2026-11-19). Not a hero, see PORTING.md. Three extra weapon hands, the bangle that opens them and its berserker stance
  - [x] Batch 6, its six hard boss arenas in `custom/ch/boss` (hard Goo, hard Tengu, hard DM-300, hard DK, the new DK, the awakened Yog and its fists), about 10,300 lines, done over six batches of their own and finished 2026-11-19. They are picked one at a time in the Game modes window, see `GreedyHardBosses`
- [ ] Try the Shiva bangle. In the sandbox item list give yourself a shiva bangle and wear it, then OUTFIT it and put a weapon in each of the three new hands. Attack something and watch every weapon swing. Try BERSERK with your hands empty, and press it again when it has charge. Tell Claude whether four weapons at once is too strong

## Port the five famous mods (asked 2026-11-23)

Each one gets two parts. The original goes in the Play an original mod list, and its new content is ported so it mixes with every other mod. Sources are cloned in ~/mod-sources (sprouted, remixed, yapd, skillful, watabou).

- [x] Original Pixel Dungeon, Yet Another PD, Skillful PD and Remixed Dungeon added to the Play an original mod list (2026-11-23)
- [ ] Sprouted PD in the Play an original mod list. It only exists for Android, and compiling it on the desktop engine Original PD uses gave 586 errors, so it needs an engine port

- [ ] Original Pixel Dungeon (watabou)
- [ ] Sprouted PD
- [ ] Yet Another PD
- [ ] Skillful PD
- [ ] Remixed Dungeon
