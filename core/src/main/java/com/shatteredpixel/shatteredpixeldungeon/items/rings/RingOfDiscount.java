package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

//Ringed PD, shop prices drop 1% per level, and now and then the ring drops a little gold
//into the wearer's purse. Each payout lowers its efficiency, gaining a level restores it.
//The mod's pop up market stall and its shoplifting ban were left out.
public class RingOfDiscount extends RingedRing {

	{
		icon = ItemSpriteSheet.Icons.RING_WEALTH;
		buffClass = Discount.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.RING_OBSIDIAN;
	}

	@Override
	protected boolean showsEfficiency() {
		return true;
	}

	@Override
	public String statsInfo() {
		if (isIdentified()) {
			String info = Messages.get(this, "stats",
					Messages.decimalFormat("#.##", 100f * (1f - (float) Math.pow(0.99, soloBuffedBonus()))));
			if (isEquipped(Dungeon.hero) && countEquippedRingsOfType(Dungeon.hero, getClass()) > 1) {
				info += "\n\n" + Messages.get(this, "combined_stats");
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats", Messages.decimalFormat("#.##", 1.99f));
		}
	}

	@Override
	protected RingBuff buff() {
		return new Discount();
	}

	//multiplies shop prices, the best worn ring counts
	public static float discountMultiplier(Char target) {
		if (target == null) return 1f;
		int maxLvl = 0;
		for (Discount buff : target.buffs(Discount.class)) {
			maxLvl = Math.max(maxLvl, buff.buffedLvl());
		}
		return (float) Math.pow(0.99, maxLvl);
	}

	@Override
	protected float tick(Char target) {
		if (!(target instanceof Hero) || target != Dungeon.hero || Dungeon.level == null) return Actor.TICK;
		float chance = (1 - (float) Math.pow(0.99, soloBuffedBonus())) / 10;
		if (chance > 0 && Random.Float() < chance * efficiency()) {
			Hero hero = (Hero) target;
			boolean small = Dungeon.level.locked || Dungeon.bossLevel();
			efficiency(efficiency * (small ? 0.999f : 0.95f));
			int amount = small ? 1 : Math.max(1, Dungeon.depth) * 10;
			Dungeon.gold += amount;
			Statistics.goldCollected += amount;
			if (hero.sprite != null) {
				hero.sprite.showStatusWithIcon(CharSprite.NEUTRAL, Integer.toString(amount), FloatingText.GOLD);
			}
			GLog.p(Messages.get(RingOfDiscount.class, "drop_gold"));
			return small ? 30f : Math.max(1, Dungeon.depth);
		}
		return Actor.TICK;
	}

	public class Discount extends RingedBuff {
	}
}
