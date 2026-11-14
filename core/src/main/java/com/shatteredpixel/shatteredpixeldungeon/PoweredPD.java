package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ShopGuardian;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.alcohol.Beer;
import com.shatteredpixel.shatteredpixeldungeon.items.alcohol.Whiskey;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Powered Pixel Dungeon by Smujb. Its difficulty setting and its shops, as game modes.
public class PoweredPD {

	public static final String MOD = "Powered Pixel Dungeon";
	public static final String GROUP = "powered_difficulty";

	public static final String EASY       = "powered_easy";
	public static final String HARD       = "powered_hard";
	public static final String IMPOSSIBLE = "powered_impossible";
	public static final String SHOPS      = "powered_shops";

	public static void register(){
		GameModes.register(EASY, MOD, 1, GROUP);
		GameModes.register(HARD, MOD, 1, GROUP);
		GameModes.register(IMPOSSIBLE, MOD, 1, GROUP);
		GameModes.register(SHOPS, MOD, 1, null);
	}

	//the mod's Difficulty.mobHealthFactor, medium is the normal game
	public static float mobHealthFactor(){
		if (GameModes.on(EASY)) return 2/3f;
		if (GameModes.on(HARD)) return 4/3f;
		if (GameModes.on(IMPOSSIBLE)) return 2f;
		return 1f;
	}

	//Mob.onAdd, first time only
	public static void mobFirstAdded( Mob mob ){
		float f = mobHealthFactor();
		if (f == 1f || mob instanceof NPC || mob.alignment == Char.Alignment.ALLY) return;
		float percent = mob.HP / (float) mob.HT;
		mob.HT = Math.max(1, Math.round(mob.HT * f));
		mob.HP = Math.max(1, Math.round(mob.HT * percent));
	}

	//ShopRoom, the mod's shops always had a beer or a whiskey on the shelf
	public static ArrayList<Item> shopItems(){
		ArrayList<Item> items = new ArrayList<>();
		if (GameModes.on(SHOPS)) items.add(Random.Int(2) == 0 ? new Beer() : new Whiskey());
		return items;
	}

	//Shopkeeper.flee, golden guardians rise where the shopkeeper stood
	public static void shopkeeperFled( int pos ){
		if (GameModes.on(SHOPS)) ShopGuardian.spawnAround(pos);
	}
}
