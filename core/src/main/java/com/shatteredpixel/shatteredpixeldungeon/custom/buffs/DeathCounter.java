/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. A countdown that kills whatever it is on.
 *
 * Changes from the mod. It passed DeathCounter.class as the source of the kill, which reads wrong
 * on the rankings screen, so it passes the buff itself now and the statues that listen for it look
 * for the buff instead of the class. The status number is drawn only when there is a sprite, so a
 * headless run still counts down and still kills.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class DeathCounter extends CounterBuff {
	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.TIME;
	}

	@Override
	public boolean act() {
		countDown(1);
		if (count() <= 0){
			detach();
			target.die(this);
		} else if (target.sprite != null) {
			target.sprite.showStatus(0xFF0000, String.valueOf((int)count()));
		}
		spend(TICK);
		return true;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", (int)count());
	}

	@Override
	public String toString() {
		return Messages.get(this, "name");
	}
}
