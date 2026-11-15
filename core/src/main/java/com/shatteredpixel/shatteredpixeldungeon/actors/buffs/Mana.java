/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SatoriFlandre;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//satori, Satori PD's mana. In the mod every hero had it, here only Flandre does,
//so the mana lives in this buff instead of a new field on Hero.
//Every 10 turns it gives back a tenth of the most mana, twice as often while well fed,
//blessed, recharging or in a locked boss room, as in the mod.
public class Mana extends Buff {

	private static final float REGEN_TIME = 10f;

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	public int mana = 10;

	public int max(){
		return target instanceof Hero ? SatoriFlandre.maxMana( (Hero) target ) : 10;
	}

	public boolean spend( int amount ){
		if (mana < amount) return false;
		mana -= amount;
		BuffIndicator.refreshHero();
		return true;
	}

	public void gain( int amount ){
		mana = Math.min( max(), mana + amount );
		BuffIndicator.refreshHero();
	}

	@Override
	public boolean act() {
		if (!(target instanceof Hero) || !target.isAlive()) {
			spend( REGEN_TIME );
			return true;
		}
		Hero hero = (Hero) target;
		int max = max();
		if (mana < max) {
			int regen = Math.max( 1, Math.round( max * 0.1f ) );
			mana += regen;
			if (mana >= max) {
				mana = max;
				if (hero == Dungeon.hero) GLog.i( Messages.get( this, "mana_full" ) );
			}
			BuffIndicator.refreshHero();
		} else if (mana > max) {
			mana = max;
		}
		boolean fast = Dungeon.level != null && Dungeon.level.locked
				|| target.buff( WellFed.class ) != null || target.buff( Bless.class ) != null || target.buff( Recharging.class ) != null;
		spend( (fast ? REGEN_TIME / 2f : REGEN_TIME) * SatoriFlandre.manaRegenFactor( hero ) );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.RECHARGING;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.9f, 0.15f, 0.25f );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( mana );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", mana, max() );
	}

	private static final String MANA = "mana";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( MANA, mana );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		mana = bundle.getInt( MANA );
	}
}
