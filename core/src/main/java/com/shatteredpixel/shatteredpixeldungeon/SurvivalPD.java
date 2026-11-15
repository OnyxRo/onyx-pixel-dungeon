package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.DeadRat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.GiantPuffball;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Truffle;
import com.shatteredpixel.shatteredpixeldungeon.items.food.WildBerries;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Tinder;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.FryingPan;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;

//Survival PD (CuteLunaMoon). Its survival rules are game modes, each off unless picked in the Game modes window.
//The frying pan also drops as a tier 1 weapon once the mods are open, see TormentLoot's neighbour in Generator.
public class SurvivalPD {

	public static final String MOD = "Survival Pixel Dungeon";

	//every hero starts with a frying pan and five tinder, as every hero did in the mod
	public static final String KIT    = "survival_kit";
	//rats leave dead rats, and trampling tall grass turns up wild berries and giant puffballs
	public static final String FORAGE = "survival_forage";

	public static void register(){
		GameModes.register(KIT, MOD, 1, null);
		GameModes.register(FORAGE, MOD, 1, null);
	}

	public static void onStart( Hero hero ){
		if (!GameModes.on(KIT)) return;
		if (hero.belongings.getItem(FryingPan.class) == null){
			new FryingPan().identify().collect();
		}
		new Tinder().quantity(5).collect();
	}

	//called from Rat.rollToDropLoot. The mod's rats dropped a dead rat three times in four.
	public static void ratLoot( Mob rat ){
		if (!GameModes.on(FORAGE) || !(rat instanceof Rat) || Dungeon.level == null) return;
		if (rat.alignment == Char.Alignment.ALLY) return;
		if (Random.Float() < 0.75f){
			Dungeon.level.drop(new DeadRat(), rat.pos).sprite.drop();
		}
	}

	//called from HighGrass.trample when grass gives loot. The mod gave about 1 in 13 for berries and for puffballs.
	//Truffles were in the mod with no way to find them, here they are a rare find worth a lot of gold.
	//Tinder turns up while the hero carries a frying pan, so a pan found as loot can be used.
	public static void forage( Level level, int pos, Char ch, int naturalismLevel ){
		if (level == null || ch != Dungeon.hero || naturalismLevel < 0) return;
		if (ModsUnlock.locked()) return;
		Item found = null;
		if (GameModes.on(FORAGE)){
			int roll = Random.Int(50 - naturalismLevel * 3);
			if (roll <= 3) found = new WildBerries();
			else if (Random.Int(50 - naturalismLevel * 3) <= 3) found = new GiantPuffball();
			else if (Random.Int(300) == 0) found = new Truffle();
		}
		if (found == null && Dungeon.hero.belongings.getItem(FryingPan.class) != null && Random.Int(25) == 0){
			found = new Tinder();
		}
		if (found != null) level.drop(found, pos).sprite.drop();
	}
}
