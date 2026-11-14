package com.shatteredpixel.shatteredpixeldungeon.items.rings.specialrings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//Ringed PD, the Iron Thimble. No single hit can take more than about a tenth of the
//wearer's max HP, a little less with each level. Bought from the blacksmith.
public class IronRing extends SpecialRing {

	{
		icon = ItemSpriteSheet.Icons.RING_TENACITY;
		buffClass = Ironring.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.IRON_RING;
	}

	@Override
	public String statsInfo() {
		String info = Messages.get(this, "stats",
				Messages.decimalFormat("#.##", 100f * (float) Math.pow(0.99, soloBuffedBonus()) / 10f));
		if (isEquipped(Dungeon.hero) && countEquippedRingsOfType(Dungeon.hero, getClass()) > 1) {
			info += "\n\n" + Messages.get(this, "combined_stats",
					Messages.decimalFormat("#.##", 100f * maxHurtRate(Dungeon.hero)));
		}
		return info;
	}

	@Override
	public int soloBonus() {
		return cursed ? -level() : level() + 1;
	}

	@Override
	public int soloBuffedBonus() {
		return cursed ? -buffedLvl() : buffedLvl() + 1;
	}

	@Override
	protected RingBuff buff() {
		return new Ironring();
	}

	public static float maxHurtRate(Char target) {
		return (float) Math.pow(0.99, getBuffedBonus(target, Ironring.class)) / 10f;
	}

	//the most one hit can deal to the wearer
	public static int capDamage(Char target, int dmg) {
		if (target == null || target.buff(Ironring.class) == null) return dmg;
		int max = Math.max(1, (int) (maxHurtRate(target) * target.HT));
		return Math.min(dmg, max);
	}

	public class Ironring extends RingedBuff {
	}
}
