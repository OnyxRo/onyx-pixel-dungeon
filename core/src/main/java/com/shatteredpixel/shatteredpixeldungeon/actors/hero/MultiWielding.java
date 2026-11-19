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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

import java.util.ArrayList;

/**
 * Greedy PD. With the Shiva bangle worn the hero holds up to four weapons and swings every one
 * that can reach the enemy, the main hand for most of its damage and the other hands for half.
 * Without the bangle there is never more than one weapon here, {@link #active()} is false and
 * nothing below runs.
 */
public class MultiWielding {

	private final Hero hero;

	public MultiWielding( Hero hero ){
		this.hero = hero;
	}

	//every weapon the hero is holding, the main hand first. The Duelist's second weapon is not one
	private ArrayList<KindOfWeapon> weapons(){
		return hero.belongings.allWeapons();
	}

	//true only once a second weapon is held, which needs the Shiva bangle
	public boolean active(){
		return weapons().size() > 1;
	}

	//the hero swings every weapon in the one turn, so the turn costs the average of their delays
	public float attackDelay(){
		ArrayList<KindOfWeapon> weapons = weapons();
		if (weapons.isEmpty()) return 1f;
		float total = 0f;
		for (KindOfWeapon w : weapons){
			total += w.delayFactor( hero );
		}
		return total / weapons.size();
	}

	//the blocking a weapon gives adds up over every weapon held
	public int weaponDefenseFactor( Char owner ){
		int factor = 0;
		for (KindOfWeapon w : weapons()){
			factor += w.defenseFactor( owner );
		}
		return factor;
	}

	//one attack action, one swing for each weapon that can reach. True if any of them hit
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ){

		ArrayList<KindOfWeapon> available = new ArrayList<>();
		for (KindOfWeapon w : weapons()){
			if (w.canReach( hero, enemy.pos )) available.add( w );
		}

		//nothing in reach, swing the way the hero normally would
		if (available.isEmpty()){
			return hero.attack( enemy, dmgMulti, dmgBonus, accMulti );
		}

		KindOfWeapon wasAbilityWeapon = hero.belongings.abilityWeapon;
		boolean anyHit = false;

		try {
			for (int i = 0; i < available.size(); i++){

				//stop once the enemy is down, the later hands do not swing at a corpse
				if (i > 0 && !enemy.isAlive()) break;

				KindOfWeapon w = available.get( i );

				//a thrown weapon or the bow keeps its own damage, it never shares with another hand
				boolean shares = available.size() > 1
						&& !(w instanceof MissileWeapon)
						&& !(w instanceof SpiritBow);

				float multi = dmgMulti;
				if (shares) multi *= i == 0 ? 0.75f : 0.5f;

				//the weapon that swings is the one the attack uses for damage, procs and accuracy
				hero.belongings.abilityWeapon = w;
				anyHit = hero.attack( enemy, multi, i == 0 ? dmgBonus : 0, accMulti ) || anyHit;
			}
		} finally {
			hero.belongings.abilityWeapon = wasAbilityWeapon;
		}

		return anyHit;
	}
}
