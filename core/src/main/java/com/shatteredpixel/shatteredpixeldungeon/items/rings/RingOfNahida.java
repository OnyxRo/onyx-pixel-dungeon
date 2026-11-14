package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//Ringed PD, elemental mastery. Elements the wearer applies are stronger and elements on the wearer
//are weaker, enchantments and glyphs are stronger, and tall grass the wearer walks through can recharge it.
public class RingOfNahida extends RingedRing {

	{
		icon = ItemSpriteSheet.Icons.RING_ENERGY;
		buffClass = Nahida.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.RING_GLASS;
	}

	@Override
	protected boolean showsEfficiency() {
		return true;
	}

	@Override
	public String statsInfo() {
		if (isIdentified()) {
			String info = Messages.get(this, "stats",
					Messages.decimalFormat("#.##", 100 * (Math.pow(1 + 0.1 * efficiency(), soloBuffedBonus()))));
			if (isEquipped(Dungeon.hero) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero)) {
				info += "\n\n" + Messages.get(this, "combined_stats",
						Messages.decimalFormat("#.##", 100 * (Math.pow(1 + 0.1 * efficiency(), combinedBuffedBonus(Dungeon.hero)))));
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats", 5);
		}
	}

	@Override
	public String upgradeStat1(int level) {
		if (cursed && cursedKnown) level = Math.min(-1, level - 3);
		return Messages.decimalFormat("#.##", 100 * Math.pow(1.1, level + 1)) + "%";
	}

	@Override
	protected RingBuff buff() {
		return new Nahida();
	}

	//elemental mastery, 1 means no change
	public static float elementalMastery(Char target) {
		if (target == null) return 1f;
		int bonus = getBuffedBonus(target, Nahida.class) + getTravelerMasteryBonus(target);
		if (bonus == 0) return 1f;
		float eff = target.buff(Nahida.class) != null ? getAverageEfficiency(target, Nahida.class) : 1f;
		return (float) Math.pow(1 + 0.1f * eff, bonus);
	}

	//enchantment and glyph power
	public static float enchantPowerMultiplier(Char target) {
		if (target == null) return 1f;
		int bonus = getBuffedBonus(target, Nahida.class);
		if (bonus == 0) return 1f;
		return (float) Math.pow(1 + 0.1f * getAverageEfficiency(target, Nahida.class), bonus);
	}

	public static int getTravelerMasteryBonus(Char target) {
		if (target instanceof Hero) {
			return ((Hero) target).pointsInTalent(Talent.ELEMENTAL_MASTERY);
		}
		return 0;
	}

	//tall grass trampled by the wearer gives some efficiency back
	public void recharge(float x) {
		efficiency(Math.min(1f, efficiency() + 0.1f));
	}

	@Override
	protected float tick(Char target) {
		efficiency(efficiency() * 0.999f);
		return super.tick(target);
	}

	//a dewdrop found in tall grass refills the wearer's rings of Nahida, as in the mod
	public static void onDewFound() {
		Hero hero = Dungeon.hero;
		if (hero == null || hero.buff(Nahida.class) == null) return;
		for (Nahida b : hero.buffs(Nahida.class)) {
			b.getRing().refresh();
		}
	}

	public class Nahida extends RingedBuff {
	}
}
