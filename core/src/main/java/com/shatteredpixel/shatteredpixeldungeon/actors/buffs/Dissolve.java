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
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//satori, Satori PD's Dissolve. Flandre is a vampire and loses 1 health each turn she stands in water
//without flying. The buff stays on her all the time and only hurts while she is in water.
public class Dissolve extends Buff implements Hero.Doom {

	{
		type = buffType.NEGATIVE;
		announced = false;
		revivePersists = true;
	}

	private int turns = 0;

	@Override
	public boolean act() {
		if (target.isAlive() && Dungeon.level != null && target.pos >= 0 && target.pos < Dungeon.level.length()
				&& Dungeon.level.water[target.pos] && !target.flying) {
			turns++;
			if (SatoriFlandre.dissolveHurts( target, turns )) {
				if (target.sprite != null) target.sprite.showStatus( CharSprite.NEGATIVE, name() );
				target.damage( 1, this );
			}
		} else {
			turns = 0;
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}

	@Override
	public void onDeath() {
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}
}
