package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//Ringed PD, all healing the wearer receives is 10% stronger per level
public class RingOfHeal extends RingedRing {

	{
		icon = ItemSpriteSheet.Icons.RING_TENACITY;
		buffClass = Heal.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.RING_CHINA;
	}

	@Override
	public String statsInfo() {
		if (isIdentified()) {
			String info = Messages.get(this, "stats",
					Messages.decimalFormat("#.##", 100f * (Math.pow(1.1f, soloBuffedBonus()) - 1f)));
			if (isEquipped(Dungeon.hero) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero)) {
				info += "\n\n" + Messages.get(this, "combined_stats",
						Messages.decimalFormat("#.##", 100f * (Math.pow(1.1f, combinedBuffedBonus(Dungeon.hero)) - 1f)));
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats",
					Messages.decimalFormat("#.##", 100f * (Math.pow(1.1f, 2) - 1f)));
		}
	}

	@Override
	public String upgradeStat1(int level) {
		if (cursed && cursedKnown) level = Math.min(-1, level - 3);
		return Messages.decimalFormat("#.##", 100f * (Math.pow(1.1f, level + 1) - 1f)) + "%";
	}

	@Override
	protected RingBuff buff() {
		return new Heal();
	}

	public static float healMultiplier(Char target) {
		if (target == null) return 1f;
		return (float) Math.pow(1.1, getBuffedBonus(target, Heal.class));
	}

	//scales a heal, keeping at least the amount it was before rounding for positive levels
	public static int boost(Char target, int amount) {
		if (amount <= 0) return amount;
		float m = healMultiplier(target);
		if (m == 1f) return amount;
		return Math.max(0, Math.round(amount * m));
	}

	public class Heal extends RingedBuff {
	}
}
