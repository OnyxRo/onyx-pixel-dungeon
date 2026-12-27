# Balance notes

**Nothing in this file is to be changed in the game until Onyx says so.** These are findings only. Do not weaken, strengthen or move any monster or world listed here unless Onyx asks for that specific change. On 2026-12-21 Onyx approved the damage numbers of the too strong and too weak monsters below, with every world and monster kept where it spawns, and later that day fixing the boss and hero skill findings. See "Balance changes, 2026-12-21".

Checked 2026-11-01 from 100 seeded runs. The pages are `build/balance-floors-1-5.html`, `-6-10`, `-11-15`, `-16-20` and `-21-26`, rebuilt with `python -I scripts/balance-pages.py` after `BalanceReport` and `FightReport` (see the `port-mod` skill and PORTING.md).

## Balance changes, 2026-12-21

Onyx approved tuning numbers instead of moving worlds or monsters. Each monster's hit was set so its Times Shattered lands near 1.5 (too strong) or 0.6 (too weak). Shattered's own monsters were not touched. Matt's elder gnoll was left alone, it is harmless by design. Measured with `FightReport` (6 fights of 50 turns on every floor the monster spawns on in the 100 seed `balance-all.tsv`, Black Ghost, Pure Crystal Element and the siphon drone on the floors their tables give). Before is the same run on the old code. Times Shattered is the average hit, so accuracy and attack speed were left as they were.

| Mod | Monster | Floors | Before | After | Change |
| --- | --- | --- | --- | --- | --- |
| Deep | Gnoll Thief | 1 to 5 | 3.46 | 1.60 | damage 4 to 18 now 2 to 8 |
| Deep | Gnoll Knight | 1 to 5 | 3.34 | 1.57 | 4 to 17 now 2 to 8 |
| Deep | Gnoll Marksman | 1 to 5 | 2.96 | 1.50 | 3 to 15 now 2 to 7 |
| Magic Ling | Black Ghost | 6 and 9 | 1.98 | 1.45 | 10 to 12 now 7 to 9 |
| Dragonic | animated statue | 7 and 8 (21 to 24 unchanged) | 2.12 | 1.46 | hits shrink on floors below 15 |
| Pixel Spacebase | siphon drone | 8 and 9 | 1.88 | 1.46 | hits shrink on floors below 11 |
| Matt Edition | burglar | 6 and 8 | 1.93 | 1.55 | 6 to 14 now 5 to 11 |
| Matt Edition | ice golem | 12 and 13 | 2.28 | 1.43 | 8 to 36 now 5 to 24 |
| Unleashed | brown wolf | 11 and 12 | 3.21 | 1.51 | 20 to 35 now 9 to 17 |
| Unleashed | gray wolf | 11 and 12 | 3.17 | 1.50 | 20 to 35 now 9 to 17 |
| SPS | Assassin ninja | 8 | 2.95 | 1.47 | 10 to 23 now 5 to 12 |
| SPS | Scavenger | 17 and 18 | 2.36 | 1.49 | less and slower growth with depth |
| Reforged | Ballista | 12 and 13 | 2.57 | 1.50 | 20 to 30 now 12 to 17 |
| SPS | Ice climber | 12 and 13 | 2.22 | 1.54 | 15 to 20 plus depth now 9 to 11 plus depth |
| SPS | Troll Warrior | 8 | 3.85 | 1.54 | 15 to 30 now 6 to 12 |
| SPS | Dwarf Musketeer | 17 and 18 | 3.04 | 1.37 | 35 to 60 plus depth now 14 to 30 plus depth |
| SPS | Dragon rider | 18 | 2.49 | 1.49 | 40 to 50 now 24 to 30 |
| SPS | sand mob | 12 and 13 | 2.85 | 1.49 | 17 to 25 plus depth now 7 to 15 plus half depth |
| SPS | gnoll shaman | 12 and 13 | 2.56 | 1.62 | melee and lightning both smaller |
| SPS | timekeeper | 13 | 2.43 | 1.44 | 14 to 20 plus depth now 8 to 15 plus half depth |
| Powered | jellyfish | 4 to 24 | 3.61 | 1.59 | half Shattered's piranha hit up to floor 15, growing to about 0.9 in the Halls |
| Community | wind spirit | 2 to 24 | 0.26 | 0.59 | grows with depth (Mob.curveDamage), 0.5 to 0.7 on every floor |
| Pixel Spacebase | replicator swarm | 7 to 17 | 0.29 | 0.60 | grows with depth |
| Pixel Spacebase | xenomorph | 2 to 8 | 0.68 | 0.62 | grows with depth, was 0.41 by floor 8 |
| Tower | free bee | 2 to 22 | 0.48 | 0.59 | grows with depth, was 0.31 in the Halls |
| Magic Ling | Red Ghost | 12 and 18 | 0.34 | 0.61 | grows with depth, and its hit now uses its damage roll |
| Summoning | tribe gnoll | 21 to 24 | 0.13 | 0.63 | 2 to 6 now 9 to 28 |
| Deep | flying cat | 6 | 0.22 | 0.65 | 2 to 3 now 2 to 4, its zap did 1 and now rolls the same |
| Magic Ling | Pure Crystal Element | 3 and 4 | 0.29 | 0.56 | had no damage roll (always 1), now 1 to 3 |
| Reforged | unholy priest | 11 | 0.32 | 0.70 | 1 to 4 now 2 to 8, bolt too |
| Devoted | abyss vessel | 22 to 24 | 0.38 | 0.61 | 10 to 15 now 16 to 24 |
| SPS | Demon shooter | 23 and 24 | 0.21 | 0.28 | 5 to 10 now 14 to 29, see below |

Not changed, and why.

- Lucifer (SPS, 0.29 per hit). It attacks from 3 steps with armor break and fire, so its hits are many small burns. Its damage per turn is already 0.97 times Shattered's, raising each hit would make it strong.
- Ground spore (Abyssalnite, 0.34). It does no hitting, it fills the room with toxic and confusion gas, and toxic gas damage is Shattered's own (1 plus a fifth of the depth a turn), so the per hit number cannot move without changing the gas.
- Demon shooter only reached 0.28. Its corrupt gas ticks count as many small hits and pull the average down. Its damage per turn went from 0.55 to 0.7 times Shattered's, raising it further would overshoot per turn.
- Dragonic's animated statue in the Halls (1.0 to 1.25) and Matt's elder gnoll were already in range.

`Mob.curveDamage(times)` is the new helper for monsters that spawn across many stages. It rolls about `times` Shattered's usual hit for the current floor (2.3 times 1.12 to the power of the depth), so the share stays the same on every floor.

### Demon spawners and traps

Measured with `BalanceReport` on 100 seeds against plain Shattered on the same seeds (`balance-shpd.tsv`), before and after.

- Demon spawners. Shattered adds its spawner room in `HallsLevel.initRooms`, and since shuffled Halls floors (21 to 24) are always built in other worlds, the game had none. `RegularLevel.initRooms` now adds a `DemonSpawnerRoom` on floors 21 to 24 in any world other than Shattered's Halls, in branch 0 and only while the mods are unlocked. Summoning's Abyss is left out, it already has its abyssal spawner room. Before 0 demon spawners per 100 Halls floors, after 94, plus 6 abyssal spawners on Abyss floors, so one spawner on every floor (Shattered 100 on floors 21 to 24, the 67 in the overview counts floors 25 and 26 too). The worlds and every other floor of a seed stay the same, only the layout of floors 21 to 24 changes.
- Traps were not changed. Every extra trap comes from something built that way on purpose.

| Stage | Traps per floor, game | Plain Shattered | What makes the difference |
| --- | --- | --- | --- |
| Prison | 9.4 | 7.1 | Devoted's Coldhouse boss arena on floor 10 (about 56 traps, inactive until the boss fight, 1.0 a Prison floor) and Reforged's trial rooms (a summoning trial holds about 48 summoning traps, about 0.65 a Prison floor). Without those two, 7.7 |
| Caves | 13.6 | 8.0 | Prismatic's floor 13 puzzle (CavesPuzzle, about 160 fleecing traps). Without fleecing traps, 7.6 |
| City | 28.8 | 9.7 | Prismatic's floor 18 puzzle (CityPuzzle, about 580 fleecing traps). Without fleecing traps, 10.2 |

- Prison summoning traps are 149 per 100 floors against 74, chilling 94 against 34. The Coldhouse arena gives 290 of the 470 chilling traps and 127 summoning, the summoning trial room most of the rest. Without the arena and the trial rooms, summoning is 66 per 100 floors (Shattered 73) and chilling 36 (Shattered 35).
- If Onyx wants the numbers lower anyway, the options are fewer traps in the Coldhouse arena (`ColdhouseBossLevel`, a boss mechanic) or a smaller summoning trial (`SummoningModifierUnlockRoom`). Prismatic's puzzles stay as they are.

### Bosses and hero skills

Onyx approved fixing the boss and hero skill findings below ("fix balancing and do everything"). Each was measured before and after with the check that found it. The scripts are the same ones named in the later sections.

Boss fights (`AgentCWholeFight` with `-Dboss.focus=true`, `AgentCBossFight` for Code.E alone). Over 16 seeds Shattered's Tengu costs 92 to 198 in a whole fight (146 on average) and 7.2 a turn in his second half.

