package com.shatteredpixel.shatteredpixeldungeon.items.rings.specialrings;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingedRing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//Ringed PD, one of a kind rings. Always identified, only one of each can be worn,
//and a curse does not turn their bonus negative.
public abstract class SpecialRing extends RingedRing {

	@Override
	public boolean doEquip(Hero hero) {
		for (Item item : hero.belongings) {
			if (item != this && item.getClass() == this.getClass() && item.isEquipped(hero)) {
				GLog.w(Messages.get(SpecialRing.class, "already_equipped"));
				return false;
			}
		}
		return super.doEquip(hero);
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int soloBonus() {
		return level() + 1;
	}

	@Override
	public int soloBuffedBonus() {
		return buffedLvl() + 1;
	}
}
