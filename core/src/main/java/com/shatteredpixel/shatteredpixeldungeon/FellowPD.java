package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.items.Cookware;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROBerryCake;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROBlackPudding;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROCookit;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROGlandcandy;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROGoldenPudding;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROHoneyMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROJuice;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROLarva;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROMandrake_liquor;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROMushroomSoup;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROScorpioTempura;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROTempura;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Magic_mark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.FoodBag;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.RecipeFolder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Fellow PD's shop stock. Every shop sells a cookware, and each shop sells the recipe books
//the mod gave it (ShopRoom.generaRecipe in the mod). The mod's first shop also offered one
//book tied to a hero class, here it is one of the three class books that are ported.
public class FellowPD {

	public static ArrayList<Item> shopItems(int depth){
		ArrayList<Item> items = new ArrayList<>();
		if (ModsUnlock.locked()) return items;

		items.add(new Cookware());
		switch (depth){
			case 6:
				items.add(new ROGoldenPudding());
				items.add(new ROBlackPudding());
				items.add(new ROLarva());
				break;
			case 16:
				items.add(new ROCookit());
				items.add(new ROMushroomSoup());
				break;
			case 20: case 21:
				items.add(new ROScorpioTempura());
				items.add(new ROBerryCake());
				break;
			case 11: default:
				switch (Random.Int(3)){
					case 0: items.add(new ROHoneyMeat()); break;
					case 1: items.add(new ROJuice()); break;
					default: items.add(new ROTempura()); break;
				}
				items.add(new ROGlandcandy());
				items.add(new ROMandrake_liquor());
				break;
		}
		return items;
	}

	//Fellow PD's one challenge, Crazy Plants. Every challenge bit is taken, so it is a game mode.
	//Its chomper reaches and sees two tiles, its fungal man runs twice as fast and its treant
	//throws its vines.
	public static final String CRAZY_PLANT = "fellow_crazy_plant";

	public static void register(){
		GameModes.register(CRAZY_PLANT, "Fellow Pixel Dungeon", 1, null);
	}

	public static boolean crazyPlant(){
		return !ModsUnlock.locked() && GameModes.on(CRAZY_PLANT);
	}

	//the heroes. The Chief is the Warrior's third subclass and the Magician the Mage's, both from
	//Fellow PD. Offered beside the other mods' extra subclasses once the mods are unlocked.
	public static HeroSubClass[] withSubclasses(HeroClass cls, HeroSubClass[] subs){
		if (ModsUnlock.locked() || subs.length < 2) return subs;
		HeroSubClass add;
		if (cls == HeroClass.WARRIOR) add = HeroSubClass.CHIEF;
		else if (cls == HeroClass.MAGE) add = HeroSubClass.MAGICIAN;
		else return subs;
		for (HeroSubClass s : subs) if (s == add) return subs;
		HeroSubClass[] out = java.util.Arrays.copyOf(subs, subs.length + 1);
		out[subs.length] = add;
		return out;
	}

	//the mod gave every hero its food bag, recipe folder and one cookware at the start
	public static void startKit(){
		if (ModsUnlock.locked()) return;
		new FoodBag().collect();
		Dungeon.LimitedDrops.FELLOW_FOOD_BAG.drop();
		new RecipeFolder().collect();
		new Cookware().collect();
	}

	public static boolean chief(){
		return !ModsUnlock.locked() && Dungeon.hero != null && Dungeon.hero.subClass == HeroSubClass.CHIEF;
	}

	//the Chief gets a monster's whole food chance, every other hero a twentieth
	public static float foodChanceFactor(){
		return chief() ? 1f : 0.05f;
	}

	//More Recipes opens two recipes at +1, one at +2 and two at +3
	public static boolean moreRecipe(int points){
		return !ModsUnlock.locked() && Dungeon.hero != null && Dungeon.hero.pointsInTalent(Talent.MORE_RECIPE) >= points;
	}

	//Imagined Meal. The share of a food's satiety that imagining it costs, 80, 70 or 60 percent
	public static float imagineCost(){
		int pts = Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.FAKE_EATING);
		return (9f - pts) / 10f;
	}

	public static boolean canImagine(Hero hero, Food food){
		return !ModsUnlock.locked() && hero != null && food.canFakeEat && hero.hasTalent(Talent.FAKE_EATING);
	}

	//the food stays in the pack. The hero pays part of its satiety and gets its special effect,
	//which each of the mod's foods keeps in a method named effect(Hero)
	public static void imagine(Hero hero, Food food){
		float foodVal = food.energy;
		if (Dungeon.isChallenged(Challenges.NO_FOOD)) foodVal /= 3f;
		foodVal *= imagineCost();
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null) hunger.affectHunger(-foodVal);
		try {
			java.lang.reflect.Method m = food.getClass().getMethod("effect", Hero.class);
			m.invoke(food, hero);
		} catch (Exception e) {
			//a food with no effect method has nothing to imagine
		}
	}

	//the Magician's hooks in Wand and Armor
	public static int wandBonus(Char target){
		if (ModsUnlock.locked() || target == null) return 0;
		Magic_mark.MagicianAbility.Wand_Empower.WandEmpowerBuff b = target.buff(Magic_mark.MagicianAbility.Wand_Empower.WandEmpowerBuff.class);
		return b == null ? 0 : b.getLevel();
	}

	public static void useWandEmpower(Char user){
		if (ModsUnlock.locked() || user == null) return;
		Magic_mark.MagicianAbility.Wand_Empower.WandEmpowerBuff b = user.buff(Magic_mark.MagicianAbility.Wand_Empower.WandEmpowerBuff.class);
		if (b != null) b.use();
	}

	public static void onZap(Char user, int wandLevel){
		if (ModsUnlock.locked() || user != Dungeon.hero || Dungeon.hero.subClass != HeroSubClass.MAGICIAN) return;
		Buff.affect(Dungeon.hero, Magic_mark.class).gainmark(1 + Math.min(1, 0.1f*Dungeon.hero.pointsInTalent(Talent.BASIC_MAGIC)*wandLevel));
	}

	public static float zapTime(Char user, float time){
		if (ModsUnlock.locked() || user == null) return time;
		Magic_mark.MagicianAbility.Quick_Zap.QuickZapBuff b = user.buff(Magic_mark.MagicianAbility.Quick_Zap.QuickZapBuff.class);
		if (b == null) return time;
		b.used();
		return 0;
	}

	public static int armorBonus(Hero hero){
		if (ModsUnlock.locked() || hero == null) return 0;
		return hero.buff(Magic_mark.MagicianAbility.MagicArmor.MagicArmorBuff.class) != null ? 3 : 0;
	}
}
