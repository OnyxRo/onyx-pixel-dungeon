/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. A red aura that throws attack damage back at
 * whoever landed it and shrugs off everything that is not an attack.
 *
 * Changes from the mod. The mod drew the aura and never read the buff anywhere, so it did nothing.
 * The hard Dwarf King is the only wearer and he asks these two helpers, so the rule lives here and
 * Shattered's own combat code is untouched. The reflected hit names the wearer as its source, so a
 * death to it reads right on the rankings screen.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;

public class ThornsShield extends FlavourBuff {
	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	/** Whether the aura shrugs this damage off, which it does for anything that is not a character. */
	public static boolean immuneTo( Char defender, Object src ){
		return defender != null && !(src instanceof Char) && defender.buff(ThornsShield.class) != null;
	}

	/** Throws an attack back at whoever landed it. The defender still takes the blow. */
	public static void reflect( Char defender, Char attacker, int damage ){
		if (defender == null || attacker == null || attacker == defender) return;
		if (damage <= 0) return;
		if (defender.buff(ThornsShield.class) == null) return;

		attacker.damage(damage, defender);
		if (attacker == Dungeon.hero && !attacker.isAlive()){
			Dungeon.fail(defender);
			GLog.n(Messages.get(ThornsShield.class, "ondeath"));
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.ENDURE;
	}

	@Override
	public void tintIcon(Image icon) {
		super.tintIcon(icon);
		icon.hardlight(1f, 0f, 0f);
	}

	@Override
	public void fx(boolean on) {
		super.fx(on);
		if (target.sprite == null) return;
		if (on) target.sprite.aura(0xFF0000, 5);
		else target.sprite.clearAura();
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns());
	}

	@Override
	public String toString() {
		return Messages.get(this, "name");
	}
}
