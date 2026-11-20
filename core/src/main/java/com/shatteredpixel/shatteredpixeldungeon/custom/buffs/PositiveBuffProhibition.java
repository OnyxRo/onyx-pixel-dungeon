/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. While this is on a character nothing good can
 * stick to it.
 *
 * Changes from the mod. The mod stripped the positive buffs already on the target when this was
 * applied and then never blocked anything afterwards, so a potion drunk on the next turn worked
 * fine. Buff.attachTo asks blocks() now, behind the mods unlock gate so a locked copy of the game
 * never runs it.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class PositiveBuffProhibition extends FlavourBuff {
	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	/** Whether this buff is being refused because the target is under the prohibition. */
	public static boolean blocks( Char target, Buff buff ){
		//the cheap checks come first, this runs on every buff the game ever attaches
		if (buff == null || buff.type != buffType.POSITIVE || buff.revivePersists) return false;
		if (target == null || buff instanceof PositiveBuffProhibition) return false;
		if (target.buff(PositiveBuffProhibition.class) == null) return false;
		return !ModsUnlock.locked();
	}

	@Override
	public int icon() {
		return BuffIndicator.DEGRADE;
	}

	@Override
	public void tintIcon(Image icon) {
		super.tintIcon(icon);
		icon.hardlight(0f, 1f, 0f);
	}

	@Override
	public String toString() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns());
	}

	@Override
	public boolean attachTo(Char target) {
		for (Buff b : target.buffs()){
			if (b.type == buffType.POSITIVE && !b.revivePersists){
				b.detach();
			}
		}
		return super.attachTo(target);
	}
}