| Boss | Before | After | Change |
| --- | --- | --- | --- |
| New Tengu (Abyssalnite), hearts laid 20 turns into his arena | whole fight 215 to 405 (2.3 times Shattered's) | 106 to 176, 142 on average (1.0) | The arena spawns at most 4 monsters in all and 3 at once, it used to spawn one every three steps up to 16 (`NewPrisonBossLevel.occupyCell`) |
| New Tengu, hearts laid after 40 turns | 337 to 611 (3.6) | 155 to 240, 209 on average (1.45) | same |
| New Tengu, hearts never laid | 14 to 21 a turn for 290 turns | about 2.5 a turn | same |
| Old Tengu (Abyssalnite), second half | 2.7 to 2.9 a turn (0.35 to 0.4) | 5.6 (0.77) | Each throw paid its time twice, so he threw every other turn. Now once, and in his arena he throws in 0.7 of a turn (`OldTengu.attackDelay`) |
| Old Tengu (Combusted), second half | 2.9 (0.4) | 6.2 (0.85) | same class |
| Cursed Tengu, second half | 2.75 (0.35) | 6.0 (0.83) | Same double time fix, arena throws in 0.6 of a turn. Whole fight 136 on average against Shattered's 146 |
| Code.E alone, a turn | 3.3 to 3.9 (0.4 to 0.45 of Yog-Dzewa) | 6.8 against Yog-Dzewa's 8.5 over 48 seeds (0.8) | His melee range was written backwards (25, 5), so it rolled 6 to 25, now 20 to 40. His bolt now deals 20 to 35 on top of its cursed wand effect, he zaps every 1 to 3 turns instead of 3 to 5, and his accuracy is 36 (Yog-Dzewa's fists) instead of 25 (`Yog.java`) |

- Code.E's biggest single turn in the alone check went from 71 to 114, when a bolt and its cursed effect land together. The whole fight check is unchanged, the stand in hero hits him from anywhere and beats him in 24 turns.
- The Tengu second halves are short (6 to 13 turns), so 4 seed runs swing a lot. The after figures use 16 seeds.

Boss kills by hero skills (`AgentDFightReport claims`, floor 19, hero level 20). The Super Nova lines are new, 40 beams at a full health boss with RBA_ARIS_T2_4 at +3.

| Skill | Before | After |
| --- | --- | --- |
| Re Blue Archive Aris, Super Nova | Goo and DM-300 killed outright, one Dwarf King beam took 250 of his 300 | no boss killed in 40 beams, biggest beam 78 to 83 |
| Hoshino's Chase at 25% health | Goo killed, Tengu set to 0 | Goo left at 5, Tengu at 30, Dwarf King at 50. A Ghoul is still executed |

Super Nova's lucky roll now deals a tenth of a boss's or miniboss's max health on top of the beam instead of its whole health (`RBASuperNova.java`). Chase never executes a boss or miniboss, it deals a tenth of their max health (at least 20) instead (`RBAChase.java`). Ordinary monsters work as before.

Hero skills (`AgentDFightReport skill`, floor 12 at level 12 without talents and floor 19 at level 20 with every talent maxed, best variant). The top edge is 1.5 times Shattered's best, 15.8 on floor 12 and 17.4 on floor 19. Each 100 turn run varies by 1 to 3 a turn, so ranges are from 2 or 3 runs.

