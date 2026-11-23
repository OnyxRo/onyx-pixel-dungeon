# Fellow PD handoff, after batch 4 (2026-11-23, commit 4796bcc2)

Read PORTING.md's Fellow section first (search "Batch 4").

## Batch 4, done

All the mod's items are ported now.

- MandrakeRoot, Mandrake_liquor, ROMandrake_liquor, PotionOfMandrake, MagicHeart, Hulu (a waterskin
  that refills itself), ROBerryCake, RingOfSkill, FoodBag, GooStylus, Cookware. English from `_zh`.
- Drops. Crab, Scorpio, Spinner, Elemental, Swarm, Warlock (Shattered) and Mandrake (Deep PD) set
  `food` in their initializers behind `ModsUnlock.locked()`.
- `FellowPD.shopItems(depth)` puts a cookware and the mod's recipe books in shops. `ShopRoom.ChooseBag`
  can offer the food bag (`LimitedDrops.FELLOW_FOOD_BAG`).
- `AlchemyScene.assignCookware`. A cookware is used up per brew, cleared by clearToolkit and assignToolkit.
- Recipes added. GooStylus, Cookware, Mandrake_liquor, MandrakeRoot.MandrakeToPotion.

## Simplified on purpose

- RingOfSkill only speeds weapon ability charge. The mod also raised ability levels through 61 edits
  (`abilityLvl()`), not ported. The ring text only promises the charge speed.
- The mod's start kit (food bag, recipe folder, cookware for every hero) is not ported. The recipe
  folder is still not obtainable anywhere. A gated shop entry for it would be a small follow up.
- Hulu was test only in the mod. It is in the catalog and sandbox only.
- The food bag shows the backpack icon in the inventory tabs, like the other mods' bags.

## Left

- Its two hero classes, the chief and the magician, with `Feast`, `Magic_mark`, `MagicianImage`,
  `WndMagicianAbilities` (all in `port-skip.txt`), plus the talents `MORE_RECIPE` and `FAKE_EATING`
  that earlier batches dropped from recipes. A hero class is a long list of touchpoints, search
  lessons.md for "hero class".
- Its CHAMPION_ENEMIES challenge.
- Its change log screens stay out.
- `check.sh --new` was stopped by low memory after WorldShuffleTest passed (150 seeds, 0 failures).
  Rerun it. The first run failed every run start because the 14th ring had no gem, fixed with jet.
- The full `scripts/check.sh` run for the whole mod has not been done yet. arena.sh not run.
