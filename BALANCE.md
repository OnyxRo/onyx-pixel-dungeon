# Balance notes

**Nothing in this file is to be changed in the game until Onyx says so.** These are findings only. Do not weaken, strengthen or move any monster or world listed here unless Onyx asks for that specific change.

Checked 2026-11-01 from 100 seeded runs. The pages are `build/balance-floors-1-5.html`, `-6-10`, `-11-15`, `-16-20` and `-21-26`, rebuilt with `python -I scripts/balance-pages.py` after `BalanceReport` and `FightReport` (see the `port-mod` skill and PORTING.md).

## How monsters are judged

Shattered is the baseline. A smooth curve runs through the average fight hit of Shattered's regular monsters on each floor. It is about 2.5 at floor 1, 4 at floor 5, 7 at floor 10, 13 at floor 15, 23 at floor 20 and 45 at floor 26. Each monster's "Times Shattered" is its average fight hit divided by that curve on the floors it spawns, weighted by how often it is there.

Shattered's own regulars land between 0.47 and 1.53 times. A monster is marked too strong at 1.91 times or more and too weak at 0.37 times or less, a quarter past the furthest Shattered monster. Shattered's own monsters, mimics and statues included, are the baseline and never marked.

Fight hits are measured in the game's own turns, so zaps, gas, poison, burning and summons count. The test hero is the usual level for the floor, has no armor, is healed every turn and never fights back.

## Too strong

| Floors | Monster | Mod | Times Shattered | How often |
| --- | --- | --- | --- | --- |
| 1 to 5 | Gnoll Thief | Deep | 3.6 | about 6 per 100 floors |
| 1 to 5 | Gnoll Knight | Deep | 3.5 | about 5 per 100 floors |
| 1 to 5 | Gnoll Marksman | Deep | 2.9 | about 5 per 100 floors |
| 6 to 10 | Black Ghost | Magic Ling | 2.4 | very rare |
| 6 to 10 | animated statue | Dragonic | 2.2 | rare, only attacks if disturbed |
| 6 to 10 | siphon drone | Pixel Spacebase | 2.0 | very rare |
| 6 to 10 | burglar | Matt Edition | 2.0 | about 4 per 100 floors |
| 11 to 15 | brown wolf | Unleashed | 3.3 | Frozen Caves world |
| 11 to 15 | gray wolf | Unleashed | 3.2 | Frozen Caves world |
| 11 to 15 | Ballista | Reforged | 2.6 | Kobold Caves world |
| 11 to 15 | Ice climber | SPS | 2.3 | about 13 per 100 floors |
| 11 to 15 | ice golem | Matt Edition | 2.2 | Snowfield world |

Floors 16 to 26 have none. Deep's gnolls on floors 2 and 3 are the most likely sudden early death. The caves list is all frozen or kobold world monsters, which their mods made for later, harder stages.

Not marked but worth knowing. Matt's Snowfield puts Shattered's frost elemental on floor 13, where it hits about twice the caves curve. It is not marked because the monster is Shattered's own.

## Too weak

- Wind spirit (Community), every section, weaker the deeper it goes (0.18 times in the halls).
- Replicator swarm and xenomorph (Pixel Spacebase), caves and city.
- Tribe gnoll (Summoning, 0.13) and Demon shooter (SPS, 0.21), halls.
- Flying cat (Deep), floor 6, hits for 1.
- Rare ones. Ground spore (Abyssalnite), Pure Crystal Element and Red Ghost (Magic Ling), Lucifer (SPS), unholy priest (Reforged), free bee (Tower).

## Could not be measured

The test cannot measure these, so their damage is unknown, not safe. Piranhas need water and the test floor has none. Capybaras only fight back once below half health and the test never hits them (2 to 4 a hit, 12 health with 3 to 8 armor). Prison guards pull rather than hit. Necromancers attack through skeletons they summon.

## Items

Nothing out of line in any section. The biggest weapons (a greataxe at 63, a war scythe at 80 in the halls) are rare upgraded finds, about once in 100 to 500 floors.

## Options to bring up when Onyx asks

