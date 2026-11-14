package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ExperienceBelt;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPlasma;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AdamantineBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ChlorateEruption;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.DoubleDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.DoubleShortswords;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Electroglaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ExactBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.FightingKnifes;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.GalacticSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Interhammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.JjanGo;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Katars;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.NinjaSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.OldBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.PrinceCrossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SimpleCrossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.TormentBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WoodenBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.CobaltScytle;
import com.watabou.utils.Random;

//Torment PD's loot. The bows and the katars join the weapon tiers the mod put them in. Its tier 6 weapons
//join our tier 6 list (boss rewards and the uptier spell), and so do the five tier 7 weapons the mod made but
//never dropped. The wand of plasma joins the wand deck, the experience belt the artifact deck.
//The composite armor stays out of loot, as in the mod (its weight there was 0).
public class TormentLoot {

	public static void apply(){
		CommunityLoot.add(Category.WEP_T1, new Class<?>[]{ OldBow.class }, new float[]{ 1 });
		CommunityLoot.add(Category.WEP_T2, new Class<?>[]{ WoodenBow.class }, new float[]{ 1 });
		CommunityLoot.add(Category.WEP_T3, new Class<?>[]{ ExactBow.class }, new float[]{ 1 });
		CommunityLoot.add(Category.WEP_T4, new Class<?>[]{ SimpleCrossbow.class, Katars.class }, new float[]{ 1, 1 });
		CommunityLoot.add(Category.WEP_T5, new Class<?>[]{ PrinceCrossbow.class }, new float[]{ 1 });
		CommunityLoot.add(Category.WEP_T6, new Class<?>[]{
				NinjaSword.class, DoubleDagger.class, FightingKnifes.class, JjanGo.class, AdamantineBow.class,
				GalacticSword.class, DoubleShortswords.class, Electroglaive.class, Interhammer.class, ChlorateEruption.class },
				new float[]{ 2, 2, 2, 2, 2, 1, 1, 1, 1, 1 });
		CommunityLoot.add(Category.MIS_T5, new Class<?>[]{ CobaltScytle.class }, new float[]{ 1 });
		CommunityLoot.add(Category.WAND, new Class<?>[]{ WandOfPlasma.class }, new float[]{ 3 });
		CommunityLoot.add(Category.ARTIFACT, new Class<?>[]{ ExperienceBelt.class }, new float[]{ 1 });
	}

	//called from Generator before a category is rolled. While the hero carries one of the mod's bows,
	//one thrown weapon roll in three becomes a bundle of arrows instead (in the mod arrows were their own loot kind).
	public static Item arrowsFor(Category cat){
		if (ModsUnlock.locked() || Dungeon.hero == null) return null;
		if (cat != Category.MISSILE && cat != Category.MIS_T1 && cat != Category.MIS_T2 && cat != Category.MIS_T3
				&& cat != Category.MIS_T4 && cat != Category.MIS_T5) return null;
		if (Dungeon.hero.belongings.getItem(TormentBow.class) == null) return null;
		if (Random.Int(3) != 0) return null;
		return new Arrow().random();
	}
}
