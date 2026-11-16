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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Arrow;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.OldBow;

//Torment PD's Archer (key torment), here TM_ARCHER because Pixel Dungeon Gunner already has an Archer.
//The mod had no talents or subclasses, so the trees are Shattered's Huntress pieces picked to suit him,
//and his class armor has one ability, Sharp Eye (abilities/torment/SharpEye), as in the mod.
public class TormentArcher {

	public static boolean is( Char ch ){
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.TM_ARCHER;
	}

	//The mod's kit. The old bow, 50 arrows and paralytic gas known.
	public static void init( Hero hero ){
		OldBow bow = new OldBow();
		bow.markQuiverGiven();
		(hero.belongings.weapon = bow).identify();

		new Arrow( 50 ).collect();

		Dungeon.quickslot.setSlot(0, bow);

		new PotionOfParalyticGas().identify();
	}

	//The mod's Char.damage, the Archer takes 15% more damage from everything.
	public static int damageTaken( Char ch, int dmg ){
		if (dmg <= 0 || !is( ch )) return dmg;
		return Math.round( dmg * 1.15f );
	}
}