- Too strong. Move the frozen worlds (Frozen Caves, Snowfield, SPS's snowy caves) to floors 16 to 20, and Deep's gnolls to floors 4 and 5, or cut their damage by about half.
- Too weak. Raise their damage two to three times.
- Test improvements. Give the hero armor for the floor and have him fight back, so monsters that react to being hurt are measured.

## Damage overview, 2026-11-23

`build/damage-overview.html` compares 100 seeded runs of the game against the same seeds as plain Shattered, monsters and traps both. Nothing here is changed until Onyx says so.

- Caves floors have 10 monsters each against Shattered's 7.3. Damage per turn from them stays about the same because many are weak.
- Traps per floor are higher from the Prison down (9.4 against 7.1 in the Prison, 13.6 against 8.0 in the Caves). The City figure (28.8 against 9.7) comes almost all from Prismatic's floor 18 puzzle, about 580 fleecing traps on one floor.
- Demon spawners are missing from the Halls. Shattered has about 67 per 100 Halls floors, the game has close to none, since shuffled Halls floors are built in mod worlds.
- Prison summoning traps show up twice as often as in Shattered, chilling traps nearly three times.
- Reforged's pressure plate and corrosive vent have no name text (shows as NO TEXT FOUND).
- The same too strong monsters as before (Deep's gnolls on floors 1 to 5, Unleashed wolves, SPS's Caves and City monsters, Reforged's Ballista), plus Powered's jellyfish, Unleashed's Assassin ninja and SPS's Troll Warrior in the Prison, and SPS's Dwarf Musketeer and Dragon rider and Unleashed's Scavenger in the City.
- Too weak, Community's wind spirit on every stage, Matt's elder gnoll in the Caves, Devoted's abyss vessel in the Halls.

## Monster master list, 2026-11-23

`build/monster-list.html`, rebuilt with `python -I scripts/monster-list.py` after `GameFightReport`. Every monster was fought on the very floor it spawned on, the hero beside it and swinging first, then from 4 steps if it never hurt him (3,746 fights over 100 seeds). Nothing here is changed until Onyx says so.

### Too strong, by mod

| Mod | Too strong | Strong |
| --- | --- | --- |
| SPS | Troll Warrior (floor 8, 4.1 times), sand mob, Dragon rider, gnoll shaman, timekeeper, Ice climber | 8 more |
| Unleashed | two brown wolf kinds (floors 11 to 12, 3.3 times), Assassin ninja (floor 8), Scavenger (floors 17 to 18) | clay golem |
| Deep | Gnoll Thief, Gnoll Knight, Gnoll Marksman (floors 2 to 3, 3.1 to 3.7 times) | none |
| Matt Edition | ice golem (floors 12 to 13) | burglar, ice snake |
| Reforged | Ballista (floors 12 to 13) | none |
| Powered | jellyfish (floors 4 to 24, 3.5 times) | none |

SPS is the mod with the most problem monsters, 6 too strong and 8 strong.

### Takeaways

1. Powered's jellyfish is the most dangerous monster in the game. It is the only one that killed a full health hero in one turn (11 times), its biggest hit is 111 and it averages about 50, from floor 4 to floor 24. Its damage does not seem to scale down on early floors. First to fix.
2. Early Caves (floors 11 to 13) holds 8 of the 16 too strong monsters, four from SPS plus Unleashed's wolves, Matt's ice golem and Reforged's Ballista. Most come from a later stage of their own mod (Unleashed's wolves are from its floors 25 to 29), so the world matches the stage but the monsters do not.
3. Deep's gnolls on floors 2 and 3 hurt the most for the hero's health. They hit 3.4 to 3.7 times as hard as Shattered's sewer monsters, their biggest hits (15 to 17) are over half a starting hero's health, and each turns up on about 10 floors in 100.
4. SPS's Troll Warrior on floor 8 is the worst for its stage at 4.1 times normal. Rare (3 in 100 floors) but an early Prison spike.
5. Overall difficulty is not the problem, spikes are. Damage per floor in every stage stays close to plain Shattered because these monsters are rare, but meeting one is a sharp jump.

Fix options are to scale their damage to the floor, move them deeper, or drop them from early floors. Suggested order, the jellyfish, then Deep's gnolls.

### Monsters that never hurt the hero

Most of the 28 are shopkeepers, quest characters and sheep. These five are fighting monsters and look wrong: Hollow Dungeon's vengefly and wandering husk, Matt's elder gnoll, the Gold Collector and Summoning's Slime. On the task list.

## Items, 2026-11-23

`scripts/test/ItemReport.java` reads every catalog item at +0 (1,786 made, 150 could not be made headless) and `python -I scripts/item-report.py` compares weapons, thrown weapons, armor and wands with Shattered's own of the same tier, and prices with Shattered's items of the same kind. Each item was also checked for how a player gets it (found on floors in the 100 seeded runs, or handed out by a recipe, monster, quest, shop or starting kit). 487 ported items are sandbox only and never reach a normal run. Nothing here is changed until Onyx says so.

### Too good, and reachable in a normal run

- Zhouyi (Xun's PD, tier 3 book). Hits 4 to 38 against a sword's 3 to 20, about 1.8 times a sword. Every hit on a normal monster has up to a 40% chance to swap health percentages with it, so a nearly dead hero hitting a full health monster goes to full and the monster to nearly dead. About 1 in 200 floors. The worst item found.
- Wand of plasma (Torment PD). 4 to 16 at +0 and 7 to 43 at +3, about 1.7 times a wand of lightning, and as a Mage's staff it can kill outright (the Grim proc) and chain explosions. It does hurt the user a little each zap. About 1 in 75 floors.
- Kpinga (Chancel PD, tier 5 thrown). 10 to 35 with double accuracy, comes 3 at a time. About 1.5 to 2 times Shattered's tier 5 thrown weapons.
- Short Katana (Re-ARranged, tier 2). 1 to 20, about 1.5 times a quarterstaff. Its minimum is always 1, so it is swingy more than broken.

### Not worth it

- Elixir of crash course (Xun's PD recipe). Costs a potion of strength, a goo blob, 10 energy, 80% of a level of experience and 80 turns of weakness, and gives +5 max health. Drinking the strength potion is better.
- The bows and crossbows from Torment PD hit 0.15 to 0.4 times a melee weapon of their tier, by design, their arrows do the work.
- Bible, Kitchen Knife and tendon hook sickle hit 0.4 to 0.5 times their tier but each has a trade (healing, reach that grows with strength).

### Wild but sandbox only

The Mega Strength Potion (+10 strength, Cursed PD), the potion of infinite manpower (+7 strength, Deranged PD, needs a Kromer coin that nothing in a normal run hands out), the rice dumpling bottle (+1 strength every time it is eaten, no cap), the thief's stabber (+90 upgrades on a weapon), The Debugger, Outer God Flute, greatsword of the New Era, starlight smasher and other test items. They cannot be found in a normal run, so they only matter if one is ever added to a loot table, shop or recipe.

The Strawberry Cream Cake's strength (+1 on a 9% roll, two at most) and the potion of might (+1 strength and +5 health, like Shattered's own elixir of might) are in line.

## Traps, 2026-11-23

From the same 100 seeded runs (`build/balance-all.tsv` against `build/balance-shpd.tsv`), each trap set off under the hero in the fight test. Nothing here is changed until Onyx says so.

| Stage | Traps per floor | Plain Shattered | Damage per floor if all go off | Plain Shattered |
| --- | --- | --- | --- | --- |
| Sewers | 6.7 | 6.1 | 72 | 66 |
| Prison | 9.4 | 7.1 | 203 | 157 |
| Caves | 13.6 | 8.0 | 244 | 260 |
| City | 28.8 | 9.7 | 524 | 451 |
| Halls | 9.6 | 8.8 | 564 | 507 |

- No ported trap hits harder than Shattered's strongest trap of its stage. The venom gas trap in the Halls (about 102 a trigger) is the strongest mod trap, under Shattered's 193.
- The high counts come from a few worlds. Prismatic's puzzle floors (about 580 fleecing traps on a City floor, 160 on a Caves floor) make the City and Caves numbers. Fleecing traps do no damage.
- Hollow's Forgotten Crossroads puts about 22 summoning traps on each floor 2 or 3 it builds.
- Tower's Oozy Sewers puts about 24 burning traps on each floor 2 or 3. Burning traps are not on Shattered's sewer list, which breaks the rule that ported worlds use their floor's usual traps.
- Devoted's Coldhouse boss arena on floor 10 has about 56 traps (32 chilling, 14 summoning, 10 geyser). It is most of why Prison summoning, chilling and geyser traps look two to three times as common as in Shattered.
- Gripping traps in the Sewers and disintegration traps in the Caves are half as common as in Shattered.
- More traps are in plain sight than in Shattered (16 to 45% hidden against about 48%), so the extra traps are easier to avoid.
- Reforged's pressure plate trap and corrosive vent still show "NO TEXT FOUND" as their name.

## What else to watch, 2026-11-23

1. Healing potions. A run finds about 10.4 on its floors against Shattered's 15.4, a third fewer, while strength potions (9.6 against 9.9) and upgrade scrolls (14.4 against 14.9) match. Mod items take a share of the potion pool. Together with the damage spikes this is the biggest survival worry.
2. Demon spawners are missing from the Halls (see the damage overview above).
3. Gold piles are about a quarter more common (69 a run against 55), so shops are easier.
4. Not measured yet. Mod boss fights (only the bosses standing on a built floor were fought), monster summons and boss helpers, monsters that arrive over time, world hazards and level feelings, hero classes and talents, enchantments, glyphs and curses, game modes and challenges, ring, artifact and scroll effects, and the 150 items that could not be built headless.
5. Five fighting monsters never hurt the hero (vengefly, wandering husk, elder gnoll, Gold Collector, Summoning's Slime).

## Rings, artifacts and scrolls, 2026-11-23

67 ported rings, artifacts and scrolls can be reached in a normal run (found on floors, or handed out by a quest, monster, shop, recipe or starting kit). They were judged from their descriptions and their code, since they have no damage number. Nothing here is changed until Onyx says so.

- Scroll of magic upgrade (Matt Edition) is the big one. Two drop in every set of 5 floors on top of the usual upgrade scrolls, about 10 a run (37 per 100 floors). On a wand it is a full normal upgrade, so wands get about 10 extra levels a run and the Mage is much stronger than in Shattered. On armor it raises a separate magic defense level.
- Ring of time traveler (Ringed PD) makes every action faster but weakens when you deal damage. Ring of discount pays out cashback and wears down. Ring of take out hands out free meals. All have a drawback that keeps them in line.
- Wedding ring (about 4 per 100 floors, on one set floor) heals hurt allies now and then. Mild.
- Scrolls of decay, trauma and attunement turn up 6 to 9 times per 100 floors, at Shattered scroll prices. In line.
- Exotic scrolls from other mods (polymorph, midas, damnation, petrification) do about what Shattered's own exotic scrolls do.
- Items with no description, Spectronomicon (Expanded, about 1 per 100 floors).

## Boss fights, 2026-11-23

Every boss floor the game has was built, 65 floors (Shattered's five plus every version each mod gives), 6 seeds each. The hero walked into the arena so the boss woke up, every other monster was taken off, then he stood beside the boss, hit it once and let the game play 30 turns. Helpers, summons and later phases are not in these numbers (that is the next check). The yardstick on each floor is Shattered's own boss there. Floor 20 and 25 Shattered bosses fight through helpers, so floor 20 uses the old King of Dwarves Shattered had before 0.8 (17.2 a turn, ported in Combusted) and floor 25 that times 1.3. Made by `scripts/test/BossFightReport.java` and `scripts/boss-report.py`, numbers in `build/boss-report.md`.

Only Devoted's and Reforged's boss floors appear in normal runs. Every other mod boss is in the boss crawl and the sandbox only.

### Bosses in normal runs

| Floor | Boss | Mod | Damage per turn | Times Shattered's boss | Biggest hit | Health |
|---|---|---|---|---|---|---|
| 5 | Goo | Shattered | 3.0 | 1.0 | 21 | 100 |
| 5 | Rat Usurper | Reforged | 6.8 | 2.2 | 10 | 80 |
| 5 | Gnoll Emperor | Devoted | 4.1 | 1.3 | 17 | 90 |
| 5 | Green goo (1 in 4 Goo rooms) | mod hook | 1.8 | 0.6 | 9 | 130 |
| 10 | Tengu | Shattered | 6.4 | 1.0 | 12 | 200 |
| 10 | Rat Beast | Devoted | 4.8 | 0.8 | 10 | 200 |
| 15 | DM-300 | Shattered | 12.5 | 1.0 | 25 | 300 |
| 15 | Furnace golem | Devoted | 11.4 | 0.9 | 58 | 300 |
| 20 | Thymor | Devoted | 6.0 | 0.3 | 20 | 600 |
| 25 | Vel-Taleth | Devoted | 1.5 | 0.1 | 6 | 2000 |

### Boss crawl and sandbox only, the far outliers

| Floor | Boss | Mod | Damage per turn | Times Shattered's boss | Biggest hit | Health |
|---|---|---|---|---|---|---|
| 5 | Elder Shroom | Deep | 11.5 | 3.8 | 15 | 100 |
| 5 | Fruit of Cleves | Magicling | 9.6 | 3.2 | 13 | 150 |
| 5 | Crab King | Magicling | 7.5 | 2.5 | 15 | 100 |
| 10 | Oz Full | Magicling | 17.5 | 2.7 | 23 | 320 |
| 10 | Prison warden | SPS | 14.4 | 2.3 | 20 | 800 |
| 15 | Roger | Magicling | 48.5 | 3.9 | 58 | 400 |
| 15 | ONM-8620 | Abyssalnite | 30.0 | 2.4 | 50 | 450 |
| 15 | DM-300 | Cursed | 29.9 | 2.4 | 39 | 800 |
| 20 | Dwarf General | Magicling | 55.2 | 3.2 | 56 | 800 |
| 20 | Elder avatar | SPS | 37.5 | 2.2 | 105 | 600 |
| 20 | King of Dwarves | Cursed | 30.8 | 1.8 | 79 | 800 |

### Findings

1. Reforged's Rat Usurper is the only normal run boss well above Shattered, 2.2 times Goo's damage a turn with less health. A quick fight but a hard one for floor 5.
2. Devoted's later bosses hit much softer than Shattered's. Thymor deals a third of the old King's damage and Vel-Taleth almost nothing by itself, with 2000 health. Their danger is in helpers and phases, so the next check decides whether they are too easy or just slow.
3. Devoted's Furnace golem matches DM-300 a turn but its biggest hit is 58, more than twice DM-300's. One unlucky turn on floor 15 can take most of the hero's health.
4. Magicling has the worst boss crawl spikes. Roger on floor 15 (3.9 times, hits up to 58) and the Dwarf General on floor 20 (3.2 times) are the hardest bosses in the game. Deep's Elder Shroom is 3.8 times Goo on floor 5.
5. Cursed's bosses are meant to be harder and are, about 2 times with 2 to 3 times the health. That is the point of the mod.
6. Not measured. The Tengu versions from Combusted, Cursed and Abyssalnite (walking the arena leaves Tengu where the hero cannot reach him), Cthulhu, Yog-Zot, DM-720, Code.E and the Dwarf Kings that only summon. Pylons and pillars never attack, as expected.

Nothing here is changed until Onyx says so.

## Still to check

Kept up to date after every balance step.

1. Monster summons and boss helpers (also decides whether Devoted's Thymor and Vel-Taleth are too easy).
2. Monsters that arrive over time.
3. World hazards and level feelings.
4. Hero classes and talents.
5. Enchantments, glyphs and curses.
6. Game modes and challenges.
7. The 150 items that could not be built headless.
8. The boss fights the test could not measure (three Tengu versions, Cthulhu, Yog-Zot, DM-720, Code.E).
