package com.shatteredpixel.shatteredpixeldungeon.items.rings.specialrings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

//Ringed PD, found once a run in a pile of remains between floors 6 and 19.
//While worn, allies now and then start healing, 2 HP per level.
public class WeddingRing extends SpecialRing {

	{
		icon = ItemSpriteSheet.Icons.RING_TENACITY;
		buffClass = Weddingring.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.WEDDING_RING;
	}

	@Override
	public String statsInfo() {
		String info = Messages.get(this, "stats", Messages.decimalFormat("#.##", soloBuffedBonus() * 2));
		if (isEquipped(Dungeon.hero) && countEquippedRingsOfType(Dungeon.hero, getClass()) > 1) {
			info += "\n\n" + Messages.get(this, "combined_stats",
					Messages.decimalFormat("#.##", allyHealing(Dungeon.hero)));
		}
		return info;
	}

	@Override
	protected RingBuff buff() {
		return new Weddingring();
	}

	public static int allyHealing(Char target) {
		return getBuffedBonus(target, Weddingring.class) * 2;
	}

	//called each time an ally acts, one time in ten it starts healing
	public static void allyActs(Mob mob) {
		if (Dungeon.hero == null || mob.alignment != Char.Alignment.ALLY) return;
		if (Dungeon.hero.buff(Weddingring.class) == null || mob.HP >= mob.HT) return;
		if (Random.Int(10) != 0) return;
		int heal = allyHealing(Dungeon.hero);
		if (heal > 0) Buff.affect(mob, Healing.class).setHeal(heal, 0.5f, 0);
	}

	//the floor the ring lies on, picked from the run's seed, never a boss floor
	public static int ringDepth() {
		Random.pushGenerator(Dungeon.seed + 0x9E3779B9L);
		int depth;
		do {
			depth = 6 + Random.Int(14);
		} while (Dungeon.bossLevel(depth));
		Random.popGenerator();
		return depth;
	}

	public class Weddingring extends RingedBuff {
	}
}
