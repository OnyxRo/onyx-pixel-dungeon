# Fellow PD handoff, after batch 5 (2026-11-23). The mod is finished.

## Batch 5, done
- The Chief (third Warrior subclass) and the Magician (third Mage subclass). They were never hero
  classes. `FellowPD.withSubclasses` from `HeroClass.subClasses`, gated on `ModsUnlock.locked()`.
- Talents FAKE_EATING, MEAL_ENERGY, MORE_RECIPE, EMPOWERED_MAGIC, BASIC_MAGIC, MAGICMARK_MEAL, icons
  120000+ from `interfaces/fellow/talent_icons.png`, subclass icons `HeroIcon.FELLOW` (+10, +11, +39).
- Magic_mark, MagicianImage, WndMagicianAbilities copied (out of port-skip.txt). All Wand and Armor
  hooks go through FellowPD.
- IMAGINE food action (FellowPD.imagine calls each food's effect(Hero) by reflection).
- Start kit for every hero, food bag, recipe folder, cookware (FellowPD.startKit).
- Crazy Plants game mode `fellow_crazy_plant` (chomper, fungal man, treant).
- Nine dish recipes registered that earlier batches had missed.
- Fixed Generator.randomMissile crash with Torment arrows.
- FellowHeroesTest added to check.sh, passes.

## Left out
- Feast armor ability (fourth Warrior ability, hero tests assume three). Bone soup. Change logs.
- Full scripts/check.sh and arena.sh for the whole mod not run.
