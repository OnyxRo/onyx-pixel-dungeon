/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. While this is on a character its attacks go
 * straight through armour.
 *
 * Changes from the mod. The mod wrote the buff, showed it on the buff bar and never read it
 * anywhere, so it did nothing. The classes that wear it ask it in attackIgnoresArmor, so it now
 * does what its description says without any change to Shattered's own combat code.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class IgnoreArmor extends FlavourBuff {
	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	/** Whether this attacker is ignoring armour right now. */
	public static boolean on( Char attacker ){
		return attacker != null && attacker.buff(IgnoreArmor.class) != null;
	}

	@Override
	public int icon() {
		return BuffIndicator.VULNERABLE;
	}

	@Override
	public void tintIcon(Image icon) {
		super.tintIcon(icon);
		icon.hardlight(0.8f, 0f, 0f);
	}

	@Override
	public String toString() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns());
	}
}
