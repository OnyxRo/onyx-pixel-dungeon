/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2021 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Clover PD's stone of double enchantment gives a weapon two enchantments at once.
//Clover added a second enchantment field to Weapon, here this one enchantment holds both
//and runs them one after the other, so Weapon itself only needed a hasEnchant check.
public class DoubleEnchant extends Weapon.Enchantment {

	public Weapon.Enchantment first;
	public Weapon.Enchantment second;

	public static DoubleEnchant random() {
		DoubleEnchant d = new DoubleEnchant();
		d.first = Weapon.Enchantment.random();
		d.second = Weapon.Enchantment.random( d.first.getClass() );
		return d;
	}

	public boolean has( Class<? extends Weapon.Enchantment> type ) {
		return (first != null && first.getClass() == type) || (second != null && second.getClass() == type);
	}

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		if (first == null || second == null) return damage;
		//as in Clover PD, the order flips at random, which also changes the glow
		if (Random.Int(2) == 0) {
			Weapon.Enchantment swap = first;
			first = second;
			second = swap;
		}
		damage = first.proc( weapon, attacker, defender, damage );
		damage = second.proc( weapon, attacker, defender, damage );
		return damage;
	}

	@Override
	public String name( String weaponName ) {
		if (first == null || second == null) return weaponName;
		return first.name( second.name( weaponName ) );
	}

	@Override
	public String desc() {
		if (first == null || second == null) return "";
		return first.desc() + "\n\n" + second.desc();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return first != null ? first.glowing() : null;
	}

	private static final String FIRST = "first";
	private static final String SECOND = "second";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( FIRST, first );
		bundle.put( SECOND, second );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		first = (Weapon.Enchantment) bundle.get( FIRST );
		second = (Weapon.Enchantment) bundle.get( SECOND );
	}
}
