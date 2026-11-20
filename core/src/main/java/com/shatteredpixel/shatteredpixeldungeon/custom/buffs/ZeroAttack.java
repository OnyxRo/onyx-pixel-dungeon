/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. While this is on a character every blow it
 * lands does nothing.
 *
 * Changes from the mod. The mod showed the buff and never read it, so a hero wearing it hit just as
 * hard as before. Char.attack asks apply() now, behind the mods unlock gate so a locked copy of the
 * game never runs it.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class ZeroAttack extends FlavourBuff {
	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	/** The damage this attacker actually deals, which is nothing while the buff is on. */
	public static float apply( Char attacker, float damage ){
		//the cheap check comes first, this runs on every blow anything lands
		if (attacker == null || attacker.buff(ZeroAttack.class) == null) return damage;
		return ModsUnlock.locked() ? damage : 0f;
	}

	@Override
	public int icon() {
		return BuffIndicator.WEAKNESS;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(.5f, .5f, .5f);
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
