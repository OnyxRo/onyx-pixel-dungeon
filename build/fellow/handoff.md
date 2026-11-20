# Fellow PD handoff, after batch 3 (2026-11-19)

Read PORTING.md's Fellow section and `build/mod-report-fellow.md` (rerun mod-report if missing).

## Batch 3, done

Sixteen classes, all in `items/food/` and `items/recipes/`.

- Raw parts. CrabClaw, ScorpioTail, Gland, ElementalCore, Larva (Larva came along as a dependency
  of Cooked_larva).
- Dishes. BlackPudding, Sorbet, ScorpioTempura, ToastBat, Cooked_larva, Glandcandy, EyeCake.
- Books. ROBlackPudding, ROScorpioTempura, ROLarva, ROGlandcandy.
- English written from the `_zh` bundle (`build/fellow/en.txt`). The RO* books need no strings of
  their own, `RecipeBook.name()` builds them from the dish, so their placeholder lines were deleted.
- New ItemSpriteSheet constants. BLACK_PUDDING, COOKED_LARVA, ELEMENTALCORE, EYE_CKAE, GLAND,
  GLANDCANDY, SCORPIOTAIL, SCORPIOTEMPURA, SORBET, TOASTBAT, LARVA, FELLOW_CRABCLAW.

## Fixes made by hand

- `Talent.MORE_RECIPE` gates (EyeCake, Sorbet, ToastBat recipes) and `Talent.FAKE_EATING`
  (BlackPudding) belong to the unported chief. The clauses were dropped.
- CrabClaw called the mod's `Food.effect(Hero)`, which is empty in the mod. Call removed.
- `CRABCLAW` was already Xun's PD's constant, so port-item silently used Xun's picture.
  Copied Fellow's as `FELLOW_CRABCLAW`. port-item.py now warns about this case.

## Left for batch 4 (about 20 items)

MandrakeRoot, Mandrake_liquor, ROMandrake_liquor, PotionOfMandrake, MagicHeart, Hulu, ROBerryCake,
RingOfSkill, FoodBag, GooStylus. `Cookware` is shim tier, it needs `AlchemyScene.assignCookware`.
Check MandrakeRoot against Deep PD's Mandrake before porting (batch 1 dropped the mod's Mandrake mob).

Then the drops. In the mod, Shattered's Crab, Scorpio, Spinner, Elemental and Swarm drop the raw
parts (see `actors/mobs/*.java` in the mod). Nothing drops them here yet. Any drop hook inside
Shattered's own mobs needs a `ModsUnlock.locked()` gate.

Never port: its two hero classes (chief, magician) and its CHAMPION_ENEMIES challenge.
