package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//Ringed PD, every action the wearer takes costs 10% less time per level.
//Each hit the hero deals cuts the ring's efficiency by 10%, it comes back 1% a turn.
public class RingOfTimetraveler extends RingedRing {

	{
		icon = ItemSpriteSheet.Icons.RING_HASTE;
		buffClass = TimeCompression.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.RING_CRYSTAL;
	}

	@Override
	protected boolean showsEfficiency() {
		return true;
	}

	@Override
	public String statsInfo() {
		if (isIdentified()) {
			float solo = (float) Math.max(0.01, Math.pow(0.9f, soloBuffedBonus() * efficiency()));
			String info = Messages.get(this, "stats", Messages.decimalFormat("#.##", 100f * solo));
			if (isEquipped(Dungeon.hero) && countEquippedRingsOfType(Dungeon.hero, getClass()) > 1) {
				info += "\n\n" + Messages.get(this, "combined_stats",
						Messages.decimalFormat("#.##", 100f * timeMultiplier(Dungeon.hero)));
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats", Messages.decimalFormat("#.##", 81f));
		}
	}

	@Override
	public String upgradeStat1(int level) {
		if (cursed && cursedKnown) level = Math.min(-1, level - 3);
		return Messages.decimalFormat("#.##", 100f * (Math.pow(0.9f, level + 1) - 1f)) + "%";
	}

	@Override
	protected RingBuff buff() {
		return new TimeCompression();
	}

	public static float timeMultiplier(Char target) {
		if (target == null || target.buff(TimeCompression.class) == null) return 1f;
		float result = (float) Math.pow(0.9, getBuffedBonus(target, TimeCompression.class));
		result = (float) Math.pow(result, getAverageEfficiency(target, TimeCompression.class));
		return Math.max(0.01f, result);
	}

	//the hero dealt damage, every worn ring of this kind loses some efficiency
	public static void reduceEfficiency(Hero hero) {
		if (hero == null) return;
		for (TimeCompression buff : hero.buffs(TimeCompression.class)) {
			buff.getRing().efficiency_multy(0.9f);
		}
	}

	@Override
	protected float tick(Char target) {
		efficiency(efficiency + 0.01f);
		return Actor.TICK;
	}

	public class TimeCompression extends RingedBuff {
	}
}
