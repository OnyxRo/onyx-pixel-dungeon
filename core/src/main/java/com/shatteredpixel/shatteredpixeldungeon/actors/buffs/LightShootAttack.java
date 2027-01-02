/*
 * Pixel Dungeon
 * Copyright (C) 2012-2014  Oleg Dolya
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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

import static com.shatteredpixel.shatteredpixeldungeon.actors.damagetype.DamageType.LIGHT_DAMAGE;

public class LightShootAttack extends Buff {
	
    private int pos;
	private float left;
	private static final String LEFT = "left";
	private static final String POS = "pos";
	private static final float DURATION = 8f;


	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(POS, pos);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		pos = bundle.getInt(POS);
		left = bundle.getFloat(LEFT);
	}
	
	{
		type = buffType.NEGATIVE;
	}	
	
	
		@Override
		public boolean attachTo(Char target) {
			pos = target.pos;
			return super.attachTo(target);
		}	
	
	public boolean act() {

		if (target.isAlive()) {
			int dist = Dungeon.level.distance(target.pos, pos);
			if (dist < 3) {
				target.damage(Math.min(500,(int)(target.HT/30)),LIGHT_DAMAGE,2);
			} else detach();
			
            //Buff.detach( target, Burning.class);
	
		} else {
			detach();
		}
		
		spend(TICK);
		left -= TICK;		
		
		if (left <= 0 ) {
			detach();
		}		

		return true;
	}	

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}
	
	@Override
	public String toString() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc",left);
	}

	public void set(float duration) {
		this.left = duration;
	}

    public float level() { return left; }

	public void level(int value) {
		if (left < value) {
			left = value;
		}
	}

	public static float duration(Char ch) {
		if (ch.isAlive() && (Dungeon.level.water[ch.pos] && !ch.flying)){
		return DURATION;
		} else return DURATION;
		
	}	

	public void onDeath() {

		Badges.validateDeathFromFire();
		//Dungeon.fail(Messages.format(ResultDescriptions.LOSE));

	}	
	
}
