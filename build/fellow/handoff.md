# Fellow PD handoff, after batch 2 (2026-11-16)

Batch 1 left no handoff file, so batch 2 rebuilt the picture from PORTING.md's Fellow section and
`build/mod-report-fellow.md` in the main checkout. Read those two, not a transcript.

## Batch 2, done

Fifteen classes, the recipe book system and the first six dishes.

- `items/recipes/` RecipeBook (abstract), RecipeFolder, ROCookit, ROHoneyMeat, ROTempura,
  ROMushroomSoup, ROJuice, ROGoldenPudding.
- `items/food/` Cookit, HoneyMeat, Tempura, MushroomSoup, Juice, GoldenPudding.
- `items/SlimeBlob.java`, and `Honeypot.HalfPot` added as an inner class of our own Honeypot with
  its splitting recipe.
- Recipes registered in `items/Recipe.java` (one, two and three ingredient arrays). `findRecipes`
  already strips non Shattered recipes while locked, so no extra ModsUnlock gate is needed.
- English written by hand from the `_zh` bundle with `scripts/mod-lang-strings.py`. No placeholder
  text is left for anything in this batch.

New ItemSpriteSheet constants: COOKIT, FOLDER, Honey_MEAT, JUICE, MUSHROOMSOUP, TEMPURA,
GOLDEN_PUDDING, SLIMEBLOB, HALFPOT.

## Traps found, worth knowing

- `port-item.py` silently drops a class whose name clashes case insensitively with one we already
  have. `Icecream` hit Shittened PD's `IceCream` on Windows. The log line is "could not port".
- The mod's food overrides `effect(Hero)`, which our Food does not have. The drift fixer adds the
  `satisfy` override but leaves `@Override` on `effect`, so every food needs that one annotation
  removed by hand.
- Its recipes gate on `HeroSubClass.CHIEF`. The chief is not ported, so drop that clause.
- `Honeypot.HalfPot` is a Fellow addition, not Shattered's `ShatteredPot`.

## Left for batch 3 (about 35 items)

Rest of the cooking chain: BlackPudding, Sorbet, ScorpioTail, ScorpioTempura, ToastBat,
Cooked_larva, Glandcandy, Gland, EyeCake, MandrakeRoot, Mandrake_liquor, PotionOfMandrake,
MagicHeart, ElementalCore, CrabClaw, Hulu, plus their recipe books (ROBlackPudding, ROGlandcandy,
ROIcecream is skipped, ROLarva, ROMandrake_liquor, ROScorpioTempura, ROTempura done, ROBerryCake).
Then RingOfSkill, FoodBag, GooStylus. `Cookware` is shim tier, it needs
`AlchemyScene.assignCookware`.

In `scripts/port-skip.txt`, scoped to `fellow`: Feast, Magic_mark, MagicianImage,
WndMagicianAbilities, Icecream, ROIcecream, ROSmallRation.

Never port: its two hero classes (chief, magician) and its CHAMPION_ENEMIES challenge.
Nothing spawns Fellow's monsters in a normal run yet, they are bestiary and sandbox only.