| Hero | Before, floor 12 and 19 | After, floor 12 and 19 | Change |
| --- | --- | --- | --- |
| Re Blue Archive Mika | 13.1 to 16.1, and 33 to 43.5 | 4.9 to 5.9, and 17.5 to 20.1 | Her SMG in her hands hit for up to 2 times (STR minus 10 plus her level) plus 10, now 0.4 times that sum plus 5 (`RBAGun.max`) |
| Friar, Pious | 13.7, and 28.5 to 28.8 | 8.7 to 9.0, and 15.9 to 20.5 (about 17) | Ritual Dagger attacks took half a turn, now 0.9 (`RitualDagger` DLY) |
| Heretic, Blood Knight | 10.8, and 33.7 to 53.5 | 7.9, and 11.5 | The blood explosion added a tenth of the bleed for every point of health the target had lost, with no cap, so against the test's 100000 health monster or a boss it grew without end. The lost health counted is now capped at 50 (`BloodKnightTrigger`) |
| Adventurer, Researcher | 10.5, and 23.1 | not changed, 15.0 to 17.8 on floor 19 when rerun | Already at the top edge, the 23.1 did not repeat |
| Rat King, King | 8.1, and 161 to 314 | not changed | His floor 19 figure is an artifact of the test. Maxing his talents gives him all 36 of his tier 3 talents (108 points, each one a whole subclass's talent set), where a player at level 20 has 8 tier 3 points. Even his plain melee comes out at 69. Floor 12, which has no talents, is in range |

- Mika's floor 12 figure is now just under Shattered's lowest (6.1) and above the outlier line (3.7). Her floor 19 figure comes mostly from talents, so lowering the weapon further would push floor 12 lower still. Call of Star with the action button stays a little above the top edge (17.5 to 20.1).
- The Echo Adventurer's Allrounder (20.2 on floor 19) is also just above the top edge and was not on the list. It is left for Onyx.
- The "still a code read" items (menu skills, long summon fights, the Scorched Alchemist's pistol, Miyu's two snipes) were not measured. Each needs new test code (menu answers, a monster that dies and respawns, the screen for the pistol's smoke), so they stay listed under the skill section below.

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

Most of the 28 are shopkeepers, quest characters and sheep. Five fighting monsters were looked at on 2026-12-21.

- Vengefly and wandering husk (Hollow). Hollow had no accuracy rolls, every blow landed for one of the Knight's 5 masks, so the port kept Shattered's accuracy of 0 and never landed. They now hit like early floor monsters, vengefly 1 to 3 and husk 1 to 4. In FightReport (50 turns, 6 fights) the vengefly took 1.5 a turn on floor 2, the husk 1.8 on floor 3 and a rat 1.7.
- Summoning's Slime. The Abyss table named Summoning's dark matter slime, but the spawn copier matched the hero's slime minion, an ally. Ported as `DarkMatterSlime` (64 health, splits when hit, 15 to 20), now 11.5 a turn on floor 21 against a succubus's 19.6.
- Matt's elder gnoll. Left alone. It carries the key, runs from the hero and only fights when cornered, as in Matt's source.
- Gold Collector (SPS). Left alone. Its accuracy is the hero's gold divided by 100, as in SPS, and the test hero has no gold. A rich hero gets hit.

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

## Boss fights with helpers, 2026-11-24

Every boss floor was built again, 4 seeds each, and this time every monster was kept, so helpers, summons and later phases all count. The hero stood beside the boss, was healed before every other actor acted and never died. He hit once a turn for a set amount by depth (7 on floor 5, 12 on 10, 18 on 15, 23 on 20, 28 on 25), an adjacent helper first, then the boss. The fight ended when no boss was left or at 200 turns (400 on floor 25). "Times Shattered" compares against Shattered's own boss fought the same way. Made by `scripts/test/WholeBossFight.java` and `scripts/agentA-whole-report.py`, numbers in `build/agentA-whole-report.md`.

The hero stands still, so attacks a player would step out of (Vel-Taleth's sniper shot and bombard, DM-300's rocks) always land. These numbers are the worst case for each boss.

### Bosses in normal runs

| Floor | Boss | Mod | Damage per turn | Turns | From helpers | Times Shattered a turn | Times Shattered whole fight | Biggest hit |
|---|---|---|---|---|---|---|---|---|
| 5 | Goo | Shattered | 3.9 | 19 | 3% | 1.0 | 1.0 | 23 |
| 5 | Rat Usurper | Reforged | 6.8 | 57 | 18% | 1.7 | 4.9 | 10 |
| 5 | Gnoll Emperor | Devoted | 4.4 | 18 | 0% | 1.1 | 1.0 | 17 |
| 10 | Tengu | Shattered | 1.5 | 41, then he leaves | 0% | 1.0 | 1.0 | 11 |
| 10 | Rat Beast | Devoted | 6.4 | 42 | 36% | 1.0 against Tengu alone | 4.3 | 14 |
| 15 | DM-300 | Shattered | 11.3 | 200, not beaten | 15% | 1.0 | 1.0 | 25 |
| 15 | Furnace golem | Devoted | 3.4 | 31 | 32% | 0.3 | 0.05 | 26 |
| 20 | King of Dwarves | Shattered | 15.9 | 84 | 76% | 1.0 | 1.0 | 25 |
| 20 | Thymor | Devoted | 11.5 | 82 | 36% | 0.7 | 0.7 | 105 |
| 25 | Yog-Dzewa | Shattered | 20.0 | 400, not beaten | 88% | 1.0 | 1.0 | 44 |
| 25 | Vel-Taleth | Devoted | 24.1 | 77 | 100% | 1.2 | 0.2 | 43 |

Shattered's Tengu leaves for his arena at half health and the test cannot follow him, so on floor 10 the fair yardstick is still the 6.4 a turn from the earlier check. Against that the Rat Beast is level with Tengu.

### Boss crawl and sandbox only, the far outliers

| Floor | Boss | Mod | Damage per turn | From helpers | Times Shattered a turn | Times Shattered whole fight |
|---|---|---|---|---|---|---|
| 5 | Fruit of Cleves | Magicling | 9.3 | 0% | 2.4 | 24 (never beaten in 200 turns) |
| 5 | Slime Prince | Magicling | 6.6 | 5% | 1.7 | 9.4 |
| 5 | Skygoo | Magicling | 7.1 | 77% | 1.8 | 6.2 |
| 10 | Oz Full | Magicling | 17.9 | 47% | 2.8 against Tengu alone | 57 (beaten once in 4) |
| 15 | Cursed DM-300 | Cursed | 29.5 | 13% | 2.6 | 0.8 |
| 15 | ONM-8620 | Abyssalnite | 28.0 | 0% | 2.5 | 2.5 |
| 15 | Roger | Magicling | 47.7 | 0% | 4.2 | 0.6 |
| 20 | Dwarf General (master) | Magicling | 137.0 | 100% | 8.6 | 20.6 |
| 20 | Dwarf General | Magicling | 45.1 | 100% | 2.8 | 6.8 |
| 20 | King of Dwarves | Cursed | 15.5 | 92% | 1.0 | 2.3 (never beaten) |
| 25 | Rebel Leader | Rearranged | 165.3 | 86% | 8.3 | 8.3 |

### Findings

1. Thymor is a little easy, not slow. Alone he did 0.3 times the old King because a third of his damage comes from his helpers Yuria and Wendar. With them he does 0.7 times Shattered's King a turn, over a fight of the same length (82 turns against 84). One seed had a void bomb hit for 105, which is a one shot on floor 20, so the fight is softer on average with a rare spike.
2. Vel-Taleth is neither too easy nor slow. She never attacks herself, every point comes from her five essences (ram, snipe, restrain, bombard, unearth). With them she does 1.2 times Yog a turn. Her fight ended in about 77 turns where Yog never fell in 400, so the whole fight costs less. Part of her damage is telegraphed and a player can dodge it, so in play she is likely a bit under Yog.
3. The Rat Usurper stays the hardest normal run boss for its floor. Helpers add 18% and its fight is three times longer than Goo's, so it costs 4.9 times Goo's whole fight.
4. The Furnace golem hit far less here (0.3 times DM-300) because DM-300's pylon phase drags on for 200 turns while the golem falls in 31. It is a short fight with one big swing (26 here, 58 alone).
5. Summoning bosses in the boss crawl are the worst outliers in the game. Magicling's Dwarf General master version does 137 a turn, all from its summons, and Rearranged's Rebel Leader 165 a turn. Both are 8 times Shattered's boss for their floor.

Nothing here is changed until Onyx says so.

## Monsters that arrive over time, 2026-11-24

138 seeded floors from depth 2 to 24 were played for 300 turns with every monster kept and the floor's respawner running. The hero stood at the entrance, was healed before every act and killed the nearest monster every 10 turns, like a hero clearing the floor. Every monster that appeared was counted with whatever brought it. 14 more floors could not run headless (a missing gas emitter). Made by `scripts/test/FloorPressure.java`, numbers in `build/agentA-pressure.tsv`.

| Mod | Floors | Monsters at the start | Arrived in 300 turns | Brought by |
|---|---|---|---|---|
| Shattered | 31 | 11.1 | 4.7 | respawner |
| Abyssalnite | 4 | 8.0 | 7.5 | respawner, Ghoul |
| Combusted | 2 | 6.0 | 7.5 | respawner, Ghoul |
| Rearranged | 2 | 6.5 | 7.0 | respawner, Ghoul |
| SPS | 13 | 7.2 | 7.0 | respawner, Ghoul, Skeleton, Ice bug, Mini sand |
| Lovecraft | 3 | 6.7 | 6.3 | respawner, Ghoul |
| Devoted | 7 | 7.1 | 5.9 | respawner, Grub, Cultist |
| Magicling | 10 | 6.4 | 5.6 | respawner, Ghoul |
| Tower, Dragonic, Deep, Transformation, Spacebase, Unleashed and the rest | 1 to 13 each | 6 to 9 | 5.0 to 5.5 | respawner |
| Prismatic puzzle floors | 9 | 1.3 | 0 | nothing |

### Findings

1. Every ported world uses Shattered's own respawner, one monster every 50 turns (every 33 on dark floors). No shuffled world spawns faster than Shattered.
2. Ported worlds start with fewer monsters than Shattered's floors, about 7 against 11, so a floor is a little emptier overall.
3. Ghoul arrivals on floors 16 to 18 are Shattered's own Ghoul getting back up, not a mod change.
4. The only mod monsters that bring more monsters are SPS's Surprise Caves (ice bugs and mini sand, up to 12 arrivals in 300 turns, more than twice Shattered), Devoted's Gardens (grubs, 2 or 3 extra) and the Dwarven Citadel (one cultist).
5. Prismatic's puzzle floors never respawn, as meant.
6. Faster or slower respawns are only on special floors and game modes, read from the code. Matt's ice caves 75 turns, the Thieves' guild 110 turns with a monster cap 1.5 times higher, Cursed's grinding level every 5 to 25 turns (sandbox), and Too Cruel's Resurrection every turn, Repopulation faster, Infertility never.

Nothing here is changed until Onyx says so.

## World hazards and level feelings, 2026-11-24

The same 138 floors were played again with every monster taken off and no respawner. The hero walked one cell a turn for 300 turns, new cells first, stepping around traps, and every point he lost was counted by source. Traps were measured on their own earlier, see Traps.

### Findings

1. No floor hurt the hero, ported or Shattered. Terrain, gases and level actors dealt 0 damage on all 138 floors.
2. The code agrees. No shuffled world adds a damaging hazard, the world only sets the look (tiles, water, decoration, ambient effects and music) and its floor's usual trap list.
3. Level feelings are Shattered's eight (chasm, water, grass, dark, large, traps, secrets, none) and they appeared at Shattered's rates. Transformation's three tower feelings (sky island, barren, chaos) are declared but never used.
4. Floors that do hurt by themselves are special floors in the sandbox, such as Devoted's Void trap and Hollow's mini levels. They do not appear in normal runs.

Nothing here is changed until Onyx says so.

## Bosses the first checks could not measure, 2026-11-24

| Boss | Mod | Measured or estimated | Damage per turn | Times Shattered's boss | Health |
|---|---|---|---|---|---|
| Old Tengu | Combusted, Abyssalnite | estimate from code | about 9 | about 1.4 | 120 |
| Cursed Tengu | Cursed | estimate from code | about 16 | about 2.5 | 240 |
| New Tengu | Abyssalnite | estimate from code | about 6.4 | about 1.0 | 160 |
| DM-720 | Magicling | estimate from code | about 12 | about 1.0 | 270 |
| Code.E | Abyssalnite | estimate from code | about 10 | about 0.5 | 500 |
| Yog-Zot | Magicling | partly measured, rest estimated | 5.1 measured, at least 20 in play | 0.3 measured, about 1.0 to 1.5 in play | 6 fists and summons |
| Cthulhu | Abyssalnite final arena | measured, 3 seeds | about 10 in phase 1, 24 to 31 in phase 2 (he does 11 to 16 of it, the horde the rest), 26 to 30 in phase 3, nearly all his own (2026-12-27 evening, the hero never steps aside). His own attacks were 6, 6 to 7 and 11 to 14 before that | not worked out again since the rework | 1600 |

The yardsticks are Tengu 6.4, DM-300 12.5 and about 22 for floor 25 from the earlier boss check.

### How each was worked out

1. Old Tengu is Shattered's Tengu from before 0.8. He hits for 6 to 20 against Shattered's 6 to 12, with better aim, and has 120 health instead of 200. Headless his throws wait for an animation that never ends, so he never hit, and the "wins" in the data are his half health jump to the second room.
2. Cursed Tengu is the same old Tengu with doubled numbers, 15 to 30 a hit and 240 health. When he dies he drops 2 to 4 scrolls of upgrade and a potion of strength, a large reward for floor 10.
3. New Tengu is Shattered's current Tengu with 160 health instead of 200, the same hits and the same bomb, fire and shocker abilities. The test lost him at his half health jump, as with Shattered's own Tengu.
4. DM-720 has DM-300's hit (15 to 25, same aim), 270 health, and uses gas or falling rocks every 5 to 9 turns, then pylons supercharge it. Headless it never attacked in 200 turns.
5. Code.E (Abyssalnite's old Yog) has 500 health, heals 2 a turn, hits for 5 to 25, teleports every 100 health it loses, fires a random cursed wand zap every 3 to 5 turns, and any hit over 20 is cut down (85 becomes 30). It has no fists or larvae, so its fight is about half of Yog-Dzewa's. The cursed zaps are random and can be anything from harmless to a big spike. Headless it did no damage and died in 24 turns.
6. Yog-Zot was measured for 400 turns but only its larvae ever reached the hero (5.1 a turn), because it stays shielded while a fist is alive and its sweeping beams are screen effects the test cannot run. From the code its beams hit for 30 to 50, 40 to 70 and 50 to 80 a touch, every 20 to 30 turns and every few turns in the last phase, against Shattered's gaze of 20 to 30. It also summons ripper demons, succubi and scorpios. It should be at least Yog-Dzewa's level and likely higher once the beams land.
7. Cthulhu was measured over its whole script, with the hero on his normal floor 25 health and healed every act. After the 2026-12-25 rework the horde does 72% to 85% of the damage in phase 1 and about 90% in phase 2, and at 46 to 69 a turn a hero with 130 health would last two or three turns standing in phase 2. The last phase, with the horde cut to 6 and a roar every 12 turns, takes 13 to 37 a turn, 23% to 65% of it from him. The test hero has empty quickslots, so the thief is not in these numbers, and neither is the fight with the eye.

Nothing here is changed until Onyx says so.

## Hero classes and talents, 2026-11-24

`scripts/test/AgentBHeroReport.java` starts a run as each of the 71 hero classes and writes its starting health, strength, accuracy, weapon, armor, average hit, turns to kill a rat (8 health) and kit (`build/agentB-heroes.tsv`). Shattered's Warrior hits for 5.5 a turn and kills a rat in about 2 turns. Nothing here is changed until Onyx says so.

### Looks like a bug

- The 11 Re Blue Archive students start with the Rat King's whole kit. In `HeroClass.initHero` the `case RBA_...` line has no `break`, so after `RBAHeroes.init` it falls into `DerangedKing.init` and then `XunHeroes.init`. Every student ends up with a mage's staff in place of their own weapon, a cloak of shadows, a holy tome, a spirit bow, a broken seal and all of Re-ARranged's starting items (gun, katana sheath, knight's shield, gamma ray gun, medic kit, machete, shovel, bow). The Rat King itself also falls into `XunHeroes.init`, which does nothing for it.

### Too strong at the start

- Serenity's Cleric (SR_CLERIC). Her handwraps roll the top half of 1 to 10 plus 0 to half her strength, at double speed. That is about 10.5 a hit and 21 a turn, almost 4 times a Warrior, and it grows with strength. She also starts with a spirit bow and a potion of healing. Rat in about 1 turn.
- The Tank. 13 strength, a +1 round shield and leather armor at the start, 9 a hit (1.6 times a Warrior) and double the Warrior's armor, plus a potion of shielding.
- Re-Remixed's Gnoll. 15 strength and a hand axe, 8.5 a hit, but no armor at all.
- The Ech Adventurer gets a cloak of shadows, a spirit bow, all three bags and thrown weapons, with 13 health.
- The Added DM starts with a potion of mastery and 5 stones of shock, but no weapon.

### Weak at the start

- Scorched Elementalist. 8 strength, no weapon, worse cloth armor, 1 damage a hit and 16 turns to kill a rat. Her three elemental spells do the work, so this is only a problem if they run dry.
- Scorched Alchemist and DM-400 punch for 1.5 (8 turns a rat), they rely on a pistol and thrown gears.
- The Hacker's dagger hits for 1 to 2, about 3 a turn, with a +1 ring of evasion to make up for it.
- Re-ARranged's Archer swings a bow for 1 to 3 in melee (5.7 turns a rat), the guns and arrows do the work.
- The Conjurer has 13 health and 3 more a level (100 at level 30 against Shattered's 165). The Slime Girl gets 25 and 6 a level (199 at level 30).

Everyone else starts within a third of Shattered's heroes.

## Enchantments, glyphs and curses, 2026-11-24

Judged from each `proc` in the code. A weapon enchantment rolls common 50%, uncommon 40%, rare 10%. With the ported ones added, each common is now 7% of enchanted weapons (Shattered 10%), each uncommon 2.5% and each rare 1.1%. For armor each common glyph is 7%, uncommon 3.3%, rare 1.1%. Nothing here is changed until Onyx says so.

### Busted

- Time Freezing (Lovecraft, rare weapon). On (level+1)/(level+3) of hits, half the time, it stops time for 2 turns per weapon level. At +5 that is 10 free turns on 37% of hits, and hits made while time is stopped can roll it again, so from about +3 it can chain into near endless stopped time. At +0 it gives 0 turns and does nothing.
- Deflection (Lovecraft, common glyph). 20% of hits at +0 and 60% at +10 are fully blocked and the whole hit goes back to the attacker. No Shattered glyph comes close, and it is one of the most common.
- Exploding (Lovecraft, uncommon weapon). One hit in 6 at +0 sets off a bomb sized blast on the target (depth+5 to 10+twice the depth), plus 1 to level+2 extra on a third of hits. On a floor 10 tier 3 weapon that is about a third more damage at +0. It also blows up items lying in the blast and hurts allies.
- Stealth (Lovecraft, common glyph). Half of all hits taken make the wearer invisible for 1 turn plus the armor level, so 11 turns at +10.
- Teleport (Lovecraft, rare glyph). 20% to 60% of hits are blocked and the attacker is teleported away.

### Bugs

- Cloning glyph (Lovecraft) casts the wearer to a hero (`Cloning.java:63`). Armored statues roll random glyphs, so a statue with Cloning crashes the game on about 1 hit in 40 the hero lands on it (5%, then 50%). Anything else that procs armor for a non hero (the Rogue's shadow clone, allies under the Cleric's aura) would crash the same way.
- Explosion glyph (Lovecraft) blows up the 3x3 around the attacker but leaves out the attacker, so it hurts the wearer standing next to it and not the monster. About 1 hit in 10 at +0.
- Freeze Time glyph (Lovecraft) only stops time when the attacker is the hero, which never happens on the hero's own armor. What is left hurts the wearer for 1 to level+2 on a third or more of hits, so it works as a curse. On an armored statue it does the opposite and stops time for the hero.
- Hunting (Lovecraft, uncommon weapon) only drops meat when one hit does the animal's full health, so it almost never fires.
- Midas (Lovecraft) checks `HUMAN || not a Monk`, which is true for nearly everything. Harmless, it pays gold equal to the killing blow 20% of the time.

### Useless

- Glowing and Sting (Lovecraft, uncommon weapons) only give light or mind vision. They take an uncommon slot without adding any fighting power.
- Holy (Lovecraft, rare weapon) doubles damage on 20% of hits against undead and demons only.
- Satisfying (Re-ARranged, rare glyph) feeds 1 hunger point at +0.
- Holy Providence (Lustrous, rare glyph) gives a random buff on 5% of hits taken at +0.
- Afterimage and Freezingglyph have empty procs. Their effects live elsewhere (`RearrangedWeapons`, `XunHooks`), so that is fine.

### Curses

- Volatility (Lustrous armor curse). 1 hit in 20 sets off a bomb on the wearer and destroys the armor for good, with all its upgrades. The harshest curse in the game.
- Menacing (Lovecraft weapon curse). 1 hit in 10 doubles the current health of every enemy in sight, which can go past their maximum.
- Clumsy (Lovecraft armor curse) helps the wearer. On a quarter of hits taken the hero takes nothing. Half the time the attacker takes half the hit back, otherwise the attacker gains that much maximum health.
- Blowback, Cowardice and Dizziness are mild, like Shattered's own curses.

Stunning (Lovecraft, common) paralyses for 1 to level+1.5 turns on 1 hit in 8 at +0 and 61% at +10. Strong late, but Shattered's paralysis breaks on damage. Impulse, Soporific, Peaceful, Corroding, Alienating, Better Blocking, Mirror Image, Vengeance and Vitality are in line.

## Game modes and challenges, 2026-11-24

`scripts/test/AgentBModeReport.java` builds 20 whole runs for each dungeon layout and counts what lies on the floors. Nothing here is changed until Onyx says so.

| Layout | Floors | Upgrade scrolls | Strength potions | Healing potions | Styli | Monster experience |
|---|---|---|---|---|---|---|
| Normal | 26 | 14.6 | 9.8 | 10.6 | 7.0 | 1067 |
| Half PD | 16 | 15.0 | 9.9 | 8.0 | 7.3 | 560 |
| Shorter PD | 21 | 15.0 | 10.0 | 8.9 | 7.2 | 794 |
| Even Shorter PD | 11 | 5.8 | 3.9 | 3.7 | 2.7 | 227 |

- Half PD and Shorter PD give the full count of upgrades, strength and styli, so the top up works. Healing potions are not topped up, a quarter fewer in Half PD, which is fair for fewer floors. Half PD levels faster (3 plus 3 a level), so the hero keeps pace.
- Even Shorter PD goes from floor 10 to floor 26, so the run gets only the first two regions' loot, about 6 upgrades and 4 strength potions. With half healing, half food and Faith is my Armor armor it is hard but short, as the mod meant. Level is capped at 12.
- Radar's playstyles have no limit on how many can be on at once. Flailing Maniac, Heavy Hitter, Physically Fit and Steelskin all at level 3 give 13 times melee damage and 2.35 times health, for 0.46 times accuracy, 0.35 times evasion and 0.8 times speed. That is about 6 times the damage that lands.
- Run trivial by design: Custom PD's kits (Facts gives all 12 artifacts at the start, Roxx gives 20 throwing stones at +20, Rocc one at +16), Easier Sprouted's modes (+200 health, +100 accuracy or evasion, +10 strength, upgrades worth 10 levels, 1 gold shops), WuWuWu's million gold that refills on every floor, Modded PD's +100 plate armor, and Too Cruel's Loot Paradise (30 to 50 extra random items a floor, upgrade scrolls and strength potions are not among them).
- Close to impossible by design: Too Cruel's Hydra, Resurrection, Fractal Hive, Certainty of Steel, Thunderstruck (9001 arrowhead stacks), Ech's harsh rules and Greedy's hard bosses.
- The Superman challenge triples damage and evasion and doubles accuracy, but locks health at 10. Swingy, not broken.
- Smashed's soul stones go into a wallet that outlives the run, the only mode that carries anything between runs.

## The 150 items ItemReport could not build, 2026-11-24

`scripts/test/AgentBItemReport2.java` is a copy of ItemReport that writes why each one failed (`build/agentB-itemfails2.tsv`). None of the 150 is an item, so there is nothing to price or compare. Nothing here is changed until Onyx says so.

- 127 are the enchantments, glyphs and curses in the journal's enchantment and glyph lists. They are reviewed in the section above.
- 9 are enchantments sitting in item lists. The five relic weapon enchantments (Damning, Drawing, Ethereal, Vicious, Voltage) are under melee weapons, and Buggy, Backfiring, Low Energy and Misfiring are under equipment.
- 14 are helper classes that are not items but are listed in item catalogs. These are the 9 gun attachments (barrels and locks), the loot chest prize, the rare ghost shard, the icy core armor and weapon augments, and the ring helper ElementalResistance.
- None of them crashes the game. The journal checks the type and skips any entry it cannot draw. They may stop the journal's catalog from ever showing as complete, which was not checked.

## Talents and armor abilities, 2026-11-24


File paths are under `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/`.

#### Looks like a bug

- Yuzu (Re-ARranged Blue Archive), armor ability Cabinet. `activate` never takes armor charge (`abilities/yuzu/RBACabinet.java:40`), unlike every other ability, which runs `armor.charge -= chargeUse(hero)`. So the 20 turn stasis is free and can be used again at once. Each use also fills 20 hunger (`RBACabinet.java:66`) and with the Armor2_1 talent heals 3 per point and fills 25 hunger per point (`RBACabinet.java:105`). The result is endless free food and free healing.
- Hoshino (Re-ARranged Blue Archive), armor ability Chase. It kills any target at or below 25% of max HP plus 5 per talent point (`abilities/hoshino/RBAChase.java:100`) with no boss or miniboss check. The class's other execute in `RBAHero.java:564` does skip bosses, so this one most likely should too. As it stands a boss at 25% dies in one dash.
- Eleven talents are offered in talent trees but nothing in the code ever reads them, so points spent there do nothing. Conjurer has Eldritch Energy and Tag Team (`Talent.java:220`). Slime Girl has Liquid Armor (`Talent.java:265`). Ninja has Xia (`Talent.java:284`). Dwarf Princess has Rune Expert and More Ring (`Talent.java:321`). Elementalist has Debilitating Defence (`Talent.java:1236`). Rearranged's Medic has Diet and Archer has Survival Technique (`RearrangedTalents.java:125` and `:135`).
- Three armor ability talents are listed on their ability but never read. These are Efficient Healing on the slime's Spring Spell (`abilities/slime/SpringSpell.java:82`), FMJ on the Alchemist's Mount n' Load (`abilities/alchemist/MountNLoad.java:124`) and Miyu's Armor3_2 on the Anti Material Rifle (`abilities/miyu/RBAAntiMaterialRifle.java:124`). Hunting Intuition, Qianfa Throwing, Over Meal, Ring Bond, Inelement and Run Attack also show up only in lists, and Over Code is not in any list at all.
- Rearranged Paladin, Holy Shield. When a barrier already exists it calls `setShield(maxShield - current)` (`RearrangedTalents.java:600`). `setShield` only raises a shield to the given value, so the extra healing almost never adds shield once any barrier is up. It should most likely be `incShield`. This makes the talent weaker than its description.

#### Too strong

- Flandre (Satori), Destroyer subclass. Every hit adds 110% to 130% of the HP she has lost (`SatoriFlandre.java:181`), plus a 25% to 49% chance to double the hit first (`:180`). At 100 missing HP that is over 100 extra damage per swing, with no cap. Shattered's Berserker tops out at roughly +50% damage while raging.
- Flandre (Satori), Devil subclass. Each hit heals 40% to 70% of the damage dealt (`SatoriFlandre.java:189`) and also adds a quarter of lost HP to damage. That is lifesteal on every hit, far above anything Shattered gives outside the Vampiric enchant on a lucky roll.
- Transformation, King Protect (boss talent). At +2 every hit taken turns into delayed damage (`TransformationBossTalents.java:263`), and at +1 three hits in four do. Shattered's Viscosity glyph does the same thing only on a small chance. The description matches the code, so this is intended by the mod but much stronger than Shattered.
- Transformation, Wolfish Gaze (boss talent). At +2 accuracy is infinite, so the hero never misses (`TransformationBossTalents.java:163`). At +1 accuracy is 4x. Shattered has no always hit talent.
- Transformation, Yog Ray (boss talent). A staff spell fires 1 to 5 rays for 40 to 80 flat damage each, every 20 turns (`TransformationBossTalents.java:325`). The damage does not depend on hero level or wand level, so it one shots most monsters from floor 1 to about floor 15.
- Transformation, Pump Attack (boss talent). Melee has a 20% chance to deal 2x or 3x damage (`TransformationBossTalents.java:206`). That is about +40% average damage at +2, while Shattered's tier 3 talents give around +30% of one narrow thing.
- Transformation, Invincible Meal. Each meal gives 2 to 4 turns of invulnerability (`TransformationTalents.java:460`), with a limit of 100 meals per run. Shattered's meal talents give 2 to 3 HP or a few turns of a minor buff.
- Transformation, Bloodthirsty Berserk. While raging, melee heals 25% to 50% of the damage dealt (`TransformationTalents.java:696`). Shattered's Berserker gets no lifesteal at all.
- Transformation, Hero Name. Each level up heals 20%, 40% or 60% of max HP (`TransformationTalents.java:425`). Shattered has no level up healing talent.
- Serenity Priest, Blessing of Power. Every melee hit deals +1 to +3 damage and also heals that much (`SerenityCleric.java:136`). Shattered's on hit talents add 1 to 2 damage and never heal on every hit.
- Serenity Monk, Empower. Every hit gets +2 damage per point, so +6 at +3 (`SerenityCleric.java:138`). This is three times Shattered's usual on hit bonus and works on every attack.
- Xun's Incubus, Lullaby. At +3 every monster that spawns over time is asleep (`XunTalents.java:845`), and the Incubus deals 145% to 175% damage to sleepers (`XunTalents.java:333`). Together they make the late part of each floor almost free.
- Scorched Troll, Troll Skin (class trait). Every hit taken gives back 30% of it as shield, rising to 80% with Geomancy at 9 stacks (`ScorchedTroll.java:240`). It uses `incShield`, so it stacks without a cap. Shattered's Warrior seal gives a capped shield that recharges slowly.
- Transformation, Kill Spree (boss talent). Each kill heals 5% to 7.5% of the slain monster's max HP and adds artifact charge (`TransformationBossTalents.java:272`). Free repeatable healing on kill is far above Shattered's 2 to 3 HP meal heals.
- Transformation, Sea of People (boss talent). Speed rises 30% to 45% per visible enemy (`TransformationBossTalents.java:194`) with no cap, so a crowd of five gives more than double speed.
- Scorched Heretic, Pact of Knot. At +3 a summon dies in place of the hero once per 100 turns and the hero is set to 1 HP (`ScorchedHeretic.java:221`). Shattered only has this from an Ankh, and only once.
- Transformation, Abacus. At +3 every physical hit adds 2 shield with no cap (`TransformationTalents.java:658`). The description says 50%, 75% and 100%, which matches the code, but it is still a free shield on every hit.

#### Too weak or does nothing

- Transformation, Hand Destruction. It only kills non bosses under 5% to 15% of max HP (`TransformationTalents.java:674`), which is the same as Grim at its lowest and often below one normal hit. It mostly does nothing.
- Rearranged Paladin, Holy Shield. See the bug above. In practice it gives a shield only the first time.

Nothing here is changed until Onyx says so.

## Journal completion, 2026-11-24

The last journal badge (Researcher 5) needs every catalog, bestiary and document entry seen. An entry is marked seen when the game passes its class to `Catalog.setSeen`, which happens when an item is picked up or identified, and for enchantments and glyphs when the weapon or armor carrying one is identified. Enchantments filed in item catalogs (the five relic enchantments, Buggy, Backfiring, Low Energy, Misfiring) are found through that path too, since `setSeen` looks in every catalog.

Fourteen entries can never be seen. They are not items and nothing ever passes them to `setSeen`, so the badge cannot be earned while the mods are unlocked.
- The 9 gun attachments (Attachment, Barrel, Lock and their six kinds).
- Icy core armor and weapon augments.
- Elemental resistance (a ring's inner helper class).
- Loot chest prize and rare ghost shard.

Items that only the sandbox gives (the Mega Strength Potion and others from the Items section) can never be seen either, because `setSeen` does nothing in a sandbox run. A plain Shattered copy is not affected, it only counts Shattered's entries.

Fix when Onyx wants it: take the 14 helper classes out of the catalog lists, and either count sandbox-only items as not needed for the badge or leave them out of the catalogs. Nothing here is changed until Onyx says so.

## Bosses with animated attacks, 2026-11-24

These numbers replace the Tengu, DM-720 and Yog-Zot estimates in "Bosses the first checks could not measure".

The earlier checks could not measure every Tengu version, DM-720 and Yog-Zot's beams, so their numbers were estimates from code. This check measures them. The test sprites skip their own setup, so a boss whose attack waits for its animation (Old, Cursed and New Tengu always do, DM-720 at range, Yog-Zot's beams) waited forever and never hit. The new test gives every sprite stand-in animations, ends each one the moment it starts and flies missiles and beams to their target, the way the game does a moment later. Placement was not the problem. Once the animations finished, Old Tengu hit from 2 or 3 cells away as he should.

Alone means the earlier boss check (boss by himself, hero beside him, 30 turns, 6 seeds). Whole fight means the helper check (every monster kept, hero hits back once a turn, 4 seeds, up to 300 turns). The yardsticks come from this same run so both sides are measured the same way. They are Shattered's Tengu 6.0 alone, DM-300 12.3 alone and 9.1 a turn over a 32 turn whole fight, about 22 alone for floor 25 and Yog-Dzewa's 20.0 a turn whole fight. None of these bosses appear in normal runs, only in the boss crawl and the sandbox.

| Boss | Mod | Floor | Normal run | Damage per turn alone | Times Shattered's alone | Whole fight | Times Shattered's whole fight | Biggest hit | Health |
|---|---|---|---|---|---|---|---|---|---|
| Old Tengu | Combusted | 10 | no | 4.9 | 0.8 | 1.8 a turn, 6 turns, then he leaves | 0.15 (first half only) | 20 | 120 |
| Old Tengu | Abyssalnite | 10 | no | 4.2 | 0.7 | 2.4 a turn, 6 turns, then he leaves | 0.2 (first half only) | 18 | 120 |
| Cursed Tengu | Cursed | 10 | no | 7.8 | 1.3 | 3.4 a turn, 13 turns, then he leaves | 0.65 (first half only) | 29 | 240 |
| New Tengu | Abyssalnite | 10 | no | 3.1 | 0.5 | 0.65 a turn, 39 turns, then he leaves | 0.4 (first half only) | 11 | 160 |
| DM-720 | Magicling | 15 | no | 9.3 | 0.75 | 11.9 a turn, beaten in 61 turns | 1.3 a turn, 2.4 whole fight | 47 | 270 |
| Yog-Zot | Magicling | 25 | no | 19.0 | 0.9 | 23.8 a turn, not beaten in 300 turns | 1.2 a turn | 56 | 1000 plus fists |

Every number in the table is measured. What is still an estimate is listed in finding 6.

### Findings

1. The old estimates were too high for the Tengu versions. Old Tengu was put at 1.4 times Shattered's Tengu and measures 0.7 to 0.8. Cursed Tengu was put at 2.5 times and measures 1.3. New Tengu was put at 1.0 and measures 0.5. Cursed Tengu still hits up to 29 on floor 10, against Shattered Tengu's 12.
2. The reason is a quirk in how these three were ported. Old, Cursed and New Tengu pay for each attack twice, once when the throw starts and again when it lands, so they attack once every 2 turns where Shattered's Tengu attacks every turn. This happens in the game as well as in the test. If they are meant to attack every turn, their danger is about double the numbers above (Old Tengu about 1.5, Cursed Tengu about 2.6, New Tengu about 1.0 times Shattered's).
3. Yog-Zot's beams now land. By himself he does 19 a turn, close to floor 25's yardstick, where before the test saw nothing. With his fists, larvae and summons he does 23.8 a turn, 1.2 times Yog-Dzewa, and like Yog-Dzewa he was never beaten in 300 turns. That matches the low end of the old estimate (1.0 to 1.5). In one seed an effect with no name, most likely a beam, did 475. Most of the damage came from fists, larvae, ooze, gas, scorpios and succubi.
4. DM-720 is softer than DM-300 by himself (0.75 times) but his whole fight is the heavier one. It lasts 61 turns against DM-300's 32, and two thirds of his damage comes from his Molotov helpers and the fire they start. Over the whole fight he costs about 2.4 times what DM-300 does. His biggest hit, 47, is almost twice DM-300's 25.
5. Sanity check on Shattered's own bosses. Alone, Shattered's Tengu measures 6.0 a turn with the fix and 6.1 without it, and DM-300 12.3 with and 13.3 without (his gas and rock abilities now finish and take up turns he used to spend hitting). Both are close to the earlier 6.4 and 12.5. The whole DM-300 fight is different. Without the fix the test got stuck in his pylon phase and he was never beaten in 300 turns, which is what the helper check reported. With animations finished he is beaten in about 32 turns, doing 9.1 a turn and about 296 damage in all. That puts the Furnace golem's whole fight at about 0.35 times DM-300's (105 against 296) instead of the 0.05 the helper check gave. Shattered's Tengu over his first half matches the helper check (1.6 a turn, 41 turns).
6. Still estimates. Every Tengu leaves for his second room at half health and the test cannot follow him, so the second half of each Tengu fight is not measured. That includes New Tengu's bombs, fire and shockers. Code.E was not rerun. Yog-Dzewa's whole fight was not rerun with the fix, so its 20.0 may be off the way DM-300's was. The hero stands still in every check, so attacks a player would step away from always land.

Made by `scripts/test/AgentCBossFight.java` (alone) and `scripts/test/AgentCWholeFight.java` (whole fight), both using `scripts/test/AgentCAnim.java` to finish animations. `-Dagentc.fix=false` turns the fix off for comparison. Raw numbers are in `build/agentC-*.tsv`.

Nothing here is changed until Onyx says so.

## Subclass and armor ability fights, 2026-11-24

`scripts/test/AgentDFightReport.java` builds a floor, puts the hero beside one standard Shattered monster and runs the game's own turns. The monster's health is raised to 100000 so it never dies, and the hero cannot die (a killing blow puts him back to full and counts as a death). Every hero class and every subclass it can pick was fought, 300 turns each, in two setups.

- Floor 12, hero level 12, no talents, against a Brute (defense 15, hits 5 to 25). Raw numbers in `build/agentD-sub12.tsv`.
- Floor 19, hero level 20, every tier 1 to 3 talent at full points, against a Ghoul (defense 20). This is a ceiling, no actual run has every talent maxed. Raw numbers in `build/agentD-sub20.tsv`.

In both the hero keeps his own starting weapon and armor at +3, with 4 or 6 extra strength. Each subclass is chosen the way Tengu's mask does it. Damage is measured with the hero's health held at 100%, 50% and 10% (monster standing still), then in a normal fight where the monster hits back, which also gives damage taken and healing per turn. The hero only swings in melee. Guns, bows, wands, spells and other active skills are not used, so classes built around them show up weak and that says nothing about them.

Shattered's 12 subclasses on the same test give 4.3 to 6.7 damage a turn on floor 12 and 6.1 to 11.0 on floor 19. They take 5.8 to 6.5 a turn on floor 12 and 12.7 to 15.1 on floor 19, and heal only from normal regeneration (0.08 a turn). Picking a Shattered subclass changes plain melee by 0.9 to 1.1 times, except the Berserker's rage (1.8 times in a fight on floor 12). Outliers are above 1.5 times the best Shattered number or below 0.6 times the worst.

| Hero and subclass | Setup | Damage a turn (Shattered best) | Taken a turn (Shattered) | Heal a turn | Note |
|---|---|---|---|---|---|
| Flandre, Destroyer | 12 | 1.6 full, 23.6 at half, 43.6 at 10% (6.7) | 6.1 (5.8 to 6.5) | 0.11 | 33 times her own class at 10% health |
| Flandre, Destroyer | 19 | 8.4 full, 60 at half, 90 at 10% (11.0) | 7.9 | 0.11 | grows with lost health, no cap |
| Flandre, Devil | 12 | 7.1 at half, 13.6 at 10%, 9.5 in a fight | 6.5 | 3.36 (0.08) | heals about 35% of what she deals |
| Flandre, Devil | 19 | 27.6 at 10%, 16.2 in a fight | 7.5 (12.7 to 15.1) | 7.33 | never died in 300 turns |
| Viking, Druid | 12 | not meaningful, see below | 0.9 (5.8 to 6.5) | 0.10 | the monster turned into an ally |
| Serenity Cleric, any | 12 | 15.7 to 17.1 (6.7) | 6.0 | 0.08 | the class itself, 2.5 times |
| Serenity Priest | 19 | 24.9 (11.0) | 6.1 | 3.85, plus 0.6 shield | Blessing of Power heals on every hit |
| Serenity Monk | 19 | 26 to 29 (11.0) | 1.3 (12.7) | 0.30 | |
| Samurai, all three | 19 | 17.9 to 19.1 (11.0) | 10.6 to 11.0 | 0.09 | 1.6 to 1.8 times |
| Re-Remixed Gnoll, any | 12 | 10.0 to 10.3 (6.7) | 8.3 to 8.8 | 0.08 | the class, 1.5 times, takes more |
| Tank, any | 12 | 7.4 to 7.8 | 2.2 to 2.3 (5.8) | 0.09 | 0.4 times the damage taken |
| Knight, any | 19 | 8.4 to 12.1 | 1.5 to 1.9 (12.7) | 0.10 | also without a subclass |
| Troll, Warsmith | 19 | 9.8 | 0.6 (12.7), Troll without subclass 5.2 | 0.10 | |
| Friar, Pious | 19 | 6.9 | 0.5, other Friars 27 | 0.10 | the other Friars take twice Shattered's |
| Rat King, King | 19 | 47.7 (11.0) | 0.0 | 0.00 | 4 times his own class |
| Hacker, any | 19 | 57 (11.0) | 0.1 | 0.06 | the target is enthralled and stops fighting |
| Aris (both Blue Archive mods) | 19 | 8 to 9 | 0.0 to 0.2 (12.7) | 0.10 | |
| DM-400, AU-400 | 19 | 12.4 in a fight, 4.3 times his class | 7.1 | | |
| Adventurer, Researcher | 19 | 13.4 to 14.4, 1.75 times his class | | | |

Low on melee, as expected from the kit: DM-400 (0.4 a turn on floor 12), Scorched Alchemist and Elementalist (0.2 to 0.5), Transformation's Archer and Re-ARranged's Archer (1 to 2.6), the Added DM (1.1), the Hacker on floor 12 (2.0) and Flandre without a subclass (1.2, her staff is weak in melee). None of these were tested with their guns or spells.

### Armor abilities

Each ability was fired once at level 20 on floor 19 with 100 charge, at five monsters of 1000 health standing around the hero, and its effects ran for 10 turns (`build/agentD-abil.tsv`). Shattered's Shockwave did 69 damage over the five for 35 charge (about 2 per charge), Elemental Blast 51, the Shadow Clone 59. Most other Shattered abilities (Endure, Nature's Power, Challenge, Ascended Form) only give a buff, so their worth was not measured.

- Dragon Knight, Deafening Roar. 3807 damage over the five, 109 per charge, 50 times Shockwave. It gives every visible non boss a bleed worth 2/7 of its current health, which then takes about three quarters of that health over 10 turns. Minibosses are not left out. On a normal Ghoul it would still do most of the Ghoul's health.
- DM-400, Discharge Gas, 328 damage (9 per charge) and Elemental PD's Purity, 291 (8 per charge). Four times Shockwave.
- Flandre, Scarlet Night, 155 damage and heals her 29.
- Zealot, Calling Beyond, 137 to 160 for 60 charge.
- About 90 ability and target pairs showed no charge used and no damage. Nearly all of these wait for a menu, a second click, a wand or an animation the test cannot give, so they stay a code read.

### The code read claims

| Claim | Result |
|---|---|
| Flandre's Destroyer adds lost health to every hit with no cap | Confirmed. 1.6 a turn at full health, 43.6 at 10% on floor 12 and 90 on floor 19, against Shattered's best of 6.7 and 11. |
| Flandre's Devil is lifesteal on every hit | Confirmed. 3.4 healing a turn on floor 12 and 7.3 on floor 19, about 35% of her damage. Shattered heroes heal 0.08 a turn in the same fight. |
| Hoshino's Chase kills a boss at 25% in one dash | Partly. It set Goo's health to 0 and Goo died. DM-300 came out at 200 of 300, the Dwarf King at 50 and Tengu at 0 but still alive, because their own phase changes catch the kill. At 30% nothing died. Ordinary monsters die as the code says. It reaches 2 cells, plus 1 per talent point. |
| Yuzu's Cabinet costs no charge | Confirmed. Five uses in a row from 40 charge, the time stasis went on all five times and the charge stayed at 40. The armor only checks that 35 charge is there. |
| Yog Ray, 1 to 5 rays of 40 to 80 every 20 turns | Confirmed, but each monster is hit only once. One target takes 50, 54 or 59 per ray burst at 1, 2 or 3 points. A crowd of 7 took 151, 264 and 345. It fires from a wand zap, at most every 20 turns, so it is about 3 damage a turn on one target. |
| Wolfish Gaze never misses at +2 | Confirmed. 100% hits even against defense 200, where a plain hero hits 4%. At +1 it is 90% against a Brute (plain 63%) and 64% against defense 60 (plain 18%). |
| Pump Attack is about +40% melee | Measured +62% with the monster still and +32% in a fight, so about +40% to +60%. |
| King Protect at +2 turns every hit into delayed damage | Confirmed in the code, but it only delays. Damage taken over 400 turns went from 6.5 to 5.8 a turn (11% less) at +1 and +2. Weaker than the code read suggested. |

### Other things the fights showed

- The 11 Re Blue Archive students all fight with a mage's staff. This confirms the missing `break` in `HeroClass.initHero` from the hero classes section.
- Viking's Druid turns the target into an ally on 8% of hits, for good, with no item or charge. That is the wand of corruption on every hit. Its damage number in the table is the corruption drain on the 100000 health test monster and means nothing. On floor 19 the corrupted Ghoul crashed the test when it died (`die` animation missing), which looks like a test limit only.
- Every class had 75 health at level 12 and 115 at level 20 here, including the Conjurer and the Slime Girl, whose start of run health is different. Worth checking in the game whether their own health per level survives a level up.

### What stayed a code read

Ranged weapons, guns, wands, spells, summons and every active skill of a subclass (Gladiator finishers, Warlock soul marks, Sniper shots, Champion's two weapons). Buff abilities with no direct damage. Talents were tested only as all maxed together, except the five checked one by one above. Invincible Meal, Hero Name, Kill Spree, Sea of People, Bloodthirsty Berserk, Abacus, Troll Skin, Pact of Knot and Lullaby were not fought.

Nothing here is changed until Onyx says so.

## Hero health per level, 2026-12-21

A headless check started each hero, levelled him to 12 and 20 through the game's own level up, then saved and reloaded him.

| Hero | Level 1 | Level 12 | After a reload | Level 20 |
|---|---|---|---|---|
| Warrior (Shattered's rule) | 20 | 75 | 75 | 115 |
| Conjurer | 13 | 46 | 46 | 70 |
| Slime Girl | 20, now 25 | 91 | 91 | 139 |
| DM-400 | 15 | 70 | 70 | 110 |

- Both classes keep their own health per level through level ups and reloads. The "usual 75 at level 12" in the subclass fights was a misreading, the raw file (`build/agentD-sub12.tsv`) has 46 for the Conjurer and 91 for the Slime Girl.
- Bug fixed. The Slime Girl started a run with 20 health instead of her 25, because her start never worked out her health (the DM-400's does). She only got her own numbers at the first level up. `initSlimeGirl` in `HeroClass.java` now does it at the start.

## Tengu's second half, Code.E and Yog-Dzewa, 2026-12-21

Every Tengu leaves for his arena at half health. The whole fight check (`scripts/test/AgentCWholeFight.java`) now runs the floor's own `progress()` step when he leaves, which in the game happens once the hero walks the maze or reaches the arena, puts the hero back beside him and keeps fighting. The second half columns at the end of each FIGHT line give when it started, the damage, the turns and the damage a turn. Each Tengu fight ran 4 seeds with `-Dboss.focus=true`, so the hero hits Tengu whenever he can be hurt instead of the nearest helper. Raw numbers are in `build/agentC-whole-tengu-both-halves.tsv`, `build/agentC-whole-newtengu-ritual*.tsv`, `build/agentC-whole-d25-rerun.tsv` and `build/agentC-alone-d25-codee.tsv`.

| Boss | Mod | Whole fight, turns | Whole fight damage | Second half, a turn | Times Shattered's second half | Biggest hit |
|---|---|---|---|---|---|---|
| Tengu (yardstick) | Shattered | 20 to 21 | 118 to 164, 6.7 a turn | 7.5 (6.6 to 8.6) | 1.0 | 22 to 29 |
| Tengu on Cursed's prison | Cursed | 20 to 21 | 93 to 99, 4.7 a turn | 2.5 | 0.35 | 18 to 28 |
| Old Tengu | Combusted | 12 to 13 | 23 to 44, 2.4 a turn | 2.9 | 0.4 | 13 to 17 |
| Old Tengu | Abyssalnite | 12 to 13 | 7 to 51, 2.3 a turn | 2.7 | 0.35 | 7 to 19 |
| Cursed Tengu | Cursed | 25 to 26 | 49 to 74, 2.5 a turn | 2.75 | 0.35 | 26 to 27 |
| New Tengu, hearts laid after 20 turns | Abyssalnite | 29 to 30 | 215 to 405, 10.7 a turn | 13.3 (8.5 to 17.1) | 1.8 | 21 to 34 |
| New Tengu, hearts laid after 40 turns | Abyssalnite | 49 to 51 | 337 to 611, 9.9 a turn | 11.1 (7.1 to 13.7) | 1.5 | 22 to 38 |

| Boss | Alone, a turn | Whole fight, a turn | Beaten | Biggest hit | Health |
|---|---|---|---|---|---|
| Yog-Dzewa (Shattered, rerun with the animation fix) | 8.4 | 19.1 (17.3 to 21.6), was 20.0 | no, 300 turns | 35 to 44 | 1000 |
| Code.E (Abyssalnite) | 3.9 | 0 to 2.8 | in 24 turns | 41 alone, 68 in a fight | 500 |

### Findings

1. Old Tengu and Cursed Tengu stay soft in their second half too, about a third of Shattered's Tengu. Their whole fights cost 0.2 (Old) and 0.45 (Cursed) of Shattered's. Part of it is the double cost per throw from the animated attacks section (finding 2 there). Changed later on 2026-12-21, see "Bosses and hero skills" at the top.
2. New Tengu cannot be hurt in his arena until the hero lays four mystery hearts around the ritual cell (`items/quest/MysteryHeart.java`). Until then the arena spawns a floor monster every three steps anyone takes, up to 16 at once (`NewPrisonBossLevel.occupyCell`, the same in Abyssalnite's own code). Once the hearts are down he is paralysed, doomed and poisoned and falls in about two turns. The test lays the hearts after 20 or 40 turns (`-Dboss.ritual=N`). His second half then costs 1.5 to 1.8 times Shattered's Tengu a turn and the whole fight 2.3 to 3.6 times, almost all from the spawned guards, DM-100s and skeletons. Without the hearts the fight never ends (14 to 21 a turn for 290 turns). He is boss crawl and sandbox only, so this is left for Onyx. Changed later on 2026-12-21, see "Bosses and hero skills" at the top.
3. Yog-Dzewa's whole fight was not a test artifact the way DM-300's was. With the animation fix it is 19.1 a turn against 20.0 before, still not beaten in 300 turns. The Transformation and Abyssalnite copies of the Halls fight measure the same (16.3 to 21.9).
4. Code.E is far below Yog-Dzewa. Alone he does 3.9 a turn (0.45 times Yog-Dzewa's 8.4). In a whole fight he teleports at least 8 cells away for every 100 health he loses, so the stand in hero, who can hit from anywhere, beat him in 24 turns while taking almost nothing. A player has to walk to him each time while his cursed zaps land, so the game fight is longer than this, but he has no fists or larvae and heals only 2 a turn. He is boss crawl and sandbox only, so this is a finding for Onyx, not a change. Changed later on 2026-12-21, see "Bosses and hero skills" at the top.
5. Old Tengu's and Cursed Tengu's `isAlive` is "still on the floor", so the earlier check counted their half health exit as a win. Those first half figures (6 and 13 turns) were the whole of what was measured, which matches the "first half only" note in the animated attacks table.

The hero stands still in every check, so attacks a player would step away from always land.

## Hero skills and talents the melee test could not use, 2026-12-21

`scripts/test/AgentESkillReport.java` (run as `AgentDFightReport skill`) uses the same two setups as the subclass fights. Each hero turn it first tries one skill. That is an item action from the starting kit (wand zap, bow shot, throw, gun, weapon ability), a Gladiator finisher, a Monk ability or a Cleric spell. If the skill spends no time, the hero swings in melee instead. Targeting prompts are answered with the monster's cell, and animations and missiles are run to the end so their hits land. Variants marked "+act" also press the action button first, which is how Sniper shots and the Sword Aura work. The rest of the kit's weapons and wands are at +3 like the main weapon. Ranged skills fight from three cells away, melee skills from beside the monster. The monster has 100000 health and stands still, and each variant runs 100 turns. Thrown weapons that land on the floor go back in the pack for free, and the Monk starts with one full energy bar because the monster never dies. The same 100 turns vary by about 1 a turn from run to run. Raw numbers are in `build/agentE-skill12.tsv` and `build/agentE-skill19.tsv`.

Shattered's yardsticks (best skill damage a turn, the subclass's plain melee in brackets)

| Hero | Floor 12 | Floor 19 |
|---|---|---|
| Warrior, Gladiator finisher Fury | 8.6 (5.6) | 10.5 (8.3) |
| Mage, Battlemage staff zap | 6.8 (4.4) | 11.6 (6.8) |
| Rogue, best of thrown knives and cloak | 6.1 (5.0) | 7.8 (7.5) |
| Huntress, Sniper with the spirit bow | 7.4 (5.5) | 11.2 (10.1) |
| Duelist, Rapier lunge or Monk Flurry | 6.2 (4.8) | 9.1 (7.0) |
| Cleric, Paladin with Holy Weapon | 10.5 (5.6) | 11.3 (8.0) |

So Shattered's best skill damage is 6.1 to 10.5 a turn on floor 12 and 7.8 to 11.6 on floor 19. As before, an outlier is above 1.5 times the top figure (15.8 and 17.4) or below 0.6 times the lowest (3.7 and 4.7).

Ported heroes outside that range (best variant)

| Hero and subclass | Floor 12 | Floor 19 | What does it |
|---|---|---|---|
| Samurai, Slasher | 7.7 (melee 10.1) | 141 before the fix, 19.0 after (melee 18.3) | Sword Aura from the action button, see fixes |
| Rat King, King | 8.2 | 161 (melee 71.4) | Re-ARranged's machete slash from his all classes kit |
| Re Blue Archive Mika, all subclasses | 14.2 (melee 13.1 to 14.7) | 43.5 (melee 29 to 36) | her SMG in melee plus the Scrunchie |
| Heretic, Blood Knight | 10.8 | 33.7 (melee 6.8) | Bone Blade's curse action |
| Friar, Pious | 13.7 (melee 3.9) | 28.8 (melee 6.6) | Ritual Dagger attack, only Pious gets it |
| Adventurer, Researcher | 10.5 | 23.1 (melee 14.5) | Machete slash |
| Echo Adventurer, Allrounder | 9.6 | 20.2 (melee 7.6) | throwing stone with the action button |
| Blue Archive Aris | 6.9 | 17.0 | Super Nova shot |
| Blue Archive Hoshino | 9.1 | 16.6 | shotgun |
| Archer, Juggler | 7.3 | 16.1 | pocket knife slash |
| Re Blue Archive Aris, Battery Charge | 6.2 | 7002, an artifact of instant kills | 43 Super Nova shots in 100 turns, 7 of them killed the 100000 health monster outright |
| Gunner, Outlaw | 8.9 | 1009, an artifact of one instant kill | Headshot |
| Hacker, any | 2.0 to 4.0 | thousands, an artifact of conversions | the monster turned ally 13 to 25 times in 100 turns |

Low even with their own skill (floor 12 and floor 19). Apprentice's Spell Hand 1.1 and 3.5, below its own melee. Flandre's staff 1.7 and 5.9. Princess's Rune String 1.8 and 4.4. Artificer's gun 2.6 and 4.0. Conjurer's summon 6.4 and 4.5, one ally. Medic's Gamma Ray gun 4.0 and 9.0. Re Blue Archive Yuzu, Nonomi, Shiroko and Noa have guns that do less than their melee on floor 12 (1.7 to 3.8). The Scorched Alchemist's pistol showed 0 in 84 shots. That is most likely a test limit, because the bullet's smoke effect needs the screen before the shot lands. The Added DM, Engineer, Elf, Necromancer, Troll, Necro Hero and Freeman showed no usable damage skill in their kit.

### Findings

- Samurai Slasher. Every hit the Sword Aura lands also charged the aura (`RearrangedTalents.java:576`). With Mind Focusing it stores twice the damage, and Energy Saving and Energy Collect cut the cost, so the aura refilled itself and fired its full 150 every turn. That gave 141 a turn on floor 19, 12 times Shattered's best. Re-ARranged's own source does the same, so it was ported faithfully. Fixed, see below. Without talents it stays below melee.
- Re Blue Archive Aris. Talent RBA_ARIS_T2_4 gives each Super Nova beam a 5% per point chance to deal at least the target's whole health (`RBASuperNova.java:233`). There is no boss or miniboss check, the same problem as Hoshino's Chase. Battery Charge's action button made 43 shots in 100 turns, and 7 killed the test monster outright. Not changed. Changed later on 2026-12-21, see "Bosses and hero skills" at the top.
- Gunner Outlaw. Headshot kills a non boss outright on 1% of bullets per point (`RearrangedHero.java:397`). It skips bosses, and on a normal monster it only means an early kill now and then.
- Hacker. On floor 19 with talents, hits and hacks turn the monster into an ally every 4 to 8 turns. On floor 12 without talents it never did. This matches the earlier note that the target is enthralled.
- Re Blue Archive Mika. With her own kit (see fixes) she deals 13 to 15 a turn in melee on floor 12 (Shattered's best melee 6.7) and 29 to 36 on floor 19 (Shattered 11.0). She is now the strongest melee class in the game after the Rat King. Changed later on 2026-12-21, see "Bosses and hero skills" at the top.
- Friar Pious, Heretic Blood Knight, Researcher and the Rat King's machete are 1.3 to 14 times Shattered's best on floor 19. They are recorded for Onyx, not changed. Changed later on 2026-12-21, see "Bosses and hero skills" at the top.
- Gladiator finishers measured for the first time. Using Fury whenever it is ready gives 8.6 on floor 12 and 10.5 on floor 19, against 5.6 and 8.3 melee. Spamming Clobber does almost nothing (0.2), because it knocks the monster away.
- Spells. Holy Weapon is the Cleric's best on both floors. Smite does about 18 per cast, but its charge cost limits it to a few casts per 100 turns.

### Armor abilities, second try

The ability test now answers second clicks and runs hero animations to the end (`build/agentE-abil.tsv`). Only one more pair did anything, Medic's Gamma Ray, so the old 93 empty pairs were not mainly a test limit. 44 of them aim at an empty cell and do nothing by design. The other 49 need something the setup lacks. Wild Magic needs wands. Phase Shift and Materialize need a visible ally. Sapper, Wire Hook and Great Throwing Weapon need an adjacent target or tile. Trap Duplicate needs a trap, and Hoshino's shield skills need the shield deployed. Warp Beacon, Feint, Blink, Trinity and Power of Many move the hero or open a menu. With the students' own kits (fix below) Shiroko's Penetration Shot now hits (28 for 35 charge) and her Weakening Grenade does 136 for 35 charge (3.9 a charge, about twice Shockwave). Miyu's HP Bullet and Anti-Material Rifle take charge but did no damage within 10 turns.

### The nine talents (`build/agentE-talents.tsv`)

| Talent | Measured |
|---|---|
| Invincible Meal | 2, 3, 4 invulnerable turns per meal at +1, +2, +3, for exactly 100 meals, then nothing |
| Hero Name | from 10% health, a level up healed 20, 35, 50 of 80 at +1 to +3 (no talent 5) |
| Kill Spree | killing a floor 19 Ghoul (45 health) healed 2, 4, 5 at 0, +1, +2. About 2 to 3 health per normal kill, like Shattered's meal talents, so weaker than the code read suggested |
| Sea of People | speed 1.30, 1.90, 2.50 with 1, 3, 5 enemies in view at +1, and 1.45, 2.35, 3.25 at +2. No cap, confirmed |
| Bloodthirsty Berserk | while raging, +3 healed 152 over 20 swings that dealt 289, half the damage as the code says. It needs rage started from the action button, so the plain fight showed nothing (heal 0.09 a turn either way) |
| Abacus | +3 gave 1.37 shield a turn on floor 12 and 1.36 on floor 19. Deaths in 400 turns fell from 31 to 25 on floor 12 and from 51 to 45 on floor 19 |
| Troll Skin | the Troll took 4.6 a turn against the Warrior's 5.9 on floor 12 and 9.6 against 14.8 on floor 19, getting 0.3 to 0.4 shield a turn. Most of the cut comes from his armor bonus, and the shield does not pile up in practice |
| Pact of Knot | at +3, with two summons out, the first killing blow left the hero at 1 health and one summon died in his place. A second right after was not stopped, and 101 turns later it worked again. Confirmed |
| Lullaby | of 200 monsters spawned over time, 72, 119, 200 were asleep at +1, +2, +3. Confirmed. The Incubus did 9.1 a swing to a sleeper and 7.3 awake (1.25 times), while a Warrior went from 8.6 to 12.7 (1.48 times) from sure hits alone. Her 130% sleeper bonus did not show, and that is unexplained |

### Fixes

- Re Blue Archive students' kit. `HeroClass.initHero` had no `break` after `RBAHeroes.init` or after `DerangedKing.init` (two lines added). Before, all 11 students got the Rat King's whole kit with a mage's staff as their weapon. After, each gets her own weapon and gun, so their gun abilities now work. Their numbers in this section are from after the fix. The Rat King was not affected, since `XunHeroes.init` does nothing for him.
- Samurai Slasher's Sword Aura. Hits from the aura no longer charge the aura (`RearrangedTalents.java:576`). Floor 19 with talents went from 141 to 19.0 a turn (melee 18.3), at the top of where the Samurai already sits. Floor 12 without talents is unchanged. The before numbers are in `build/agentE-slasher-before.tsv`.
- `AttackIndicator.target` and `updateState` now return when there is no indicator. This only matters headless, where every finisher, lunge and Monk ability crashed before its hit landed. No effect in the game.

### Still a code read

Skills that pick from a menu (Holy Tome's cast window, Monk energy across kills, Trinity, Power of Many). Summons over a long fight (only the Conjurer's one ally showed). The Scorched Alchemist's pistol. Miyu's two snipes. Thrown weapons stuck in the monster were not picked back up, so Rogue and Duelist throws ran out after 3 to 5 uses. Every number is against a monster that never moves or dies, so kill effects (Headshot, Super Nova, Hacker) show up as artifacts and are reported as counts.

## Still to check

Kept up to date after every balance step.

Nothing measurable is left from the 2026-11-24 list. What stays a code read is listed under each section above (menus, long summon fights, the Scorched Alchemist's pistol, Miyu's snipes). The Aris Super Nova and Hoshino Chase boss kills, New Tengu's endless spawns, the soft Old and Cursed Tengu, Code.E, Mika, the Friar and the Heretic were fixed on 2026-12-21 (see "Bosses and hero skills" at the top). Still open for Onyx are the Rat King's floor 19 number, which needs a test that gives him a player's 8 tier 3 points, and the Echo Adventurer's Allrounder, just above the top edge.
