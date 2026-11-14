package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MirrorWraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.BasisWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.CircularTriWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.FluidTriWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.ThermalTriWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.TriWand;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

//The original Too Cruel Pixel Dungeon by juh9870 (1.1.0), before Trials. Only the modifiers
//Trials left out are here, the rest are Too Cruel Pixel Dungeon Trials modes (TooCruel.java).
public class TooCruelOld {

	public static final String MOD = "Too Cruel Pixel Dungeon";

	public static final String NATURE_WANDS   = "tco_nature_wands";
	public static final String MIRROR_OF_RAGE = "tco_mirror_of_rage";

	public static final Class<?>[] TRI_WANDS = { ThermalTriWand.class, FluidTriWand.class, CircularTriWand.class };

	//called once from GameModes while it lists its modes
	public static void register(){
		GameModes.register(NATURE_WANDS, MOD, 1, null);
		GameModes.register(MIRROR_OF_RAGE, MOD, 1, null);
	}

	//Generator.random, with Nature Wands half of all wands are basis wands. In the mod the basis
	//wand had a weight of 44 next to the 44 of all other wands
	public static Item basisWandInstead( Generator.Category cat ){
		if (cat != Generator.Category.WAND || !GameModes.on(NATURE_WANDS)) return null;
		if (Random.Int(2) != 0) return null;
		return new BasisWand().random();
	}

	//Wandmaker, his two rewards are tri wands
	public static Wand questWand( Wand other ){
		if (!GameModes.on(NATURE_WANDS)) return null;
		Class<?> c;
		do {
			c = Random.element(TRI_WANDS);
		} while (other != null && other.getClass() == c);
		Wand w = (Wand) Reflection.newInstance(c);
		w.cursed = false;
		w.upgrade();
		return w;
	}

	//Mob.die, a third of slain enemies leave a Mirror Wraith behind
	public static void mobDied( Mob mob ){
		if (!GameModes.on(MIRROR_OF_RAGE)) return;
		if (mob instanceof MirrorWraith || mob instanceof NPC || mob.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) return;
		if (Dungeon.hero == null || Dungeon.level == null || Random.Int(3) != 0) return;
		if (MirrorWraith.spawnAt(mob.pos, 0) != null) Sample.INSTANCE.play(Assets.Sounds.CURSED);
	}

	public static boolean isTriWand( Item item ){
		return item instanceof TriWand || item instanceof BasisWand;
	}
}
